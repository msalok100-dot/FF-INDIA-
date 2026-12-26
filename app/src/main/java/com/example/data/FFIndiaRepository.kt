package com.example.data

import com.example.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.SecureRandom

sealed interface AuthResult {
  data class Success(val profile: MemberProfile) : AuthResult
  data class Error(val errorKey: String) : AuthResult
}

sealed interface ActionResult<out T> {
  data class Success<T>(val data: T) : ActionResult<T>
  data class Error(val errorKey: String) : ActionResult<Nothing>
}

class FFIndiaRepository(
  private val memberDao: MemberDao,
  private val roomMatchDao: RoomMatchDao,
  private val announcementDao: AnnouncementDao,
) {
  private val secureRandom = SecureRandom()

  val isOwnerConfigured: Flow<Boolean> = memberDao.observeOwnerCount().map { it > 0 }

  val allMembers: Flow<List<MemberProfile>> =
    memberDao.observeAllMembers().map { list -> list.map { it.toProfile() } }

  fun observeMember(id: Long): Flow<MemberProfile?> =
    memberDao.observeById(id).map { it?.toProfile() }

  fun observeMatchesFor(memberDbId: Long, role: MemberRole): Flow<List<RoomMatchUi>> =
    combine(
      roomMatchDao.observeAllMatches(),
      roomMatchDao.observeAllRegistrations(),
    ) { matches, registrations ->
      matches
        .filter { role == MemberRole.OWNER || role == MemberRole.VIP || !it.vipOnly }
        .map { match ->
          val regs = registrations.filter { it.matchId == match.id }
          val joinedByMe = regs.any { it.memberDbId == memberDbId }
          val canViewSecrets = role == MemberRole.OWNER || (joinedByMe && match.credentialsUnlocked)
          RoomMatchUi(
            id = match.id,
            title = match.title,
            mapName = match.mapName,
            mode = match.mode,
            scheduleText = match.scheduleText,
            prizeLabel = match.prizeLabel,
            maxSlots = match.maxSlots,
            joinedCount = regs.size,
            isJoinedByMe = joinedByMe,
            vipOnly = match.vipOnly,
            roomId = if (canViewSecrets) match.roomId else "",
            roomPassword = if (canViewSecrets) match.roomPassword else "",
            credentialsUnlocked = match.credentialsUnlocked,
            createdAt = match.createdAt,
          )
        }
    }

  fun observeAnnouncementsFor(role: MemberRole): Flow<List<AnnouncementUi>> =
    announcementDao.observeAllAnnouncements().map { list ->
      list
        .map { it.toUi() }
        .filter { role == MemberRole.OWNER || role == MemberRole.VIP || it.audience == NoticeAudience.ALL }
    }

  suspend fun claimOwnerAccount(
    fullName: String,
    ownerIdInput: String,
    mobile: String,
    password: String,
  ): AuthResult = withContext(Dispatchers.Default) {
    val cleanName = fullName.trim()
    val cleanMobile = normalizeMobile(mobile)
    val cleanId = ownerIdInput.trim().uppercase().ifBlank { generateMemberId(cleanName, isOwner = true) }

    if (cleanName.length < 2) return@withContext AuthResult.Error("err_name_short")
    if (cleanMobile.length !in 10..13) return@withContext AuthResult.Error("err_mobile_invalid")
    if (password.length < 8) return@withContext AuthResult.Error("err_owner_password_short")

    if (memberDao.getOwnerCount() > 0) {
      return@withContext AuthResult.Error("err_owner_already_claimed")
    }

    val existing = memberDao.findByIdentifier(cleanMobile) ?: memberDao.findByIdentifier(cleanId)
    if (existing != null) {
      return@withContext AuthResult.Error("err_duplicate_account")
    }

    val hash = PasswordHasher.hash(password)
    val now = System.currentTimeMillis()
    val entity = MemberEntity(
      memberId = cleanId,
      fullName = cleanName,
      ign = cleanName,
      ffUid = "OWNER",
      mobileNumber = cleanMobile,
      passwordHash = hash,
      role = MemberRole.OWNER.name,
      requestedTier = MemberRole.OWNER.name,
      status = MemberStatus.APPROVED.name,
      createdAt = now,
      updatedAt = now,
    )
    return@withContext try {
      val id = memberDao.insertMember(entity)
      AuthResult.Success(entity.copy(id = id).toProfile())
    } catch (_: Exception) {
      AuthResult.Error("err_duplicate_account")
    }
  }

  suspend fun login(
    identifierRaw: String,
    password: String,
    expectedRole: MemberRole,
  ): AuthResult = withContext(Dispatchers.Default) {
    val identifier = identifierRaw.trim().let {
      if (it.all { ch -> ch.isDigit() || ch == '+' || ch == ' ' }) normalizeMobile(it) else it
    }
    if (identifier.isBlank() || password.isBlank()) {
      return@withContext AuthResult.Error("err_fields_required")
    }

    val entity = memberDao.findByIdentifier(identifier)
      ?: return@withContext AuthResult.Error("err_invalid_credentials")

    if (!PasswordHasher.verify(password, entity.passwordHash)) {
      return@withContext AuthResult.Error("err_invalid_credentials")
    }

    val actualRole = runCatching { MemberRole.valueOf(entity.role) }.getOrDefault(MemberRole.NORMAL)
    val status = runCatching { MemberStatus.valueOf(entity.status) }.getOrDefault(MemberStatus.PENDING)

    // Strict portal role matching
    when (expectedRole) {
      MemberRole.OWNER -> if (actualRole != MemberRole.OWNER) {
        return@withContext AuthResult.Error("err_not_owner")
      }
      MemberRole.VIP -> if (actualRole != MemberRole.VIP) {
        return@withContext AuthResult.Error("err_not_vip")
      }
      MemberRole.NORMAL -> if (actualRole != MemberRole.NORMAL && actualRole != MemberRole.VIP) {
        return@withContext AuthResult.Error("err_use_owner_tab")
      }
    }

    when (status) {
      MemberStatus.PENDING -> return@withContext AuthResult.Error("err_account_pending")
      MemberStatus.REJECTED -> return@withContext AuthResult.Error("err_account_rejected")
      MemberStatus.SUSPENDED -> return@withContext AuthResult.Error("err_account_suspended")
      MemberStatus.APPROVED -> Unit
    }

    AuthResult.Success(entity.toProfile())
  }

  suspend fun registerApplicant(
    fullName: String,
    ign: String,
    ffUid: String,
    mobile: String,
    requestedTier: MemberRole,
    password: String,
  ): ActionResult<String> = withContext(Dispatchers.Default) {
    val cleanName = fullName.trim()
    val cleanIgn = ign.trim()
    val cleanUid = ffUid.trim().filter { it.isDigit() }
    val cleanMobile = normalizeMobile(mobile)
    val tier = if (requestedTier == MemberRole.VIP) MemberRole.VIP else MemberRole.NORMAL

    if (cleanName.length < 2) return@withContext ActionResult.Error("err_name_short")
    if (cleanIgn.length < 2) return@withContext ActionResult.Error("err_ign_required")
    if (cleanUid.length !in 5..15) return@withContext ActionResult.Error("err_uid_invalid")
    if (cleanMobile.length !in 10..13) return@withContext ActionResult.Error("err_mobile_invalid")
    if (password.length < 6) return@withContext ActionResult.Error("err_password_short")

    if (memberDao.findByIdentifier(cleanMobile) != null) {
      return@withContext ActionResult.Error("err_mobile_exists")
    }

    val generatedId = generateUniqueMemberId(cleanName)
    val hash = PasswordHasher.hash(password)
    val now = System.currentTimeMillis()
    val entity = MemberEntity(
      memberId = generatedId,
      fullName = cleanName,
      ign = cleanIgn,
      ffUid = cleanUid,
      mobileNumber = cleanMobile,
      passwordHash = hash,
      role = tier.name,
      requestedTier = tier.name,
      status = MemberStatus.PENDING.name,
      createdAt = now,
      updatedAt = now,
    )
    return@withContext try {
      memberDao.insertMember(entity)
      ActionResult.Success(generatedId)
    } catch (_: Exception) {
      ActionResult.Error("err_duplicate_account")
    }
  }

  suspend fun lookupApplicationStatus(identifierRaw: String): ActionResult<MemberProfile> =
    withContext(Dispatchers.Default) {
      val clean = identifierRaw.trim().let {
        if (it.all { ch -> ch.isDigit() || ch == '+' || ch == ' ' }) normalizeMobile(it) else it
      }
      if (clean.isBlank()) return@withContext ActionResult.Error("err_fields_required")
      val entity = memberDao.findByIdentifier(clean)
        ?: return@withContext ActionResult.Error("err_member_not_found")
      ActionResult.Success(entity.toProfile())
    }

  suspend fun ownerAddApprovedMember(
    actorRole: MemberRole,
    fullName: String,
    ign: String,
    ffUid: String,
    mobile: String,
    tier: MemberRole,
    password: String,
  ): ActionResult<String> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")

    val cleanName = fullName.trim()
    val cleanIgn = ign.trim().ifBlank { cleanName }
    val cleanUid = ffUid.trim().filter { it.isDigit() }
    val cleanMobile = normalizeMobile(mobile)
    val safeTier = if (tier == MemberRole.VIP) MemberRole.VIP else MemberRole.NORMAL

    if (cleanName.length < 2) return@withContext ActionResult.Error("err_name_short")
    if (cleanUid.length !in 5..15) return@withContext ActionResult.Error("err_uid_invalid")
    if (cleanMobile.length !in 10..13) return@withContext ActionResult.Error("err_mobile_invalid")
    if (password.length < 6) return@withContext ActionResult.Error("err_password_short")

    if (memberDao.findByIdentifier(cleanMobile) != null) {
      return@withContext ActionResult.Error("err_mobile_exists")
    }

    val generatedId = generateUniqueMemberId(cleanName)
    val now = System.currentTimeMillis()
    val entity = MemberEntity(
      memberId = generatedId,
      fullName = cleanName,
      ign = cleanIgn,
      ffUid = cleanUid,
      mobileNumber = cleanMobile,
      passwordHash = PasswordHasher.hash(password),
      role = safeTier.name,
      requestedTier = safeTier.name,
      status = MemberStatus.APPROVED.name,
      createdAt = now,
      updatedAt = now,
    )
    return@withContext try {
      memberDao.insertMember(entity)
      ActionResult.Success(generatedId)
    } catch (_: Exception) {
      ActionResult.Error("err_duplicate_account")
    }
  }

  suspend fun ownerUpdateMember(
    actorRole: MemberRole,
    memberDbId: Long,
    status: MemberStatus,
    role: MemberRole,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    val target = memberDao.findById(memberDbId)
      ?: return@withContext ActionResult.Error("err_member_not_found")
    if (target.role == MemberRole.OWNER.name) {
      return@withContext ActionResult.Error("err_cannot_modify_owner")
    }
    val safeRole = if (role == MemberRole.VIP) MemberRole.VIP else MemberRole.NORMAL
    memberDao.updateStatusAndRole(memberDbId, status.name, safeRole.name, System.currentTimeMillis())
    ActionResult.Success(Unit)
  }

  suspend fun ownerResetMemberPassword(
    actorRole: MemberRole,
    memberDbId: Long,
    newPassword: String,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    if (newPassword.length < 6) return@withContext ActionResult.Error("err_password_short")
    val target = memberDao.findById(memberDbId)
      ?: return@withContext ActionResult.Error("err_member_not_found")
    if (target.role == MemberRole.OWNER.name) {
      return@withContext ActionResult.Error("err_cannot_modify_owner")
    }
    memberDao.updatePassword(memberDbId, PasswordHasher.hash(newPassword), System.currentTimeMillis())
    ActionResult.Success(Unit)
  }

  suspend fun ownerDeleteMember(
    actorRole: MemberRole,
    memberDbId: Long,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    memberDao.deleteNonOwner(memberDbId)
    ActionResult.Success(Unit)
  }

  suspend fun changeOwnPassword(
    memberDbId: Long,
    currentPassword: String,
    newPassword: String,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    val entity = memberDao.findById(memberDbId)
      ?: return@withContext ActionResult.Error("err_member_not_found")
    val minLen = if (entity.role == MemberRole.OWNER.name) 8 else 6
    if (newPassword.length < minLen) {
      return@withContext ActionResult.Error(
        if (entity.role == MemberRole.OWNER.name) "err_owner_password_short" else "err_password_short"
      )
    }
    if (!PasswordHasher.verify(currentPassword, entity.passwordHash)) {
      return@withContext ActionResult.Error("err_current_password_wrong")
    }
    memberDao.updatePassword(memberDbId, PasswordHasher.hash(newPassword), System.currentTimeMillis())
    ActionResult.Success(Unit)
  }

  suspend fun createMatch(
    actorRole: MemberRole,
    title: String,
    mapName: String,
    mode: String,
    scheduleText: String,
    prizeLabel: String,
    maxSlots: Int,
    vipOnly: Boolean,
    roomId: String,
    roomPassword: String,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    if (title.trim().length < 2) return@withContext ActionResult.Error("err_fields_required")
    val safeSlots = maxSlots.coerceIn(2, 100)
    roomMatchDao.insertMatch(
      RoomMatchEntity(
        title = title.trim(),
        mapName = mapName.trim().ifBlank { "Bermuda" },
        mode = mode.trim().ifBlank { "Clash Squad" },
        scheduleText = scheduleText.trim().ifBlank { "Tonight · 8:00 PM" },
        prizeLabel = prizeLabel.trim().ifBlank { "Guild Glory" },
        maxSlots = safeSlots,
        vipOnly = vipOnly,
        roomId = roomId.trim(),
        roomPassword = roomPassword.trim(),
        credentialsUnlocked = false,
      )
    )
    ActionResult.Success(Unit)
  }

  suspend fun toggleMatchCredentials(
    actorRole: MemberRole,
    matchId: Long,
    unlocked: Boolean,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    roomMatchDao.setCredentialsUnlocked(matchId, unlocked)
    ActionResult.Success(Unit)
  }

  suspend fun updateMatchCredentials(
    actorRole: MemberRole,
    matchId: Long,
    roomId: String,
    roomPassword: String,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    roomMatchDao.updateCredentials(matchId, roomId.trim(), roomPassword.trim())
    ActionResult.Success(Unit)
  }

  suspend fun deleteMatch(
    actorRole: MemberRole,
    matchId: Long,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    roomMatchDao.deleteMatch(matchId)
    ActionResult.Success(Unit)
  }

  suspend fun joinMatch(
    memberDbId: Long,
    memberRole: MemberRole,
    matchId: Long,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    val match = roomMatchDao.findMatchById(matchId)
      ?: return@withContext ActionResult.Error("err_match_not_found")
    if (match.vipOnly && memberRole != MemberRole.VIP && memberRole != MemberRole.OWNER) {
      return@withContext ActionResult.Error("err_not_vip")
    }
    val currentCount = roomMatchDao.getSlotCount(matchId)
    if (currentCount >= match.maxSlots) {
      return@withContext ActionResult.Error("err_match_full")
    }
    roomMatchDao.joinMatch(MatchRegistrationEntity(matchId = matchId, memberDbId = memberDbId))
    ActionResult.Success(Unit)
  }

  suspend fun leaveMatch(memberDbId: Long, matchId: Long): ActionResult<Unit> =
    withContext(Dispatchers.Default) {
      roomMatchDao.leaveMatch(matchId, memberDbId)
      ActionResult.Success(Unit)
    }

  suspend fun postAnnouncement(
    actorRole: MemberRole,
    authorName: String,
    title: String,
    body: String,
    audience: NoticeAudience,
    isPinned: Boolean,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    if (title.trim().length < 2 || body.trim().length < 2) {
      return@withContext ActionResult.Error("err_fields_required")
    }
    announcementDao.insertAnnouncement(
      AnnouncementEntity(
        title = title.trim(),
        body = body.trim(),
        audience = audience.name,
        isPinned = isPinned,
        authorName = authorName,
      )
    )
    ActionResult.Success(Unit)
  }

  suspend fun deleteAnnouncement(
    actorRole: MemberRole,
    announcementId: Long,
  ): ActionResult<Unit> = withContext(Dispatchers.Default) {
    if (actorRole != MemberRole.OWNER) return@withContext ActionResult.Error("err_unauthorized")
    announcementDao.deleteAnnouncement(announcementId)
    ActionResult.Success(Unit)
  }

  private fun normalizeMobile(raw: String): String =
    raw.filter { it.isDigit() }

  private suspend fun generateUniqueMemberId(name: String): String {
    repeat(10) {
      val candidate = generateMemberId(name, isOwner = false)
      if (memberDao.findByIdentifier(candidate) == null) return candidate
    }
    return "FFI-MEM-${1000 + secureRandom.nextInt(9000)}"
  }

  private fun generateMemberId(name: String, isOwner: Boolean): String {
    val cleanTag = name.uppercase()
      .filter { it in 'A'..'Z' }
      .take(6)
      .ifBlank { "PLAYER" }
    val num = 100 + secureRandom.nextInt(900)
    return if (isOwner) "FFI-OWN-$num" else "FFI-$cleanTag-$num"
  }
}
