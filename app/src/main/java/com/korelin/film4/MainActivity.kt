package com.korelin.film4

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.korelin.film4.databinding.ActivityMainBinding
import com.korelin.film4.data.entity.Film
import com.korelin.film4.view.fragments.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()
        setupBackPressedDispatcher()

        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .add(R.id.fragment_placeholder, HomeFragment(), "home")
                .commit()
        }
    }

    private fun changeFragment(fragment: Fragment, tag: String) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_placeholder, fragment, tag)
            .addToBackStack(tag)
            .commit()
    }

    fun openSearchFragment() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_placeholder, SearchFragment())
            .addToBackStack("search")
            .commit()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation?.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.home -> {
                    changeFragment(HomeFragment(), "home")
                    true
                }
                R.id.favorites -> {
                    changeFragment(FavoritesFragment(), "favorites")
                    true
                }
                R.id.watch_later -> {
                    changeFragment(WatchLaterFragment(), "watch_later")
                    true
                }
                R.id.selections -> {
                    changeFragment(SelectionsFragment(), "selections")
                    true
                }
                R.id.settings -> {
                    changeFragment(SettingsFragment(), "settings")
                    true
                }
                else -> false
            }
        }
    }

    private fun setupBackPressedDispatcher() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 1) {
                    supportFragmentManager.popBackStack()
                } else {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Выход")
                        .setMessage("Вы действительно хотите выйти из приложения?")
                        .setPositiveButton("Да") { _, _ ->
                            finish()
                        }
                        .setNegativeButton("Нет", null)
                        .show()
                }
            }
        })
    }

    fun launchDetailsFragment(film: Film) {
        val bundle = Bundle().apply {
            putParcelable("film", film)
        }
        val fragment = DetailsFragment().apply {
            arguments = bundle
        }

        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_placeholder, fragment, "details")
            .addToBackStack("details")
            .commit()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_search -> {
                openSearchFragment()  // Вызываем метод открытия поиска
                true
            }
            R.id.action_settings -> {
                changeFragment(SettingsFragment(), "settings")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}