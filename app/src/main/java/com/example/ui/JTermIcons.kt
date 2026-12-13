package com.example.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight inline Material vector icons replacing `material-icons-extended`
 * (~40 MB DEX overhead) so the APK stays ultra-small.
 */
object JTermIcons {

  val WifiTethering: ImageVector by lazy {
    materialIcon("WifiTethering") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 11f)
        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
        reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
        reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
        reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
        close()
        moveTo(18f, 13f)
        curveToRelative(0f, -3.31f, -2.69f, -6f, -6f, -6f)
        reflectiveCurveToRelative(-6f, 2.69f, -6f, 6f)
        curveToRelative(0f, 2.22f, 1.21f, 4.15f, 3f, 5.19f)
        lineToRelative(1f, -1.74f)
        curveToRelative(-1.19f, -0.7f, -2f, -1.97f, -2f, -3.45f)
        curveToRelative(0f, -2.21f, 1.79f, -4f, 4f, -4f)
        reflectiveCurveToRelative(4f, 1.79f, 4f, 4f)
        curveToRelative(0f, 1.48f, -0.81f, 2.75f, -2f, 3.45f)
        lineToRelative(1f, 1.74f)
        curveToRelative(1.79f, -1.04f, 3f, -2.97f, 3f, -5.19f)
        close()
        moveTo(12f, 3f)
        curveTo(6.48f, 3f, 2f, 7.48f, 2f, 13f)
        curveToRelative(0f, 3.7f, 2.01f, 6.92f, 4.99f, 8.65f)
        lineToRelative(1f, -1.73f)
        curveTo(5.61f, 18.53f, 4f, 15.96f, 4f, 13f)
        curveToRelative(0f, -4.42f, 3.58f, -8f, 8f, -8f)
        reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
        curveToRelative(0f, 2.96f, -1.61f, 5.53f, -4f, 6.92f)
        lineToRelative(1f, 1.73f)
        curveTo(19.99f, 19.92f, 22f, 16.7f, 22f, 13f)
        curveToRelative(0f, -5.52f, -4.48f, -10f, -10f, -10f)
        close()
      }
    }
  }

  val Bookmark: ImageVector by lazy {
    materialIcon("Bookmark") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(17f, 3f)
        horizontalLineTo(7f)
        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
        verticalLineToRelative(16f)
        lineToRelative(7f, -3f)
        lineToRelative(7f, 3f)
        verticalLineTo(5f)
        curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
        close()
      }
    }
  }

  val BookmarkBorder: ImageVector by lazy {
    materialIcon("BookmarkBorder") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(17f, 3f)
        horizontalLineTo(7f)
        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
        verticalLineToRelative(16f)
        lineToRelative(7f, -3f)
        lineToRelative(7f, 3f)
        verticalLineTo(5f)
        curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
        close()
        moveTo(17f, 18f)
        lineToRelative(-5f, -2.18f)
        lineTo(7f, 18f)
        verticalLineTo(5f)
        horizontalLineToRelative(10f)
        verticalLineToRelative(13f)
        close()
      }
    }
  }

  val ContentCopy: ImageVector by lazy {
    materialIcon("ContentCopy") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(16f, 1f)
        horizontalLineTo(4f)
        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
        verticalLineToRelative(14f)
        horizontalLineToRelative(2f)
        verticalLineTo(3f)
        horizontalLineToRelative(12f)
        verticalLineTo(1f)
        close()
        moveTo(19f, 5f)
        horizontalLineTo(8f)
        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
        verticalLineToRelative(14f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        horizontalLineToRelative(11f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
        verticalLineTo(7f)
        curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
        close()
        moveTo(19f, 21f)
        horizontalLineTo(8f)
        verticalLineTo(7f)
        horizontalLineToRelative(11f)
        verticalLineToRelative(14f)
        close()
      }
    }
  }

  val ContentPaste: ImageVector by lazy {
    materialIcon("ContentPaste") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(19f, 2f)
        horizontalLineToRelative(-4.18f)
        curveTo(14.4f, 0.84f, 13.3f, 0f, 12f, 0f)
        reflectiveCurveTo(9.6f, 0.84f, 9.18f, 2f)
        horizontalLineTo(5f)
        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
        verticalLineToRelative(16f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        horizontalLineToRelative(14f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
        verticalLineTo(4f)
        curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
        close()
        moveTo(12f, 2f)
        curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
        reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
        reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
        reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
        close()
        moveTo(19f, 20f)
        horizontalLineTo(5f)
        verticalLineTo(4f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(3f)
        horizontalLineToRelative(10f)
        verticalLineTo(4f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(16f)
        close()
      }
    }
  }

  val SelectAll: ImageVector by lazy {
    materialIcon("SelectAll") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(3f, 5f)
        horizontalLineToRelative(2f)
        verticalLineTo(3f)
        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
        close()
        moveTo(3f, 13f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineTo(3f)
        verticalLineToRelative(2f)
        close()
        moveTo(7f, 21f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineTo(7f)
        verticalLineToRelative(2f)
        close()
        moveTo(3f, 9f)
        horizontalLineToRelative(2f)
        verticalLineTo(7f)
        horizontalLineTo(3f)
        verticalLineToRelative(2f)
        close()
        moveTo(13f, 3f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(2f)
        verticalLineTo(3f)
        close()
        moveTo(19f, 3f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(2f)
        curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
        close()
        moveTo(5f, 21f)
        verticalLineToRelative(-2f)
        horizontalLineTo(3f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        close()
        moveTo(3f, 17f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineTo(3f)
        verticalLineToRelative(2f)
        close()
        moveTo(9f, 3f)
        horizontalLineTo(7f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(2f)
        verticalLineTo(3f)
        close()
        moveTo(11f, 21f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        close()
        moveTo(19f, 13f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        close()
        moveTo(19f, 21f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        close()
        moveTo(19f, 9f)
        horizontalLineToRelative(2f)
        verticalLineTo(7f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        close()
        moveTo(19f, 17f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        close()
        moveTo(15f, 21f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-2f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        close()
        moveTo(15f, 5f)
        horizontalLineToRelative(2f)
        verticalLineTo(3f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(2f)
        close()
        moveTo(7f, 17f)
        horizontalLineToRelative(10f)
        verticalLineTo(7f)
        horizontalLineTo(7f)
        verticalLineToRelative(10f)
        close()
        moveTo(9f, 9f)
        horizontalLineToRelative(6f)
        verticalLineToRelative(6f)
        horizontalLineTo(9f)
        verticalLineTo(9f)
        close()
      }
    }
  }

  val Download: ImageVector by lazy {
    materialIcon("Download") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(19f, 9f)
        horizontalLineToRelative(-4f)
        verticalLineTo(3f)
        horizontalLineTo(9f)
        verticalLineToRelative(6f)
        horizontalLineTo(5f)
        lineToRelative(7f, 7f)
        lineToRelative(7f, -7f)
        close()
        moveTo(5f, 18f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(14f)
        verticalLineToRelative(-2f)
        horizontalLineTo(5f)
        close()
      }
    }
  }

  val TextIncrease: ImageVector by lazy {
    materialIcon("TextIncrease") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(0.99f, 19f)
        horizontalLineToRelative(2.42f)
        lineToRelative(1.27f, -3.58f)
        horizontalLineToRelative(5.65f)
        lineTo(11.59f, 19f)
        horizontalLineToRelative(2.42f)
        lineTo(8.75f, 5f)
        horizontalLineToRelative(-2.5f)
        lineTo(0.99f, 19f)
        close()
        moveTo(5.41f, 13.39f)
        lineTo(7.44f, 7.6f)
        horizontalLineToRelative(0.12f)
        lineToRelative(2.03f, 5.79f)
        horizontalLineTo(5.41f)
        close()
        moveTo(20f, 11f)
        horizontalLineToRelative(3f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(-3f)
        verticalLineToRelative(3f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(-3f)
        horizontalLineToRelative(-3f)
        verticalLineToRelative(-2f)
        horizontalLineToRelative(3f)
        verticalLineTo(8f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(3f)
        close()
      }
    }
  }

  val TextDecrease: ImageVector by lazy {
    materialIcon("TextDecrease") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(0.99f, 19f)
        horizontalLineToRelative(2.42f)
        lineToRelative(1.27f, -3.58f)
        horizontalLineToRelative(5.65f)
        lineTo(11.59f, 19f)
        horizontalLineToRelative(2.42f)
        lineTo(8.75f, 5f)
        horizontalLineToRelative(-2.5f)
        lineTo(0.99f, 19f)
        close()
        moveTo(5.41f, 13.39f)
        lineTo(7.44f, 7.6f)
        horizontalLineToRelative(0.12f)
        lineToRelative(2.03f, 5.79f)
        horizontalLineTo(5.41f)
        close()
        moveTo(23f, 11f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(-8f)
        verticalLineToRelative(-2f)
        horizontalLineToRelative(8f)
        close()
      }
    }
  }

  val ArrowDownward: ImageVector by lazy {
    materialIcon("ArrowDownward") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(20f, 12f)
        lineToRelative(-1.41f, -1.41f)
        lineTo(13f, 16.17f)
        verticalLineTo(4f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(12.17f)
        lineToRelative(-5.58f, -5.59f)
        lineTo(4f, 12f)
        lineToRelative(8f, 8f)
        lineToRelative(8f, -8f)
        close()
      }
    }
  }

  val CleaningServices: ImageVector by lazy {
    materialIcon("CleaningServices") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(16f, 11f)
        horizontalLineToRelative(-1f)
        verticalLineTo(3f)
        curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
        horizontalLineToRelative(-2f)
        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
        verticalLineToRelative(8f)
        horizontalLineTo(8f)
        curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
        verticalLineToRelative(7f)
        horizontalLineToRelative(18f)
        verticalLineToRelative(-7f)
        curveToRelative(0f, -2.76f, -2.24f, -5f, -5f, -5f)
        close()
        moveTo(19f, 21f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(-3f)
        curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
        reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
        verticalLineToRelative(3f)
        horizontalLineToRelative(-2f)
        verticalLineToRelative(-3f)
        curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
        reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
        verticalLineToRelative(3f)
        horizontalLineTo(9f)
        verticalLineToRelative(-3f)
        curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
        reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
        verticalLineToRelative(3f)
        horizontalLineTo(5f)
        verticalLineToRelative(-5f)
        curveToRelative(0f, -1.65f, 1.35f, -3f, 3f, -3f)
        horizontalLineToRelative(8f)
        curveToRelative(1.65f, 0f, 3f, 1.35f, 3f, 3f)
        verticalLineToRelative(5f)
        close()
      }
    }
  }

  val Link: ImageVector by lazy {
    materialIcon("Link") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(3.9f, 12f)
        curveToRelative(0f, -1.71f, 1.39f, -3.1f, 3.1f, -3.1f)
        horizontalLineToRelative(4f)
        verticalLineTo(7f)
        horizontalLineTo(7f)
        curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
        reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
        horizontalLineToRelative(4f)
        verticalLineToRelative(-1.9f)
        horizontalLineTo(7f)
        curveToRelative(-1.71f, 0f, -3.1f, -1.39f, -3.1f, -3.1f)
        close()
        moveTo(8f, 13f)
        horizontalLineToRelative(8f)
        verticalLineToRelative(-2f)
        horizontalLineTo(8f)
        verticalLineToRelative(2f)
        close()
        moveTo(17f, 7f)
        horizontalLineToRelative(-4f)
        verticalLineToRelative(1.9f)
        horizontalLineToRelative(4f)
        curveToRelative(1.71f, 0f, 3.1f, 1.39f, 3.1f, 3.1f)
        reflectiveCurveToRelative(-1.39f, 3.1f, -3.1f, 3.1f)
        horizontalLineToRelative(-4f)
        verticalLineTo(17f)
        horizontalLineToRelative(4f)
        curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
        reflectiveCurveToRelative(-2.24f, -5f, -5f, -5f)
        close()
      }
    }
  }

  val LinkOff: ImageVector by lazy {
    materialIcon("LinkOff") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(17f, 7f)
        horizontalLineToRelative(-4f)
        verticalLineToRelative(1.9f)
        horizontalLineToRelative(4f)
        curveToRelative(1.71f, 0f, 3.1f, 1.39f, 3.1f, 3.1f)
        curveToRelative(0f, 1.43f, -0.98f, 2.63f, -2.31f, 2.98f)
        lineToRelative(1.46f, 1.46f)
        curveTo(20.88f, 15.61f, 22f, 13.95f, 22f, 12f)
        curveToRelative(0f, -2.76f, -2.24f, -5f, -5f, -5f)
        close()
        moveTo(16f, 11f)
        horizontalLineToRelative(-2.19f)
        lineToRelative(2f, 2f)
        horizontalLineTo(16f)
        verticalLineToRelative(-2f)
        close()
        moveTo(2f, 4.27f)
        lineToRelative(3.11f, 3.11f)
        curveTo(3.29f, 8.12f, 2f, 9.91f, 2f, 12f)
        curveToRelative(0f, 2.76f, 2.24f, 5f, 5f, 5f)
        horizontalLineToRelative(4f)
        verticalLineToRelative(-1.9f)
        horizontalLineTo(7f)
        curveToRelative(-1.71f, 0f, -3.1f, -1.39f, -3.1f, -3.1f)
        curveToRelative(0f, -1.59f, 1.21f, -2.9f, 2.76f, -3.07f)
        lineTo(8.73f, 11f)
        horizontalLineTo(8f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(2.73f)
        lineTo(13f, 15.27f)
        verticalLineTo(17f)
        horizontalLineToRelative(1.73f)
        lineToRelative(4.01f, 4.01f)
        lineToRelative(1.41f, -1.41f)
        lineTo(3.41f, 2.86f)
        lineTo(2f, 4.27f)
        close()
      }
    }
  }

  val Radar: ImageVector by lazy {
    materialIcon("Radar") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(19.07f, 4.93f)
        lineToRelative(-1.41f, 1.41f)
        curveTo(19.1f, 7.79f, 20f, 9.79f, 20f, 12f)
        curveToRelative(0f, 4.42f, -3.58f, 8f, -8f, 8f)
        reflectiveCurveToRelative(-8f, -3.58f, -8f, -8f)
        curveToRelative(0f, -4.08f, 3.05f, -7.44f, 7f, -7.93f)
        verticalLineToRelative(2.02f)
        curveTo(8.16f, 6.57f, 6f, 9.03f, 6f, 12f)
        curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
        reflectiveCurveToRelative(6f, -2.69f, 6f, -6f)
        curveToRelative(0f, -1.66f, -0.67f, -3.16f, -1.76f, -4.24f)
        lineToRelative(-1.41f, 1.41f)
        curveTo(15.55f, 9.9f, 16f, 10.9f, 16f, 12f)
        curveToRelative(0f, 2.21f, -1.79f, 4f, -4f, 4f)
        reflectiveCurveToRelative(-4f, -1.79f, -4f, -4f)
        curveToRelative(0f, -1.86f, 1.28f, -3.41f, 3f, -3.86f)
        verticalLineToRelative(2.14f)
        curveToRelative(-0.6f, 0.35f, -1f, 0.98f, -1f, 1.72f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
        curveToRelative(0f, -0.74f, -0.4f, -1.38f, -1f, -1.72f)
        verticalLineTo(2f)
        horizontalLineToRelative(-1f)
        curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
        reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
        reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
        curveToRelative(0f, -2.76f, -1.12f, -5.26f, -2.93f, -7.07f)
        close()
      }
    }
  }

  val Terminal: ImageVector by lazy {
    materialIcon("Terminal") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(20f, 4f)
        horizontalLineTo(4f)
        curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
        verticalLineToRelative(12f)
        curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
        horizontalLineToRelative(16f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
        verticalLineTo(6f)
        curveToRelative(0f, -1.1f, -0.89f, -2f, -2f, -2f)
        close()
        moveTo(20f, 18f)
        horizontalLineTo(4f)
        verticalLineTo(8f)
        horizontalLineToRelative(16f)
        verticalLineToRelative(10f)
        close()
        moveTo(18f, 17f)
        horizontalLineToRelative(-6f)
        verticalLineToRelative(-2f)
        horizontalLineToRelative(6f)
        verticalLineToRelative(2f)
        close()
        moveTo(7.5f, 17f)
        lineToRelative(-1.41f, -1.41f)
        lineTo(8.67f, 13f)
        lineToRelative(-2.59f, -2.59f)
        lineTo(7.5f, 9f)
        lineToRelative(4f, 4f)
        lineToRelative(-4f, 4f)
        close()
      }
    }
  }

  val NotificationsActive: ImageVector by lazy {
    materialIcon("NotificationsActive") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(7.58f, 4.08f)
        lineTo(6.15f, 2.65f)
        curveTo(3.75f, 4.48f, 2.17f, 7.3f, 2.03f, 10.5f)
        horizontalLineToRelative(2f)
        curveToRelative(0.15f, -2.65f, 1.51f, -4.97f, 3.55f, -6.42f)
        close()
        moveTo(19.97f, 10.5f)
        horizontalLineToRelative(2f)
        curveToRelative(-0.15f, -3.2f, -1.73f, -6.02f, -4.12f, -7.85f)
        lineToRelative(-1.42f, 1.43f)
        curveToRelative(2.02f, 1.45f, 3.39f, 3.77f, 3.54f, 6.42f)
        close()
        moveTo(18f, 11f)
        curveToRelative(0f, -3.07f, -1.64f, -5.64f, -4.5f, -6.32f)
        verticalLineTo(4f)
        curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
        reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
        verticalLineToRelative(0.68f)
        curveTo(7.63f, 5.36f, 6f, 7.92f, 6f, 11f)
        verticalLineToRelative(5f)
        lineToRelative(-2f, 2f)
        verticalLineToRelative(1f)
        horizontalLineToRelative(16f)
        verticalLineToRelative(-1f)
        lineToRelative(-2f, -2f)
        verticalLineToRelative(-5f)
        close()
        moveTo(12f, 22f)
        curveToRelative(0.14f, 0f, 0.27f, -0.01f, 0.4f, -0.04f)
        curveToRelative(0.65f, -0.14f, 1.18f, -0.58f, 1.44f, -1.18f)
        curveToRelative(0.1f, -0.24f, 0.15f, -0.5f, 0.15f, -0.78f)
        horizontalLineToRelative(-4f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2.01f, 2f)
        close()
      }
    }
  }

  val StopCircle: ImageVector by lazy {
    materialIcon("StopCircle") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 2f)
        curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
        reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
        reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
        reflectiveCurveTo(17.52f, 2f, 12f, 2f)
        close()
        moveTo(16f, 16f)
        horizontalLineTo(8f)
        verticalLineTo(8f)
        horizontalLineToRelative(8f)
        verticalLineToRelative(8f)
        close()
      }
    }
  }

  val VpnKey: ImageVector by lazy {
    materialIcon("VpnKey") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(12.65f, 10f)
        curveTo(11.83f, 7.67f, 9.61f, 6f, 7f, 6f)
        curveToRelative(-3.31f, 0f, -6f, 2.69f, -6f, 6f)
        reflectiveCurveToRelative(2.69f, 6f, 6f, 6f)
        curveToRelative(2.61f, 0f, 4.83f, -1.67f, 5.65f, -4f)
        horizontalLineTo(17f)
        verticalLineToRelative(4f)
        horizontalLineToRelative(4f)
        verticalLineToRelative(-4f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-4f)
        horizontalLineTo(12.65f)
        close()
        moveTo(7f, 14f)
        curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
        reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
        reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
        reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
        close()
      }
    }
  }

  val DeleteSweep: ImageVector by lazy {
    materialIcon("DeleteSweep") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(15f, 16f)
        horizontalLineToRelative(4f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(-4f)
        close()
        moveTo(15f, 8f)
        horizontalLineToRelative(7f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(-7f)
        close()
        moveTo(15f, 12f)
        horizontalLineToRelative(6f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(-6f)
        close()
        moveTo(3f, 18f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        horizontalLineToRelative(6f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
        verticalLineTo(8f)
        horizontalLineTo(3f)
        verticalLineToRelative(10f)
        close()
        moveTo(14f, 5f)
        horizontalLineToRelative(-3f)
        lineToRelative(-1f, -1f)
        horizontalLineTo(6f)
        lineTo(5f, 5f)
        horizontalLineTo(2f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(12f)
        close()
      }
    }
  }

  val History: ImageVector by lazy {
    materialIcon("History") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(13f, 3f)
        curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
        horizontalLineTo(1f)
        lineToRelative(3.89f, 3.89f)
        lineToRelative(0.07f, 0.14f)
        lineTo(9f, 12f)
        horizontalLineTo(6f)
        curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
        reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
        reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
        curveToRelative(-1.93f, 0f, -3.68f, -0.79f, -4.94f, -2.06f)
        lineToRelative(-1.42f, 1.42f)
        curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
        curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
        reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
        close()
        moveTo(12f, 8f)
        verticalLineToRelative(5f)
        lineToRelative(4.28f, 2.54f)
        lineToRelative(0.72f, -1.21f)
        lineToRelative(-3.5f, -2.08f)
        verticalLineTo(8f)
        horizontalLineTo(12f)
        close()
      }
    }
  }

  val PushPinFilled: ImageVector by lazy {
    materialIcon("PushPinFilled") {
      path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
        moveTo(16f, 9f)
        verticalLineTo(4f)
        lineToRelative(1f, 0f)
        curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
        verticalLineToRelative(0f)
        curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
        horizontalLineTo(7f)
        curveTo(6.45f, 2f, 6f, 2.45f, 6f, 3f)
        verticalLineToRelative(0f)
        curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
        lineToRelative(1f, 0f)
        verticalLineToRelative(5f)
        curveToRelative(0f, 1.66f, -1.34f, 3f, -3f, 3f)
        horizontalLineToRelative(0f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(5.97f)
        verticalLineToRelative(7f)
        lineToRelative(1f, 1f)
        lineToRelative(1f, -1f)
        verticalLineToRelative(-7f)
        horizontalLineTo(19f)
        verticalLineToRelative(-2f)
        horizontalLineToRelative(0f)
        curveTo(17.34f, 12f, 16f, 10.66f, 16f, 9f)
        close()
      }
    }
  }

  val PushPinOutlined: ImageVector by lazy {
    materialIcon("PushPinOutlined") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(14f, 4f)
        verticalLineToRelative(5f)
        curveToRelative(0f, 1.12f, 0.37f, 2.16f, 1f, 3f)
        horizontalLineTo(9f)
        curveToRelative(0.65f, -0.86f, 1f, -1.9f, 1f, -3f)
        verticalLineTo(4f)
        horizontalLineTo(14f)
        moveTo(17f, 2f)
        horizontalLineTo(7f)
        curveTo(6.45f, 2f, 6f, 2.45f, 6f, 3f)
        curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
        horizontalLineToRelative(1f)
        verticalLineToRelative(5f)
        curveToRelative(0f, 1.66f, -1.34f, 3f, -3f, 3f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(5.97f)
        verticalLineToRelative(7f)
        lineToRelative(1f, 1f)
        lineToRelative(1f, -1f)
        verticalLineToRelative(-7f)
        horizontalLineTo(19f)
        verticalLineToRelative(-2f)
        curveToRelative(-1.66f, 0f, -3f, -1.34f, -3f, -3f)
        verticalLineTo(4f)
        horizontalLineToRelative(1f)
        curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
        curveTo(18f, 2.45f, 17.55f, 2f, 17f, 2f)
        close()
      }
    }
  }

  val SubdirectoryArrowLeft: ImageVector by lazy {
    materialIcon("SubdirectoryArrowLeft") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(11f, 9f)
        lineToRelative(1.42f, 1.42f)
        lineTo(8.83f, 14f)
        horizontalLineTo(18f)
        verticalLineTo(4f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(12f)
        horizontalLineTo(8.83f)
        lineToRelative(3.59f, 3.58f)
        lineTo(11f, 21f)
        lineToRelative(-6f, -6f)
        lineToRelative(6f, -6f)
        close()
      }
    }
  }

  private inline fun materialIcon(
    name: String,
    block: ImageVector.Builder.() -> Unit,
  ): ImageVector {
    return ImageVector.Builder(
      name = name,
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
    ).apply(block).build()
  }
}
