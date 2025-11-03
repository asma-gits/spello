package com.example.spellowordgame.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.spellowordgame.ui.theme.SpelloWordGameTheme
import com.example.spellowordgame.utils.PreferencesManager

class WelcomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(this)
        setContent {
            SpelloWordGameTheme(dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    WelcomeScreen(
                        onSubmit = { name ->
                            prefs.saveUserName(name)
                            startActivity(Intent(this, HomeActivity::class.java))
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(onSubmit: (String) -> Unit) {
    var nameState by remember { mutableStateOf(TextFieldValue("")) }
    val isValid = nameState.text.trim().isNotEmpty()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(text = "Welcome! What's your name?", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = nameState,
                onValueChange = { nameState = it },
                singleLine = true,
                label = { Text("Your name", color = MaterialTheme.colorScheme.onBackground) },
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { onSubmit(nameState.text.trim()) }, enabled = isValid) {
                Text("Continue", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}
