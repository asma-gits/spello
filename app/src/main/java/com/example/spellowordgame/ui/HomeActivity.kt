package com.example.spellowordgame.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.interaction.PressInteraction
import com.example.spellowordgame.ui.theme.SpelloWordGameTheme
import com.example.spellowordgame.utils.PreferencesManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(this)
        val name = prefs.getUserName()
        if (name.isNullOrBlank()) {
            // If no name, redirect to WelcomeActivity to enforce name entry
            startActivity(android.content.Intent(this, WelcomeActivity::class.java))
            finish()
            return
        }
        setContent {
            SpelloWordGameTheme(dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(name = name)
                }
            }
        }
    }
}

// Helper extension for pressed state
@Composable
fun InteractionSource.collectIsPressedAsState(): State<Boolean> {
    val isPressed = remember { mutableStateOf(false) }
    LaunchedEffect(this) {
        this@collectIsPressedAsState.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> isPressed.value = true
                is PressInteraction.Release, is PressInteraction.Cancel -> isPressed.value = false
            }
        }
    }
    return isPressed
}

@Composable
fun HomeScreen(name: String?) {
    val context = LocalContext.current
    val greetingVisible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { greetingVisible.value = true }

    Scaffold(
        floatingActionButton = {
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.96f else 1f,
                animationSpec = tween(150, easing = FastOutSlowInEasing), label = "fab-scale"
            )
            ExtendedFloatingActionButton(
                onClick = { context.startActivity(android.content.Intent(context, GameActivity::class.java)) },
                icon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                text = { Text("Start Game") },
                modifier = Modifier.scale(scale),
                interactionSource = interaction,
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Titles
            Text(text = "Spello", style = MaterialTheme.typography.displaySmall, color = Color.White)
            Text(text = "Word Guessing Game", style = MaterialTheme.typography.bodyLarge, color = Color.White)
            AnimatedVisibility(visible = greetingVisible.value) {
                if (!name.isNullOrBlank()) {
                    Text(text = "Welcome back, $name!", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }

            // Elevated Card
            val cardInteraction = remember { MutableInteractionSource() }
            val cardPressed by cardInteraction.collectIsPressedAsState()
            val cardScale by animateFloatAsState(targetValue = if (cardPressed) 0.99f else 1f, animationSpec = tween(120), label = "card-scale")
            ElevatedCard(
                modifier = Modifier.fillMaxWidth().scale(cardScale),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Games, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Ready to Play?", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text("Guess the word, earn points, and climb the leaderboard!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { context.startActivity(android.content.Intent(context, LeaderboardActivity::class.java)) }) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Leaderboard")
                        }
                        OutlinedButton(onClick = { context.startActivity(android.content.Intent(context, SettingsActivity::class.java)) }) {
                            Icon(Icons.Rounded.Settings, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Settings")
                        }
                    }
                }
            }
        }
    }
}
