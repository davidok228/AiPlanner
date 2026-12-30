package com.example.aiplanner.repository

import android.content.Context
import com.example.aiplanner.model.Task
import com.example.aiplanner.workflow.TaskParser
import com.google.gson.Gson
import java.io.File

class TaskRepository(context: Context) {

    private val file = File(context.filesDir, "tasks.json")

    private val gson = Gson()
    private val parser = TaskParser()

    fun loadTasks(): List<Task> {

        if (!file.exists()) {
            return emptyList()
        }

        return parser.parse(file.readText())
    }

    fun saveTasks(tasks: List<Task>) {
        file.writeText(gson.toJson(tasks))
    }

    fun addTasks(tasks: List<Task>) {
        val allTasks = loadTasks() + tasks
        saveTasks(allTasks)
    }

    fun deleteTask(task: Task): List<Task> {
        val tasks = loadTasks().toMutableList()

        tasks.remove(task)

        saveTasks(tasks)

        return tasks
        // чтобы обновлять экран, не лазая в весь JSON file

    }
}