package com.korelin.film4.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class PreferenceProvider(context: Context) {
    private val appContext = context.applicationContext
    private val preference: SharedPreferences = appContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    init {
        if (!preference.getBoolean(KEY_FIRST_LAUNCH, false)) {
            preference.edit {
                putString(KEY_DEFAULT_CATEGORY, DEFAULT_CATEGORY)
                putLong(KEY_LAST_UPDATE_TIME, 0L)
                putBoolean(KEY_FIRST_LAUNCH, true)
            }
        }
    }

    fun saveDefaultCategory(category: String) {
        preference.edit { putString(KEY_DEFAULT_CATEGORY, category) }
    }

    fun getDefaultCategory(): String {
        return preference.getString(KEY_DEFAULT_CATEGORY, DEFAULT_CATEGORY) ?: DEFAULT_CATEGORY
    }

    fun saveLastUpdateTime(time: Long) {
        preference.edit { putLong(KEY_LAST_UPDATE_TIME, time) }
    }

    fun getLastUpdateTime(): Long {
        return preference.getLong(KEY_LAST_UPDATE_TIME, 0L)
    }

    fun shouldRefreshCache(): Boolean {
        val lastUpdate = getLastUpdateTime()
        val currentTime = System.currentTimeMillis()
        val tenMinutesInMillis = 10 * 60 * 1000L
        return (currentTime - lastUpdate) > tenMinutesInMillis
    }

    companion object {
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_DEFAULT_CATEGORY = "default_category"
        private const val KEY_LAST_UPDATE_TIME = "last_update_time"
        private const val DEFAULT_CATEGORY = "popular"
    }
}