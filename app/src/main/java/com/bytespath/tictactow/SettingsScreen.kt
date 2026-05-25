package com.bytespath.tictactow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ThemePreset(val name: String, val bgColor: Color, val contentColor: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    isTwoPlayerMode: Boolean,
    appBgColor: Int,
    appContentColor: Int,
    onThemeToggle: (Boolean) -> Unit,
    onTwoPlayerModeToggle: (Boolean) -> Unit,
    onUpdateColors: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val themeBgColor = Color(appBgColor)
    val themeContentColor = Color(appContentColor)

    // Use black background for dark mode, otherwise user theme
    val bgColor = if (isDarkMode) Color.Black else themeBgColor
    
    val cardBg = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkMode) Color.White else Color.Black

    val allThemes = listOf(
        ThemePreset("Standard White", Color.White, Color.Black),
        ThemePreset("Classic Blue", Color(0xFFBBDEFB), Color(0xFF2196F3)),
        ThemePreset("Dark Red", Color(0xFF8B0000), Color(0xFFFFCDD2)),
        ThemePreset("Crimson Red", Color(0xFFFFCDD2), Color(0xFFDC143C)),
        ThemePreset("Blue Marble", Color(0xFFE3F2FD), Color(0xFF1565C0)),
        ThemePreset("Varden", Color(0xFFFFFACD), Color(0xFF8B4513)),
        ThemePreset("Cosmos Blue", Color(0xFFE0FFFF), Color(0xFF191970)),
        ThemePreset("Blue Obsidian", Color(0xFFCFD8DC), Color(0xFF263238)),
        ThemePreset("Russet Oak", Color(0xFFFFE0B2), Color(0xFFBF360C)),
        ThemePreset("Golden Harvest", Color(0xFFFFF8E1), Color(0xFFFF8F00)),
        ThemePreset("Pumpkin Spice", Color(0xFFFFCCBC), Color(0xFFE64A19)),
        ThemePreset("Forest Moss", Color(0xFFE8F5E9), Color(0xFF2E7D32)),
        ThemePreset("Toasted Almond", Color(0xFFEFEBE9), Color(0xFF5D4037)),
        ThemePreset("Deep Bark", Color(0xFFD7CCC8), Color(0xFF3E2723)),
        ThemePreset("Amethyst Shadow", Color(0xFFF3E5F5), Color(0xFF7B1FA2)),
        ThemePreset("Desert Rose", Color(0xFFFCE4EC), Color(0xFFC2185B)),
        ThemePreset("Lagoon Blue", Color(0xFFE0F2F1), Color(0xFF00695C)),
        ThemePreset("Coral Reef", Color(0xFFFFEBEE), Color(0xFFC62828)),
        ThemePreset("Midnight Sky", Color(0xFFECEFF1), Color(0xFF37474F)),
        ThemePreset("Sand Dune", Color(0xFFFFF3E0), Color(0xFF6D4C41)),
        ThemePreset("Mint", Color(0xFFF1F8E9), Color(0xFF388E3C)),
        ThemePreset("Ivory", Color(0xFFFFFFF0), Color(0xFF212121)),
        ThemePreset("Scarlet", Color(0xFFFFEBEE), Color(0xFFB71C1C)),
        ThemePreset("Teal Waters", Color(0xFFE0F2F1), Color(0xFF004D40)),
        ThemePreset("Golden Hour", Color(0xFFFFFDE7), Color(0xFFFF6F00)),
        ThemePreset("Obsidian", Color(0xFFFAFAFA), Color(0xFF212121)),
        ThemePreset("Gilded Moss", Color(0xFFF9FBE7), Color(0xFF827717)),
        ThemePreset("Crimson Ember", Color(0xFFFFE0B2), Color(0xFFD84315)),
        ThemePreset("Forest Fern", Color(0xFFE8F5E9), Color(0xFF1B5E20)),
        ThemePreset("Vanilla Cream", Color(0xFFFFF3E0), Color(0xFF5D4037)),
        ThemePreset("Slate River", Color(0xFFECEFF1), Color(0xFF455A64)),
        ThemePreset("Charcoal Ash", Color(0xFFF5F5F5), Color(0xFF424242)),
        
        // Additional Dark Mode Compatible Themes (Light Content)
        ThemePreset("Deep Ocean", Color(0xFF001F3F), Color(0xFFE0FFFF)),
        ThemePreset("Royal Purple", Color(0xFF4A148C), Color(0xFFE1BEE7)),
        ThemePreset("Charcoal Mint", Color(0xFF263238), Color(0xFFA5D6A7)),
        ThemePreset("Night Sky", Color(0xFF1A237E), Color(0xFFFFF9C4)),
        ThemePreset("Dark Slate", Color(0xFF212121), Color(0xFF80CBC4))
    )

    // Filter themes based on mode
    val displayedThemes = if (isDarkMode) {
        // In dark mode, background is black. Content must be light (high luminance)
        allThemes.filter { it.contentColor.luminance() > 0.5f }
    } else {
        // In light mode, show all (or filter for dark content if desired, but usually all work)
        allThemes
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold, color = textColor) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = textColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            DoodleBackground(
                baseColor = bgColor,
                isDarkMode = isDarkMode,
                modifier = Modifier.fillMaxSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("General", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.padding(bottom = 12.dp))

                        SettingsSwitchRow("Dark Mode", if (isDarkMode) Icons.Default.Star else Icons.Default.Face, isDarkMode, onThemeToggle, textColor)
                        SettingsSwitchRow("2P TableTop Mode", Icons.Default.Face, isTwoPlayerMode, onTwoPlayerModeToggle, textColor)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Select Theme", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.padding(bottom = 12.dp))
                        
                        val rows = displayedThemes.chunked(4)
                        if (rows.isEmpty()) {
                            Text("No themes available for this mode.", color = textColor)
                        } else {
                            rows.forEach { rowThemes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    rowThemes.forEach { theme ->
                                        ThemePreviewItem(
                                            theme = theme,
                                            isSelected = theme.bgColor == themeBgColor && theme.contentColor == themeContentColor,
                                            onClick = { onUpdateColors(theme.bgColor.toArgb(), theme.contentColor.toArgb()) }
                                        )
                                    }
                                    repeat(4 - rowThemes.size) {
                                        Spacer(modifier = Modifier.size(60.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThemePreviewItem(
    theme: ThemePreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(60.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(theme.bgColor)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) theme.contentColor else Color.Gray,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Inner circle for content color
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(theme.contentColor)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = theme.name,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = Color.Gray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
