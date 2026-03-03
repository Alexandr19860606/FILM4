package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import javax.inject.Inject

class WatchLaterFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

    private val _watchLaterListLiveData = MutableLiveData<List<Film>>()
    val watchLaterListLiveData: LiveData<List<Film>> = _watchLaterListLiveData

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private val watchLaterList = mutableListOf<Film>()

    init {
        App.instance.dagger.injectWatchLaterViewModel(this)
        loadWatchLater()
    }

    fun loadWatchLater() {
        _isLoadingLiveData.postValue(true)
        _watchLaterListLiveData.postValue(watchLaterList)
        _isLoadingLiveData.postValue(false)
    }

    fun addToWatchLater(film: Film) {
        if (!watchLaterList.contains(film)) {
            watchLaterList.add(film)
            _watchLaterListLiveData.postValue(watchLaterList)
        }
    }

    fun removeFromWatchLater(film: Film) {
        watchLaterList.remove(film)
        _watchLaterListLiveData.postValue(watchLaterList)
    }

    fun isInWatchLater(film: Film): Boolean {
        return watchLaterList.contains(film)
    }

    fun clearWatchLater() {
        watchLaterList.clear()
        _watchLaterListLiveData.postValue(watchLaterList)
    }
}