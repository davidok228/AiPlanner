package com.example.aiplanner.network

import java.time.LocalDate

class AiService {

    suspend fun analyze(text: String, apiKey: String): String {

        val prompt = """
            Ты помощник по составлению расписания.
            Сегодня ${LocalDate.now()}.
            
            Извлеки из сообщения пользователя все задачи.
            
            Каждая задача должна содержать:
            - title: название задачи;
            - date: дата в формате YYYY-MM-DD или null;
            - time: время в ыормате HH:mm или null
            - type: EVENT/DEADLINE/TASK.
            
            Не придумывай отсутствующие данные.
            Верни только JSON-массив без пояснений.
            Если задач нет, верни [].
        """.trimIndent()

        val request = AiRequest(
            model = "openrouter/free",
            messages = listOf(
                Message("system", prompt),
                Message("user", text)
            )
        )

        val response = RetrofitClient.api.analyze(
            authorization = "Bearer $apiKey",
            request = request
        )

        return response.choices
            ?.firstOrNull()
            ?.message
            ?.content
            ?: throw IllegalStateException("Empty AI's answer")
    }
}