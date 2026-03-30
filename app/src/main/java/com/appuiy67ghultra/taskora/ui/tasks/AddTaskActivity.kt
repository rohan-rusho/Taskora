package com.appuiy67ghultra.taskora.ui.tasks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.appuiy67ghultra.taskora.R
import com.appuiy67ghultra.taskora.databinding.ActivityAddTaskBinding
import com.appuiy67ghultra.taskora.db.AppDatabase
import com.appuiy67ghultra.taskora.model.Task
import com.appuiy67ghultra.taskora.utils.AnimationHelper
import com.appuiy67ghultra.taskora.utils.PreferencesManager
import kotlinx.coroutines.launch
import java.util.*

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding
    private lateinit var prefs: PreferencesManager
    private var selectedDate: String = ""
    private var selectedTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PreferencesManager(this)

        setupUI()
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.etDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                selectedDate = "$day/${month + 1}/$year"
                binding.etDate.setText(selectedDate)
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.etTime.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(this, { _, hour, minute ->
                selectedTime = String.format("%02d:%02d", hour, minute)
                binding.etTime.setText(selectedTime)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }

        binding.btnCreateTask.setOnClickListener {
            AnimationHelper.scaleOnTouch(it)
            saveTask()
        }
    }

    private fun saveTask() {
        val title = binding.etTitle.text.toString().trim()
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show()
            return
        }

        val priority = when (binding.togglePriority.checkedButtonId) {
            R.id.btnHigh -> "High"
            R.id.btnLow -> "Low"
            else -> "Medium"
        }

        val colorRes = when (priority) {
            "High" -> R.color.peach
            "Medium" -> R.color.lavender
            else -> R.color.mint
        }

        val newTask = Task(
            title = title,
            date = selectedDate,
            time = selectedTime,
            priority = priority,
            progress = 0,
            category = "Personal",
            colorRes = colorRes
        )

        lifecycleScope.launch {
            AppDatabase.getDatabase(this@AddTaskActivity).taskDao().insertTask(newTask)
            runOnUiThread {
                Toast.makeText(this@AddTaskActivity, "Task Added", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
