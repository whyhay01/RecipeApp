package com.example.recipeapp.data.api

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object NetworkManager {
    private const val BASE_URL =
        "https://hf-android-app.s3-eu-west-1.amazonaws.com/android-test/recipes.json"

    private val okHttpClient = OkHttpClient.Builder().addInterceptor(
        HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
    ).connectTimeout(60, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS).callTimeout(60, TimeUnit.SECONDS)
        .build()

    private val provideJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun getRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(provideJson.asConverterFactory("application/json".toMediaType()))
            .client(okHttpClient)
            .build()
    }

    val getService: ApiService = getRetrofit().create(ApiService::class.java)
}

