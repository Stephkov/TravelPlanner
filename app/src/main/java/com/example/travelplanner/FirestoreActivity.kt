package com.example.travelplanner

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.adapters.TripAdapter
import com.example.travelplanner.databinding.ActivityFirestoreBinding
import com.example.travelplanner.repository.TripRepository
import com.firebase.ui.auth.AuthUI



class FirestoreActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFirestoreBinding
    private lateinit var tripAdapter: TripAdapter
    private val tripRepository = TripRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityFirestoreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tripAdapter = TripAdapter(this)
        binding.mainRVList.adapter = tripAdapter
        binding.mainRVList.layoutManager = LinearLayoutManager(this).apply {
            orientation = RecyclerView.VERTICAL
        }

        initViews()
        loadTrips()
    }

    private fun initViews() {
        binding.mainFABAdd.setOnClickListener {
            addTripLauncher.launch(Intent(this, AddTripActivity::class.java))
        }

        binding.mainBTNSignOut.setOnClickListener {
            signOut()
        }
    }

    private fun signOut() {
        AuthUI.getInstance()
            .signOut(this)
            .addOnCompleteListener {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
    }

    private fun loadTrips() {
        tripRepository.loadTrips(
            onSuccess = { trips ->
                tripAdapter.trips = trips
                tripAdapter.notifyDataSetChanged()
            },
            onError = { e ->
                Log.e("TRIP", "load trips failed", e)
                Toast.makeText(this, "Failed loading trips", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun saveTrip(name: String, startDate: String, endDate: String) {
        tripRepository.addTrip(
            name = name,
            startDate = startDate,
            endDate = endDate,
            onSuccess = {
                loadTrips()
            },
            onError = { e ->
                Log.e("TRIP", "Failed adding trip", e)
                Toast.makeText(this, "Failed adding trip", Toast.LENGTH_LONG).show()
            }
        )
    }

    private val addTripLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode != RESULT_OK) return@registerForActivityResult
        val data = res.data ?: return@registerForActivityResult
        val name = data.getStringExtra("name")?.trim().orEmpty()
        val start = data.getStringExtra("start")?.trim().orEmpty()
        val end = data.getStringExtra("end")?.trim().orEmpty()
        val finalName = name.ifBlank { "TBA ${(System.currentTimeMillis() % 10000)}" }
        val finalStart = start.ifBlank { "TBA" }
        val finalEnd = end.ifBlank { "TBA" }
        saveTrip(finalName, finalStart, finalEnd)
    }


}







