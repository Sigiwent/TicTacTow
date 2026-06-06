package com.bytespath.tictactow

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bytespath.tictactow.ui.theme.TicTacToWTheme
import com.google.android.gms.ads.MobileAds
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.UnityAds

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()
    
    companion object {
        private const val INTERSTITIAL_AD_UNIT = "ca-app-pub-3724884063614893/5172863833"
        private const val UNITY_GAME_ID = "6124756"
        private const val UNITY_PLACEMENT_ID = "Unity_TicTacTow_the_game_"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        // Initialize Unity Ads
        UnityAds.initialize(applicationContext, UNITY_GAME_ID, false, object : IUnityAdsInitializationListener {
            override fun onInitializationComplete() {
                Log.d("UnityAds", "Unity Ads Initialization Complete")
            }
            override fun onInitializationFailed(error: UnityAds.UnityAdsInitializationError?, message: String?) {
                Log.e("UnityAds", "Unity Ads Initialization Failed: $message")
            }
        })

        // Initialize Google Mobile Ads
        MobileAds.initialize(this@MainActivity) {
            preloadInterstitialAd(
                this@MainActivity,
                INTERSTITIAL_AD_UNIT
            )
        }

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val isTwoPlayerMode by viewModel.isTwoPlayerMode.collectAsState()
            val appThemeColors by viewModel.appThemeColors.collectAsState()
            val scores by viewModel.scores.collectAsState()
            
            TicTacToWTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    NavHost(navController = navController, startDestination = "splash") {
                        composable("splash") {
                            SplashScreen(onTimeout = {
                                navController.navigate("home") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            })
                        }
                        
                        composable("home") {
                            val (p1, p2) = viewModel.getSavedPlayerNames()
                            val (c1, c2) = viewModel.getSavedPlayerColors()
                            
                            HomeScreen(
                                initialPlayer1 = p1,
                                initialPlayer2 = p2,
                                initialColor1 = c1,
                                initialColor2 = c2,
                                isDarkMode = isDarkMode,
                                appBgColor = appThemeColors.first,
                                appContentColor = appThemeColors.second,
                                onStartGame = { player1, player2, color1, color2, isSinglePlayer ->
                                    viewModel.savePlayerNames(player1, player2)
                                    viewModel.savePlayerColors(color1, color2)
                                    navController.navigate("game/$player1/$player2/$color1/$color2/$isSinglePlayer")
                                },
                                onViewScoreboard = {
                                    showInterstitialAd(this@MainActivity, INTERSTITIAL_AD_UNIT) {
                                        navController.navigate("scoreboard")
                                    }
                                },
                                onOpenSettings = { navController.navigate("settings") }
                            )
                        }
                        
                        composable("settings") {
                            SettingsScreen(
                                isDarkMode = isDarkMode,
                                isTwoPlayerMode = isTwoPlayerMode,
                                appBgColor = appThemeColors.first,
                                appContentColor = appThemeColors.second,
                                onThemeToggle = { viewModel.toggleTheme(it) },
                                onTwoPlayerModeToggle = { viewModel.toggleTwoPlayerMode(it) },
                                onUpdateColors = { bg, content ->
                                    viewModel.updateAppThemeColors(
                                        bg,
                                        content
                                    )
                                },
                                onBack = { navController.popBackStack() },
                            )
                        }
                        
                        composable(
                            "game/{p1}/{p2}/{c1}/{c2}/{singlePlayer}",
                            arguments = listOf(
                                navArgument("p1") { type = NavType.StringType },
                                navArgument("p2") { type = NavType.StringType },
                                navArgument("c1") { type = NavType.IntType },
                                navArgument("c2") { type = NavType.IntType },
                                navArgument("singlePlayer") { type = NavType.BoolType }
                            )
                        ) { backStackEntry ->
                            val p1 = backStackEntry.arguments?.getString("p1") ?: "Player 1"
                            val p2 = backStackEntry.arguments?.getString("p2") ?: "Player 2"
                            val c1 = backStackEntry.arguments?.getInt("c1") ?: Color.BLUE
                            val c2 = backStackEntry.arguments?.getInt("c2") ?: Color.RED
                            val isSinglePlayer = backStackEntry.arguments?.getBoolean("singlePlayer") ?: false
                            
                            TicTacToeGameScreen(
                                player1Name = p1,
                                player2Name = p2,
                                player1Color = c1,
                                player2Color = c2,
                                isTwoPlayerMode = isTwoPlayerMode,
                                isSinglePlayer = isSinglePlayer,
                                appBgColor = appThemeColors.first,
                                appContentColor = appThemeColors.second,
                                onGameEnd = { winner ->
                                    viewModel.recordGameResult(winner, p1, p2)

                                    if (shouldShowGameEndAd()) {
                                        showInterstitialAd(this@MainActivity, INTERSTITIAL_AD_UNIT) {}
                                    }
                                },
                                onGoToScoreboard = {
                                    showInterstitialAd(this@MainActivity, INTERSTITIAL_AD_UNIT) {
                                        navController.navigate("scoreboard")
                                    }
                                },
                                onBack = {
                                    showInterstitialAd(this@MainActivity, INTERSTITIAL_AD_UNIT) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                        
                        composable("scoreboard") {
                            ScoreboardScreen(
                                scores = scores,
                                appBgColor = appThemeColors.first,
                                onBack = { 
                                    navController.popBackStack("home", inclusive = false)
                                },
                                onResetScores = { viewModel.resetScores() }
                            )
                        }
                    }
                }
            }
        }
    }
}
