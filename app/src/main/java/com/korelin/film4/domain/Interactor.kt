package com.korelin.film4.domain

import com.korelin.film4.data.ApiKey
import com.korelin.film4.data.MainRepository
import com.korelin.film4.data.TmdbApi
import com.korelin.film4.data.TmdbResultsDto
import com.korelin.film4.utils.Converter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Interactor(private val repo: MainRepository, private val retrofitService: TmdbApi) {

    fun getFilmsFromApi(page: Int, callback: ApiCallback) {
        retrofitService.getFilms(ApiKey.KEY, "ru-RU", page).enqueue(object : Callback<TmdbResultsDto> {
            override fun onResponse(call: Call<TmdbResultsDto>, response: Response<TmdbResultsDto>) {
                if (response.isSuccessful) {
                    val films = Converter.convertApiListToDtoList(response.body()?.tmdbFilms)
                    callback.onSuccess(films)
                } else {
                    callback.onFailure()
                }
            }

            override fun onFailure(call: Call<TmdbResultsDto>, t: Throwable) {
                callback.onFailure()
            }
        })
    }

    fun getNowPlayingFilmsFromApi(page: Int, callback: ApiCallback) {
        retrofitService.getNowPlayingFilms(ApiKey.KEY, "ru-RU", page).enqueue(object : Callback<TmdbResultsDto> {
            override fun onResponse(call: Call<TmdbResultsDto>, response: Response<TmdbResultsDto>) {
                if (response.isSuccessful) {
                    val films = Converter.convertApiListToDtoList(response.body()?.tmdbFilms)
                    callback.onSuccess(films)
                } else {
                    callback.onFailure()
                }
            }

            override fun onFailure(call: Call<TmdbResultsDto>, t: Throwable) {
                callback.onFailure()
            }
        })
    }

    interface ApiCallback {
        fun onSuccess(films: List<Film>)
        fun onFailure()
    }
}