package com.korelin.film4

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FilmViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val title: TextView = itemView.findViewById(R.id.title)
    private val poster: ImageView = itemView.findViewById(R.id.poster)
    private val description: TextView = itemView.findViewById(R.id.description)
    private val container: View = itemView.findViewById(R.id.item_container)

    fun bind(film: Film, clickListener: FilmListRecyclerAdapter.OnItemClickListener) {
        title.text = film.title
        poster.setImageResource(film.poster)
        description.text = film.description

        container.setOnClickListener {
            clickListener.click(film)
        }
    }
}