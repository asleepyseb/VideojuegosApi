package com.example.videojuegosapi

import android.app.Application
import com.example.videojuegosapi.di.AppContainer

class VideojuegosApiApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}