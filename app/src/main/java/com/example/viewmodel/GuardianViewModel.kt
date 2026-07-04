package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class GuardianViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GuardianDatabase.getDatabase(application)
    private val repository = GuardianRepository(database.guardianDao())

    // --- Database Flows ---
    val healthProfile: StateFlow<HealthProfile?> = repository.healthProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val exposureHistory: StateFlow<List<ExposureRecord>> = repository.allExposureRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val municipalAlerts: StateFlow<List<MunicipalAlert>> = repository.allMunicipalAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.allChatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Onboarding and Auth State ---
    var onboardingCompleted = MutableStateFlow(false)
    var isAuthenticated = MutableStateFlow(false)
    var authEmail = MutableStateFlow("")
    var authPassword = MutableStateFlow("")
    var authMode = MutableStateFlow("Login") // "Login", "Register", "ForgotPassword"
    var authMessage = MutableStateFlow("")

    // --- Bluetooth ESP32 Simulation State ---
    val bluetoothConnected = MutableStateFlow(true)
    val bluetoothConnecting = MutableStateFlow(false)
    val bluetoothDeviceName = MutableStateFlow("ESP32-CleanAir-04X")
    val bluetoothBattery = MutableStateFlow(87)
    
    // --- Live Sensor Readings (ESP32 Live Buffer) ---
    val pm1_0 = MutableStateFlow(11.4f)
    val pm2_5 = MutableStateFlow(12.8f)
    val pm10 = MutableStateFlow(24.5f)
    val voc = MutableStateFlow(0.12f)
    val co = MutableStateFlow(0.42f)
    val no2 = MutableStateFlow(18.2f)
    
    // --- Weather States ---
    val temperature = MutableStateFlow(24.5f)
    val humidity = MutableStateFlow(62f)
    val windSpeed = MutableStateFlow(12.5f)
    val windDirection = MutableStateFlow("NW")
    val weatherCondition = MutableStateFlow("Partly Cloudy")

    // --- Active GPS Coordinates & Location tracking ---
    // Start at Manhattan coordinate reference
    val currentLat = MutableStateFlow(40.7306f)
    val currentLon = MutableStateFlow(-73.9352f)
    val isTrackingMovement = MutableStateFlow(false)
    val selectedRouteType = MutableStateFlow("Cleanest Route") // "Cleanest Route" or "Fastest Route"
    val walkProgress = MutableStateFlow(0f) // 0.0 to 1.0

    // --- UI Dashboard Calculations ---
    val currentAqi = MutableStateFlow(45)
    val airHealthScore = MutableStateFlow(88) // 0-100 (100 is pristine)
    val emergencyBanner = MutableStateFlow<String?>(null)

    // --- AI Chat Assistant State ---
    val chatInput = MutableStateFlow("")
    val isChatLoading = MutableStateFlow(false)

    // --- AI Analysis Panel State ---
    val isAnalyzingPollution = MutableStateFlow(false)
    val activeFingerprint = MutableStateFlow<Map<String, Float>>(
        mapOf("Traffic" to 42f, "Construction" to 31f, "Garbage Burning" to 17f, "Industry" to 10f)
    )
    val aiAnalysisExplanation = MutableStateFlow("")

    // --- Simulated Route Nodes ---
    private val cleanestRouteCoordinates = listOf(
        Pair(40.7306f, -73.9352f), // Start: Greenwood Park Gate
        Pair(40.7320f, -73.9380f), // Park Walkway
        Pair(40.7342f, -73.9405f), // Greenwood Avenue
        Pair(40.7360f, -73.9420f), // Botanic Gardens Bypass
        Pair(40.7385f, -73.9442f)  // End: Residential Heights School
    )

    private val fastestRouteCoordinates = listOf(
        Pair(40.7306f, -73.9352f), // Start: Broadway Junction (Heavy traffic)
        Pair(40.7335f, -73.9338f), // Central Highway Corridor
        Pair(40.7358f, -73.9320f), // Metro Excavation Pit (Heavy PM10 construction zone)
        Pair(40.7375f, -73.9312f), // Industrial Smelter Overpass
        Pair(40.7385f, -73.9442f)  // End: Residential Heights School
    )

    private var walkSimulationJob: Job? = null
    private var sensorNoiseJob: Job? = null

    init {
        startSensorNoiseSimulation()
        computeAqiAndHealthScore()
    }

    /**
     * Start small random noise fluctuations to make sensor dashboards feel "alive"
     */
    private fun startSensorNoiseSimulation() {
        sensorNoiseJob?.cancel()
        sensorNoiseJob = viewModelScope.launch {
            while (true) {
                delay(3000)
                if (bluetoothConnected.value) {
                    // Slight fluctuations on PM values
                    val noise = (-100..100).random() / 200f
                    val aqiFactor = currentAqi.value / 100f
                    
                    pm1_0.value = maxOf(1.0f, pm1_0.value + noise * 0.5f)
                    pm2_5.value = maxOf(2.0f, pm2_5.value + noise * 0.8f + (aqiFactor * 0.2f))
                    pm10.value = maxOf(4.0f, pm10.value + noise * 1.5f + (aqiFactor * 0.5f))
                    voc.value = maxOf(0.01f, minOf(2.0f, voc.value + noise * 0.01f))
                    co.value = maxOf(0.05f, minOf(5.0f, co.value + noise * 0.02f))
                    no2.value = maxOf(2.0f, minOf(150.0f, no2.value + noise * 0.4f))

                    // Simulated battery drain
                    if ((1..20).random() == 10) {
                        bluetoothBattery.value = maxOf(5, bluetoothBattery.value - 1)
                    }
                    
                    computeAqiAndHealthScore()
                }
            }
        }
    }

    private fun computeAqiAndHealthScore() {
        // Simple standard AQI conversion based on PM2.5 (mock formula)
        val calculatedAqi = (pm2_5.value * 3.5f + co.value * 20f + no2.value * 0.4f).toInt()
        currentAqi.value = maxOf(10, minOf(500, calculatedAqi))

        // Health Score is inverse of AQI scaled beautifully
        val rawScore = 100 - (currentAqi.value * 0.25f).toInt()
        airHealthScore.value = maxOf(5, minOf(100, rawScore))

        // Check for active emergencies based on current values
        if (currentAqi.value > 300) {
            emergencyBanner.value = "EMERGENCY: Extreme Hazardous Air! Industrial VOC Plume Leak detected near your grid."
        } else if (pm10.value > 150f) {
            emergencyBanner.value = "CRITICAL ALERT: Severe PM10 Construction Dust resuspension active. Wear N95 Mask."
        } else if (voc.value > 1.2f) {
            emergencyBanner.value = "GAS ALERT: High VOC Concentration. Move away from roadway vents immediately."
        } else {
            emergencyBanner.value = null
        }
    }

    // --- Authentication Actions ---
    fun performAuthAction() {
        if (authEmail.value.isEmpty() || authPassword.value.isEmpty()) {
            authMessage.value = "Please fill in all credentials."
            return
        }
        viewModelScope.launch {
            authMessage.value = "Authenticating..."
            delay(1000)
            if (authMode.value == "Register") {
                authMessage.value = "Registration Successful! Profile configured."
                authMode.value = "Login"
            } else {
                isAuthenticated.value = true
                authMessage.value = ""
            }
        }
    }

    fun performGoogleLogin() {
        viewModelScope.launch {
            authMessage.value = "Connecting to Google Account..."
            delay(1200)
            isAuthenticated.value = true
            authMessage.value = ""
        }
    }

    fun toggleAuthMode() {
        authMode.value = if (authMode.value == "Login") "Register" else "Login"
        authMessage.value = ""
    }

    // --- Health Profile Actions ---
    fun selectHealthProfile(profileName: String) {
        val (desc, threshold) = when (profileName) {
            "Asthma Mode" -> Pair("High sensitivity to fine particulates (PM2.5) and ozone. Immediate notification of micro-spikes.", 100)
            "Pregnancy Mode" -> Pair("Protects fetal cardiovascular health. Limits carbon monoxide and benzene exposure via clean corridors.", 80)
            "Child Mode" -> Pair("Tailored to higher respiration rates in toddlers. Minimizes ground-level diesel particulates.", 90)
            "Allergy Mode" -> Pair("Shields against coarse dust (PM10) and biological spore resuspension.", 110)
            "Fitness Mode" -> Pair("Dynamic exercise planner. Guides high-ventilation workouts to clean-air valleys.", 120)
            "Senior Citizen Mode" -> Pair("Cardiopulmonary hazard warnings. Guides walking tracks through dense urban forest canopy.", 95)
            "Cycling Mode" -> Pair("Soot emission avoidance mapping. Auto-reroutes around logistics corridors.", 115)
            "Pet Mode" -> Pair("Ground-level toxic dust monitor. Avoids freshly pesticide-treated greenways.", 125)
            else -> Pair("Standard wellness monitoring.", 100)
        }
        viewModelScope.launch {
            repository.updateHealthProfile(
                HealthProfile(
                    id = 1,
                    profileName = profileName,
                    description = desc,
                    ageGroup = "Standard",
                    alertThreshold = threshold
                )
            )
        }
    }

    // --- Bluetooth ESP32 Connection Control ---
    fun toggleBluetoothConnection() {
        if (bluetoothConnected.value) {
            // Disconnect
            bluetoothConnected.value = false
            bluetoothConnecting.value = false
        } else {
            // Connect
            viewModelScope.launch {
                bluetoothConnecting.value = true
                delay(2000) // Simulate searching and handshaking
                bluetoothConnecting.value = false
                bluetoothConnected.value = true
                bluetoothBattery.value = 100 // Fully charged on attach
            }
        }
    }

    // --- GPS Walk Route Simulation Engine ---
    fun startWalkSimulation(routeType: String) {
        selectedRouteType.value = routeType
        walkSimulationJob?.cancel()
        
        val coordinates = if (routeType == "Cleanest Route") cleanestRouteCoordinates else fastestRouteCoordinates
        
        walkSimulationJob = viewModelScope.launch {
            isTrackingMovement.value = true
            walkProgress.value = 0f

            for (i in coordinates.indices) {
                val node = coordinates[i]
                currentLat.value = node.first
                currentLon.value = node.second
                walkProgress.value = i.toFloat() / (coordinates.size - 1)

                // Modify sensor readings dynamically depending on position to simulate geographical pollution pockets!
                if (routeType == "Cleanest Route") {
                    // Park values: Very clean
                    pm2_5.value = (6..12).random().toFloat()
                    pm10.value = (14..22).random().toFloat()
                    co.value = (0.1f + (0..2).random() / 10f)
                    voc.value = 0.05f
                } else {
                    // Highway or Excavation pocket values: Toxic!
                    if (i == 2) { // Subway Excavation node
                        pm2_5.value = (65..95).random().toFloat()
                        pm10.value = (160..210).random().toFloat() // Trigger N95 alert!
                        co.value = 1.8f
                        voc.value = 0.82f
                    } else if (i == 3) { // Smelter Overpass
                        pm2_5.value = (110..145).random().toFloat()
                        pm10.value = (120..150).random().toFloat()
                        co.value = 2.4f
                        voc.value = 1.35f // Trigger VOC alert!
                    } else {
                        pm2_5.value = (35..48).random().toFloat()
                        pm10.value = (50..70).random().toFloat()
                        co.value = 0.9f
                        voc.value = 0.35f
                    }
                }
                
                computeAqiAndHealthScore()
                delay(3000) // wait 3 seconds per simulated node
            }

            // Walk finished! Create and insert real historical ExposureRecord into the Pollution Passport Database!
            val totalAqi = currentAqi.value
            val totalPm25 = pm2_5.value
            val totalPm10 = pm10.value
            val totalCo = co.value
            val totalNo2 = no2.value
            val reduction = if (routeType == "Cleanest Route") (42..65).random() else 0
            val place = if (routeType == "Cleanest Route") "Greenwood Botanical Parklands" else "Broadway Highway Overpass"

            repository.addExposureRecord(
                ExposureRecord(
                    timestamp = System.currentTimeMillis(),
                    aqi = totalAqi,
                    pm25 = totalPm25,
                    pm10 = totalPm10,
                    co = totalCo,
                    no2 = totalNo2,
                    routeType = routeType,
                    exposureReductionPct = reduction,
                    placeName = place
                )
            )

            isTrackingMovement.value = false
            walkProgress.value = 1.0f
        }
    }

    fun stopWalkSimulation() {
        walkSimulationJob?.cancel()
        isTrackingMovement.value = false
        walkProgress.value = 0f
    }

    // --- AI Suggestions & Fingerprinting Analysis ---
    fun runAiPollutionAnalysis() {
        viewModelScope.launch {
            isAnalyzingPollution.value = true
            aiAnalysisExplanation.value = "Analyzing multi-spectral GIS models and crowdsourced ESP32 arrays..."
            delay(1500)

            // Dynamic fingerprint apportionment based on current coordinates / values
            if (currentAqi.value > 150) {
                activeFingerprint.value = mapOf(
                    "Construction" to 48f,
                    "Traffic" to 32f,
                    "Industry" to 14f,
                    "Garbage Burning" to 6f
                )
            } else {
                activeFingerprint.value = mapOf(
                    "Traffic" to 42f,
                    "Construction" to 31f,
                    "Garbage Burning" to 17f,
                    "Industry" to 10f
                )
            }

            val prompt = "Perform a detailed fingerprinting analysis for an AQI of ${currentAqi.value}, PM2.5 of ${pm2_5.value}, PM10 of ${pm10.value}, and VOC of ${voc.value} in Manhattan grid."
            val systemInstruction = "You are a senior environmental health GIS and AI engineer. Provide clear, bulleted, action-driven forensic insights."
            
            val response = GeminiService.generateContent(prompt, systemInstruction)
            aiAnalysisExplanation.value = response
            isAnalyzingPollution.value = false
        }
    }

    // --- AI Chat Assistant Send Action ---
    fun sendChatMessage() {
        val query = chatInput.value.trim()
        if (query.isEmpty()) return

        viewModelScope.launch {
            // Add user message to database
            repository.addChatMessage(
                ChatMessage(sender = "USER", text = query, timestamp = System.currentTimeMillis())
            )
            chatInput.value = ""
            isChatLoading.value = true

            // Formulate standard prompt with rich live telemetry context
            val currentProfileText = healthProfile.value?.profileName ?: "Asthma Mode"
            val telemetryContext = """
                You are CleanAir Guardian, the user's environmental health assistant.
                [TELEMETRY CONTEXT]:
                - User Health Profile: $currentProfileText
                - Current GPS Coordinates: (${currentLat.value}, ${currentLon.value})
                - Simulated ESP32 PM2.5 Sensor: ${pm2_5.value} µg/m³
                - Simulated ESP32 PM10 Sensor: ${pm10.value} µg/m³
                - Simulated ESP32 VOC Level: ${voc.value} ppm
                - Simulated ESP32 CO level: ${co.value} ppm
                - Current Regional AQI: ${currentAqi.value}
                - Air Health Score: ${airHealthScore.value}/100
                - Weather: ${temperature.value}°C, ${humidity.value}% relative humidity, Wind ${windSpeed.value} km/h ${windDirection.value}.
                
                The user asks: "$query"
                Answer conversationally, highly intelligently, and with premium, actionable, personalized scientific context.
            """.trimIndent()

            val response = GeminiService.generateContent(telemetryContext)
            
            // Save AI reply to database
            repository.addChatMessage(
                ChatMessage(sender = "AI", text = response, timestamp = System.currentTimeMillis())
            )
            isChatLoading.value = false
        }
    }

    // --- Clear Chat History ---
    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    // --- Clear Passport History ---
    fun clearPassportHistory() {
        viewModelScope.launch {
            repository.clearExposureHistory()
        }
    }

    // --- Municipal Action Commands ---
    fun dispatchMunicipalAction(alertId: Long, actionName: String) {
        viewModelScope.launch {
            val alerts = repository.allMunicipalAlerts.firstOrNull() ?: return@launch
            val targetAlert = alerts.find { it.id == alertId } ?: return@launch
            
            // Transition alert status
            val updated = targetAlert.copy(
                status = "Action Complete",
                responseTimeMin = (15..45).random(),
                beforeAqi = targetAlert.aqi,
                afterAqi = maxOf(25, (targetAlert.aqi * 0.22f).toInt()) // reduction after water spray / sweeping
            )
            repository.updateMunicipalAlert(updated)

            // Refresh our current regional readings if user is nearby the resolved zone!
            pm2_5.value = 12.0f
            pm10.value = 22.0f
            co.value = 0.35f
            voc.value = 0.08f
            computeAqiAndHealthScore()
        }
    }

    override fun onCleared() {
        super.onCleared()
        sensorNoiseJob?.cancel()
        walkSimulationJob?.cancel()
    }
}
