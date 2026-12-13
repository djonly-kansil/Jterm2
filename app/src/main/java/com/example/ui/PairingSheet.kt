package com.example.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.adb.MdnsDiscoveryState
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PairingSheet(
  connectionStatus: ConnectionStatus,
  discoveryState: MdnsDiscoveryState,
  lastHost: String,
  lastPort: String,
  hasNotificationPermission: Boolean,
  onRequestNotificationPermission: () -> Unit,
  onStartDiscovery: () -> Unit,
  onStopDiscovery: () -> Unit,
  onPairManual: (host: String, port: String, code: String) -> Unit,
  onConnectManual: (host: String, port: String) -> Unit,
  onAutoConnect: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Pair, 1 = Connect
  var hostInput by rememberSaveable { mutableStateOf(lastHost.ifBlank { "127.0.0.1" }) }
  var portInput by rememberSaveable { mutableStateOf(lastPort) }
  var codeInput by rememberSaveable { mutableStateOf("") }

  LaunchedEffect(discoveryState.pairingEndpoint) {
    discoveryState.pairingEndpoint?.let { endpoint ->
      if (selectedMode == 0) {
        hostInput = endpoint.host
        portInput = endpoint.port.toString()
      }
    }
  }

  LaunchedEffect(discoveryState.connectEndpoint) {
    discoveryState.connectEndpoint?.let { endpoint ->
      if (selectedMode == 1) {
        hostInput = endpoint.host
        portInput = endpoint.port.toString()
      }
    }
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
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Wireless Debugging & Pairing",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text =
          "Aktifkan Wireless Debugging di Opsi Pengembang, lalu mulai deteksi mDNS untuk memasukkan kode pairing langsung lewat notifikasi atau ketik manual di bawah.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
        ElevatedCard(
          colors =
            CardDefaults.elevatedCardColors(
              containerColor = MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = "Izin notifikasi pairing",
              tint = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Izin Notifikasi Diperlukan",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Text(
                text = "Agar prompt kode pairing 6 digit muncul saat layar di Opsi Pengembang.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
            FilledTonalButton(
              onClick = onRequestNotificationPermission,
              modifier = Modifier.testTag("grant_notification_button"),
            ) {
              Text("Izinkan")
            }
          }
        }
      }

      ElevatedCard(
        colors =
          CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
          )
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Radar,
                contentDescription = "Radar mDNS",
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text =
                  if (discoveryState.isDiscovering) "Memindai mDNS aktif…"
                  else "Deteksi Otomatis mDNS",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
              )
            }

            if (discoveryState.isDiscovering) {
              OutlinedButton(
                onClick = onStopDiscovery,
                modifier = Modifier.testTag("stop_mdns_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.StopCircle,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Stop")
              }
            } else {
              Button(
                onClick = onStartDiscovery,
                modifier = Modifier.testTag("start_mdns_button"),
              ) {
                Text("Deteksi")
              }
            }
          }

          AnimatedVisibility(visible = discoveryState.pairingEndpoint != null) {
            discoveryState.pairingEndpoint?.let { ep ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "Pairing ditemukan: ${ep.host}:${ep.port}",
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = JetBrainsMonoFontFamily
                    ),
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          }

          AnimatedVisibility(visible = discoveryState.connectEndpoint != null) {
            discoveryState.connectEndpoint?.let { ep ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "ADB Connect ditemukan: ${ep.host}:${ep.port}",
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = JetBrainsMonoFontFamily
                    ),
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                val devIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                val fallback = Intent(Settings.ACTION_SETTINGS)
                runCatching { context.startActivity(devIntent) }
                  .onFailure { runCatching { context.startActivity(fallback) } }
              },
              modifier = Modifier.weight(1f).testTag("open_dev_options_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text("Opsi Pengembang")
            }

            FilledTonalButton(
              onClick = onAutoConnect,
              modifier = Modifier.weight(1f).testTag("auto_connect_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Link,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text("Auto Connect")
            }
          }
        }
      }

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = selectedMode == 0,
          onClick = { selectedMode = 0 },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("mode_pair_tab"),
        ) {
          Text("Pair Baru (adb pair)")
        }
        SegmentedButton(
          selected = selectedMode == 1,
          onClick = { selectedMode = 1 },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("mode_connect_tab"),
        ) {
          Text("Hubungkan (adb connect)")
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = hostInput,
          onValueChange = { hostInput = it },
          label = { Text("IP Host") },
          placeholder = { Text("127.0.0.1") },
          singleLine = true,
          textStyle =
            MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
          modifier = Modifier.weight(1.4f).testTag("adb_host_input"),
        )
        OutlinedTextField(
          value = portInput,
          onValueChange = { portInput = it.filter { c -> c.isDigit() } },
          label = { Text("Port") },
          placeholder = { Text(if (selectedMode == 0) "37123" else "41567") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          textStyle =
            MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
          modifier = Modifier.weight(1f).testTag("adb_port_input"),
        )
      }

      if (selectedMode == 0) {
        OutlinedTextField(
          value = codeInput,
          onValueChange = { if (it.length <= 6) codeInput = it.filter { c -> c.isDigit() } },
          label = { Text("Kode Pairing (6 digit)") },
          placeholder = { Text("123456") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          leadingIcon = {
            Icon(imageVector = Icons.Rounded.VpnKey, contentDescription = "Kode pairing")
          },
          textStyle =
            MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
          modifier = Modifier.fillMaxWidth().testTag("adb_pairing_code_input"),
        )
      }

      val isBusy =
        connectionStatus is ConnectionStatus.PairingInProgress ||
          connectionStatus is ConnectionStatus.Connecting

      Button(
        onClick = {
          if (selectedMode == 0) {
            onPairManual(hostInput, portInput, codeInput)
          } else {
            onConnectManual(hostInput, portInput)
          }
        },
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_adb_action_button"),
      ) {
        Text(
          text =
            if (selectedMode == 0) "Pasangkan & Hubungkan"
            else "Hubungkan ke Sesi ADB",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}
