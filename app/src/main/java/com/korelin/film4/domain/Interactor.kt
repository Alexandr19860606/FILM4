package com.korelin.film4.domain

import androidx.lifecycle.LiveData
import com.korelin.film4.data.entity.Film

interface Interactor {
    suspend fun getFilmsFromApi(page: Int, callback: ApiCallback)
    suspend fun getFilmsByCategoryFromApi(category: String, page: Int, callback: ApiCallback)

    fun getFilmsFromDB(): LiveData<List<Film>>

    suspend fun getFilmByTitle(title: String): Film?
    suspend fun clearCache()
    suspend fun deleteFilm(film: Film)
    suspend fun updateFilm(film: Film)
    suspend fun getFilmsByRating(minRating: Double): List<Film>
    suspend fun saveFilmsToCache(films: List<Film>)

    suspend fun getFavoriteFilms(): List<Film>
    suspend fun updateFavoriteStatus(title: String, isFavorite: Boolean)

    fun saveDefaultCategoryToPreferences(category: String)
    fun getDefaultCategoryFromPreferences(): String
    fun shouldRefreshCache(): Boolean
    fun saveLastUpdateTime(time: Long)

    interface ApiCallback {
        fun onSuccess()
        fun onFailure()
    }
}