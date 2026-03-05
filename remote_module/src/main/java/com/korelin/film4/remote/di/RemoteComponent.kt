package com.korelin.film4.remote.di

import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [RemoteModule::class])
interface RemoteComponent : RemoteProvider