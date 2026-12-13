package com.example.adb

import android.content.Context
import android.os.Build
import io.github.muntashirakon.adb.AbsAdbConnectionManager
import io.github.muntashirakon.adb.AdbStream
import java.security.PrivateKey
import java.security.cert.Certificate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JTermAdbManager private constructor(context: Context) : AbsAdbConnectionManager() {

  private val appContext = context.applicationContext
  private val keyManager = AdbKeyManager(appContext)

  init {
    setApi(Build.VERSION.SDK_INT)
  }

  override fun getPrivateKey(): PrivateKey = keyManager.privateKey

  override fun getCertificate(): Certificate = keyManager.certificate

  override fun getDeviceName(): String = "JTerm@${Build.MODEL}"

  suspend fun pairDevice(host: String, port: Int, pairingCode: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val cleanHost = host.trim()
        val cleanCode = pairingCode.trim()
        require(cleanHost.isNotEmpty()) { "Host IP tidak boleh kosong." }
        require(port in 1..65535) { "Port pairing tidak valid ($port)." }
        require(cleanCode.length == 6 && cleanCode.all { it.isDigit() }) {
          "Kode pairing harus 6 digit angka."
        }
        val paired = pair(cleanHost, port, cleanCode)
        check(paired) { "Pairing ditolak oleh daemon ADB. Periksa kembali port dan kode pairing." }
      }
    }

  suspend fun connectDirect(host: String, port: Int): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val cleanHost = host.trim()
        require(cleanHost.isNotEmpty()) { "Host IP tidak boleh kosong." }
        require(port in 1..65535) { "Port koneksi tidak valid ($port)." }
        if (isConnected) {
          runCatching { disconnect() }
        }
        val connected = connect(cleanHost, port)
        check(connected) {
          "Gagal terhubung ke $cleanHost:$port. Pastikan Wireless Debugging aktif dan perangkat sudah di-pair."
        }
      }
    }

  suspend fun connectTlsAuto(timeoutMillis: Long = 5000L): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        if (isConnected) {
          runCatching { disconnect() }
        }
        val connected = connectTls(appContext, timeoutMillis)
        check(connected) {
          "Tidak menemukan daemon ADB TLS aktif. Pastikan Wireless Debugging menyala."
        }
      }
    }

  suspend fun openInteractiveShell(): Result<AdbStream> =
    withContext(Dispatchers.IO) {
      runCatching {
        check(isConnected) { "Sesi ADB belum terhubung." }
        openStream("shell:")
      }
    }

  suspend fun closeConnection() =
    withContext(Dispatchers.IO) {
      runCatching { disconnect() }
    }

  companion object {
    @Volatile
    private var instance: JTermAdbManager? = null

    fun getInstance(context: Context): JTermAdbManager {
      return instance
        ?: synchronized(this) {
          instance ?: JTermAdbManager(context).also { instance = it }
        }
    }
  }
}
