
package com.example.videojuegosapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.videojuegosapi.di.AppContainer
import com.example.videojuegosapi.ui.screens.*
import com.example.videojuegosapi.ui.theme.VideojuegosApiTheme
import com.example.videojuegosapi.ui.viewmodel.GameViewModel
import com.example.videojuegosapi.ui.viewmodel.GameViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = AppContainer(applicationContext)

        setContent {
            VideojuegosApiTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModelFactory(
                        container.gameRepository,
                        container.developerRepository
                    )
                )

                var screen by remember { mutableStateOf("lista") }
                var selectedId by remember { mutableIntStateOf(0) }

                BackHandler(screen != "lista") {
                    screen = if (screen == "formulario" && selectedId != 0) {
                        "detalle"
                    } else "lista"
                }

                when (screen) {
                    "lista" -> GameListScreen(
                        gameViewModel,
                        onGameClick = {
                            selectedId = it
                            screen = "detalle"
                        },
                        onAddGame = {
                            selectedId = 0
                            screen = "formulario"
                        }
                    )

                    "detalle" -> GameDetailScreen(
                        selectedId,
                        gameViewModel,
                        onBack = { screen = "lista" },
                        onEdit = {
                            selectedId = it
                            screen = "formulario"
                        }
                    )

                    "formulario" -> GameFormScreen(
                        gameViewModel,
                        gameId = selectedId.takeIf { it != 0 },
                        onBack = {
                            screen = if (selectedId != 0) "detalle" else "lista"
                        }
                    )
                }
            }
        }
    }
}
