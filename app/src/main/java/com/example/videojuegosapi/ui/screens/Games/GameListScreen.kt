package com.example.videojuegosapi.ui.screens.Games

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videojuegosapi.data.remote.dto.GameDto
import com.example.videojuegosapi.ui.theme.VideojuegosApiTheme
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Videojuegos",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            state.error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (!state.isLoading && state.games.isEmpty() && state.error == null) {
                Text("No hay videojuegos registrados.")
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.games, key = { it.id }) { game ->
                    GameItem(
                        game = game,
                        onClick = { onGameClick(game.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GameItem(
    game: GameDto,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = game.nombre,
                style = MaterialTheme.typography.titleLarge
            )

            Text("Año: ${game.anioLanzamiento}")
            Text("Precio: $${game.precio}")
            Text("Desarrollador: ${game.desarrollador?.nombre ?: "No disponible"}")
            Text("Género: ${game.genero?.nombre ?: "No disponible"}")

            Text(
                text = if (game.activo) "Activo" else "Inactivo",
                color = if (game.activo) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameListScreenPreview() {
    VideojuegosApiTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Videojuegos",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Los videojuegos aparecerán aquí al ejecutar la aplicación.")
        }
    }
}
