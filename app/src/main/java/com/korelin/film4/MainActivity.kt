package com.korelin.film4

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var topAppBar: com.google.android.material.appbar.MaterialToolbar
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var navView: NavigationView
    private lateinit var recyclerView: RecyclerView
    private lateinit var filmsAdapter: FilmListRecyclerAdapter

    // Верхние постеры (ImageView)
    private lateinit var imageView1: ImageView
    private lateinit var imageView2: ImageView
    private lateinit var imageView3: ImageView
    private lateinit var imageView4: ImageView

    // Здесь должны быть нижние постеры с анимацией, но в XML их нет
    // Поэтому временно убираем

    // База данных фильмов
    private val filmsDataBase = listOf(
        Film("Крепкий орешек", R.drawable.die_hard, "Полицейский Джон Макклейн приезжает в Лос-Анджелес на Рождество, чтобы помириться с женой. Но праздник превращается в кошмар, когда небоскреб захватывают террористы. Вооруженный только пистолетом и своей смекалкой, Макклейн начинает одинокую войну против преступников."),
        Film("Терминатор", R.drawable.terminator, "Киборг-убийца прибывает из будущего в 1984 год, чтобы уничтожить Сару Коннор, будущую мать лидера сопротивления. На защиту Сары встает Кайл Риз, солдат из того же будущего. Начинается смертельная гонка со временем."),
        Film("Рэмбо", R.drawable.rambo, "Ветеран войны во Вьетнаме Джон Рэмбо ведет уединенную жизнь, но когда его друга похищает коррумпированный шериф, Рэмбо вынужден применить свои боевые навыки. Один против целого города - у него нет шансов, но он не собирается сдаваться."),
        Film("Матрица", R.drawable.matrix, "Программист Томас Андерсон, известный в сети как хакер Нео, узнает правду: мир, в котором он живет - всего лишь виртуальная симуляция. Люди используют машины как источник энергии, а машины держат людей в плену иллюзий.")

    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация views
        drawerLayout = findViewById(R.id.drawer_layout)
        topAppBar = findViewById(R.id.topAppBar)
        bottomNavigation = findViewById(R.id.bottom_navigation)
        navView = findViewById(R.id.nav_view)
        recyclerView = findViewById(R.id.main_recycler)

        // Верхние постеры
        imageView1 = findViewById(R.id.imageView1)
        imageView2 = findViewById(R.id.imageView2)
        imageView3 = findViewById(R.id.imageView3)
        imageView4 = findViewById(R.id.imageView4)

        setSupportActionBar(topAppBar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()
        setupOldPosterClickListeners()
        setupBottomNavigation()
        setupNavigationDrawer()
    }

    private fun setupRecyclerView() {
        filmsAdapter = FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
            override fun click(film: Film) {
                val bundle = Bundle().apply {
                    putParcelable("film", film)
                }
                val intent = Intent(this@MainActivity, DetailsActivity::class.java)
                intent.putExtras(bundle)
                startActivity(intent)
            }
        })

        recyclerView.apply {
            adapter = filmsAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
            val decorator = TopSpacingItemDecoration(8)
            addItemDecoration(decorator)
        }

        filmsAdapter.addItems(filmsDataBase)
    }

    private fun setupOldPosterClickListeners() {
        val oldPosters = listOf(imageView1, imageView2, imageView3, imageView4)
        val oldMovieNames = listOf(
            getString(R.string.movie_1),
            getString(R.string.movie_2),
            getString(R.string.movie_3),
            getString(R.string.movie_4)
        )

        oldPosters.forEachIndexed { index, poster ->
            poster.setOnClickListener {
                Toast.makeText(this, oldMovieNames[index], Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    Toast.makeText(this, getString(R.string.toast_home), Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_favorites -> {
                    Toast.makeText(this, getString(R.string.toast_favorites), Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_search -> {
                    Toast.makeText(this, getString(R.string.toast_search), Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_settings -> {
                    Toast.makeText(this, getString(R.string.toast_settings), Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_profile -> {
                    Toast.makeText(this, getString(R.string.toast_profile), Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupNavigationDrawer() {
        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    Toast.makeText(this, getString(R.string.toast_home), Toast.LENGTH_SHORT).show()
                }
                R.id.nav_favorites -> {
                    Toast.makeText(this, getString(R.string.toast_favorites), Toast.LENGTH_SHORT).show()
                }
                R.id.nav_search -> {
                    Toast.makeText(this, getString(R.string.toast_search), Toast.LENGTH_SHORT).show()
                }
                R.id.nav_settings -> {
                    Toast.makeText(this, getString(R.string.toast_settings), Toast.LENGTH_SHORT).show()
                }
                R.id.nav_profile -> {
                    Toast.makeText(this, getString(R.string.toast_profile), Toast.LENGTH_SHORT).show()
                }

                else -> {
                    // Для любых других пунктов
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                drawerLayout.openDrawer(GravityCompat.START)
                Toast.makeText(this, getString(R.string.toast_menu), Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_search -> {
                Toast.makeText(this, getString(R.string.toast_search), Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_settings -> {
                Toast.makeText(this, getString(R.string.toast_settings), Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_help -> {
                Toast.makeText(this, getString(R.string.help), Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_about -> {
                Toast.makeText(this, getString(R.string.about), Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}