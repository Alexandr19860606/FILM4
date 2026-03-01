package com.korelin.film4.domain

import com.korelin.film4.data.*
import com.korelin.film4.data.entity.Film
import com.korelin.film4.utils.Converter
import kotlinx.coroutines.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

class InteractorImpl @Inject constructor(
    private val repo: MainRepository,
    private val retrofitService: TmdbApi,
    private val preferences: PreferenceProvider
) : Interactor {

    override suspend fun getFilmsFromApi(page: Int, callback: Interactor.ApiCallback) {
        val category = getDefaultCategoryFromPreferences()

        // Проверяем, нужно ли обновить кэш
        if (shouldRefreshCache()) {
            // Очищаем старый кэш
            clearCache()

            // Делаем запрос к API
            retrofitService.getFilms(category, ApiKey.KEY, "ru-RU", page).enqueue(object : Callback<TmdbResultsDto> {
                override fun onResponse(call: Call<TmdbResultsDto>, response: Response<TmdbResultsDto>) {
                    CoroutineScope(Dispatchers.IO).launch {
                        if (response.isSuccessful) {
                            val films = Converter.convertApiListToDtoList(response.body()?.tmdbFilms)
                            // Сохраняем в кэш
                            saveFilmsToCache(films)
                            // Обновляем время последней загрузки
                            preferences.saveLastUpdateTime(System.currentTimeMillis())
                            withContext(Dispatchers.Main) {
                                callback.onSuccess(films)
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                callback.onFailure()
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<TmdbResultsDto>, t: Throwable) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val cachedFilms = getFilmsFromDB()
                        withContext(Dispatchers.Main) {
                            if (cachedFilms.isNotEmpty()) {
                                callback.onSuccess(cachedFilms)
                            } else {
                                callback.onFailure()
                            }
                        }
                    }
                }
            })
        } else {
            // Кэш еще свежий - используем его
            CoroutineScope(Dispatchers.IO).launch {
                val cachedFilms = getFilmsFromDB()
                withContext(Dispatchers.Main) {
                    if (cachedFilms.isNotEmpty()) {
                        callback.onSuccess(cachedFilms)
                    } else {
                        // Если кэш пуст, делаем запрос
                        refreshCacheAndLoad(category, page, callback)
                    }
                }
            }
        }
    }

    private fun refreshCacheAndLoad(category: String, page: Int, callback: Interactor.ApiCallback) {
        retrofitService.getFilms(category, ApiKey.KEY, "ru-RU", page).enqueue(object : Callback<TmdbResultsDto> {
            override fun onResponse(call: Call<TmdbResultsDto>, response: Response<TmdbResultsDto>) {
                CoroutineScope(Dispatchers.IO).launch {
                    if (response.isSuccessful) {
                        val films = Converter.convertApiListToDtoList(response.body()?.tmdbFilms)
                        saveFilmsToCache(films)
                        preferences.saveLastUpdateTime(System.currentTimeMillis())
                        withContext(Dispatchers.Main) {
                            callback.onSuccess(films)
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            callback.onFailure()
                        }
                    }
                }
            }

            override fun onFailure(call: Call<TmdbResultsDto>, t: Throwable) {
                CoroutineScope(Dispatchers.IO).launch {
                    val cachedFilms = getFilmsFromDB()
                    withContext(Dispatchers.Main) {
                        if (cachedFilms.isNotEmpty()) {
                            callback.onSuccess(cachedFilms)
                        } else {
                            callback.onFailure()
                        }
                    }
                }
            }
        })
    }

    override suspend fun getFilmsByCategoryFromApi(category: String, page: Int, callback: Interactor.ApiCallback) {
        // Аналогичная логика с проверкой времени
        if (shouldRefreshCache()) {
            clearCache()
        }

        retrofitService.getFilmsByCategory(category, ApiKey.KEY, "ru-RU", page).enqueue(object : Callback<TmdbResultsDto> {
            override fun onResponse(call: Call<TmdbResultsDto>, response: Response<TmdbResultsDto>) {
                CoroutineScope(Dispatchers.IO).launch {
                    if (response.isSuccessful) {
                        val films = Converter.convertApiListToDtoList(response.body()?.tmdbFilms)
                        saveFilmsToCache(films)
                        preferences.saveLastUpdateTime(System.currentTimeMillis())
                        withContext(Dispatchers.Main) {
                            callback.onSuccess(films)
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            callback.onFailure()
                        }
                    }
                }
            }

            override fun onFailure(call: Call<TmdbResultsDto>, t: Throwable) {
                CoroutineScope(Dispatchers.IO).launch {
                    val cachedFilms = getFilmsFromDB()
                    withContext(Dispatchers.Main) {
                        if (cachedFilms.isNotEmpty()) {
                            callback.onSuccess(cachedFilms)
                        } else {
                            callback.onFailure()
                        }
                    }
                }
            }
        })
    }

    override suspend fun getFilmsFromDB(): List<Film> = repo.getAllFromDB()

    override suspend fun getFilmByTitle(title: String): Film? = repo.getFilmByTitle(title)

    override suspend fun clearCache() {
        repo.clearAllFromDB()
    }

    override suspend fun deleteFilm(film: Film) {
        repo.deleteFilm(film)
    }

    override suspend fun updateFilm(film: Film) {
        repo.updateFilm(film)
    }

    override suspend fun getFilmsByRating(minRating: Double): List<Film> = repo.getFilmsByRating(minRating)

    override suspend fun saveFilmsToCache(films: List<Film>) {
        repo.putToDb(films)
    }

    override fun saveDefaultCategoryToPreferences(category: String) {
        preferences.saveDefaultCategory(category)
    }

    override fun getDefaultCategoryFromPreferences(): String = preferences.getDefaultCategory()

    override fun shouldRefreshCache(): Boolean = preferences.shouldRefreshCache()

    override fun saveLastUpdateTime(time: Long) {
        preferences.saveLastUpdateTime(time)
    }

    override suspend fun getFavoriteFilms(): List<Film> = repo.getFavoriteFilms()

    override suspend fun updateFavoriteStatus(title: String, isFavorite: Boolean) {
        repo.updateFavoriteStatus(title, isFavorite)
    }
}