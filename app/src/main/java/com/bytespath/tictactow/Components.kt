package com.bytespath.tictactow

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

// Helper function
fun Color.darkenColor(factor: Float): Color {
    val argb = this.toArgb()
    val alpha = android.graphics.Color.alpha(argb)
    val red = (android.graphics.Color.red(argb) * (1f - factor)).toInt()
    val green = (android.graphics.Color.green(argb) * (1f - factor)).toInt()
    val blue = (android.graphics.Color.blue(argb) * (1f - factor)).toInt()
    return Color(red, green, blue, alpha)
}

@Composable
fun ColorDropdown(
    selectedColor: Color,
    otherPlayerColor: Color,
    onColorSelected: (Color) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = listOf(Color.Red, Color.Blue, Color.Green, Color.Magenta, Color.Cyan, Color(0xFFFFA500))

    Box {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(selectedColor)
                .border(2.dp, Color.Gray, CircleShape)
                .clickable { expanded = true }
        )

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            colors.forEach { color ->
                if (color != otherPlayerColor) {
                    DropdownMenuItem(
                        text = {
                            Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(color))
                        },
                        onClick = {
                            onColorSelected(color)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSwitchRow(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, checked: Boolean, onCheckedChange: (Boolean) -> Unit, textColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = textColor, modifier = Modifier.padding(end = 12.dp))
            Text(text, fontSize = 16.sp, color = textColor)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ColorGrid(options: List<Color>, selected: Color, onSelect: (Color) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { color ->
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (color == selected) 3.dp else 0.dp,
                        color = Color.Gray,
                        shape = CircleShape
                    )
                    .clickable { onSelect(color) }
            )
        }
    }
}

@Composable
fun ConfettiEffect() {
    val particles = remember {
        List(100) {
            Particle(
                x = Random.nextFloat() * 1000, 
                y = -Random.nextFloat() * 500, 
                vx = (Random.nextFloat() - 0.5f) * 10,
                vy = Random.nextFloat() * 10 + 5,
                color = Color(Random.nextLong(0xFF000000, 0xFFFFFFFF))
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition()
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val currentY = (p.y + time * (p.vy / 5)) % size.height
            val currentX = (p.x + time * (p.vx / 5) + size.width) % size.width

            drawCircle(
                color = p.color,
                radius = 8f,
                center = Offset(currentX, currentY)
            )
        }
    }
}

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color
)

@Composable
fun DoodleBackground(
    baseColor: Color,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val patternColor = if (isDarkMode) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f)
    
    Canvas(modifier = modifier.fillMaxSize().background(baseColor)) {
        val gridSize = 100.dp.toPx()
        val rows = (size.height / gridSize).toInt() + 1
        val cols = (size.width / gridSize).toInt() + 1
        
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val x = j * gridSize + gridSize / 2
                val y = i * gridSize + gridSize / 2
                
                // Draw decorative elements instead of using an image
                if ((i + j) % 2 == 0) {
                    // Draw a small O
                    drawCircle(
                        color = patternColor,
                        radius = gridSize / 4,
                        center = Offset(x, y),
                        style = Stroke(width = 2.dp.toPx())
                    )
                } else {
                    // Draw a small X
                    val sizeX = gridSize / 4
                    drawLine(
                        color = patternColor,
                        start = Offset(x - sizeX, y - sizeX),
                        end = Offset(x + sizeX, y + sizeX),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawLine(
                        color = patternColor,
                        start = Offset(x + sizeX, y - sizeX),
                        end = Offset(x - sizeX, y + sizeX),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
        }
    }
}
