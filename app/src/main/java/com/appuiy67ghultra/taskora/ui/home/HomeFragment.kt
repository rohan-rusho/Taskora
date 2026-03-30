package com.appuiy67ghultra.taskora.ui.home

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
import com.appuiy67ghultra.taskora.adapter.ProjectAdapter
import com.appuiy67ghultra.taskora.adapter.TaskAdapter
import com.appuiy67ghultra.taskora.databinding.FragmentHomeBinding
import com.appuiy67ghultra.taskora.db.AppDatabase
import com.appuiy67ghultra.taskora.model.Project
import com.appuiy67ghultra.taskora.model.Task
import com.appuiy67ghultra.taskora.ui.tasks.AddTaskActivity
import com.appuiy67ghultra.taskora.utils.PreferencesManager

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PreferencesManager
    private var allTasks: List<Task> = emptyList()
    private var taskAdapter: TaskAdapter? = null
    private lateinit var projectAdapter: ProjectAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PreferencesManager(requireContext())
        
        setupUI()
        setupRecyclerViews()
        setupSearch()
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

        binding.tvSeeAll.setOnClickListener {
            (requireActivity() as? MainActivity)?.navigateToTasks()
        }

        binding.fabAddTask.setOnClickListener {
            startActivity(Intent(requireContext(), AddTaskActivity::class.java))
        }
    }

    private fun updateProfile() {
        binding.tvGreeting.text = "Hello, ${prefs.userName} 👋"
        prefs.profileImageUri?.let {
            binding.ivAvatar.load(Uri.parse(it)) {
                crossfade(true)
                transformations(CircleCropTransformation())
                error(R.drawable.ic_avatar_placeholder)
                placeholder(R.drawable.ic_avatar_placeholder)
            }
        }
    }

    private fun setupRecyclerViews() {
        val defaultProjects = listOf(
            Project(1, "Study", "Learning & Research", 0, R.color.mint, R.drawable.ic_star),
            Project(2, "Work", "Professional Tasks", 0, R.color.lavender, R.drawable.ic_tasks),
            Project(3, "Personal", "Daily Life", 0, R.color.peach, R.drawable.ic_search),
            Project(4, "Health", "Fitness & Wellness", 0, R.color.mint, R.drawable.ic_health)
        )
        
        projectAdapter = ProjectAdapter(defaultProjects) { _ ->
            (requireActivity() as? MainActivity)?.navigateToTasks()
        }

        binding.rvProjects.apply {
            adapter = projectAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        }

        AppDatabase.getDatabase(requireContext()).taskDao().getAllTasks().observe(viewLifecycleOwner) { tasks ->
            allTasks = tasks
            
            val updatedProjects = defaultProjects.map { project ->
                val count = tasks.count { it.category == project.title }
                project.copy(taskCount = count)
            }
            projectAdapter.updateList(updatedProjects)

            val recentTasks = tasks.reversed().take(10)
            if (taskAdapter == null) {
                taskAdapter = TaskAdapter(recentTasks)
                binding.rvOngoingTasks.adapter = taskAdapter
                binding.rvOngoingTasks.layoutManager = LinearLayoutManager(requireContext())
            } else {
                taskAdapter?.updateList(recentTasks)
            }
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                binding.btnClearSearch.isVisible = query.isNotEmpty()
                filterTasks(query)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.text.clear()
        }
    }

    private fun filterTasks(query: String) {
        val filtered = allTasks.filter { it.title.lowercase().contains(query) }.take(10)
        taskAdapter?.updateList(filtered)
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
