package com.korelin.film4

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.korelin.film4.databinding.FragmentSelectionsBinding

class SelectionsFragment : Fragment() {

    private var _binding: FragmentSelectionsBinding? = null
    private val binding get() = _binding!!

    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private lateinit var servicesAdapter: ServicesAdapter

    private val selectionsDataBase = listOf(
        Film("Крепкий орешек", R.drawable.die_hard, "Полицейский Джон Макклейн...", 8.5f),
        Film("Терминатор", R.drawable.terminator, "Киборг-убийца...", 7.8f),
        Film("Рэмбо", R.drawable.rambo, "Ветеран войны...", 6.9f),
        Film("Матрица", R.drawable.matrix, "Программист...", 9.2f)
    )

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

        if (selectionsDataBase.isEmpty()) {
            binding.emptyText.visibility = View.VISIBLE
            binding.selectionsRecycler.visibility = View.GONE
        } else {
            binding.emptyText.visibility = View.GONE
            binding.selectionsRecycler.visibility = View.VISIBLE
            filmsAdapter.addItems(selectionsDataBase)
        }
    }

    private fun setupServicesRecycler() {
        servicesAdapter = ServicesAdapter(servicesList)
        binding.servicesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.servicesRecycler.adapter = servicesAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}