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
    private lateinit var favoriteFab: FloatingActionButton

    private var currentFilm: Film? = null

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
        shareFab = view.findViewById(R.id.details_fab_share)
        favoriteFab = view.findViewById(R.id.details_fab_favorites)

        // Настраиваем тулбар
        (requireActivity() as MainActivity).setSupportActionBar(toolbar)
        (requireActivity() as MainActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        (requireActivity() as MainActivity).supportActionBar?.title = ""

        // Получаем фильм из аргументов
        currentFilm = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("film", Film::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("film") as? Film
        }

        currentFilm?.let { film ->
            collapsingToolbar.title = film.title
            posterImage.setImageResource(film.poster)
            descriptionText.text = film.description

            // Устанавливаем правильную иконку для избранного
            updateFavoriteIcon(film.isInFavorites)
        }

        // Обработка кнопки "Поделиться"
        shareFab.setOnClickListener {
            currentFilm?.let { film ->
                val intent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT,
                        "Check out this film: ${film.title} \n\n ${film.description}")
                    type = "text/plain"
                }
                startActivity(Intent.createChooser(intent, "Share To:"))
            }
        }

        // Обработка кнопки "Избранное"
        favoriteFab.setOnClickListener {
            currentFilm?.let { film ->
                film.isInFavorites = !film.isInFavorites
                updateFavoriteIcon(film.isInFavorites)

                // Показываем уведомление
                val message = if (film.isInFavorites)
                    "Добавлено в избранное"
                else
                    "Удалено из избранного"
                android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        // Обработка навигации
        toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun updateFavoriteIcon(isInFavorites: Boolean) {
        if (isInFavorites) {
            favoriteFab.setImageResource(R.drawable.ic_baseline_favorite_24)
        } else {
            favoriteFab.setImageResource(R.drawable.ic_baseline_favorite_border_24)
        }
    }
}