package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.domain.Film
import com.korelin.film4.domain.Interactor
import javax.inject.Inject

class FavoritesFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

    private val _favoritesListLiveData = MutableLiveData<List<Film>>()
    val favoritesListLiveData: LiveData<List<Film>> = _favoritesListLiveData

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private val favoritesList = mutableListOf<Film>()

    init {
        App.instance.dagger.injectFavoritesViewModel(this)
        loadFavorites()
    }

    fun loadFavorites() {
        _isLoadingLiveData.postValue(true)
        _favoritesListLiveData.postValue(favoritesList)
        _isLoadingLiveData.postValue(false)
    }

    fun addToFavorites(film: Film) {
        if (!favoritesList.contains(film)) {
            film.isInFavorites = true
            favoritesList.add(film)
            _favoritesListLiveData.postValue(favoritesList)
        }
    }

    fun removeFromFavorites(film: Film) {
        if (favoritesList.contains(film)) {
            film.isInFavorites = false
            favoritesList.remove(film)
            _favoritesListLiveData.postValue(favoritesList)
        }
    }

    fun toggleFavorite(film: Film) {
        if (favoritesList.contains(film)) {
            removeFromFavorites(film)
        } else {
            addToFavorites(film)
        }
    }
}