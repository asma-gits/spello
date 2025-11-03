package com.example.spellowordgame.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainViewModel : BaseViewModel() {
    
    // Use Compose state to simplify observation from Composables
    var welcomeMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    init {
        loadWelcomeMessage()
    }
    
    private fun loadWelcomeMessage() {
        isLoading = true
        launchCoroutine {
            // Simulate some loading
            kotlinx.coroutines.delay(1000)
            welcomeMessage = "Welcome to Spello!"
            isLoading = false
        }
    }
}
