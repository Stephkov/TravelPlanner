package com.example.travelplanner.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.ItineraryActivity
import com.example.travelplanner.databinding.DaysItemBinding
import com.example.travelplanner.model.DayItem

class DayAdapter(
    private val context: Context,
    private val tripId: String,
    private val ownerId: String,

    var days: List<DayItem> = listOf(
        DayItem.Builder()
            .day("No Data Yet..")
            .build()
    )
) :
    RecyclerView.Adapter<DayAdapter.DayViewHolder>() {


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DayViewHolder {
        val binding = DaysItemBinding
            .inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        return DayViewHolder(binding)

    }

    override fun onBindViewHolder(holder: DayAdapter.DayViewHolder, position: Int) {
        val day = days[position]
        val dayNumber = if (day.index > 0) day.index else (position + 1)

        holder.binding.daysLBLTitle.text = "Day $dayNumber"

        holder.binding.daysCVData.setOnClickListener {
            val intent = Intent(context, ItineraryActivity::class.java)
            intent.putExtra("tripId", tripId)
            intent.putExtra("dayId", day.id)
            intent.putExtra("ownerId", ownerId)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = days.size

    inner class DayViewHolder(val binding: DaysItemBinding) :
        RecyclerView.ViewHolder(binding.root) {


    }
}