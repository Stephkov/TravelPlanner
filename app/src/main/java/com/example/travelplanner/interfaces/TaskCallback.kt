package com.example.travelplanner.interfaces

import com.example.travelplanner.model.TaskItem

interface TaskCallback {
    fun checkButtonClicked(task: TaskItem, position: Int, isChecked: Boolean)
}