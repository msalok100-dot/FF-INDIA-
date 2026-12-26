package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class MemberRole {
  NORMAL,
  VIP,
  OWNER,
}

enum class MemberStatus {
  PENDING,
  APPROVED,
  REJECTED,
  SUSPENDED,
}

enum class NoticeAudience {
  ALL,
  VIP_ONLY,
}

@Entity(
  tableName = "members",
  indices = [
    Index(value = ["memberId"], unique = true),
    Index(value = ["mobileNumber"], unique = true),
  ],
)
data class MemberEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val memberId: String,
  val fullName: String,
  val ign: String,
  val ffUid: String,
  val mobileNumber: String,
  val passwordHash: String,
  val role: String, // MemberRole.name
  val requestedTier: String, // MemberRole.name (NORMAL or VIP)
  val status: String, // MemberStatus.name
  val note: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "room_matches")
data class RoomMatchEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val mapName: String,
  val mode: String,
  val scheduleText: String,
  val prizeLabel: String,
  val maxSlots: Int,
  val vipOnly: Boolean,
  val roomId: String,
  val roomPassword: String,
  val credentialsUnlocked: Boolean,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "match_registrations",
  foreignKeys = [
    ForeignKey(
      entity = RoomMatchEntity::class,
      parentColumns = ["id"],
      childColumns = ["matchId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = MemberEntity::class,
      parentColumns = ["id"],
      childColumns = ["memberDbId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [
    Index(value = ["matchId", "memberDbId"], unique = true),
    Index(value = ["memberDbId"]),
  ],
)
data class MatchRegistrationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val matchId: Long,
  val memberDbId: Long,
  val joinedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val body: String,
  val audience: String, // NoticeAudience.name
  val isPinned: Boolean,
  val authorName: String,
  val createdAt: Long = System.currentTimeMillis(),
)

/**
 * UI-safe projection that intentionally omits passwordHash.
 */
data class MemberProfile(
  val id: Long,
  val memberId: String,
  val fullName: String,
  val ign: String,
  val ffUid: String,
  val mobileNumber: String,
  val role: MemberRole,
  val requestedTier: MemberRole,
  val status: MemberStatus,
  val note: String,
  val createdAt: Long,
  val updatedAt: Long,
)

fun MemberEntity.toProfile(): MemberProfile = MemberProfile(
  id = id,
  memberId = memberId,
  fullName = fullName,
  ign = ign,
  ffUid = ffUid,
  mobileNumber = mobileNumber,
  role = runCatching { MemberRole.valueOf(role) }.getOrDefault(MemberRole.NORMAL),
  requestedTier = runCatching { MemberRole.valueOf(requestedTier) }.getOrDefault(MemberRole.NORMAL),
  status = runCatching { MemberStatus.valueOf(status) }.getOrDefault(MemberStatus.PENDING),
  note = note,
  createdAt = createdAt,
  updatedAt = updatedAt,
)

data class RoomMatchUi(
  val id: Long,
  val title: String,
  val mapName: String,
  val mode: String,
  val scheduleText: String,
  val prizeLabel: String,
  val maxSlots: Int,
  val joinedCount: Int,
  val isJoinedByMe: Boolean,
  val vipOnly: Boolean,
  val roomId: String,
  val roomPassword: String,
  val credentialsUnlocked: Boolean,
  val createdAt: Long,
)

data class AnnouncementUi(
  val id: Long,
  val title: String,
  val body: String,
  val audience: NoticeAudience,
  val isPinned: Boolean,
  val authorName: String,
  val createdAt: Long,
)

fun AnnouncementEntity.toUi(): AnnouncementUi = AnnouncementUi(
  id = id,
  title = title,
  body = body,
  audience = runCatching { NoticeAudience.valueOf(audience) }.getOrDefault(NoticeAudience.ALL),
  isPinned = isPinned,
  authorName = authorName,
  createdAt = createdAt,
)
