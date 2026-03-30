package com.appuiy67ghultra.taskora.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.appuiy67ghultra.taskora.R
import com.appuiy67ghultra.taskora.databinding.ItemTaskBinding
import com.appuiy67ghultra.taskora.model.Task
import com.appuiy67ghultra.taskora.ui.details.TaskDetailsActivity

class TaskAdapter(private var tasks: List<Task>) :
    RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.binding.apply {
            tvTaskTitle.text = task.title
            tvTaskDate.text = task.date
            tvTaskTime.text = task.time
            tvProgressPercent.text = "${task.progress}%"
            taskProgressBar.progress = task.progress

            tvPriorityBadge.text = task.priority
            if (task.priority == "High") {
                tvPriorityBadge.setBackgroundResource(R.drawable.badge_high_priority)
                tvPriorityBadge.setTextColor(ContextCompat.getColor(root.context, R.color.high_priority_text))
            } else {
                tvPriorityBadge.setBackgroundResource(R.drawable.badge_medium_priority)
                tvPriorityBadge.setTextColor(ContextCompat.getColor(root.context, R.color.medium_priority_text))
            }

            ivTaskStatus.setImageResource(if (task.isCompleted) R.drawable.ic_check_circle else R.drawable.ic_circle_outline)
            ivTaskStatus.setColorFilter(ContextCompat.getColor(root.context, task.colorRes))
            
            root.setOnClickListener {
                val intent = Intent(root.context, TaskDetailsActivity::class.java).apply {
                    putExtra("TASK_ID", task.id)
                }
                root.context.startActivity(intent)
            }
        }
    }

    fun updateList(newList: List<Task>) {
        tasks = newList
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = tasks.size
}
