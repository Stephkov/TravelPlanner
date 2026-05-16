package com.example.travelplanner

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.travelplanner.databinding.ActivityShareTripBinding
import com.example.travelplanner.repository.UserRepository


class ShareTripActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShareTripBinding
    private val userRepository = UserRepository()
    private var tripId: String = ""
    private var ownerId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityShareTripBinding.inflate(layoutInflater)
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


        binding.shareBTNSend.setOnClickListener { doShare() }

        binding.shareETEmail.setOnEditorActionListener { _, _, _ ->
            doShare()
            true
        }
        binding.shareBTNBack.setOnClickListener {
            finish()
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.shareBTNSend.isEnabled = !loading
        binding.shareETEmail.isEnabled = !loading
    }

    private fun doShare() {
        val email = binding.shareETEmail.text?.toString()?.trim().orEmpty()
        if (email.isBlank()) {
            Toast.makeText(this, "Enter email", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)

        userRepository.shareTripWithEmail(
            ownerId = ownerId,
            tripId = tripId,
            email = email,
            onSuccess = {
                setLoading(false)
                Toast.makeText(this, "Shared", Toast.LENGTH_SHORT).show()
                finish()
            },
            onError = { e ->
                setLoading(false)
                Log.e("SHARE", "share failed", e)

                val msg = when (e) {
                    is NoSuchElementException -> "User not found"
                    is IllegalArgumentException -> "Can't share with yourself"
                    is IllegalAccessException -> "Only trip owner can share this trip"
                    else -> "Share failed"
                }

                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )
    }
}