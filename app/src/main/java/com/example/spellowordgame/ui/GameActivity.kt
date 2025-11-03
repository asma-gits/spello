package com.example.spellowordgame.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.spellowordgame.ui.theme.SpelloWordGameTheme
import com.example.spellowordgame.viewmodel.GameViewModel
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import com.example.spellowordgame.utils.PreferencesManager
import com.example.spellowordgame.viewmodel.LeaderboardUploader
import java.util.Locale

class GameActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(this)
        val savedLevel = prefs.getLevel()
        viewModel.level = savedLevel
        setContent {
            SpelloWordGameTheme(dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    GameScreen(viewModel, prefs)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(viewModel: GameViewModel, prefs: PreferencesManager) {
    val context = LocalContext.current
    val isLoading = viewModel.isLoading
    val isGameOver = viewModel.isGameOver
    val isSuccess = viewModel.isSuccess
    val attemptsLeft = viewModel.attemptsLeft
    val points = viewModel.points
    val elapsedMs = viewModel.elapsedMs
    val letterCount = viewModel.lastLetterCount
    val wordLength = viewModel.wordLength
    val hint = viewModel.hint
    val hintEnabled = viewModel.incorrectGuesses >= 5 && !viewModel.hintUsed
    val level = viewModel.level
    LaunchedEffect(level) { prefs.saveLevel(level) }

    // --- Username dialog state ---
    var showNameDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var pendingAction by remember { mutableStateOf<(String) -> Unit>({}) }

    // Helper to trigger dialog and action
    fun requireUserName(action: (String) -> Unit) {
        nameInput = ""
        pendingAction = action
        showNameDialog = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Spello Game") },
                navigationIcon = {
                    val contextAct = (context as? Activity)
                    IconButton(onClick = { contextAct?.finish() }) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            (elapsedMs / 1000 / 60),
                            (elapsedMs / 1000) % 60
                        ), color = MaterialTheme.colorScheme.primary
                    )
                }
            )
        }
    ) { inner ->
        Box(modifier = Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
            when {
                isLoading -> {
                    CircularProgressIndicator()
                }

                isGameOver -> {
                    var localSaved by remember { mutableStateOf(false) }
                    val seconds = (elapsedMs / 1000.0)
                    val title = if (isSuccess) "Correct!" else "Game Over"
                    val userName = prefs.getUserName() ?: "Player"
                    if (isSuccess && !localSaved) {
                        val entry = com.example.spellowordgame.data.models.LeaderboardEntry(userName, points, seconds.toInt())
                        prefs.saveLeaderboardEntry(entry)
                        localSaved = true
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val seconds = (elapsedMs / 1000.0)
                        val title = if (isSuccess) "Correct!" else "Game Over"
                        Text(text = title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Time: ${"%.1f".format(seconds)}s", color = MaterialTheme.colorScheme.onBackground)
                        Text(text = "Score: $points", color = MaterialTheme.colorScheme.onBackground)
                        Text(text = "Attempts used: ${10 - attemptsLeft}", color = MaterialTheme.colorScheme.onBackground)
                        Text(text = "Correct word: ${viewModel.secretWord}", color = MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = {
                                val secondsInt = seconds.toInt()
                                val userName = prefs.getUserName()
                                if (userName.isNullOrBlank()) {
                                    requireUserName { name ->
                                        prefs.saveUserName(name)
                                        LeaderboardUploader.uploadScoreAsync(name, points, secondsInt)
                                        viewModel.resetGame()
                                    }
                                } else {
                                    LeaderboardUploader.uploadScoreAsync(userName, points, secondsInt)
                                    viewModel.resetGame()
                                }
                            }) { Text("Play Again", color = MaterialTheme.colorScheme.onPrimary) }
                            Button(onClick = {
                                (context as? Activity)?.finish()
                            }) { Text("Go Home", color = MaterialTheme.colorScheme.onPrimary) }
                            Button(onClick = {
                                val secondsInt = seconds.toInt()
                                val userName = prefs.getUserName()
                                if (userName.isNullOrBlank()) {
                                    requireUserName { name ->
                                        prefs.saveUserName(name)
                                        LeaderboardUploader.uploadScoreAsync(name, points, secondsInt)
                                        context.startActivity(
                                            android.content.Intent(
                                                context,
                                                LeaderboardActivity::class.java
                                            )
                                        )
                                    }
                                } else {
                                    LeaderboardUploader.uploadScoreAsync(userName, points, secondsInt)
                                    context.startActivity(
                                        android.content.Intent(
                                            context,
                                            LeaderboardActivity::class.java
                                        )
                                    )
                                }
                            }) { Text("Leaderboard", color = MaterialTheme.colorScheme.onPrimary) }
                        }
                    }
                }

                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        var guessState by remember { mutableStateOf(TextFieldValue("")) }

                        // Stat chips
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AssistChip(
                                onClick = {},
                                label = { Text("Points: $points", color = MaterialTheme.colorScheme.onSurface) },
                                enabled = false
                            )
                            AssistChip(
                                onClick = {},
                                label = { Text("Attempts: $attemptsLeft", color = MaterialTheme.colorScheme.onSurface) },
                                enabled = false
                            )
                            AssistChip(
                                onClick = {},
                                label = { Text("Level: ${viewModel.level}", color = MaterialTheme.colorScheme.onSurface) },
                                enabled = false
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        TextField(
                            value = guessState,
                            onValueChange = { value ->
                                guessState = value
                                viewModel.onGuessChange(value.text)
                            },
                            singleLine = true,
                            label = { Text("Enter your guess", color = MaterialTheme.colorScheme.onBackground) },
                            supportingText = { Text("${guessState.text.length}/30", color = MaterialTheme.colorScheme.onBackground) },
                            placeholder = { Text("Enter your guess", color = MaterialTheme.colorScheme.onBackground) },
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                                focusedLabelColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onBackground,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val submitEnabled = guessState.text.isNotBlank()
                        Button(
                            onClick = { viewModel.submitGuess() },
                            enabled = submitEnabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (submitEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) { Text("Guess Word", color = MaterialTheme.colorScheme.onPrimary) }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            var letterField by remember { mutableStateOf(TextFieldValue("")) }
                            OutlinedTextField(
                                value = letterField,
                                onValueChange = { value ->
                                    letterField = value.copy(text = value.text.take(1))
                                },
                                singleLine = true,
                                label = { Text("Letter", color = MaterialTheme.colorScheme.onBackground) },
                                modifier = Modifier.width(120.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                                    focusedLabelColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedLabelColor = MaterialTheme.colorScheme.onBackground,
                                    cursorColor = MaterialTheme.colorScheme.primary,
                                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            OutlinedButton(
                                onClick = {
                                    val ch = letterField.text.firstOrNull()
                                    if (ch != null) viewModel.checkLetter(ch)
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color(0xFFFFC107)
                                )
                            ) { Text("Check Letter (-5)", color = MaterialTheme.colorScheme.onSurface) }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.revealWordLength() },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFFFC107)
                            )
                        ) { Text("Word Length (-5)", color = MaterialTheme.colorScheme.onSurface) }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.fetchHint() },
                            enabled = hintEnabled,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFFFC107)
                            )
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.width(6.dp))
                            Text("Hint (-5)", color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (letterCount != null) {
                            Text(text = "Letter occurs: $letterCount time(s)", color = MaterialTheme.colorScheme.onBackground)
                        }
                        if (wordLength != null) {
                            Text(text = "Word length: $wordLength", color = MaterialTheme.colorScheme.onBackground)
                        }
                        if (hint != null) {
                            Text(text = "Hint: $hint", color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
            }
            // --- Username Dialog ---
            if (showNameDialog) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Enter your name", color = MaterialTheme.colorScheme.onBackground) },
                    text = {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Name", color = MaterialTheme.colorScheme.onBackground) },
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                                focusedLabelColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onBackground,
                                cursorColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            if (nameInput.isNotBlank()) {
                                showNameDialog = false
                                pendingAction(nameInput)
                            }
                        }) { Text("Submit", color = MaterialTheme.colorScheme.onPrimary) }
                    }
                )
            }
        }
    }
}
