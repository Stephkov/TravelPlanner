package com.example.travelplanner

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.travelplanner.databinding.ActivityStorageBinding
import com.example.travelplanner.repository.FileRepository
import com.example.travelplanner.utilities.ImageLoader
import com.google.firebase.auth.FirebaseAuth


class StorageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStorageBinding
    private val fileRepository = FileRepository()

    private var selectedUri: Uri? = null
    private var tripId: String = ""
    private var ownerId: String = ""

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectedUri = uri
                binding.storageIMGProfile.setImageURI(uri)
                setSelectedLabel(uri)
            } else {
                Log.d("PhotoPicker", "No media selected")
            }
        }

    private val pickFile =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }

                selectedUri = uri
                setSelectedLabel(uri)

                val mime = contentResolver.getType(uri) ?: ""
                if (mime.startsWith("image/")) {
                    binding.storageIMGProfile.setImageURI(uri)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityStorageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.storage_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tripId = intent.getStringExtra("tripId") ?: ""
        ownerId = intent.getStringExtra("ownerId") ?: ""

        if (tripId.isBlank() || ownerId.isBlank()) {
            Toast.makeText(this, "Missing trip data", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupPermissionsUi()
        initViews()
    }

    private fun isOwner(): Boolean {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        return currentUid == ownerId
    }

    private fun setupPermissionsUi() {
        if (isOwner()) {
            binding.storageLBLRead.visibility = View.GONE
            binding.storageBTNSelect.visibility = View.VISIBLE
            binding.storageBTNUpload.visibility = View.VISIBLE
        } else {
            binding.storageLBLRead.visibility = View.VISIBLE
            binding.storageBTNSelect.visibility = View.GONE
            binding.storageBTNUpload.visibility = View.GONE
        }
    }

    private fun initViews() {
        binding.storageBTNSelect.setOnClickListener { showPickDialog() }
        binding.storageBTNUpload.setOnClickListener { uploadSelectedFile(selectedUri) }
        binding.storageBTNBack.setOnClickListener {
            finish()
        }
    }

    private fun showPickDialog() {
        AlertDialog.Builder(this)
            .setTitle("Select")
            .setItems(arrayOf("Image", "File")) { _, which ->
                when (which) {
                    0 -> openImagePicker()
                    1 -> openFilePicker()
                }
            }
            .show()
    }

    private fun setUploading(uploading: Boolean) {
        binding.storageBTNUpload.isEnabled = !uploading
        binding.storageBTNSelect.isEnabled = !uploading
        binding.storagePBUpload.visibility = if (uploading) View.VISIBLE else View.GONE
    }

    private fun setSelectedLabel(uri: Uri?) {
        if (uri == null) {
            binding.storageLBLSelected.text = "No file selected"
            return
        }

        val name = getDisplayName(uri) ?: "selected"
        val mime = contentResolver.getType(uri) ?: "application/octet-stream"
        binding.storageLBLSelected.text = "Selected: $name ($mime)"
    }

    private fun getDisplayName(uri: Uri): String? {
        return try {
            contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun uploadSelectedFile(uri: Uri?) {
        if (uri == null) {
            Toast.makeText(this, "No media selected", Toast.LENGTH_SHORT).show()
            return
        }

        setUploading(true)

        fileRepository.uploadFile(
            contentResolver = contentResolver,
            uri = uri,
            ownerId = ownerId,
            tripId = tripId,
            onSuccess = { fileItem ->
                if (fileItem.mimeType.startsWith("image/")) {
                    ImageLoader.getInstance()
                        .loadImage(fileItem.downloadUrl, binding.storageIMGProfile)
                }

                Toast.makeText(this, "Uploaded", Toast.LENGTH_SHORT).show()
                selectedUri = null
                setSelectedLabel(null)
                setUploading(false)

                setResult(RESULT_OK)
                finish()
            },
            onError = { e ->
                Log.e("STORAGE", "Upload failed", e)
                Toast.makeText(this, "Upload failed", Toast.LENGTH_SHORT).show()
                setUploading(false)
            }
        )
    }

    private fun openImagePicker() {
        pickMedia.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    private fun openFilePicker() {
        pickFile.launch(arrayOf("application/pdf", "image/*", "text/plain"))
    }
}