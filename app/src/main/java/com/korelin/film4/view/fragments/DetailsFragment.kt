package com.korelin.film4.view.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.korelin.film4.MainActivity
import com.korelin.film4.R
import com.korelin.film4.remote.entity.ApiConstants
import com.korelin.film4.databinding.FragmentDetailsBinding
import com.korelin.film4.data.entity.Film
import com.korelin.film4.viewmodel.DetailsFragmentViewModel
import javax.inject.Inject

class DetailsFragment : Fragment() {

    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var viewModel: DetailsFragmentViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (requireActivity().application as com.korelin.film4.App).dagger.inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as MainActivity).setSupportActionBar(binding.detailsToolbar)
        (requireActivity() as MainActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        (requireActivity() as MainActivity).supportActionBar?.title = ""

        val film = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("film", Film::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("film") as? Film
        }

        film?.let {
            viewModel.loadFilm(it)
            displayFilm(it)
        }

        viewModel.currentFilmLiveData.observe(viewLifecycleOwner) { updatedFilm ->
            updatedFilm?.let { displayFilm(it) }
        }

        setupClickListeners()
    }

    private fun displayFilm(film: Film) {
        binding.toolbarLayout.title = film.title
        binding.detailsDescription.text = film.description

        Glide.with(this)
            .load(com.korelin.film4.remote.entity.ApiConstants.IMAGES_URL + "w780" + film.poster)
            .centerCrop()
            .into(binding.detailsPoster)

        updateFavoriteIcon(film.isInFavorites)
    }

    private fun setupClickListeners() {
        binding.detailsFabShare.setOnClickListener {
            val shareText = viewModel.shareFilm()
            val intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(intent, "Поделиться фильмом"))
        }

        binding.detailsFabFavorites.setOnClickListener {
            viewModel.toggleFavorite()
            viewModel.currentFilmLiveData.value?.let { film ->
                updateFavoriteIcon(film.isInFavorites)
                val message = if (film.isInFavorites)
                    "Добавлено в избранное"
                else
                    "Удалено из избранного"
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }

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