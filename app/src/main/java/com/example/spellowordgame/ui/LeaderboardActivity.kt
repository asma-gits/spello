package com.example.spellowordgame.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.spellowordgame.ui.theme.SpelloWordGameTheme
import com.example.spellowordgame.viewmodel.LeaderboardViewModel
import androidx.activity.compose.LocalActivity

class LeaderboardActivity : ComponentActivity() {
    private val viewModel: LeaderboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpelloWordGameTheme(dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LeaderboardScreen(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(viewModel: LeaderboardViewModel) {
    val isLoading = viewModel.isLoading
    val items = viewModel.entries
    val error = viewModel.error

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leaderboard") },
                navigationIcon = {
                    val act = LocalActivity.current
                    IconButton(onClick = { act?.finish() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) { Icon(Icons.Rounded.Refresh, contentDescription = null) }
                }
            )
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner).padding(16.dp)) {
            when {
                isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Leaderboard error: $error", color = MaterialTheme.colorScheme.error)
                }
                items.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No Global Scores Yet") }
                else -> {
                    val topItems = items.take(10)
                    LazyColumn {
                        itemsIndexed(topItems) { idx, e ->
                            ListItem(
                                headlineContent = { Text("${idx + 1}. ${e.name}", color = MaterialTheme.colorScheme.onBackground) },
                                supportingContent = { Text("Score: ${e.score}  •  Time: ${formatTime(e.seconds)}", color = MaterialTheme.colorScheme.onBackground) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

// Helper to format seconds as mm:ss
fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%d:%02d", m, s)
}
