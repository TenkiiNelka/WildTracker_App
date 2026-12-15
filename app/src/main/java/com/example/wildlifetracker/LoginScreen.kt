package com.example.wildlifetracker
//Handles user authentication using email and password

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController, authViewModel: AuthViewModel) {
    val wildlifeGreen = Color(0xFFA0B54C)
    val lightBackground = Color(0xFFF7F9F2)
    val darkText = Color(0xFF2D3319)
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUpMode by remember { mutableStateOf(false) }

    val authError by authViewModel.authError.collectAsState()

    // Show error toast if something goes wrong
    LaunchedEffect(authError) {
        if (authError != null) {
            Toast.makeText(context, authError, Toast.LENGTH_LONG).show()
            authViewModel.clearError()
        }
    }

    // Common styling for text fields
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = wildlifeGreen,
        unfocusedBorderColor = Color.Gray,
        focusedLabelColor = wildlifeGreen,
        focusedTextColor = darkText
    )

    Box(
        modifier = Modifier.fillMaxSize().background(lightBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = wildlifeGreen,
                modifier = Modifier.size(100.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = "App Logo",
                    tint = Color.White,
                    modifier = Modifier.padding(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "WILDLIFE TRACKER",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkText,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Email Field
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Login / Sign Up Button
            Button(
                onClick = {
                    if (isSignUpMode) {
                        authViewModel.signUp(email, password) {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    } else {
                        authViewModel.login(email, password) {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = wildlifeGreen)
            ) {
                Text(
                    text = if (isSignUpMode) "CREATE ACCOUNT" else "SIGN IN",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Toggle Mode Button
            TextButton(onClick = { isSignUpMode = !isSignUpMode }) {
                Text(
                    text = if (isSignUpMode) "Already have an account? Sign In" else "Don't have an account? Sign Up",
                    color = wildlifeGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}