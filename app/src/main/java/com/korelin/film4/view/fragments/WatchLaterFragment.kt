package com.korelin.film4.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.korelin.film4.MainActivity
import com.korelin.film4.databinding.FragmentWatchLaterBinding
import com.korelin.film4.data.entity.Film
import com.korelin.film4.utils.AnimationHelper
import com.korelin.film4.view.adapters.FilmListRecyclerAdapter
import com.korelin.film4.viewmodel.WatchLaterFragmentViewModel

class WatchLaterFragment : Fragment() {

    private var _binding: FragmentWatchLaterBinding? = null
    private val binding get() = _binding!!

    private lateinit var filmsAdapter: FilmListRecyclerAdapter

    private var watchLaterList = listOf<Film>()
        set(value) {
            if (field == value) return
            field = value
            filmsAdapter.addItems(field)
            updateEmptyState()
        }

    private val viewModel by lazy {
        ViewModelProvider(this).get(WatchLaterFragmentViewModel::class.java)
    }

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

        viewModel.watchLaterListLiveData.observe(viewLifecycleOwner, Observer { films ->
            watchLaterList = films
        })

        viewModel.isLoadingLiveData.observe(viewLifecycleOwner, Observer { _ ->
            // Можно показать прогресс-бар
        })

        viewModel.errorLiveData.observe(viewLifecycleOwner, Observer { error ->
            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
        })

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
    }

    private fun updateEmptyState() {
        if (watchLaterList.isEmpty()) {
            binding.emptyText.visibility = View.VISIBLE
            binding.watchLaterRecycler.visibility = View.GONE
        } else {
            binding.emptyText.visibility = View.GONE
            binding.watchLaterRecycler.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}