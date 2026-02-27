package com.korelin.film4

import android.app.Application
import android.os.Build
import com.korelin.film4.data.ApiConstants
import com.korelin.film4.data.MainRepository
import com.korelin.film4.data.TmdbApi
import com.korelin.film4.domain.Interactor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class App : Application() {
    lateinit var repo: MainRepository
    lateinit var interactor: Interactor
    lateinit var retrofitService: TmdbApi

    override fun onCreate() {
        super.onCreate()
        instance = this


        val okHttpClient = OkHttpClient.Builder()

            .callTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            // Добавляем логгер
            .addInterceptor(HttpLoggingInterceptor().apply {
                if (BuildConfig.DEBUG) {
                    level = HttpLoggingInterceptor.Level.BODY
                }
            })
            .build()

        // Создаем Ретрофит
        val retrofit = Retrofit.Builder()
            // Указываем базовый URL из констант
            .baseUrl(ApiConstants.BASE_URL)
            // Добавляем конвертер
            .addConverterFactory(GsonConverterFactory.create())
            // Добавляем кастомный клиент
            .client(okHttpClient)
            .build()


        retrofitService = retrofit.create(TmdbApi::class.java)


        repo = MainRepository()


        interactor = Interactor(repo, retrofitService)
    }

    companion object {
        lateinit var instance: App
            private set
    }
}