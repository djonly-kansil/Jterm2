package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val JTermDarkColorScheme =
  darkColorScheme(
    primary = JTermCyan,
    onPrimary = JTermOnCyan,
    primaryContainer = JTermCyanContainer,
    onPrimaryContainer = JTermOnCyanContainer,
    secondary = JTermEmerald,
    onSecondary = JTermOnEmerald,
    secondaryContainer = JTermEmeraldContainer,
    onSecondaryContainer = JTermOnEmeraldContainer,
    background = JTermBackgroundDark,
    onBackground = JTermOnSurface,
    surface = JTermSurfaceDark,
    onSurface = JTermOnSurface,
    surfaceVariant = JTermSurfaceContainer,
    onSurfaceVariant = JTermOnSurfaceVariant,
    surfaceContainerLowest = JTermSurfaceContainerLowest,
    surfaceContainerLow = JTermSurfaceContainerLow,
    surfaceContainer = JTermSurfaceContainer,
    surfaceContainerHigh = JTermSurfaceContainerHigh,
    outline = JTermOutline,
    outlineVariant = JTermOutlineVariant,
    error = JTermError,
  )

data class TerminalColors(
  val canvasBackground: Color,
  val commandPrompt: Color,
  val stdoutText: Color,
  val systemText: Color,
  val errorText: Color,
  val connectedDot: Color,
  val pairingDot: Color,
)

val LocalTerminalColors = staticCompositionLocalOf {
  TerminalColors(
    canvasBackground = JTermSurfaceContainerLowest,
    commandPrompt = JTermCyan,
    stdoutText = JTermOnSurface,
    systemText = JTermEmerald,
    errorText = JTermError,
    connectedDot = JTermEmerald,
    pairingDot = JTermAmber,
  )
}

@Composable
fun JTermTheme(
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val baseScheme =
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val dyn = dynamicDarkColorScheme(context)
      dyn.copy(
        background = JTermBackgroundDark,
        surface = JTermSurfaceDark,
        surfaceContainerLowest = JTermSurfaceContainerLowest,
        surfaceContainerLow = dyn.surfaceContainerLow,
      )
    } else {
      JTermDarkColorScheme
    }

  val terminalColors =
    TerminalColors(
      canvasBackground = JTermSurfaceContainerLowest,
      commandPrompt = baseScheme.primary,
      stdoutText = baseScheme.onSurface,
      systemText = baseScheme.tertiary,
      errorText = baseScheme.error,
      connectedDot = JTermEmerald,
      pairingDot = JTermAmber,
    )

  CompositionLocalProvider(LocalTerminalColors provides terminalColors) {
    MaterialTheme(
      colorScheme = baseScheme,
      typography = JTermTypography,
      content = content,
    )
  }
}
