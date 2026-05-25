package com.bytespath.tictactow

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class PlayerScore(
    val name: String,
    val wins: Int = 0,
    val totalGames: Int = 0
) {
    val winPercentage: Float
        get() = if (totalGames > 0) (wins.toFloat() / totalGames) * 100 else 0f
}

class GameDataStore(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("tictactoe_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun savePlayerNames(player1: String, player2: String) {
        prefs.edit().putString("player1_name", player1).putString("player2_name", player2).apply()
    }

    fun getPlayerNames(): Pair<String, String> {
        val p1 = prefs.getString("player1_name", "Player 1") ?: "Player 1"
        val p2 = prefs.getString("player2_name", "Player 2") ?: "Player 2"
        return p1 to p2
    }

    fun savePlayerColors(color1: Int, color2: Int) {
        prefs.edit().putInt("player1_color", color1).putInt("player2_color", color2).apply()
    }

    fun getPlayerColors(): Pair<Int, Int> {
        // Default Blue and Red
        val c1 = prefs.getInt("player1_color", Color.BLUE)
        val c2 = prefs.getInt("player2_color", Color.RED)
        return c1 to c2
    }

    fun saveAppThemeColors(bgColor: Int, contentColor: Int) {
        prefs.edit().putInt("app_bg_color", bgColor).putInt("app_content_color", contentColor).apply()
    }

    fun getAppThemeColors(): Pair<Int, Int> {
        val defaultBg = -4464897 // 0xFFBBDEFB
        val defaultContent = -10066330 // 0xFF6650A6 (approx Purple40) or Material default
        // Let's use a safe default blueish
        val bg = prefs.getInt("app_bg_color", defaultBg)
        val content = prefs.getInt("app_content_color", defaultContent)
        return bg to content
    }

    fun saveGameResult(winnerName: String?, player1Name: String, player2Name: String) {
        val scores = getScores().toMutableList()
        
        fun updateScore(name: String, isWin: Boolean) {
            val index = scores.indexOfFirst { it.name == name }
            if (index != -1) {
                val current = scores[index]
                scores[index] = current.copy(
                    wins = current.wins + if (isWin) 1 else 0,
                    totalGames = current.totalGames + 1
                )
            } else {
                scores.add(PlayerScore(name, if (isWin) 1 else 0, 1))
            }
        }

        // Update both players participation
        updateScore(player1Name, winnerName == player1Name)
        updateScore(player2Name, winnerName == player2Name)

        val json = gson.toJson(scores)
        prefs.edit().putString("scores_json", json).apply()
    }

    fun getScores(): List<PlayerScore> {
        val json = prefs.getString("scores_json", null) ?: return emptyList()
        val type = object : TypeToken<List<PlayerScore>>() {}.type
        return gson.fromJson(json, type)
    }

    fun clearScores() {
        prefs.edit().remove("scores_json").apply()
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun isDarkMode(): Boolean {
        return prefs.getBoolean("dark_mode", false) // Default false (Light)
    }

    fun setSoundMuted(muted: Boolean) {
        prefs.edit().putBoolean("sound_muted", muted).apply()
    }

    fun isSoundMuted(): Boolean {
        return prefs.getBoolean("sound_muted", false)
    }

    fun setTwoPlayerMode(enabled: Boolean) {
        prefs.edit().putBoolean("two_player_mode", enabled).apply()
    }

    fun isTwoPlayerMode(): Boolean {
        return prefs.getBoolean("two_player_mode", false)
    }
}
