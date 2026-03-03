package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import com.korelin.film4.utils.SingleLiveEvent
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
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
    private val disposables = CompositeDisposable()

    init {
        App.instance.dagger.injectHomeViewModel(this)
        observeFilmsFromDB()
        loadFilms()
    }

    private fun observeFilmsFromDB() {
        interactor.getFilmsFromDB()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { films ->
                _filmsListLiveData.value = films
            }.let { disposables.add(it) }
    }

    fun loadFilms() {
        if (isLoading) return

        isLoading = true
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(currentPage)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { _ ->
                    currentPage++
                    isLoading = false
                    _isLoadingLiveData.value = false
                },
                { error ->
                    _errorLiveData.value = error.message ?: "Ошибка загрузки"
                    isLoading = false
                    _isLoadingLiveData.value = false
                }
            ).let { disposables.add(it) }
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
        interactor.clearCache()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { refresh() },
                { error -> _errorLiveData.value = error.message }
            ).let { disposables.add(it) }
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
    }
}