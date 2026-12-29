package com.example.aiplanner.model

data class Task(
    val title: String,
    val date: String?,
    val time: String?, // Начало
    val type: TaskType
)
