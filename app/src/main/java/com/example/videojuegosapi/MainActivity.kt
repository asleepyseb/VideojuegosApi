
package com.example.videojuegosapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.videojuegosapi.ui.navigation.MyGamesNavigation
import com.example.videojuegosapi.ui.theme.VideojuegosApiTheme
import com.example.videojuegosapi.ui.viewmodel.GameViewModel
import com.example.videojuegosapi.ui.viewmodel.GameViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as VideojuegosApiApp).container
        setContent {
            VideojuegosApiTheme {
                MyGamesNavigation(container = container)
            }
        }
    }
}
