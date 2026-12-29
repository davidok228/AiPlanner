package com.example.aiplanner.network

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @FormUrlEncoded
    @POST("api/v2/oauth")
    suspend fun getToken(
        @Header("Authorization") authorization: String,
        @Header("RgUID") requestId: String,
        @Field("scope") scope: String
    ): AuthResponse
}