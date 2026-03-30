package com.appuiy67ghultra.taskora.ui.schedule

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import coil.transform.CircleCropTransformation
import com.appuiy67ghultra.taskora.MainActivity
import com.appuiy67ghultra.taskora.R
import com.appuiy67ghultra.taskora.adapter.DateAdapter
import com.appuiy67ghultra.taskora.adapter.TimelineAdapter
import com.appuiy67ghultra.taskora.databinding.FragmentScheduleBinding
import com.appuiy67ghultra.taskora.db.AppDatabase
import com.appuiy67ghultra.taskora.model.Task
import com.appuiy67ghultra.taskora.ui.tasks.AddTaskActivity
import com.appuiy67ghultra.taskora.utils.PreferencesManager
import java.text.SimpleDateFormat
import java.util.*

class ScheduleFragment : Fragment() {
    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var timelineAdapter: TimelineAdapter
    private lateinit var dateAdapter: DateAdapter
    private lateinit var prefs: PreferencesManager
    private var allTasks: List<Task> = emptyList()
    private var selectedDate: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PreferencesManager(requireContext())
        setupUI()
        loadTasksAndTimeline()
    }

    private fun setupUI() {
        updateProfile()

        binding.ivAvatar.setOnClickListener {
            (requireActivity() as? MainActivity)?.navigateToSettings()
        }
        
        binding.btnManage.setOnClickListener {
            (requireActivity() as? MainActivity)?.navigateToTasks()
        }

        binding.fabAddSchedule.setOnClickListener {
            startActivity(Intent(requireContext(), AddTaskActivity::class.java))
        }

        binding.btnSearchIcon.setOnClickListener {
            binding.searchCard.isVisible = !binding.searchCard.isVisible
            if (binding.searchCard.isVisible) {
                binding.etSearch.requestFocus()
            } else {
                binding.etSearch.text.clear()
            }
        }

        setupSearch()
        setupDatePicker()
    }

    private fun updateProfile() {
        prefs.profileImageUri?.let {
            binding.ivAvatar.load(Uri.parse(it)) {
                crossfade(true)
                transformations(CircleCropTransformation())
                error(R.drawable.ic_avatar_placeholder)
                placeholder(R.drawable.ic_avatar_placeholder)
            }
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                binding.btnClearSearch.isVisible = query.isNotEmpty()
                filterAndLoadTimeline()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.text.clear()
        }
    }

    private fun setupDatePicker() {
        val dates = mutableListOf<Pair<String, String>>()
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        
        for (i in 0..4) {
            val dateString = dateFormat.format(calendar.time)
            val dayText = dayFormat.format(calendar.time).uppercase()
            dates.add(Pair(dateString, dayText))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        dateAdapter = DateAdapter(dates) { dateString, position ->
            selectedDate = dateString
            filterAndLoadTimeline()
        }
        
        binding.rvDatePicker.apply {
            adapter = dateAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        }

        selectedDate = dates.first().first
        dateAdapter.setSelectedPosition(0)
        
        binding.rvDatePicker.post {
            binding.rvDatePicker.scrollToPosition(0)
        }
    }

    private fun loadTasksAndTimeline() {
        AppDatabase.getDatabase(requireContext()).taskDao().getAllTasks().observe(viewLifecycleOwner) { tasks ->
            allTasks = tasks
            filterAndLoadTimeline()
        }
    }

    private fun filterAndLoadTimeline() {
        val searchQuery = binding.etSearch.text.toString().lowercase()
        
        val filteredTasks = allTasks.filter { task ->
            task.date == selectedDate && 
            (task.title.lowercase().contains(searchQuery) || task.category.lowercase().contains(searchQuery))
        }
        
        timelineAdapter = TimelineAdapter(filteredTasks)
        binding.rvTimeline.apply {
            adapter = timelineAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
        
        try {
            val displayDate = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(
                SimpleDateFormat("d/M/yyyy", Locale.getDefault()).parse(selectedDate) ?: Date()
            )
            binding.tvFocusSubtitle.text = "${filteredTasks.size} tasks scheduled for $displayDate"
        } catch (e: Exception) {
            binding.tvFocusSubtitle.text = "${filteredTasks.size} tasks scheduled"
        }
    }

    override fun onResume() {
        super.onResume()
        updateProfile()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
