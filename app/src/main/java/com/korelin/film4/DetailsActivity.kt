package com.korelin.film4

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DetailsActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var collapsingToolbar: CollapsingToolbarLayout
    private lateinit var posterImage: ImageView
    private lateinit var descriptionText: TextView
    private lateinit var shareFab: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_details)

        toolbar = findViewById(R.id.details_toolbar)
        collapsingToolbar = findViewById(R.id.toolbar_layout)
        posterImage = findViewById(R.id.details_poster)
        descriptionText = findViewById(R.id.details_description)
        shareFab = findViewById(R.id.details_fab)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Получаем фильм из Intent - ИСПРАВЛЕННЫЙ КОД
        val film = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("film", Film::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("film")
        }

        // Заполняем данными
        film?.let {
            collapsingToolbar.title = it.title
            posterImage.setImageResource(it.poster)
            descriptionText.text = it.description
        }

        // Обработка нажатия на FAB
        shareFab.setOnClickListener {
            // Создаем Intent для шаринга
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Посмотрите фильм: ${film?.title}")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Поделиться фильмом"))
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}