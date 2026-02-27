package com.korelin.film4

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.korelin.film4.databinding.FilmItemBinding

class FilmViewHolder(private val binding: FilmItemBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(film: Film, clickListener: FilmListRecyclerAdapter.OnItemClickListener) {
        binding.film = film
        binding.clickListener = clickListener
        binding.executePendingBindings()

        Glide.with(itemView.context)
            .load(film.poster)
            .centerCrop()
            .into(binding.poster)
    }
}