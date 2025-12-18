package com.example.appointcare.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.appointcare.ui.theme.AppointCareTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

class SplashScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppointCareTheme {
                SplashScreenContent {
                    // Check if user is already logged in
                    val user = FirebaseAuth.getInstance().currentUser
                    if (user != null) {
                        // User is logged in, go to Dashboard
                        startActivity(Intent(this, DashboardActivity::class.java))
                    } else {
                        // User is not logged in, go to Login
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
                    finish()
                }
            }
        }
    }
}

@Composable
fun SplashScreenContent(onTimeout: () -> Unit) {
    LaunchedEffect (Unit) {
        delay(3000) // 3-second delay
        onTimeout()
    }

    Surface (
        modifier = Modifier.fillMaxSize(),
        color = Color.White // Dark blue background
    ) {
        Column (
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = com.example.appointcare.R.drawable.appointcarenobg),
                contentDescription = "App Logo",
                modifier = Modifier.height(400.dp),
                alignment = Alignment.Center,
                contentScale = ContentScale.Crop,

                )

            Spacer(modifier = Modifier.height(24.dp))

        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    AppointCareTheme {
        SplashScreenContent { }
    }
}