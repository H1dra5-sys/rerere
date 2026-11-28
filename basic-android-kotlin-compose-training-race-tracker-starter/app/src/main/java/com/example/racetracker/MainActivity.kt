package com.example.racetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RaceTrackerApp()
            }
        }
    }
}

@Composable
fun RaceTrackerApp() {
    val playerOne = remember { RaceParticipant("Player 1", progressDelayMillis = 500L) }
    val playerTwo = remember { RaceParticipant("Player 2", progressDelayMillis = 300L) }

    var raceInProgress by remember { mutableStateOf(false) }

    if (raceInProgress) {
        LaunchedEffect(playerOne, playerTwo) {
            coroutineScope {
                launch { playerOne.run() }
                launch { playerTwo.run() }
            }
            raceInProgress = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Player 1: ${playerOne.currentProgress}%", style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(
            progress = { playerOne.currentProgress / 100f },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        )

        Spacer(Modifier.height(16.dp))

        Text("Player 2: ${playerTwo.currentProgress}%", style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(
            progress = { playerTwo.currentProgress / 100f },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        )

        Spacer(Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { raceInProgress = !raceInProgress }) {
                Text(if (raceInProgress) "Pause" else "Start")
            }

            Button(onClick = {
                raceInProgress = false
                playerOne.reset()
                playerTwo.reset()
            }) {
                Text("Reset")
            }
        }
    }
}