package com.korelin.film4.data

import com.korelin.film4.data.dao.FilmDao
import com.korelin.film4.data.entity.Film
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainRepository(private val filmDao: FilmDao) {

    suspend fun putToDb(films: List<Film>) {
        withContext(Dispatchers.IO) {
            filmDao.insertAll(films)
        }
    }

    suspend fun putToDb(film: Film) {
        withContext(Dispatchers.IO) {
            filmDao.insert(film)
        }
    }

    suspend fun getAllFromDB(): List<Film> {
        return withContext(Dispatchers.IO) {
            filmDao.getCachedFilms()
        }
    }

    suspend fun getFilmByTitle(title: String): Film? {
        return withContext(Dispatchers.IO) {
            filmDao.getFilmByTitle(title)
        }
    }

    suspend fun clearAllFromDB() {
        withContext(Dispatchers.IO) {
            filmDao.clearAll()
        }
    }

    suspend fun deleteFilm(film: Film) {
        withContext(Dispatchers.IO) {
            filmDao.delete(film)
        }
    }

    suspend fun updateFilm(film: Film) {
        withContext(Dispatchers.IO) {
            filmDao.update(film)
        }
    }

    suspend fun getFilmsByRating(minRating: Double): List<Film> {
        return withContext(Dispatchers.IO) {
            filmDao.getFilmsByRating(minRating)
        }
    }


    suspend fun getFavoriteFilms(): List<Film> {
        return withContext(Dispatchers.IO) {
            filmDao.getFavoriteFilms()
        }
    }

    suspend fun updateFavoriteStatus(title: String, isFavorite: Boolean) {
        withContext(Dispatchers.IO) {
            filmDao.updateFavoriteStatus(title, isFavorite)
        }
    }
}