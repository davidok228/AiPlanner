package com.example.aiplanner.network

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AiApi {

    @POST("chat/completions")
    suspend fun analyze(
        @Header("Authorization") authorization: String,
        @Body request: AiRequest
    ): AiResponse
}