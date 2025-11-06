package com.example.weatherappwithfragments

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.weatherappwithfragments.database.AppDatabase
import com.example.weatherappwithfragments.database.entities.User
import com.example.weatherappwithfragments.database.repositories.GamificationDataRepository
import com.example.weatherappwithfragments.database.repositories.UserRepository
import com.example.weatherappwithfragments.databinding.ActivitySignupBinding
import com.example.weatherappwithfragments.utils.PasswordHasher
import com.example.weatherappwithfragments.utils.SessionManager
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var userRepository: UserRepository
    private lateinit var gamificationRepository: GamificationDataRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize database and repositories
        val database = AppDatabase.getDatabase(this)
        userRepository = UserRepository(database.userDao())
        gamificationRepository = GamificationDataRepository(database.gamificationDataDao())
        sessionManager = SessionManager(this)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnSignUp.setOnClickListener {
            attemptSignUp()
        }

        binding.txtLoginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun attemptSignUp() {
        val email = binding.inputEmail.text.toString().trim()
        val password = binding.inputPassword.text.toString()
        val confirmPassword = binding.inputConfirmPassword.text.toString()
        val displayName = binding.inputDisplayName.text.toString().trim()

        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSignUp.isEnabled = false
        binding.progressBar.visibility = android.view.View.VISIBLE

        lifecycleScope.launch {
            try {
                // Check if user already exists
                val existingUser = userRepository.getUserByEmail(email)
                if (existingUser != null) {
                    Toast.makeText(this@SignUpActivity, "An account with this email already exists", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Create new user
                val hashedPassword = PasswordHasher.hashPassword(password)
                val user = User(
                    email = email,
                    passwordHash = hashedPassword,
                    displayName = if (displayName.isNotEmpty()) displayName else email.split("@")[0]
                )

                val userId = userRepository.insertUser(user)
                
                // Create initial gamification data
                val gamificationData = com.example.weatherappwithfragments.database.entities.GamificationData(
                    userId = userId.toInt()
                )
                gamificationRepository.insertGamificationData(gamificationData)

                // Save session
                val rememberMe = binding.checkboxRememberMe.isChecked
                sessionManager.saveUserSession(userId.toInt(), email, rememberMe)

                Toast.makeText(this@SignUpActivity, "Account created successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@SignUpActivity, MainActivity::class.java))
                finish()

            } catch (e: Exception) {
                Toast.makeText(this@SignUpActivity, "Sign up failed. Please try again.", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnSignUp.isEnabled = true
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }
}
