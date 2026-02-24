package com.korelin.film4

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private lateinit var imageView1: ImageView
    private lateinit var imageView2: ImageView
    private lateinit var imageView3: ImageView
    private lateinit var imageView4: ImageView
    private lateinit var disclaimer: TextView

    private val filmsDataBase = listOf(
        Film("Крепкий орешек", R.drawable.die_hard, "Полицейский Джон Макклейн приезжает в Лос-Анджелес на Рождество...", true),
        Film("Терминатор", R.drawable.terminator, "Киборг-убийца прибывает из будущего в 1984 год...", false),
        Film("Рэмбо", R.drawable.rambo, "Ветеран войны во Вьетнаме Джон Рэмбо ведет уединенную жизнь...", true),
        Film("Матрица", R.drawable.matrix, "Программист Томас Андерсон, известный в сети как хакер Нео...", false)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.main_recycler)
        imageView1 = view.findViewById(R.id.imageView1)
        imageView2 = view.findViewById(R.id.imageView2)
        imageView3 = view.findViewById(R.id.imageView3)
        imageView4 = view.findViewById(R.id.imageView4)
        disclaimer = view.findViewById(R.id.disclaimer)

        setupRecyclerView()
        setupPosterClickListeners()
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                (requireActivity() as MainActivity).launchDetailsFragment(film)
            }
        })

        recyclerView.apply {
            adapter = filmsAdapter
            layoutManager = LinearLayoutManager(requireContext())
            addItemDecoration(TopSpacingItemDecoration(8))
        }

        filmsAdapter.addItems(filmsDataBase)
    }

    private fun setupPosterClickListeners() {
        val oldPosters = listOf(imageView1, imageView2, imageView3, imageView4)
        val oldMovieNames = listOf(
            "Постер 1",
            "Постер 2",
            "Постер 3",
            "Постер 4"
        )

        oldPosters.forEachIndexed { index, poster ->
            poster.setOnClickListener {
                Toast.makeText(requireContext(),
                    oldMovieNames[index],
                    Toast.LENGTH_SHORT).show()
            }
        }
    }
}