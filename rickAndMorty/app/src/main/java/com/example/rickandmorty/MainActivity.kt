package com.example.rickandmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "list") {
                    composable("list") { ListScreen(navController) }
                    composable("detail/{id}") { backStack ->
                        val id = backStack.arguments?.getString("id")?.toInt() ?: 1
                        DetailScreen(id)
                    }
                }
            }
        }
    }
}

@Composable
fun ListScreen(navController: NavController) {
    val vm: ListViewModel = viewModel()

    if (vm.errorText != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ОШИБКА:",
                style = MaterialTheme.typography.titleLarge,
                color = Color.Red
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = vm.errorText!!,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Red
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = { vm.loadNextPage() }) { Text("Повторить") }
        }
        return
    }

    LazyColumn {
        itemsIndexed(vm.characters) { index, char ->
            // Подгрузка следующей страницы при достижении конца
            if (index == vm.characters.lastIndex) {
                LaunchedEffect(Unit) { vm.loadNextPage() }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("detail/${char.id}") }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = char.image,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(char.name, style = MaterialTheme.typography.titleMedium)
                    Text(char.species, style = MaterialTheme.typography.bodyMedium)
                }
            }
            HorizontalDivider()
        }
        if (vm.isLoading) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
fun DetailScreen(id: Int) {
    val vm: DetailViewModel = viewModel()
    LaunchedEffect(id) { vm.load(id) }

    if (vm.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val char = vm.character
    if (char == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Персонаж не найден")
        }
        return
    }

    Column(Modifier.padding(16.dp)) {
        AsyncImage(
            model = char.image,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(16.dp))
        Text(char.name, style = MaterialTheme.typography.headlineMedium)
        Text("Вид: ${char.species}", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Text("Серии:", style = MaterialTheme.typography.titleMedium)

        LazyColumn {
            items(vm.episodes) { ep ->
                Text("• $ep", modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}