package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SubdirectoryArrowLeft
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookmarkEntity
import com.example.data.CommandHistoryEntity
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnippetsHistorySheet(
  bookmarks: List<BookmarkEntity>,
  history: List<CommandHistoryEntity>,
  onRunCommand: (String) -> Unit,
  onInsertCommand: (String) -> Unit,
  onSaveBookmark: (title: String, command: String) -> Unit,
  onTogglePinBookmark: (BookmarkEntity) -> Unit,
  onDeleteBookmark: (Long) -> Unit,
  onClearHistory: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var showAddDialog by rememberSaveable { mutableStateOf(false) }
  var newTitle by rememberSaveable { mutableStateOf("") }
  var newCommand by rememberSaveable { mutableStateOf("") }

  val filteredBookmarks =
    remember(bookmarks, searchQuery) {
      if (searchQuery.isBlank()) bookmarks
      else {
        bookmarks.filter {
          it.title.contains(searchQuery, ignoreCase = true) ||
            it.command.contains(searchQuery, ignoreCase = true)
        }
      }
    }

  val filteredHistory =
    remember(history, searchQuery) {
      if (searchQuery.isBlank()) history
      else history.filter { it.command.contains(searchQuery, ignoreCase = true) }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .navigationBarsPadding()
          .padding(bottom = 16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Snippet & Riwayat Perintah",
          style = MaterialTheme.typography.titleLarge,
        )
        if (selectedTab == 0) {
          Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.testTag("add_bookmark_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text("Tambah")
          }
        } else if (history.isNotEmpty()) {
          TextButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("clear_history_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text("Hapus Semua")
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Cari perintah atau snippet…") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Cari") },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("snippet_search_input"),
      )

      Spacer(Modifier.height(10.dp))

      PrimaryTabRow(selectedTabIndex = selectedTab) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Bookmark (${filteredBookmarks.size})") },
          icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
          modifier = Modifier.testTag("tab_bookmarks"),
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Riwayat (${filteredHistory.size})") },
          icon = { Icon(Icons.Rounded.History, contentDescription = null) },
          modifier = Modifier.testTag("tab_history"),
        )
      }

      Spacer(Modifier.height(10.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().height(360.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (selectedTab == 0) {
          if (filteredBookmarks.isEmpty()) {
            item {
              EmptySheetState(
                icon = Icons.Outlined.BookmarkBorder,
                message = "Belum ada bookmark perintah yang cocok.",
              )
            }
          } else {
            items(filteredBookmarks, key = { it.id }) { bookmark ->
              BookmarkCard(
                bookmark = bookmark,
                onRun = {
                  onRunCommand(bookmark.command)
                  onDismiss()
                },
                onInsert = {
                  onInsertCommand(bookmark.command)
                  onDismiss()
                },
                onTogglePin = { onTogglePinBookmark(bookmark) },
                onDelete = { onDeleteBookmark(bookmark.id) },
              )
            }
          }
        } else {
          if (filteredHistory.isEmpty()) {
            item {
              EmptySheetState(
                icon = Icons.Rounded.History,
                message = "Belum ada riwayat perintah yang dijalankan.",
              )
            }
          } else {
            items(filteredHistory, key = { it.id }) { item ->
              HistoryCard(
                entry = item,
                onRun = {
                  onRunCommand(item.command)
                  onDismiss()
                },
                onInsert = {
                  onInsertCommand(item.command)
                  onDismiss()
                },
                onBookmark = {
                  newTitle = item.command.take(28)
                  newCommand = item.command
                  showAddDialog = true
                },
              )
            }
          }
        }
      }
    }
  }

  if (showAddDialog) {
    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("Simpan Bookmark Perintah") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = newTitle,
            onValueChange = { newTitle = it },
            label = { Text("Nama Snippet") },
            placeholder = { Text("Contoh: Cek Paket Aktif") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("bookmark_title_input"),
          )
          OutlinedTextField(
            value = newCommand,
            onValueChange = { newCommand = it },
            label = { Text("Perintah Shell") },
            placeholder = { Text("pm list packages -e") },
            textStyle =
              MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            modifier = Modifier.fillMaxWidth().testTag("bookmark_command_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newCommand.isNotBlank()) {
              onSaveBookmark(newTitle, newCommand)
              newTitle = ""
              newCommand = ""
              showAddDialog = false
            }
          },
          modifier = Modifier.testTag("confirm_save_bookmark_button"),
        ) {
          Text("Simpan")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) { Text("Batal") }
      },
    )
  }
}

@Composable
private fun BookmarkCard(
  bookmark: BookmarkEntity,
  onRun: () -> Unit,
  onInsert: () -> Unit,
  onTogglePin: () -> Unit,
  onDelete: () -> Unit,
) {
  ElevatedCard(
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
      ),
    modifier = Modifier.fillMaxWidth().testTag("bookmark_card_${bookmark.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = bookmark.title,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = bookmark.command,
          style =
            MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
          color = MaterialTheme.colorScheme.primary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(onClick = onTogglePin) {
        Icon(
          imageVector = if (bookmark.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
          contentDescription = if (bookmark.isPinned) "Lepas pin" else "Sematkan",
          tint =
            if (bookmark.isPinned) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      IconButton(onClick = onInsert) {
        Icon(
          imageVector = Icons.Rounded.SubdirectoryArrowLeft,
          contentDescription = "Sisipkan perintah",
        )
      }

      FilledTonalIconButton(onClick = onRun) {
        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = "Jalankan perintah")
      }

      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.Delete,
          contentDescription = "Hapus bookmark",
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Composable
private fun HistoryCard(
  entry: CommandHistoryEntity,
  onRun: () -> Unit,
  onInsert: () -> Unit,
  onBookmark: () -> Unit,
) {
  ElevatedCard(
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
      ),
    modifier = Modifier.fillMaxWidth().testTag("history_card_${entry.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = entry.command,
        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )

      IconButton(onClick = onBookmark) {
        Icon(
          imageVector = Icons.Outlined.BookmarkBorder,
          contentDescription = "Simpan ke bookmark",
        )
      }

      IconButton(onClick = onInsert) {
        Icon(
          imageVector = Icons.Rounded.SubdirectoryArrowLeft,
          contentDescription = "Sisipkan perintah",
        )
      }

      FilledTonalIconButton(onClick = onRun) {
        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = "Jalankan perintah")
      }
    }
  }
}

@Composable
private fun EmptySheetState(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  message: String,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(36.dp),
    )
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
