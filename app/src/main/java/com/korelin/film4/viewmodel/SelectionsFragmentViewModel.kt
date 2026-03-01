package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.domain.Film
import com.korelin.film4.domain.Interactor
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

    private var allFilms = mutableListOf<Film>()

    init {
        App.instance.dagger.injectSelectionsViewModel(this)
        loadSelections()
    }

    fun loadSelections() {
        _isLoadingLiveData.postValue(true)

        // В реальном приложении здесь должны быть разные запросы к API
        // Например:
        // interactor.getPopularFilms(...)
        // interactor.getNewFilms(...)
        // interactor.getRecommendedFilms(...)

        // Пока используем заглушку с тестовыми данными
        val testFilms = listOf(
            Film(
                "Крепкий орешек",
                "/die_hard.jpg",
                "Полицейский Джон Макклейн приезжает в Лос-Анджелес на Рождество, чтобы помириться с женой. Но праздник превращается в кошмар, когда небоскреб захватывают террористы.",
                8.5
            ),
            Film(
                "Терминатор",
                "/terminator.jpg",
                "Киборг-убийца прибывает из будущего в 1984 год, чтобы уничтожить Сару Коннор, будущую мать лидера сопротивления.",
                7.8
            ),
            Film(
                "Рэмбо",
                "/rambo.jpg",
                "Ветеран войны во Вьетнаме Джон Рэмбо ведет уединенную жизнь, но когда его друга похищает коррумпированный шериф, Рэмбо вынужден применить свои боевые навыки.",
                6.9
            ),
            Film(
                "Матрица",
                "/matrix.jpg",
                "Программист Томас Андерсон, известный в сети как хакер Нео, узнает правду: мир, в котором он живет - всего лишь виртуальная симуляция.",
                9.2
            )
        )

        allFilms.clear()
        allFilms.addAll(testFilms)

        try {
            // Популярные подборки (фильмы с рейтингом выше 8)
            val popular = allFilms.filter { it.rating >= 8.0 }
            _popularSelectionsLiveData.postValue(popular)

            // Новинки (здесь можно добавить логику для новинок)
            // Пока просто берем половину списка
            val new = allFilms.take(allFilms.size / 2)
            _newSelectionsLiveData.postValue(new)

            // Рекомендации (фильмы с рейтингом от 6 до 8)
            val recommended = allFilms.filter { it.rating in 6.0..8.0 }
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

    // Метод для загрузки популярных фильмов из API
    fun loadPopularFromApi() {
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(1, object : Interactor.ApiCallback {
            override fun onSuccess(films: List<Film>) {
                val popular = films.filter { it.rating >= 8.0 }
                _popularSelectionsLiveData.postValue(popular)
                _isLoadingLiveData.postValue(false)
            }

            override fun onFailure() {
                _isLoadingLiveData.postValue(false)
                _errorLiveData.postValue("Ошибка загрузки популярных фильмов")
            }
        })
    }

    // Метод для загрузки новинок из API
    fun loadNewFromApi() {
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(1, object : Interactor.ApiCallback {
            override fun onSuccess(films: List<Film>) {
                val new = films.take(10) // Первые 10 фильмов как "новинки"
                _newSelectionsLiveData.postValue(new)
                _isLoadingLiveData.postValue(false)
            }

            override fun onFailure() {
                _isLoadingLiveData.postValue(false)
                _errorLiveData.postValue("Ошибка загрузки новинок")
            }
        })
    }

    // Метод для загрузки рекомендаций из API
    fun loadRecommendedFromApi() {
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(1, object : Interactor.ApiCallback {
            override fun onSuccess(films: List<Film>) {
                val recommended = films.filter { it.rating in 6.0..8.0 }
                _recommendedSelectionsLiveData.postValue(recommended)
                _isLoadingLiveData.postValue(false)
            }

            override fun onFailure() {
                _isLoadingLiveData.postValue(false)
                _errorLiveData.postValue("Ошибка загрузки рекомендаций")
            }
        })
    }
}