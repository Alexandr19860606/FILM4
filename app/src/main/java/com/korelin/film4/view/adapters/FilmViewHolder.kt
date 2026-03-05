package com.korelin.film4.view.adapters

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.korelin.film4.remote.entity.ApiConstants
import com.korelin.film4.databinding.FilmItemBinding
import com.korelin.film4.data.entity.Film

class FilmViewHolder(private val binding: FilmItemBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(film: Film, adapter: FilmListRecyclerAdapter) {
        binding.title.text = film.title
        binding.description.text = film.description


        Glide.with(itemView.context)
            .load(com.korelin.film4.remote.entity.ApiConstants.IMAGES_URL + "w342" + film.poster)
            .centerCrop()
            .into(binding.poster)

        binding.ratingDonut.setProgress((film.rating * 10).toInt())

        binding.itemContainer.setOnClickListener {
            adapter.click(film)
        }
    }
}