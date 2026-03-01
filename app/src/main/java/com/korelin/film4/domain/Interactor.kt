package com.korelin.film4.domain

import com.korelin.film4.data.TmdbApi

interface Interactor {
    fun getFilmsFromApi(page: Int, callback: ApiCallback)
    fun getNowPlayingFilmsFromApi(page: Int, callback: ApiCallback)

    interface ApiCallback {
        fun onSuccess(films: List<Film>)
        fun onFailure()
    }
}