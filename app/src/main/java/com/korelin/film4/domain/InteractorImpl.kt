package com.korelin.film4.domain

import com.korelin.film4.data.MainRepository
import com.korelin.film4.data.PreferenceProvider
import com.korelin.film4.data.entity.Film
import com.korelin.film4.remote.di.RemoteProvider
import com.korelin.film4.utils.Converter
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.kotlin.addTo
import io.reactivex.rxjava3.schedulers.Schedulers
import io.reactivex.rxjava3.subjects.PublishSubject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InteractorImpl @Inject constructor(
    private val repository: MainRepository,
    private val remoteProvider: RemoteProvider,
    private val preferenceProvider: PreferenceProvider
) : Interactor {

    private val disposables = CompositeDisposable()
    private val progressBarState = PublishSubject.create<Boolean>()

    companion object {
        private const val API_KEY = "42af71405fa531ac64c3beefe3a615a4"
        private const val LANGUAGE = "ru-RU"
    }

    override fun getFilmsFromApi(page: Int): Single<List<Film>> {
        return Single.create { emitter ->
            progressBarState.onNext(true)

            remoteProvider.provideRemote()
                .getFilms(getDefaultCategoryFromPreferences(), API_KEY, LANGUAGE, page)
                .subscribeOn(Schedulers.io())
                .map { response ->
                    Converter.convertApiListToDTOList(response.tmdbFilms)
                }
                .subscribe(
                    { films ->
                        progressBarState.onNext(false)
                        repository.putToDb(films)
                            .subscribeOn(Schedulers.io())
                            .subscribe(
                                { emitter.onSuccess(films) },
                                { error -> emitter.onError(error) }
                            ).addTo(disposables)
                    },
                    { error ->
                        progressBarState.onNext(false)
                        emitter.onError(error)
                    }
                ).addTo(disposables)
        }
    }

    override fun getFilmsByCategoryFromApi(category: String, page: Int): Single<List<Film>> {
        return Single.create { emitter ->
            progressBarState.onNext(true)

            remoteProvider.provideRemote()
                .getFilms(category, API_KEY, LANGUAGE, page)
                .subscribeOn(Schedulers.io())
                .map { response ->
                    Converter.convertApiListToDTOList(response.tmdbFilms)
                }
                .subscribe(
                    { films ->
                        progressBarState.onNext(false)
                        repository.putToDb(films)
                            .subscribeOn(Schedulers.io())
                            .subscribe(
                                { emitter.onSuccess(films) },
                                { error -> emitter.onError(error) }
                            ).addTo(disposables)
                    },
                    { error ->
                        progressBarState.onNext(false)
                        emitter.onError(error)
                    }
                ).addTo(disposables)
        }
    }

    override fun searchFilms(query: String, page: Int): Observable<List<Film>> {
        return remoteProvider.provideRemote()
            .searchFilms(API_KEY, LANGUAGE, query, page)
            .subscribeOn(Schedulers.io())
            .map { response ->

                Converter.convertApiListToDTOList(response.tmdbFilms)
            }
            .observeOn(AndroidSchedulers.mainThread())
    }

    override fun getFilmsFromDB(): Flowable<List<Film>> = repository.getAllFromDB()

    override fun getFilmByTitle(title: String): Single<Film> = repository.getFilmByTitle(title)

    override fun clearCache(): Completable = repository.clearAllFromDB()

    override fun deleteFilm(film: Film): Completable = repository.deleteFilm(film)

    override fun updateFilm(film: Film): Completable = repository.updateFilm(film)

    override fun getFilmsByRating(minRating: Double): Single<List<Film>> = repository.getFilmsByRating(minRating)

    override fun getFavoriteFilms(): Single<List<Film>> = repository.getFavoriteFilms()

    override fun updateFavoriteStatus(title: String, isFavorite: Boolean): Completable =
        repository.updateFavoriteStatus(title, isFavorite)

    override fun saveFilmsToCache(films: List<Film>): Completable = repository.putToDb(films)

    override fun saveDefaultCategoryToPreferences(category: String) {
        preferenceProvider.saveDefaultCategory(category)
    }

    override fun getDefaultCategoryFromPreferences(): String {
        return preferenceProvider.getDefaultCategory()
    }

    override fun shouldRefreshCache(): Boolean {
        return preferenceProvider.shouldRefreshCache()
    }

    override fun saveLastUpdateTime(time: Long) {
        preferenceProvider.saveLastUpdateTime(time)
    }
}