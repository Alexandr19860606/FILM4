package com.korelin.film4

import android.app.Application
import com.korelin.film4.di.AppComponent
import com.korelin.film4.di.DaggerAppComponent

class App : Application() {
    lateinit var dagger: AppComponent

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Создаем компонент Dagger
        dagger = DaggerAppComponent.create()
    }

    companion object {
        lateinit var instance: App
            private set
    }
}