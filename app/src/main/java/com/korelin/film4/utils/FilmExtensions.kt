package com.korelin.film4.utils

import com.korelin.film4.remote.entity.TmdbFilm
import com.korelin.film4.remote.entity.TmdbResultsDto
import com.korelin.film4.data.entity.Film
import io.reactivex.rxjava3.core.Single

fun List<com.korelin.film4.remote.entity.TmdbFilm>.toFilmList(): List<Film> {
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
fun Single<com.korelin.film4.remote.entity.TmdbResultsDto>.mapToFilmList(): Single<List<Film>> {
    return this.map { response ->
        response.tmdbFilms.toFilmList()
    }
}