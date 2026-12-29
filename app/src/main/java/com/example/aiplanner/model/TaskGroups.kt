package com.example.aiplanner.model

data class TaskGroups(
    val scheduled: List<Task>,
    val undated: List<Task>
)
