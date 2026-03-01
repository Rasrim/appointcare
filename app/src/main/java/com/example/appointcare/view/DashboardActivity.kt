package com.example.appointcare.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.appointcare.model.AppointmentModel
import com.example.appointcare.model.DoctorModel
import com.example.appointcare.model.UserModel
import com.example.appointcare.ui.theme.AppointCareTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppointCareTheme {
                DashboardScreen()
            }
        }
    }
}

@Composable
fun DashboardScreen() {

    val context = LocalContext.current
    val activity = context as? Activity
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference
    val usersRef = database.child("users")
    val doctorsRef = database.child("doctors")
    val appointmentsRef = database.child("appointments")
    val user = auth.currentUser

    var fullName by remember { mutableStateOf("Loading...") }
    var profilePic by remember { mutableStateOf<String?>(null) }
    var doctors by remember { mutableStateOf(listOf<DoctorModel>()) }
    var notifications by remember { mutableStateOf(listOf<AppointmentModel>()) }
    var showNotifications by remember { mutableStateOf(false) }

    // 🔐 Auth Protection
    if (user == null || !user.isEmailVerified) {
        LaunchedEffect(Unit) {
            val intent = Intent(context, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            context.startActivity(intent)
            activity?.finish()
        }
        return
    }

    // 👤 Fetch User Info
    LaunchedEffect(user.uid) {
        usersRef.child(user.uid).get()
            .addOnSuccessListener { snapshot ->
                val userData = snapshot.getValue(UserModel::class.java)
                fullName = userData?.fullName ?: user.displayName ?: "User"
                profilePic = userData?.profileImageUrl
            }
            .addOnFailureListener {
                fullName = user.displayName ?: "User"
            }
    }

    // 👨‍⚕️ Fetch Doctors
    LaunchedEffect(Unit) {
        doctorsRef.get()
            .addOnSuccessListener { snapshot ->
                val list = mutableListOf<DoctorModel>()
                for (child in snapshot.children) {
                    val doctor = child.getValue(DoctorModel::class.java)
                    if (doctor != null) list.add(doctor)
                }
                doctors = list
            }
            .addOnFailureListener {
                doctors = emptyList()
            }
    }

    // 🔔 Fetch Notifications
    LaunchedEffect(Unit) {
        val uid = user.uid
        appointmentsRef.orderByChild("userId").equalTo(uid).get()
            .addOnSuccessListener { snapshot ->
                val list = mutableListOf<AppointmentModel>()
                for (child in snapshot.children) {
                    val appointment = child.getValue(AppointmentModel::class.java)
                    if (appointment != null) list.add(appointment)
                }
                notifications = list
            }
            .addOnFailureListener {
                notifications = emptyList()
            }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Already in Home tab */ },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )

                // Removed Doctors tab completely

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        activity?.startActivity(Intent(activity, BookAppointmentActivity::class.java))
                    },
                    icon = { Icon(Icons.Default.DateRange, null) },
                    label = { Text("Appointments") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        activity?.startActivity(Intent(activity, ProfileActivity::class.java))
                    },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF4F6FA))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // 👋 Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        activity?.startActivity(Intent(activity, ProfileActivity::class.java))
                    }
                ) {

                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!profilePic.isNullOrEmpty()) {
                            Image(
                                painter = rememberAsyncImagePainter(profilePic),
                                contentDescription = "Profile Pic",
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text("Hello 👋", fontSize = 14.sp, color = Color.Gray)
                        Text(
                            text = fullName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }

                Icon(
                    Icons.Default.Notifications,
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { showNotifications = !showNotifications }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🔔 Notifications Panel
            if (showNotifications) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(12.dp)
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                ) {
                    if (notifications.isEmpty()) {
                        Text("No notifications", fontWeight = FontWeight.Bold)
                    } else {
                        notifications.forEach { appointment ->
                            Text(
                                "${appointment.date} at ${appointment.time}: ${appointment.status} with ${appointment.doctorName}",
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 📘 Book Appointment Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        activity?.startActivity(Intent(activity, BookAppointmentActivity::class.java))
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Book Appointment",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Find doctors & book easily",
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            // 👨‍⚕️ Doctors List
            if (doctors.isNotEmpty()) {

                Text(
                    "Available Doctors",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Show first 2 doctors in a column
                val featuredDoctors = doctors.take(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    featuredDoctors.forEach { doctor ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activity?.startActivity(
                                        Intent(activity, DoctorDetailsActivity::class.java).apply {
                                            putExtra("doctorId", doctor.doctorId)
                                            putExtra("name", doctor.name)
                                            putExtra("specialization", doctor.specialization)
                                            putExtra("experience", doctor.experience)
                                        }
                                    )
                                },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = doctor.name, fontWeight = FontWeight.Bold)
                                Text(text = doctor.specialization)
                                Text(text = doctor.experience)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Show remaining doctors in a horizontal scroll
                val remainingDoctors = doctors.drop(2)
                if (remainingDoctors.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(remainingDoctors) { doctor ->
                            Card(
                                modifier = Modifier
                                    .width(160.dp)
                                    .clickable {
                                        activity?.startActivity(
                                            Intent(activity, DoctorDetailsActivity::class.java).apply {
                                                putExtra("doctorId", doctor.doctorId)
                                                putExtra("name", doctor.name)
                                                putExtra("specialization", doctor.specialization)
                                                putExtra("experience", doctor.experience)
                                            }
                                        )
                                    },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(text = doctor.name, fontWeight = FontWeight.Bold)
                                    Text(text = doctor.specialization)
                                    Text(text = doctor.experience)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}