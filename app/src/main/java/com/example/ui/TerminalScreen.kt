package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.adb.AnsiTerminalParser
import com.example.adb.MdnsDiscoveryState
import com.example.data.BookmarkEntity
import com.example.data.CommandHistoryEntity
import com.example.data.TerminalPreferences
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTerminalColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalScreen(
  uiState: JTermUiState,
  discoveryState: MdnsDiscoveryState,
  preferences: TerminalPreferences,
  bookmarks: List<BookmarkEntity>,
  history: List<CommandHistoryEntity>,
  hasNotificationPermission: Boolean,
  onRequestNotificationPermission: () -> Unit,
  onStartDiscovery: () -> Unit,
  onStopDiscovery: () -> Unit,
  onPairManual: (String, String, String) -> Unit,
  onConnectManual: (String, String) -> Unit,
  onAutoConnect: () -> Unit,
  onDisconnect: () -> Unit,
  onCommandInputChange: (String) -> Unit,
  onSendCommand: () -> Unit,
  onExecuteCommand: (String) -> Unit,
  onInsertCommand: (String) -> Unit,
  onQuickKey: (QuickKey) -> Unit,
  onCtrlShortcut: (Char) -> Unit,
  onSaveBookmark: (String, String) -> Unit,
  onTogglePinBookmark: (BookmarkEntity) -> Unit,
  onDeleteBookmark: (Long) -> Unit,
  onClearHistory: () -> Unit,
  onClearTerminal: () -> Unit,
  onAdjustFontSize: (Int) -> Unit,
  onToggleAutoScroll: () -> Unit,
  onShareLog: () -> Unit,
  onExportLog: () -> Unit,
  onConsumeSnackbar: () -> Unit,
  onShowSnackbar: (String) -> Unit,
  onBuildPlainLog: () -> String,
  onPasteToPrompt: (String?) -> Unit,
  onToggleSelectionMode: () -> Unit,
  onExitSelectionMode: () -> Unit,
  onToggleBlockSelection: (Long) -> Unit,
  onBuildSelectedLog: () -> String,
  onCompleteSelectedCopy: (Int) -> Unit,
) {
  val terminalColors = LocalTerminalColors.current
  val snackbarHostState = remember { SnackbarHostState() }
  val clipboardManager = LocalClipboardManager.current
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val promptFocusRequester = remember { FocusRequester() }
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  var showPairingSheet by rememberSaveable { mutableStateOf(false) }
  var showSnippetsSheet by rememberSaveable { mutableStateOf(false) }
  var showOverflowMenu by rememberSaveable { mutableStateOf(false) }

  var promptFieldValue by remember {
    mutableStateOf(
      TextFieldValue(
        text = uiState.commandInput,
        selection = TextRange(uiState.commandInput.length),
      )
    )
  }

  LaunchedEffect(uiState.commandInput) {
    if (promptFieldValue.text != uiState.commandInput) {
      promptFieldValue =
        TextFieldValue(
          text = uiState.commandInput,
          selection = TextRange(uiState.commandInput.length),
        )
    }
  }

  BackHandler(enabled = uiState.isSelectionMode) {
    onExitSelectionMode()
  }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      onConsumeSnackbar()
    }
  }

  val sessionBlocks = remember(uiState.lines) { groupSessionBlocks(uiState.lines) }
  val totalListCount = if (uiState.isSelectionMode) sessionBlocks.size else uiState.lines.size + 1

  LaunchedEffect(uiState.lines.size, preferences.autoScroll, uiState.isSelectionMode) {
    if (preferences.autoScroll && !uiState.isSelectionMode && totalListCount > 0) {
      listState.animateScrollToItem(totalListCount - 1)
    }
  }

  val showJumpToBottom by remember(totalListCount) {
    derivedStateOf {
      val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
      totalListCount > 5 && lastVisible < totalListCount - 2
    }
  }

  fun focusInlinePrompt() {
    if (!uiState.isSelectionMode) {
      runCatching {
        promptFocusRequester.requestFocus()
        keyboardController?.show()
      }
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StatusIndicatorDot(uiState.connectionStatus)
            Column {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
              )
              Text(
                text = statusSubtitle(uiState.connectionStatus),
                style =
                  MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        actions = {
          IconButton(
            onClick = { showPairingSheet = true },
            modifier = Modifier.testTag("open_pairing_sheet_button"),
          ) {
            Icon(
              imageVector = JTermIcons.WifiTethering,
              contentDescription = "Wireless Debugging & Pairing",
              tint =
                if (uiState.connectionStatus is ConnectionStatus.Connected) {
                  terminalColors.connectedDot
                } else {
                  MaterialTheme.colorScheme.primary
                },
            )
          }

          IconButton(
            onClick = { showSnippetsSheet = true },
            modifier = Modifier.testTag("open_snippets_sheet_button"),
          ) {
            Icon(
              imageVector = JTermIcons.Bookmark,
              contentDescription = stringResource(R.string.action_bookmarks),
            )
          }

          Box {
            IconButton(
              onClick = { showOverflowMenu = true },
              modifier = Modifier.testTag("terminal_overflow_menu_button"),
            ) {
              Icon(imageVector = Icons.Rounded.MoreVert, contentDescription = "Menu lainnya")
            }

            DropdownMenu(
              expanded = showOverflowMenu,
              onDismissRequest = { showOverflowMenu = false },
            ) {
              DropdownMenuItem(
                text = { Text(stringResource(R.string.action_share_log)) },
                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  onShareLog()
                },
              )
              DropdownMenuItem(
                text = { Text(stringResource(R.string.action_export_log)) },
                leadingIcon = { Icon(JTermIcons.Download, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  onExportLog()
                },
              )
              DropdownMenuItem(
                text = { Text("Perbesar Font (${preferences.fontSizeSp}sp)") },
                leadingIcon = { Icon(JTermIcons.TextIncrease, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  onAdjustFontSize(+1)
                },
              )
              DropdownMenuItem(
                text = { Text("Perkecil Font (${preferences.fontSizeSp}sp)") },
                leadingIcon = { Icon(JTermIcons.TextDecrease, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  onAdjustFontSize(-1)
                },
              )
              DropdownMenuItem(
                text = {
                  Text(if (preferences.autoScroll) "Auto-scroll: Aktif" else "Auto-scroll: Mati")
                },
                leadingIcon = { Icon(JTermIcons.ArrowDownward, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  onToggleAutoScroll()
                },
              )
              DropdownMenuItem(
                text = { Text(stringResource(R.string.action_clear_log)) },
                leadingIcon = { Icon(JTermIcons.CleaningServices, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  onClearTerminal()
                },
              )
              if (uiState.connectionStatus is ConnectionStatus.Connected) {
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.action_disconnect)) },
                  leadingIcon = { Icon(JTermIcons.LinkOff, contentDescription = null) },
                  onClick = {
                    showOverflowMenu = false
                    onDisconnect()
                  },
                )
              }
            }
          }
        },
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding().navigationBarsPadding()
    ) {
      val isWideLayout = maxWidth >= 840.dp

      Row(modifier = Modifier.fillMaxSize()) {
        if (isWideLayout) {
          SideQuickPane(
            connectionStatus = uiState.connectionStatus,
            pinnedBookmarks = bookmarks.filter { it.isPinned }.ifEmpty { bookmarks.take(4) },
            onOpenPairing = { showPairingSheet = true },
            onStartDiscovery = onStartDiscovery,
            onRunCommand = onExecuteCommand,
            modifier = Modifier.width(290.dp).fillMaxHeight().padding(start = 12.dp, top = 8.dp),
          )
        }

        Column(
          modifier = Modifier.weight(1f).fillMaxHeight(),
        ) {
          TopClipboardActionBar(
            isSelectionMode = uiState.isSelectionMode,
            selectedCount = uiState.selectedBlockIds.size,
            onPaste = {
              val clipText = clipboardManager.getText()?.text
              onPasteToPrompt(clipText)
              focusInlinePrompt()
            },
            onSelectOrCopy = {
              if (uiState.isSelectionMode && uiState.selectedBlockIds.isNotEmpty()) {
                val selectedText = onBuildSelectedLog()
                if (selectedText.isNotEmpty()) {
                  clipboardManager.setText(AnnotatedString(selectedText))
                  onCompleteSelectedCopy(uiState.selectedBlockIds.size)
                }
              } else {
                focusManager.clearFocus()
                keyboardController?.hide()
                onToggleSelectionMode()
              }
            },
            onCancelSelection = onExitSelectionMode,
            onCopyAll = {
              val fullLog = onBuildPlainLog()
              if (fullLog.isBlank()) {
                onShowSnackbar("Terminal masih kosong.")
              } else {
                clipboardManager.setText(AnnotatedString(fullLog))
                onShowSnackbar("Semua sesi disalin ke clipboard.")
              }
            },
          )

          AnimatedVisibility(
            visible = uiState.connectionStatus !is ConnectionStatus.Connected && !isWideLayout
          ) {
            ConnectionActionBanner(
              status = uiState.connectionStatus,
              hasPairedOnce = preferences.hasCompletedPairing,
              onStartDiscovery = onStartDiscovery,
              onStopDiscovery = onStopDiscovery,
              onAutoConnect = onAutoConnect,
              onOpenManual = { showPairingSheet = true },
            )
          }

          Box(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(terminalColors.canvasBackground)
                .border(
                  width = 1.dp,
                  color =
                    if (uiState.isSelectionMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.outlineVariant,
                  shape = RoundedCornerShape(16.dp),
                )
                .clickable(
                  enabled = !uiState.isSelectionMode,
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = { focusInlinePrompt() },
                )
          ) {
            if (uiState.isSelectionMode) {
              Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text =
                      if (uiState.selectedBlockIds.isEmpty()) {
                        "Ketuk sesi di bawah untuk memilih, lalu tekan Copy."
                      } else {
                        "${uiState.selectedBlockIds.size} sesi dipilih — ketuk Copy di atas."
                      },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }

                LazyColumn(
                  state = listState,
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f).fillMaxWidth().testTag("terminal_selection_list"),
                ) {
                  items(sessionBlocks, key = { it.id }) { block ->
                    SelectableSessionBlockCard(
                      block = block,
                      isSelected = block.id in uiState.selectedBlockIds,
                      fontSizeSp = preferences.fontSizeSp,
                      onToggle = { onToggleBlockSelection(block.id) },
                    )
                  }
                }
              }
            } else {
              SelectionContainer {
                LazyColumn(
                  state = listState,
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                  modifier = Modifier.fillMaxSize().testTag("terminal_output_list"),
                ) {
                  items(uiState.lines, key = { it.id }) { line ->
                    TerminalOutputRow(
                      line = line,
                      fontSizeSp = preferences.fontSizeSp,
                    )
                  }

                  item(key = "inline_terminal_prompt") {
                    InlineTerminalPromptRow(
                      value = promptFieldValue,
                      fontSizeSp = preferences.fontSizeSp,
                      focusRequester = promptFocusRequester,
                      onValueChange = { next ->
                        promptFieldValue = next
                        onCommandInputChange(next.text)
                      },
                      onSend = {
                        onSendCommand()
                        coroutineScope.launch {
                          if (uiState.lines.isNotEmpty()) {
                            listState.animateScrollToItem(uiState.lines.size)
                          }
                        }
                      },
                    )
                  }
                }
              }
            }

            if (showJumpToBottom) {
              SmallFloatingActionButton(
                onClick = {
                  coroutineScope.launch {
                    if (totalListCount > 0) {
                      listState.animateScrollToItem(totalListCount - 1)
                    }
                  }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier =
                  Modifier.align(Alignment.BottomEnd).padding(12.dp).testTag("scroll_bottom_fab"),
              ) {
                Icon(
                  imageVector = JTermIcons.ArrowDownward,
                  contentDescription = "Gulir ke bawah",
                )
              }
            }
          }

          if (!uiState.isSelectionMode) {
            AnimatedVisibility(visible = uiState.isCtrlActive) {
              CtrlShortcutsRow(onCtrlShortcut = onCtrlShortcut)
            }

            QuickKeysToolbar(
              isCtrlActive = uiState.isCtrlActive,
              onQuickKey = { key ->
                onQuickKey(key)
                focusInlinePrompt()
              },
            )
          }
        }
      }
    }
  }

  if (showPairingSheet) {
    PairingSheet(
      connectionStatus = uiState.connectionStatus,
      discoveryState = discoveryState,
      lastHost = preferences.lastHost,
      lastPort = preferences.lastPort,
      hasNotificationPermission = hasNotificationPermission,
      onRequestNotificationPermission = onRequestNotificationPermission,
      onStartDiscovery = onStartDiscovery,
      onStopDiscovery = onStopDiscovery,
      onPairManual = onPairManual,
      onConnectManual = onConnectManual,
      onAutoConnect = onAutoConnect,
      onDismiss = { showPairingSheet = false },
    )
  }

  if (showSnippetsSheet) {
    SnippetsHistorySheet(
      bookmarks = bookmarks,
      history = history,
      onRunCommand = onExecuteCommand,
      onInsertCommand = { cmd ->
        onInsertCommand(cmd)
        focusInlinePrompt()
      },
      onSaveBookmark = onSaveBookmark,
      onTogglePinBookmark = onTogglePinBookmark,
      onDeleteBookmark = onDeleteBookmark,
      onClearHistory = onClearHistory,
      onDismiss = { showSnippetsSheet = false },
    )
  }
}

@Composable
private fun TopClipboardActionBar(
  isSelectionMode: Boolean,
  selectedCount: Int,
  onPaste: () -> Unit,
  onSelectOrCopy: () -> Unit,
  onCancelSelection: () -> Unit,
  onCopyAll: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CompactActionChip(
          label = stringResource(R.string.action_paste),
          icon = JTermIcons.ContentPaste,
          highlighted = false,
          onClick = onPaste,
          modifier = Modifier.testTag("top_paste_button"),
        )

        val isCopyReady = isSelectionMode && selectedCount > 0
        CompactActionChip(
          label =
            if (isCopyReady) "${stringResource(R.string.action_copy)} ($selectedCount)"
            else stringResource(R.string.action_select),
          icon = if (isCopyReady) JTermIcons.ContentCopy else JTermIcons.SelectAll,
          highlighted = isSelectionMode,
          emphasized = isCopyReady,
          onClick = onSelectOrCopy,
          modifier = Modifier.testTag("top_select_copy_button"),
        )

        if (isSelectionMode) {
          Surface(
            onClick = onCancelSelection,
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("cancel_selection_button"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Batal pilih sesi",
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        CompactActionChip(
          label = stringResource(R.string.action_copy_all),
          icon = JTermIcons.ContentCopy,
          highlighted = false,
          onClick = onCopyAll,
          modifier = Modifier.testTag("top_copy_all_button"),
        )
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    }
  }
}

@Composable
private fun CompactActionChip(
  label: String,
  icon: ImageVector,
  highlighted: Boolean,
  emphasized: Boolean = false,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerColor =
    when {
      emphasized -> MaterialTheme.colorScheme.primary
      highlighted -> MaterialTheme.colorScheme.primaryContainer
      else -> MaterialTheme.colorScheme.surfaceContainer
    }
  val contentColor =
    when {
      emphasized -> MaterialTheme.colorScheme.onPrimary
      highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
      else -> MaterialTheme.colorScheme.onSurface
    }
  val borderColor =
    if (highlighted || emphasized) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outlineVariant

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = containerColor,
    contentColor = contentColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontWeight = if (emphasized || highlighted) FontWeight.SemiBold else FontWeight.Medium
          ),
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun InlineTerminalPromptRow(
  value: TextFieldValue,
  fontSizeSp: Int,
  focusRequester: FocusRequester,
  onValueChange: (TextFieldValue) -> Unit,
  onSend: () -> Unit,
) {
  val terminalColors = LocalTerminalColors.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(top = 6.dp, bottom = 12.dp)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { runCatching { focusRequester.requestFocus() } },
        ),
  ) {
    Text(
      text = "$ ",
      style =
        TextStyle(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = fontSizeSp.sp,
          lineHeight = (fontSizeSp + 5).sp,
          color = terminalColors.commandPrompt,
        ),
    )

    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      cursorBrush = SolidColor(terminalColors.commandPrompt),
      textStyle =
        TextStyle(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = fontSizeSp.sp,
          lineHeight = (fontSizeSp + 5).sp,
          color = terminalColors.commandPrompt,
        ),
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
      keyboardActions = KeyboardActions(onSend = { onSend() }),
      decorationBox = { innerTextField ->
        Box(modifier = Modifier.fillMaxWidth()) {
          if (value.text.isEmpty()) {
            Text(
              text = stringResource(R.string.hint_command_input),
              style =
                TextStyle(
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = fontSizeSp.sp,
                  lineHeight = (fontSizeSp + 5).sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                ),
            )
          }
          innerTextField()
        }
      },
      modifier =
        Modifier
          .weight(1f)
          .focusRequester(focusRequester)
          .testTag("inline_terminal_input"),
    )
  }
}

@Composable
private fun SelectableSessionBlockCard(
  block: SessionBlock,
  isSelected: Boolean,
  fontSizeSp: Int,
  onToggle: () -> Unit,
) {
  val terminalColors = LocalTerminalColors.current
  val containerColor =
    if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
    else MaterialTheme.colorScheme.surfaceContainerLowest
  val borderColor =
    if (isSelected) terminalColors.commandPrompt
    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)

  Surface(
    onClick = onToggle,
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
    modifier = Modifier.fillMaxWidth().testTag("session_block_${block.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = block.headerText,
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
            ),
          color = if (isSelected) terminalColors.commandPrompt else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .size(22.dp)
              .clip(CircleShape)
              .background(
                if (isSelected) terminalColors.commandPrompt
                else MaterialTheme.colorScheme.surfaceContainerHigh
              )
              .border(
                width = 1.dp,
                color =
                  if (isSelected) terminalColors.commandPrompt
                  else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
              ),
        ) {
          if (isSelected) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = "Dipilih",
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }

      block.lines.forEach { line ->
        TerminalOutputRow(
          line = line,
          fontSizeSp = fontSizeSp,
        )
      }
    }
  }
}

@Composable
private fun StatusIndicatorDot(status: ConnectionStatus) {
  val terminalColors = LocalTerminalColors.current
  val isPulsing =
    status is ConnectionStatus.Discovering ||
      status is ConnectionStatus.Connecting ||
      status is ConnectionStatus.PairingInProgress

  val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.35f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
      label = "alpha",
    )

  val dotColor by
    animateColorAsState(
      targetValue =
        when (status) {
          is ConnectionStatus.Connected -> terminalColors.connectedDot
          is ConnectionStatus.PairingReady,
          is ConnectionStatus.Discovering,
          is ConnectionStatus.PairingInProgress,
          is ConnectionStatus.Connecting -> terminalColors.pairingDot
          is ConnectionStatus.Error -> terminalColors.errorText
          is ConnectionStatus.Disconnected -> MaterialTheme.colorScheme.outline
        },
      animationSpec = spring(),
      label = "dot_color",
    )

  Box(
    modifier =
      Modifier
        .size(11.dp)
        .alpha(if (isPulsing) pulseAlpha else 1f)
        .clip(CircleShape)
        .background(dotColor)
  )
}

@Composable
private fun ConnectionActionBanner(
  status: ConnectionStatus,
  hasPairedOnce: Boolean,
  onStartDiscovery: () -> Unit,
  onStopDiscovery: () -> Unit,
  onAutoConnect: () -> Unit,
  onOpenManual: () -> Unit,
) {
  ElevatedCard(
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
      ),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = JTermIcons.Radar,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text =
              when (status) {
                is ConnectionStatus.Discovering -> "Menunggu siaran Wireless Debugging…"
                is ConnectionStatus.PairingReady ->
                  "Port Pairing Siap (${status.host}:${status.port})"
                is ConnectionStatus.PairingInProgress -> "Memverifikasi kode pairing…"
                is ConnectionStatus.Connecting -> "Membuka sesi shell ADB…"
                is ConnectionStatus.Error -> "Koneksi ADB Gagal"
                else -> "Belum Terhubung ke Shell ADB"
              },
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text =
              when (status) {
                is ConnectionStatus.PairingReady ->
                  "Ketik kode 6 digit di notifikasi atau buka form Pairing."
                is ConnectionStatus.Error -> status.message
                else -> "Buka Opsi Pengembang → Wireless Debugging untuk auto-deteksi mDNS."
              },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (status is ConnectionStatus.Discovering || status is ConnectionStatus.PairingReady) {
          FilledTonalButton(
            onClick = onStopDiscovery,
            modifier = Modifier.weight(1f).testTag("banner_stop_discovery_button"),
          ) {
            Text("Hentikan Scan")
          }
        } else {
          Button(
            onClick = if (hasPairedOnce) onAutoConnect else onStartDiscovery,
            modifier = Modifier.weight(1f).testTag("banner_primary_connect_button"),
          ) {
            Text(if (hasPairedOnce) "Hubungkan Auto" else "Deteksi Pairing")
          }
        }

        FilledTonalButton(
          onClick = onOpenManual,
          modifier = Modifier.weight(1f).testTag("banner_manual_setup_button"),
        ) {
          Text("Pair / Manual")
        }
      }
    }
  }
}

@Composable
private fun SideQuickPane(
  connectionStatus: ConnectionStatus,
  pinnedBookmarks: List<BookmarkEntity>,
  onOpenPairing: () -> Unit,
  onStartDiscovery: () -> Unit,
  onRunCommand: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    ElevatedCard(
      colors =
        CardDefaults.elevatedCardColors(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text("Koneksi Mandiri", style = MaterialTheme.typography.titleMedium)
        Text(
          text = statusSubtitle(connectionStatus),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
          onClick = onStartDiscovery,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Deteksi mDNS")
        }
        FilledTonalButton(
          onClick = onOpenPairing,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Pengaturan Pair")
        }
      }
    }

    Text(
      text = "Snippet Disematkan",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      items(pinnedBookmarks, key = { it.id }) { item ->
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth().clickable { onRunCommand(item.command) },
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(item.title, style = MaterialTheme.typography.labelLarge)
            Text(
              text = item.command,
              style =
                MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TerminalOutputRow(
  line: TerminalLine,
  fontSizeSp: Int,
) {
  val terminalColors = LocalTerminalColors.current
  val baseColor =
    when (line.kind) {
      LineKind.COMMAND -> terminalColors.commandPrompt
      LineKind.OUTPUT -> terminalColors.stdoutText
      LineKind.SYSTEM -> terminalColors.systemText
      LineKind.ERROR -> terminalColors.errorText
    }

  val annotated =
    remember(line.id, line.text, baseColor) {
      AnsiTerminalParser.parseAnsi(line.text, baseColor)
    }

  Row(modifier = Modifier.fillMaxWidth()) {
    if (line.kind == LineKind.COMMAND) {
      Box(
        modifier =
          Modifier
            .padding(top = 3.dp, end = 6.dp)
            .width(3.dp)
            .height((fontSizeSp + 4).dp)
            .clip(RoundedCornerShape(2.dp))
            .background(terminalColors.commandPrompt)
      )
    }
    Text(
      text = annotated,
      style =
        TextStyle(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = if (line.kind == LineKind.COMMAND) FontWeight.SemiBold else FontWeight.Normal,
          fontSize = fontSizeSp.sp,
          lineHeight = (fontSizeSp + 5).sp,
        ),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun CtrlShortcutsRow(onCtrlShortcut: (Char) -> Unit) {
  val shortcuts = listOf('C' to "Ctrl+C", 'D' to "Ctrl+D", 'Z' to "Ctrl+Z", 'L' to "Ctrl+L")
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 10.dp, vertical = 2.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    shortcuts.forEach { (ch, label) ->
      AssistChip(
        onClick = { onCtrlShortcut(ch) },
        label = {
          Text(
            text = label,
            style =
              MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
          )
        },
        modifier = Modifier.testTag("ctrl_shortcut_${ch.lowercaseChar()}"),
      )
    }
  }
}

@Composable
private fun QuickKeysToolbar(
  isCtrlActive: Boolean,
  onQuickKey: (QuickKey) -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 10.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    QuickKey.entries.forEach { key ->
      val highlighted = key == QuickKey.CTRL && isCtrlActive
      val containerColor =
        if (highlighted) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainer
      val contentColor =
        if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface

      Surface(
        onClick = { onQuickKey(key) },
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        contentColor = contentColor,
        border =
          if (highlighted) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
          } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
          },
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .testTag("quick_key_${key.name.lowercase()}"),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
        ) {
          Text(
            text = key.label,
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
              ),
          )
        }
      }
    }
  }
}

private fun statusSubtitle(status: ConnectionStatus): String {
  return when (status) {
    is ConnectionStatus.Disconnected -> "Terputus • Siap dipasangkan"
    is ConnectionStatus.Discovering -> "Memindai mDNS Wireless Debugging…"
    is ConnectionStatus.PairingReady -> "Siap Pair • ${status.host}:${status.port}"
    is ConnectionStatus.PairingInProgress -> "Memproses SPAKE2+ Pairing…"
    is ConnectionStatus.Connecting -> "Menghubungkan mTLS ADB…"
    is ConnectionStatus.Connected -> "Terhubung • ${status.endpointLabel}"
    is ConnectionStatus.Error -> "Error • Ketuk ikon tethering"
  }
}
