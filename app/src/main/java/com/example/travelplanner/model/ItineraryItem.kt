package com.example.travelplanner.model


class ItineraryItem private constructor(
    var id: String = "",
    val location: String = "",
    val index: Int = 0
) {
    constructor() : this("", "", 0)

    class Builder(
        var id: String = "",
        var location: String = "",
        var index: Int = 0
    ) {

        fun location(location: String) = apply { this.location = location }

        fun index(index: Int) = apply { this.index = index }

        fun build() = ItineraryItem(
            "",
            location,
            index
        )
    }
}