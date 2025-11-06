package com.example.weatherappwithfragments

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.weatherappwithfragments.utils.SessionManager
import kotlinx.coroutines.*
import android.content.Context


class SplashActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        sessionManager = SessionManager(this)

        // Check login status immediately in background to avoid blocking
        scope.launch {
            delay(1000) // Short delay for splash visibility
            checkLoginStatus()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        // Use SessionManager to read preferredLanguage (you already added this)
        val sessionManager = com.example.weatherappwithfragments.utils.SessionManager(newBase)
        val lang = sessionManager.preferredLanguage // "en" / "zu" / "af"
        val wrapped = com.example.weatherappwithfragments.utils.LocaleHelper.setLocale(newBase, lang)
        super.attachBaseContext(wrapped)
    }


    private fun checkLoginStatus() {
        val intent = if (sessionManager.isLoggedIn() && sessionManager.isSessionValid()) {
            // User is logged in and session is valid, go to MainActivity
            Intent(this, MainActivity::class.java)
        } else {
            // User is not logged in or session expired, go to Login
            Intent(this, LoginActivity::class.java)
        }
        
        // Add flags to prevent ANR
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        
        // Finish immediately to remove from stack
        finish()
        
        // Cancel scope to clean up
        scope.cancel()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
