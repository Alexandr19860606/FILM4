package com.korelin.film4.di.modules

import android.content.Context
import com.korelin.film4.data.MainRepository
import com.korelin.film4.data.dao.FilmDao
import com.korelin.film4.data.db.AppDatabase
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DatabaseModule {

    @Singleton
    @Provides
    fun provideFilmDao(context: Context): FilmDao =
        AppDatabase.getDatabase(context).filmDao()

    @Provides
    @Singleton
    fun provideRepository(filmDao: FilmDao): MainRepository = MainRepository(filmDao)
}