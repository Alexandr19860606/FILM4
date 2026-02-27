package com.korelin.film4.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.korelin.film4.MainActivity
import com.korelin.film4.R
import com.korelin.film4.databinding.FragmentSelectionsBinding
import com.korelin.film4.domain.Film
import com.korelin.film4.domain.OnlineService  // ИСПРАВЛЕНО: добавлен domain
import com.korelin.film4.utils.AnimationHelper
import com.korelin.film4.view.adapters.FilmListRecyclerAdapter
import com.korelin.film4.view.adapters.ServicesAdapter
import com.korelin.film4.viewmodel.SelectionsFragmentViewModel

class SelectionsFragment : Fragment() {

    private var _binding: FragmentSelectionsBinding? = null
    private val binding get() = _binding!!

    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private lateinit var servicesAdapter: ServicesAdapter

    private var selectionsList = listOf<Film>()
        set(value) {
            if (field == value) return
            field = value
            filmsAdapter.addItems(field)
            updateEmptyState()
        }

    private val viewModel by lazy {
        ViewModelProvider(this).get(SelectionsFragmentViewModel::class.java)
    }

    // ИСПРАВЛЕНО: используем OnlineService из domain
    private val servicesList = listOf(
        OnlineService("Kion", R.drawable.ic_kion, "https://kion.ru", "Смотреть на Kion"),
        OnlineService("Okko", R.drawable.ic_okko, "https://okko.tv", "Смотреть на Okko"),
        OnlineService("Кинопоиск", R.drawable.ic_kinopoisk, "https://kinopoisk.ru", "Смотреть на Кинопоиске"),
        OnlineService("IVI", R.drawable.ic_ivi, "https://ivi.ru", "Смотреть на IVI")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSelectionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupServicesRecycler()

        // Подписываемся на изменения LiveData для популярных подборок
        viewModel.popularSelectionsLiveData.observe(viewLifecycleOwner, Observer { films ->
            selectionsList = films
        })

        AnimationHelper.performFragmentCircularRevealAnimation(binding.root, requireActivity(), 4)
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                (requireActivity() as MainActivity).launchDetailsFragment(film)
            }
        })

        binding.selectionsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.selectionsRecycler.adapter = filmsAdapter
    }

    private fun setupServicesRecycler() {
        servicesAdapter = ServicesAdapter(servicesList)
        binding.servicesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.servicesRecycler.adapter = servicesAdapter
    }

    private fun updateEmptyState() {
        if (selectionsList.isEmpty()) {
            binding.emptyText.visibility = View.VISIBLE
            binding.selectionsRecycler.visibility = View.GONE
        } else {
            binding.emptyText.visibility = View.GONE
            binding.selectionsRecycler.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}