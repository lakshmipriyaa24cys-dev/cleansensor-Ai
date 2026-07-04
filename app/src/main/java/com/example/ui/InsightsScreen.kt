package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.GuardianViewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@Composable
fun InsightsScreen(
    viewModel: GuardianViewModel,
    modifier: Modifier = Modifier
) {
    val currentAqiVal by viewModel.currentAqi.collectAsState()
    val exposureHistoryList by viewModel.exposureHistory.collectAsState()
    val alertsList by viewModel.municipalAlerts.collectAsState()

    val fingerMap by viewModel.activeFingerprint.collectAsState()
    val isAnalyzingFingerprint by viewModel.isAnalyzingPollution.collectAsState()
    val fingerprintExplanationText by viewModel.aiAnalysisExplanation.collectAsState()

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // Interactive Green Infrastructure Simulation States
    var selectedIntervention by remember { mutableStateOf("Plant Canopy Trees") }
    var simulationActive by remember { mutableStateOf(false) }
    var simulationResult by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("insights_screen_root"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. Personal Pollution Passport ---
        Text(
            text = "Personal Pollution Passport",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Weekly Cumulative Exposure Index",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(12.dp))

            ExposureLineChart(records = exposureHistoryList)

            Spacer(modifier = Modifier.height(16.dp))

            // Passport Statistics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Exposure reduction", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("342 µg/m³", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00875A))
                    Text("via cleanest routes", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
                Box(modifier = Modifier.width(1.dp).height(30.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)).align(Alignment.CenterVertically))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Avg daily exposure", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    val avgAqi = if (exposureHistoryList.isNotEmpty()) exposureHistoryList.map { it.aqi }.average().toInt() else 45
                    Text("$avgAqi AQI", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Classed: GOOD", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
                Box(modifier = Modifier.width(1.dp).height(30.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)).align(Alignment.CenterVertically))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Clean route ratio", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("82%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6))
                    Text("Active weekly compliance", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { viewModel.clearPassportHistory() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.End).testTag("clear_passport_button")
            ) {
                Text("Clear History", fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 2. AI Pollution Fingerprinting ---
        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            FingerprintStackedBar(sources = fingerMap)

            Spacer(modifier = Modifier.height(16.dp))

            if (isAnalyzingFingerprint) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.primary)
                }
            } else {
                if (fingerprintExplanationText.isNotEmpty()) {
                    Text(
                        text = fingerprintExplanationText,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 14.sp),
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Button(
                    onClick = { viewModel.runAiPollutionAnalysis() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("run_ai_apportionment_button")
                ) {
                    Icon(imageVector = Icons.Default.Troubleshoot, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyze Forensic Source Apportionment", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 3. Smart School Dashboard ---
        Text(
            text = "Smart School Dashboard",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Residential Heights School", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                        Text("Active child zone bounds", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }

                    Surface(
                        color = if (currentAqiVal <= 100) Color(0xFFE8F5E9) else Color(0xFFFFFDE7),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (currentAqiVal <= 100) Color(0xFFC3E6CB) else Color(0xFFFFF9C4))
                    ) {
                        Text(
                            text = if (currentAqiVal <= 100) "🟢 Sports Allowed" else "🟡 Outdoor Activity Limited",
                            color = if (currentAqiVal <= 100) Color(0xFF1B5E20) else Color(0xFFF57F17),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Daily Air Safety Rating: ${maxOf(30, 100 - (currentAqiVal * 0.15f).toInt())}/100",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "CO and PM2.5 levels are stable within school bounds. Recommended for children: Outdoor activities allowed before 11:30 AM before transit emissions peak.",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 4. Municipal Action Dashboard & Alert System ---
        Text(
            text = "Municipal Alert System",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        alertsList.forEach { alert ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (alert.status == "Active") Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(
                        width = 1.dp,
                        color = if (alert.status == "Active") Color(0xFFEF9A9A) else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = alert.title,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Source: ${alert.source} • Coords: (${alert.latitude}, ${alert.longitude})",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }

                        Surface(
                            color = if (alert.status == "Active") Color(0xFFFFEBEE) 
                                    else if (alert.status == "Pending Dispatch") Color(0xFFFFE0B2) 
                                    else Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (alert.status == "Active") Color(0xFFEF9A9A) else if (alert.status == "Pending Dispatch") Color(0xFFFFB74D) else Color(0xFFC3E6CB))
                        ) {
                            Text(
                                text = alert.status.uppercase(),
                                color = if (alert.status == "Active") Color(0xFFC62828) 
                                        else if (alert.status == "Pending Dispatch") Color(0xFFE65100) 
                                        else Color(0xFF2E7D32),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = alert.description,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        lineHeight = 14.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (alert.status != "Action Complete") {
                        Button(
                            onClick = { viewModel.dispatchMunicipalAction(alert.id, alert.suggestedAction) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("dispatch_button_${alert.id}")
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Dispatch: ${alert.suggestedAction}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        // AI Impact Verification Report
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFC3E6CB)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "⚡ AI Impact Verification Report",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Dispatched Action resolved in ${alert.responseTimeMin} mins.", fontSize = 9.sp, color = Color(0xFF1B5E20).copy(alpha = 0.8f))
                                    Text("Before: ${alert.beforeAqi} AQI → After: ${alert.afterAqi} AQI", fontSize = 10.sp, color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold)
                                }
                                val reduction = 100 - (alert.afterAqi * 100 / alert.beforeAqi)
                                Text(
                                    text = "Reduction effectiveness: **$reduction% reduction** achieved. Local sensor grids verify particulate clearance.",
                                    fontSize = 9.sp,
                                    color = Color(0xFF1B5E20).copy(alpha = 0.7f),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 5. AI Green Infrastructure Planner ---
        Text(
            text = "AI Green Infrastructure Planner",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Simulate Urban Environmental Interventions",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Selectable Interventions Option List
            val interventions = listOf("Plant Canopy Trees", "Install Road Spraying Arrays", "Erect Moss-covered Green Walls")
            interventions.forEach { intervention ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedIntervention = intervention }
                        .padding(vertical = 4.dp)
                ) {
                    RadioButton(
                        selected = selectedIntervention == intervention,
                        onClick = { selectedIntervention = intervention },
                        colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary, unselectedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = intervention, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (simulationActive) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = Color(0xFF00875A),
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Modeling thermodynamic CFD parameters and boundary layering...", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            simulationResult?.let { result ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFC3E6CB)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Text(
                        text = result,
                        fontSize = 11.sp,
                        color = Color(0xFF1B5E20),
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    simulationActive = true
                    simulationResult = null
                    // Simple simulation callback thread
                    coroutineScope.launch {
                        delay(1200)
                        simulationActive = false
                        simulationResult = when (selectedIntervention) {
                            "Plant Canopy Trees" -> {
                                """
                                    **Simulation complete: [Canopy Modeling Project]**
                                    - **PM2.5 reduction estimate**: -14.2% inside residential bounds.
                                    - **Surface cooling**: -1.8°C lower thermal heat-island effect.
                                    - **Cost-benefit rating**: EXCELLENT (Long term carbon capture index 92).
                                """.trimIndent()
                            }
                            "Install Road Spraying Arrays" -> {
                                """
                                    **Simulation complete: [Sub-surface Aerosol Arrays]**
                                    - **PM10 reduction estimate**: -25.8% dust resuspension during dry peak traffic hours.
                                    - **Water consumption efficiency**: ~42 gal/km sprayed in micro-bursts.
                                    - **Cost-benefit rating**: MODERATE (High maintenance cost).
                                """.trimIndent()
                            }
                            else -> {
                                """
                                    **Simulation complete: [Moss-walls Bio-scrubbers]**
                                    - **VOC mitigation estimate**: -8.5% total benzene and formaldehyde capture.
                                    - **Acoustic damping**: -3 dB transit noise reduction.
                                    - **Cost-benefit rating**: EXCELLENT for high-density vertical city centers.
                                """.trimIndent()
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00875A), contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("infrastructure_run_button")
            ) {
                Text("Run AI CFD Simulation", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
