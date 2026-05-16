package com.example.travelplanner

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.travelplanner.databinding.ActivityAddTripBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTripActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTripBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTripBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.addTripETStart.setOnClickListener {
            showDatePicker { date ->
                binding.addTripETStart.setText(date)
            }
        }

        binding.addTripETEnd.setOnClickListener {
            showDatePicker { date ->
                binding.addTripETEnd.setText(date)
            }
        }

        binding.addTripBTNSave.setOnClickListener {
            saveTrip()
        }

        binding.addTripBTNBack.setOnClickListener {
            finish()
        }
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()

        val dialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val date = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    dayOfMonth,
                    month + 1,
                    year
                )

                onDateSelected(date)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        dialog.show()
    }

    private fun saveTrip() {
        val name = binding.addTripETName.text?.toString()?.trim().orEmpty()
        val start = binding.addTripETStart.text?.toString()?.trim().orEmpty()
        val end = binding.addTripETEnd.text?.toString()?.trim().orEmpty()

        clearErrors()

        if (!validateInput(name, start, end)) {
            return
        }

        val data = Intent().apply {
            putExtra("name", name)
            putExtra("start", start)
            putExtra("end", end)
        }

        setResult(RESULT_OK, data)
        finish()
    }

    private fun validateInput(
        name: String,
        start: String,
        end: String
    ): Boolean {
        var isValid = true

        if (name.isBlank()) {
            binding.addTripTILName.error = "Trip name is required"
            isValid = false
        }

        if (start.isBlank()) {
            binding.addTripTILStart.error = "Start date is required"
            isValid = false
        }

        if (end.isBlank()) {
            binding.addTripTILEnd.error = "End date is required"
            isValid = false
        }

        if (!isValid) return false

        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formatter.isLenient = false

        val startDate = try {
            formatter.parse(start)
        } catch (_: Exception) {
            null
        }

        val endDate = try {
            formatter.parse(end)
        } catch (_: Exception) {
            null
        }

        if (startDate == null) {
            binding.addTripTILStart.error = "Use format dd/MM/yyyy"
            isValid = false
        }

        if (endDate == null) {
            binding.addTripTILEnd.error = "Use format dd/MM/yyyy"
            isValid = false
        }

        if (!isValid) return false

        if (endDate!!.before(startDate)) {
            binding.addTripTILEnd.error = "End date can't be before start date"
            isValid = false
        }

        return isValid
    }

    private fun clearErrors() {
        binding.addTripTILName.error = null
        binding.addTripTILStart.error = null
        binding.addTripTILEnd.error = null
    }
}