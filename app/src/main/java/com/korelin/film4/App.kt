package com.korelin.film4

import android.app.Application
import com.korelin.film4.di.AppComponent
import com.korelin.film4.di.DaggerAppComponent
import com.korelin.film4.di.modules.DatabaseModule
import com.korelin.film4.di.modules.DomainModule
import com.korelin.film4.remote.di.DaggerRemoteComponent

class App : Application() {
    lateinit var dagger: AppComponent

    override fun onCreate() {
        super.onCreate()
        instance = this

        val remoteProvider = DaggerRemoteComponent.create()

        dagger = DaggerAppComponent.builder()
            .remoteProvider(remoteProvider)
            .databaseModule(DatabaseModule())
            .domainModule(DomainModule(this))
            .build()
    }

    companion object {
        lateinit var instance: App
            private set
    }
}