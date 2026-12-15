package com.example.wildlifetracker
//Displays statistics, charts, and overview of observations

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: ObservationViewModel, authViewModel: AuthViewModel) {
    val context = LocalContext.current
    val observations by viewModel.allObservations.collectAsState()

    val wildlifeGreen = Color(0xFFA0B54C)
    val chartGreen = Color(0xFF00966C)
    val lightBackground = Color(0xFFF7F9F2)
    val darkText = Color(0xFF2D3319)

    var observationToDelete by remember { mutableStateOf<ObservationEntity?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // --- CHART & MAP FILTER STATE ---
    var timeFilter by remember { mutableStateOf("All Time") }

    // --- DYNAMIC STATISTICS CALCULATIONS ---
    val totalSightings = observations.size
    val uniqueSpeciesCount = observations.map { it.speciesName.lowercase().trim() }.distinct().size

    // --- NEW: CLOUD SYNC CALCULATIONS ---
    val syncedCount = observations.count { it.isSyncedWithServer }
    val pendingCount = totalSightings - syncedCount

    // --- TIME FILTER LOGIC ---
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val startOfToday = calendar.timeInMillis
    val startOfWeek = startOfToday - (6 * 24 * 60 * 60 * 1000L)

    val filteredObservations = remember(observations, timeFilter) {
        when (timeFilter) {
            "Today" -> observations.filter { it.timestamp >= startOfToday }
            "This Week" -> observations.filter { it.timestamp >= startOfWeek }
            else -> observations
        }
    }

    // --- MAP CAMERA STATE ---
    val sriLankaCenter = LatLng(7.8731, 80.7718)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(sriLankaCenter, 7f)
    }

    // --- CHART DATA ---
    val topSpecies = filteredObservations
        .map { it.speciesName.trim().uppercase() }
        .filter { it.length > 1 }
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }

    val maxSpeciesCount = topSpecies.maxOfOrNull { it.second } ?: 1

    Scaffold(
        modifier = Modifier.background(lightBackground),
        containerColor = lightBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("WildTracker", fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = 1.sp)
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.manualSync()
                        Toast.makeText(context, "Attempting to sync...", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sync Now", tint = Color.White)
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = wildlifeGreen)
            )
        }
    ) { paddingValues ->
        if (observations.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No observations yet.", color = Color.Gray, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { navController.navigate(Screen.Form.route) },
                        colors = ButtonDefaults.buttonColors(containerColor = wildlifeGreen)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Your First Log")
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // --- FIXED HEADER ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { navController.navigate(Screen.Form.route) },
                        modifier = Modifier.height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = wildlifeGreen),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "ADD", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "Dashboard", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = darkText)
                }

                // --- SCROLLABLE CONTENT ---
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. RESTORED 2x2 STATS GRID
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatCard(title = "Total Logs", value = totalSightings.toString(), icon = Icons.AutoMirrored.Filled.List, iconTint = Color(0xFF4285F4), modifier = Modifier.weight(1f))
                                StatCard(title = "Unique Species", value = uniqueSpeciesCount.toString(), icon = Icons.Default.Star, iconTint = wildlifeGreen, modifier = Modifier.weight(1f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatCard(title = "Synced Data", value = syncedCount.toString(), icon = Icons.Default.Done, iconTint = Color(0xFF00966C), modifier = Modifier.weight(1f))
                                StatCard(title = "Pending Data", value = pendingCount.toString(), icon = Icons.Default.Refresh, iconTint = Color(0xFFF4B400), modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // 2. INTEGRATED SIGHTINGS MAP
                    item {
                        Text("Past Record Locations", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = darkText)
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth().height(250.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                GoogleMap(
                                    modifier = Modifier.fillMaxSize(),
                                    cameraPositionState = cameraPositionState
                                ) {
                                    observations.forEach { obs ->
                                        val lat = obs.latitude.toDoubleOrNull()
                                        val lng = obs.longitude.toDoubleOrNull()
                                        if (lat != null && lng != null) {
                                            Marker(
                                                state = MarkerState(position = LatLng(lat, lng)),
                                                title = obs.speciesName.uppercase(),
                                                snippet = "${obs.locationArea} • ${SimpleDateFormat("MMM dd", Locale.US).format(Date(obs.timestamp))}"
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { navController.navigate("map") },
                                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                ) {
                                    Icon(Icons.Default.Place, contentDescription = "Expand", tint = wildlifeGreen)
                                }
                            }
                        }
                    }

                    // 3. BAR CHART (HORIZONTAL SCROLLING)
                    item {
                        val chartScrollState = rememberScrollState()

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Species Trends", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = darkText)
                                Spacer(modifier = Modifier.height(12.dp))

                                // Filter Toggle
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Today", "This Week", "All Time").forEach { filter ->
                                        val isSelected = timeFilter == filter
                                        Box(
                                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (isSelected) wildlifeGreen else Color.LightGray.copy(alpha = 0.3f))
                                                .clickable { timeFilter = filter }.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = filter, color = if (isSelected) Color.White else darkText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                if (topSpecies.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                        Text("No records found for this period.", color = Color.Gray, fontSize = 12.sp)
                                    }
                                } else {
                                    // The Scrollable Chart Area
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(chartScrollState)
                                            .padding(bottom = 8.dp)
                                    ) {
                                        topSpecies.forEach { species ->
                                            val barHeightRatio = species.second.toFloat() / maxSpeciesCount.toFloat()

                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.width(64.dp)
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Bottom,
                                                    modifier = Modifier.height(120.dp)
                                                ) {
                                                    Text(text = species.second.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .width(30.dp)
                                                            .fillMaxHeight(barHeightRatio)
                                                            .background(chartGreen, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                    )
                                                }

                                                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.LightGray))

                                                Text(
                                                    text = species.first,
                                                    fontSize = 9.sp,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(top = 4.dp).fillMaxWidth(),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. RECENT LOGS
                    item {
                        Text("Recent Sightings", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText)
                    }

                    items(observations) { obs ->
                        ObservationCard(
                            observation = obs,
                            wildlifeGreen = wildlifeGreen,
                            darkText = darkText,
                            onViewClick = { navController.navigate("detail/${obs.id}") },
                            onDeleteClick = { observationToDelete = obs }
                        )
                    }
                }
            }
        }

        // Dialogs
        if (observationToDelete != null) {
            AlertDialog(
                onDismissRequest = { observationToDelete = null },
                title = { Text("Delete Log?") },
                text = { Text("Permanently delete '${observationToDelete?.speciesName}'?") },
                confirmButton = { TextButton(onClick = { viewModel.deleteObservation(observationToDelete!!); observationToDelete = null }) { Text("Delete", color = Color.Red) } },
                dismissButton = { TextButton(onClick = { observationToDelete = null }) { Text("Cancel") } }
            )
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Sign Out?") },
                confirmButton = { TextButton(onClick = { authViewModel.logout { navController.navigate(Screen.Login.route) { popUpTo(0) } } }) { Text("Sign Out", color = Color.Red) } },
                dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") } }
            )
        }
    }
}

// --- SUB-COMPONENTS ---
@Composable
fun StatCard(title: String, value: String, icon: ImageVector, iconTint: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(6.dp), color = iconTint.copy(alpha = 0.1f), modifier = Modifier.size(28.dp)) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.padding(6.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, fontSize = 11.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2D3319))
        }
    }
}

@Composable
fun ObservationCard(
    observation: ObservationEntity,
    wildlifeGreen: Color,
    darkText: Color,
    onViewClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = observation.speciesName.uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = darkText
                )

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

            Spacer(modifier = Modifier.height(4.dp))

            Text(text = observation.observationType ?: "Sighting", color = wildlifeGreen, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(8.dp))

            val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US)
            val dateString = sdf.format(Date(observation.timestamp))
            Text(text = dateString, fontSize = 12.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(8.dp))

            if (observation.notes.isNotBlank()) {
                Text(
                    text = observation.notes,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 14.sp,
                    color = darkText
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    if (observation.photoUriPath != null) Text("📷 Photo  ", fontSize = 12.sp, color = Color.Gray)
                    if (observation.audioUriPath != null) Text("🎤 Audio", fontSize = 12.sp, color = Color.Gray)
                }

                Row {
                    IconButton(onClick = onViewClick) {
                        Icon(Icons.Default.Info, contentDescription = "View", tint = wildlifeGreen)
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFD32F2F))
                    }
                }
            }
        }
    }
}