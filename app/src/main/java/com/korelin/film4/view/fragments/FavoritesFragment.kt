package com.korelin.film4.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.korelin.film4.databinding.FragmentFavoritesBinding
import com.korelin.film4.data.entity.Film
import com.korelin.film4.view.adapters.FilmListRecyclerAdapter
import com.korelin.film4.viewmodel.FavoritesFragmentViewModel

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private val viewModel by lazy {
        ViewModelProvider(this).get(FavoritesFragmentViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                Toast.makeText(requireContext(), film.title, Toast.LENGTH_SHORT).show()
            }
        })

        // Используем ID из вашего layout
        binding.favoritesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.favoritesRecycler.adapter = filmsAdapter
    }

    private fun setupObservers() {
        // Наблюдаем за списком избранных фильмов
        viewModel.favoriteFilmsLiveData.observe(viewLifecycleOwner) { films ->
            filmsAdapter.addItems(films)
        }

        // Наблюдаем за состоянием загрузки - используем pullToRefresh как индикатор
        viewModel.isLoadingLiveData.observe(viewLifecycleOwner) { _ ->
            // Если у вас есть SwipeRefreshLayout, используем его
            // binding.pullToRefresh.isRefreshing = isLoading
        }

        // Наблюдаем за ошибками
        viewModel.errorLiveData.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}