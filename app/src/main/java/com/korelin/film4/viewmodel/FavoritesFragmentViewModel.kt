package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.domain.Film
import com.korelin.film4.domain.Interactor

class FavoritesFragmentViewModel : ViewModel() {

    private val _favoritesListLiveData = MutableLiveData<List<Film>>()
    val favoritesListLiveData: LiveData<List<Film>> = _favoritesListLiveData

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private var interactor = App.instance.interactor
    private val favoritesList = mutableListOf<Film>()

    init {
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

    fun isFavorite(film: Film): Boolean {
        return favoritesList.contains(film)
    }
}