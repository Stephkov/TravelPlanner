package com.example.travelplanner.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.interfaces.TaskCallback
import com.example.travelplanner.databinding.TaskItemBinding
import com.example.travelplanner.model.TaskItem

class TaskAdapter(
    var tasks: List<TaskItem> = listOf(
        TaskItem.Builder()
            .title("No Data Yet..")
            .build()
    )) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {
    var taskCallback: TaskCallback? = null
    var canEditTasks: Boolean = true

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = TaskItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        val taskNumber = if (task.index > 0) task.index else position + 1

        holder.binding.taskLBLTitle.text = "$taskNumber. ${task.title}"

        holder.binding.taskCHKDone.setOnCheckedChangeListener(null)
        holder.binding.taskCHKDone.isChecked = task.isDone
        holder.binding.taskCHKDone.isEnabled = canEditTasks
        holder.binding.taskCHKDone.setOnCheckedChangeListener { _, isChecked ->
            val adapterPosition = holder.absoluteAdapterPosition

            if (adapterPosition != RecyclerView.NO_POSITION) {
                taskCallback?.checkButtonClicked(
                    tasks[adapterPosition],
                    adapterPosition,
                    isChecked
                )
            }
        }
    }

    override fun getItemCount(): Int = tasks.size

    inner class TaskViewHolder(val binding: TaskItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}