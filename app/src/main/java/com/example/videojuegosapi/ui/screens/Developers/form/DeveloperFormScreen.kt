package com.example.videojuegosapi.ui.screens.Developers.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.videojuegosapi.ui.components.ErrorView
import com.example.videojuegosapi.ui.components.loadingView

@Composable
fun DeveloperFormRoute(
    viewModel: DeveloperFormViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSaveSuccess) {
        if (uiState.isSaveSuccess) {
            viewModel.onSaveNavigated()
            onBack()
        }
    }

    DeveloperFormScreen(
        uiState = uiState,
        onRetryLoad = viewModel::retryLoad,
        onBack = onBack,
        onNombreChange = viewModel::onNombreChange,
        onPaisChange = viewModel::onPaisChange,
        onAnioFundacionChange = viewModel::onAnioFundacionChange,
        onSaveClick = viewModel::onSaveClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperFormScreen(
    uiState: DeveloperFormUiState,
    onRetryLoad: () -> Unit,
    onBack: () -> Unit,
    onNombreChange: (String) -> Unit,
    onPaisChange: (String) -> Unit,
    onAnioFundacionChange: (String) -> Unit,
    onSaveClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditMode) "Editar desarrolladora" else "Nueva desarrolladora",
                    )
                },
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
        when {
            uiState.isInitialLoading -> {
                loadingView(modifier = Modifier.padding(innerPadding))
            }
            uiState.initialLoadError != null -> {
                ErrorView(
                    message = uiState.initialLoadError,
                    onRetry = onRetryLoad,
                    modifier = Modifier.padding(innerPadding),
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.nombre,
                        onValueChange = onNombreChange,
                        label = { Text(text = "Nombre") },
                        isError = uiState.nombreError != null,
                        supportingText = uiState.nombreError?.let { { Text(text = it) } },
                        singleLine = true,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = uiState.pais,
                        onValueChange = onPaisChange,
                        label = { Text(text = "País") },
                        isError = uiState.paisError != null,
                        supportingText = uiState.paisError?.let { { Text(text = it) } },
                        singleLine = true,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = uiState.anioFundacion,
                        onValueChange = onAnioFundacionChange,
                        label = { Text(text = "Año de fundación") },
                        isError = uiState.anioFundacionError != null,
                        supportingText = uiState.anioFundacionError?.let { { Text(text = it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (uiState.generalError != null) {
                        Text(
                            text = uiState.generalError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onSaveClick,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = if (uiState.isEditMode) "Guardar cambios" else "Registrar desarrolladora",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeveloperFormCreatePreview() {
    MaterialTheme {
        DeveloperFormScreen(
            uiState = DeveloperFormUiState(isEditMode = false),
            onRetryLoad = {},
            onBack = {},
            onNombreChange = {},
            onPaisChange = {},
            onAnioFundacionChange = {},
            onSaveClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeveloperFormEditPreview() {
    MaterialTheme {
        DeveloperFormScreen(
            uiState = DeveloperFormUiState(
                isEditMode = true,
                nombre = "Rockstar Games",
                pais = "Estados Unidos",
                anioFundacion = "1998",
            ),
            onRetryLoad = {},
            onBack = {},
            onNombreChange = {},
            onPaisChange = {},
            onAnioFundacionChange = {},
            onSaveClick = {},
        )
    }
}