package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import javax.inject.Inject

class FavoritesFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

    private val _favoriteFilmsLiveData = MutableLiveData<List<Film>>()
    val favoriteFilmsLiveData: LiveData<List<Film>> = _favoriteFilmsLiveData

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private val disposables = CompositeDisposable()

    init {
        App.instance.dagger.injectFavoritesViewModel(this)
        loadFavoriteFilms()
    }

    fun loadFavoriteFilms() {
        _isLoadingLiveData.postValue(true)

        interactor.getFavoriteFilms()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { films ->
                    _favoriteFilmsLiveData.value = films
                    _isLoadingLiveData.value = false
                },
                { error ->
                    _errorLiveData.value = error.message ?: "Ошибка загрузки избранных фильмов"
                    _isLoadingLiveData.value = false
                }
            ).let { disposables.add(it) }
    }

    fun removeFromFavorites(film: Film) {
        interactor.updateFavoriteStatus(film.title, false)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                {
                    loadFavoriteFilms() // Перезагружаем список после удаления
                },
                { error ->
                    _errorLiveData.value = error.message ?: "Ошибка удаления из избранного"
                }
            ).let { disposables.add(it) }
    }

    fun refresh() {
        loadFavoriteFilms()
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
    }
}