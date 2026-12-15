package com.example.wildlifetracker

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObservationDetailScreen(
    navController: NavController,
    viewModel: ObservationViewModel,
    observationId: Int
) {
    val context = LocalContext.current
    val observations by viewModel.allObservations.collectAsState()

    // Find the exact observation the user clicked on
    val observation = observations.find { it.id == observationId }

    val wildlifeGreen = Color(0xFFA0B54C)
    val lightBackground = Color(0xFFF7F9F2)
    val darkText = Color(0xFF2D3319)

    // Audio Playback State
    var isPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    // Clean up audio safely if the user leaves the screen while it's playing
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    Scaffold(
        containerColor = lightBackground,
        topBar = {
            TopAppBar(
                title = { Text("Observation Details", fontWeight = FontWeight.Bold, color = darkText) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = darkText)
                    }
                },
                actions = {
                    // --- NEW: THE EDIT BUTTON ---
                    if (observation != null) {
                        IconButton(
                            onClick = {
                                // 1. Load the data into the form state
                                viewModel.editObservation(observation)
                                // 2. Navigate to the form screen
                                navController.navigate("form")
                            }
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Observation", tint = darkText)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = lightBackground)
            )
        }
    ) { paddingValues ->
        // Failsafe in case the observation gets deleted or lost
        if (observation == null) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Observation not found.", color = Color.Gray)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // --- 1. HEADER & META DATA CARD ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = observation.speciesName.uppercase(),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = darkText
                            )
                            // Cloud Sync Status Indicator
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (observation.isSyncedWithServer) Icons.Default.Done else Icons.Default.Refresh,
                                    contentDescription = "Sync Status",
                                    tint = if (observation.isSyncedWithServer) wildlifeGreen else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (observation.isSyncedWithServer) "Synced" else "Pending",
                                    fontSize = 12.sp,
                                    color = if (observation.isSyncedWithServer) wildlifeGreen else Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Formatted Date
                        val sdf = SimpleDateFormat("MMMM dd, yyyy • hh:mm a", Locale.US)
                        val dateString = sdf.format(Date(observation.timestamp))
                        Text(text = dateString, fontSize = 14.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Location Area & GPS Coordinates
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = wildlifeGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = observation.locationArea.ifBlank { "Unknown Area" },
                                    fontWeight = FontWeight.Bold,
                                    color = darkText
                                )
                                if (observation.latitude.isNotBlank() && observation.longitude.isNotBlank()) {
                                    Text(
                                        text = "${observation.latitude}, ${observation.longitude}",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // The Get Directions Button
                                    Button(
                                        onClick = {
                                            val gmmIntentUri = Uri.parse("google.navigation:q=${observation.latitude},${observation.longitude}")
                                            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                            mapIntent.setPackage("com.google.android.apps.maps")

                                            try {
                                                context.startActivity(mapIntent)
                                            } catch (e: Exception) {
                                                val browserUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${observation.latitude},${observation.longitude}")
                                                val browserIntent = Intent(Intent.ACTION_VIEW, browserUri)
                                                context.startActivity(browserIntent)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = wildlifeGreen),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("🗺️ Get Directions", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- 2. FIELD NOTES CARD ---
                if (observation.notes.isNotBlank()) {
                    Text("Field Notes", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = observation.notes,
                            modifier = Modifier.padding(16.dp),
                            fontSize = 16.sp,
                            color = darkText,
                            lineHeight = 24.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // --- 3. MULTIMEDIA SECTION ---
                if (observation.photoUriPath != null || observation.audioUriPath != null) {
                    Text("Attached Media", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Display Photo
                    if (observation.photoUriPath != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            AsyncImage(
                                model = observation.photoUriPath,
                                contentDescription = "Observation Photo",
                                modifier = Modifier.fillMaxWidth().height(250.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    // Audio Playback Button
                    if (observation.audioUriPath != null) {
                        Button(
                            onClick = {
                                if (isPlaying) {
                                    mediaPlayer?.stop()
                                    mediaPlayer?.release()
                                    mediaPlayer = null
                                    isPlaying = false
                                } else {
                                    mediaPlayer = MediaPlayer().apply {
                                        setDataSource(context, Uri.parse(observation.audioUriPath))
                                        prepare()
                                        start()
                                        setOnCompletionListener {
                                            isPlaying = false
                                            release()
                                            mediaPlayer = null
                                        }
                                    }
                                    isPlaying = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = wildlifeGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isPlaying) "⏹ Stop Audio" else "▶️ Play Audio Note",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}