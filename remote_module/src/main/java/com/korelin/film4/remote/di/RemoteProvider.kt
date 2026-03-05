package com.korelin.film4.remote.di

import com.korelin.film4.remote.api.TmdbApi

interface RemoteProvider {
    fun provideRemote(): TmdbApi
}