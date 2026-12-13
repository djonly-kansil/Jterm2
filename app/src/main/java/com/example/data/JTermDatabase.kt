package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [CommandHistoryEntity::class, BookmarkEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class JTermDatabase : RoomDatabase() {
  abstract fun commandDao(): CommandDao

  companion object {
    @Volatile
    private var instance: JTermDatabase? = null

    fun getInstance(context: Context): JTermDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                JTermDatabase::class.java,
                "jterm_database",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
