package com.example.marsphotos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.marsphotos.data.NetworkMarsPhotosRepository
import com.example.marsphotos.ui.HomeScreen
import com.example.marsphotos.ui.MarsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = NetworkMarsPhotosRepository()
        val vm = MarsViewModel(repository)

        setContent {
            MaterialTheme {
                HomeScreen(marsUiState = vm.marsUiState)
            }
        }
    }
}