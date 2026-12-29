package com.example.aiplanner.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val client = OkHttpClient.Builder()
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: AiApi = Retrofit.Builder()
        .baseUrl("https://api.giga.chat/v1/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AiApi::class.java)

    val authApi: AuthApi = Retrofit.Builder()
        .baseUrl("https://ngw.devices.sberbank.ru:9443/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AuthApi::class.java)
}