package com.korelin.film4.view.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.korelin.film4.MainActivity
import com.korelin.film4.databinding.FragmentHomeScrollBinding
import com.korelin.film4.data.entity.Film  // ИСПРАВЛЕННЫЙ ИМПОРТ
import com.korelin.film4.utils.AnimationHelper
import com.korelin.film4.view.adapters.FilmListRecyclerAdapter
import com.korelin.film4.viewmodel.HomeFragmentViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeScrollBinding? = null
    private val binding get() = _binding!!

    private lateinit var filmsAdapter: FilmListRecyclerAdapter

    private var filmsList = listOf<Film>()
        set(value) {
            if (field == value) return
            field = value
            filmsAdapter.addItems(field)
        }

    private val viewModel by lazy {
        ViewModelProvider(this).get(HomeFragmentViewModel::class.java)
    }

    // Слушатель изменений в SharedPreferences
    private val sharedPreferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
        if (key == "default_category") {
            // Категория изменилась - обновляем список фильмов
            viewModel.refresh()
            val newCategory = sharedPreferences.getString(key, "popular")
            Toast.makeText(requireContext(), "Категория изменена на: $newCategory", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeScrollBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchView()
        setupPullToRefresh()
        setupScrollListener()

        viewModel.filmsListLiveData.observe(viewLifecycleOwner, Observer { films ->
            filmsList = films
        })

        // Исправлено: используем _ для неиспользуемого параметра
        viewModel.isLoadingLiveData.observe(viewLifecycleOwner, Observer { _ ->
            // Можно показать прогресс-бар, если нужно
        })

        viewModel.errorLiveData.observe(viewLifecycleOwner, Observer { error ->
            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
        })

        // Первая загрузка
        viewModel.loadFilms()

        AnimationHelper.performFragmentCircularRevealAnimation(binding.root, requireActivity(), 1)
    }

    override fun onResume() {
        super.onResume()
        // Используем requireContext() напрямую для получения SharedPreferences
        requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE)
            .registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener)
    }

    override fun onPause() {
        super.onPause()
        // Отменяем регистрацию слушателя
        requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE)
            .unregisterOnSharedPreferenceChangeListener(sharedPreferenceChangeListener)
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                (requireActivity() as MainActivity).launchDetailsFragment(film)
            }
        })

        binding.mainRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.mainRecycler.adapter = filmsAdapter
    }

    private fun setupSearchView() {
        binding.searchView.isIconified = false
        binding.searchView.queryHint = "Введите название фильма..."

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { performSearch(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    filmsAdapter.addItems(filmsList)
                    return true
                }
                performSearch(newText)
                return true
            }
        })
    }

    private fun setupPullToRefresh() {
        binding.pullToRefresh.setOnRefreshListener {
            // Обновляем список
            viewModel.refresh()
            // Убираем крутящееся колечко
            binding.pullToRefresh.isRefreshing = false
        }
    }

    private fun setupScrollListener() {
        binding.mainRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()

                viewModel.isLoadingLiveData.value?.let { isLoading ->
                    if (!isLoading && lastVisibleItem >= totalItemCount - 2) {
                        viewModel.loadNextPage()
                    }
                }
            }
        })
    }

    private fun performSearch(query: String) {
        val result = filmsList.filter { film ->
            film.title.contains(query, ignoreCase = true)
        }
        filmsAdapter.addItems(result)
        if (result.isEmpty()) {
            Toast.makeText(requireContext(), "Ничего не найдено", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}