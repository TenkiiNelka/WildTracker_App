package com.example.wildlifetracker
//Defines the structure of observation data stored in the database.”

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "observations_table")
data class ObservationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val speciesName: String,
    val observationType: String, // Keeping this so we don't break your Dashboard!
    val locationArea: String,    // <-- NEW
    val sightingDate: String,    // <-- NEW
    val latitude: String,        // <-- NEW
    val longitude: String,       // <-- NEW
    val notes: String,
    val photoUriPath: String?,
    val audioUriPath: String?,
    val timestamp: Long,
    val isSyncedWithServer: Boolean = false,
    val userId: String = ""
)