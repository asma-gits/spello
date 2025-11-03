package com.example.spellowordgame.viewmodel

import com.example.spellowordgame.data.api.ApiService
import com.example.spellowordgame.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object LeaderboardUploader {
    fun uploadScoreAsync(name: String, score: Int, seconds: Int) {
        if (Constants.DREAMLO_PRIVATE_KEY.startsWith("REPLACE_")) return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ApiService.dreamloApi.addScore(
                    privateKey = Constants.DREAMLO_PRIVATE_KEY,
                    name = name,
                    score = score,
                    seconds = seconds
                )
            } catch (_: Exception) {
                // ignore upload failures
            }
        }
    }
}


