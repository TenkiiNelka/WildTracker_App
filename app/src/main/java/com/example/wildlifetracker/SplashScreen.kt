package com.example.wildlifetracker
//Checks if user is already logged in and redirects accordingly

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import io.github.jan.supabase.auth.auth // <-- NEW: Supabase Import
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val wildlifeGreen = Color(0xFFA0B54C)

    LaunchedEffect(key1 = true) {
        delay(2500) // Wait for 2.5 seconds

        // --- NEW: Check Supabase for the login session instead of Firebase ---
        val currentUser = SupabaseNetwork.client.auth.currentUserOrNull()
        val destination = if (currentUser != null) Screen.Dashboard.route else Screen.Login.route

        navController.navigate(destination) {
            popUpTo(Screen.Splash.route) { inclusive = true } // Removes splash from back button history
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(wildlifeGreen),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "WILDLIFE TRACKER",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            letterSpacing = 2.sp
        )
    }
}