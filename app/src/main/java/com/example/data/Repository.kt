package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Calendar

class GuardianRepository(private val dao: GuardianDao) {

    val healthProfile: Flow<HealthProfile?> = dao.getHealthProfile()
    val allExposureRecords: Flow<List<ExposureRecord>> = dao.getAllExposureRecords()
    val allMunicipalAlerts: Flow<List<MunicipalAlert>> = dao.getAllMunicipalAlerts()
    val allChatMessages: Flow<List<ChatMessage>> = dao.getAllChatMessages()

    init {
        // Automatically seed database with high-fidelity historical data if empty
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Check if profile is empty and initialize it
                val currentProfile = dao.getHealthProfile().firstOrNull()
                if (currentProfile == null) {
                    dao.insertHealthProfile(
                        HealthProfile(
                            id = 1,
                            profileName = "Asthma Mode",
                            description = "High sensitivity to fine particulates (PM2.5) and ozone. Alerts on micro-spikes.",
                            ageGroup = "Adult",
                            alertThreshold = 100
                        )
                    )
                }

                // Seed exposure logs if empty
                val currentRecords = dao.getAllExposureRecords().firstOrNull()
                if (currentRecords.isNullOrEmpty()) {
                    seedExposureLogs()
                }

                // Seed municipal alerts if empty
                val currentAlerts = dao.getAllMunicipalAlerts().firstOrNull()
                if (currentAlerts.isNullOrEmpty()) {
                    seedMunicipalAlerts()
                }

                // Seed initial chatbot welcome message
                val chatLog = dao.getAllChatMessages().firstOrNull()
                if (chatLog.isNullOrEmpty()) {
                    dao.insertChatMessage(
                        ChatMessage(
                            sender = "AI",
                            text = "Hello! I am CleanAir Guardian, your Environmental Health Assistant. I am linked to your simulated ESP32 PM2.5 Bluetooth sensor and real-time GIS micro-grid. How can I help protect your breathing today?",
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun updateHealthProfile(profile: HealthProfile) {
        dao.insertHealthProfile(profile)
    }

    suspend fun addExposureRecord(record: ExposureRecord) {
        dao.insertExposureRecord(record)
    }

    suspend fun clearExposureHistory() {
        dao.clearExposureHistory()
    }

    suspend fun addMunicipalAlert(alert: MunicipalAlert) {
        dao.insertMunicipalAlert(alert)
    }

    suspend fun updateMunicipalAlert(alert: MunicipalAlert) {
        dao.updateMunicipalAlert(alert)
    }

    suspend fun addChatMessage(message: ChatMessage) {
        dao.insertChatMessage(message)
    }

    suspend fun clearChatHistory() {
        dao.clearChatHistory()
        // Re-insert initial message
        dao.insertChatMessage(
            ChatMessage(
                sender = "AI",
                text = "Hello! I am CleanAir Guardian, your Environmental Health Assistant. How can I protect your breathing today?",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    private suspend fun seedExposureLogs() {
        val calendar = Calendar.getInstance()
        // Seed 10 days of historical data
        for (i in 9 downTo 0) {
            calendar.timeInMillis = System.currentTimeMillis()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            
            // Randomly vary values to represent clean routing vs direct route exposure
            val isCleanRoute = i % 2 == 0
            val aqi = if (isCleanRoute) (35..55).random() else (110..145).random()
            val pm25 = aqi * 0.18f + (1..3).random()
            val pm10 = aqi * 0.45f + (2..5).random()
            val co = aqi * 0.008f + 0.1f
            val no2 = aqi * 0.12f + (1..2).random()
            val routeType = if (isCleanRoute) "Cleanest Route" else "Direct Exposure Route"
            val reductionPct = if (isCleanRoute) (35..58).random() else 0
            val placeName = if (isCleanRoute) "Greenwood Boulevard Bypass" else "Central Highway corridor"

            dao.insertExposureRecord(
                ExposureRecord(
                    timestamp = calendar.timeInMillis,
                    aqi = aqi,
                    pm25 = pm25,
                    pm10 = pm10,
                    co = co,
                    no2 = no2,
                    routeType = routeType,
                    exposureReductionPct = reductionPct,
                    placeName = placeName
                )
            )
        }
    }

    private suspend fun seedMunicipalAlerts() {
        val now = System.currentTimeMillis()
        val hour = 3600 * 1000

        dao.insertMunicipalAlert(
            MunicipalAlert(
                title = "Factory Emission Leakage Detected",
                description = "High density industrial VOC plume identified by crowdsourced ESP32 cluster near Metro Industrial Zone.",
                timestamp = now - 12 * hour,
                status = "Active",
                aqi = 345,
                source = "Industrial Plume",
                latitude = 40.7306f,
                longitude = -73.9352f,
                suggestedAction = "Factory Inspection & Emergency Wet Scrubbing",
                beforeAqi = 345,
                afterAqi = 0
            )
        )

        dao.insertMunicipalAlert(
            MunicipalAlert(
                title = "Illegal Garbage Burning Dispersed",
                description = "Open landfill incinerating debris near residential schools. High CO and black carbon detected.",
                timestamp = now - 48 * hour,
                status = "Action Complete",
                aqi = 180,
                source = "Garbage Burning",
                latitude = 40.7128f,
                longitude = -74.0060f,
                suggestedAction = "Garbage Burning Inspection & Fine Issuance",
                responseTimeMin = 45,
                beforeAqi = 180,
                afterAqi = 35
            )
        )

        dao.insertMunicipalAlert(
            MunicipalAlert(
                title = "Excessive PM10 Road Resuspension",
                description = "Heavy dry wind resuspending fine silt near central subway construction excavation site.",
                timestamp = now - 3 * hour,
                status = "Pending Dispatch",
                aqi = 210,
                source = "Heavy Construction",
                latitude = 40.7589f,
                longitude = -73.9851f,
                suggestedAction = "Road Water Spraying & Dust Suppression Sweepers",
                beforeAqi = 210,
                afterAqi = 0
            )
        )
    }
}
