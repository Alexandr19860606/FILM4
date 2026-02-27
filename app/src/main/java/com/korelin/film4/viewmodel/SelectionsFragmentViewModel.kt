package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.domain.Film
import com.korelin.film4.domain.OnlineService
import com.korelin.film4.MainActivity


class SelectionsFragmentViewModel : ViewModel() {

    private val _popularSelectionsLiveData = MutableLiveData<List<Film>>()
    val popularSelectionsLiveData: LiveData<List<Film>> = _popularSelectionsLiveData

    private val _newSelectionsLiveData = MutableLiveData<List<Film>>()
    val newSelectionsLiveData: LiveData<List<Film>> = _newSelectionsLiveData

    private val _recommendedSelectionsLiveData = MutableLiveData<List<Film>>()
    val recommendedSelectionsLiveData: LiveData<List<Film>> = _recommendedSelectionsLiveData

    private var interactor = App.instance.interactor

    init {
        loadSelections()
    }

    fun loadSelections() {
        val allFilms = interactor.getFilmsDB()

        // Популярные подборки (фильмы с рейтингом выше 8)
        val popular = allFilms.filter { it.rating >= 8.0 }
        _popularSelectionsLiveData.postValue(popular)


        val new = allFilms.take(allFilms.size / 2)
        _newSelectionsLiveData.postValue(new)

        // Рекомендации (фильмы с рейтингом от 6 до 8)
        val recommended = allFilms.filter { it.rating in 6.0..8.0 }
        _recommendedSelectionsLiveData.postValue(recommended)
    }

    fun refreshSelections() {
        loadSelections()
    }
}