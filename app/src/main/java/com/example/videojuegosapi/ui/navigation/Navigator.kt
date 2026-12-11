package com.example.videojuegosapi.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList


//controlador de la pila

class Navigator(startDestination: AppKey) {
    val backStack: SnapshotStateList<AppKey> = mutableStateListOf(startDestination)
    var currentTopLevel : AppKey by mutableStateOf(startDestination)
        private set

    fun navigateTo(key: AppKey) {
        if(backStack.lastOrNull() != key) {
            backStack.add(key)
        }
    }

    fun navigateTopLevel(key: AppKey) {
        currentTopLevel = key
        backStack.clear()
        backStack.add(key)
    }

    fun replaceRoot(key: AppKey) {
        if (TopLevelDestination.entries.any { it.key == key }) {
            currentTopLevel = key
        }
        backStack.clear()
        backStack.add(key)
    }

    fun goBack(): Boolean {
        return if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
            true
        } else {
            false
        }
    }
}

@Composable
fun rememberNavigator(startDestination: AppKey): Navigator{
    return remember(startDestination) { Navigator (startDestination)}
}