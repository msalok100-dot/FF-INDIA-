package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

class FirestoreRepository(private val db: FirebaseFirestore) {

  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private val auth = Firebase.auth
  private val secureRandom = SecureRandom()

  companion object {
    const val BOOTSTRAPPED_OWNER_EMAIL = "msalok100@gmail.com"
  }

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun isCurrentUserBootstrappedOwner(): Boolean {
    val user = auth.currentUser ?: return false
    return user.isEmailVerified && user.email.equals(BOOTSTRAPPED_OWNER_EMAIL, ignoreCase = true)
  }

  fun observeOwnProfile(): Flow<CloudMemberProfile?> = flow {
    val uid = requireUserId()
    val path = "users/$uid"
    emitAll(
      db.collection("users").document(uid)
        .snapshots()
        .map { snapshot ->
          if (!snapshot.exists()) null
          else snapshot.toObject(CloudMemberDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toProfile()
        }
        .catch { error ->
          logFlowError(error, OperationType.GET, path, uid)
          throw error
        }
    )
  }

  fun observeAllMembersForOwner(): Flow<List<CloudMemberProfile>> = flow {
    val uid = requireUserId()
    val path = "users"
    emitAll(
      db.collection(path)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(CloudMemberDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .map { it.toProfile() }
            .sortedWith(
              compareBy<CloudMemberProfile> {
                when (it.status) {
                  MemberStatus.PENDING -> 0
                  MemberStatus.APPROVED -> 1
                  MemberStatus.SUSPENDED -> 2
                  MemberStatus.REJECTED -> 3
                }
              }.thenByDescending { it.createdAtMillis }
            )
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeMatches(role: MemberRole): Flow<List<CloudRoomMatchUi>> = flow {
    val uid = requireUserId()
    val path = "room_matches"
    val baseFlow: Flow<List<CloudRoomMatchDoc>> = if (role == MemberRole.OWNER) {
      db.collection(path).snapshots().map {
        it.toObjects(CloudRoomMatchDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
    } else {
      val openFlow = db.collection(path)
        .whereEqualTo("visibility", "ALL")
        .snapshots()
        .map { it.toObjects(CloudRoomMatchDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
      val joinedFlow = db.collection(path)
        .whereArrayContains("joinedUids", uid)
        .snapshots()
        .map { it.toObjects(CloudRoomMatchDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
      combine(openFlow, joinedFlow) { openList, joinedList ->
        (openList + joinedList).distinctBy { it.id }
      }
    }

    emitAll(
      baseFlow
        .map { docs ->
          docs.map { doc ->
            CloudRoomMatchUi(
              id = doc.id,
              title = doc.title,
              mapName = doc.mapName,
              mode = doc.mode,
              scheduleText = doc.scheduleText,
              prizeLabel = doc.prizeLabel,
              maxSlots = doc.maxSlots.toInt().coerceIn(2, 100),
              joinedCount = doc.joinedUids.size,
              joinedByMe = uid in doc.joinedUids,
              vipOnly = doc.visibility == "VIP_ONLY",
              credentialsUnlocked = doc.credentialsUnlocked,
              createdAtMillis = doc.createdAt?.toDate()?.time ?: 0L,
            )
          }.sortedByDescending { it.createdAtMillis }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeAnnouncements(role: MemberRole): Flow<List<CloudAnnouncementUi>> = flow {
    val uid = requireUserId()
    val path = "announcements"
    val query = if (role == MemberRole.OWNER) {
      db.collection(path)
    } else {
      db.collection(path).whereEqualTo("audience", "ALL")
    }
    emitAll(
      query.snapshots()
        .map { snapshot ->
          snapshot.toObjects(CloudAnnouncementDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .map { it.toUi() }
            .sortedWith(compareByDescending<CloudAnnouncementUi> { it.pinned }.thenByDescending { it.createdAtMillis })
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  suspend fun activateOwnerProfile(displayNameInput: String, mobileInput: String): Result<Unit> {
    var path = "users"
    return try {
      val uid = requireUserId()
      val user = auth.currentUser ?: return Result.failure(IllegalStateException("Unauthenticated"))
      path = "users/$uid"
      val cleanName = displayNameInput.trim().ifBlank { user.displayName ?: "FF India Owner" }.take(80)
      val cleanMobile = mobileInput.filter { it.isDigit() }.take(15)
      val memberId = generateMemberId(cleanName, isOwner = true)
      val payload = mapOf(
        "userId" to uid,
        "memberId" to memberId,
        "displayName" to cleanName,
        "ign" to cleanName.take(40),
        "ffUid" to "OWNER",
        "mobileNumber" to cleanMobile,
        "email" to (user.email ?: "").take(120),
        "role" to MemberRole.OWNER.name,
        "requestedTier" to MemberRole.NORMAL.name,
        "status" to MemberStatus.APPROVED.name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("users").document(uid).set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun submitMemberApplication(
    fullName: String,
    ign: String,
    ffUid: String,
    mobile: String,
    requestedTier: MemberRole,
  ): Result<String> {
    var path = "users"
    return try {
      val uid = requireUserId()
      val user = auth.currentUser
      path = "users/$uid"
      val cleanName = fullName.trim().take(80)
      val cleanIgn = ign.trim().take(40)
      val cleanUid = ffUid.filter { it.isDigit() }.take(15)
      val cleanMobile = mobile.filter { it.isDigit() }.take(15)
      val safeTier = if (requestedTier == MemberRole.VIP) MemberRole.VIP else MemberRole.NORMAL

      require(cleanName.length >= 2) { "err_name_short" }
      require(cleanIgn.length >= 2) { "err_ign_required" }
      require(cleanUid.length in 5..15) { "err_uid_invalid" }
      require(cleanMobile.length in 10..15) { "err_mobile_invalid" }

      val memberId = generateMemberId(cleanName, isOwner = false)
      val payload = mapOf(
        "userId" to uid,
        "memberId" to memberId,
        "displayName" to cleanName,
        "ign" to cleanIgn,
        "ffUid" to cleanUid,
        "mobileNumber" to cleanMobile,
        "email" to (user?.email ?: "").take(120),
        "role" to MemberRole.NORMAL.name,
        "requestedTier" to safeTier.name,
        "status" to MemberStatus.PENDING.name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("users").document(uid).set(payload).await()
      Result.success(memberId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: IllegalArgumentException) {
      Result.failure(e)
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateMemberByOwner(
    targetUid: String,
    status: MemberStatus,
    role: MemberRole,
  ): Result<Unit> {
    val path = "users/$targetUid"
    return try {
      requireUserId()
      val safeRole = if (role == MemberRole.VIP) MemberRole.VIP else MemberRole.NORMAL
      db.collection("users").document(targetUid).update(
        mapOf(
          "status" to status.name,
          "role" to safeRole.name,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteMemberByOwner(targetUid: String): Result<Unit> {
    val path = "users/$targetUid"
    return try {
      requireUserId()
      db.collection("users").document(targetUid).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun createMatch(
    title: String,
    mapName: String,
    mode: String,
    scheduleText: String,
    prizeLabel: String,
    maxSlots: Int,
    vipOnly: Boolean,
    roomId: String,
    roomPassword: String,
  ): Result<Unit> {
    var path = "room_matches"
    return try {
      val uid = requireUserId()
      val cleanTitle = title.trim().take(80)
      require(cleanTitle.length >= 2) { "err_fields_required" }
      val matchRef = db.collection("room_matches").document()
      path = matchRef.path
      val safeSlots = maxSlots.coerceIn(2, 100)
      val payload = mapOf(
        "title" to cleanTitle,
        "mapName" to mapName.trim().ifBlank { "Bermuda" }.take(40),
        "mode" to mode.trim().ifBlank { "Clash Squad" }.take(40),
        "scheduleText" to scheduleText.trim().ifBlank { "Tonight · 8:30 PM" }.take(60),
        "prizeLabel" to prizeLabel.trim().ifBlank { "Guild Glory" }.take(50),
        "maxSlots" to safeSlots,
        "visibility" to if (vipOnly) "VIP_ONLY" else "ALL",
        "credentialsUnlocked" to false,
        "joinedUids" to emptyList<String>(),
        "ownerId" to uid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      matchRef.set(payload).await()

      val secretsRef = matchRef.collection("secrets").document("credentials")
      secretsRef.set(
        mapOf(
          "roomId" to roomId.trim().take(40),
          "roomPassword" to roomPassword.trim().take(40),
          "ownerId" to uid,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: IllegalArgumentException) {
      Result.failure(e)
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun fetchRoomSecrets(matchId: String): Result<CloudRoomSecretsDoc> {
    val path = "room_matches/$matchId/secrets/credentials"
    return try {
      requireUserId()
      val snap = db.document(path).get().await()
      val doc = snap.toObject(CloudRoomSecretsDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?: CloudRoomSecretsDoc()
      Result.success(doc)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, path)
      Result.failure(e)
    }
  }

  suspend fun toggleMatchCredentials(matchId: String, unlocked: Boolean): Result<Unit> {
    val path = "room_matches/$matchId"
    return try {
      requireUserId()
      db.document(path).update(
        mapOf("credentialsUnlocked" to unlocked, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateRoomSecrets(matchId: String, roomId: String, roomPassword: String): Result<Unit> {
    val path = "room_matches/$matchId/secrets/credentials"
    return try {
      requireUserId()
      db.document(path).update(
        mapOf(
          "roomId" to roomId.trim().take(40),
          "roomPassword" to roomPassword.trim().take(40),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun joinOrLeaveMatch(matchId: String, join: Boolean): Result<Unit> {
    val path = "room_matches/$matchId"
    return try {
      val uid = requireUserId()
      val arrayOp = if (join) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
      db.document(path).update(
        mapOf("joinedUids" to arrayOp, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteMatch(matchId: String): Result<Unit> {
    val path = "room_matches/$matchId"
    return try {
      requireUserId()
      runCatching { db.document("$path/secrets/credentials").delete().await() }
      db.document(path).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun postAnnouncement(
    authorName: String,
    title: String,
    body: String,
    vipOnly: Boolean,
    pinned: Boolean,
  ): Result<Unit> {
    var path = "announcements"
    return try {
      val uid = requireUserId()
      val cleanTitle = title.trim().take(100)
      val cleanBody = body.trim().take(1000)
      require(cleanTitle.length >= 2 && cleanBody.length >= 2) { "err_fields_required" }
      val docRef = db.collection(path).document()
      path = docRef.path
      val payload = mapOf(
        "title" to cleanTitle,
        "body" to cleanBody,
        "audience" to if (vipOnly) NoticeAudience.VIP_ONLY.name else NoticeAudience.ALL.name,
        "pinned" to pinned,
        "authorName" to authorName.trim().ifBlank { "Owner" }.take(80),
        "authorId" to uid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: IllegalArgumentException) {
      Result.failure(e)
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteAnnouncement(id: String): Result<Unit> {
    val path = "announcements/$id"
    return try {
      requireUserId()
      db.document(path).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  private fun logFlowError(error: Throwable, operationType: OperationType, path: String, expectedUid: String) {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) return
    val toLog = firestoreError ?: (error as? Exception) ?: return
    if (auth.currentUser?.uid == expectedUid) {
      handleFirestoreError(toLog, operationType, path)
    }
  }

  private fun generateMemberId(name: String, isOwner: Boolean): String {
    val tag = name.uppercase().filter { it in 'A'..'Z' }.take(6).ifBlank { "PLAYER" }
    val num = 100 + secureRandom.nextInt(900)
    return if (isOwner) "FFI-OWN-$num" else "FFI-$tag-$num"
  }
}
