package com.korelin.film4.data.dao

import androidx.room.*
import com.korelin.film4.data.entity.Film
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single

@Dao
interface FilmDao {

    @Query("SELECT * FROM cached_films")
    fun getCachedFilms(): Flowable<List<Film>>

    @Query("SELECT * FROM cached_films WHERE title = :title")
    fun getFilmByTitle(title: String): Single<Film>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(list: List<Film>): Completable

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(film: Film): Completable

    @Update
    fun update(film: Film): Completable

    @Delete
    fun delete(film: Film): Completable

    @Query("DELETE FROM cached_films")
    fun clearAll(): Completable

    @Query("SELECT * FROM cached_films WHERE vote_average >= :minRating ORDER BY vote_average DESC")
    fun getFilmsByRating(minRating: Double): Single<List<Film>>

    @Query("SELECT * FROM cached_films WHERE is_in_favorites = 1")
    fun getFavoriteFilms(): Single<List<Film>>

    @Query("UPDATE cached_films SET is_in_favorites = :isFavorite WHERE title = :title")
    fun updateFavoriteStatus(title: String, isFavorite: Boolean): Completable
}