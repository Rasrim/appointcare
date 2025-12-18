package com.example.appointcare.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth

class VerifyEmailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()

        setContent {
            val context = LocalContext.current

            Column (
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Button (onClick = {
                    auth.currentUser?.reload()
                    if (auth.currentUser?.isEmailVerified == true) {
                        context.startActivity(
                            Intent(context, DashboardActivity::class.java)
                        )
                        finish()
                    } else {
                        Toast.makeText(
                            context,
                            "Email not verified yet",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }) {
                    Text("I have verified my email")
                }
            }
        }
    }
}
