package com.example.aiplanner.workflow

import com.example.aiplanner.model.Task
import com.example.aiplanner.model.TaskGroups
import com.example.aiplanner.network.AiService

class TaskProcessor {

    private val aiService = AiService()
    private val parser = TaskParser()

    suspend fun process(
        text: String,
        apiKey: String
    ): TaskGroups {

        require(text.isNotBlank()) {
            "Input is empty"
        }

        val response = aiService.analyze(text, apiKey)

        val tasks = parser.parse(response)

        val (scheduled, undated) = tasks.partition {
            it.date != null
        }

        return TaskGroups(scheduled, undated)
    }
}