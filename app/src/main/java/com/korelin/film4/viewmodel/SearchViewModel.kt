package com.korelin.film4.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.korelin.film4.data.entity.Film
import com.korelin.film4.domain.Interactor
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.kotlin.addTo
import io.reactivex.rxjava3.subjects.PublishSubject
import javax.inject.Inject

class SearchViewModel @Inject constructor(
    private val interactor: Interactor
) : ViewModel() {

    private val disposables = CompositeDisposable()

    val searchQueryObservable: PublishSubject<String> = PublishSubject.create()

    private val _searchResults = MutableLiveData<List<Film>>()
    val searchResults: LiveData<List<Film>> = _searchResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var currentPage = 1
    private var totalPages = 1
    private var currentQuery = ""
    private val allResults = mutableListOf<Film>()

    init {
        searchQueryObservable
            .subscribe { query ->
                currentQuery = query
                currentPage = 1
                allResults.clear()
                search(query, 1)
            }
            .addTo(disposables)
    }

    fun search(query: String, page: Int) {
        if (query.length < 3) {
            _searchResults.postValue(emptyList())
            return
        }

        _isLoading.postValue(true)

        interactor.searchFilms(query, page)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { films ->
                    if (page == 1) {
                        allResults.clear()
                        allResults.addAll(films)
                    } else {
                        allResults.addAll(films)
                    }

                    _searchResults.postValue(allResults.toList())
                    _isLoading.postValue(false)

                    totalPages = if (films.isEmpty()) 1 else page + 1
                },
                { error ->
                    _error.postValue(error.message)
                    _isLoading.postValue(false)
                }
            )
            .addTo(disposables)  // И здесь
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !(_isLoading.value ?: true)) {
            currentPage++
            search(currentQuery, currentPage)
        }
    }

    fun hasNextPage(): Boolean {
        return currentPage < totalPages
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
    }
}