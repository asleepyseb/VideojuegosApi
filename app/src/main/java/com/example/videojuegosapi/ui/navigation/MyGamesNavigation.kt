package com.example.videojuegosapi.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.videojuegosapi.di.AppContainer
import com.example.videojuegosapi.ui.components.MyGamesBottomBar
import com.example.videojuegosapi.ui.screens.Developers.detail.DeveloperDetailRoute
import com.example.videojuegosapi.ui.screens.Developers.detail.DevelopersDetailViewModel
import com.example.videojuegosapi.ui.screens.Developers.form.DeveloperFormRoute
import com.example.videojuegosapi.ui.screens.Developers.form.DeveloperFormViewModel
import com.example.videojuegosapi.ui.screens.Developers.list.DevelopersListRoute
import com.example.videojuegosapi.ui.screens.Developers.list.DevelopersListViewModel

@Composable
fun MyGamesNavigation(
    container: AppContainer,
    startDestination: AppKey = AppKey.DevelopersListKey,
) {
    val navigator = rememberNavigator(startDestination = startDestination)

    NavDisplay(
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        entryProvider = entryProvider {
            entry<AppKey.SplashKey> {
                PlaceholderScreen(
                    title = "MyGames",
                    subtitle = "Pantalla Splash pendiente",
                    actionLabel = "Continuar a Desarrolladoras",
                    onAction = { navigator.replaceRoot(AppKey.DevelopersListKey) },
                )
            }

            entry<AppKey.LoginKey> {
                PlaceholderScreen(
                    title = "Iniciar sesión",
                    subtitle = "Módulo Login pendiente",
                    actionLabel = "Entrar a Desarrolladoras",
                    onAction = { navigator.replaceRoot(AppKey.DevelopersListKey) },
                )
            }

            entry<AppKey.RegisterKey> {
                PlaceholderScreen(
                    title = "Registro",
                    subtitle = "Módulo Registro pendiente",
                    actionLabel = "Volver a Login",
                    onAction = { navigator.goBack() },
                )
            }

            entry<AppKey.GameListKey> {
                PlaceholderScreen(
                    title = "Videojuegos",
                    subtitle = "En desarrollo por compañero",
                    bottomBarKey = AppKey.GameListKey,
                    onSelectTopLevel = { navigator.navigateTopLevel(it) },
                )
            }

            entry<AppKey.GameDetailKey> {
                PlaceholderScreen(
                    title = "Detalle de juego",
                    subtitle = "En desarrollo por compañero",
                    actionLabel = "Regresar",
                    onAction = { navigator.goBack() },
                )
            }

            entry<AppKey.GameFormKey> {
                PlaceholderScreen(
                    title = "Formulario de juego",
                    subtitle = "En desarrollo por compañero",
                    actionLabel = "Regresar",
                    onAction = { navigator.goBack() },
                )
            }

            entry<AppKey.DevelopersListKey> {
                val vm: DevelopersListViewModel = viewModel(
                    factory = DevelopersListViewModel.Factory(container.developerRepository),
                )
                DevelopersListRoute(
                    viewModel = vm,
                    onNavigateToDetail = { id ->
                        navigator.navigateTo(AppKey.DeveloperDetailKey(id))
                    },
                    onNavigateToCreate = {
                        navigator.navigateTo(AppKey.DeveloperFormKey(developerId = null))
                    },
                    onSelectTopLevel = { navigator.navigateTopLevel(it) },
                )
            }

            entry<AppKey.DeveloperDetailKey> { key ->
                val vm: DevelopersDetailViewModel = viewModel(
                    key = "developer_detail_${key.developerId}",
                    factory = DevelopersDetailViewModel.Factory(
                        developerId = key.developerId,
                        repository = container.developerRepository,
                    ),
                )
                DeveloperDetailRoute(
                    viewModel = vm,
                    onBack = { navigator.goBack() },
                    onNavigateToEdit = { id ->
                        navigator.navigateTo(AppKey.DeveloperFormKey(developerId = id))
                    },
                )
            }

            entry<AppKey.DeveloperFormKey> { key ->
                val vm: DeveloperFormViewModel = viewModel(
                    key = "developer_form_${key.developerId ?: "new"}",
                    factory = DeveloperFormViewModel.Factory(
                        developerId = key.developerId,
                        repository = container.developerRepository,
                    ),
                )
                DeveloperFormRoute(
                    viewModel = vm,
                    onBack = { navigator.goBack() },
                )
            }

            entry<AppKey.ProfileKey> {
                PlaceholderScreen(
                    title = "Mi Perfil",
                    subtitle = "Módulo Perfil pendiente",
                    bottomBarKey = AppKey.ProfileKey,
                    onSelectTopLevel = { navigator.navigateTopLevel(it) },
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceholderScreen(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    bottomBarKey: AppKey? = null,
    onSelectTopLevel: ((AppKey) -> Unit)? = null,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = title) })
        },
        bottomBar = {
            if (bottomBarKey != null && onSelectTopLevel != null) {
                MyGamesBottomBar(
                    currentKey = bottomBarKey,
                    onSelectDestination = onSelectTopLevel,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onAction) {
                    Text(text = actionLabel)
                }
            }
        }
    }
}