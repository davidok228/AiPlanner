package com.example.aiplanner.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    val api: AiApi = Retrofit.Builder()
        .baseUrl("https://openrouter.ai/api/v1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AiApi::class.java)
}