package com.korelin.film4.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.domain.Film

class FavoritesFragmentViewModel : ViewModel() {
    val favoritesListLiveData: MutableLiveData<List<Film>> = MutableLiveData()
    private var interactor = App.instance.interactor

    init {

        val allFilms = interactor.getFilmsDB()
        val favorites = allFilms.filter { it.isInFavorites }
        favoritesListLiveData.postValue(favorites)
    }
}