package com.example.travelplanner

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.adapters.DayAdapter
import com.example.travelplanner.databinding.ActivityDaysListBinding
import com.example.travelplanner.repository.DayRepository
import com.google.firebase.auth.FirebaseAuth

class DaysListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDaysListBinding
    private lateinit var dayAdapter: DayAdapter
    private var tripId: String = ""
    private val dayRepository = DayRepository()
    private var ownerId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDaysListBinding.inflate(layoutInflater)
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

        dayAdapter = DayAdapter(this, tripId, ownerId)
        binding.daysRVList.adapter = dayAdapter
        binding.daysRVList.layoutManager = LinearLayoutManager(this).apply {
            orientation = RecyclerView.VERTICAL
        }

        setupPermissionsUi()


        binding.daysBTNBack.setOnClickListener {
            finish()
        }

        loadDays()
    }

    private fun isOwner(): Boolean {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        return currentUid == ownerId
    }

    private fun setupPermissionsUi() {
        if (isOwner()) {
            binding.daysLBLRead.visibility = View.GONE
        } else {
            binding.daysLBLRead.visibility = View.VISIBLE
        }
    }

    private fun loadDays() {
        dayRepository.loadDays(
            ownerId = ownerId,
            tripId = tripId,
            onSuccess = { days ->
                dayAdapter.days = days
                dayAdapter.notifyDataSetChanged()
            },
            onError = { e ->
                Log.e("DAYS", "loadDays failed", e)
                Toast.makeText(this, "Failed loading days", Toast.LENGTH_SHORT).show()
            }
        )
    }


}