package com.korelin.film4.view.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.korelin.film4.MainActivity
import com.korelin.film4.R
import com.korelin.film4.data.ApiConstants
import com.korelin.film4.databinding.FragmentDetailsBinding
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import kotlinx.coroutines.launch
import javax.inject.Inject

class DetailsFragment : Fragment() {

    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    private var currentFilm: Film? = null

    @Inject
    lateinit var interactor: Interactor

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Внедрение зависимостей через Dagger
        (requireActivity().application as? com.korelin.film4.App)?.dagger?.injectDetailsFragment(this)

        // Настраиваем тулбар через MainActivity
        (requireActivity() as MainActivity).setSupportActionBar(binding.detailsToolbar)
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
            binding.toolbarLayout.title = film.title
            binding.detailsDescription.text = film.description

            // Загружаем изображение по URL
            Glide.with(this)
                .load(ApiConstants.IMAGES_URL + "w780" + film.poster)
                .centerCrop()
                .into(binding.detailsPoster)

            updateFavoriteIcon(film.isInFavorites)
        }

        // Обработка кнопки "Поделиться"
        binding.detailsFabShare.setOnClickListener {
            currentFilm?.let { film ->
                val intent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT,
                        "Посмотрите фильм: ${film.title}\n\nРейтинг: ${film.rating}\n\n${film.description}")
                    type = "text/plain"
                }
                startActivity(Intent.createChooser(intent, "Поделиться фильмом"))
            }
        }

        // Обработка кнопки "Избранное" с сохранением в БД
        binding.detailsFabFavorites.setOnClickListener {
            currentFilm?.let { film ->
                // Используем lifecycleScope для корутин
                lifecycleScope.launch {
                    film.isInFavorites = !film.isInFavorites
                    updateFavoriteIcon(film.isInFavorites)

                    // Сохраняем в БД через интерактор
                    try {
                        interactor.updateFavoriteStatus(film.title, film.isInFavorites)

                        val message = if (film.isInFavorites)
                            "Добавлено в избранное"
                        else
                            "Удалено из избранного"
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Ошибка сохранения", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Обработка кнопки "Назад" в тулбаре
        binding.detailsToolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun updateFavoriteIcon(isInFavorites: Boolean) {
        if (isInFavorites) {
            binding.detailsFabFavorites.setImageResource(R.drawable.ic_baseline_favorite_24)
        } else {
            binding.detailsFabFavorites.setImageResource(R.drawable.ic_baseline_favorite_border_24)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}