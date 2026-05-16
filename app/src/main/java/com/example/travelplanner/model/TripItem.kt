package com.example.travelplanner.model

data class TripItem private constructor(
    var id: String = "",
    val name: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val ownerId: String = "",
    val sharedWith: List<String> = emptyList()
) {
    constructor() : this("", "", "", "", "", emptyList())


    class Builder(
        var name: String = "",
        var startDate: String = "",
        var endDate: String = "",
        var ownerId: String = "",
        var sharedWith: MutableList<String> = mutableListOf()
    ) {
        fun name(name: String) = apply { this.name = name }
        fun startDate(startDate: String) = apply { this.startDate = startDate }
        fun endDate(endDate: String) = apply { this.endDate = endDate }
        fun ownerId(ownerId: String) = apply { this.ownerId = ownerId }
        fun sharedWith(sharedWith: List<String>) = apply {
            this.sharedWith = sharedWith.toMutableList()}
        fun addSharedWith(uid: String) = apply { this.sharedWith.add(uid) }
        fun build() = TripItem(
            "",
            name,
            startDate,
            endDate,
            ownerId,
            sharedWith


        )
    }
}


