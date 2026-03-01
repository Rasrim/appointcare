package com.example.appointcare.view


import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appointcare.model.AppointmentModel
import com.example.appointcare.model.DoctorModel
import com.example.appointcare.viewmodel.AppointmentViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.*

class BookAppointmentActivity : ComponentActivity() {

    private val viewModel: AppointmentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                BookAppointmentScreen(viewModel = viewModel, onBackPressed = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookAppointmentScreen(
    viewModel: AppointmentViewModel,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference.child("doctors")

    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf("") }
    var selectedDoctor by remember { mutableStateOf<DoctorModel?>(null) }
    var doctors by remember { mutableStateOf(listOf<DoctorModel>()) }
    var isLoading by remember { mutableStateOf(false) }
    var doctorDropdownExpanded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val calendar = Calendar.getInstance()
    val timeSlots = listOf(
        "09:00 AM", "10:00 AM", "11:00 AM",
        "01:00 PM", "02:00 PM", "03:00 PM"
    )

    // Fetch doctors from Firebase
    LaunchedEffect(Unit) {
        database.get().addOnSuccessListener { snapshot ->
            val list = mutableListOf<DoctorModel>()
            for (child in snapshot.children) {
                val doctor = child.getValue(DoctorModel::class.java)
                if (doctor != null) list.add(doctor)
            }
            doctors = list
        }.addOnFailureListener {
            doctors = emptyList()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Appointment") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .background(Color(0xFFF4F6FA))
                .padding(16.dp)
        ) {
            // 1️⃣ Doctor Dropdown
            Text("Select Doctor", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Box {
                OutlinedTextField(
                    value = selectedDoctor?.let { "${it.name} - ${it.specialization}" } ?: "",
                    onValueChange = {},
                    placeholder = { Text("Select a Doctor") },
                    readOnly = true,
                    trailingIcon = {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                DropdownMenu(
                    expanded = doctorDropdownExpanded,
                    onDismissRequest = { doctorDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (doctors.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No doctors available") },
                            onClick = { doctorDropdownExpanded = false }
                        )
                    } else {
                        doctors.forEach { doctor ->
                            DropdownMenuItem(
                                text = { Text("${doctor.name} - ${doctor.specialization}") },
                                onClick = {
                                    selectedDoctor = doctor
                                    doctorDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { doctorDropdownExpanded = true }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

// 2️⃣ Select Date Manually
            Text("Enter Date (yyyy-mm-dd)", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = selectedDate,
                onValueChange = { input ->
                    // Optional: basic validation to allow only digits and hyphens
                    if (input.matches(Regex("[0-9-]*"))) {
                        selectedDate = input
                    }
                },
                placeholder = { Text("e.g., 2026-02-28") },
                readOnly = false,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 3️⃣ Select Time
            Text("Select Time", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            timeSlots.forEach { time ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selectedTime == time,
                            onClick = { selectedTime = time }
                        )
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedTime == time,
                        onClick = { selectedTime = time }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(time)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4️⃣ Problem Description
            Text("Describe Problem", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = problem,
                onValueChange = { problem = it },
                placeholder = { Text("Write your symptoms...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))

            // 5️⃣ Submit Button
            Button(
                onClick = {
                    if (selectedDoctor == null || selectedDate.isBlank() || selectedTime.isBlank() || problem.isBlank()) {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val user = auth.currentUser
                    if (user == null) {
                        Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true

                    val appointment = AppointmentModel(
                        appointmentId = "",
                        userId = user.uid,
                        doctorName = selectedDoctor!!.name,
                        date = selectedDate,
                        time = selectedTime,
                        status = "Booked",
                        problem = problem
                    )

                    viewModel.bookAppointment(appointment) { success ->
                        isLoading = false
                        if (success) {
                            Toast.makeText(context, "Appointment booked successfully!", Toast.LENGTH_LONG).show()
                            onBackPressed()
                        } else {
                            Toast.makeText(context, "Failed to book appointment", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White)
                else Text("Send Appointment")
            }
        }
    }
}