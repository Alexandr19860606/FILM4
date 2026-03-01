package com.korelin.film4.domain

import com.korelin.film4.data.*
import com.korelin.film4.utils.Converter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

class InteractorImpl @Inject constructor(
    private val repo: MainRepository,
    private val retrofitService: TmdbApi,
    private val preferences: PreferenceProvider
) : Interactor {

    override fun getFilmsFromApi(page: Int, callback: Interactor.ApiCallback) {
        val category = getDefaultCategoryFromPreferences()
        retrofitService.getFilms(category, ApiKey.KEY, "ru-RU", page).enqueue(object : Callback<TmdbResultsDto> {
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

    override fun getFilmsByCategoryFromApi(category: String, page: Int, callback: Interactor.ApiCallback) {
        retrofitService.getFilmsByCategory(category, ApiKey.KEY, "ru-RU", page).enqueue(object : Callback<TmdbResultsDto> {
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

    override fun saveDefaultCategoryToPreferences(category: String) {
        preferences.saveDefaultCategory(category)
    }

    override fun getDefaultCategoryFromPreferences(): String = preferences.getDefaultCategory()
}