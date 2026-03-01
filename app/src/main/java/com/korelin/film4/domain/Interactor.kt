package com.korelin.film4.domain

import com.korelin.film4.data.TmdbResultsDto
import com.korelin.film4.utils.Converter

interface Interactor {
    fun getFilmsFromApi(page: Int, callback: ApiCallback)
    fun getFilmsByCategoryFromApi(category: String, page: Int, callback: ApiCallback)
    fun saveDefaultCategoryToPreferences(category: String)
    fun getDefaultCategoryFromPreferences(): String

    interface ApiCallback {
        fun onSuccess(films: List<Film>)
        fun onFailure()
    }
}