package com.example.wildlifetracker
//Allows user to enter species, notes, location, and attach media.

import android.Manifest
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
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
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ObservationFormScreen(navController: NavController, viewModel: ObservationViewModel) {
    val context = LocalContext.current
    val wildlifeGreen = Color(0xFFA0B54C)
    val lightBackground = Color(0xFFF7F9F2)
    val darkText = Color(0xFF2D3319)

    // --- STATES ---
    val speciesName by viewModel.speciesName.collectAsState()
    val locationArea by viewModel.locationArea.collectAsState()
    val sightingDate by viewModel.sightingDate.collectAsState()
    val latitude by viewModel.latitude.collectAsState()
    val longitude by viewModel.longitude.collectAsState()
    val observationNotes by viewModel.notes.collectAsState()
    val savedPhotoUri by viewModel.photoUri.collectAsState()
    val audioFilePath by viewModel.audioUri.collectAsState()
    val isEditing by viewModel.editingId.collectAsState()

    // Dropdown state
    var expandedDropdown by remember { mutableStateOf(false) }

    // 25 Districts of Sri Lanka
    val locationOptions = listOf(
        "Ampara", "Anuradhapura", "Badulla", "Batticaloa", "Colombo",
        "Galle", "Gampaha", "Hambantota", "Jaffna", "Kalutara",
        "Kandy", "Kegalle", "Kilinochchi", "Kurunegala", "Mannar",
        "Matale", "Matara", "Moneragala", "Mullaitivu", "Nuwara Eliya",
        "Polonnaruwa", "Puttalam", "Ratnapura", "Trincomalee", "Vavuniya"
    )

    // Camera Result Listener
    val cameraResult = navController.currentBackStackEntry?.savedStateHandle?.getStateFlow<String?>("photo_uri", null)?.collectAsState(initial = null)?.value
    LaunchedEffect(cameraResult) {
        if (cameraResult != null) {
            viewModel.updatePhotoUri(cameraResult)
            navController.currentBackStackEntry?.savedStateHandle?.remove<String>("photo_uri")
        }
    }

    // Audio States
    var isRecording by remember { mutableStateOf(false) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    val micPermissionState = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    var isPlayingPreview by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    // --- NEW: GPS LOCATION STATES ---
    val locationPermissions = rememberMultiplePermissionsState(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Clean up audio if user leaves screen
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
            mediaRecorder?.release()
            mediaRecorder = null
        }
    }

    BackHandler { viewModel.clearForm(); navController.popBackStack() }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = wildlifeGreen, unfocusedBorderColor = Color.LightGray,
        focusedLabelColor = wildlifeGreen, focusedTextColor = darkText
    )

    Scaffold(
        containerColor = lightBackground,
        topBar = {
            TopAppBar(
                title = { Text("WildTracker", fontWeight = FontWeight.Bold, color = darkText) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.clearForm(); navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = darkText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = lightBackground)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            // --- HEADER ---
            Text(if (isEditing != null) "Edit Observation" else "New Observation", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = darkText)
            Text("Enter details of the wildlife sighting.", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))

            // --- MAIN CARD UI ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    OutlinedTextField(
                        value = speciesName, onValueChange = { viewModel.updateSpeciesName(it) },
                        label = { Text("Species Name") }, placeholder = { Text("e.g. Leopard") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Location Dropdown
                    ExposedDropdownMenuBox(
                        expanded = expandedDropdown,
                        onExpandedChange = { expandedDropdown = !expandedDropdown }
                    ) {
                        OutlinedTextField(
                            value = locationArea, onValueChange = {}, readOnly = true,
                            label = { Text("Location Area") }, placeholder = { Text("Select a district...") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(), colors = textFieldColors
                        )
                        ExposedDropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false },
                            modifier = Modifier.heightIn(max = 250.dp)
                        ) {
                            locationOptions.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption) },
                                    onClick = { viewModel.updateLocationArea(selectionOption); expandedDropdown = false }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = sightingDate, onValueChange = { viewModel.updateSightingDate(it) },
                        label = { Text("Sighting Date") }, placeholder = { Text("mm/dd/yyyy") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // --- NEW: GPS AUTO DETECT BUTTON ---
                    Button(
                        onClick = {
                            if (locationPermissions.allPermissionsGranted) {
                                try {
                                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                        if (location != null) {
                                            viewModel.updateLatitude(location.latitude.toString())
                                            viewModel.updateLongitude(location.longitude.toString())
                                            Toast.makeText(context, "Location found!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Location unavailable. Try opening Google Maps first.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                } catch (e: SecurityException) {
                                    Toast.makeText(context, "GPS Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                locationPermissions.launchMultiplePermissionRequest()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = wildlifeGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📍 Auto-Detect GPS Location")
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = latitude, onValueChange = { viewModel.updateLatitude(it) },
                            label = { Text("Latitude") }, modifier = Modifier.weight(1f), singleLine = true, colors = textFieldColors
                        )
                        OutlinedTextField(
                            value = longitude, onValueChange = { viewModel.updateLongitude(it) },
                            label = { Text("Longitude") }, modifier = Modifier.weight(1f), singleLine = true, colors = textFieldColors
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = observationNotes, onValueChange = { viewModel.updateNotes(it) },
                        label = { Text("Observation Notes") }, placeholder = { Text("Describe behavior, health condition...") },
                        modifier = Modifier.fillMaxWidth().height(120.dp), maxLines = 5, colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // --- MEDIA PREVIEWS ---
                    if (savedPhotoUri != null) {
                        AsyncImage(model = savedPhotoUri, contentDescription = "Photo", modifier = Modifier.fillMaxWidth().height(120.dp).padding(bottom = 8.dp), contentScale = ContentScale.Crop)
                    }

                    if (audioFilePath != null && !isRecording) {
                        OutlinedButton(
                            onClick = {
                                if (isPlayingPreview) {
                                    mediaPlayer?.stop()
                                    mediaPlayer?.release()
                                    mediaPlayer = null
                                    isPlayingPreview = false
                                } else {
                                    mediaPlayer = MediaPlayer().apply {
                                        setDataSource(context, Uri.parse(audioFilePath))
                                        prepare()
                                        start()
                                        setOnCompletionListener {
                                            isPlayingPreview = false
                                            release()
                                            mediaPlayer = null
                                        }
                                    }
                                    isPlayingPreview = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = wildlifeGreen)
                        ) {
                            Text(if (isPlayingPreview) "⏹ Stop Playback" else "▶️ Play Audio Note")
                        }
                    }

                    // --- ACTION BUTTONS (Bottom of Card) ---
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {

                        // Camera Emoji Button
                        IconButton(onClick = { navController.navigate(Screen.Media.route) }) {
                            Text("📷", fontSize = 24.sp)
                        }

                        // Audio Emoji Button (Changes to a red circle when recording)
                        IconButton(
                            onClick = {
                                if (!micPermissionState.status.isGranted) {
                                    micPermissionState.launchPermissionRequest()
                                } else {
                                    if (isRecording) {
                                        mediaRecorder?.stop()
                                        mediaRecorder?.release()
                                        mediaRecorder = null
                                        isRecording = false
                                        Toast.makeText(context, "Audio recorded!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        if (isPlayingPreview) {
                                            mediaPlayer?.stop()
                                            mediaPlayer?.release()
                                            mediaPlayer = null
                                            isPlayingPreview = false
                                        }

                                        val audioFile = File(context.cacheDir, "AUDIO_${System.currentTimeMillis()}.mp4")
                                        val audioUri = Uri.fromFile(audioFile)
                                        viewModel.updateAudioUri(audioUri.toString())

                                        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
                                        mediaRecorder?.apply {
                                            setAudioSource(MediaRecorder.AudioSource.MIC)
                                            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                                            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                                            setOutputFile(audioFile.absolutePath)
                                            prepare()
                                            start()
                                        }
                                        isRecording = true
                                    }
                                }
                            }
                        ) {
                            Text(if (isRecording) "🔴" else "🎤", fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        OutlinedButton(
                            onClick = { viewModel.clearForm(); navController.popBackStack() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray)
                        ) { Text("Cancel") }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                if (speciesName.isBlank()) { Toast.makeText(context, "Please enter a species name", Toast.LENGTH_SHORT).show(); return@Button }

                                mediaPlayer?.release()
                                mediaPlayer = null
                                if (isRecording) {
                                    mediaRecorder?.stop()
                                    mediaRecorder?.release()
                                    mediaRecorder = null
                                    isRecording = false
                                }

                                viewModel.saveObservation()
                                Toast.makeText(context, "Observation Saved!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00966C))
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Save", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}