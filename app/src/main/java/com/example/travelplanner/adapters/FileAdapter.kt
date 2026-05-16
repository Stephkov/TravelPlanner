package com.example.travelplanner.adapters

import FileItem
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.databinding.FileItemBinding
import com.example.travelplanner.interfaces.FileCallback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileAdapter(
    var files: List<FileItem> = emptyList()
    ) : RecyclerView.Adapter<FileAdapter.FileViewHolder>() {

        var fileCallback: FileCallback? = null

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
            val binding = FileItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return FileViewHolder(binding)
        }

        override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
            val file = files[position]

            holder.binding.fileLBLName.text = file.name
            holder.binding.fileLBLType.text = file.mimeType
            holder.binding.fileLBLSize.text = formatSize(file.sizeBytes)
            holder.binding.fileLBLDate.text = formatDate(file.createdAt)

            holder.binding.fileCVData.setOnClickListener {
                fileCallback?.onFileClicked(file)
            }
        }

        override fun getItemCount(): Int = files.size

        private fun formatSize(bytes: Long): String {
            if (bytes < 0) return "Unknown size"
            if (bytes < 1024) return "$bytes B"
            if (bytes < 1024 * 1024) return "${bytes / 1024} KB"
            return "${bytes / (1024 * 1024)} MB"
        }

        private fun formatDate(timestamp: Long): String {
            if (timestamp <= 0L) return "Unknown date"
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }

        inner class FileViewHolder(val binding: FileItemBinding) :
            RecyclerView.ViewHolder(binding.root)
    }
