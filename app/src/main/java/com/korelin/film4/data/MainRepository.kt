package com.korelin.film4.data

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase  // ВАЖНО: этот импорт
import com.korelin.film4.domain.Film

class MainRepository(private val databaseHelper: DatabaseHelper) {

    // Инициализируем объект для взаимодействия с БД
    private val sqlDb = databaseHelper.writableDatabase

    fun putToDb(film: Film) {
        // Создаем объект, который будет хранить пары ключ-значение, для того
        // чтобы класть нужные данные в нужные столбцы
        val cv = ContentValues().apply {
            put(DatabaseHelper.COLUMN_TITLE, film.title)
            put(DatabaseHelper.COLUMN_POSTER, film.poster)
            put(DatabaseHelper.COLUMN_DESCRIPTION, film.description)
            put(DatabaseHelper.COLUMN_RATING, film.rating)
        }
        // Кладем фильм в БД (используем insertWithOnConflict для обработки конфликтов)
        sqlDb.insertWithOnConflict(
            DatabaseHelper.TABLE_NAME,
            null,
            cv,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getAllFromDB(): List<Film> {
        // Создаем курсор на основании запроса "Получить все из таблицы"
        val cursor = sqlDb.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_NAME}", null)
        // Сюда будем сохранять результат получения данных
        val result = mutableListOf<Film>()

        // Проверяем, есть ли хоть одна строка в ответе на запрос
        if (cursor.moveToFirst()) {
            // Итерируемся по таблице, пока есть записи, и создаем на основании объект Film
            do {
                val title = cursor.getString(1)  // COLUMN_TITLE (индекс 1, так как индекс 0 - это id)
                val poster = cursor.getString(2) // COLUMN_POSTER
                val description = cursor.getString(3) // COLUMN_DESCRIPTION
                val rating = cursor.getDouble(4) // COLUMN_RATING

                result.add(Film(title, poster, description, rating))
            } while (cursor.moveToNext())
        }
        cursor.close()
        // Возвращаем список фильмов
        return result
    }

    fun clearAllFromDB() {
        sqlDb.delete(DatabaseHelper.TABLE_NAME, null, null)
    }

    fun getFilmByTitle(title: String): Film? {
        val cursor = sqlDb.query(
            DatabaseHelper.TABLE_NAME,
            null,
            "${DatabaseHelper.COLUMN_TITLE} = ?",
            arrayOf(title),
            null,
            null,
            null
        )

        var film: Film? = null
        if (cursor.moveToFirst()) {
            val poster = cursor.getString(2)
            val description = cursor.getString(3)
            val rating = cursor.getDouble(4)
            film = Film(title, poster, description, rating)
        }
        cursor.close()
        return film
    }

    fun deleteFilm(title: String): Int {
        return sqlDb.delete(
            DatabaseHelper.TABLE_NAME,
            "${DatabaseHelper.COLUMN_TITLE} = ?",
            arrayOf(title)
        )
    }

    fun updateFilm(film: Film): Int {
        val cv = ContentValues().apply {
            put(DatabaseHelper.COLUMN_POSTER, film.poster)
            put(DatabaseHelper.COLUMN_DESCRIPTION, film.description)
            put(DatabaseHelper.COLUMN_RATING, film.rating)
        }

        return sqlDb.update(
            DatabaseHelper.TABLE_NAME,
            cv,
            "${DatabaseHelper.COLUMN_TITLE} = ?",
            arrayOf(film.title)
        )
    }

    fun getFilmsByRating(minRating: Double): List<Film> {
        val cursor = sqlDb.query(
            DatabaseHelper.TABLE_NAME,
            null,
            "${DatabaseHelper.COLUMN_RATING} >= ?",
            arrayOf(minRating.toString()),
            null,
            null,
            "${DatabaseHelper.COLUMN_RATING} DESC"
        )

        val result = mutableListOf<Film>()
        if (cursor.moveToFirst()) {
            do {
                val title = cursor.getString(1)
                val poster = cursor.getString(2)
                val description = cursor.getString(3)
                val rating = cursor.getDouble(4)
                result.add(Film(title, poster, description, rating))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return result
    }
}