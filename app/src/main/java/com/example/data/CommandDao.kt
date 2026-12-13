package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandDao {
  @Query("SELECT * FROM command_history ORDER BY executedAt DESC LIMIT 100")
  fun observeHistory(): Flow<List<CommandHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHistory(entry: CommandHistoryEntity)

  @Query("DELETE FROM command_history WHERE command = :command")
  suspend fun deleteHistoryByCommand(command: String)

  @Query("DELETE FROM command_history")
  suspend fun clearHistory()

  @Query("SELECT * FROM command_bookmarks ORDER BY isPinned DESC, createdAt DESC")
  fun observeBookmarks(): Flow<List<BookmarkEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: BookmarkEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertBookmarks(bookmarks: List<BookmarkEntity>)

  @Update
  suspend fun updateBookmark(bookmark: BookmarkEntity)

  @Query("DELETE FROM command_bookmarks WHERE id = :id")
  suspend fun deleteBookmarkById(id: Long)

  @Query("SELECT COUNT(*) FROM command_bookmarks")
  suspend fun countBookmarks(): Int
}
