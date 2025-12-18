package com.example.appointcare.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appointcare.R
import com.example.appointcare.viewmodel.UserViewModel

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LoginBody() }
    }
}

@Preview
@Composable
fun LoginBody() {

    val context = LocalContext.current
    val userViewModel: UserViewModel = viewModel()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(false) }

    val registerText = buildAnnotatedString {
        pushStringAnnotation("REGISTER", "register")
        withStyle(
            SpanStyle(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline
            )
        ) {
            append("If you are new, then Register Here")
        }
        pop()
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFF0A0F2C))
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(160.dp))

            Text("Login", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(30.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                leadingIcon = {
                    Icon(painterResource(R.drawable.baseline_person_24), null, tint = Color.White)
                },
                placeholder = { Text("Email", color = Color.White) },
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(color = Color.White)
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                trailingIcon = {
                    IconButton(onClick = { visibility = !visibility }) {
                        Icon(
                            painter = if (visibility)
                                painterResource(R.drawable.outline_visibility_24)
                            else painterResource(R.drawable.baseline_visibility_off_24),
                            null, tint = Color.White
                        )
                    }
                },
                visualTransformation =
                    if (visibility) VisualTransformation.None
                    else PasswordVisualTransformation(),
                placeholder = { Text("Password", color = Color.White) },
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(color = Color.White)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                "Forgot Password?",
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable {
                        context.startActivity(
                            Intent(context, ForgetPasswordActivity::class.java)
                        )
                    }
            )

            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Fill all fields", Toast.LENGTH_SHORT).show()
                    } else {
                        userViewModel.login(email, password) { success, msg ->
                            if (success) {
                                context.startActivity(
                                    Intent(context, DashboardActivity::class.java)
                                )
                            } else {
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(55.dp),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text("LOGIN")
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = registerText,
                modifier = Modifier.clickable {
                    context.startActivity(
                        Intent(context, RegisterActivity::class.java)
                    )
                }
            )
        }
    }
}