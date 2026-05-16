package com.example.travelplanner.repository

import FileItem
import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.example.travelplanner.utilities.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class FileRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {

    private fun getMimeType(contentResolver: ContentResolver, uri: Uri): String {
        return contentResolver.getType(uri) ?: "application/octet-stream"
    }

    private fun getDisplayName(contentResolver: ContentResolver, uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun getSizeBytes(contentResolver: ContentResolver, uri: Uri): Long {
        return try {
            contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: -1L
        } catch (_: Exception) {
            -1L
        }
    }

    private fun extensionFromMime(mime: String): String? {
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
    }

    fun uploadFile(
        contentResolver: ContentResolver,
        uri: Uri,
        ownerId: String,
        tripId: String,
        onSuccess: (FileItem) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val currentUid = auth.currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        val mime = getMimeType(contentResolver, uri)
        val sizeBytes = getSizeBytes(contentResolver, uri)
        val originalName = getDisplayName(contentResolver, uri)
        val ext = extensionFromMime(mime)

        val fileName = if (!originalName.isNullOrBlank()) {
            originalName
        } else {
            "${System.currentTimeMillis()}.${ext ?: "bin"}"
        }

        val storagePath = "users/$ownerId/trips/$tripId/files/$fileName"
        val ref = storage.reference.child(storagePath)

        ref.putFile(uri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw (task.exception ?: RuntimeException("Upload failed"))
                }
                ref.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                val fileItem = FileItem.Builder()
                    .name(fileName)
                    .mimeType(mime)
                    .storagePath(storagePath)
                    .downloadUrl(downloadUri.toString())
                    .sizeBytes(sizeBytes)
                    .build()

                db.collection(Constants.FIRESTORE.USERS_REF)
                    .document(ownerId)
                    .collection(Constants.FIRESTORE.TRIPS_REF)
                    .document(tripId)
                    .collection(Constants.FIRESTORE.FILES_REF)
                    .add(fileItem)
                    .addOnSuccessListener {
                        onSuccess(fileItem)
                    }
                    .addOnFailureListener { e ->
                        onError(e)
                    }
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun loadFiles(
        ownerId: String,
        tripId: String,
        onSuccess: (List<FileItem>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val currentUid = auth.currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            onError(IllegalStateException("User not logged in"))
            return
        }

        db.collection(Constants.FIRESTORE.USERS_REF)
            .document(ownerId)
            .collection(Constants.FIRESTORE.TRIPS_REF)
            .document(tripId)
            .collection(Constants.FIRESTORE.FILES_REF)
            .orderBy("createdAt")
            .get()
            .addOnSuccessListener { res ->
                val list = mutableListOf<FileItem>()
                for (doc in res.documents) {
                    val file = doc.toObject(FileItem::class.java) ?: continue
                    file.id = doc.id
                    list.add(file)
                }
                onSuccess(list)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }
}