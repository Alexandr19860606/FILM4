package com.korelin.film4.domain

import com.korelin.film4.data.entity.Film
import com.korelin.film4.utils.Result
import kotlinx.coroutines.flow.Flow

interface Interactor {
    suspend fun getFilmsFromApi(page: Int): Result<List<Film>>
    suspend fun getFilmsByCategoryFromApi(category: String, page: Int): Result<List<Film>>

    fun getFilmsFromDB(): Flow<List<Film>>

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
}