package com.appuiy67ghultra.taskora.ui.tasks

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
import com.appuiy67ghultra.taskora.adapter.TaskAdapter
import com.appuiy67ghultra.taskora.databinding.FragmentTasksBinding
import com.appuiy67ghultra.taskora.db.AppDatabase
import com.appuiy67ghultra.taskora.model.Task
import com.appuiy67ghultra.taskora.utils.PreferencesManager
import com.google.android.material.tabs.TabLayout

class TasksFragment : Fragment() {
    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var prefs: PreferencesManager
    private var allTasks: List<Task> = emptyList()
    private var currentFilter: String = "To Do"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PreferencesManager(requireContext())
        setupUI()
        loadTasks()
    }

    private fun setupUI() {
        updateProfile()

        binding.ivAvatar.setOnClickListener {
            (requireActivity() as? MainActivity)?.navigateToSettings()
        }

        binding.btnSearchIcon.setOnClickListener {
            binding.searchCard.isVisible = !binding.searchCard.isVisible
            if (binding.searchCard.isVisible) {
                binding.etSearch.requestFocus()
            } else {
                binding.etSearch.text.clear()
            }
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                binding.btnClearSearch.isVisible = query.isNotEmpty()
                filterAndSearch(query)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.text.clear()
        }

        binding.fabAddTask.setOnClickListener {
            startActivity(Intent(requireContext(), AddTaskActivity::class.java))
        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentFilter = tab?.text.toString()
                filterAndSearch(binding.etSearch.text.toString().lowercase())
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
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

    private fun loadTasks() {
        AppDatabase.getDatabase(requireContext()).taskDao().getAllTasks().observe(viewLifecycleOwner) { tasks ->
            allTasks = tasks
            filterAndSearch(binding.etSearch.text.toString().lowercase())
        }
    }

    private fun filterAndSearch(query: String) {
        var filtered = when (currentFilter) {
            "Done" -> allTasks.filter { it.isCompleted }
            "In Progress" -> allTasks.filter { !it.isCompleted && it.progress > 0 }
            else -> allTasks.filter { !it.isCompleted && it.progress == 0 }
        }

        if (query.isNotEmpty()) {
            filtered = filtered.filter { it.title.lowercase().contains(query) }
        }
        
        taskAdapter = TaskAdapter(filtered)
        binding.rvTasks.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(requireContext())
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
