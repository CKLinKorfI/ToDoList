package com.example.todolist.database.types

data class Task(
    val id: Int?,
    val title: String,
    val description: String? = null,
    val isComplete: Boolean = false
)