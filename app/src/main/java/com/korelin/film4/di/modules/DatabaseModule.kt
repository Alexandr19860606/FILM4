package com.korelin.film4.di.modules

import android.content.Context
import com.korelin.film4.data.DatabaseHelper
import com.korelin.film4.data.MainRepository
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DatabaseModule {

    @Singleton
    @Provides
    fun provideDatabaseHelper(context: Context): DatabaseHelper = DatabaseHelper(context)

    @Provides
    @Singleton
    fun provideRepository(databaseHelper: DatabaseHelper): MainRepository = MainRepository(databaseHelper)
}