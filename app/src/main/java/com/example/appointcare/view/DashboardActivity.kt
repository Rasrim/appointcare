package com.example.appointcare.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DashboardScreen()
        }
    }
}

@Preview
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser

    // 🔐 Safety check
    if (user == null) {
        LaunchedEffect(Unit) {
            context.startActivity(
                Intent(context, LoginActivity::class.java)
            )
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
            title = {
                Text(
                    text = "AppointCare Dashboard",
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                Text(
                    text = "Logout",
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .clickable {
                            auth.signOut()
                            context.startActivity(
                                Intent(context, LoginActivity::class.java)
                            )
                        },
                    fontWeight = FontWeight.Bold
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )

        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF4F6FA))
                .padding(16.dp)
        ) {

            Text(
                text = "Welcome,",
                fontSize = 18.sp
            )

            Text(
                text = user.email ?: "",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(25.dp))

            /* DASHBOARD CARDS */
            DashboardCard("Book Appointment") {
                // Next: Appointment CRUD
            }

            DashboardCard("Manage Doctors") {
                // Next: Doctor CRUD
            }

            DashboardCard("Patient Records") {
                // Next: Patient CRUD
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardCard(title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
