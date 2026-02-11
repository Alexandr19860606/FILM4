package com.korelin.film4

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var bottomNavigation: BottomNavigationView
    private var currentTheme = "auto"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.topAppBar)
        bottomNavigation = findViewById(R.id.bottom_navigation)

        checkCurrentTheme()
        setupToolbar()
        setupBottomNavigation()
        setupPosterClicks()
        setupContentCard()
        showThemeInfo()
        setupOnBackPressed()
    }

    private fun checkCurrentTheme() {
        val nightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        currentTheme = when (nightMode) {
            Configuration.UI_MODE_NIGHT_NO -> "light"
            Configuration.UI_MODE_NIGHT_YES -> "dark"
            else -> "auto"
        }
        Log.d("THEME", "Current theme: $currentTheme")
    }

    private fun setupToolbar() {
        toolbar.title = getString(R.string.page_title)

        toolbar.setNavigationOnClickListener {
            showToast(getString(R.string.toast_menu))
            Snackbar.make(toolbar, getString(R.string.navigation_menu_opened), Snackbar.LENGTH_SHORT).show()
        }

        toolbar.setOnMenuItemClickListener { menuItem ->
            handleToolbarMenuClick(menuItem)
        }
    }

    private fun handleToolbarMenuClick(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> {
                showSearchScreen()
                true
            }

            R.id.action_settings -> {
                showSettingsScreen()
                true
            }

            R.id.action_help -> {
                showToast("Help")
                true
            }

            R.id.action_about -> {
                showToast("Film4 v1.0")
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

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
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

        bottomNavigation.setOnItemReselectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    showToast("Already on home screen")
                }

                R.id.nav_favorites -> {
                    showToast("Refreshing favorites")
                }

                else -> {}
            }
        }

        bottomNavigation.selectedItemId = R.id.nav_home
    }

    private fun setupPosterClicks() {
        val posterIds = listOf(R.id.imageView1, R.id.imageView2, R.id.imageView3, R.id.imageView4)
        val movieTitles =
            listOf("Interstellar", "Inception", "The Matrix", "The Shawshank Redemption")

        posterIds.forEachIndexed { index, id ->
            val poster = findViewById<ImageView?>(id)
            poster?.setOnClickListener {
                Snackbar.make(toolbar, "Opening: ${movieTitles[index]}", Snackbar.LENGTH_LONG)
                    .setAction("Details") {
                        showToast("Movie details")
                    }
                    .show()
            }

            poster?.setOnLongClickListener {
                showToast("Add to favorites")
                true
            }
        }
    }

    private fun setupContentCard() {
        val contentCard = findViewById<MaterialCardView?>(R.id.content_card)
        contentCard?.setOnClickListener {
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
            showToast("Content card clicked")
        }
    }

    private fun showHomeScreen() {
        showToast(getString(R.string.toast_home))
    }

    private fun showFavoritesScreen() {
        showToast(getString(R.string.toast_favorites))
    }

    private fun showSearchScreen() {
        showToast(getString(R.string.toast_search))
    }

    private fun showSettingsScreen() {
        showToast(getString(R.string.toast_settings))
    }

    private fun showProfileScreen() {
        showToast(getString(R.string.toast_profile))
    }

    private fun setAppTheme(mode: Int) {
        AppCompatDelegate.setDefaultNightMode(mode)
        showToast("Theme changed")
        recreate()
    }

    private fun showThemeInfo() {
        val themeName = when (currentTheme) {
            "light" -> "Light"
            "dark" -> "Dark"
            else -> "Auto"
        }
        Snackbar.make(/* view = */ toolbar, /* text = */
            "Theme: $themeName", /* duration = */
            Snackbar.LENGTH_SHORT).show()
    }

    private fun showToast(message: String) {
        Toast.makeText(/* context = */ this, /* text = */ message, /* duration = */ Toast.LENGTH_SHORT).show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    private fun setupOnBackPressed() {
        val callback = object : OnBackPressedCallback(enabled = true) {
            override fun handleOnBackPressed() {
                if (bottomNavigation.selectedItemId != R.id.nav_home) {
                    bottomNavigation.selectedItemId = R.id.nav_home
                    showHomeScreen()
                } else {
                    finish()
                }
            }
        }
        onBackPressedDispatcher.addCallback(owner = this, onBackPressedCallback = callback)
    }
}