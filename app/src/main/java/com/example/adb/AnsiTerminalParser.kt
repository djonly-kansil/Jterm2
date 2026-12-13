package com.example.adb

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight

object AnsiTerminalParser {

  private val ansiRegex = Regex("\u001B\\[[0-9;?]*[A-Za-z]")
  private val oscRegex = Regex("\u001B\\][^\u0007\u001B]*(?:\u0007|\u001B\\\\)")

  fun stripAnsi(input: String): String {
    return input.replace(oscRegex, "").replace(ansiRegex, "").replace("\r", "")
  }

  fun parseAnsi(input: String, defaultColor: Color): AnnotatedString {
    val cleanInput = input.replace(oscRegex, "").replace("\r", "")
    return buildAnnotatedString {
      var currentColor = defaultColor
      var isBold = false
      var lastIndex = 0

      for (match in ansiRegex.findAll(cleanInput)) {
        if (match.range.first > lastIndex) {
          val segment = cleanInput.substring(lastIndex, match.range.first)
          pushStyle(
            SpanStyle(
              color = currentColor,
              fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            )
          )
          append(segment)
          pop()
        }

        val sequence = match.value
        if (sequence.endsWith("m")) {
          val paramsStr = sequence.removePrefix("\u001B[").removeSuffix("m")
          val codes =
            if (paramsStr.isEmpty()) listOf(0)
            else paramsStr.split(';').mapNotNull { it.toIntOrNull() }

          for (code in codes) {
            when (code) {
              0 -> {
                currentColor = defaultColor
                isBold = false
              }
              1 -> isBold = true
              22 -> isBold = false
              30 -> currentColor = Color(0xFF6B7280)
              31 -> currentColor = Color(0xFFF87171)
              32 -> currentColor = Color(0xFF34D399)
              33 -> currentColor = Color(0xFFFBBF24)
              34 -> currentColor = Color(0xFF60A5FA)
              35 -> currentColor = Color(0xFFC084FC)
              36 -> currentColor = Color(0xFF22D3EE)
              37 -> currentColor = Color(0xFFE5E7EB)
              90 -> currentColor = Color(0xFF9CA3AF)
              91 -> currentColor = Color(0xFFFCA5A5)
              92 -> currentColor = Color(0xFF6EE7B7)
              93 -> currentColor = Color(0xFFFDE68A)
              94 -> currentColor = Color(0xFF93C5FD)
              95 -> currentColor = Color(0xFFD8B4FE)
              96 -> currentColor = Color(0xFF67E8F9)
              97 -> currentColor = Color(0xFFF9FAFB)
            }
          }
        }
        lastIndex = match.range.last + 1
      }

      if (lastIndex < cleanInput.length) {
        pushStyle(
          SpanStyle(
            color = currentColor,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
          )
        )
        append(cleanInput.substring(lastIndex))
        pop()
      }
    }
  }
}
