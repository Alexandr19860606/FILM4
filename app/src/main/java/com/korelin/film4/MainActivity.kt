package com.korelin.film4

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    // Переменные для управления темой
    private var currentTheme = "auto"
    private lateinit var toolbar: MaterialToolbar
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var contentCard: MaterialCardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация view
        toolbar = findViewById(R.id.topAppBar)
        bottomNavigation = findViewById(R.id.bottom_navigation)

        // Находим content_card (если есть) или создаем безопасно
        val contentCardView = findViewById<MaterialCardView?>(R.id.content_card)
        if (contentCardView != null) {
            contentCard = contentCardView
        }

        // Проверка и настройка темы
        checkAndSetupTheme()

        // Инициализация всех компонентов
        initToolbar()
        initBottomNavigation()

        // Инициализируем contentCard только если он есть
        if (::contentCard.isInitialized) {
            initContentCard()
        }

       setupPosterClicks()

        // Показать информацию о текущей теме
        showThemeInfo()
    }

    private fun checkAndSetupTheme() {
        val currentNightMode = resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK

        when (currentNightMode) {
            Configuration.UI_MODE_NIGHT_NO -> {
                currentTheme = "light"
                Log.d("THEME", "Light theme detected")
            }
            Configuration.UI_MODE_NIGHT_YES -> {
                currentTheme = "dark"
                Log.d("THEME", "Dark theme detected")
            }
            else -> {
                currentTheme = "auto"
                Log.d("THEME", "Auto theme mode")
            }
        }
    }

    private fun initToolbar() {
        // Установка заголовка
        toolbar.title = "Movie Finder"

        // Обработка клика по иконке навигации (меню слева)
        toolbar.setNavigationOnClickListener {
            showToast("Открыть меню навигации")
            showNavigationDrawer()
        }

        // Обработка кликов по элементам меню в Toolbar
        toolbar.setOnMenuItemClickListener { menuItem ->
            handleToolbarMenuClick(menuItem)
        }
    }

    private fun showNavigationDrawer() {
        Snackbar.make(
            toolbar,
            "Navigation Drawer будет реализован позже",
            Snackbar.LENGTH_SHORT
        ).setAction("OK") {}.show()
    }

    private fun handleToolbarMenuClick(menuItem: MenuItem): Boolean {
        return when (menuItem.itemId) {
            R.id.action_search -> {
                showSearchScreen()
                true
            }
            R.id.action_settings -> {
                showSettingsScreen()
                true
            }
            R.id.action_help -> {
                showHelpDialog()
                true
            }
            R.id.action_about -> {
                showAboutDialog()
                true
            }
            R.id.action_theme_light -> {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_NO)
                true
            }
            R.id.action_theme_dark -> {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_YES)
                true
            }
            R.id.action_theme_auto -> {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                true
            }
            else -> false
        }
    }

    private fun initBottomNavigation() {
        bottomNavigation.setOnNavigationItemSelectedListener { menuItem ->
            handleBottomNavClick(menuItem)
        }

        // Обработка повторного нажатия на уже выбранный элемент
        bottomNavigation.setOnNavigationItemReselectedListener { menuItem ->
            handleBottomNavReselected(menuItem)
        }

        // Установим выбранный элемент (по умолчанию Главная)
        bottomNavigation.selectedItemId = R.id.nav_home
    }

    private fun handleBottomNavClick(menuItem: MenuItem): Boolean {
        return when (menuItem.itemId) {
            R.id.nav_home -> {
                showHomeScreen()
                true
            }
            R.id.nav_favorites -> {
                showFavoritesScreen()
                true
            }
            R.id.nav_search -> {
                showSearchScreen()
                true
            }
            R.id.nav_settings -> {
                showSettingsScreen()
                true
            }
            R.id.nav_profile -> {
                showProfileScreen()
                true
            }
            else -> false
        }
    }

    private fun handleBottomNavReselected(menuItem: MenuItem) {
        when (menuItem.itemId) {
            R.id.nav_home -> {
                scrollToTop()
            }
            R.id.nav_favorites -> {
                refreshFavorites()
            }
        }
    }

    private fun initContentCard() {
        // Анимация при касании карточки
        contentCard.setOnClickListener {
            contentCard.animate()
                .scaleX(0.98f)
                .scaleY(0.98f)
                .setDuration(100)
                .withEndAction {
                    contentCard.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()
                }
                .start()

            showToast("Карточка контента нажата")
        }

        // Длинное нажатие на карточку
        contentCard.setOnLongClickListener {
            showCardOptions()
            true
        }
    }

    private fun setupPosterClicks() {
        // Находим постеры с проверкой на null
        val imageView1 = findViewById<ImageView?>(R.id.imageView1)
        val imageView2 = findViewById<ImageView?>(R.id.imageView2)
        val imageView3 = findViewById<ImageView?>(R.id.imageView3)
        val imageView4 = findViewById<ImageView?>(R.id.imageView4)

        val posters = listOfNotNull(imageView1, imageView2, imageView3, imageView4)

        // Назначение обработчиков для каждого постера
        posters.forEachIndexed { index, poster ->
            poster.setOnClickListener {
                showMovieDetails(index + 1)
            }

            poster.setOnLongClickListener {
                showPosterOptions(index + 1)
                true
            }
        }
    }

    private fun showHomeScreen() {
        updateContent("Главная", "Популярные фильмы этой недели")
        showToast("Возвращаемся на главную")
    }

    private fun showFavoritesScreen() {
        updateContent("Избранное", "Ваши любимые фильмы")
        showToast("Показываем избранное")
    }

    private fun showSearchScreen() {
        updateContent("Поиск", "Найдите фильмы по названию, жанру или году")
        showToast("Открываем поиск фильмов")
    }

    private fun showSettingsScreen() {
        updateContent("Настройки", "Настройте приложение под себя")
        showToast("Открываем настройки")
    }

    private fun showProfileScreen() {
        updateContent("Профиль", "Ваш аккаунт и история просмотров")
        showToast("Открываем профиль")
    }

    private fun showMovieDetails(movieNumber: Int) {
        val movieTitles = listOf(
            "Интерстеллар",
            "Начало",
            "Матрица",
            "Побег из Шоушенка"
        )

        Snackbar.make(
            toolbar,
            "Открываем детали фильма: ${movieTitles.getOrNull(movieNumber - 1) ?: "Фильм $movieNumber"}",
            Snackbar.LENGTH_LONG
        ).setAction("Подробнее") {
            showToast("Переход к деталям фильма")
        }.show()
    }

    private fun showPosterOptions(movieNumber: Int) {
        showToast("Опции для постера фильма $movieNumber")
    }

    private fun showCardOptions() {
        showToast("Опции карточки контента")
    }

    private fun scrollToTop() {
        showToast("Прокрутка к началу")
    }

    private fun refreshFavorites() {
        showToast("Обновление избранного...")
    }

    private fun showHelpDialog() {
        showToast("Открываем помощь")
    }

    private fun showAboutDialog() {
        showToast("Информация о приложении")
    }

    private fun setAppTheme(themeMode: Int) {
        AppCompatDelegate.setDefaultNightMode(themeMode)

        // Сохраняем выбор пользователя
        when (themeMode) {
            AppCompatDelegate.MODE_NIGHT_NO -> {
                currentTheme = "light"
                showToast("Установлена светлая тема")
            }
            AppCompatDelegate.MODE_NIGHT_YES -> {
                currentTheme = "dark"
                showToast("Установлена темная тема")
            }
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> {
                currentTheme = "auto"
                showToast("Тема следует системным настройкам")
            }
        }

        // Пересоздать активити для применения темы
        recreate()
    }

    private fun updateContent(section: String, description: String) {
        Log.d("CONTENT", "Switching to section: $section")
    }

    private fun showThemeInfo() {
        val themeName = when (currentTheme) {
            "light" -> "Светлая"
            "dark" -> "Темная"
            else -> "Авто"
        }

        Snackbar.make(
            toolbar,
            "Текущая тема: $themeName",
            Snackbar.LENGTH_SHORT
        ).show()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onBackPressed() {
        if (bottomNavigation.selectedItemId != R.id.nav_home) {
            bottomNavigation.selectedItemId = R.id.nav_home
            showHomeScreen()
        } else {
            super.onBackPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("LIFECYCLE", "MainActivity resumed")
    }

    override fun onPause() {
        super.onPause()
        Log.d("LIFECYCLE", "MainActivity paused")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("LIFECYCLE", "MainActivity destroyed")
    }
}