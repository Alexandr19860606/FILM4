package com.korelin.film4

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DetailsFragment : Fragment() {

    private lateinit var toolbar: Toolbar
    private lateinit var collapsingToolbar: CollapsingToolbarLayout
    private lateinit var posterImage: ImageView
    private lateinit var descriptionText: TextView
    private lateinit var shareFab: FloatingActionButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        toolbar = view.findViewById(R.id.details_toolbar)
        collapsingToolbar = view.findViewById(R.id.toolbar_layout)
        posterImage = view.findViewById(R.id.details_poster)
        descriptionText = view.findViewById(R.id.details_description)
        shareFab = view.findViewById(R.id.details_fab)

        // Настройка тулбара
        (requireActivity() as MainActivity).setSupportActionBar(toolbar)
        (requireActivity() as MainActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Получаем фильм из аргументов
        val film = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("film", Film::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("film") as? Film
        }

        film?.let {
            collapsingToolbar.title = it.title
            posterImage.setImageResource(it.poster)
            descriptionText.text = it.description
        }

        shareFab.setOnClickListener {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Посмотрите фильм: ${film?.title}")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Поделиться фильмом"))
        }
    }
}