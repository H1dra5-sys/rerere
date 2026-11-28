package com.example.racetracker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException

class RaceParticipant(
    val name: String,
    val maxProgress: Int = 100,
     val progressDelayMillis: Long = 500L,
    private val progressIncrement: Int = 1,
    private val initialProgress: Int = 0
) {
    var currentProgress by mutableStateOf(initialProgress)
        private set

    suspend fun run() {
        try {
            while (currentProgress < maxProgress) {
                delay(progressDelayMillis)
                currentProgress += progressIncrement
            }
        } catch (e: CancellationException) {
            android.util.Log.e("RaceParticipant", "$name: ${e.message}")
            throw e
        }
    }

    fun reset() {
        currentProgress = initialProgress
    }
}