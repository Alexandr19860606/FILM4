package com.korelin.film4.domain

import com.korelin.film4.data.MainRepository
import com.korelin.film4.data.PreferenceProvider
import com.korelin.film4.data.TmdbApi
import com.korelin.film4.data.entity.Film
import com.korelin.film4.utils.mapToFilmList
import com.korelin.film4.utils.toFilmList
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers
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

    override fun getFilmsFromDB(): Flowable<List<Film>> = repository.getAllFromDB()

    override fun getFilmByTitle(title: String): Single<Film> = repository.getFilmByTitle(title)

    override fun clearCache(): Completable = repository.clearAllFromDB()

    override fun deleteFilm(film: Film): Completable = repository.deleteFilm(film)

    override fun updateFilm(film: Film): Completable = repository.updateFilm(film)

    override fun getFilmsByRating(minRating: Double): Single<List<Film>> = repository.getFilmsByRating(minRating)

    override fun getFavoriteFilms(): Single<List<Film>> = repository.getFavoriteFilms()

    override fun updateFavoriteStatus(title: String, isFavorite: Boolean): Completable =
        repository.updateFavoriteStatus(title, isFavorite)

    override fun saveFilmsToCache(films: List<Film>): Completable = repository.putToDb(films)

    override fun getFilmsFromApi(page: Int): Single<List<Film>> {
        val category = preferenceProvider.getDefaultCategory()
        return tmdbApi.getFilms(category, apiKey, language, page)
            .mapToFilmList()
            .flatMap { films ->
                saveFilmsToCache(films).andThen(Single.just(films))
            }
            .subscribeOn(Schedulers.io())
    }

    override fun getFilmsByCategoryFromApi(category: String, page: Int): Single<List<Film>> {
        return tmdbApi.getFilmsByCategory(category, apiKey, language, page)
            .mapToFilmList()
            .flatMap { films ->
                saveFilmsToCache(films).andThen(Single.just(films))
            }
            .subscribeOn(Schedulers.io())
    }

    override fun searchFilms(query: String, page: Int): Observable<List<Film>> {
        if (query.length < 3) {
            return Observable.just(emptyList())
        }

        return tmdbApi.searchFilms(apiKey, language, query, page)
            .map { response ->
                response.tmdbFilms.toFilmList()  // Используем toFilmList() для List<TmdbFilm>
            }
            .subscribeOn(Schedulers.io())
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