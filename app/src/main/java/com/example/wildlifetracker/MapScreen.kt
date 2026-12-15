package com.example.wildlifetracker

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(navController: NavController, viewModel: ObservationViewModel) {
    // 1. Get all your saved observations
    val observations by viewModel.allObservations.collectAsState()

    val darkText = Color(0xFF2D3319)
    val lightBackground = Color(0xFFF7F9F2)

    // 2. Set the default camera to the center of Sri Lanka
    val sriLankaCenter = LatLng(7.8731, 80.7718)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(sriLankaCenter, 7f) // 7f zooms out to see the whole country
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wildlife Map", fontWeight = FontWeight.Bold, color = darkText) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = darkText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = lightBackground)
            )
        }
    ) { paddingValues ->
        // 3. Draw the Full-Screen Map
        GoogleMap(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            cameraPositionState = cameraPositionState
        ) {
            // 4. Loop through all observations and drop pins!
            observations.forEach { obs ->
                // Safely convert the string coordinates into numbers
                val lat = obs.latitude.toDoubleOrNull()
                val lng = obs.longitude.toDoubleOrNull()

                // If this observation has valid coordinates, drop a marker
                if (lat != null && lng != null) {
                    Marker(
                        state = MarkerState(position = LatLng(lat, lng)),
                        title = obs.speciesName.uppercase(),
                        snippet = "${obs.locationArea} • ${obs.sightingDate}"
                    )
                }
            }
        }
    }
}