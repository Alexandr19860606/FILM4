package com.korelin.film4.domain

interface Interactor {
    fun getFilmsFromApi(page: Int, callback: ApiCallback)
    fun getFilmsByCategoryFromApi(category: String, page: Int, callback: ApiCallback)

    // Методы для работы с БД (кэшем)
    fun getFilmsFromDB(): List<Film>
    fun getFilmByTitle(title: String): Film?
    fun clearCache()
    fun deleteFilm(title: String): Int
    fun updateFilm(film: Film): Int
    fun getFilmsByRating(minRating: Double): List<Film>

    // Методы для работы с настройками
    fun saveDefaultCategoryToPreferences(category: String)
    fun getDefaultCategoryFromPreferences(): String

    interface ApiCallback {
        fun onSuccess(films: List<Film>)
        fun onFailure()
    }
}