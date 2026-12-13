package com.example.adb

import android.content.Context
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import org.conscrypt.Conscrypt
import java.io.ByteArrayInputStream
import java.io.File
import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.Security
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Date

class AdbKeyManager(context: Context) {

  private val keyDir = File(context.filesDir, "adb_keys").apply { mkdirs() }
  private val privateKeyFile = File(keyDir, "adbkey.pk8")
  private val certFile = File(keyDir, "adbkey.der")

  val privateKey: PrivateKey
  val certificate: Certificate

  init {
    ensureConscryptProvider()
    val (loadedKey, loadedCert) = loadOrCreateKeyPair()
    privateKey = loadedKey
    certificate = loadedCert
  }

  private fun loadOrCreateKeyPair(): Pair<PrivateKey, Certificate> {
    if (privateKeyFile.exists() && certFile.exists()) {
      runCatching {
        val keyBytes = privateKeyFile.readBytes()
        val keySpec = PKCS8EncodedKeySpec(keyBytes)
        val loadedKey = KeyFactory.getInstance("RSA").generatePrivate(keySpec)

        val certBytes = certFile.readBytes()
        val certFactory = CertificateFactory.getInstance("X.509")
        val loadedCert = certFactory.generateCertificate(ByteArrayInputStream(certBytes))
        return loadedKey to loadedCert
      }
    }

    val keyPairGenerator = KeyPairGenerator.getInstance("RSA")
    keyPairGenerator.initialize(2048, SecureRandom())
    val keyPair = keyPairGenerator.generateKeyPair()

    val now = System.currentTimeMillis()
    val startDate = Date(now - 24L * 60 * 60 * 1000)
    val endDate = Date(now + 25L * 365 * 24 * 60 * 60 * 1000)
    val serial = BigInteger(64, SecureRandom()).abs()
    val subject = X500Name("CN=JTerm,O=JTerm,C=ID")

    val certBuilder =
      JcaX509v3CertificateBuilder(
        subject,
        serial,
        startDate,
        endDate,
        subject,
        keyPair.public,
      )
    val signer = JcaContentSignerBuilder("SHA256withRSA").build(keyPair.private)
    val certHolder = certBuilder.build(signer)
    val generatedCert = JcaX509CertificateConverter().getCertificate(certHolder)

    privateKeyFile.writeBytes(keyPair.private.encoded)
    certFile.writeBytes(generatedCert.encoded)

    return keyPair.private to generatedCert
  }

  companion object {
    @Volatile
    private var conscryptInitialized = false

    fun ensureConscryptProvider() {
      if (!conscryptInitialized) {
        synchronized(this) {
          if (!conscryptInitialized) {
            if (Security.getProvider("Conscrypt") == null) {
              Security.insertProviderAt(Conscrypt.newProvider(), 1)
            }
            conscryptInitialized = true
          }
        }
      }
    }
  }
}
