package com.example.travelplanner.repository

import com.example.travelplanner.utilities.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    fun shareTripWithEmail(
        ownerId: String,
        tripId: String,
        email: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val currentUid = auth.currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        if (currentUid != ownerId) {
            onError(IllegalAccessException("Only owner can share this trip"))
            return
        }

        db.collection(Constants.FIRESTORE.USERS_REF)
            .whereEqualTo("email", email)
            .limit(1)
            .get()
            .addOnSuccessListener { res ->
                if (res.isEmpty) {
                    onError(NoSuchElementException("User not found"))
                    return@addOnSuccessListener
                }

                val otherUid = res.documents.first().id

                if (otherUid == currentUid) {
                    onError(IllegalArgumentException("Can't share with yourself"))
                    return@addOnSuccessListener
                }

                db.collection(Constants.FIRESTORE.USERS_REF)
                    .document(ownerId)
                    .collection(Constants.FIRESTORE.TRIPS_REF)
                    .document(tripId)
                    .update("sharedWith", FieldValue.arrayUnion(otherUid))
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { e -> onError(e) }
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }
}