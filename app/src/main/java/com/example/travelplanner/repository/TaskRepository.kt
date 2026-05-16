package com.example.travelplanner.repository



import com.example.travelplanner.model.TaskItem
import com.example.travelplanner.utilities.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

class TaskRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun tasksRef(ownerId: String, tripId: String): CollectionReference {
        return db.collection(Constants.FIRESTORE.USERS_REF)
            .document(ownerId)
            .collection(Constants.FIRESTORE.TRIPS_REF)
            .document(tripId)
            .collection(Constants.FIRESTORE.TASKS_REF)
    }

    fun loadTasks(
        ownerId: String,
        tripId: String,
        onSuccess: (List<TaskItem>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        tasksRef(ownerId, tripId)
            .orderBy("index")
            .get()
            .addOnSuccessListener { res ->
                val list = mutableListOf<TaskItem>()
                for (doc in res.documents) {
                    val task = doc.toObject(TaskItem::class.java) ?: continue
                    task.id = doc.id
                    list.add(task)
                }
                onSuccess(list)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun addTask(
        ownerId: String,
        tripId: String,
        titleInput: String,
        currentTasks: List<TaskItem>,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        val nextIndex = (currentTasks.maxOfOrNull { it.index } ?: 0) + 1
        val finalTitle = titleInput.ifBlank { "Task $nextIndex" }

        val task = TaskItem.Builder()
            .title(finalTitle)
            .index(nextIndex)
            .build()

        tasksRef(ownerId, tripId)
            .add(task)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e) }
    }

    fun updateTaskDone(
        ownerId: String,
        tripId: String,
        taskId: String,
        isDone: Boolean,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        tasksRef(ownerId, tripId)
            .document(taskId)
            .update("done", isDone)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e) }
    }
}