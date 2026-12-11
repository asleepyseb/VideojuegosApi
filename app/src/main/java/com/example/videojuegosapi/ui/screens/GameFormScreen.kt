
package com.example.videojuegosapi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videojuegosapi.data.remote.dto.GameRequest
import com.example.videojuegosapi.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameFormScreen(
    viewModel: GameViewModel,
    gameId: Int? = null,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val game = state.games.find { it.id == gameId }

    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var devId by remember { mutableStateOf<Int?>(null) }
    var genId by remember { mutableStateOf<Int?>(null) }
    var activo by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var devExpanded by remember { mutableStateOf(false) }
    var genExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadData() }

    LaunchedEffect(game) {
        if (game != null && nombre.isEmpty()) {
            nombre = game.nombre
            descripcion = game.descripcion.orEmpty()
            anio = game.anioLanzamiento.toString()
            precio = game.precio.toString()
            devId = game.desarrolladorId
            genId = game.generoId
            activo = game.activo
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (gameId == null) "Registrar videojuego" else "Editar videojuego") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Volver") }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(anio, { anio = it }, label = { Text("Año de lanzamiento") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(precio, { precio = it }, label = { Text("Precio") }, modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(devExpanded, { devExpanded = it }) {
                OutlinedTextField(
                    value = state.developers.find { it.id == devId }?.nombre.orEmpty(),
                    onValueChange = {}, readOnly = true,
                    label = { Text("Desarrollador") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(devExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(devExpanded, { devExpanded = false }) {
                    state.developers.forEach {
                        DropdownMenuItem(
                            text = { Text(it.nombre) },
                            onClick = { devId = it.id; devExpanded = false }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(genExpanded, { genExpanded = it }) {
                OutlinedTextField(
                    value = state.genres.find { it.id == genId }?.nombre.orEmpty(),
                    onValueChange = {}, readOnly = true,
                    label = { Text("Género") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(genExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(genExpanded, { genExpanded = false }) {
                    state.genres.forEach {
                        DropdownMenuItem(
                            text = { Text(it.nombre) },
                            onClick = { genId = it.id; genExpanded = false }
                        )
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Activo")
                Switch(checked = activo, onCheckedChange = { activo = it })
            }

            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)

            Button(
                onClick = {
                    val year = anio.toIntOrNull()
                    val price = precio.toDoubleOrNull()

                    error = when {
                        nombre.isBlank() -> "Escribe el nombre."
                        descripcion.isBlank() -> "Escribe la descripción."
                        year == null -> "Año inválido."
                        price == null || price < 0 -> "Precio inválido."
                        devId == null -> "Selecciona un desarrollador."
                        genId == null -> "Selecciona un género."
                        else -> ""
                    }

                    if (error.isEmpty()) {
                        val request = GameRequest(
                            nombre.trim(), descripcion.trim(), year!!,
                            price!!, activo, devId!!, genId!!
                        )
                        if (gameId == null) viewModel.createGame(request)
                        else viewModel.updateGame(gameId, request)
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (gameId == null) "Registrar" else "Guardar cambios")
            }
        }
    }
}
