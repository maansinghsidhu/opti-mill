package com.northfield.optimill.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "optical_profiles")
data class OpticalProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val displayName: String,
    val relationshipLabel: String,
    val farPdMm: Double,
    val nearPdMm: Double,
    val odMonoPdMm: Double,
    val osMonoPdMm: Double,
    val segmentHeightMm: Double,
    val lensWidthMm: Double,
    val bridgeMm: Double,
    val templeMm: Double,
    val lensHeightMm: Double,
    val readingDistanceMm: Int,
    val rxJson: String,
    val notes: String,
    val updatedAtMillis: Long,
)

@Entity(
    tableName = "measurement_history",
    foreignKeys = [
        ForeignKey(
            entity = OpticalProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("profileId")],
)
data class MeasurementHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long,
    val farPdMm: Double,
    val nearPdMm: Double,
    val odMonoPdMm: Double,
    val osMonoPdMm: Double,
    val segmentHeightMm: Double,
    val frameCode: String,
    val calibrationSource: String,
    val recordedAtMillis: Long,
)
