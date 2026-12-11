package com.example.videojuegosapi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videojuegosapi.ui.components.ConfirmDialog
import com.example.videojuegosapi.ui.components.ErrorView
import com.example.videojuegosapi.ui.components.MyGamesBottomBar
import com.example.videojuegosapi.ui.components.loadingView
import com.example.videojuegosapi.ui.navigation.AppKey
import com.example.videojuegosapi.ui.viewmodel.ProfileUiState
import com.example.videojuegosapi.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileRoute(viewModel: ProfileViewModel, currentDestination: AppKey, onNavigate: (AppKey) -> Unit,
                 onLogoutSuccess: () -> Unit){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            viewModel.onLogoutNavigated()
            onLogoutSuccess()
        }
    }
    ProfileScreen(
        uiState = uiState,
        currentDestination = currentDestination,
        onNavigate = onNavigate,
        onRetry = viewModel::loadProfile,
        onLogout = viewModel::logout
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: ProfileUiState, currentDestination: AppKey, onNavigate: (AppKey) -> Unit, onRetry: () -> Unit,
    onLogout: () -> Unit, modifier: Modifier = Modifier){
    var showLogoutDialog by remember { mutableStateOf(false) }
    if (showLogoutDialog) {
        ConfirmDialog (
            title = "Cerrar sesión",
            message = "¿Seguro que deseas salir de tu cuenta?",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Perfil") }) },
        bottomBar = {
            MyGamesBottomBar(currentKey = currentDestination,
                onSelectDestination = onNavigate)
        }) { innerPadding ->
        HorizontalDivider()
        when {
            uiState.isLoading -> {
                loadingView(modifier = Modifier.padding(innerPadding))
            }
            uiState.loadError != null || uiState.user == null -> {
                ErrorView(message = "Error al cargar el perfil", onRetry = onRetry,
                    modifier = Modifier.padding(innerPadding))
            }
            else -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        val user = uiState.user
                        Spacer(modifier = Modifier.height(5.dp))
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(5.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.size(72.dp).clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(user.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(user.name)
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(user.email)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { !showLogoutDialog },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar sesión")
                        }
                    }
                }
            }
        }
    }
}