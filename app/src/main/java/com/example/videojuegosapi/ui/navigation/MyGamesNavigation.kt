package com.example.videojuegosapi.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import com.example.videojuegosapi.ui.screens.GameDetailScreen
import com.example.videojuegosapi.ui.screens.GameFormScreen
import com.example.videojuegosapi.ui.screens.Games.GameListScreen
import com.example.videojuegosapi.ui.screens.LoginRoute
import com.example.videojuegosapi.ui.screens.ProfileRoute
import com.example.videojuegosapi.ui.screens.RegisterRoute
import com.example.videojuegosapi.ui.screens.SplashRoute
import com.example.videojuegosapi.ui.viewmodel.GameViewModel
import com.example.videojuegosapi.ui.viewmodel.GameViewModelFactory
import com.example.videojuegosapi.ui.viewmodel.LoginViewModel
import com.example.videojuegosapi.ui.viewmodel.ProfileViewModel
import com.example.videojuegosapi.ui.viewmodel.RegisterViewModel
import com.example.videojuegosapi.ui.viewmodel.SplashViewModel
import kotlinx.coroutines.flow.firstOrNull

@Composable
fun MyGamesNavigation(
    container: AppContainer,
    startDestination: AppKey = AppKey.SplashKey,
) {
    val navigator = rememberNavigator(startDestination = startDestination)
    val homeDestination = TopLevelDestination.entries.first().key

    NavDisplay(
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        entryProvider = entryProvider {
            entry<AppKey.SplashKey> {
                val vm: SplashViewModel = viewModel {
                    SplashViewModel(
                        hasSavedToken = { !container.tokenManager.token.firstOrNull().isNullOrBlank() },
                    )
                }
                SplashRoute(
                    viewModel = vm,
                    onNavigateToHome = { navigator.replaceRoot(homeDestination) },
                    onNavigateToLogin = { navigator.replaceRoot(AppKey.LoginKey) },
                )
            }

            entry<AppKey.LoginKey> {
                val vm: LoginViewModel = viewModel {
                    LoginViewModel(container.authRepository)
                }
                LoginRoute(
                    viewModel = vm,
                    onLoginSuccess = { navigator.replaceRoot(homeDestination) },
                    onNavigateToRegister = { navigator.navigateTo(AppKey.RegisterKey) },
                )
            }

            entry<AppKey.RegisterKey> {
                val vm: RegisterViewModel = viewModel {
                    RegisterViewModel(container.authRepository)
                }
                RegisterRoute(
                    viewModel = vm,
                    onRegisterSuccess = { navigator.replaceRoot(homeDestination) },
                    onNavigateToLogin = {
                        if (!navigator.goBack()) {
                            navigator.replaceRoot(AppKey.LoginKey)
                        }
                    },
                )
            }

            entry<AppKey.GameListKey> {
                val vm: GameViewModel = viewModel(
                    factory = GameViewModelFactory(
                        gameRepository = container.gameRepository,
                        developerRepository = container.developerRepository,
                    ),
                )
                Scaffold(
                    bottomBar = {
                        MyGamesBottomBar(
                            currentKey = AppKey.GameListKey,
                            onSelectDestination = { navigator.navigateTopLevel(it) },
                        )
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        GameListScreen(
                            viewModel = vm,
                            onGameClick = { id -> navigator.navigateTo(AppKey.GameDetailKey(id)) },
                            onAddGame = { navigator.navigateTo(AppKey.GameFormKey(null)) },
                        )
                    }
                }
            }

            entry<AppKey.GameDetailKey> { key ->
                val vm: GameViewModel = viewModel(
                    key = "game_detail_${key.gameId}",
                    factory = GameViewModelFactory(
                        gameRepository = container.gameRepository,
                        developerRepository = container.developerRepository,
                    ),
                )
                GameDetailScreen(
                    gameId = key.gameId,
                    viewModel = vm,
                    onBack = { navigator.goBack() },
                    onEdit = { id -> navigator.navigateTo(AppKey.GameFormKey(id)) },
                )
            }

            entry<AppKey.GameFormKey> { key ->
                val vm: GameViewModel = viewModel(
                    key = "game_form_${key.gameId ?: "new"}",
                    factory = GameViewModelFactory(
                        gameRepository = container.gameRepository,
                        developerRepository = container.developerRepository,
                    ),
                )
                GameFormScreen(
                    viewModel = vm,
                    gameId = key.gameId,
                    onBack = { navigator.goBack() },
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
                        navigator.navigateTo(AppKey.DeveloperFormKey(null))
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
                        navigator.navigateTo(AppKey.DeveloperFormKey(id))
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
                val vm: ProfileViewModel = viewModel {
                    ProfileViewModel(
                        tokenManager = container.tokenManager,
                        authRepository = container.authRepository,
                    )
                }
                ProfileRoute(
                    viewModel = vm,
                    currentDestination = AppKey.ProfileKey,
                    onNavigate = { navigator.navigateTopLevel(it) },
                    onLogoutSuccess = { navigator.replaceRoot(AppKey.LoginKey) },
                )
            }
        },
    )
}