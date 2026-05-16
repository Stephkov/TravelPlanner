package com.example.travelplanner.repository

import com.example.travelplanner.model.DayItem
import com.example.travelplanner.model.TripItem
import com.example.travelplanner.utilities.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

class TripRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    fun getCurrentUid(): String? = auth.currentUser?.uid

    fun loadTrips(
        onSuccess: (List<TripItem>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val myUid = getCurrentUid()
        if (myUid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        val myTripsTask = db.collection(Constants.FIRESTORE.USERS_REF)
            .document(myUid)
            .collection(Constants.FIRESTORE.TRIPS_REF)
            .get()

        val sharedTripsTask = db.collectionGroup(Constants.FIRESTORE.TRIPS_REF)
            .whereArrayContains("sharedWith", myUid)
            .get()

        com.google.android.gms.tasks.Tasks.whenAllComplete(myTripsTask, sharedTripsTask)
            .addOnSuccessListener {
                val allTrips = linkedMapOf<String, TripItem>()

                if (myTripsTask.isSuccessful) {
                    val myTripsSnap = myTripsTask.result
                    myTripsSnap?.documents?.forEach { doc ->
                        val trip = doc.toObject(TripItem::class.java) ?: return@forEach
                        val fixedTrip = trip.copy(
                            id = doc.id,
                            ownerId = myUid
                        )
                        allTrips["$myUid/${doc.id}"] = fixedTrip
                    }
                }

                if (sharedTripsTask.isSuccessful) {
                    val sharedTripsSnap = sharedTripsTask.result
                    sharedTripsSnap?.documents?.forEach { doc ->
                        val trip = doc.toObject(TripItem::class.java) ?: return@forEach
                        val ownerId = doc.reference.parent.parent?.id ?: return@forEach
                        val fixedTrip = trip.copy(
                            id = doc.id,
                            ownerId = ownerId
                        )
                        allTrips["$ownerId/${doc.id}"] = fixedTrip
                    }
                }

                onSuccess(allTrips.values.toList())
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun addTrip(
        name: String,
        startDate: String,
        endDate: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {

        val uid = getCurrentUid()

        if (uid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        val trip = TripItem.Builder()
            .name(name)
            .startDate(startDate)
            .endDate(endDate)
            .ownerId(uid)
            .sharedWith(emptyList())
            .build()

        db.collection(Constants.FIRESTORE.USERS_REF)
            .document(uid)
            .collection(Constants.FIRESTORE.TRIPS_REF)
            .add(trip)
            .addOnSuccessListener { tripDoc ->

                val daysCount = calculateDaysCount(
                    startDate,
                    endDate
                )

                val batch = db.batch()

                for (i in 1..daysCount) {

                    val dayRef = tripDoc
                        .collection(Constants.FIRESTORE.DAYS_REF)
                        .document()

                    val day = DayItem.Builder()
                        .day("Day $i")
                        .index(i)
                        .build()

                    batch.set(dayRef, day)
                }

                batch.commit()
                    .addOnSuccessListener {
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        onError(e)
                    }
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }
    private fun calculateDaysCount(
        startDate: String,
        endDate: String
    ): Int {

        return try {
            val formatter = SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            )

            formatter.isLenient = false

            val start = formatter.parse(startDate)
            val end = formatter.parse(endDate)

            if (start == null || end == null) {
                1
            } else {
                val diff = end.time - start.time
                TimeUnit.MILLISECONDS.toDays(diff).toInt() + 1
            }
        } catch (_: Exception) {
            1
        }
    }



}