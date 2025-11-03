package com.example.spellowordgame.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.spellowordgame.utils.Constants
import kotlinx.coroutines.delay

class SplashViewModel : BaseViewModel() {

    // Use Compose state for UI loading flag
    var isLoading by mutableStateOf(true)
        private set

    private val _navigateToMain = MutableLiveData<Boolean>()
    val navigateToMain: LiveData<Boolean> = _navigateToMain

    init {
        startSplashTimer()
    }

    private fun startSplashTimer() {
        isLoading = true
        launchCoroutine {
            delay(Constants.SPLASH_DELAY)
            isLoading = false
            _navigateToMain.value = true
        }
    }

    fun onNavigationCompleted() {
        _navigateToMain.value = false
    }
}
