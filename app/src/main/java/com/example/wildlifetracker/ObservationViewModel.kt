package com.example.wildlifetracker
//Manages observation data, connects UI with database and repository
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ObservationViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = WildlifeDatabase.getDatabase(application).observationDao()

    // This now correctly passes the 'application' (Context) to the Repository
    private val repository = ObservationRepository(dao, application)

    val allObservations: StateFlow<List<ObservationEntity>> = dao.getAllObservations()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _editingId = MutableStateFlow<Int?>(null)
    val editingId = _editingId.asStateFlow()

    private val _speciesName = MutableStateFlow("")
    val speciesName = _speciesName.asStateFlow()
    fun updateSpeciesName(name: String) { _speciesName.value = name }

    private val _locationArea = MutableStateFlow("")
    val locationArea = _locationArea.asStateFlow()
    fun updateLocationArea(area: String) { _locationArea.value = area }

    private val _sightingDate = MutableStateFlow(SimpleDateFormat("MM/dd/yyyy", Locale.US).format(Date()))
    val sightingDate = _sightingDate.asStateFlow()
    fun updateSightingDate(date: String) { _sightingDate.value = date }

    private val _latitude = MutableStateFlow("")
    val latitude = _latitude.asStateFlow()
    fun updateLatitude(lat: String) { _latitude.value = lat }

    private val _longitude = MutableStateFlow("")
    val longitude = _longitude.asStateFlow()
    fun updateLongitude(lon: String) { _longitude.value = lon }

    private val _observationType = MutableStateFlow("Sighting")
    val observationType = _observationType.asStateFlow()
    fun updateObservationType(type: String) { _observationType.value = type }

    private val _notes = MutableStateFlow("")
    val notes = _notes.asStateFlow()
    fun updateNotes(newNotes: String) { _notes.value = newNotes }

    private val _photoUri = MutableStateFlow<String?>(null)
    val photoUri = _photoUri.asStateFlow()
    fun updatePhotoUri(uri: String?) { _photoUri.value = uri }

    private val _audioUri = MutableStateFlow<String?>(null)
    val audioUri = _audioUri.asStateFlow()
    fun updateAudioUri(uri: String?) { _audioUri.value = uri }

    // --- THE UPDATED EDIT FUNCTION ---
    // This perfectly matches what ObservationDetailScreen is trying to call
    fun editObservation(observation: ObservationEntity) {
        _editingId.value = observation.id
        _speciesName.value = observation.speciesName
        _locationArea.value = observation.locationArea

        // Format the timestamp back to a readable date string for the form
        val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.US)
        _sightingDate.value = sdf.format(Date(observation.timestamp))

        _latitude.value = observation.latitude
        _longitude.value = observation.longitude
        // Fallback to "Sighting" if it was somehow null in older data
        _observationType.value = observation.observationType ?: "Sighting"
        _notes.value = observation.notes
        _photoUri.value = observation.photoUriPath
        _audioUri.value = observation.audioUriPath
    }

    fun saveObservation() {
        viewModelScope.launch {
            val isEditing = _editingId.value != null
            val timestampToUse = if (isEditing) {
                allObservations.value.find { it.id == _editingId.value }?.timestamp ?: System.currentTimeMillis()
            } else System.currentTimeMillis()

            val newObservation = ObservationEntity(
                id = _editingId.value ?: 0,
                speciesName = _speciesName.value,
                locationArea = _locationArea.value,
                sightingDate = _sightingDate.value,
                latitude = _latitude.value,
                longitude = _longitude.value,
                observationType = _observationType.value,
                notes = _notes.value,
                photoUriPath = _photoUri.value,
                audioUriPath = _audioUri.value,
                timestamp = timestampToUse,
                isSyncedWithServer = false
            )

            if (isEditing) {
                repository.updateObservationLocally(newObservation)
            } else {
                repository.saveObservationLocally(newObservation)
            }

            repository.syncUnsyncedObservations()
            clearForm()
        }
    }

    fun deleteObservation(observation: ObservationEntity) {
        viewModelScope.launch { repository.deleteObservation(observation) }
    }

    fun clearForm() {
        _editingId.value = null
        _speciesName.value = ""
        _locationArea.value = ""
        _sightingDate.value = SimpleDateFormat("MM/dd/yyyy", Locale.US).format(Date())
        _latitude.value = ""
        _longitude.value = ""
        _observationType.value = "Sighting"
        _notes.value = ""
        _photoUri.value = null
        _audioUri.value = null
    }

    fun manualSync() {
        viewModelScope.launch { repository.syncUnsyncedObservations() }
    }
}