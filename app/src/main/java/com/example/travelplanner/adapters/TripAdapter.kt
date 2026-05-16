package com.example.travelplanner.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.databinding.TripItemBinding
import com.example.travelplanner.model.TripItem
import com.example.travelplanner.TripMenuActivity

class TripAdapter(
    private val context: Context,
    var trips: List<TripItem> = emptyList()
) :
    RecyclerView.Adapter<TripAdapter.TripViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int


    ): TripViewHolder {
        val binding = TripItemBinding
            .inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        return TripViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TripViewHolder, position: Int) {
        val trip = trips[position]

        holder.binding.tripLBLTitle.text = trip.name
        holder.binding.tripLBLDates.text = "${trip.startDate} - ${trip.endDate}"

        holder.binding.tripCVData.setOnClickListener {
            val intent = Intent(context, TripMenuActivity::class.java)
            intent.putExtra("tripId", trip.id)
            intent.putExtra("ownerId", trip.ownerId)
            context.startActivity(intent)
        }
    }


    override fun getItemCount(): Int = trips.size


    inner class TripViewHolder(val binding: TripItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}