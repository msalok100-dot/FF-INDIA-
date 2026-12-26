package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
  @Query("SELECT * FROM members ORDER BY CASE status WHEN 'PENDING' THEN 0 WHEN 'APPROVED' THEN 1 WHEN 'SUSPENDED' THEN 2 ELSE 3 END, updatedAt DESC")
  fun observeAllMembers(): Flow<List<MemberEntity>>

  @Query("SELECT COUNT(*) FROM members WHERE role = 'OWNER'")
  fun observeOwnerCount(): Flow<Int>

  @Query("SELECT COUNT(*) FROM members WHERE role = 'OWNER'")
  suspend fun getOwnerCount(): Int

  @Query("SELECT * FROM members WHERE UPPER(memberId) = UPPER(:identifier) OR mobileNumber = :identifier LIMIT 1")
  suspend fun findByIdentifier(identifier: String): MemberEntity?

  @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
  suspend fun findById(id: Long): MemberEntity?

  @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
  fun observeById(id: Long): Flow<MemberEntity?>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertMember(member: MemberEntity): Long

  @Query("UPDATE members SET status = :status, role = :role, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updateStatusAndRole(id: Long, status: String, role: String, updatedAt: Long)

  @Query("UPDATE members SET passwordHash = :passwordHash, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updatePassword(id: Long, passwordHash: String, updatedAt: Long)

  @Query("UPDATE members SET note = :note, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updateNote(id: Long, note: String, updatedAt: Long)

  @Query("DELETE FROM members WHERE id = :id AND role != 'OWNER'")
  suspend fun deleteNonOwner(id: Long)
}

@Dao
interface RoomMatchDao {
  @Query("SELECT * FROM room_matches ORDER BY createdAt DESC")
  fun observeAllMatches(): Flow<List<RoomMatchEntity>>

  @Query("SELECT * FROM match_registrations")
  fun observeAllRegistrations(): Flow<List<MatchRegistrationEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertMatch(match: RoomMatchEntity): Long

  @Query("UPDATE room_matches SET credentialsUnlocked = :unlocked WHERE id = :matchId")
  suspend fun setCredentialsUnlocked(matchId: Long, unlocked: Boolean)

  @Query("UPDATE room_matches SET roomId = :roomId, roomPassword = :roomPassword WHERE id = :matchId")
  suspend fun updateCredentials(matchId: Long, roomId: String, roomPassword: String)

  @Query("DELETE FROM room_matches WHERE id = :matchId")
  suspend fun deleteMatch(matchId: Long)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun joinMatch(registration: MatchRegistrationEntity): Long

  @Query("DELETE FROM match_registrations WHERE matchId = :matchId AND memberDbId = :memberDbId")
  suspend fun leaveMatch(matchId: Long, memberDbId: Long)

  @Query("SELECT COUNT(*) FROM match_registrations WHERE matchId = :matchId")
  suspend fun getSlotCount(matchId: Long): Int

  @Query("SELECT * FROM room_matches WHERE id = :matchId LIMIT 1")
  suspend fun findMatchById(matchId: Long): RoomMatchEntity?
}

@Dao
interface AnnouncementDao {
  @Query("SELECT * FROM announcements ORDER BY isPinned DESC, createdAt DESC")
  fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long

  @Query("DELETE FROM announcements WHERE id = :id")
  suspend fun deleteAnnouncement(id: Long)
}
