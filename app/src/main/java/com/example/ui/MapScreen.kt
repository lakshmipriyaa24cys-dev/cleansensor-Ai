package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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

@Composable
fun MapScreen(
    viewModel: GuardianViewModel,
    modifier: Modifier = Modifier
) {
    val currentLatVal by viewModel.currentLat.collectAsState()
    val currentLonVal by viewModel.currentLon.collectAsState()
    val isWalkingVal by viewModel.isTrackingMovement.collectAsState()
    val routeProgressVal by viewModel.walkProgress.collectAsState()
    val routeTypeVal by viewModel.selectedRouteType.collectAsState()
    val currentAqiVal by viewModel.currentAqi.collectAsState()

    val alertsList by viewModel.municipalAlerts.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .testTag("map_screen_root"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. Navigation GPS Telemetry Header ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = "GPS Status",
                        tint = if (isWalkingVal) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GIS Micro-Grid Telemetry",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        )
                        Text(
                            text = String.format("Lat: %.5f, Lon: %.5f", currentLatVal, currentLonVal),
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = if (isWalkingVal) Color(0xFF10B981).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isWalkingVal) Color(0xFF10B981).copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = if (isWalkingVal) "WALKING • 4.5 km/h" else "STANDBY • GPS FIX",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isWalkingVal) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 2. Interactive GIS Canvas Map Window ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            InteractiveGisCanvas(
                userLat = currentLatVal,
                userLon = currentLonVal,
                routeProgress = routeProgressVal,
                selectedRouteType = routeTypeVal,
                isWalking = isWalkingVal,
                municipalAlerts = alertsList,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 3. Route Selector Deck ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(4.dp)
        ) {
            Button(
                onClick = { viewModel.startWalkSimulation("Cleanest Route") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (routeTypeVal == "Cleanest Route" && isWalkingVal) Color(0xFF10B981) 
                                     else if (routeTypeVal == "Cleanest Route") MaterialTheme.colorScheme.primaryContainer 
                                     else Color.Transparent,
                    contentColor = if (routeTypeVal == "Cleanest Route" && isWalkingVal) Color.White 
                                   else if (routeTypeVal == "Cleanest Route") MaterialTheme.colorScheme.onPrimaryContainer 
                                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("route_button_cleanest")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Park, contentDescription = "Park", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cleanest Bypass", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Button(
                onClick = { viewModel.startWalkSimulation("Fastest Route") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (routeTypeVal == "Fastest Route" && isWalkingVal) Color(0xFFEF4444) 
                                     else if (routeTypeVal == "Fastest Route") Color(0xFFFFD2D2) 
                                     else Color.Transparent,
                    contentColor = if (routeTypeVal == "Fastest Route") Color(0xFF7F1D1D) 
                                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("route_button_fastest")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.DirectionsCar, contentDescription = "Car", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Highway Route", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 4. Route Metrics & GPS Simulation Card ---
        GlassmorphicCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isWalkingVal) {
                // Walk in progress layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Simulating active GPS tracking...",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        )
                        Text(
                            text = "Passing $routeTypeVal checkpoints",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        )
                    }

                    Button(
                        onClick = { viewModel.stopWalkSimulation() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("stop_simulation_button")
                    ) {
                        Text("Stop Walk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onError)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Beautiful custom linear progress indicators
                LinearProgressIndicator(
                    progress = { routeProgressVal },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .testTag("simulation_progress_bar"),
                    color = if (routeTypeVal == "Cleanest Route") Color(0xFF10B981) else Color(0xFFEF4444),
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Origin Grid Gate", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text("${(routeProgressVal * 100).toInt()}% completed", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("School Grid Destination", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            } else {
                // Standby Route Comparison layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Route Comparison Analytics",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        )
                        Text(
                            text = "Calculated against current weather & wind",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        )
                    }

                    Button(
                        onClick = { viewModel.startWalkSimulation(routeTypeVal) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("start_simulation_button")
                    ) {
                        Text("Start Walk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Comparison grid comparing metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("GREENWOOD BYPASS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00875A))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Exposure: 18µg dose", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Average AQI: 35 (Good)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text("Length: 2.4 km (15 mins)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }

                    Box(modifier = Modifier.width(1.dp).height(50.dp).background(MaterialTheme.colorScheme.outline).align(Alignment.CenterVertically))
                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text("BROADWAY HIGHWAY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Exposure: 78µg dose", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Average AQI: 145 (Unhealthy)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text("Length: 1.8 km (8 mins)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFC3E6CB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Recommend, contentDescription = "Recommendation", tint = Color(0xFF00875A), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Smart recommendation: Take Greenwood Bypass. Saves up to 74% respiratory particulate inhalation for Asthma profiles.",
                            fontSize = 10.sp,
                            color = Color(0xFF1B5E20),
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }
    }
}
