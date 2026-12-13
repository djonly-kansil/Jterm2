package com.example

import androidx.compose.ui.graphics.Color
import com.example.adb.AnsiTerminalParser
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun ansiParser_stripsEscapeSequencesAndPreservesText() {
    val raw = "\u001B[32mOK\u001B[0m: connected\r\n"
    val stripped = AnsiTerminalParser.stripAnsi(raw)
    assertEquals("OK: connected\n", stripped)
    assertFalse(stripped.contains("\u001B"))

    val annotated = AnsiTerminalParser.parseAnsi(raw, Color.White)
    assertEquals("OK: connected\n", annotated.text)
    assertTrue(annotated.spanStyles.isNotEmpty())
  }
}
