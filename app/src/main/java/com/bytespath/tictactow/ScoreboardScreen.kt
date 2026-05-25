package com.bytespath.tictactow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreboardScreen(
    scores: List<PlayerScore>,
    appBgColor: Int,
    onBack: () -> Unit,
    onResetScores: () -> Unit
) {
    // Ensure we have access to these values.
    val textColorLight = Color.Black
    val textColorDark = Color.White
    
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val themeBgColor = if (isDark) Color.Black else Color(appBgColor)
    
    val textColor = if (isDark) textColorDark else textColorLight

    val primaryColors = listOf(
        Color(0xFFEF5350), // Red
        Color(0xFF42A5F5), // Blue
        Color(0xFF66BB6A), // Green
        Color(0xFFFFEE58)  // Yellow
    )

    fun getCardColor(index: Int, name: String): Color {
        return if (index < primaryColors.size) {
            primaryColors[index]
        } else {
            val random = Random(name.hashCode().toLong() + index)
            Color(random.nextInt(256), random.nextInt(256), random.nextInt(256))
        }
    }

    fun getContrastColor(color: Color): Color {
        return if (color.luminance() > 0.5) Color.Black else Color.White
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scoreboard", fontWeight = FontWeight.Bold, color = textColor) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = textColor)
                    }
                },
                actions = {
                    IconButton(onClick = onResetScores) {
                        Icon(Icons.Default.Refresh, "Reset", tint = textColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        // Use DoodleBackground here
        DoodleBackground(
            baseColor = themeBgColor,
            isDarkMode = isDark,
            modifier = Modifier.fillMaxSize()
        )
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                // Removed solid background here as DoodleBackground handles it
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                if (scores.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No games played yet.", color = if (isDark) Color.Gray else Color.DarkGray)
                    }
                } else {
                    Text("Player Stats", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp), color = textColor)

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        itemsIndexed(scores.sortedByDescending { it.wins }) { index, score ->
                            val cardColor = getCardColor(index, score.name)
                            val contentColor = getContrastColor(cardColor)
                            val borderColor = if (contentColor == Color.White) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.2f)

                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = cardColor),
                                border = BorderStroke(1.dp, borderColor)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = contentColor.copy(alpha = 0.2f),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    score.name.first().uppercase(),
                                                    fontWeight = FontWeight.Bold,
                                                    color = contentColor
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(score.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = contentColor)
                                            Text("Total Games: ${score.totalGames}", style = MaterialTheme.typography.bodyMedium, color = contentColor.copy(alpha = 0.8f))
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Wins", style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.8f))
                                            Text("${score.wins}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = contentColor)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LinearProgressIndicator(
                                        progress = { score.winPercentage / 100f },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = contentColor,
                                        trackColor = contentColor.copy(alpha = 0.3f),
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Win Rate: ${"%.1f".format(score.winPercentage)}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = contentColor,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
