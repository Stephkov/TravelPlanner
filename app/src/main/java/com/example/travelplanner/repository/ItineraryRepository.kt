package com.example.travelplanner.repository

import com.example.travelplanner.model.ItineraryItem
import com.example.travelplanner.utilities.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

class ItineraryRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun activitiesRef(
        ownerId: String,
        tripId: String,
        dayId: String
    ): CollectionReference {
        return db.collection(Constants.FIRESTORE.USERS_REF)
            .document(ownerId)
            .collection(Constants.FIRESTORE.TRIPS_REF)
            .document(tripId)
            .collection(Constants.FIRESTORE.DAYS_REF)
            .document(dayId)
            .collection(Constants.FIRESTORE.ACTIVITIES_REF)
    }

    fun loadActivities(
        ownerId: String,
        tripId: String,
        dayId: String,
        onSuccess: (List<ItineraryItem>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        activitiesRef(ownerId, tripId, dayId)
            .orderBy("index")
            .get()
            .addOnSuccessListener { res ->
                val list = mutableListOf<ItineraryItem>()
                for (doc in res.documents) {
                    val item = doc.toObject(ItineraryItem::class.java) ?: continue
                    item.id = doc.id
                    list.add(item)
                }
                onSuccess(list)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun addActivity(
        ownerId: String,
        tripId: String,
        dayId: String,
        location: String,
        currentActivities: List<ItineraryItem>,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        val nextIndex = (currentActivities.maxOfOrNull { it.index } ?: 0) + 1

        val item = ItineraryItem.Builder()
            .location(location)
            .index(nextIndex)
            .build()

        activitiesRef(ownerId, tripId, dayId)
            .add(item)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e) }
    }
}