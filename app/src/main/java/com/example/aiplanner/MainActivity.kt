package com.example.aiplanner

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.aiplanner.model.Task
import com.example.aiplanner.repository.TaskRepository
import com.example.aiplanner.workflow.TaskProcessor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import android.util.Log
import com.example.aiplanner.repository.ApiKeyStorage
import android.widget.Toast
import android.content.Intent
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private val processor = TaskProcessor()
    private lateinit var repository: TaskRepository

    private var currentTasks: List<Task> = emptyList()

    //intent for closed app
    private fun handleSharedText(intent: Intent) {

        if (intent.action == Intent.ACTION_SEND &&
            intent.type == "text/plain"
        ) {
            val sharedText = intent
                .getCharSequenceExtra(Intent.EXTRA_TEXT)
                ?.toString()

            if (!sharedText.isNullOrBlank()) {
                findViewById<EditText>(R.id.messageInput)
                    .setText(sharedText)
            }
        }
    }

    // intent for opened app
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSharedText(intent)
    }



    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        handleSharedText(intent)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(
                bars.left, bars.top, bars.right, bars.bottom
            )
            insets
        }

        repository = TaskRepository(this)

        val keyStorage = ApiKeyStorage(this)

        val messageInput = findViewById<EditText>(R.id.messageInput)
        val keyInput = findViewById<EditText>(R.id.apiKeyInput)
        val button = findViewById<Button>(R.id.analyzeButton)
        val status = findViewById<TextView>(R.id.statusText)

        button.isEnabled = false

        lifecycleScope.launch {

            try {
                val savedKey = withContext(Dispatchers.IO) {
                    keyStorage.load()
                }

                if (savedKey != null && keyInput.text.isBlank()) {
                    keyInput.setText(savedKey)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.text = "Не удалось восстановить API-ключ"
            }

            try {
                val tasks = withContext(Dispatchers.IO) {
                    repository.loadTasks()
                }
                showTasks(tasks)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.text = "Ошибка чтения расписания"
            } finally {
                button.isEnabled = true
            }
        }

        button.setOnClickListener {

            val text = messageInput.text.toString().trim()
            val apiKey = keyInput.text.toString().trim()

            if (text.isBlank() || apiKey.isBlank()) {
                status.text = "Введите сообщение и API-ключ"
                return@setOnClickListener
            }

            lifecycleScope.launch {

                button.isEnabled = false
                status.text = "Обработка..."

                try {
                    val result = processor.process(text, apiKey)

                    try {
                        withContext(Dispatchers.IO) {
                            keyStorage.save(apiKey)
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            "Не удалось сохранить API-ключ",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    val newTasks = result.scheduled + result.undated

                    if (newTasks.isEmpty()) {
                        status.text = "Задачи не обнаружены"
                    } else {
                        val allTasks = withContext(Dispatchers.IO) {
                            repository.addTasks(newTasks)
                            repository.loadTasks()
                        }

                        showTasks(allTasks)

                        messageInput.text.clear()
                        status.text = "Добавлено задач: ${newTasks.size}"
                    }

                } catch (e: CancellationException) {
                    throw e
                } catch (e: HttpException) {
                    val path = e.response()?.raw()?.request?.url?.encodedPath
                    status.text = "HTTP ${e.code()}: $path"
                } catch (e: Exception) {
                    Log.e(
                        "AIPlanner",
                        e.stackTrace.joinToString("\n")
                    )
                    status.text = "Ошибка: ${e.javaClass.simpleName}"
                } finally {
                    button.isEnabled = true
                }
            }
        }

        findViewById<Button>(R.id.deleteButton).setOnClickListener {

            if (!button.isEnabled) {
                return@setOnClickListener
            }

            val tasks = currentTasks

            if (tasks.isEmpty()) {
                status.text = "Нет задач для удаления"
                return@setOnClickListener
            }

            val titles = tasks.map {
                "${it.title} — ${it.date ?: "Без срока"}"
            }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Выберите задачу для удаления")
                .setItems(titles) { _, index ->

                    lifecycleScope.launch {
                        button.isEnabled = false

                        try {
                            val updatedTasks = withContext(Dispatchers.IO) {
                                repository.deleteTask(tasks[index])
                            }

                            showTasks(updatedTasks)
                            status.text = "Задача удалена"

                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            status.text = "Ошибка удаления"
                        } finally {
                            button.isEnabled = true
                        }
                    }
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }



    private fun showTasks(tasks: List<Task>) {

        currentTasks = tasks

        val (scheduled, undated) = tasks.partition {
            it.date != null
        }

        findViewById<TextView>(R.id.scheduledText).text =
            scheduled.sortedBy { it.date }
                .joinToString("\n\n") {
                    "${it.date} ${it.time.orEmpty()}\n${it.title} [${it.type}]"
                }
                .ifEmpty { "Нет задач" }

        findViewById<TextView>(R.id.undatedText).text =
            undated.joinToString("\n\n") {
                "${it.title} [${it.type}]"
            }.ifEmpty { "Нет задач" }
    }
}