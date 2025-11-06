package com.example.weatherappwithfragments.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.entities.GamificationData
import com.example.weatherappwithfragments.database.repositories.GamificationDataRepository
import com.example.weatherappwithfragments.databinding.FragmentGamificationBinding
import com.example.weatherappwithfragments.utils.SessionManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class GamificationFragment : Fragment() {

    private var _binding: FragmentGamificationBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var gamificationRepository: GamificationDataRepository
    private lateinit var badgeAdapter: BadgeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGamificationBinding.inflate(inflater, container, false)
        
        // Initialize dependencies
        sessionManager = SessionManager(requireActivity())
        val database = AppDatabase.getDatabase(requireActivity())
        gamificationRepository = GamificationDataRepository(database.gamificationDataDao())
        
        setupUI()
        loadUserProgress()
        
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupUI() {
        setupBadges()
        
        binding.btnCheckWeather.setOnClickListener {
            // Navigate to home to check weather
            parentFragmentManager.beginTransaction()
                .replace(com.example.weatherappwithfragments.R.id.fragment_container, HomeFragment())
                .commit()
        }
    }

    private fun setupBadges() {
        badgeAdapter = BadgeAdapter()
        binding.rvBadges.apply {
            layoutManager = GridLayoutManager(requireActivity(), 2)
            adapter = badgeAdapter
        }
        
        // Initialize badges list
        val badges = listOf(
            Badge("Weather Novice", "Check weather for the first time", 1, false),
            Badge("Daily Checker", "Check weather 7 days in a row", 7, false),
            Badge("Storm Watcher", "Check weather during stormy conditions", 10, false),
            Badge("Temperature Tracker", "Check weather 30 times", 30, false),
            Badge("Weather Expert", "Check weather 100 times", 100, false),
            Badge("SkyCast Master", "Check weather 500 times", 500, false)
        )
        badgeAdapter.submitList(badges)
    }

    private fun loadUserProgress() {
        val userId = sessionManager.getCurrentUserId()
        if (userId != null) {
            lifecycleScope.launch {
                try {
                    val gamificationData = gamificationRepository.getGamificationData(userId)
                    if (gamificationData != null) {
                        updateUI(gamificationData)
                    } else {
                        // Create initial gamification data for user
                        val initialData = GamificationData(
                            userId = userId,
                            points = 0,
                            streakCount = 0,
                            lastCheckDate = 0
                        )
                        gamificationRepository.insertGamificationData(initialData)
                        updateUI(initialData)
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireActivity(), "Failed to load progress", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            // Not logged in
            binding.tvPoints.text = "Please log in to track progress"
            binding.tvStreak.text = "Streak: 0 days"
        }
    }

    private fun updateUI(data: GamificationData) {
        binding.tvPoints.text = "Your Points: ${data.points}"
        binding.tvStreak.text = "Streak: ${data.streakCount} days"
        
        // Update badges based on progress
        val badges = badgeAdapter.currentList().toMutableList()
        badges.forEachIndexed { index, badge ->
            badges[index] = badge.copy(
                unlocked = when (badge.name) {
                    "Weather Novice" -> data.points >= 1
                    "Daily Checker" -> data.streakCount >= 7
                    "Storm Watcher" -> data.points >= 10
                    "Temperature Tracker" -> data.points >= 30
                    "Weather Expert" -> data.points >= 100
                    "SkyCast Master" -> data.points >= 500
                    else -> false
                }
            )
        }
        badgeAdapter.submitList(badges)
    }
}

data class Badge(
    val name: String,
    val description: String,
    val requirement: Int,
    val unlocked: Boolean
)

class BadgeAdapter : RecyclerView.Adapter<BadgeAdapter.BadgeViewHolder>() {
    
    private var badges: List<Badge> = emptyList()
    
    fun submitList(newBadges: List<Badge>) {
        badges = newBadges
        notifyDataSetChanged()
    }
    
    fun currentList(): List<Badge> = badges

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BadgeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return BadgeViewHolder(view)
    }

    override fun onBindViewHolder(holder: BadgeViewHolder, position: Int) {
        holder.bind(badges[position])
    }

    override fun getItemCount(): Int = badges.size

    inner class BadgeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val titleText: android.widget.TextView = view.findViewById(android.R.id.text1)
        private val subtitleText: android.widget.TextView = view.findViewById(android.R.id.text2)

        fun bind(badge: Badge) {
            titleText.text = badge.name
            subtitleText.text = if (badge.unlocked) {
                "✓ Unlocked"
            } else {
                "Requires: ${badge.description}"
            }
            
            // Visual indication of unlocked/locked
            if (badge.unlocked) {
                titleText.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                subtitleText.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            } else {
                titleText.setTextColor(android.graphics.Color.parseColor("#757575"))
                subtitleText.setTextColor(android.graphics.Color.parseColor("#757575"))
            }
        }
    }
}
