package com.korelin.film4.di.modules

import com.korelin.film4.data.MainRepository
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DatabaseModule {

    @Provides
    @Singleton
    fun provideRepository(): MainRepository = MainRepository()
}