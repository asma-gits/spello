package com.example.spellowordgame.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.spellowordgame.data.api.ApiService
import com.example.spellowordgame.utils.Constants
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameViewModel : BaseViewModel() {

    var secretWord by mutableStateOf("")
        private set

    var currentGuess by mutableStateOf("")
        private set

    var attemptsLeft by mutableIntStateOf(10)
        private set

    var points by mutableIntStateOf(100)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isGameOver by mutableStateOf(false)
        private set

    var isSuccess by mutableStateOf(false)
        private set

    var elapsedMs by mutableLongStateOf(0L)
        private set

    private var timerJob: Job? = null

    // Feature outputs
    var lastLetterCount by mutableStateOf<Int?>(null)
        private set

    var wordLength by mutableStateOf<Int?>(null)
        private set

    var hint by mutableStateOf<String?>(null)
        private set

    var incorrectGuesses by mutableIntStateOf(0)
        private set

    var hintUsed by mutableStateOf(false)
        private set

    var level by mutableIntStateOf(1)
        public set
        get

    init {
        resetGame()
    }

    fun onGuessChange(value: String) {
        currentGuess = value
    }

    fun submitGuess() {
        if (isLoading || isGameOver || secretWord.isEmpty()) return
        val normalizedGuess = currentGuess.trim().lowercase()
        if (normalizedGuess.isEmpty()) return

        if (normalizedGuess == secretWord) {
            isSuccess = true
            isGameOver = true
            stopTimer()
            // Increase level and prepare for next round with a longer word
            level += 1
        } else {
            attemptsLeft -= 1
            points -= 10
            incorrectGuesses += 1
            if (attemptsLeft <= 0 || points <= 0) {
                isGameOver = true
                isSuccess = false
                stopTimer()
            }
        }
    }

    /**
     * Returns the target word length for the current level.
     * Levels 1-2: 4-5 letters (easy)
     * Levels 3-4: 6-7 letters (medium)
     * Levels 5-6: 8-9 letters (hard)
     * Level 7+: 10-12 letters (very hard)
     */
    private fun getTargetWordLength(level: Int): Int {
        return when (level) {
            1 -> 4
            2 -> 5
            3 -> 6
            4 -> 7
            5 -> 8
            6 -> 9
            else -> (10..12).random()
        }
    }

    fun resetGame() {
        isLoading = true
        isGameOver = false
        isSuccess = false
        attemptsLeft = 10
        points = 100
        currentGuess = ""
        elapsedMs = 0
        lastLetterCount = null
        wordLength = null
        hint = null
        incorrectGuesses = 0
        hintUsed = false
        timerJob?.cancel()

        launchCoroutine {
            try {
                // Use level brackets for word length
                val targetLength = getTargetWordLength(level)
                val words = try {
                    ApiService.randomWordApi.getRandomWord()
                } catch (_: Exception) { emptyList() }
                // Try to find a word of the target length or longer
                var chosen = words.firstOrNull { it.trim().length >= targetLength }?.trim()?.lowercase().orEmpty()
                // Fallback: try rhymes or any available word
                if (chosen.length < targetLength) {
                    val rhymes = try { ApiService.datamuseApi.getRhymes(secretWord).map { it.word } } catch (_: Exception) { emptyList() }
                    chosen = rhymes.firstOrNull { it.length >= targetLength } ?: words.firstOrNull()?.trim()?.lowercase().orEmpty()
                }
                // If still too short, fallback to any word
                if (chosen.isEmpty()) {
                    chosen = "apple" // static fallback
                }
                secretWord = chosen
                wordLength = secretWord.length
            } catch (e: Exception) {
                secretWord = "android" // fallback
            } finally {
                isLoading = false
                startTimer()
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            val start = System.currentTimeMillis()
            while (!isGameOver) {
                delay(100)
                elapsedMs = System.currentTimeMillis() - start
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    fun checkLetter(letter: Char) {
        if (isGameOver || points <= 0) return
        val normalized = letter.lowercaseChar()
        val count = secretWord.count { it == normalized }
        lastLetterCount = count
        points = (points - 5).coerceAtLeast(0)
        if (points <= 0) {
            isGameOver = true
            isSuccess = false
            stopTimer()
        }
    }

    fun revealWordLength() {
        if (isGameOver || points <= 0) return
        wordLength = secretWord.length
        points = (points - 5).coerceAtLeast(0)
        if (points <= 0) {
            isGameOver = true
            isSuccess = false
            stopTimer()
        }
    }

    fun fetchHint() {
        if (isGameOver) return
        if (!hintUsed && incorrectGuesses < 5) return
        if (hintUsed) return
        hintUsed = true
        points = (points - 5).coerceAtLeast(0)
        if (points <= 0) {
            isGameOver = true
            isSuccess = false
            stopTimer()
            return
        }
        launchCoroutine {
            try {
                val apiKey = Constants.NINJAS_API_KEY
                hint = null
                var rhymeHint: String? = null
                var synonymHint: String? = null
                // Log the word being queried for debugging
                println("Fetching hint for word: $secretWord")
                if (apiKey.isNotBlank()) {
                    val rh = ApiService.ninjasApi.getRhymes(secretWord, apiKey)
                    rhymeHint = rh.firstOrNull()
                    val th = ApiService.ninjasApi.getThesaurus(secretWord, apiKey)
                    synonymHint = th.synonyms?.firstOrNull()
                }
                if (rhymeHint.isNullOrBlank()) {
                    val rhymes = ApiService.datamuseApi.getRhymes(secretWord)
                    rhymeHint = rhymes.firstOrNull()?.word
                }
                // Static fallback for common words
                val staticFallback = when (secretWord.lowercase()) {
                    "android" -> "robot"
                    "phone" -> "call"
                    "game" -> "play"
                    "word" -> "term"
                    else -> null
                }
                // Prefer rhyme, then synonym, then static fallback, then generic fallback
                hint = rhymeHint ?: synonymHint ?: staticFallback ?: "No hint available"
            } catch (e: Exception) {
                println("Hint fetch error: ${e.message}")
                hint = "No hint available"
            }
        }
    }
}
