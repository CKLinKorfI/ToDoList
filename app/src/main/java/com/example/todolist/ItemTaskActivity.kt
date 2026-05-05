package com.example.todolist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.database.types.Task

class TaskAdapter(
    private val taskList: MutableList<Task>,
    private val onDeleteClick: (Task) -> Unit,
    private val onCheckedChange: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTaskTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvTaskDescription: TextView = itemView.findViewById(R.id.tvTaskDescription)
        val cbTaskComplete: CheckBox = itemView.findViewById(R.id.cbTaskComplete)
        val btnDeleteTask: Button = itemView.findViewById(R.id.btnDeleteTask)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]

        holder.tvTaskTitle.text = task.title
        holder.tvTaskDescription.text = task.description ?: "Описание отсутствует"

        holder.cbTaskComplete.setOnCheckedChangeListener(null)
        holder.cbTaskComplete.isChecked = task.isComplete

        holder.cbTaskComplete.setOnCheckedChangeListener { _, isChecked ->
            onCheckedChange(task, isChecked)
        }

        holder.btnDeleteTask.setOnClickListener {
            onDeleteClick(task)
        }
    }

    override fun getItemCount(): Int = taskList.size

    fun updateTasks(newTasks: List<Task>) {
        taskList.clear()
        taskList.addAll(newTasks)
        notifyDataSetChanged()
    }
}