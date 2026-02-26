package com.korelin.film4

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class FilmViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val title: TextView = itemView.findViewById(R.id.title)
    private val poster: ImageView = itemView.findViewById(R.id.poster)
    private val description: TextView = itemView.findViewById(R.id.description)
    private val ratingDonut: RatingDonutView = itemView.findViewById(R.id.rating_donut)
    private val container: View = itemView.findViewById(R.id.item_container)

    fun bind(film: Film, clickListener: FilmListRecyclerAdapter.OnItemClickListener) {
        title.text = film.title
        description.text = film.description

        Glide.with(itemView.context)
            .load(film.poster)
            .centerCrop()
            .into(poster)

        // Устанавливаем рейтинг (переводим Float в Int: 7.8 -> 78)
        ratingDonut.setProgress((film.rating * 10).toInt())

        container.setOnClickListener {
            clickListener.click(film)
        }
    }
}