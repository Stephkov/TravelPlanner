package com.example.travelplanner.repository

import com.example.travelplanner.model.DayItem
import com.example.travelplanner.utilities.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

class DayRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun daysRef(ownerId: String, tripId: String): CollectionReference {
        return db.collection(Constants.FIRESTORE.USERS_REF)
            .document(ownerId)
            .collection(Constants.FIRESTORE.TRIPS_REF)
            .document(tripId)
            .collection(Constants.FIRESTORE.DAYS_REF)
    }

    fun loadDays(
        ownerId: String,
        tripId: String,
        onSuccess: (List<DayItem>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        daysRef(ownerId, tripId)
            .orderBy("index")
            .get()
            .addOnSuccessListener { res ->
                val list = mutableListOf<DayItem>()
                for (doc in res.documents) {
                    val day = doc.toObject(DayItem::class.java) ?: continue
                    day.id = doc.id
                    list.add(day)
                }
                onSuccess(list)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun addNextDay(
        ownerId: String,
        tripId: String,
        currentDays: List<DayItem>,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        val nextIndex = (currentDays.maxOfOrNull { it.index } ?: 0) + 1

        val newDay = DayItem.Builder()
            .day("")
            .index(nextIndex)
            .build()

        daysRef(ownerId, tripId)
            .add(newDay)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e) }
    }
}