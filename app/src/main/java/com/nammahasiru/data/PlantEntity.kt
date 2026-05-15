package com.nammahasiru.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val speciesName: String,
    val latitude: Double,
    val longitude: Double,
    val photoPath: String,
    val datePlanted: Long,       // epoch millis
    val status: String,          // "Alive", "Dead", "Unknown"
    val lastUpdated: Long        // epoch millis
)
