package com.example.appointcare.view

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.example.appointcare.model.UserModel
import com.example.appointcare.viewmodel.EditProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import java.util.*

class EditProfileActivity : ComponentActivity() {

    private val viewModel: EditProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        uid?.let { viewModel.getUser(it) }

        setContent {
            EditProfileScreenContainer(
                viewModel = viewModel,
                onBackPressed = { finish() }
            )
        }
    }
}

@Composable
fun EditProfileScreenContainer(
    viewModel: EditProfileViewModel,
    onBackPressed: () -> Unit
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0F2C)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    user?.let {
        EditProfileScreen(
            user = it,
            onBackPressed = onBackPressed,
            onSaveClicked = { updatedUser ->
                viewModel.updateUser(updatedUser) { success ->
                    if (success) {
                        Toast.makeText(
                            context,
                            "Profile updated successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                        (context as? Activity)?.finish()
                    } else {
                        Toast.makeText(
                            context,
                            "Failed to update profile",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    user: UserModel,
    onBackPressed: () -> Unit,
    onSaveClicked: (UserModel) -> Unit
) {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf(user.fullName) }
    var nickname by remember { mutableStateOf(user.nickname ?: "") }
    var dob by remember { mutableStateOf(user.dateOfBirth ?: "") }
    var gender by remember { mutableStateOf(user.gender ?: "") }
    var profileImageUrl by remember { mutableStateOf(user.profileImageUrl) }
    var isSaving by remember { mutableStateOf(false) }

    val genders = listOf("Male", "Female", "Other")

    Scaffold(
        containerColor = Color(0xFF0A0F2C),
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0A0F2C)
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(30.dp))

            // Profile Picture Picker
            Box(contentAlignment = Alignment.BottomEnd) {
                Image(
                    painter = rememberAsyncImagePainter(profileImageUrl ?: ""),
                    contentDescription = "Profile Image",
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color.Gray)
                        .clickable {
                            // Open Image Picker
                            val intent = android.content.Intent()
                                .apply { type = "image/*"; action = android.content.Intent.ACTION_GET_CONTENT }
                            (context as Activity).startActivityForResult(intent, 1001)
                        },
                    contentScale = ContentScale.Crop
                )
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(30.dp)
                        .background(Color(0xFF1E88E5), CircleShape)
                        .padding(4.dp)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            val textFieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.White
            )

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50.dp),
                textStyle = TextStyle(color = Color.White),
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(15.dp))

            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Nickname") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50.dp),
                textStyle = TextStyle(color = Color.White),
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(15.dp))

            OutlinedTextField(
                value = user.email ?: "",
                onValueChange = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50.dp),
                textStyle = TextStyle(color = Color.Gray),
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Date of Birth Picker
            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Date of Birth") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val calendar = Calendar.getInstance()
                        val dialog = DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                dob = "%02d/%02d/%04d".format(dayOfMonth, month + 1, year)
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        )
                        dialog.show()
                    },
                readOnly = true,
                shape = RoundedCornerShape(50.dp),
                textStyle = TextStyle(color = Color.White),
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Gender Selector
            Column {
                Text("Gender", color = Color.White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    genders.forEach { g ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { gender = g }
                        ) {
                            RadioButton(
                                selected = gender == g,
                                onClick = { gender = g },
                                colors = RadioButtonDefaults.colors(selectedColor = Color.White)
                            )
                            Text(g, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    if (fullName.isBlank()) return@Button
                    isSaving = true
                    val updatedUser = user.copy(
                        fullName = fullName,
                        nickname = nickname,
                        dateOfBirth = dob,
                        gender = gender,
                        profileImageUrl = profileImageUrl
                    )
                    onSaveClicked(updatedUser)
                    isSaving = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(50.dp),
                enabled = !isSaving
            ) {
                if (isSaving) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                else Text("Save Changes")
            }
        }
    }
}