package com.korelin.film4.data

import com.korelin.film4.data.dao.FilmDao
import com.korelin.film4.data.entity.Film
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers

class MainRepository(private val filmDao: FilmDao) {

    fun putToDb(films: List<Film>): Completable {
        return filmDao.insertAll(films)
            .subscribeOn(Schedulers.io())
    }

    fun putToDb(film: Film): Completable {
        return filmDao.insert(film)
            .subscribeOn(Schedulers.io())
    }

    fun getAllFromDB(): Flowable<List<Film>> = filmDao.getCachedFilms()

    fun getFilmByTitle(title: String): Single<Film> {
        return filmDao.getFilmByTitle(title)
            .subscribeOn(Schedulers.io())
    }

    fun clearAllFromDB(): Completable {
        return filmDao.clearAll()
            .subscribeOn(Schedulers.io())
    }

    fun deleteFilm(film: Film): Completable {
        return filmDao.delete(film)
            .subscribeOn(Schedulers.io())
    }

    fun updateFilm(film: Film): Completable {
        return filmDao.update(film)
            .subscribeOn(Schedulers.io())
    }

    fun getFilmsByRating(minRating: Double): Single<List<Film>> {
        return filmDao.getFilmsByRating(minRating)
            .subscribeOn(Schedulers.io())
    }

    fun getFavoriteFilms(): Single<List<Film>> {
        return filmDao.getFavoriteFilms()
            .subscribeOn(Schedulers.io())
    }

    fun updateFavoriteStatus(title: String, isFavorite: Boolean): Completable {
        return filmDao.updateFavoriteStatus(title, isFavorite)
            .subscribeOn(Schedulers.io())
    }
}