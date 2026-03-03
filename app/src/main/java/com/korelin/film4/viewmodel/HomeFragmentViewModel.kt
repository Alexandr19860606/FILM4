package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korelin.film4.App
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import com.korelin.film4.utils.Result
import com.korelin.film4.utils.SingleLiveEvent
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class HomeFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

    private val _filmsListLiveData = MutableLiveData<List<Film>>()
    val filmsListLiveData: LiveData<List<Film>> = _filmsListLiveData

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = SingleLiveEvent<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private var currentPage = 1
    private var isLoading = false

    init {
        App.instance.dagger.injectHomeViewModel(this)
        observeFilmsFromDB()
        loadFilms()
    }

    private fun observeFilmsFromDB() {
        viewModelScope.launch {
            interactor.getFilmsFromDB().collectLatest { films ->
                _filmsListLiveData.postValue(films)
            }
        }
    }

    fun loadFilms() {
        if (isLoading) return

        isLoading = true
        _isLoadingLiveData.postValue(true)

        viewModelScope.launch {
            when (val result = interactor.getFilmsFromApi(currentPage)) {
                is Result.Success -> {
                    currentPage++
                    isLoading = false
                    _isLoadingLiveData.postValue(false)
                }
                is Result.Error -> {
                    _errorLiveData.postValue(result.message)
                    isLoading = false
                    _isLoadingLiveData.postValue(false)
                }
                is Result.Loading -> {}
            }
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