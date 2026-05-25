package com.bytespath.tictactow

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    initialPlayer1: String,
    initialPlayer2: String,
    initialColor1: Int,
    initialColor2: Int,
    isDarkMode: Boolean,
    appBgColor: Int,
    appContentColor: Int,
    onStartGame: (String, String, Int, Int, Boolean) -> Unit,
    onViewScoreboard: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var player1 by remember { mutableStateOf(initialPlayer1) }
    var player2 by remember { mutableStateOf(initialPlayer2) }
    var color1 by remember { mutableStateOf(Color(initialColor1)) }
    var color2 by remember { mutableStateOf(Color(initialColor2)) }
    
    // Set to true so the AdView is created and starts loading immediately.
    // If it fails, the onAdFailed callback will hide it.
    var isBannerVisible by remember { mutableStateOf(true) }

    val themeBgColor = Color(appBgColor)
    val themeContentColor = Color(appContentColor)

    val bgColor = if (isDarkMode) Color.Black else themeBgColor
    val cardBg = if (isDarkMode) Color(0xFF1E1E1E) else Color.White

    // Final Production Banner Ad Unit ID
    val bannerAdUnitId = "ca-app-pub-3724884063614893/2290731388"

    Scaffold(
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
        ) {
            // Add DoodleBackground
            DoodleBackground(
                baseColor = themeBgColor,
                isDarkMode = isDarkMode,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(60.dp))

                Image(
                    painter = painterResource(id = R.drawable.newlogo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(150.dp),
                    contentScale = ContentScale.Fit
                )
                
                Spacer(modifier = Modifier.height(40.dp))

                // Player Setup Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("2 - Players", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp), color = themeContentColor)
                        
                        // Player 1 Row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = player1,
                                onValueChange = { player1 = it },
                                label = { Text("Player X", color = themeContentColor) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, color = themeContentColor),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = themeContentColor,
                                    unfocusedTextColor = themeContentColor,
                                    focusedLabelColor = themeContentColor,
                                    unfocusedLabelColor = themeContentColor,
                                    cursorColor = themeContentColor,
                                    focusedBorderColor = themeContentColor,
                                    unfocusedBorderColor = themeContentColor.copy(alpha = 0.5f)
                                )
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            ColorDropdown(
                                selectedColor = color1,
                                otherPlayerColor = color2,
                                onColorSelected = { color1 = it }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Player 2 Row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = player2,
                                onValueChange = { player2 = it },
                                label = { Text("Player O", color = themeContentColor) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, color = themeContentColor),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = themeContentColor,
                                    unfocusedTextColor = themeContentColor,
                                    focusedLabelColor = themeContentColor,
                                    unfocusedLabelColor = themeContentColor,
                                    cursorColor = themeContentColor,
                                    focusedBorderColor = themeContentColor,
                                    unfocusedBorderColor = themeContentColor.copy(alpha = 0.5f)
                                )
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            ColorDropdown(
                                selectedColor = color2,
                                otherPlayerColor = color1,
                                onColorSelected = { color2 = it }
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Start Game Button
                        Button(
                            onClick = { onStartGame(player1, player2, color1.toArgb(), color2.toArgb(), false) },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = themeContentColor)
                        ) {
                            Text("Start Game (2P)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (isDarkMode) Color.Black else Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Single Player Button
                Button(
                    onClick = { onStartGame(player1, player2, color1.toArgb(), color2.toArgb(), true) },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = themeContentColor.copy(alpha = 1f))
                ) {
                    Text("Play vs Computer", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (isDarkMode) Color.Black else Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scoreboard Button
                Button(
                    onClick = onViewScoreboard,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = themeContentColor.copy(alpha = 1f))
                ) {
                    Text("View Scoreboard", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (isDarkMode) Color.Black else Color.White)
                }
                
                Spacer(modifier = Modifier.height(24.dp))

                // Banner Ad Integration with Error Handling
                AnimatedVisibility(visible = isBannerVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(cardBg.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        BannerAdView(
                            adUnitId = bannerAdUnitId,
                            onAdLoaded = { isBannerVisible = true },
                            onAdFailed = { isBannerVisible = false }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Settings Button Top Right
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 40.dp, end = 10.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                IconButton(
                    onClick = onOpenSettings,
                ) {
                    Icon(Icons.Default.Settings, "Settings", tint = themeContentColor)
                }
            }
        }
    }
}
