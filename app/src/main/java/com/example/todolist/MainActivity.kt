package com.example.todolist

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.database.DBHelper
import com.example.todolist.database.types.Task
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var adapter: TaskAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAddTask: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = DBHelper(this, null)

        recyclerView = findViewById(R.id.rvTasks)
        fabAddTask = findViewById(R.id.fabAddTask)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = TaskAdapter(
            mutableListOf(),
            onDeleteClick = { task ->
                task.id?.let { dbHelper.deleteTaskById(it) }
                loadTasks()
            },
            onCheckedChange = { task, isChecked ->
                task.id?.let { dbHelper.updateTaskStatus(it, isChecked) }
                loadTasks()
            }
        )

        recyclerView.adapter = adapter
        loadTasks()

        fabAddTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun loadTasks() {
        val tasks = dbHelper.getAllTasks()
        adapter.updateTasks(tasks)
    }

    private fun showAddTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etDialogTaskTitle)
        val etDescription = dialogView.findViewById<EditText>(R.id.etDialogTaskDescription)

        AlertDialog.Builder(this)
            .setTitle("Добавить задачу")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val title = etTitle.text.toString().trim()
                val description = etDescription.text.toString().trim()

                if (title.isEmpty()) {
                    Toast.makeText(this, "Введите название задачи", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val task = Task(
                    id = null,
                    title = title,
                    description = if (description.isEmpty()) null else description,
                    isComplete = false
                )

                dbHelper.addTask(task)
                loadTasks()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}