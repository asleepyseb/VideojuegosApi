package com.example.videojuegosapi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videojuegosapi.ui.viewmodel.LoginUiState
import com.example.videojuegosapi.ui.viewmodel.LoginViewModel

@Composable
fun LoginRoute(viewModel: LoginViewModel, onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) {
            viewModel.onLoginNavigated()
            onLoginSuccess()
        }
    }
    LoginScreen(
        uiState = uiState,
        onEmailChange = viewModel::emailChange,
        onPasswordChange = viewModel::passChange,
        onLoginClick = viewModel::login,
        onNavigateToRegister = onNavigateToRegister
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(uiState: LoginUiState, onEmailChange: (String) -> Unit, onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit, onNavigateToRegister: () -> Unit, modifier: Modifier = Modifier){
    TopAppBar(title = {Text("Iniciar sesión")})
    HorizontalDivider()
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(10.dp)) {
            Spacer(modifier = Modifier.height(5.dp))
            OutlinedTextField(value = uiState.email, onValueChange = onEmailChange,
                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(5.dp))
            OutlinedTextField(value = uiState.password, onValueChange = onPasswordChange,
                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                label = { Text("Contraseña") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(5.dp))
            Button(onClick = onLoginClick, modifier = Modifier.fillMaxWidth()) {
                Text("Iniciar sesión")
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(5.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text("¿No tienes cuenta? ")
                Text("Registrate", modifier = Modifier.clickable(onClick = onNavigateToRegister))
            }
        }
    }
}