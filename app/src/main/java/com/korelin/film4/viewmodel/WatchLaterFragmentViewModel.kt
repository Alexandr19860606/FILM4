package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.domain.Film
import com.korelin.film4.domain.OnlineService
import com.korelin.film4.MainActivity

class WatchLaterFragmentViewModel : ViewModel() {

    private val _watchLaterListLiveData = MutableLiveData<List<Film>>()
    val watchLaterListLiveData: LiveData<List<Film>> = _watchLaterListLiveData

    private var interactor = App.instance.interactor

    private val watchLaterList = mutableListOf<Film>()

    init {
        loadWatchLater()
    }

    fun loadWatchLater() {

        _watchLaterListLiveData.postValue(watchLaterList)
    }

    fun addToWatchLater(film: Film) {
        if (!watchLaterList.contains(film)) {
            watchLaterList.add(film)
            loadWatchLater()
        }
    }

    fun removeFromWatchLater(film: Film) {
        watchLaterList.remove(film)
        loadWatchLater()
    }
}