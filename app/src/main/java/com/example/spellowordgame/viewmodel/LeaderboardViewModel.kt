package com.example.spellowordgame.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spellowordgame.data.api.ApiService
import com.example.spellowordgame.data.models.LeaderboardEntry
import com.example.spellowordgame.utils.Constants
import com.example.spellowordgame.utils.PreferencesManager
import kotlinx.coroutines.launch

class LeaderboardViewModel(application: Application) : AndroidViewModel(application) {
    var isLoading by mutableStateOf(false)
        private set
    var entries by mutableStateOf(listOf<LeaderboardEntry>())
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private val prefs = PreferencesManager(application)

    init { refresh() }

    fun refresh() {
        isLoading = true
        error = null
        viewModelScope.launch {
            try {
                val pipe = ApiService.dreamloApi.getLeaderboard(Constants.DREAMLO_PUBLIC_KEY)
                val globalEntries = parsePipe(pipe)
                entries = if (globalEntries.isNotEmpty()) globalEntries else prefs.loadLeaderboardEntries()
            } catch (e: Exception) {
                entries = prefs.loadLeaderboardEntries()
                error = e.message
            } finally {
                isLoading = false
            }
        }
    }

    private fun parsePipe(text: String): List<LeaderboardEntry> {
        // dreamlo pipe format: name,score,seconds, ... per line
        return text.lines()
            .mapNotNull { line ->
                val parts = line.split(',')
                if (parts.size >= 3) {
                    val name = parts[0]
                    val score = parts[1].toIntOrNull() ?: return@mapNotNull null
                    val seconds = parts[2].toIntOrNull() ?: return@mapNotNull null
                    LeaderboardEntry(name, score, seconds)
                } else null
            }
    }
}
