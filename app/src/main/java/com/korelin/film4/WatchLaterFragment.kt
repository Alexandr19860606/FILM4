package com.korelin.film4

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.korelin.film4.databinding.FragmentWatchLaterBinding

class WatchLaterFragment : Fragment() {

    private var _binding: FragmentWatchLaterBinding? = null
    private val binding get() = _binding!!

    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private lateinit var servicesAdapter: ServicesAdapter

    private val watchLaterDataBase = listOf(
        Film("Терминатор", R.drawable.terminator, "Киборг-убийца прибывает из будущего...", 7.8f),
        Film("Рэмбо", R.drawable.rambo, "Ветеран войны во Вьетнаме...", 6.9f)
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
        _binding = FragmentWatchLaterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupServicesRecycler()

        AnimationHelper.performFragmentCircularRevealAnimation(binding.root, requireActivity(), 3)
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                (requireActivity() as MainActivity).launchDetailsFragment(film)
            }
        })

        binding.watchLaterRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.watchLaterRecycler.adapter = filmsAdapter

        if (watchLaterDataBase.isEmpty()) {
            binding.emptyText.visibility = View.VISIBLE
            binding.watchLaterRecycler.visibility = View.GONE
        } else {
            binding.emptyText.visibility = View.GONE
            binding.watchLaterRecycler.visibility = View.VISIBLE
            filmsAdapter.addItems(watchLaterDataBase)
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