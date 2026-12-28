package com.example.aiplanner.model

data class Task(
    val title: String,
    val date: String?,
    val time: String?, // Продолжительность или начало? Если начало его нельзя запихнуть в date?
    val type: TaskType
)
