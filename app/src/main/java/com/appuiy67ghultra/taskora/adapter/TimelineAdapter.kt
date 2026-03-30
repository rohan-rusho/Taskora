package com.appuiy67ghultra.taskora.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.appuiy67ghultra.taskora.databinding.ItemTimelineBinding
import com.appuiy67ghultra.taskora.model.Task

class TimelineAdapter(private val tasks: List<Task>) :
    RecyclerView.Adapter<TimelineAdapter.TimelineViewHolder>() {

    class TimelineViewHolder(val binding: ItemTimelineBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimelineViewHolder {
        val binding = ItemTimelineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TimelineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TimelineViewHolder, position: Int) {
        val task = tasks[position]
        holder.binding.apply {
            tvTime.text = task.time
            tvTitle.text = task.title
            tvCategory.text = task.category.uppercase()
            tvDuration.text = "45 Minutes" // Dummy duration

            val color = ContextCompat.getColor(root.context, task.colorRes)
            taskCard.setCardBackgroundColor(color)
            
            // Set darker text color for contrast if needed, or stick to the design
            tvTitle.setTextColor(ContextCompat.getColor(root.context, task.colorRes)) // Actually the design shows darker version
        }
    }

    override fun getItemCount(): Int = tasks.size
}
