package com.example.travelplanner

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.travelplanner.databinding.ActivityAddActivityBinding


class AddActivityActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.addActivityBTNSave.setOnClickListener {
            val location = binding.addActivityETLocation.text?.toString()?.trim().orEmpty()

            if (location.isBlank()) {
                Toast.makeText(this, "Please enter activity", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = Intent().apply {
                putExtra("location", location)
            }

            setResult(RESULT_OK, data)
            finish()
        }
        binding.addActivityBTNBack.setOnClickListener {
            finish()
        }
    }
}