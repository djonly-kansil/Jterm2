# Keep rules for JTerm release shrinking (R8)

# libadb-android & ADB connection manager
-keep class io.github.muntashirakon.adb.** { *; }
-dontwarn io.github.muntashirakon.adb.**

# Conscrypt native & TLS provider
-keep class org.conscrypt.** { *; }
-dontwarn org.conscrypt.**

# BouncyCastle X.509 certificate builder used by AdbKeyManager
-keep class org.bouncycastle.asn1.** { *; }
-keep class org.bouncycastle.cert.** { *; }
-keep class org.bouncycastle.operator.** { *; }
-keep class org.bouncycastle.jcajce.** { *; }
-keep class org.bouncycastle.jce.** { *; }
-dontwarn org.bouncycastle.**

# Suppress optional desktop/javax warnings from transitive crypto libs
-dontwarn javax.naming.**
-dontwarn java.lang.management.**
-dontwarn sun.misc.**
