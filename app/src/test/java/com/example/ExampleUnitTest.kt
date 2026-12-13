package com.example

import androidx.compose.ui.graphics.Color
import com.example.adb.AnsiTerminalParser
import com.example.ui.LineKind
import com.example.ui.TerminalLine
import com.example.ui.groupSessionBlocks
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

  @Test
  fun groupSessionBlocks_groupsCommandsWithOutputs() {
    val lines =
      listOf(
        TerminalLine(1L, "JTerm ready", LineKind.SYSTEM),
        TerminalLine(2L, "$ ls", LineKind.COMMAND),
        TerminalLine(3L, "sdcard", LineKind.OUTPUT),
        TerminalLine(4L, "system", LineKind.OUTPUT),
        TerminalLine(5L, "$ id", LineKind.COMMAND),
        TerminalLine(6L, "uid=2000(shell)", LineKind.OUTPUT),
      )

    val blocks = groupSessionBlocks(lines)
    assertEquals(3, blocks.size)
    assertEquals(1, blocks[0].lines.size)
    assertEquals("$ ls", blocks[1].headerText)
    assertEquals(3, blocks[1].lines.size)
    assertEquals("$ id", blocks[2].headerText)
    assertEquals(2, blocks[2].lines.size)
  }
}
