package com.example.videojuegosapi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videojuegosapi.ui.viewmodel.RegisterUiState
import com.example.videojuegosapi.ui.viewmodel.RegisterViewModel

@Composable
fun RegisterRoute(viewModel: RegisterViewModel, onRegisterSuccess: () -> Unit, onNavigateToLogin: () -> Unit){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.registerSuccess) {
        if (uiState.registerSuccess) {
            viewModel.onRegisterNavigated()
            onRegisterSuccess()
        }
    }
    RegisterScreen(
        uiState = uiState,
        onNameChange = viewModel::nameChange,
        onEmailChange = viewModel::emailChange,
        onPasswordChange = viewModel::passChange,
        onPasswordConfirmationChange = viewModel::confPassChange,
        onRegisterClick = viewModel::onRegisterClick,
        onNavigateToLogin = onNavigateToLogin
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(uiState: RegisterUiState, onNameChange: (String) -> Unit, onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit, onPasswordConfirmationChange: (String) -> Unit,
    onRegisterClick: () -> Unit, onNavigateToLogin: () -> Unit, modifier: Modifier = Modifier){
    TopAppBar(title = { Text("Crear cuenta")})
    HorizontalDivider()
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(10.dp)) {
            Spacer(modifier = Modifier.height(5.dp))
            OutlinedTextField(value = uiState.name, onValueChange = onNameChange, label = { Text("Nombre") },
                leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(5.dp))
            OutlinedTextField(value = uiState.email, onValueChange = onEmailChange, label = { Text("Correo") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(5.dp))
            OutlinedTextField(value = uiState.password, onValueChange = onPasswordChange,
                label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(),
                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(5.dp))
            OutlinedTextField(value = uiState.passwordConfirmation, onValueChange = onPasswordConfirmationChange,
                label = { Text("Confirmar contraseña") }, visualTransformation = PasswordVisualTransformation(),
                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(5.dp))
            Button(onClick = onRegisterClick, modifier = Modifier.fillMaxWidth()) {
                Text("Registrarme")
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(modifier = Modifier.padding(5.dp).fillMaxWidth()) {
                Text("¿Ya tienes cuenta? ")
                Text("Inicia sesión", modifier = Modifier.clickable(onClick = onNavigateToLogin))
            }
        }
    }
}