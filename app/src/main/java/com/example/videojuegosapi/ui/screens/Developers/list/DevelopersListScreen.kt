package com.example.videojuegosapi.ui.screens.Developers.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.videojuegosapi.data.remote.dto.DeveloperDto
import com.example.videojuegosapi.ui.UiState
import com.example.videojuegosapi.ui.components.EmptyView
import com.example.videojuegosapi.ui.components.ErrorView
import com.example.videojuegosapi.ui.components.loadingView
import com.example.videojuegosapi.ui.components.MyGamesBottomBar
import com.example.videojuegosapi.ui.navigation.AppKey

@Composable
fun DevelopersListRoute(
    viewModel: DevelopersListViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToCreate: () -> Unit,
    onSelectTopLevel: (AppKey) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    DevelopersListScreen(
        uiState = uiState,
        onRetry = viewModel::loadDevelopers,
        onDeveloperClick = onNavigateToDetail,
        onAddClick = onNavigateToCreate,
        onSelectTopLevel = onSelectTopLevel,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevelopersListScreen(
    uiState: UiState<List<DeveloperDto>>,
    onRetry: () -> Unit,
    onDeveloperClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onSelectTopLevel: (AppKey) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Desarrolladoras") },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar desarrolladora",
                )
            }
        },
        bottomBar = {
            MyGamesBottomBar(
                currentKey = AppKey.DevelopersListKey,
                onSelectDestination = onSelectTopLevel,
            )
        },
    ) { innerPadding ->
        when (uiState) {
            is UiState.Loading -> loadingView(modifier = Modifier.padding(innerPadding))
            is UiState.Error -> ErrorView(
                message = uiState.message,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            is UiState.Success -> {
                if (uiState.data.isEmpty()) {
                    EmptyView(
                        message = "No hay desarrolladoras registradas",
                        modifier = Modifier.padding(innerPadding),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = uiState.data,
                            key = { it.id },
                        ) { developer ->
                            DeveloperCard(
                                developer = developer,
                                onClick = { onDeveloperClick(developer.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeveloperCard(
    developer: DeveloperDto,
    onClick: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = developer.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = developer.pais,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DevelopersListScreenPreview() {
    val sampleDevelopers = listOf(
        DeveloperDto(id = 1, nombre = "Rockstar Games", pais = "Estados Unidos", anioFundacion = 1998),
        DeveloperDto(id = 2, nombre = "Nintendo EPD", pais = "Japón", anioFundacion = 1889),
        DeveloperDto(id = 3, nombre = "CD Projekt Red", pais = "Polonia", anioFundacion = 2002),
    )

    MaterialTheme {
        DevelopersListScreen(
            uiState = UiState.Success(sampleDevelopers),
            onRetry = {},
            onDeveloperClick = {},
            onAddClick = {},
            onSelectTopLevel = {},
        )
    }
}