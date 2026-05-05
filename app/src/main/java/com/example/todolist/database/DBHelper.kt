package com.example.todolist.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.todolist.database.types.Task

class DBHelper(
    context: Context,
    factory: SQLiteDatabase.CursorFactory?
) : SQLiteOpenHelper(context, DATABASE_NAME, factory, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "taskDataBase"
        private const val DATABASE_VERSION = 1

        private const val TABLE_TASKS = "tasks"
        private const val COLUMN_TASK_ID = "task_id"
        private const val COLUMN_TASK_TITLE = "task_title"
        private const val COLUMN_TASK_DESCRIPTION = "task_description"
        private const val COLUMN_TASK_IS_COMPLETE = "task_is_complete"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val query = """
            CREATE TABLE $TABLE_TASKS(
                $COLUMN_TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TASK_TITLE TEXT NOT NULL,
                $COLUMN_TASK_DESCRIPTION TEXT DEFAULT NULL,
                $COLUMN_TASK_IS_COMPLETE INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent()

        db?.execSQL(query)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        val query = "DROP TABLE IF EXISTS $TABLE_TASKS"
        db?.execSQL(query)
        onCreate(db)
    }

    fun addTask(task: Task) {
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put(COLUMN_TASK_TITLE, task.title)
            put(COLUMN_TASK_DESCRIPTION, task.description)
            put(COLUMN_TASK_IS_COMPLETE, if (task.isComplete) 1 else 0)
        }

        db.insert(TABLE_TASKS, null, values)
        db.close()
    }

    fun deleteTaskById(taskId: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_TASKS, "$COLUMN_TASK_ID = ?", arrayOf(taskId.toString()))
        db.close()
    }

    fun getAllTasks(): List<Task> {
        val db = this.readableDatabase
        val taskList = mutableListOf<Task>()

        val cursor = db.query(
            TABLE_TASKS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_TASK_ID DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TITLE))
                val description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_DESCRIPTION))
                val isComplete = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_IS_COMPLETE)) == 1

                taskList.add(Task(id, title, description, isComplete))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return taskList
    }

    fun updateTaskStatus(taskId: Int, isComplete: Boolean) {
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put(COLUMN_TASK_IS_COMPLETE, if (isComplete) 1 else 0)
        }

        db.update(
            TABLE_TASKS,
            values,
            "$COLUMN_TASK_ID = ?",
            arrayOf(taskId.toString())
        )

        db.close()
    }
}