package com.korelin.film4.di

import com.korelin.film4.di.modules.DatabaseModule
import com.korelin.film4.di.modules.DomainModule
import com.korelin.film4.remote.di.RemoteProvider
import com.korelin.film4.view.fragments.DetailsFragment
import com.korelin.film4.view.fragments.SearchFragment
import com.korelin.film4.viewmodel.*
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    dependencies = [RemoteProvider::class],
    modules = [
        DatabaseModule::class,
        DomainModule::class
    ]
)
interface AppComponent {
    fun inject(homeFragmentViewModel: HomeFragmentViewModel)
    fun inject(settingsFragmentViewModel: SettingsFragmentViewModel)
    fun inject(detailsFragmentViewModel: DetailsFragmentViewModel)
    fun inject(favoritesFragmentViewModel: FavoritesFragmentViewModel)
    fun inject(selectionsFragmentViewModel: SelectionsFragmentViewModel)
    fun inject(watchLaterFragmentViewModel: WatchLaterFragmentViewModel)
    fun inject(searchViewModel: SearchViewModel)

    fun inject(detailsFragment: DetailsFragment)
    fun inject(searchFragment: SearchFragment)
}