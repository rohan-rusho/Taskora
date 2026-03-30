package com.appuiy67ghultra.taskora.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.appuiy67ghultra.taskora.databinding.ItemProjectBinding
import com.appuiy67ghultra.taskora.model.Project

class ProjectAdapter(
    private var projects: List<Project>,
    private val onProjectClick: (Project) -> Unit
) : RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder>() {

    class ProjectViewHolder(val binding: ItemProjectBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val binding = ItemProjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        val project = projects[position]
        holder.binding.apply {
            tvProjectTitle.text = project.title
            tvProjectSubtitle.text = project.subtitle
            tvTaskCount.text = "${project.taskCount} TASKS"
            projectCard.setCardBackgroundColor(ContextCompat.getColor(root.context, project.colorRes))
            project.iconRes?.let { ivProjectIcon.setImageResource(it) }
            
            root.setOnClickListener { onProjectClick(project) }
            btnProjectArrow.setOnClickListener { onProjectClick(project) }
        }
    }

    fun updateList(newList: List<Project>) {
        projects = newList
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = projects.size
}
