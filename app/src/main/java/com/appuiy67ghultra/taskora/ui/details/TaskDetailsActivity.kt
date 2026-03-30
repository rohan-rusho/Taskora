package com.appuiy67ghultra.taskora.ui.details

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.appuiy67ghultra.taskora.R
import com.appuiy67ghultra.taskora.databinding.ActivityTaskDetailsBinding
import com.appuiy67ghultra.taskora.db.AppDatabase
import com.appuiy67ghultra.taskora.model.Task
import com.appuiy67ghultra.taskora.utils.AnimationHelper
import com.appuiy67ghultra.taskora.utils.PreferencesManager
import kotlinx.coroutines.launch

class TaskDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailsBinding
    private lateinit var prefs: PreferencesManager
    private var taskId: Int = -1
    private var currentTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PreferencesManager(this)

        taskId = intent.getIntExtra("TASK_ID", -1)
        if (taskId == -1) {
            finish()
            return
        }

        loadTaskDetails()
        setupActions()
    }

    private fun loadTaskDetails() {
        lifecycleScope.launch {
            val task = AppDatabase.getDatabase(this@TaskDetailsActivity).taskDao().getTaskById(taskId)
            currentTask = task
            runOnUiThread {
                task?.let { displayTask(it) }
            }
        }
    }

    private fun displayTask(task: Task) {
        binding.tvTaskTitle.text = task.title
        updateProgressUI(task.progress)
        binding.tvStatusText.text = if (task.isCompleted) "Done" else "In Progress"
        
        // Priority Badge
        binding.tvPriorityBadge.text = task.priority
        if (task.priority == "High") {
            binding.tvPriorityBadge.setTextColor(ContextCompat.getColor(this, R.color.high_priority_text))
            binding.tvPriorityBadge.setBackgroundResource(R.drawable.badge_high_priority)
        } else {
            binding.tvPriorityBadge.setTextColor(ContextCompat.getColor(this, R.color.medium_priority_text))
            binding.tvPriorityBadge.setBackgroundResource(R.drawable.badge_medium_priority)
        }
    }

    private fun updateProgressUI(progress: Int) {
        binding.circularProgress.progress = progress
        binding.tvProgressValue.text = "$progress%"
    }

    private fun setupActions() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnIncreaseProgress.setOnClickListener {
            currentTask?.let {
                if (it.progress < 100) {
                    val newProgress = it.progress + 5
                    currentTask = it.copy(progress = newProgress)
                    updateProgressUI(newProgress)
                    saveTaskUpdate()
                }
            }
        }

        binding.btnDecreaseProgress.setOnClickListener {
            currentTask?.let {
                if (it.progress > 0) {
                    val newProgress = it.progress - 5
                    currentTask = it.copy(progress = newProgress)
                    updateProgressUI(newProgress)
                    saveTaskUpdate()
                }
            }
        }

        binding.btnStatusDropdown.setOnClickListener {
            val statuses = arrayOf("To Do", "In Progress", "Done")
            AlertDialog.Builder(this)
                .setTitle("Select Status")
                .setItems(statuses) { _, which ->
                    val selectedStatus = statuses[which]
                    binding.tvStatusText.text = selectedStatus
                    currentTask = currentTask?.copy(
                        isCompleted = selectedStatus == "Done",
                        progress = if (selectedStatus == "Done") 100 else currentTask?.progress ?: 0
                    )
                    currentTask?.let { 
                        updateProgressUI(it.progress)
                        saveTaskUpdate() 
                    }
                }
                .show()
        }

        binding.btnDeleteTask.setOnClickListener {
            if (prefs.isHapticEnabled) AnimationHelper.vibrate(this)
            showDeleteConfirmation()
        }

        binding.btnEditTask.setOnClickListener {
            if (prefs.isHapticEnabled) AnimationHelper.vibrate(this)
            Toast.makeText(this, "Edit logic would go to AddTaskActivity with intent data", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveTaskUpdate() {
        lifecycleScope.launch {
            currentTask?.let {
                AppDatabase.getDatabase(this@TaskDetailsActivity).taskDao().updateTask(it)
            }
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete this task?")
            .setPositiveButton("Delete") { _, _ ->
                deleteTask()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteTask() {
        lifecycleScope.launch {
            currentTask?.let {
                AppDatabase.getDatabase(this@TaskDetailsActivity).taskDao().deleteTask(it)
                runOnUiThread {
                    Toast.makeText(this@TaskDetailsActivity, "Task Deleted", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}
