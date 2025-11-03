package com.example.spellowordgame.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.spellowordgame.ui.theme.SpelloWordGameTheme
import com.example.spellowordgame.utils.PreferencesManager
import android.app.Activity

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpelloWordGameTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SettingsScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val prefs = remember { PreferencesManager(context) }
    var showReset by remember { mutableStateOf(false) }
    var showNewProfile by remember { mutableStateOf(false) }
    val name = prefs.getUserName() ?: "Player"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    val act = (context as? Activity)
                    IconButton(onClick = { act?.finish() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null) }
                }
            )
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Profile card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text(text = "Spello Player", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                }
            }

            // Statistics
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ElevatedCard(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Text("Games Played", color = MaterialTheme.colorScheme.onBackground)
                        Text("0", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
                ElevatedCard(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Star, contentDescription = null)
                        Text("Best Score", color = MaterialTheme.colorScheme.onBackground)
                        Text("0", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }

            // Actions
            ListItem(
                headlineContent = { Text("Leaderboard", color = MaterialTheme.colorScheme.onBackground) },
                leadingContent = { Icon(Icons.Rounded.Star, contentDescription = null) },
                trailingContent = { Icon(Icons.Rounded.ManageAccounts, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { context.startActivity(android.content.Intent(context, LeaderboardActivity::class.java)) }
            )
            ListItem(
                headlineContent = { Text("Reset Progress", color = MaterialTheme.colorScheme.error) },
                leadingContent = { Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showReset = true }
            )
            ListItem(
                headlineContent = { Text("Create New Profile", color = MaterialTheme.colorScheme.primary) },
                leadingContent = { Icon(Icons.Rounded.ManageAccounts, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showNewProfile = true }
            )
        }

        if (showReset) {
            AlertDialog(
                onDismissRequest = { showReset = false },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.clearUserName()
                        (context as? Activity)?.apply {
                            startActivity(android.content.Intent(this, WelcomeActivity::class.java))
                            finish()
                        }
                        showReset = false
                    }) { Text("Confirm", color = MaterialTheme.colorScheme.onPrimary) }
                },
                dismissButton = { TextButton(onClick = { showReset = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onPrimary) } },
                title = { Text("Reset Progress", color = MaterialTheme.colorScheme.onPrimary) },
                text = { Text("This will reset your progress.", color = MaterialTheme.colorScheme.onPrimary) }
            )
        }

        if (showNewProfile) {
            var newName by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showNewProfile = false },
                confirmButton = {
                    TextButton(onClick = {
                        if (newName.isNotBlank()) {
                            prefs.saveUserName(newName.trim())
                            (context as? Activity)?.recreate()
                            showNewProfile = false
                        }
                    }) { Text("Save", color = MaterialTheme.colorScheme.onPrimary) }
                },
                dismissButton = { TextButton(onClick = { showNewProfile = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onPrimary) } },
                title = { Text("Create New Profile", color = MaterialTheme.colorScheme.onPrimary) },
                text = {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Enter new name", color = MaterialTheme.colorScheme.onBackground) },
                        singleLine = true
                    )
                }
            )
        }
    }
}
