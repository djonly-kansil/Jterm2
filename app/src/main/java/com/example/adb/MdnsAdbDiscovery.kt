package com.example.adb

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import androidx.annotation.RequiresApi
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AdbEndpoint(
  val host: String,
  val port: Int,
  val serviceName: String,
)

data class MdnsDiscoveryState(
  val isDiscovering: Boolean = false,
  val pairingEndpoint: AdbEndpoint? = null,
  val connectEndpoint: AdbEndpoint? = null,
  val lastError: String? = null,
)

class MdnsAdbDiscovery(context: Context) {

  private val appContext = context.applicationContext
  private val nsdManager = appContext.getSystemService(Context.NSD_SERVICE) as NsdManager
  private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
  private val resolveExecutor = Executors.newSingleThreadExecutor()

  private var multicastLock: WifiManager.MulticastLock? = null
  private var pairingDiscoveryListener: NsdManager.DiscoveryListener? = null
  private var connectDiscoveryListener: NsdManager.DiscoveryListener? = null
  private val activeServiceCallbacks = mutableListOf<Any>()

  private val _state = MutableStateFlow(MdnsDiscoveryState())
  val state: StateFlow<MdnsDiscoveryState> = _state.asStateFlow()

  var onPairingEndpointFound: ((AdbEndpoint) -> Unit)? = null
  var onConnectEndpointFound: ((AdbEndpoint) -> Unit)? = null

  @Synchronized
  fun startDiscovery() {
    if (_state.value.isDiscovering) return

    runCatching {
      multicastLock =
        wifiManager.createMulticastLock("jterm_mdns_lock").apply {
          setReferenceCounted(true)
          acquire()
        }
    }

    _state.update {
      it.copy(
        isDiscovering = true,
        pairingEndpoint = null,
        connectEndpoint = null,
        lastError = null,
      )
    }

    val pairingListener = createDiscoveryListener(isPairing = true)
    val connectListener = createDiscoveryListener(isPairing = false)
    pairingDiscoveryListener = pairingListener
    connectDiscoveryListener = connectListener

    runCatching {
      nsdManager.discoverServices(SERVICE_PAIRING, NsdManager.PROTOCOL_DNS_SD, pairingListener)
    }.onFailure { err ->
      _state.update { it.copy(lastError = "Gagal mulai deteksi pairing mDNS: ${err.message}") }
    }

    runCatching {
      nsdManager.discoverServices(SERVICE_CONNECT, NsdManager.PROTOCOL_DNS_SD, connectListener)
    }.onFailure { err ->
      _state.update { it.copy(lastError = "Gagal mulai deteksi connect mDNS: ${err.message}") }
    }
  }

  @Synchronized
  fun stopDiscovery() {
    pairingDiscoveryListener?.let { listener ->
      runCatching { nsdManager.stopServiceDiscovery(listener) }
    }
    connectDiscoveryListener?.let { listener ->
      runCatching { nsdManager.stopServiceDiscovery(listener) }
    }
    pairingDiscoveryListener = null
    connectDiscoveryListener = null

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      activeServiceCallbacks.forEach { cb ->
        if (cb is NsdManager.ServiceInfoCallback) {
          runCatching { nsdManager.unregisterServiceInfoCallback(cb) }
        }
      }
      activeServiceCallbacks.clear()
    }

    multicastLock?.let { lock ->
      if (lock.isHeld) {
        runCatching { lock.release() }
      }
    }
    multicastLock = null
    _state.update { it.copy(isDiscovering = false) }
  }

  private fun createDiscoveryListener(isPairing: Boolean): NsdManager.DiscoveryListener {
    return object : NsdManager.DiscoveryListener {
      override fun onDiscoveryStarted(regType: String) = Unit

      override fun onServiceFound(service: NsdServiceInfo) {
        resolveDiscoveredService(service, isPairing)
      }

      override fun onServiceLost(service: NsdServiceInfo) {
        _state.update { current ->
          if (isPairing && current.pairingEndpoint?.serviceName == service.serviceName) {
            current.copy(pairingEndpoint = null)
          } else if (!isPairing && current.connectEndpoint?.serviceName == service.serviceName) {
            current.copy(connectEndpoint = null)
          } else {
            current
          }
        }
      }

      override fun onDiscoveryStopped(serviceType: String) = Unit

      override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
        _state.update {
          it.copy(lastError = "mDNS discovery gagal ($serviceType, code=$errorCode)")
        }
      }

      override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
    }
  }

  private fun resolveDiscoveredService(service: NsdServiceInfo, isPairing: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      resolveModern(service, isPairing)
    } else {
      resolveLegacy(service, isPairing)
    }
  }

  @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
  private fun resolveModern(service: NsdServiceInfo, isPairing: Boolean) {
    val callback =
      object : NsdManager.ServiceInfoCallback {
        override fun onServiceInfoCallbackRegistrationFailed(errorCode: Int) = Unit

        override fun onServiceUpdated(serviceInfo: NsdServiceInfo) {
          val hostAddress =
            serviceInfo.hostAddresses.firstOrNull { !it.isLoopbackAddress }?.hostAddress
              ?: serviceInfo.hostAddresses.firstOrNull()?.hostAddress
              ?: return
          if (serviceInfo.port <= 0) return
          val endpoint = AdbEndpoint(hostAddress, serviceInfo.port, serviceInfo.serviceName)
          publishEndpoint(endpoint, isPairing)
        }

        override fun onServiceLost() = Unit

        override fun onServiceInfoCallbackUnregistered() = Unit
      }
    activeServiceCallbacks.add(callback)
    runCatching { nsdManager.registerServiceInfoCallback(service, resolveExecutor, callback) }
  }

  @Suppress("DEPRECATION")
  private fun resolveLegacy(service: NsdServiceInfo, isPairing: Boolean) {
    runCatching {
      nsdManager.resolveService(
        service,
        object : NsdManager.ResolveListener {
          override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = Unit

          override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
            val hostAddress = serviceInfo.host?.hostAddress ?: return
            if (serviceInfo.port <= 0) return
            val endpoint = AdbEndpoint(hostAddress, serviceInfo.port, serviceInfo.serviceName)
            publishEndpoint(endpoint, isPairing)
          }
        },
      )
    }
  }

  private fun publishEndpoint(endpoint: AdbEndpoint, isPairing: Boolean) {
    _state.update { current ->
      if (isPairing) {
        current.copy(pairingEndpoint = endpoint, lastError = null)
      } else {
        current.copy(connectEndpoint = endpoint, lastError = null)
      }
    }
    if (isPairing) {
      onPairingEndpointFound?.invoke(endpoint)
    } else {
      onConnectEndpointFound?.invoke(endpoint)
    }
  }

  companion object {
    const val SERVICE_PAIRING = "_adb-tls-pairing._tcp."
    const val SERVICE_CONNECT = "_adb-tls-connect._tcp."
  }
}
