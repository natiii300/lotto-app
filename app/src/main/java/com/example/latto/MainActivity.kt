package com.example.latto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val auth = FirebaseAuth.getInstance()
        
        setContent {
            var currentScreen by remember { 
                mutableStateOf(if (auth.currentUser != null) "home" else "login") 
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                when (currentScreen) {
                    "login" -> LoginScreen(onLoginSuccess = { currentScreen = "home" })
                    "home" -> HomeScreen(onLogout = { 
                        auth.signOut()
                        currentScreen = "login" 
                    })
                }
            }
        }
    }
}
