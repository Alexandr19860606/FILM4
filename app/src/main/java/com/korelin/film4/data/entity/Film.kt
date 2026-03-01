package com.korelin.film4.data.entity

import android.os.Parcelable
import androidx.room.*
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(
    tableName = "cached_films",
    indices = [Index(value = ["title"], unique = true)]
)
data class Film(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "poster_path") val poster: String,
    @ColumnInfo(name = "overview") val description: String,
    @ColumnInfo(name = "vote_average") val rating: Double = 0.0,
    @ColumnInfo(name = "is_in_favorites") var isInFavorites: Boolean = false  // Теперь сохраняется в БД
) : Parcelable