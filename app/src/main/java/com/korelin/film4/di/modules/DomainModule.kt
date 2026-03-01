package com.korelin.film4.di.modules

import android.content.Context
import com.korelin.film4.data.MainRepository
import com.korelin.film4.data.PreferenceProvider
import com.korelin.film4.data.TmdbApi
import com.korelin.film4.domain.Interactor
import com.korelin.film4.domain.InteractorImpl
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DomainModule(private val context: Context) {

    @Provides
    fun provideContext(): Context = context

    @Singleton
    @Provides
    fun providePreferences(context: Context): PreferenceProvider = PreferenceProvider(context)

    @Singleton
    @Provides
    fun provideInteractor(
        repository: MainRepository,
        tmdbApi: TmdbApi,
        preferenceProvider: PreferenceProvider
    ): Interactor = InteractorImpl(repository, tmdbApi, preferenceProvider)
}