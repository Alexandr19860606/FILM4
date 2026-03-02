package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.App
import com.korelin.film4.domain.Interactor
import javax.inject.Inject

class SettingsFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

    private val _categoryPropertyLiveData = MutableLiveData<String>()
    val categoryPropertyLiveData: LiveData<String> = _categoryPropertyLiveData

    init {
        App.instance.dagger.injectSettingsViewModel(this)
        getCategoryProperty()
    }

    private fun getCategoryProperty() {
        _categoryPropertyLiveData.value = interactor.getDefaultCategoryFromPreferences()
    }

    fun putCategoryProperty(category: String) {
        interactor.saveDefaultCategoryToPreferences(category)
        getCategoryProperty() // Обновляем значение в LiveData
    }

    companion object {
        const val POPULAR_CATEGORY = "popular"
        const val TOP_RATED_CATEGORY = "top_rated"
        const val UPCOMING_CATEGORY = "upcoming"
        const val NOW_PLAYING_CATEGORY = "now_playing"
    }
}