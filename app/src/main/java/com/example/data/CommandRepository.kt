package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.jtermDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "jterm_preferences"
)

data class TerminalPreferences(
  val fontSizeSp: Int = 13,
  val autoScroll: Boolean = true,
  val lastHost: String = "127.0.0.1",
  val lastPort: String = "",
  val hasCompletedPairing: Boolean = false,
)

class TerminalPreferencesRepository(context: Context) {

  private val dataStore = context.applicationContext.jtermDataStore

  val preferences: Flow<TerminalPreferences> =
    dataStore.data.map { prefs ->
      TerminalPreferences(
        fontSizeSp = prefs[KEY_FONT_SIZE] ?: 13,
        autoScroll = prefs[KEY_AUTO_SCROLL] ?: true,
        lastHost = prefs[KEY_LAST_HOST] ?: "127.0.0.1",
        lastPort = prefs[KEY_LAST_PORT] ?: "",
        hasCompletedPairing = prefs[KEY_HAS_PAIRED] ?: false,
      )
    }

  suspend fun updateFontSize(sizeSp: Int) {
    dataStore.edit { it[KEY_FONT_SIZE] = sizeSp.coerceIn(10, 22) }
  }

  suspend fun updateAutoScroll(enabled: Boolean) {
    dataStore.edit { it[KEY_AUTO_SCROLL] = enabled }
  }

  suspend fun saveLastEndpoint(host: String, port: Int) {
    dataStore.edit {
      it[KEY_LAST_HOST] = host
      it[KEY_LAST_PORT] = port.toString()
    }
  }

  suspend fun markPaired() {
    dataStore.edit { it[KEY_HAS_PAIRED] = true }
  }

  private companion object {
    val KEY_FONT_SIZE = intPreferencesKey("font_size_sp")
    val KEY_AUTO_SCROLL = booleanPreferencesKey("auto_scroll")
    val KEY_LAST_HOST = stringPreferencesKey("last_host")
    val KEY_LAST_PORT = stringPreferencesKey("last_port")
    val KEY_HAS_PAIRED = booleanPreferencesKey("has_completed_pairing")
  }
}

class CommandRepository(private val dao: CommandDao) {

  val history: Flow<List<CommandHistoryEntity>> = dao.observeHistory()
  val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()

  suspend fun ensureDefaultBookmarks() {
    if (dao.countBookmarks() == 0) {
      dao.insertBookmarks(
        listOf(
          BookmarkEntity(
            title = "Paket Pihak Ketiga",
            command = "pm list packages -3",
            isPinned = true,
          ),
          BookmarkEntity(
            title = "Info Sistem & Model",
            command = "getprop ro.product.model && getprop ro.build.version.release",
            isPinned = true,
          ),
          BookmarkEntity(
            title = "Logcat Error Terbaru",
            command = "logcat *:E -d | tail -n 50",
            isPinned = false,
          ),
          BookmarkEntity(
            title = "Ukuran & DPI Layar",
            command = "wm size && wm density",
            isPinned = false,
          ),
          BookmarkEntity(
            title = "Proses Berjalan",
            command = "ps -A | head -n 30",
            isPinned = false,
          ),
        )
      )
    }
  }

  suspend fun recordCommand(command: String) {
    val trimmed = command.trim()
    if (trimmed.isEmpty()) return
    dao.deleteHistoryByCommand(trimmed)
    dao.insertHistory(CommandHistoryEntity(command = trimmed))
  }

  suspend fun clearHistory() {
    dao.clearHistory()
  }

  suspend fun saveBookmark(title: String, command: String, isPinned: Boolean = false) {
    val cleanTitle = title.trim().ifEmpty { command.trim().take(28) }
    val cleanCmd = command.trim()
    if (cleanCmd.isEmpty()) return
    dao.insertBookmark(BookmarkEntity(title = cleanTitle, command = cleanCmd, isPinned = isPinned))
  }

  suspend fun togglePin(bookmark: BookmarkEntity) {
    dao.updateBookmark(bookmark.copy(isPinned = !bookmark.isPinned))
  }

  suspend fun deleteBookmark(id: Long) {
    dao.deleteBookmarkById(id)
  }
}
