package com.korelin.film4.data.dao

import androidx.room.*
import com.korelin.film4.data.entity.Film

@Dao
interface FilmDao {

    @Query("SELECT * FROM cached_films")
    suspend fun getCachedFilms(): List<Film>

    @Query("SELECT * FROM cached_films WHERE title = :title")
    suspend fun getFilmByTitle(title: String): Film?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<Film>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(film: Film)

    @Update
    suspend fun update(film: Film)

    @Delete
    suspend fun delete(film: Film)

    @Query("DELETE FROM cached_films")
    suspend fun clearAll()

    @Query("SELECT * FROM cached_films WHERE vote_average >= :minRating ORDER BY vote_average DESC")
    suspend fun getFilmsByRating(minRating: Double): List<Film>

    // ДОБАВЬТЕ ЭТИ МЕТОДЫ, ЕСЛИ ИХ НЕТ
    @Query("SELECT * FROM cached_films WHERE is_in_favorites = 1")
    suspend fun getFavoriteFilms(): List<Film>

    @Query("UPDATE cached_films SET is_in_favorites = :isFavorite WHERE title = :title")
    suspend fun updateFavoriteStatus(title: String, isFavorite: Boolean)
}