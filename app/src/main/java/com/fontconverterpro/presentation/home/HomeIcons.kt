package com.fontconverterpro.presentation.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private fun icon(path: String): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            pathData = addPathNodes(path),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
        .build()

object HomeIcons {
    val newDocument = icon("M6 2h9l5 5v15H6z M14 3v5h5 M13 11v8 M9 15h8")
    val keyboard = icon("M3 6h18v12H3z M6 10h1 M10 10h1 M14 10h1 M17 10h1 M8 14h8")
    val phonetic = icon("M4 7h14 l-3 -3 M20 17H6 l3 3")
    val toUnicode = icon("M4 12h15 M13 6l6 6 -6 6")
    val toBijoy = icon("M20 12H5 M11 6l-6 6 6 6")
    val folder = icon("M3 6h7l2 3h9v11H3z")
    val font = icon("M5 20L12 4l7 16 M8 14h8")
}
