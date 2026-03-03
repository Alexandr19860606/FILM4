package com.korelin.film4.utils

import com.korelin.film4.data.TmdbFilm
import com.korelin.film4.data.TmdbResultsDto
import com.korelin.film4.data.entity.Film
import io.reactivex.rxjava3.core.Single

fun List<TmdbFilm>.toFilmList(): List<Film> {
    return this.map { tmdbFilm ->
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

// ⭐ Оператор для конвертации через RxJava
fun Single<TmdbResultsDto>.mapToFilmList(): Single<List<Film>> {
    return this.map { response ->
        response.tmdbFilms.toFilmList()
    }
}