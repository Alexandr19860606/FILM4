package com.korelin.film4.domain

import com.korelin.film4.data.entity.Film
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single

interface Interactor {
    fun getFilmsFromApi(page: Int): Single<List<Film>>
    fun getFilmsByCategoryFromApi(category: String, page: Int): Single<List<Film>>

    // НОВЫЙ МЕТОД ДЛЯ ПОИСКА
    fun searchFilms(query: String, page: Int): Observable<List<Film>>

    fun getFilmsFromDB(): Flowable<List<Film>>

    fun getFilmByTitle(title: String): Single<Film>
    fun clearCache(): Completable
    fun deleteFilm(film: Film): Completable
    fun updateFilm(film: Film): Completable
    fun getFilmsByRating(minRating: Double): Single<List<Film>>
    fun saveFilmsToCache(films: List<Film>): Completable

    fun getFavoriteFilms(): Single<List<Film>>
    fun updateFavoriteStatus(title: String, isFavorite: Boolean): Completable

    fun saveDefaultCategoryToPreferences(category: String)
    fun getDefaultCategoryFromPreferences(): String
    fun shouldRefreshCache(): Boolean
    fun saveLastUpdateTime(time: Long)
}