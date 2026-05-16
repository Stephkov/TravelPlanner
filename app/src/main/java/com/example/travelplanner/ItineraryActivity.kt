package com.example.travelplanner

import android.content.Intent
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
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.adapters.ActivityAdapter
import com.example.travelplanner.databinding.ActivityItineraryListBinding
import com.example.travelplanner.repository.ItineraryRepository
import com.google.firebase.auth.FirebaseAuth

class ItineraryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityItineraryListBinding

    private lateinit var adapter: ActivityAdapter
    private val itineraryRepository = ItineraryRepository()
    private var tripId: String = ""
    private var dayId: String = ""

    private var ownerId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityItineraryListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tripId = intent.getStringExtra("tripId") ?: ""
        dayId = intent.getStringExtra("dayId") ?: ""
        ownerId = intent.getStringExtra("ownerId") ?: ""

        if (tripId.isBlank() || dayId.isBlank() || ownerId.isBlank()) {
            Toast.makeText(this, "Missing trip/day/owner", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        adapter = ActivityAdapter()
        binding.activitiesRVList.adapter = adapter
        binding.activitiesRVList.layoutManager = LinearLayoutManager(this).apply {
            orientation = RecyclerView.VERTICAL
        }
        setupPermissionsUi()
        binding.activitiesFABAdd.setOnClickListener {
            addActivityLauncher.launch(Intent(this, AddActivityActivity::class.java))
        }
        binding.activitiesBTNBack.setOnClickListener {
            finish()
        }

        loadActivities()
    }
    private fun isOwner(): Boolean {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        return currentUid == ownerId
    }

    private fun setupPermissionsUi() {
        if (isOwner()) {
            binding.activitiesFABAdd.visibility = View.VISIBLE
            binding.activitiesLBLRead.visibility = View.GONE
        } else {
            binding.activitiesFABAdd.visibility = View.GONE
            binding.activitiesLBLRead.visibility = View.VISIBLE
        }

    }




    private val addActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode != RESULT_OK) return@registerForActivityResult
        val data = res.data ?: return@registerForActivityResult

        val location = data.getStringExtra("location")?.trim().orEmpty()
        if (location.isBlank()) return@registerForActivityResult

        saveActivity(location)
    }

    private fun loadActivities() {
        itineraryRepository.loadActivities(
            ownerId = ownerId,
            tripId = tripId,
            dayId = dayId,
            onSuccess = { activities ->
                adapter.activities = activities
                adapter.notifyDataSetChanged()
            },
            onError = { e ->
                Log.e("ACT", "loadActivities failed", e)
                Toast.makeText(this, "Failed loading activities", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun saveActivity(location: String) {
        itineraryRepository.addActivity(
            ownerId = ownerId,
            tripId = tripId,
            dayId = dayId,
            location = location,
            currentActivities = adapter.activities,
            onSuccess = {
                loadActivities()
            },
            onError = { e ->
                Log.e("ACT", "addActivity failed", e)
                Toast.makeText(this, "Failed adding activity", Toast.LENGTH_SHORT).show()
            }
        )
    }
}