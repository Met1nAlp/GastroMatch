package com.example.gastromatch

import android.app.Application
import com.example.gastromatch.di.AppContainer

class GastroMatchApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
