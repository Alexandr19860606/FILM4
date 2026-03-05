package com.korelin.film4.di.modules

import android.content.Context
import androidx.room.Room
import com.korelin.film4.data.dao.FilmDao
import com.korelin.film4.data.db.AppDatabase
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "films_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideFilmDao(appDatabase: AppDatabase): FilmDao {
        return appDatabase.filmDao()
    }
}