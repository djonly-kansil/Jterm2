package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "command_history")
data class CommandHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val command: String,
  val executedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "command_bookmarks")
data class BookmarkEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val command: String,
  val isPinned: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)
