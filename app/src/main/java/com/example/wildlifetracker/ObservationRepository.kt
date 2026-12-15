package com.example.wildlifetracker

//Acts as a bridge between ViewModel and data sources (Room + backend)

import android.content.Context
import android.net.Uri
import android.util.Log
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class ObservationDto(
    val timestamp: Long,
    val userId: String,
    val speciesName: String,
    val observationType: String,
    val locationArea: String,
    val sightingDate: String,
    val latitude: String,
    val longitude: String,
    val notes: String,
    val photoUrl: String?,
    val audioUrl: String?
)

class ObservationRepository(private val dao: ObservationDao, private val context: Context) {

    private val supabase = SupabaseNetwork.client

    suspend fun saveObservationLocally(observation: ObservationEntity) {
        val userId = supabase.auth.currentUserOrNull()?.id ?: ""
        dao.insertObservation(observation.copy(userId = userId))
    }

    suspend fun updateObservationLocally(observation: ObservationEntity) {
        val userId = supabase.auth.currentUserOrNull()?.id ?: ""
        dao.updateObservation(observation.copy(userId = userId))
    }

    suspend fun deleteObservation(observation: ObservationEntity) {
        dao.deleteObservationById(observation.id)
        try {
            supabase.postgrest["observations"].delete { filter { eq("timestamp", observation.timestamp) } }
            val bucket = supabase.storage.from("media")
            bucket.delete("${observation.timestamp}.jpg")
            bucket.delete("${observation.timestamp}.mp4")
        } catch (e: Exception) { Log.e("CloudSync", "Delete failed: ${e.message}") }
    }

    suspend fun syncUnsyncedObservations() {
        val unsyncedList = dao.getUnsyncedObservations()
        val bucket = supabase.storage.from("media")

        for (obs in unsyncedList) {
            var uploadedPhotoUrl: String? = null
            var uploadedAudioUrl: String? = null

            // --- PHOTO UPLOAD ---
            if (!obs.photoUriPath.isNullOrBlank()) {
                try {
                    val uri = Uri.parse(obs.photoUriPath)
                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        val bytes = withContext(Dispatchers.IO) { inputStream.readBytes() }
                        bucket.upload("${obs.timestamp}.jpg", bytes) { upsert = true }
                        uploadedPhotoUrl = bucket.publicUrl("${obs.timestamp}.jpg")
                    }
                } catch (e: Exception) { Log.e("Supabase", "Photo error: ${e.message}") }
            }

            // --- AUDIO UPLOAD (WITH FAILSAFE) ---
            if (!obs.audioUriPath.isNullOrBlank()) {
                try {
                    val audioPath = obs.audioUriPath
                    // Failsafe: Format raw paths into proper URIs
                    val uri = if (audioPath.startsWith("content://") || audioPath.startsWith("file://")) {
                        Uri.parse(audioPath)
                    } else {
                        Uri.fromFile(File(audioPath))
                    }

                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        val bytes = withContext(Dispatchers.IO) { inputStream.readBytes() }
                        bucket.upload("${obs.timestamp}.mp4", bytes) { upsert = true }
                        uploadedAudioUrl = bucket.publicUrl("${obs.timestamp}.mp4")
                    }
                } catch (e: Exception) { Log.e("Supabase", "Audio error: ${e.message}") }
            }

            // --- DATABASE SYNC ---
            try {
                val dto = ObservationDto(obs.timestamp, obs.userId, obs.speciesName, obs.observationType, obs.locationArea, obs.sightingDate, obs.latitude, obs.longitude, obs.notes, uploadedPhotoUrl, uploadedAudioUrl)
                supabase.postgrest["observations"].upsert(dto)
                dao.markAsSynced(obs.id)
            } catch (e: Exception) { Log.e("Supabase", "DB Sync error: ${e.message}") }
        }
    }
}