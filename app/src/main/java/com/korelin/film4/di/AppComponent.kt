package com.korelin.film4.di

import com.korelin.film4.di.modules.DatabaseModule
import com.korelin.film4.di.modules.DomainModule
import com.korelin.film4.di.modules.RemoteModule
import com.korelin.film4.view.fragments.DetailsFragment
import com.korelin.film4.viewmodel.DetailsFragmentViewModel
import com.korelin.film4.viewmodel.FavoritesFragmentViewModel
import com.korelin.film4.viewmodel.HomeFragmentViewModel
import com.korelin.film4.viewmodel.SettingsFragmentViewModel
import com.korelin.film4.viewmodel.SelectionsFragmentViewModel
import com.korelin.film4.viewmodel.WatchLaterFragmentViewModel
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
}