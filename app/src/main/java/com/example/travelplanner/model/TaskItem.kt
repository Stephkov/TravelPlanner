package com.example.travelplanner.model

data class TaskItem private constructor(
    var id: String = "",
    val title: String = "",
    val index: Int = 0,
    var isDone: Boolean = false

)
{
    constructor() : this("", "", 0, false)

    fun toggleIsDone() = apply { isDone = !isDone}
    class Builder(
        var id: String = "",
        var title: String = "",
        var index: Int = 0,
        var isDone: Boolean = false
    ) {
        fun title(title: String) = apply { this.title = title }
        fun index(index: Int) = apply { this.index = index }



        fun build() = TaskItem(
            "",
            title,
            index
        )


    }



}
