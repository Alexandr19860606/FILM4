package com.korelin.film4.domain

import androidx.lifecycle.LiveData
import com.korelin.film4.data.MainRepository
import com.korelin.film4.data.PreferenceProvider
import com.korelin.film4.data.TmdbApi
import com.korelin.film4.data.TmdbFilm
import com.korelin.film4.data.entity.Film
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InteractorImpl @Inject constructor(
    private val repository: MainRepository,
    private val tmdbApi: TmdbApi,
    private val preferenceProvider: PreferenceProvider
) : Interactor {

    private val apiKey = "42af71405fa531ac64c3beefe3a615a4"
    private val language = "ru-RU"

    override fun getFilmsFromDB(): LiveData<List<Film>> = repository.getAllFromDB()

    override suspend fun getFilmByTitle(title: String): Film? = repository.getFilmByTitle(title)

    override suspend fun clearCache() = repository.clearAllFromDB()

    override suspend fun deleteFilm(film: Film) = repository.deleteFilm(film)

    override suspend fun updateFilm(film: Film) = repository.updateFilm(film)

    override suspend fun getFilmsByRating(minRating: Double): List<Film> = repository.getFilmsByRating(minRating)

    override suspend fun getFavoriteFilms(): List<Film> = repository.getFavoriteFilms()

    override suspend fun updateFavoriteStatus(title: String, isFavorite: Boolean) =
        repository.updateFavoriteStatus(title, isFavorite)

    override suspend fun saveFilmsToCache(films: List<Film>) = repository.putToDb(films)

    private fun convertToFilms(tmdbFilms: List<TmdbFilm>): List<Film> {
        return tmdbFilms.map { tmdbFilm ->
            Film(
                id = tmdbFilm.id,
                title = tmdbFilm.title,
                poster = tmdbFilm.posterPath,
                description = tmdbFilm.overview,
                rating = tmdbFilm.voteAverage,
                isInFavorites = false
            )
        }
    }

    override suspend fun getFilmsFromApi(page: Int, callback: Interactor.ApiCallback) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val category = preferenceProvider.getDefaultCategory()
                val response = tmdbApi.getFilms(category, apiKey, language, page).execute()

                if (response.isSuccessful) {
                    val tmdbFilms = response.body()?.tmdbFilms ?: emptyList()
                    val films = convertToFilms(tmdbFilms)
                    saveFilmsToCache(films)
                    withContext(Dispatchers.Main) {
                        callback.onSuccess()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        callback.onFailure()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback.onFailure()
                }
            }
        }
    }

    override suspend fun getFilmsByCategoryFromApi(category: String, page: Int, callback: Interactor.ApiCallback) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = tmdbApi.getFilmsByCategory(category, apiKey, language, page).execute()

                if (response.isSuccessful) {
                    val tmdbFilms = response.body()?.tmdbFilms ?: emptyList()
                    val films = convertToFilms(tmdbFilms)
                    saveFilmsToCache(films)
                    withContext(Dispatchers.Main) {
                        callback.onSuccess()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        callback.onFailure()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback.onFailure()
                }
            }
        }
    }

    override fun saveDefaultCategoryToPreferences(category: String) {
        preferenceProvider.saveDefaultCategory(category)
    }

    override fun getDefaultCategoryFromPreferences(): String {
        return preferenceProvider.getDefaultCategory()
    }

    override fun shouldRefreshCache(): Boolean {
        return preferenceProvider.shouldRefreshCache()
    }

    override fun saveLastUpdateTime(time: Long) {
        preferenceProvider.saveLastUpdateTime(time)
    }
}