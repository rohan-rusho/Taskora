package com.appuiy67ghultra.taskora

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.appuiy67ghultra.taskora.databinding.ActivityMainBinding
import com.appuiy67ghultra.taskora.ui.home.HomeFragment
import com.appuiy67ghultra.taskora.ui.schedule.ScheduleFragment
import com.appuiy67ghultra.taskora.ui.settings.SettingsFragment
import com.appuiy67ghultra.taskora.ui.tasks.TasksFragment

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupBottomNavigation()
    }

    private fun setupViewPager() {
        val fragments = listOf(
            HomeFragment(),
            ScheduleFragment(),
            TasksFragment(),
            SettingsFragment()
        )

        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = fragments.size
            override fun createFragment(position: Int): Fragment = fragments[position]
        }

        binding.viewPager.isUserInputEnabled = true // Enable swipe

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNavigationView.menu.getItem(position).isChecked = true
            }
        })
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> binding.viewPager.currentItem = 0
                R.id.navigation_schedule -> binding.viewPager.currentItem = 1
                R.id.navigation_tasks -> binding.viewPager.currentItem = 2
                R.id.navigation_settings -> binding.viewPager.currentItem = 3
            }
            true
        }
    }

    fun navigateToTasks() {
        binding.viewPager.currentItem = 2
    }

    fun navigateToSettings() {
        binding.viewPager.currentItem = 3
    }
}
