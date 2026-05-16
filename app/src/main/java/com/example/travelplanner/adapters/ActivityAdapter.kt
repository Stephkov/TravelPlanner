package com.example.travelplanner.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.databinding.ItineraryItemBinding
import com.example.travelplanner.model.ItineraryItem

class ActivityAdapter(
    var activities: List<ItineraryItem> =
        listOf(
            ItineraryItem.Builder().location("No data yet...").build()
        )
) :
    RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ActivityViewHolder {
        val binding = ItineraryItemBinding
            .inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        return ActivityViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ActivityViewHolder,
        position: Int
    ) {
        val activity = activities[position]
        holder.binding.itineraryLBLTitle.text = activity.location


    }


    override fun getItemCount(): Int = activities.size

    inner class ActivityViewHolder(val binding: ItineraryItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}
