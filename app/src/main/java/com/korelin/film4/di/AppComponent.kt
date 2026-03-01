package com.korelin.film4.di

import com.korelin.film4.di.modules.DatabaseModule
import com.korelin.film4.di.modules.DomainModule
import com.korelin.film4.di.modules.RemoteModule
import com.korelin.film4.viewmodel.*
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        RemoteModule::class,
        DatabaseModule::class,
        DomainModule::class
    ]
)
interface AppComponent {

    fun injectHomeViewModel(homeFragmentViewModel: HomeFragmentViewModel)
    fun injectFavoritesViewModel(favoritesFragmentViewModel: FavoritesFragmentViewModel)
    fun injectWatchLaterViewModel(watchLaterFragmentViewModel: WatchLaterFragmentViewModel)
    fun injectSelectionsViewModel(selectionsFragmentViewModel: SelectionsFragmentViewModel)
    fun injectDetailsViewModel(detailsFragmentViewModel: DetailsFragmentViewModel)
    fun injectSettingsViewModel(settingsFragmentViewModel: SettingsFragmentViewModel)  // Новый метод
}