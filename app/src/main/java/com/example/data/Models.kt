package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_profiles")
data class HealthProfile(
    @PrimaryKey val id: Int = 1,
    val profileName: String = "Asthma Mode",
    val description: String = "High sensitivity to fine particulates (PM2.5) and ozone. Immediate notification of micro-spikes.",
    val ageGroup: String = "Adult",
    val alertThreshold: Int = 100
)

@Entity(tableName = "exposure_records")
data class ExposureRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val aqi: Int,
    val pm25: Float,
    val pm10: Float,
    val co: Float,
    val no2: Float,
    val routeType: String = "Cleanest Route", // "Fastest", "Cleanest", "Direct"
    val exposureReductionPct: Int = 0, // percentage reduction achieved by clean routing
    val placeName: String = "Downtown Metro Grid"
)

@Entity(tableName = "municipal_alerts")
data class MunicipalAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val timestamp: Long,
    val status: String, // "Active", "Pending Dispatch", "Action Complete"
    val aqi: Int,
    val source: String, // "Garbage Burning", "Industrial Leak", "Heavy Construction"
    val latitude: Float,
    val longitude: Float,
    val suggestedAction: String,
    val responseTimeMin: Int = 0, // response time once resolved
    val beforeAqi: Int = 0,
    val afterAqi: Int = 0
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
