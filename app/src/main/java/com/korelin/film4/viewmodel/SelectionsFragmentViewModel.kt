package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korelin.film4.App
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import com.korelin.film4.utils.Result
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class SelectionsFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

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

    init {
        App.instance.dagger.injectSelectionsViewModel(this)
        observeFilmsFromDB()
        loadSelections()
    }

    private fun observeFilmsFromDB() {
        viewModelScope.launch {
            interactor.getFilmsFromDB().collectLatest { films ->
                updateSelections(films)
            }
        }
    }

    private fun updateSelections(films: List<Film>) {
        val popular = films.filter { it.rating >= 8.0 }
        _popularSelectionsLiveData.postValue(popular)

        val new = films.take(10)
        _newSelectionsLiveData.postValue(new)

        val recommended = films.filter { it.rating in 6.0..8.0 }
        _recommendedSelectionsLiveData.postValue(recommended)
    }

    fun loadSelections() {
        _isLoadingLiveData.postValue(true)

        viewModelScope.launch {
            when (val result = interactor.getFilmsFromApi(1)) {
                is Result.Success -> {
                    _isLoadingLiveData.postValue(false)
                }
                is Result.Error -> {
                    _errorLiveData.postValue(result.message)
                    _isLoadingLiveData.postValue(false)
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadPopularFromApi() {
        viewModelScope.launch {
            _isLoadingLiveData.postValue(true)
            when (val result = interactor.getFilmsFromApi(1)) {
                is Result.Success -> {
                    _isLoadingLiveData.postValue(false)
                }
                is Result.Error -> {
                    _errorLiveData.postValue(result.message)
                    _isLoadingLiveData.postValue(false)
                }
                else -> {}
            }
        }
    }

    fun refreshSelections() {
        loadSelections()
    }
}