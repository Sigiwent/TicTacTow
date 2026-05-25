package com.bytespath.tictactow

import android.app.Application
import android.graphics.Color
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = GameDataStore(application)

    private val _isDarkMode = MutableStateFlow(dataStore.isDarkMode())
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _isTwoPlayerMode = MutableStateFlow(dataStore.isTwoPlayerMode())
    val isTwoPlayerMode = _isTwoPlayerMode.asStateFlow()

    private val _appThemeColors = MutableStateFlow(dataStore.getAppThemeColors())
    val appThemeColors = _appThemeColors.asStateFlow()

    private val _scores = MutableStateFlow(dataStore.getScores())
    val scores = _scores.asStateFlow()

    fun toggleTheme(enabled: Boolean) {
        _isDarkMode.value = enabled
        dataStore.setDarkMode(enabled)

        val (currentBg, currentContent) = _appThemeColors.value
        
        // Helper to check luminance (true if dark, false if light)
        fun isColorDark(color: Int): Boolean {
            val darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255
            return darkness >= 0.5
        }

        if (enabled) { 
            // Switching to Dark Mode
            // If current content is dark (e.g. Black), it won't be visible on Black background.
            // Switch to White Content.
            if (isColorDark(currentContent)) {
                // Apply White Content Theme logic (Bg doesn't matter much as UI forces Black, but setting standard)
                updateAppThemeColors(Color.BLACK, Color.WHITE)
            }
        } else {
            // Switching to Light Mode
            // If current content is light (e.g. White), it won't be visible on White/Light background.
            // Switch to Black Content (Standard White Theme).
            if (!isColorDark(currentContent)) {
                updateAppThemeColors(Color.WHITE, Color.BLACK)
            }
        }
    }

    fun toggleTwoPlayerMode(enabled: Boolean) {
        _isTwoPlayerMode.value = enabled
        dataStore.setTwoPlayerMode(enabled)
    }

    fun updateAppThemeColors(bgColor: Int, contentColor: Int) {
        _appThemeColors.value = bgColor to contentColor
        dataStore.saveAppThemeColors(bgColor, contentColor)
    }

    fun savePlayerNames(p1: String, p2: String) {
        dataStore.savePlayerNames(p1, p2)
    }

    fun getSavedPlayerNames(): Pair<String, String> {
        return dataStore.getPlayerNames()
    }

    fun savePlayerColors(c1: Int, c2: Int) {
        dataStore.savePlayerColors(c1, c2)
    }

    fun getSavedPlayerColors(): Pair<Int, Int> {
        return dataStore.getPlayerColors()
    }

    fun recordGameResult(winner: String?, p1: String, p2: String) {
        dataStore.saveGameResult(winner, p1, p2)
        _scores.value = dataStore.getScores()
    }

    fun resetScores() {
        dataStore.clearScores()
        _scores.value = emptyList()
    }
}
