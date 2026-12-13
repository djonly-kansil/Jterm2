package com.example.adb

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed interface PairingNotificationEvent {
  data class PairingSucceeded(val host: String, val port: Int) : PairingNotificationEvent

  data class PairingFailed(val message: String) : PairingNotificationEvent
}

object PairingNotificationHelper {

  const val CHANNEL_ID = "jterm_pairing_channel"
  const val NOTIFICATION_ID = 4102
  const val KEY_PAIRING_CODE = "key_pairing_code"
  const val EXTRA_HOST = "extra_host"
  const val EXTRA_PORT = "extra_port"
  const val ACTION_SUBMIT_PAIRING = "com.example.jterm.ACTION_SUBMIT_PAIRING"

  private val _events = MutableSharedFlow<PairingNotificationEvent>(extraBufferCapacity = 4)
  val events: SharedFlow<PairingNotificationEvent> = _events.asSharedFlow()

  internal fun emitEvent(event: PairingNotificationEvent) {
    _events.tryEmit(event)
  }

  fun ensureChannel(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (manager.getNotificationChannel(CHANNEL_ID) == null) {
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_pairing_name),
            NotificationManager.IMPORTANCE_HIGH,
          )
          .apply { description = context.getString(R.string.notif_channel_pairing_desc) }
      manager.createNotificationChannel(channel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun showPairingInputNotification(context: Context, host: String, port: Int) {
    if (!hasNotificationPermission(context)) return
    ensureChannel(context)

    val remoteInput =
      RemoteInput.Builder(KEY_PAIRING_CODE)
        .setLabel(context.getString(R.string.notif_pairing_input_hint))
        .build()

    val replyIntent =
      Intent(context, PairingCodeReceiver::class.java).apply {
        action = ACTION_SUBMIT_PAIRING
        putExtra(EXTRA_HOST, host)
        putExtra(EXTRA_PORT, port)
      }

    val replyPendingIntent =
      PendingIntent.getBroadcast(
        context,
        NOTIFICATION_ID,
        replyIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
      )

    val action =
      NotificationCompat.Action.Builder(
          R.drawable.ic_launcher_foreground,
          context.getString(R.string.notif_pairing_action),
          replyPendingIntent,
        )
        .addRemoteInput(remoteInput)
        .setAllowGeneratedReplies(false)
        .build()

    val openAppIntent =
      PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
        .setContentTitle(context.getString(R.string.notif_pairing_title))
        .setContentText(context.getString(R.string.notif_pairing_text, host, port))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_STATUS)
        .setContentIntent(openAppIntent)
        .addAction(action)
        .setOnlyAlertOnce(true)
        .build()

    runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
  }

  fun showPairingResultNotification(
    context: Context,
    success: Boolean,
    errorMessage: String? = null,
  ) {
    if (!hasNotificationPermission(context)) return
    ensureChannel(context)

    val openAppIntent =
      PendingIntent.getActivity(
        context,
        1,
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val title =
      if (success) {
        context.getString(R.string.notif_pairing_success_title)
      } else {
        context.getString(R.string.notif_pairing_failed_title)
      }
    val text =
      if (success) {
        context.getString(R.string.notif_pairing_success_text)
      } else {
        errorMessage ?: "Kode pairing salah atau sesi kedaluwarsa."
      }

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.stat_notify_sync)
        .setContentTitle(title)
        .setContentText(text)
        .setAutoCancel(true)
        .setContentIntent(openAppIntent)
        .build()

    runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
  }

  fun dismiss(context: Context) {
    runCatching { NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID) }
  }
}

class PairingCodeReceiver : BroadcastReceiver() {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != PairingNotificationHelper.ACTION_SUBMIT_PAIRING) return

    val remoteInput = RemoteInput.getResultsFromIntent(intent) ?: return
    val rawCode =
      remoteInput
        .getCharSequence(PairingNotificationHelper.KEY_PAIRING_CODE)
        ?.toString()
        ?.filter { it.isDigit() }
        .orEmpty()
    val host = intent.getStringExtra(PairingNotificationHelper.EXTRA_HOST).orEmpty()
    val port = intent.getIntExtra(PairingNotificationHelper.EXTRA_PORT, -1)

    if (host.isBlank() || port !in 1..65535 || rawCode.length != 6) {
      PairingNotificationHelper.showPairingResultNotification(
        context,
        success = false,
        errorMessage = "Masukkan 6 digit kode pairing yang valid.",
      )
      PairingNotificationHelper.emitEvent(
        PairingNotificationEvent.PairingFailed("Kode pairing harus 6 digit angka.")
      )
      return
    }

    val pendingResult = goAsync()
    scope.launch {
      try {
        val manager = JTermAdbManager.getInstance(context)
        val result = manager.pairDevice(host, port, rawCode)
        result
          .onSuccess {
            PairingNotificationHelper.showPairingResultNotification(context, success = true)
            PairingNotificationHelper.emitEvent(
              PairingNotificationEvent.PairingSucceeded(host, port)
            )
          }
          .onFailure { err ->
            val msg = err.message ?: "Pairing gagal."
            PairingNotificationHelper.showPairingResultNotification(
              context,
              success = false,
              errorMessage = msg,
            )
            PairingNotificationHelper.emitEvent(PairingNotificationEvent.PairingFailed(msg))
          }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
