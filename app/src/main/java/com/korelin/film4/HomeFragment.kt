package com.korelin.film4

import android.os.Bundle
import android.transition.Slide
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private lateinit var rootView: ViewGroup

    // Флаг для отслеживания первого запуска
    private var isFirstStart = true

    // База данных фильмов
    private val filmsDataBase = listOf(
        Film(
            "Крепкий орешек",
            R.drawable.die_hard,
            "Полицейский Джон Макклейн приезжает в Лос-Анджелес на Рождество, чтобы помириться с женой. Но праздник превращается в кошмар, когда небоскреб захватывают террористы. Вооруженный только пистолетом и своей смекалкой, Макклейн начинает одинокую войну против преступников."
        ),
        Film(
            "Терминатор",
            R.drawable.terminator,
            "Киборг-убийца прибывает из будущего в 1984 год, чтобы уничтожить Сару Коннор, будущую мать лидера сопротивления. На защиту Сары встает Кайл Риз, солдат из того же будущего. Начинается смертельная гонка со временем."
        ),
        Film(
            "Рэмбо",
            R.drawable.rambo,
            "Ветеран войны во Вьетнаме Джон Рэмбо ведет уединенную жизнь, но когда его друга похищает коррумпированный шериф, Рэмбо вынужден применить свои боевые навыки. Один против целого города - у него нет шансов, но он не собирается сдаваться."
        ),
        Film(
            "Матрица",
            R.drawable.matrix,
            "Программист Томас Андерсон, известный в сети как хакер Нео, узнает правду: мир, в котором он живет - всего лишь виртуальная симуляция. Люди используют машины как источник энергии, а машины держат людей в плену иллюзий."
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home_scroll, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rootView = view.findViewById(R.id.home_fragment_root)

        // Создаем сцену
        val scene = android.transition.Scene.getSceneForLayout(
            rootView,
            R.layout.merge_home_screen_content,
            requireContext()
        )

        // При первом запуске используем кастомную анимацию
        if (isFirstStart) {
            enterWithCustomAnimation(scene)
            isFirstStart = false
        } else {
            // При последующих запусках используем стандартную анимацию
            android.transition.TransitionManager.go(scene)
        }

        // Инициализируем view после загрузки сцены
        initViews()
    }

    private fun enterWithCustomAnimation(scene: android.transition.Scene) {
        // Создаем анимацию выезда поля поиска сверху
        val searchSlide = Slide(Gravity.TOP).addTarget(R.id.search_view)

        // Создаем анимацию выезда RV снизу
        val recyclerSlide = Slide(Gravity.BOTTOM).addTarget(R.id.main_recycler)

        // Создаем TransitionSet, который объединит все анимации
        val customTransition = TransitionSet().apply {
            duration = 500
            addTransition(recyclerSlide)
            addTransition(searchSlide)
        }

        // Запускаем сцену с кастомной анимацией
        android.transition.TransitionManager.go(scene, customTransition)
    }

    private fun initViews() {
        recyclerView = rootView.findViewById(R.id.main_recycler)
        searchView = rootView.findViewById(R.id.search_view)

        setupRecyclerView()
        setupSearchView()
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                (requireActivity() as MainActivity).launchDetailsFragment(film)
            }
        })

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = filmsAdapter
        recyclerView.addItemDecoration(TopSpacingItemDecoration(8))

        filmsAdapter.addItems(filmsDataBase)
    }

    private fun setupSearchView() {
        searchView.isIconified = false
        searchView.queryHint = "Введите название фильма..."

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { performSearch(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    filmsAdapter.addItems(filmsDataBase)
                    return true
                }
                performSearch(newText)
                return true
            }
        })
    }

    private fun performSearch(query: String) {
        val result = filmsDataBase.filter { film ->
            film.title.contains(query, ignoreCase = true)
        }

        filmsAdapter.addItems(result)

        if (result.isEmpty()) {
            Toast.makeText(requireContext(), "Ничего не найдено", Toast.LENGTH_SHORT).show()
        }
    }
}