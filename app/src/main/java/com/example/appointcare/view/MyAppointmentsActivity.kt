package com.example.appointcare.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Observer
import com.example.appointcare.model.AppointmentModel
import com.example.appointcare.ui.theme.AppointCareTheme
import com.example.appointcare.viewmodel.AppointmentViewModel
import com.google.firebase.auth.FirebaseAuth

class MyAppointmentsActivity : ComponentActivity() {

    private val viewModel: AppointmentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppointCareTheme {
                MyAppointmentsScreen(
                    viewModel = viewModel,
                    onBackPressed = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAppointmentsScreen(
    viewModel: AppointmentViewModel,
    onBackPressed: () -> Unit
) {

    val userId = FirebaseAuth.getInstance().currentUser?.uid
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current

    var appointments by remember { mutableStateOf<List<AppointmentModel>>(emptyList()) }

    // Observe LiveData manually (No observeAsState needed)
    LaunchedEffect(Unit) {
        viewModel.appointments.observe(lifecycleOwner, Observer { list ->
            appointments = list ?: emptyList()
        })
    }

    LaunchedEffect(userId) {
        userId?.let {
            viewModel.loadUserAppointments(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Appointments") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        if (appointments.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No Appointments Found")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(Color(0xFFF4F6FA))
                    .padding(16.dp)
            ) {
                items(appointments) { appointment ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Doctor: ${appointment.doctorName}",
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Date: ${appointment.date}")
                            Text("Time: ${appointment.time}")
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Status: ${appointment.status}",
                                color = when (appointment.status) {
                                    "Pending" -> Color(0xFFFFA000)
                                    "Approved" -> Color(0xFF2E7D32)
                                    "Cancelled" -> Color.Red
                                    else -> Color.Gray
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}