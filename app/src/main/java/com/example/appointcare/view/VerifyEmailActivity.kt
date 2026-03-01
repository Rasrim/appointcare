package com.example.appointcare.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

class VerifyEmailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VerifyEmailScreen()
        }
    }
}

@Composable
fun VerifyEmailScreen() {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser

    var isLoading by remember { mutableStateOf(false) }

    Scaffold { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFF0A0F2C))
                .padding(horizontal = 40.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Verify Your Email",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "A verification link has been sent to your email.\nPlease verify before continuing.",
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {

                    if (user == null) {
                        Toast.makeText(context, "User not found", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true

                    user.reload()
                        .addOnSuccessListener {

                            if (user.isEmailVerified) {

                                val intent = Intent(context, DashboardActivity::class.java)
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                context.startActivity(intent)

                                (context as? Activity)?.finish()

                            } else {
                                Toast.makeText(
                                    context,
                                    "Email not verified yet",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            isLoading = false
                        }
                        .addOnFailureListener {
                            Toast.makeText(
                                context,
                                "Error checking verification",
                                Toast.LENGTH_SHORT
                            ).show()
                            isLoading = false
                        }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(50.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text("I Have Verified", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            TextButton(
                onClick = {
                    user?.sendEmailVerification()
                    Toast.makeText(
                        context,
                        "Verification email resent",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                Text("Resend Verification Email", color = Color.Cyan)
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(
                onClick = {
                    auth.signOut()
                    context.startActivity(
                        Intent(context, LoginActivity::class.java)
                    )
                    (context as? Activity)?.finish()
                }
            ) {
                Text("Back to Login", color = Color.LightGray)
            }
        }
    }
}