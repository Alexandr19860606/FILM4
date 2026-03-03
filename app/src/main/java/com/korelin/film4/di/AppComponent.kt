package com.korelin.film4.di

import com.korelin.film4.di.modules.DatabaseModule
import com.korelin.film4.di.modules.DomainModule
import com.korelin.film4.di.modules.RemoteModule
import com.korelin.film4.view.fragments.DetailsFragment
import com.korelin.film4.view.fragments.SearchFragment
import com.korelin.film4.viewmodel.*
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [
    RemoteModule::class,
    DatabaseModule::class,
    DomainModule::class
])
interface AppComponent {
    fun injectHomeViewModel(viewModel: HomeFragmentViewModel)
    fun injectDetailsViewModel(viewModel: DetailsFragmentViewModel)
    fun injectFavoritesViewModel(viewModel: FavoritesFragmentViewModel)
    fun injectSettingsViewModel(viewModel: SettingsFragmentViewModel)
    fun injectSelectionsViewModel(viewModel: SelectionsFragmentViewModel)
    fun injectWatchLaterViewModel(viewModel: WatchLaterFragmentViewModel)
    fun injectDetailsFragment(fragment: DetailsFragment)
    fun injectSearchFragment(fragment: SearchFragment)
}