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

    private val disposables = CompositeDisposable()

    init {
        App.instance.dagger.injectSelectionsViewModel(this)
        observeFilmsFromDB()
        loadSelections()
    }

    private fun observeFilmsFromDB() {
        interactor.getFilmsFromDB()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { films ->
                updateSelections(films)
            }.let { disposables.add(it) }
    }

    private fun updateSelections(films: List<Film>) {
        val popular = films.filter { it.rating >= 8.0 }
        _popularSelectionsLiveData.value = popular

        val new = films.take(10)
        _newSelectionsLiveData.value = new

        val recommended = films.filter { it.rating in 6.0..8.0 }
        _recommendedSelectionsLiveData.value = recommended
    }

    fun loadSelections() {
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(1)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { _isLoadingLiveData.value = false },
                { error ->
                    _errorLiveData.value = error.message
                    _isLoadingLiveData.value = false
                }
            ).let { disposables.add(it) }
    }

    fun loadPopularFromApi() {
        _isLoadingLiveData.postValue(true)

        interactor.getFilmsFromApi(1)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { _isLoadingLiveData.value = false },
                { error ->
                    _errorLiveData.value = error.message
                    _isLoadingLiveData.value = false
                }
            ).let { disposables.add(it) }
    }

    fun refreshSelections() {
        loadSelections()
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
    }
}