package com.example.travelplanner

import FileItem
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelplanner.adapters.FileAdapter
import com.example.travelplanner.databinding.ActivityFilesListBinding
import com.example.travelplanner.interfaces.FileCallback
import com.example.travelplanner.repository.FileRepository
import com.google.firebase.auth.FirebaseAuth

class FilesListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFilesListBinding
    private lateinit var adapter: FileAdapter
    private val fileRepository = FileRepository()

    private var tripId: String = ""
    private var ownerId: String = ""

    private val storageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadFiles()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityFilesListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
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

        setupRecycler()
        setupPermissionsUi()
        initViews()
        loadFiles()
    }

    private fun setupRecycler() {
        adapter = FileAdapter()
        adapter.fileCallback = object : FileCallback {
            override fun onFileClicked(file: FileItem) {
                openFile(file)
            }
        }

        binding.filesRVList.adapter = adapter
        binding.filesRVList.layoutManager = LinearLayoutManager(this)
    }

    private fun isOwner(): Boolean {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        return currentUid == ownerId
    }

    private fun setupPermissionsUi() {
        if (isOwner()) {
            binding.filesLBLRead.visibility = View.GONE
            binding.filesFABAdd.visibility = View.VISIBLE
        } else {
            binding.filesLBLRead.visibility = View.VISIBLE
            binding.filesFABAdd.visibility = View.GONE
        }
    }

    private fun initViews() {
        binding.filesFABAdd.setOnClickListener {
            val intent = Intent(this, StorageActivity::class.java)
            intent.putExtra("tripId", tripId)
            intent.putExtra("ownerId", ownerId)
            storageLauncher.launch(intent)
        }
        binding.filesBTNBack.setOnClickListener {
            finish()
        }
    }

    private fun loadFiles() {
        fileRepository.loadFiles(
            ownerId = ownerId,
            tripId = tripId,
            onSuccess = { files ->
                adapter.files = files
                adapter.notifyDataSetChanged()

            },
            onError = { e ->
                Log.e("FILES", "loadFiles failed", e)
                Toast.makeText(this, "Failed loading files", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun openFile(file: FileItem) {
        if (file.downloadUrl.isBlank()) {
            Toast.makeText(this, "File URL missing", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(file.downloadUrl), file.mimeType)
            }
            startActivity(intent)
        } catch (e: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(file.downloadUrl))
                startActivity(fallbackIntent)
            } catch (_: Exception) {
                Toast.makeText(this, "No app found to open this file", Toast.LENGTH_SHORT).show()
            }
        }
    }
}