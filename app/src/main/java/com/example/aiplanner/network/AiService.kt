package com.example.aiplanner.network

import java.time.LocalDate
import java.util.UUID

class AiService {

    suspend fun analyze(text: String, apiKey: String): String {

        val authResponse = RetrofitClient.authApi.getToken(
            authorization = "Basic $apiKey",
            requestId = UUID.randomUUID().toString(),
            scope = "GIGACHAT_API_PERS"
        )

        val token = authResponse.accessToken
            ?: throw IllegalStateException("Empty access token")

        val prompt = """
            Ты помощник по составлению расписания.
            Сегодня ${LocalDate.now()}.
            
            Извлеки из сообщения пользователя все задачи.
            
            Каждая задача должна содержать:
            - title: название задачи;
            - date: дата в формате YYYY-MM-DD или null;
            - time: время в формате HH:mm или null
            - type: EVENT/DEADLINE/TASK.
            
            Не придумывай отсутствующие данные.
            
            Если год не указан, а речь идёт о предстоящей задаче,
            выбирай ближайшую будущую дату относительно сегодняшнего дня.
            Учитывай переход между календарными годами.
            Если год явно указан пользователем, сохраняй его.
            
            Верни только JSON-массив без пояснений.
            Если задач нет, верни [].
        """.trimIndent()

        val request = AiRequest(
            model = "GigaChat-2-Pro",
            messages = listOf(
                Message("system", prompt),
                Message("user", text)
            )
        )

        val response = RetrofitClient.api.analyze(
            authorization = "Bearer $token",
            request = request
        )

        return response.choices
            ?.firstOrNull()
            ?.message
            ?.content
            ?: throw IllegalStateException("Empty AI's answer")
    }
}