package com.bytespath.tictactow

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.absoluteValue

// Define colors for Dark/Light themes and Scoreboard
val LightCardBg = Color.White
val DarkCardBg = Color(0xFF1E1E1E)
val LightText = Color.Black
val DarkText = Color.White

fun generateVibrantColor(key: String): Color {
    val hash = key.hashCode()
    val hue = (hash.absoluteValue % 360).toFloat()
    return Color.hsv(hue, 0.4f, 0.9f) // Pastel/Vibrant
}

fun Color.darken(factor: Float): Color {
    val argb = this.toArgb()
    val alpha = android.graphics.Color.alpha(argb)
    val red = (android.graphics.Color.red(argb) * (1f - factor)).toInt()
    val green = (android.graphics.Color.green(argb) * (1f - factor)).toInt()
    val blue = (android.graphics.Color.blue(argb) * (1f - factor)).toInt()
    return Color(red, green, blue, alpha)
}
