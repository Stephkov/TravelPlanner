package com.example.travelplanner.model

data class DayItem private constructor(
    var id: String = "",
    val day: String = "",
    val index: Int = 0

) {
    constructor() : this("", "", 0)

    class Builder(
        var id: String = "",
        var day: String = "",
        var index: Int = 0
    ) {
        fun day(day: String) = apply { this.day = day }
        fun index(index: Int) = apply { this.index = index }

        fun build() = DayItem(
            "",
            day,
            index


        )


    }
}