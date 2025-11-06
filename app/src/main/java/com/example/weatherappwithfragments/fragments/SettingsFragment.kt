package com.example.weatherappwithfragments.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.weatherappwithfragments.R
import com.example.weatherappwithfragments.SplashActivity
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.repositories.SavedCityRepository
import com.example.weatherappwithfragments.database.repositories.UserRepository
import com.example.weatherappwithfragments.databinding.FragmentSettingsBinding
import com.example.weatherappwithfragments.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var userRepository: UserRepository
    private lateinit var savedCityRepository: SavedCityRepository

    private val languages = listOf("English", "Zulu", "Afrikaans")
    private val languageCodes = listOf("en", "zu", "af")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)

        sessionManager = SessionManager(requireActivity())
        val database = AppDatabase.getDatabase(requireActivity())
        userRepository = UserRepository(database.userDao())
        savedCityRepository = SavedCityRepository(database.savedCityDao())

        setupUI()
        setupLanguageSpinner()
        loadUserData()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupUI() {
        binding.switchUnits.setOnCheckedChangeListener { _, isChecked ->
            val units = if (isChecked) "fahrenheit" else "celsius"
            updatePreferredUnits(units)
        }

        binding.switchDarkMode.setOnCheckedChangeListener { _, _ ->
            Toast.makeText(requireActivity(), "Dark mode toggle coming soon!", Toast.LENGTH_SHORT).show()
        }

        binding.switchNotifications.setOnCheckedChangeListener { _, _ ->
            Toast.makeText(requireActivity(), "Notifications toggle coming soon!", Toast.LENGTH_SHORT).show()
        }

        binding.btnChangePassword.setOnClickListener {
            Toast.makeText(requireActivity(), "Change password coming soon!", Toast.LENGTH_SHORT).show()
        }

        binding.btnManageCities.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CityManagementFragment())
                .addToBackStack(null)
                .commit()
        }

        // --- LOGOUT ---
        binding.btnLogout.setOnClickListener { logout() }

        // --- DELETE ACCOUNT ---
        binding.btnDeleteAccount.setOnClickListener { confirmDeleteAccount() }
    }

    private fun loadUserData() {
        val userId = sessionManager.getCurrentUserId()
        val userEmail = sessionManager.getCurrentUserEmail()

        if (userId != null && userEmail != null) {
            binding.tvUserEmail.text = userEmail
            binding.tvUserName.text = userEmail.split("@")[0]

            lifecycleScope.launch {
                try {
                    val user = userRepository.getUserById(userId)
                    user?.let {
                        binding.switchUnits.isChecked = it.preferredUnits == "fahrenheit"
                        binding.tvUserName.text = it.displayName.ifEmpty { userEmail.split("@")[0] }
                    }

                    val savedCities = savedCityRepository.getSavedCitiesByUser(userId)
                    savedCities.collect { cities ->
                        binding.tvSavedCitiesCount.text = "${cities.size} cities"
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireActivity(), "Failed to load user data", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            redirectToLogin()
        }
    }

    private fun updatePreferredUnits(units: String) {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            lifecycleScope.launch {
                try {
                    userRepository.updatePreferredUnits(userId, units)
                    Toast.makeText(requireActivity(), "Units updated to ${units.replaceFirstChar { it.uppercase() }}", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(requireActivity(), "Failed to update units", Toast.LENGTH_SHORT).show()
                    binding.switchUnits.isChecked = units == "fahrenheit"
                }
            }
        }
    }

    // -------------------------
    // LOGOUT FUNCTION
    // -------------------------
    private fun logout() {
        sessionManager.clearSession()
        Toast.makeText(requireActivity(), "Logged out successfully", Toast.LENGTH_SHORT).show()
        redirectToLogin()
    }

    // -------------------------
    // DELETE ACCOUNT FUNCTION
    // -------------------------
    private fun confirmDeleteAccount() {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
            .setPositiveButton("Yes") { _, _ ->
                deleteAccount()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteAccount() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            user.delete().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(requireContext(), "Account deleted", Toast.LENGTH_SHORT).show()
                    logout() // Redirect to login after deletion
                } else {
                    Toast.makeText(requireContext(), "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(requireContext(), "No user logged in", Toast.LENGTH_SHORT).show()
        }
    }

    // -------------------------
    // LANGUAGE SPINNER
    // -------------------------
    private fun setupLanguageSpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLanguage.adapter = adapter

        val currentLang = sessionManager.preferredLanguage
        val index = languageCodes.indexOf(currentLang)
        if (index >= 0) binding.spinnerLanguage.setSelection(index)

        binding.spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedCode = languageCodes[position]
                if (selectedCode != sessionManager.preferredLanguage) {
                    sessionManager.preferredLanguage = selectedCode
                    com.example.weatherappwithfragments.utils.LocaleHelper.setLocale(requireActivity(), selectedCode)
                    requireActivity().recreate()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun redirectToLogin() {
        val intent = Intent(requireActivity(), SplashActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }
}
