package com.korelin.film4

import androidx.databinding.BindingAdapter
import com.korelin.film4.view.customviews.RatingDonutView

@BindingAdapter("progress")
fun setRatingProgress(view: RatingDonutView, rating: Float) {
    // Конвертируем Float в Int (8.5 -> 85)
    view.setProgress((rating * 10).toInt())
}