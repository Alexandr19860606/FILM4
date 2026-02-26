package com.korelin.film4

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SelectionsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var servicesRecycler: RecyclerView
    private lateinit var emptyTextView: TextView
    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private lateinit var servicesAdapter: ServicesAdapter

    // Временные данные для подборок
    private val selectionsDataBase = listOf(
        Film("Крепкий орешек", R.drawable.die_hard, "Полицейский Джон Макклейн приезжает в Лос-Анджелес на Рождество, чтобы помириться с женой. Но праздник превращается в кошмар, когда небоскреб захватывают террористы."),
        Film("Терминатор", R.drawable.terminator, "Киборг-убийца прибывает из будущего в 1984 год, чтобы уничтожить Сару Коннор, будущую мать лидера сопротивления."),
        Film("Рэмбо", R.drawable.rambo, "Ветеран войны во Вьетнаме Джон Рэмбо ведет уединенную жизнь, но когда его друга похищает коррумпированный шериф, Рэмбо вынужден применить свои боевые навыки."),
        Film("Матрица", R.drawable.matrix, "Программист Томас Андерсон, известный в сети как хакер Нео, узнает правду: мир, в котором он живет - всего лишь виртуальная симуляция.")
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
        return inflater.inflate(R.layout.fragment_selections, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.selections_recycler)
        servicesRecycler = view.findViewById(R.id.services_recycler)
        emptyTextView = view.findViewById(R.id.empty_text)

        setupRecyclerView()
        setupServicesRecycler()

        // Запускаем анимацию (позиция 4 для подборок)
        AnimationHelper.performFragmentCircularRevealAnimation(view, requireActivity(), 4)
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                (requireActivity() as MainActivity).launchDetailsFragment(film)
            }
        })

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = filmsAdapter

        if (selectionsDataBase.isEmpty()) {
            emptyTextView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyTextView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            filmsAdapter.addItems(selectionsDataBase)
        }
    }

    private fun setupServicesRecycler() {
        servicesAdapter = ServicesAdapter(servicesList)
        servicesRecycler.layoutManager = LinearLayoutManager(requireContext())
        servicesRecycler.adapter = servicesAdapter
    }
}