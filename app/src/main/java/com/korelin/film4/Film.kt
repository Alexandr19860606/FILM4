package com.korelin.film4

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Film(
    val title: String,
    val poster: Int,
    val description: String,
    val rating: Float = 0f,  // Новое поле
    var isInFavorites: Boolean = false
) : Parcelable