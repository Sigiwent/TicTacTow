package com.bytespath.tictactow

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeGameScreen(
    player1Name: String,
    player2Name: String,
    player1Color: Int,
    player2Color: Int,
    isTwoPlayerMode: Boolean,
    isSinglePlayer: Boolean, 
    appBgColor: Int,
    appContentColor: Int,
    onGameEnd: (String?) -> Unit,
    onGoToScoreboard: () -> Unit,
    onBack: () -> Unit
) {
    var board by remember { mutableStateOf(List(9) { "" }) }
    var currentPlayer by remember { mutableStateOf("X") }
    var winner by remember { mutableStateOf<String?>(null) }
    var gameEnded by remember { mutableStateOf(false) }
    var showWinDialog by remember { mutableStateOf(false) }
    
    // Initialize to true so the AdView is created and starts loading immediately
    var isTopBannerVisible by remember { mutableStateOf(true) }
    var isBottomBannerVisible by remember { mutableStateOf(true) }

    val context = LocalContext.current
    var mInterstitialAd by remember { mutableStateOf<InterstitialAd?>(null) }

    fun loadAd() {
        // Using Test ID for Interstitial
        loadInterstitialAd(
            context,
            "ca-app-pub-3940256099942544/1033173712",
            onAdLoaded = { mInterstitialAd = it },
            onAdFailedToLoad = { mInterstitialAd = null }
        )
    }

    LaunchedEffect(Unit) {
        loadAd()
    }

    val p1Color = Color(player1Color)
    val p2Color = Color(player2Color)

    // Use "Computer" as name if single player for logic
    val actualPlayer2Name = if (isSinglePlayer) "Computer" else player2Name

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val themeBgColor = if (isDark) Color.Black else Color(appBgColor)
    val themeContentColor = Color(appContentColor)

    val cardBg = if (isDark) DarkCardBg else LightCardBg
    val textColor = if (isDark) DarkText else LightText

    val targetRotation = if (isTwoPlayerMode && currentPlayer == "O" && !isSinglePlayer) 180f else 0f
    val rotation by animateFloatAsState(targetValue = targetRotation, animationSpec = tween(500))

    // Production Banner Ad Unit ID
    val bannerAdUnitId = "ca-app-pub-3724884063614893/2290731388"

    fun checkWinner(board: List<String>): String? {
        val winPatterns = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (pattern in winPatterns) {
            val (a, b, c) = pattern
            if (board[a].isNotEmpty() && board[a] == board[b] && board[a] == board[c]) {
                return board[a]
            }
        }
        return null
    }

    fun minimax(board: MutableList<String>, depth: Int, isMaximizing: Boolean): Int {
        val result = checkWinner(board)
        if (result == "O") return 10 - depth
        if (result == "X") return depth - 10
        if (board.none { it.isEmpty() }) return 0

        if (isMaximizing) {
            var bestScore = Int.MIN_VALUE
            for (i in board.indices) {
                if (board[i].isEmpty()) {
                    board[i] = "O"
                    val score = minimax(board, depth + 1, false)
                    board[i] = ""
                    bestScore = max(score, bestScore)
                }
            }
            return bestScore
        } else {
            var bestScore = Int.MAX_VALUE
            for (i in board.indices) {
                if (board[i].isEmpty()) {
                    board[i] = "X"
                    val score = minimax(board, depth + 1, true)
                    board[i] = ""
                    bestScore = min(score, bestScore)
                }
            }
            return bestScore
        }
    }

    fun getBestMove(currentBoard: List<String>): Int {
        var bestScore = Int.MIN_VALUE
        var move = -1
        val boardMutable = currentBoard.toMutableList()

        // First move optimization
        if (currentBoard.count { it.isEmpty() } >= 8) {
            if (currentBoard[4].isEmpty()) return 4
            return listOf(0, 2, 6, 8).filter { currentBoard[it].isEmpty() }.randomOrNull() ?: 0
        }

        for (i in boardMutable.indices) {
            if (boardMutable[i].isEmpty()) {
                boardMutable[i] = "O"
                val score = minimax(boardMutable, 0, false)
                boardMutable[i] = ""
                if (score > bestScore) {
                    bestScore = score
                    move = i
                }
            }
        }
        return move
    }

    fun onCellClick(index: Int) {
        if (board[index].isEmpty() && !gameEnded) {
            if (isSinglePlayer && currentPlayer == "O") return

            val newBoard = board.toMutableList()
            newBoard[index] = currentPlayer
            board = newBoard

            val winSymbol = checkWinner(board)

            if (winSymbol != null) {
                val winName = if (winSymbol == "X") player1Name else actualPlayer2Name
                winner = winName
                gameEnded = true
                showWinDialog = true
                onGameEnd(winName)
            } else if (board.none { it.isEmpty() }) {
                winner = "Draw"
                gameEnded = true
                showWinDialog = true
                onGameEnd(null)
            } else {
                currentPlayer = if (currentPlayer == "X") "O" else "X"
            }
        }
    }

    // Computer Logic
    LaunchedEffect(currentPlayer) {
        if (isSinglePlayer && currentPlayer == "O" && !gameEnded) {
            delay(500)

            val bestMove = getBestMove(board)

            if (bestMove != -1) {
                val newBoard = board.toMutableList()
                newBoard[bestMove] = "O"
                board = newBoard

                val winSymbol = checkWinner(board)
                if (winSymbol != null) {
                    winner = actualPlayer2Name
                    showWinDialog = true
                    onGameEnd(actualPlayer2Name)
                } else if (board.none { it.isEmpty() }) {
                    winner = "Draw"
                    gameEnded = true
                    showWinDialog = true
                    onGameEnd(null)
                } else {
                    currentPlayer = "X"
                }
            }
        }
    }

    fun resetGame() {
        board = List(9) { "" }
        val nextStart = if (Random.nextBoolean()) "X" else "O"
        currentPlayer = nextStart
        winner = null
        gameEnded = false
        showWinDialog = false
    }
    
    fun triggerAd(action: () -> Unit) {
        showWinDialog = false
        val activity = context.findActivity()
        if (mInterstitialAd != null && activity != null) {
            mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    mInterstitialAd = null
                    loadAd()
                    action()
                }

                override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                    mInterstitialAd = null
                    action()
                }
            }
            mInterstitialAd?.show(activity)
        } else {
            action()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TicTacToe Pro", fontWeight = FontWeight.ExtraBold, color = textColor) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = textColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            DoodleBackground(
                baseColor = themeBgColor,
                isDarkMode = isDark
            )

            // Content Container
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Banner Ad Container
                AnimatedVisibility(visible = isTopBannerVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(cardBg.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        BannerAdView(
                            adUnitId = bannerAdUnitId,
                            onAdLoaded = { isTopBannerVisible = true },
                            onAdFailed = { isTopBannerVisible = false }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // Game Area - Rotates
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f) // Fill remaining space
                        .rotate(rotation),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = (if (currentPlayer == "X") p1Color else p2Color).copy(alpha = 0.1f),
                                    border = BorderStroke(2.dp, if (currentPlayer == "X") p1Color else p2Color),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(currentPlayer, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (currentPlayer == "X") p1Color else p2Color)
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text("Current Turn", style = MaterialTheme.typography.labelMedium, color = textColor)
                                    Text(if (currentPlayer == "X") player1Name else actualPlayer2Name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textColor)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Card(
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            modifier = Modifier.aspectRatio(1f)
                        ) {
                            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                for (i in 0 until 3) {
                                    Row(modifier = Modifier.weight(1f)) {
                                        for (j in 0 until 3) {
                                            val index = i * 3 + j
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .padding(4.dp)
                                                    .background(
                                                        color = if (isDark) Color(0xFF2C2C2C) else Color(0xFFF5F5F5),
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable(onClick = { onCellClick(index) }),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (board[index].isNotEmpty()) {
                                                    Text(
                                                        text = board[index],
                                                        fontSize = 60.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (board[index] == "X") p1Color else p2Color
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

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Banner Ad Container
                AnimatedVisibility(visible = isBottomBannerVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(cardBg.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        BannerAdView(
                            adUnitId = bannerAdUnitId,
                            onAdLoaded = { isBottomBannerVisible = true },
                            onAdFailed = { isBottomBannerVisible = false }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (showWinDialog) {
                Dialog(onDismissRequest = { /* Prevent dismiss */ }) {
                    Box(contentAlignment = Alignment.Center) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                if (winner != "Draw") {
                                    val isComputerWin = isSinglePlayer && winner == actualPlayer2Name
                                    
                                    if (isComputerWin) {
                                        Text(
                                            text = "LOST",
                                            fontSize = 64.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text("Oh no, You Lost!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                    } else {
                                        Text(
                                            text = "WIN",
                                            fontSize = 64.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFFFD700) // Gold color
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text("Congratulations!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = themeContentColor)
                                        Text("$winner won!", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                                    }
                                } else {
                                    Text(
                                        text = "DRAW",
                                        fontSize = 64.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("It's a Draw!", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = { triggerAd { resetGame() } },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = themeContentColor)
                                ) {
                                    Icon(Icons.Default.Refresh, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Replay Game")
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { triggerAd(onGoToScoreboard) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = themeContentColor),
                                    border = BorderStroke(1.dp, themeContentColor)
                                ) {
                                    Icon(Icons.Default.DateRange, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("View Scoreboard")
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = { triggerAd(onBack) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.textButtonColors(contentColor = textColor)
                                ) {
                                    Icon(Icons.Default.Home, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Go Home")
                                }
                            }
                        }
                        val isComputerWin = isSinglePlayer && winner == actualPlayer2Name
                        if (winner != "Draw" && !isComputerWin) {
                            ConfettiEffect()
                        }
                    }
                }
            }
        }
    }
}
