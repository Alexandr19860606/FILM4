package com.korelin.film4.utils

import com.korelin.film4.data.TmdbFilm
import com.korelin.film4.data.entity.Film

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