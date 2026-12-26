package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudMemberDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val memberId: String = "",
  val displayName: String = "",
  val ign: String = "",
  val ffUid: String = "",
  val mobileNumber: String = "",
  val email: String = "",
  val role: String = MemberRole.NORMAL.name,
  val requestedTier: String = MemberRole.NORMAL.name,
  val status: String = MemberStatus.PENDING.name,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toProfile(): CloudMemberProfile = CloudMemberProfile(
    uid = userId.ifBlank { id },
    memberId = memberId,
    displayName = displayName,
    ign = ign,
    ffUid = ffUid,
    mobileNumber = mobileNumber,
    email = email,
    role = enumValues<MemberRole>().firstOrNull { it.name == role } ?: MemberRole.NORMAL,
    requestedTier = enumValues<MemberRole>().firstOrNull { it.name == requestedTier } ?: MemberRole.NORMAL,
    status = enumValues<MemberStatus>().firstOrNull { it.name == status } ?: MemberStatus.PENDING,
    createdAtMillis = createdAt?.toDate()?.time ?: 0L,
  )
}

@Keep
@IgnoreExtraProperties
data class CloudRoomMatchDoc(
  @DocumentId val id: String = "",
  val title: String = "",
  val mapName: String = "",
  val mode: String = "",
  val scheduleText: String = "",
  val prizeLabel: String = "",
  val maxSlots: Long = 8L,
  val visibility: String = "ALL",
  val credentialsUnlocked: Boolean = false,
  val joinedUids: List<String> = emptyList(),
  val ownerId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudRoomSecretsDoc(
  val roomId: String = "",
  val roomPassword: String = "",
  val ownerId: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudAnnouncementDoc(
  @DocumentId val id: String = "",
  val title: String = "",
  val body: String = "",
  val audience: String = NoticeAudience.ALL.name,
  val pinned: Boolean = false,
  val authorName: String = "",
  val authorId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toUi(): CloudAnnouncementUi = CloudAnnouncementUi(
    id = id,
    title = title,
    body = body,
    audience = enumValues<NoticeAudience>().firstOrNull { it.name == audience } ?: NoticeAudience.ALL,
    pinned = pinned,
    authorName = authorName,
    createdAtMillis = createdAt?.toDate()?.time ?: 0L,
  )
}

data class CloudMemberProfile(
  val uid: String,
  val memberId: String,
  val displayName: String,
  val ign: String,
  val ffUid: String,
  val mobileNumber: String,
  val email: String,
  val role: MemberRole,
  val requestedTier: MemberRole,
  val status: MemberStatus,
  val createdAtMillis: Long,
)

data class CloudRoomMatchUi(
  val id: String,
  val title: String,
  val mapName: String,
  val mode: String,
  val scheduleText: String,
  val prizeLabel: String,
  val maxSlots: Int,
  val joinedCount: Int,
  val joinedByMe: Boolean,
  val vipOnly: Boolean,
  val credentialsUnlocked: Boolean,
  val createdAtMillis: Long,
)

data class CloudAnnouncementUi(
  val id: String,
  val title: String,
  val body: String,
  val audience: NoticeAudience,
  val pinned: Boolean,
  val authorName: String,
  val createdAtMillis: Long,
)
