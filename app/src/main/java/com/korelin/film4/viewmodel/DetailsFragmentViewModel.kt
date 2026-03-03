package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import javax.inject.Inject

class DetailsFragmentViewModel @Inject constructor(
    private val interactor: Interactor
) : ViewModel() {

    private val _currentFilmLiveData = MutableLiveData<Film>()
    val currentFilmLiveData: LiveData<Film> = _currentFilmLiveData

    fun loadFilm(film: Film) {
        _currentFilmLiveData.postValue(film)
    }

    fun toggleFavorite() {
        _currentFilmLiveData.value?.let { film ->
            film.isInFavorites = !film.isInFavorites
            _currentFilmLiveData.postValue(film)
        }
    }

    fun shareFilm(): String {
        return _currentFilmLiveData.value?.let { film ->
            "Посмотрите фильм: ${film.title}\n\nРейтинг: ${film.rating}\n\n${film.description}"
        } ?: "Нет информации о фильме"
    }
}