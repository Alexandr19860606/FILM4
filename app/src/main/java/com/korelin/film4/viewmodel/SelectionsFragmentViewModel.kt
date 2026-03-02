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
        loadSelections()
    }

    fun loadSelections() {
        _isLoadingLiveData.postValue(true)

        val testFilms = listOf(
            Film(
                title = "Крепкий орешек",
                poster = "/die_hard.jpg",
                description = "Полицейский Джон Макклейн приезжает в Лос-Анджелес на Рождество...",
                rating = 8.5,
                isInFavorites = false
            ),
            Film(
                title = "Терминатор",
                poster = "/terminator.jpg",
                description = "Киборг-убийца прибывает из будущего в 1984 год...",
                rating = 7.8,
                isInFavorites = false
            ),
            Film(
                title = "Рэмбо",
                poster = "/rambo.jpg",
                description = "Ветеран войны во Вьетнаме Джон Рэмбо ведет уединенную жизнь...",
                rating = 6.9,
                isInFavorites = false
            ),
            Film(
                title = "Матрица",
                poster = "/matrix.jpg",
                description = "Программист Томас Андерсон узнает правду...",
                rating = 9.2,
                isInFavorites = false
            )
        )

        try {
            val popular = testFilms.filter { it.rating >= 8.0 }
            _popularSelectionsLiveData.postValue(popular)

            val new = testFilms.take(testFilms.size / 2)
            _newSelectionsLiveData.postValue(new)

            val recommended = testFilms.filter { it.rating in 6.0..8.0 }
            _recommendedSelectionsLiveData.postValue(recommended)

            _isLoadingLiveData.postValue(false)
        } catch (e: Exception) {
            _isLoadingLiveData.postValue(false)
            _errorLiveData.postValue("Ошибка загрузки подборок: ${e.message}")
        }
    }

    fun refreshSelections() {
        loadSelections()
    }

    fun loadPopularFromApi() {
        _isLoadingLiveData.postValue(true)

        viewModelScope.launch {
            interactor.getFilmsFromApi(1, object : Interactor.ApiCallback {
                override fun onSuccess() {
                    viewModelScope.launch {
                        val films = interactor.getFilmsFromDB().value ?: emptyList()
                        val popular = films.filter { it.rating >= 8.0 }
                        _popularSelectionsLiveData.postValue(popular)
                        _isLoadingLiveData.postValue(false)
                    }
                }

                override fun onFailure() {
                    _isLoadingLiveData.postValue(false)
                    _errorLiveData.postValue("Ошибка загрузки популярных фильмов")
                }
            })
        }
    }

    fun loadNewFromApi() {
        _isLoadingLiveData.postValue(true)

        viewModelScope.launch {
            interactor.getFilmsFromApi(1, object : Interactor.ApiCallback {
                override fun onSuccess() {
                    viewModelScope.launch {
                        val films = interactor.getFilmsFromDB().value ?: emptyList()
                        val new = films.take(10)
                        _newSelectionsLiveData.postValue(new)
                        _isLoadingLiveData.postValue(false)
                    }
                }

                override fun onFailure() {
                    _isLoadingLiveData.postValue(false)
                    _errorLiveData.postValue("Ошибка загрузки новинок")
                }
            })
        }
    }

    fun loadRecommendedFromApi() {
        _isLoadingLiveData.postValue(true)

        viewModelScope.launch {
            interactor.getFilmsFromApi(1, object : Interactor.ApiCallback {
                override fun onSuccess() {
                    viewModelScope.launch {
                        val films = interactor.getFilmsFromDB().value ?: emptyList()
                        val recommended = films.filter { it.rating in 6.0..8.0 }
                        _recommendedSelectionsLiveData.postValue(recommended)
                        _isLoadingLiveData.postValue(false)
                    }
                }

                override fun onFailure() {
                    _isLoadingLiveData.postValue(false)
                    _errorLiveData.postValue("Ошибка загрузки рекомендаций")
                }
            })
        }
    }
}