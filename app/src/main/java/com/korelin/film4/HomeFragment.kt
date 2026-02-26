package com.korelin.film4

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var servicesRecycler: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private lateinit var servicesAdapter: ServicesAdapter

    // База данных фильмов с рейтингами
    private val filmsDataBase = listOf(
        Film(
            "Крепкий орешек",
            R.drawable.die_hard,
            "Полицейский Джон Макклейн приезжает в Лос-Анджелес на Рождество, чтобы помириться с женой. Но праздник превращается в кошмар, когда небоскреб захватывают террористы. Вооруженный только пистолетом и своей смекалкой, Макклейн начинает одинокую войну против преступников.",
            8.5f
        ),
        Film(
            "Терминатор",
            R.drawable.terminator,
            "Киборг-убийца прибывает из будущего в 1984 год, чтобы уничтожить Сару Коннор, будущую мать лидера сопротивления. На защиту Сары встает Кайл Риз, солдат из того же будущего. Начинается смертельная гонка со временем.",
            7.8f
        ),
        Film(
            "Рэмбо",
            R.drawable.rambo,
            "Ветеран войны во Вьетнаме Джон Рэмбо ведет уединенную жизнь, но когда его друга похищает коррумпированный шериф, Рэмбо вынужден применить свои боевые навыки. Один против целого города - у него нет шансов, но он не собирается сдаваться.",
            6.9f
        ),
        Film(
            "Матрица",
            R.drawable.matrix,
            "Программист Томас Андерсон, известный в сети как хакер Нео, узнает правду: мир, в котором он живет - всего лишь виртуальная симуляция. Люди используют машины как источник энергии, а машины держат людей в плену иллюзий.",
            9.2f
        )
    )

    // Список онлайн-кинотеатров
    private val servicesList = listOf(
        OnlineService("Kion", R.drawable.ic_kion, "https://kion.ru", "Смотреть на Kion"),
        OnlineService("Okko", R.drawable.ic_okko, "https://okko.tv", "Смотреть на Okko"),
        OnlineService("Кинопоиск", R.drawable.ic_kinopoisk, "https://kinopoisk.ru", "Смотреть на Кинопоиске"),
        OnlineService("IVI", R.drawable.ic_ivi, "https://ivi.ru", "Смотреть на IVI")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home_scroll, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.main_recycler)
        servicesRecycler = view.findViewById(R.id.services_recycler)
        searchView = view.findViewById(R.id.search_view)

        setupRecyclerView()
        setupServicesRecycler()
        setupSearchView()

        AnimationHelper.performFragmentCircularRevealAnimation(view, requireActivity(), 1)
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                (requireActivity() as MainActivity).launchDetailsFragment(film)
            }
        })

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = filmsAdapter

        filmsAdapter.addItems(filmsDataBase)
    }

    private fun setupServicesRecycler() {
        servicesAdapter = ServicesAdapter(servicesList)
        servicesRecycler.layoutManager = LinearLayoutManager(requireContext())
        servicesRecycler.adapter = servicesAdapter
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