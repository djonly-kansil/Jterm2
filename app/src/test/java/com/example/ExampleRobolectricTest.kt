package com.example

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.adb.AnsiTerminalParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("JTerm", appName)
  }

  @Test
  fun `ansi parser strips escape codes cleanly`() {
    val raw = "\u001B[32mOK\u001B[0m: connected\r\n"
    val stripped = AnsiTerminalParser.stripAnsi(raw)
    assertEquals("OK: connected\n", stripped)
    assertFalse(stripped.contains("\u001B"))

    val annotated = AnsiTerminalParser.parseAnsi(raw, Color.White)
    assertEquals("OK: connected\n", annotated.text)
  }
}
