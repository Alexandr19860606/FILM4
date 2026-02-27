package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.domain.Film
import com.korelin.film4.domain.Interactor

class SelectionsFragmentViewModel : ViewModel() {

    private val _popularSelectionsLiveData = MutableLiveData<List<Film>>()
    val popularSelectionsLiveData: LiveData<List<Film>> = _popularSelectionsLiveData

    private val _newSelectionsLiveData = MutableLiveData<List<Film>>()
    val newSelectionsLiveData: LiveData<List<Film>> = _newSelectionsLiveData

    private val _recommendedSelectionsLiveData = MutableLiveData<List<Film>>()
    val recommendedSelectionsLiveData: LiveData<List<Film>> = _recommendedSelectionsLiveData

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private var interactor = App.instance.interactor
    private var currentPage = 1
    private var isLoading = false

    init {
        loadPopularSelections()
    }

    fun loadPopularSelections() {
        if (isLoading) return

        isLoading = true
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(currentPage, object : Interactor.ApiCallback {
            override fun onSuccess(films: List<Film>) {
                val popular = films.filter { it.rating >= 8.0 }
                _popularSelectionsLiveData.postValue(popular)
                isLoading = false
                _isLoadingLiveData.postValue(false)
            }

            override fun onFailure() {
                isLoading = false
                _isLoadingLiveData.postValue(false)
                _errorLiveData.postValue("Ошибка загрузки популярных фильмов")
            }
        })
    }

    fun loadNewSelections() {
        if (isLoading) return

        isLoading = true
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(currentPage, object : Interactor.ApiCallback {
            override fun onSuccess(films: List<Film>) {
                val new = films.take(films.size / 2)
                _newSelectionsLiveData.postValue(new)
                isLoading = false
                _isLoadingLiveData.postValue(false)
            }

            override fun onFailure() {
                isLoading = false
                _isLoadingLiveData.postValue(false)
                _errorLiveData.postValue("Ошибка загрузки новинок")
            }
        })
    }

    fun loadRecommendedSelections() {
        if (isLoading) return

        isLoading = true
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(currentPage, object : Interactor.ApiCallback {
            override fun onSuccess(films: List<Film>) {
                val recommended = films.filter { it.rating in 6.0..8.0 }
                _recommendedSelectionsLiveData.postValue(recommended)
                isLoading = false
                _isLoadingLiveData.postValue(false)
            }

            override fun onFailure() {
                isLoading = false
                _isLoadingLiveData.postValue(false)
                _errorLiveData.postValue("Ошибка загрузки рекомендаций")
            }
        })
    }

    fun refreshSelections() {
        currentPage = 1
        loadPopularSelections()
        loadNewSelections()
        loadRecommendedSelections()
    }
}