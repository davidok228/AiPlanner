package com.example.aiplanner.network

data class AiRequest(
    val model: String,
    val messages: List<Message>
)
