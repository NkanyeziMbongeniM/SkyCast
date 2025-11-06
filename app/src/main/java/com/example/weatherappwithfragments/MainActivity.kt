package com.example.weatherappwithfragments

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.weatherappwithfragments.databinding.ActivityMainBinding
import com.example.weatherappwithfragments.fragments.FiveDayWeatherFragment
import com.example.weatherappwithfragments.fragments.HomeFragment
import com.example.weatherappwithfragments.fragments.OneDayWeatherFragment
import com.example.weatherappwithfragments.fragments.SettingsFragment
import com.example.weatherappwithfragments.fragments.SearchFragment
import com.example.weatherappwithfragments.fragments.GamificationFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Use view binding for faster inflation
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup navigation listener first to avoid delays
        setupNavigation()

        // Load initial fragment only if no saved state
        if (savedInstanceState == null) {
            // Use commitNow to ensure fragment is attached before returning
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commitNow()
            binding.bottomNavigationView.selectedItemId = R.id.nav_home
        }
    }

    private fun setupNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> replaceFragment(HomeFragment())
                R.id.nav_search -> replaceFragment(SearchFragment())
                R.id.nav_forecast -> replaceFragment(FiveDayWeatherFragment())
                R.id.nav_gamification -> replaceFragment(GamificationFragment())
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment): Boolean {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
        return true
    }
}



