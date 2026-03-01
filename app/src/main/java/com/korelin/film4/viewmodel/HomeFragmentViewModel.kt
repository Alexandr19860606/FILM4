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

class HomeFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

    private val _filmsListLiveData = MutableLiveData<List<Film>>()
    val filmsListLiveData: LiveData<List<Film>> = _filmsListLiveData

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private var currentPage = 1
    private var isLoading = false
    private var allFilms = mutableListOf<Film>()

    init {
        App.instance.dagger.injectHomeViewModel(this)
    }

    fun loadFilms() {
        if (isLoading) return

        isLoading = true
        _isLoadingLiveData.postValue(true)

        viewModelScope.launch {
            // Вызов suspend функции внутри корутины
            interactor.getFilmsFromApi(currentPage, object : Interactor.ApiCallback {
                override fun onSuccess(films: List<Film>) {
                    allFilms.clear()
                    allFilms.addAll(films)
                    _filmsListLiveData.postValue(allFilms)
                    isLoading = false
                    _isLoadingLiveData.postValue(false)
                    currentPage++
                }

                override fun onFailure() {
                    viewModelScope.launch {
                        // Вызов suspend функции внутри корутины
                        val cachedFilms = interactor.getFilmsFromDB()
                        if (cachedFilms.isNotEmpty()) {
                            allFilms.clear()
                            allFilms.addAll(cachedFilms)
                            _filmsListLiveData.postValue(allFilms)
                            _errorLiveData.postValue("Используются кэшированные данные")
                        } else {
                            _errorLiveData.postValue("Ошибка загрузки данных и кэш пуст")
                        }
                        isLoading = false
                        _isLoadingLiveData.postValue(false)
                    }
                }
            })
        }
    }

    fun refresh() {
        currentPage = 1
        allFilms.clear()
        loadFilms()
    }

    fun loadNextPage() {
        if (!isLoading && currentPage <= 5) {
            loadFilms()
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            // Вызов suspend функции внутри корутины
            interactor.clearCache()
            refresh()
        }
    }
}