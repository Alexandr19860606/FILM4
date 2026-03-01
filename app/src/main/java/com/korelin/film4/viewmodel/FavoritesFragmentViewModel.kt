package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korelin.film4.App
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import kotlinx.coroutines.launch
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

    init {
        App.instance.dagger.injectFavoritesViewModel(this)
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _isLoadingLiveData.postValue(true)
            try {
                val favorites = interactor.getFavoriteFilms()
                _favoritesListLiveData.postValue(favorites)
            } catch (e: Exception) {
                _errorLiveData.postValue("Ошибка загрузки избранного")
            } finally {
                _isLoadingLiveData.postValue(false)
            }
        }
    }

    fun toggleFavorite(film: Film) {
        viewModelScope.launch {
            val newStatus = !film.isInFavorites
            interactor.updateFavoriteStatus(film.title, newStatus)
            film.isInFavorites = newStatus
            loadFavorites() // Перезагружаем список избранного
        }
    }

    fun removeFromFavorites(film: Film) {
        viewModelScope.launch {
            interactor.updateFavoriteStatus(film.title, false)
            loadFavorites()
        }
    }
}