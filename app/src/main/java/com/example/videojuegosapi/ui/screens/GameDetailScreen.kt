
package com.example.videojuegosapi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videojuegosapi.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    gameId: Int,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val game = state.games.find { it.id == gameId }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadData() }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Eliminar videojuego") },
            text = { Text("¿Seguro que deseas eliminar este videojuego?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGame(gameId)
                    showDialog = false
                    onBack()
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del videojuego") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Volver") }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (state.isLoading && game == null) {
                CircularProgressIndicator()
            } else if (game == null) {
                Text(state.error ?: "Videojuego no encontrado")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(game.nombre, style = MaterialTheme.typography.headlineMedium)
                    HorizontalDivider()
                    Text("Descripción: ${game.descripcion ?: "Sin descripción"}")
                    Text("Año: ${game.anioLanzamiento}")
                    Text("Precio: $${game.precio}")
                    Text("Desarrollador: ${game.desarrollador?.nombre ?: "No disponible"}")
                    Text("Género: ${game.genero?.nombre ?: "No disponible"}")
                    Text("Estado: ${if (game.activo) "Activo" else "Inactivo"}")

                    Button(
                        onClick = { onEdit(game.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Editar") }

                    OutlinedButton(
                        onClick = { showDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) { Text("Eliminar") }
                }
            }
        }
    }
}
