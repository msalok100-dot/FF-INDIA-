package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    MemberEntity::class,
    RoomMatchEntity::class,
    MatchRegistrationEntity::class,
    AnnouncementEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun memberDao(): MemberDao
  abstract fun roomMatchDao(): RoomMatchDao
  abstract fun announcementDao(): AnnouncementDao

  companion object {
    @Volatile
    private var instance: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "ff_india_portal.db",
        ).build().also { instance = it }
      }
    }
  }
}
