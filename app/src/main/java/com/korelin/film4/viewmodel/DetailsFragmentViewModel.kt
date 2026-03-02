package com.korelin.film4.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korelin.film4.App
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.net.URL
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class DetailsFragmentViewModel : ViewModel() {

    @Inject
    lateinit var interactor: Interactor

    private val _currentFilmLiveData = MutableLiveData<Film>()
    val currentFilmLiveData: LiveData<Film> = _currentFilmLiveData

    private val _isLoadingLiveData = MutableLiveData<Boolean>()
    val isLoadingLiveData: LiveData<Boolean> = _isLoadingLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private val _downloadSuccessLiveData = MutableLiveData<Boolean>()
    val downloadSuccessLiveData: LiveData<Boolean> = _downloadSuccessLiveData

    init {
        App.instance.dagger.injectDetailsViewModel(this)
    }

    fun loadFilm(film: Film) {
        _currentFilmLiveData.postValue(film)
    }

    fun toggleFavorite() {
        _currentFilmLiveData.value?.let { film ->
            film.isInFavorites = !film.isInFavorites
            _currentFilmLiveData.postValue(film)
        }
    }

    fun shareFilm(): String {
        return _currentFilmLiveData.value?.let { film ->
            "Посмотрите фильм: ${film.title}\n\nРейтинг: ${film.rating}\n\n${film.description}"
        } ?: "Нет информации о фильме"
    }

    /**
     * Загружает постер фильма из сети с использованием корутин
     * @param imageUrl полный URL постера
     * @return Bitmap загруженного изображения или null в случае ошибки
     */
    suspend fun loadWallpaper(imageUrl: String): Bitmap? {
        return suspendCancellableCoroutine { continuation ->
            try {
                // Показываем индикатор загрузки
                _isLoadingLiveData.postValue(true)

                // Выполняем загрузку в фоновом потоке
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        val url = URL(imageUrl)
                        val connection = url.openConnection()
                        connection.connect()

                        val inputStream = connection.getInputStream()
                        val bitmap = BitmapFactory.decodeStream(inputStream)
                        inputStream.close()

                        if (bitmap != null) {
                            // Возвращаем результат в основную корутину
                            withContext(Dispatchers.Main) {
                                _isLoadingLiveData.postValue(false)
                                _downloadSuccessLiveData.postValue(true)
                                continuation.resume(bitmap)
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                _isLoadingLiveData.postValue(false)
                                _errorLiveData.postValue("Не удалось загрузить изображение")
                                continuation.resumeWithException(Exception("Failed to decode bitmap"))
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            _isLoadingLiveData.postValue(false)
                            _errorLiveData.postValue("Ошибка загрузки: ${e.message}")
                            continuation.resumeWithException(e)
                        }
                    }
                }
            } catch (e: Exception) {
                _isLoadingLiveData.postValue(false)
                _errorLiveData.postValue("Ошибка: ${e.message}")
                continuation.resumeWithException(e)
            }
        }
    }

    /**
     * Альтернативный упрощенный метод с использованием viewModelScope
     */
    fun downloadPoster(imageUrl: String, onResult: (Bitmap?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoadingLiveData.postValue(true)

                val url = URL(imageUrl)
                val connection = url.openConnection()
                connection.connect()

                val inputStream = connection.getInputStream()
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()

                withContext(Dispatchers.Main) {
                    _isLoadingLiveData.postValue(false)
                    if (bitmap != null) {
                        _downloadSuccessLiveData.postValue(true)
                        onResult(bitmap)
                    } else {
                        _errorLiveData.postValue("Не удалось загрузить изображение")
                        onResult(null)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _isLoadingLiveData.postValue(false)
                    _errorLiveData.postValue("Ошибка загрузки: ${e.message}")
                    onResult(null)
                }
            }
        }
    }

    fun resetDownloadState() {
        _downloadSuccessLiveData.postValue(false)
        _errorLiveData.postValue(null)
    }
}