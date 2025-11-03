package com.example.spellowordgame.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import com.example.spellowordgame.R
import com.example.spellowordgame.ui.theme.SpelloWordGameTheme
import com.example.spellowordgame.utils.PreferencesManager
import com.example.spellowordgame.viewmodel.SplashViewModel

class SplashActivity : ComponentActivity() {
    
    private val viewModel: SplashViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(this)
        val userName = prefs.getUserName()
        if (userName.isNullOrBlank()) {
            startActivity(Intent(this, WelcomeActivity::class.java))
        } else {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        finish()
    }
}
