package com.example.aiplanner.workflow

import com.example.aiplanner.model.Task
import com.example.aiplanner.model.TaskType
import com.google.gson.JsonParser
import java.time.LocalDate
import java.time.LocalTime


class TaskParser {

    fun parse(json: String): List<Task> {

        val array = JsonParser.parseString(json).asJsonArray

        return array.map { element ->

            val obj = element.asJsonObject

            val title = obj.get("title").asString

            val date = obj.get("date")
                ?.takeUnless { it.isJsonNull }
                ?.asString

            val time = obj.get("time")
                ?.takeUnless { it.isJsonNull }
                ?.asString

            val type = TaskType.valueOf(
                obj.get("type").asString
            )

            require(title.isNotBlank()) {
                "Task title is empty"
            }

            if (date != null) {
                LocalDate.parse(date)
            }

            if (time != null) {
                LocalTime.parse(time)
            }

            Task(title, date, time, type)
        }
    }
}