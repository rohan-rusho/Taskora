package com.appuiy67ghultra.taskora.ui.settings

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.appuiy67ghultra.taskora.databinding.FragmentSettingsBinding
import com.appuiy67ghultra.taskora.db.AppDatabase
import com.appuiy67ghultra.taskora.utils.AnimationHelper
import com.appuiy67ghultra.taskora.utils.PreferencesManager
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PreferencesManager

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            try {
                requireContext().contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            prefs.profileImageUri = uri.toString()
            binding.ivProfile.load(uri) {
                crossfade(true)
                transformations(CircleCropTransformation())
            }
            Toast.makeText(context, "Profile photo updated!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PreferencesManager(requireContext())

        setupProfile()
        setupAppearance()
        setupAccountData()
    }

    private fun setupProfile() {
        binding.etName.setText(prefs.userName)
        
        prefs.profileImageUri?.let {
            binding.ivProfile.load(Uri.parse(it)) {
                crossfade(true)
                transformations(CircleCropTransformation())
            }
        }

        binding.etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                prefs.userName = s.toString()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.ivEditNameIcon.setOnClickListener {
            binding.etName.requestFocus()
            binding.etName.setSelection(binding.etName.text.length)
        }

        binding.tvUserSince.text = prefs.userSince

        binding.fabEditProfile.setOnClickListener {
            if (prefs.isHapticEnabled) AnimationHelper.performHaptic(it)
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    private fun setupAppearance() {
        binding.themeMint.setOnClickListener { updateTheme("mint") }
        binding.themeLavender.setOnClickListener { updateTheme("lavender") }
        binding.themePeach.setOnClickListener { updateTheme("peach") }
        binding.themeGray.setOnClickListener { updateTheme("gray") }
    }

    private fun updateTheme(theme: String) {
        prefs.appTheme = theme
        if (prefs.isHapticEnabled) AnimationHelper.performHaptic(binding.root)
        Toast.makeText(context, "Theme updated to $theme. Please restart the app to see changes.", Toast.LENGTH_LONG).show()
    }

    private fun setupAccountData() {
        binding.switchHaptic.isChecked = prefs.isHapticEnabled
        binding.switchHaptic.setOnCheckedChangeListener { _, isChecked ->
            prefs.isHapticEnabled = isChecked
            if (isChecked) {
                AnimationHelper.vibrate(requireContext())
            }
        }

        binding.btnResetAll.setOnClickListener {
            if (prefs.isHapticEnabled) AnimationHelper.performHaptic(it)
            showResetConfirmation()
        }
    }

    private fun showResetConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to delete all tasks and reset settings? This action cannot be undone.")
            .setPositiveButton("Clear All") { _, _ ->
                clearData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearData() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            db.taskDao().deleteAllTasks()
            
            requireActivity().runOnUiThread {
                Toast.makeText(context, "All data cleared successfully!", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
