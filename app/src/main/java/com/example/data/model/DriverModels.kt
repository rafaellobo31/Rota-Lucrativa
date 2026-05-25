package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "earnings")
data class EarningEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val source: String, // Uber, 99, InDrive, Particular, Outros
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val distanceKm: Double? = null,
    val durationMinutes: Int? = null,
    val description: String? = null
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // FUEL, MAINTENANCE, FOOD, VEHICLE_FEE, OUTROS
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val odometerKm: Double? = null,
    val description: String
)

@Entity(tableName = "mileage_logs")
data class MileageLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val startKm: Double,
    val endKm: Double? = null,
    val isWorkdayActive: Boolean = true
)

@Entity(tableName = "rides")
data class RideEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val startLocationName: String,
    val endLocationName: String? = null,
    val distanceKm: Double,
    val valueBrl: Double,
    val isProfitable: Boolean,
    val netProfitPerHourBrl: Double,
    val explanation: String
)
