package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.JTermViewModel
import com.example.ui.TerminalScreen
import com.example.ui.theme.JTermTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

  private val viewModel: JTermViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      JTermTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val discoveryState by viewModel.discoveryState.collectAsStateWithLifecycle()
        val preferences by viewModel.preferences.collectAsStateWithLifecycle()
        val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
        val history by viewModel.history.collectAsStateWithLifecycle()

        var hasNotifPermission by remember { mutableStateOf(checkNotificationPermission()) }

        val notificationPermissionLauncher =
          rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            hasNotifPermission = granted
          }

        val exportDocumentLauncher =
          rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/plain")
          ) { uri ->
            if (uri != null) {
              viewModel.exportLogToUri(uri)
            }
          }

        LaunchedEffect(Unit) {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
          }
        }

        TerminalScreen(
          uiState = uiState,
          discoveryState = discoveryState,
          preferences = preferences,
          bookmarks = bookmarks,
          history = history,
          hasNotificationPermission = hasNotifPermission,
          onRequestNotificationPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
          },
          onStartDiscovery = viewModel::startDiscoveryAndAutoPair,
          onStopDiscovery = viewModel::stopDiscovery,
          onPairManual = viewModel::pairManually,
          onConnectManual = viewModel::connectManually,
          onAutoConnect = viewModel::connectUsingDiscoveryOrAuto,
          onDisconnect = viewModel::disconnectSession,
          onCommandInputChange = viewModel::updateCommandInput,
          onSendCommand = viewModel::sendCurrentCommand,
          onExecuteCommand = viewModel::executeCommand,
          onInsertCommand = viewModel::insertCommandToInput,
          onQuickKey = viewModel::sendSpecialKey,
          onCtrlShortcut = viewModel::handleCtrlCharacter,
          onSaveBookmark = viewModel::saveBookmark,
          onTogglePinBookmark = viewModel::togglePinBookmark,
          onDeleteBookmark = viewModel::deleteBookmark,
          onClearHistory = viewModel::clearHistory,
          onClearTerminal = viewModel::clearTerminal,
          onAdjustFontSize = viewModel::adjustFontSize,
          onToggleAutoScroll = viewModel::toggleAutoScroll,
          onShareLog = {
            val logText = viewModel.buildPlainLogText()
            val sendIntent =
              Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "JTerm Shell Log")
                putExtra(Intent.EXTRA_TEXT, logText)
              }
            startActivity(Intent.createChooser(sendIntent, "Bagikan Log JTerm"))
          },
          onExportLog = {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            exportDocumentLauncher.launch("jterm_log_$stamp.txt")
          },
          onConsumeSnackbar = viewModel::consumeSnackbar,
          onShowSnackbar = viewModel::showSnackbar,
          onBuildPlainLog = viewModel::buildPlainLogText,
          onPasteToPrompt = viewModel::pasteToPrompt,
          onToggleSelectionMode = viewModel::toggleSelectionMode,
          onExitSelectionMode = viewModel::exitSelectionMode,
          onToggleBlockSelection = viewModel::toggleBlockSelection,
          onBuildSelectedLog = viewModel::buildSelectedBlocksText,
          onCompleteSelectedCopy = viewModel::completeSelectedCopy,
        )
      }
    }
  }

  private fun checkNotificationPermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }
}
