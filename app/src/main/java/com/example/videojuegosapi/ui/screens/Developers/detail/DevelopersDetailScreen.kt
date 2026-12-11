package com.example.videojuegosapi.ui.screens.Developers.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.videojuegosapi.data.remote.dto.DeveloperDto
import com.example.videojuegosapi.ui.UiState
import com.example.videojuegosapi.ui.components.ConfirmDialog
import com.example.videojuegosapi.ui.components.ErrorView
import com.example.videojuegosapi.ui.components.loadingView

@Composable
fun DeveloperDetailRoute(
    viewModel: DevelopersDetailViewModel,
    onBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()
    val deleteError by viewModel.deleteError.collectAsState()
    val isDeleted by viewModel.isDeleted.collectAsState()

    LaunchedEffect(isDeleted) {
        if (isDeleted) {
            viewModel.onDeletedNavigated()
            onBack()
        }
    }

    DeveloperDetailScreen(
        uiState = uiState,
        isDeleting = isDeleting,
        deleteError = deleteError,
        onRetry = viewModel::loadDeveloper,
        onBack = onBack,
        onEditClick = onNavigateToEdit,
        onConfirmDelete = viewModel::deleteDeveloper,
        onDismissDeleteError = viewModel::clearDeleteError,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperDetailScreen(
    uiState: UiState<DeveloperDto>,
    isDeleting: Boolean,
    deleteError: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDeleteError: () -> Unit,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Detalle de desarrolladora") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                        )
                    }
                },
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
                val developer = uiState.data

                if (showDeleteDialog) {
                    ConfirmDialog(
                        title = "Eliminar desarrolladora",
                        message = "¿Seguro que deseas eliminar a ${developer.nombre}? También se eliminarán los videojuegos asociados.",
                        confirmText = "Eliminar",
                        isDestructive = true,
                        onConfirm = {
                            showDeleteDialog = false
                            onConfirmDelete()
                        },
                        onDismiss = { showDeleteDialog = false },
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = developer.nombre,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            HorizontalDivider()
                            DetailRow(label = "País", value = developer.pais)
                            DetailRow(
                                label = "Año de fundación",
                                value = developer.anioFundacion.toString(),
                            )
                        }
                    }

                    if (deleteError != null) {
                        Text(
                            text = deleteError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onEditClick(developer.id) },
                            modifier = Modifier.weight(1f),
                            enabled = !isDeleting,
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Editar")
                        }

                        Button(
                            onClick = {
                                onDismissDeleteError()
                                showDeleteDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !isDeleting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError,
                            ),
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = if (isDeleting) "Eliminando..." else "Eliminar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeveloperDetailScreenPreview() {
    val sampleDeveloper = DeveloperDto(
        id = 1,
        nombre = "Rockstar Games",
        pais = "Estados Unidos",
        anioFundacion = 1998,
    )

    MaterialTheme {
        DeveloperDetailScreen(
            uiState = UiState.Success(sampleDeveloper),
            isDeleting = false,
            deleteError = null,
            onRetry = {},
            onBack = {},
            onEditClick = {},
            onConfirmDelete = {},
            onDismissDeleteError = {},
        )
    }
}