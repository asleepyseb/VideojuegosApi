
package com.example.videojuegosapi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videojuegosapi.ui.viewmodel.GameViewModel

@Composable
fun GameListScreen(
    viewModel: GameViewModel,
    onGameClick: (Int) -> Unit,
    onAddGame: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddGame) {
                Text("+")
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            Text("Videojuegos", style = MaterialTheme.typography.headlineMedium)

            if (state.isLoading) CircularProgressIndicator()

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.games, key = { it.id }) { game ->
                    Card(
                        onClick = { onGameClick(game.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(game.nombre, style = MaterialTheme.typography.titleLarge)
                            Text("Año: ${game.anioLanzamiento}")
                            Text("Precio: $${game.precio}")
                            Text("Desarrollador: ${game.desarrollador?.nombre ?: "No disponible"}")
                            Text("Género: ${game.genero?.nombre ?: "No disponible"}")
                        }
                    }
                }
            }
        }
    }
}
