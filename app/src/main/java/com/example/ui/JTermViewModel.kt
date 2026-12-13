package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.adb.AdbEndpoint
import com.example.adb.AnsiTerminalParser
import com.example.adb.JTermAdbManager
import com.example.adb.MdnsAdbDiscovery
import com.example.adb.MdnsDiscoveryState
import com.example.adb.PairingNotificationEvent
import com.example.adb.PairingNotificationHelper
import com.example.data.BookmarkEntity
import com.example.data.CommandHistoryEntity
import com.example.data.CommandRepository
import com.example.data.JTermDatabase
import com.example.data.TerminalPreferences
import com.example.data.TerminalPreferencesRepository
import io.github.muntashirakon.adb.AdbStream
import java.io.BufferedInputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ConnectionStatus {
  data object Disconnected : ConnectionStatus

  data object Discovering : ConnectionStatus

  data class PairingReady(val host: String, val port: Int) : ConnectionStatus

  data object PairingInProgress : ConnectionStatus

  data object Connecting : ConnectionStatus

  data class Connected(val endpointLabel: String) : ConnectionStatus

  data class Error(val message: String) : ConnectionStatus
}

enum class LineKind {
  COMMAND,
  OUTPUT,
  SYSTEM,
  ERROR,
}

data class TerminalLine(
  val id: Long,
  val text: String,
  val kind: LineKind,
)

data class SessionBlock(
  val id: Long,
  val headerText: String,
  val lines: List<TerminalLine>,
)

fun groupSessionBlocks(lines: List<TerminalLine>): List<SessionBlock> {
  if (lines.isEmpty()) return emptyList()
  val blocks = mutableListOf<SessionBlock>()
  var currentLines = mutableListOf<TerminalLine>()
  var currentId = lines.first().id
  var currentHeader = "Sesi Sistem"

  for (line in lines) {
    if (line.kind == LineKind.COMMAND) {
      if (currentLines.isNotEmpty()) {
        blocks.add(SessionBlock(id = currentId, headerText = currentHeader, lines = currentLines))
        currentLines = mutableListOf()
      }
      currentId = line.id
      currentHeader = line.text
      currentLines.add(line)
    } else {
      if (currentLines.isEmpty()) {
        currentId = line.id
        currentHeader = "Sesi Sistem"
      }
      currentLines.add(line)
    }
  }

  if (currentLines.isNotEmpty()) {
    blocks.add(SessionBlock(id = currentId, headerText = currentHeader, lines = currentLines))
  }
  return blocks
}

data class JTermUiState(
  val connectionStatus: ConnectionStatus = ConnectionStatus.Disconnected,
  val lines: List<TerminalLine> = emptyList(),
  val commandInput: String = "",
  val isCtrlActive: Boolean = false,
  val isSelectionMode: Boolean = false,
  val selectedBlockIds: Set<Long> = emptySet(),
  val historyCursor: Int = -1,
  val snackbarMessage: String? = null,
)

class JTermViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext = application.applicationContext
  private val adbManager = JTermAdbManager.getInstance(appContext)
  private val mdnsDiscovery = MdnsAdbDiscovery(appContext)
  private val database = JTermDatabase.getInstance(appContext)
  private val commandRepository = CommandRepository(database.commandDao())
  private val prefsRepository = TerminalPreferencesRepository(appContext)

  private val lineIdCounter = AtomicLong(1L)
  private var shellStream: AdbStream? = null
  private var shellOutputStream: OutputStream? = null
  private var readerJob: Job? = null

  private val _uiState =
    MutableStateFlow(
      JTermUiState(
        lines =
          listOf(
            TerminalLine(
              id = lineIdCounter.getAndIncrement(),
              text = "JTerm v1.0 — Standalone ADB Wireless Debugging Terminal",
              kind = LineKind.SYSTEM,
            ),
            TerminalLine(
              id = lineIdCounter.getAndIncrement(),
              text = "Ketuk area terminal untuk mengetik perintah langsung di prompt '$'.",
              kind = LineKind.SYSTEM,
            ),
          )
      )
    )
  val uiState: StateFlow<JTermUiState> = _uiState.asStateFlow()

  val discoveryState: StateFlow<MdnsDiscoveryState> = mdnsDiscovery.state

  val preferences: StateFlow<TerminalPreferences> =
    prefsRepository.preferences.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = TerminalPreferences(),
    )

  val history: StateFlow<List<CommandHistoryEntity>> =
    commandRepository.history.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val bookmarks: StateFlow<List<BookmarkEntity>> =
    commandRepository.bookmarks.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  init {
    PairingNotificationHelper.ensureChannel(appContext)
    viewModelScope.launch { commandRepository.ensureDefaultBookmarks() }

    mdnsDiscovery.onPairingEndpointFound = { endpoint ->
      appendLine(
        "[mDNS] Port pairing terdeteksi: ${endpoint.host}:${endpoint.port}",
        LineKind.SYSTEM,
      )
      _uiState.update {
        it.copy(connectionStatus = ConnectionStatus.PairingReady(endpoint.host, endpoint.port))
      }
      PairingNotificationHelper.showPairingInputNotification(
        appContext,
        endpoint.host,
        endpoint.port,
      )
    }

    mdnsDiscovery.onConnectEndpointFound = { endpoint ->
      appendLine(
        "[mDNS] Port koneksi ADB terdeteksi: ${endpoint.host}:${endpoint.port}",
        LineKind.SYSTEM,
      )
      val status = _uiState.value.connectionStatus
      if (preferences.value.hasCompletedPairing && status !is ConnectionStatus.Connected &&
        status !is ConnectionStatus.Connecting && status !is ConnectionStatus.PairingInProgress
      ) {
        connectToEndpoint(endpoint)
      }
    }

    viewModelScope.launch {
      PairingNotificationHelper.events.collect { event ->
        when (event) {
          is PairingNotificationEvent.PairingSucceeded -> {
            prefsRepository.markPaired()
            appendLine(
              "[PAIR] Pairing berhasil dengan ${event.host}:${event.port}. Menghubungkan shell…",
              LineKind.SYSTEM,
            )
            connectUsingDiscoveryOrAuto()
          }
          is PairingNotificationEvent.PairingFailed -> {
            appendLine("[PAIR ERROR] ${event.message}", LineKind.ERROR)
            _uiState.update { it.copy(connectionStatus = ConnectionStatus.Error(event.message)) }
          }
        }
      }
    }
  }

  fun startDiscoveryAndAutoPair() {
    appendLine("[mDNS] Memulai pemindaian layanan Wireless Debugging…", LineKind.SYSTEM)
    _uiState.update { it.copy(connectionStatus = ConnectionStatus.Discovering) }
    mdnsDiscovery.startDiscovery()
  }

  fun stopDiscovery() {
    mdnsDiscovery.stopDiscovery()
    if (_uiState.value.connectionStatus is ConnectionStatus.Discovering ||
      _uiState.value.connectionStatus is ConnectionStatus.PairingReady
    ) {
      _uiState.update { it.copy(connectionStatus = ConnectionStatus.Disconnected) }
    }
  }

  fun pairManually(host: String, portText: String, code: String) {
    val port = portText.trim().toIntOrNull()
    if (port == null || port !in 1..65535) {
      _uiState.update { it.copy(snackbarMessage = "Port pairing tidak valid.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(connectionStatus = ConnectionStatus.PairingInProgress) }
      appendLine("[PAIR] Memasangkan ke $host:$port…", LineKind.SYSTEM)
      adbManager
        .pairDevice(host, port, code)
        .onSuccess {
          prefsRepository.markPaired()
          PairingNotificationHelper.dismiss(appContext)
          appendLine("[PAIR] Berhasil dipasangkan! Membuka koneksi ADB…", LineKind.SYSTEM)
          connectUsingDiscoveryOrAuto()
        }
        .onFailure { err ->
          val msg = err.message ?: "Pairing gagal."
          appendLine("[PAIR ERROR] $msg", LineKind.ERROR)
          _uiState.update {
            it.copy(connectionStatus = ConnectionStatus.Error(msg), snackbarMessage = msg)
          }
        }
    }
  }

  fun connectManually(host: String, portText: String) {
    val port = portText.trim().toIntOrNull()
    if (port == null || port !in 1..65535) {
      _uiState.update { it.copy(snackbarMessage = "Port koneksi tidak valid.") }
      return
    }
    connectToEndpoint(AdbEndpoint(host.trim(), port, "manual"))
  }

  fun connectUsingDiscoveryOrAuto() {
    val discoveredConnect = mdnsDiscovery.state.value.connectEndpoint
    if (discoveredConnect != null) {
      connectToEndpoint(discoveredConnect)
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(connectionStatus = ConnectionStatus.Connecting) }
      appendLine("[ADB] Mencari daemon Wireless Debugging aktif…", LineKind.SYSTEM)
      adbManager
        .connectTlsAuto(timeoutMillis = 5500L)
        .onSuccess {
          openInteractiveShellSession("Wireless Debugging (TLS Auto)")
        }
        .onFailure { err ->
          val lastHost = preferences.value.lastHost
          val lastPort = preferences.value.lastPort.toIntOrNull()
          if (lastHost.isNotBlank() && lastPort != null && lastPort in 1..65535) {
            appendLine("[ADB] Mencoba endpoint terakhir $lastHost:$lastPort…", LineKind.SYSTEM)
            connectToEndpoint(AdbEndpoint(lastHost, lastPort, "saved"))
          } else {
            val msg = err.message ?: "Gagal terhubung ke daemon ADB."
            appendLine("[ADB ERROR] $msg", LineKind.ERROR)
            _uiState.update {
              it.copy(connectionStatus = ConnectionStatus.Error(msg), snackbarMessage = msg)
            }
          }
        }
    }
  }

  private fun connectToEndpoint(endpoint: AdbEndpoint) {
    viewModelScope.launch {
      _uiState.update { it.copy(connectionStatus = ConnectionStatus.Connecting) }
      appendLine("[ADB] Menghubungkan ke ${endpoint.host}:${endpoint.port}…", LineKind.SYSTEM)
      adbManager
        .connectDirect(endpoint.host, endpoint.port)
        .onSuccess {
          prefsRepository.saveLastEndpoint(endpoint.host, endpoint.port)
          mdnsDiscovery.stopDiscovery()
          PairingNotificationHelper.dismiss(appContext)
          openInteractiveShellSession("${endpoint.host}:${endpoint.port}")
        }
        .onFailure { err ->
          val msg = err.message ?: "Koneksi ke ${endpoint.host}:${endpoint.port} gagal."
          appendLine("[ADB ERROR] $msg", LineKind.ERROR)
          _uiState.update {
            it.copy(connectionStatus = ConnectionStatus.Error(msg), snackbarMessage = msg)
          }
        }
    }
  }

  private suspend fun openInteractiveShellSession(label: String) {
    readerJob?.cancel()
    runCatching { shellStream?.close() }
    shellStream = null
    shellOutputStream = null

    adbManager
      .openInteractiveShell()
      .onSuccess { stream ->
        shellStream = stream
        shellOutputStream = stream.openOutputStream()
        _uiState.update { it.copy(connectionStatus = ConnectionStatus.Connected(label)) }
        appendLine("[SHELL] Terhubung ke $label. Siap menerima perintah.", LineKind.SYSTEM)
        startShellReader(stream)
      }
      .onFailure { err ->
        val msg = err.message ?: "Gagal membuka stream shell."
        appendLine("[SHELL ERROR] $msg", LineKind.ERROR)
        _uiState.update { it.copy(connectionStatus = ConnectionStatus.Error(msg)) }
      }
  }

  private fun startShellReader(stream: AdbStream) {
    readerJob =
      viewModelScope.launch(Dispatchers.IO) {
        val input = BufferedInputStream(stream.openInputStream())
        val buffer = ByteArray(4096)
        val pending = StringBuilder()

        try {
          while (isActive) {
            val bytesRead = input.read(buffer)
            if (bytesRead == -1) break
            if (bytesRead > 0) {
              val chunk = String(buffer, 0, bytesRead, StandardCharsets.UTF_8)
              pending.append(chunk)

              var newlineIdx = pending.indexOf("\n")
              while (newlineIdx != -1) {
                val rawLine = pending.substring(0, newlineIdx)
                pending.delete(0, newlineIdx + 1)
                appendLine(rawLine, LineKind.OUTPUT)
                newlineIdx = pending.indexOf("\n")
              }

              // Flush partial prompt lines if stream pauses briefly
              if (pending.isNotEmpty() && input.available() == 0) {
                val tail = pending.toString()
                if (tail.endsWith("$ ") || tail.endsWith("# ") || tail.length > 160) {
                  pending.clear()
                  appendLine(tail, LineKind.OUTPUT)
                }
              }
            }
          }
        } catch (ce: CancellationException) {
          throw ce
        } catch (e: Exception) {
          if (isActive) {
            appendLine("[SHELL] Stream berhenti: ${e.message ?: "koneksi ditutup"}", LineKind.ERROR)
          }
        } finally {
          if (pending.isNotEmpty()) {
            appendLine(pending.toString(), LineKind.OUTPUT)
          }
          if (_uiState.value.connectionStatus is ConnectionStatus.Connected) {
            _uiState.update { it.copy(connectionStatus = ConnectionStatus.Disconnected) }
          }
        }
      }
  }

  fun updateCommandInput(value: String) {
    val state = _uiState.value
    if (state.isCtrlActive && value.length > state.commandInput.length) {
      val addedChar = value.lastOrNull()
      if (addedChar != null) {
        handleCtrlCharacter(addedChar)
        _uiState.update { it.copy(isCtrlActive = false) }
        return
      }
    }
    _uiState.update { it.copy(commandInput = value, historyCursor = -1) }
  }

  fun sendCurrentCommand() {
    val cmd = _uiState.value.commandInput
    _uiState.update { it.copy(commandInput = "", historyCursor = -1, isCtrlActive = false) }
    executeCommand(cmd)
  }

  fun executeCommand(rawCommand: String) {
    val command = rawCommand.trimEnd('\r', '\n')
    val out = shellOutputStream
    if (out == null) {
      appendLine("$ $command", LineKind.COMMAND)
      appendLine("[!] Belum terhubung ke shell ADB. Hubungkan perangkat dulu.", LineKind.ERROR)
      _uiState.update { it.copy(snackbarMessage = "Belum terhubung ke daemon ADB.") }
      return
    }

    appendLine("$ $command", LineKind.COMMAND)
    viewModelScope.launch(Dispatchers.IO) {
      if (command.isNotBlank()) {
        commandRepository.recordCommand(command)
      }
      runCatching {
        out.write("$command\n".toByteArray(StandardCharsets.UTF_8))
        out.flush()
      }.onFailure { err ->
        appendLine("[WRITE ERROR] ${err.message}", LineKind.ERROR)
      }
    }
  }

  fun toggleCtrl() {
    _uiState.update { it.copy(isCtrlActive = !it.isCtrlActive) }
  }

  fun handleCtrlCharacter(ch: Char) {
    val upper = ch.uppercaseChar()
    when (upper) {
      'L' -> {
        clearTerminal()
        sendRawBytes(byteArrayOf(0x0C))
      }
      in 'A'..'Z' -> {
        val ctrlCode = (upper.code - 'A'.code + 1).toByte()
        sendRawBytes(byteArrayOf(ctrlCode))
        appendLine("^$upper", LineKind.SYSTEM)
      }
    }
    _uiState.update { it.copy(isCtrlActive = false) }
  }

  fun sendSpecialKey(key: QuickKey) {
    when (key) {
      QuickKey.CTRL -> toggleCtrl()
      QuickKey.TAB -> sendRawBytes(byteArrayOf('\t'.code.toByte()))
      QuickKey.ESC -> sendRawBytes(byteArrayOf(0x1B))
      QuickKey.UP -> navigateHistory(older = true)
      QuickKey.DOWN -> navigateHistory(older = false)
      QuickKey.LEFT -> sendRawBytes("\u001B[D".toByteArray())
      QuickKey.RIGHT -> sendRawBytes("\u001B[C".toByteArray())
      QuickKey.PIPE -> insertToken("|")
      QuickKey.SLASH -> insertToken("/")
      QuickKey.DASH -> insertToken("-")
      QuickKey.TILDE -> insertToken("~")
    }
  }

  private fun insertToken(token: String) {
    _uiState.update {
      it.copy(commandInput = it.commandInput + token, historyCursor = -1, isCtrlActive = false)
    }
  }

  private fun navigateHistory(older: Boolean) {
    val entries = history.value
    if (entries.isEmpty()) {
      sendRawBytes(if (older) "\u001B[A".toByteArray() else "\u001B[B".toByteArray())
      return
    }
    val currentCursor = _uiState.value.historyCursor
    val nextCursor =
      if (older) {
        (currentCursor + 1).coerceAtMost(entries.lastIndex)
      } else {
        (currentCursor - 1).coerceAtLeast(-1)
      }
    val nextCommand = if (nextCursor == -1) "" else entries[nextCursor].command
    _uiState.update { it.copy(commandInput = nextCommand, historyCursor = nextCursor) }
  }

  private fun sendRawBytes(bytes: ByteArray) {
    val out = shellOutputStream ?: return
    viewModelScope.launch(Dispatchers.IO) {
      runCatching {
        out.write(bytes)
        out.flush()
      }
    }
  }

  fun disconnectSession() {
    mdnsDiscovery.stopDiscovery()
    PairingNotificationHelper.dismiss(appContext)
    readerJob?.cancel()
    viewModelScope.launch {
      runCatching { shellStream?.close() }
      shellStream = null
      shellOutputStream = null
      adbManager.closeConnection()
      _uiState.update { it.copy(connectionStatus = ConnectionStatus.Disconnected) }
      appendLine("[SHELL] Koneksi diputuskan.", LineKind.SYSTEM)
    }
  }

  fun clearTerminal() {
    _uiState.update {
      it.copy(lines = emptyList(), isSelectionMode = false, selectedBlockIds = emptySet())
    }
  }

  fun insertCommandToInput(command: String) {
    _uiState.update {
      it.copy(
        commandInput = command,
        historyCursor = -1,
        isSelectionMode = false,
        selectedBlockIds = emptySet(),
      )
    }
  }

  fun pasteToPrompt(rawClipboardText: String?) {
    val clean = rawClipboardText?.replace("\r\n", "\n")?.trimEnd('\n', '\r')
    if (clean.isNullOrEmpty()) {
      _uiState.update { it.copy(snackbarMessage = "Clipboard kosong.") }
      return
    }
    _uiState.update {
      it.copy(
        commandInput = it.commandInput + clean,
        historyCursor = -1,
        isCtrlActive = false,
        isSelectionMode = false,
        selectedBlockIds = emptySet(),
      )
    }
  }

  fun toggleSelectionMode() {
    val state = _uiState.value
    if (state.isSelectionMode) {
      _uiState.update { it.copy(isSelectionMode = false, selectedBlockIds = emptySet()) }
    } else if (state.lines.isEmpty()) {
      _uiState.update { it.copy(snackbarMessage = "Belum ada sesi terminal untuk dipilih.") }
    } else {
      _uiState.update { it.copy(isSelectionMode = true, selectedBlockIds = emptySet()) }
    }
  }

  fun exitSelectionMode() {
    _uiState.update { it.copy(isSelectionMode = false, selectedBlockIds = emptySet()) }
  }

  fun toggleBlockSelection(blockId: Long) {
    _uiState.update { current ->
      val next =
        if (blockId in current.selectedBlockIds) current.selectedBlockIds - blockId
        else current.selectedBlockIds + blockId
      current.copy(selectedBlockIds = next)
    }
  }

  fun buildSelectedBlocksText(): String {
    val state = _uiState.value
    if (state.selectedBlockIds.isEmpty()) return ""
    val blocks = groupSessionBlocks(state.lines).filter { it.id in state.selectedBlockIds }
    return blocks.joinToString(separator = "\n\n") { block ->
      block.lines.joinToString(separator = "\n") { AnsiTerminalParser.stripAnsi(it.text) }
    }
  }

  fun completeSelectedCopy(copiedBlockCount: Int) {
    _uiState.update {
      it.copy(
        isSelectionMode = false,
        selectedBlockIds = emptySet(),
        snackbarMessage = "$copiedBlockCount sesi disalin ke clipboard.",
      )
    }
  }

  fun showSnackbar(message: String) {
    _uiState.update { it.copy(snackbarMessage = message) }
  }

  fun saveBookmark(title: String, command: String, isPinned: Boolean = false) {
    viewModelScope.launch {
      commandRepository.saveBookmark(title, command, isPinned)
      _uiState.update { it.copy(snackbarMessage = "Bookmark tersimpan.") }
    }
  }

  fun togglePinBookmark(bookmark: BookmarkEntity) {
    viewModelScope.launch { commandRepository.togglePin(bookmark) }
  }

  fun deleteBookmark(id: Long) {
    viewModelScope.launch { commandRepository.deleteBookmark(id) }
  }

  fun clearHistory() {
    viewModelScope.launch {
      commandRepository.clearHistory()
      _uiState.update { it.copy(snackbarMessage = "Riwayat perintah dibersihkan.") }
    }
  }

  fun adjustFontSize(delta: Int) {
    viewModelScope.launch { prefsRepository.updateFontSize(preferences.value.fontSizeSp + delta) }
  }

  fun toggleAutoScroll() {
    viewModelScope.launch { prefsRepository.updateAutoScroll(!preferences.value.autoScroll) }
  }

  fun buildPlainLogText(): String {
    return _uiState.value.lines.joinToString(separator = "\n") {
      AnsiTerminalParser.stripAnsi(it.text)
    }
  }

  fun exportLogToUri(uri: Uri) {
    val text = buildPlainLogText()
    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          runCatching {
            appContext.contentResolver.openOutputStream(uri)?.use { stream ->
              stream.write(text.toByteArray(StandardCharsets.UTF_8))
            } ?: error("Tidak dapat membuka file tujuan.")
          }
        }
      _uiState.update {
        it.copy(
          snackbarMessage =
            if (result.isSuccess) "Log terminal berhasil diekspor."
            else "Gagal mengekspor log: ${result.exceptionOrNull()?.message}"
        )
      }
    }
  }

  fun consumeSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  private fun appendLine(text: String, kind: LineKind) {
    val newLine = TerminalLine(id = lineIdCounter.getAndIncrement(), text = text, kind = kind)
    _uiState.update { current ->
      val updated = (current.lines + newLine).takeLast(MAX_BUFFER_LINES)
      current.copy(lines = updated)
    }
  }

  override fun onCleared() {
    super.onCleared()
    mdnsDiscovery.stopDiscovery()
    readerJob?.cancel()
    runCatching { shellStream?.close() }
  }

  companion object {
    private const val MAX_BUFFER_LINES = 1500
  }
}

enum class QuickKey(val label: String) {
  CTRL("Ctrl"),
  TAB("Tab"),
  ESC("Esc"),
  UP("▲"),
  DOWN("▼"),
  LEFT("◀"),
  RIGHT("▶"),
  PIPE("|"),
  SLASH("/"),
  DASH("-"),
  TILDE("~"),
}
