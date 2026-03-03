package com.korelin.film4.domain

import com.korelin.film4.data.MainRepository
import com.korelin.film4.data.PreferenceProvider
import com.korelin.film4.data.TmdbApi
import com.korelin.film4.data.entity.Film
import com.korelin.film4.utils.Result
import com.korelin.film4.utils.toFilmList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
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

    override fun getFilmsFromDB(): Flow<List<Film>> = repository.getAllFromDB()

    override suspend fun getFilmByTitle(title: String): Film? = repository.getFilmByTitle(title)

    override suspend fun clearCache() = repository.clearAllFromDB()

    override suspend fun deleteFilm(film: Film) = repository.deleteFilm(film)

    override suspend fun updateFilm(film: Film) = repository.updateFilm(film)

    override suspend fun getFilmsByRating(minRating: Double): List<Film> = repository.getFilmsByRating(minRating)

    override suspend fun getFavoriteFilms(): List<Film> = repository.getFavoriteFilms()

    override suspend fun updateFavoriteStatus(title: String, isFavorite: Boolean) =
        repository.updateFavoriteStatus(title, isFavorite)

    override suspend fun saveFilmsToCache(films: List<Film>) = repository.putToDb(films)

    override suspend fun getFilmsFromApi(page: Int): Result<List<Film>> {
        return withContext(Dispatchers.IO) {
            try {
                val category = preferenceProvider.getDefaultCategory()
                val response = tmdbApi.getFilms(category, apiKey, language, page).execute()

                if (response.isSuccessful) {
                    val films = response.body()?.tmdbFilms?.toFilmList() ?: emptyList()
                    saveFilmsToCache(films)
                    Result.Success(films)
                } else {
                    Result.Error("Ошибка сервера: ${response.code()}")
                }
            } catch (e: Exception) {
                Result.Error("Ошибка соединения: ${e.message}", e)
            }
        }
    }

    override suspend fun getFilmsByCategoryFromApi(category: String, page: Int): Result<List<Film>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = tmdbApi.getFilmsByCategory(category, apiKey, language, page).execute()

                if (response.isSuccessful) {
                    val films = response.body()?.tmdbFilms?.toFilmList() ?: emptyList()
                    saveFilmsToCache(films)
                    Result.Success(films)
                } else {
                    Result.Error("Ошибка сервера: ${response.code()}")
                }
            } catch (e: Exception) {
                Result.Error("Ошибка соединения: ${e.message}", e)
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