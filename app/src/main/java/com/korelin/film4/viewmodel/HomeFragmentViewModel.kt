package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korelin.film4.App
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import com.korelin.film4.utils.SingleLiveEvent
import kotlinx.coroutines.launch
import javax.inject.Inject

class HomeFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

    val filmsListLiveData: LiveData<List<Film>>

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = SingleLiveEvent<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private var currentPage = 1
    private var isLoading = false

    init {
        App.instance.dagger.injectHomeViewModel(this)
        filmsListLiveData = interactor.getFilmsFromDB()
        loadFilms()
    }

    fun loadFilms() {
        if (isLoading) return

        isLoading = true
        _isLoadingLiveData.postValue(true)

        viewModelScope.launch {
            interactor.getFilmsFromApi(currentPage, object : Interactor.ApiCallback {
                override fun onSuccess() {
                    isLoading = false
                    _isLoadingLiveData.postValue(false)
                    currentPage++
                }

                override fun onFailure() {
                    _errorLiveData.postValue("Ошибка загрузки данных с сервера")
                    isLoading = false
                    _isLoadingLiveData.postValue(false)
                }
            })
        }
    }

    fun refresh() {
        currentPage = 1
        loadFilms()
    }

    fun loadNextPage() {
        if (!isLoading && currentPage <= 5) {
            loadFilms()
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            interactor.clearCache()
            refresh()
        }
    }
}