package com.example.appointcare.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.lifecycleScope
import com.example.appointcare.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreen : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SplashScreenVisuals()
        }

        lifecycleScope.launch {
            delay(2000)

            val currentUser = FirebaseAuth.getInstance().currentUser

            if (currentUser != null && currentUser.isEmailVerified) {
                // ✅ Go directly to Dashboard
                startActivity(
                    Intent(this@SplashScreen, DashboardActivity::class.java)
                )
            } else {
                // ❌ Not logged in
                startActivity(
                    Intent(this@SplashScreen, LoginActivity::class.java)
                )
            }

            finish()
        }
    }
}

@Composable
fun SplashScreenVisuals() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0A0F2C)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.appointcarenobg),
                contentDescription = "App Logo",
                modifier = Modifier.fillMaxWidth(0.6f),
                contentScale = ContentScale.Fit
            )
        }
    }
}