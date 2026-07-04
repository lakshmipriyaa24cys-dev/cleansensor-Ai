package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.GuardianViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: GuardianViewModel,
    modifier: Modifier = Modifier
) {
    val currentAqiVal by viewModel.currentAqi.collectAsState()
    val healthScoreVal by viewModel.airHealthScore.collectAsState()
    val emergencyMsg by viewModel.emergencyBanner.collectAsState()

    val bluetoothOn by viewModel.bluetoothConnected.collectAsState()
    val bluetoothConnectingVal by viewModel.bluetoothConnecting.collectAsState()
    val batteryPct by viewModel.bluetoothBattery.collectAsState()

    val pm1_0Val by viewModel.pm1_0.collectAsState()
    val pm2_5Val by viewModel.pm2_5.collectAsState()
    val pm10Val by viewModel.pm10.collectAsState()
    val vocVal by viewModel.voc.collectAsState()
    val coVal by viewModel.co.collectAsState()
    val no2Val by viewModel.no2.collectAsState()

    val tempVal by viewModel.temperature.collectAsState()
    val humVal by viewModel.humidity.collectAsState()
    val windVal by viewModel.windSpeed.collectAsState()
    val windDirVal by viewModel.windDirection.collectAsState()
    val weatherCond by viewModel.weatherCondition.collectAsState()

    val activeProfile by viewModel.healthProfile.collectAsState()

    val scrollState = rememberScrollState()

    // Base background brush using active AQI color for beautiful ambient context
    val aqiColor = getAqiColor(currentAqiVal)
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            aqiColor.copy(alpha = 0.08f),
            MaterialTheme.colorScheme.background
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("dashboard_screen_root"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. Dynamic Emergency Banner ---
        AnimatedVisibility(
            visible = emergencyMsg != null,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) {
            emergencyMsg?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF991B1B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .border(1.dp, Color.Red, RoundedCornerShape(16.dp))
                        .testTag("emergency_alert_banner"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Emergency",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = msg,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // --- 2. Title Header Area ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CleanAir Guardian",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = 0.5.sp
                    )
                )
                val dateFormat = SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault())
                Text(
                    text = dateFormat.format(Date()),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            // Simulated profile avatar or status indicator (Sleek Theme JD style)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "JD",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 3. Core Gauge Card ---
        GlassmorphicCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                AqiCircularGauge(aqi = currentAqiVal)

                Column(
                    modifier = Modifier.padding(start = 12.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Health Score",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            letterSpacing = 1.sp
                        )
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$healthScoreVal",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = getAqiColor(currentAqiVal)
                            )
                        )
                        Text(
                            text = "/100",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)),
                            modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Safety recommendation:",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    )
                    val recText = when {
                        currentAqiVal <= 50 -> "Excellent air quality. Enjoy natural aeration and high intensity workouts."
                        currentAqiVal <= 100 -> "Acceptable breathing index. Keep a standard filter active if sensitive."
                        currentAqiVal <= 150 -> "Avoid extended walks near trunk lines. Activate air purifiers."
                        currentAqiVal <= 200 -> "Limit prolonged exertion. Mask (N95) highly advised for sensitve groups."
                        else -> "Severe grid risk. Shut all external dampers. Avoid any outdoor physical activity."
                    }
                    Text(
                        text = recText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            lineHeight = 16.sp
                        ),
                        modifier = Modifier.width(150.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 4. Simulated Bluetooth Sensor Controller Card ---
        GlassmorphicCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = if (bluetoothOn) MaterialTheme.colorScheme.surface else Color(0xFFFFD2D2).copy(alpha = 0.3f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (bluetoothOn) Icons.Default.BluetoothConnected else Icons.Default.Bluetooth,
                        contentDescription = "Bluetooth Status",
                        tint = if (bluetoothOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (bluetoothOn) "ESP32 Live Integrated" else "Sensor Link Disconnected",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        )
                        Text(
                            text = if (bluetoothOn) "Signal strong • Battery $batteryPct%" else "Tap to bind simulated ESP32 hardware",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        )
                    }
                }

                Button(
                    onClick = { viewModel.toggleBluetoothConnection() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (bluetoothOn) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
                        contentColor = if (bluetoothOn) MaterialTheme.colorScheme.onSurface else Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("bluetooth_toggle_button")
                ) {
                    if (bluetoothConnectingVal) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                    } else {
                        Text(text = if (bluetoothOn) "Disconnect" else "Connect", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (bluetoothOn) {
                Spacer(modifier = Modifier.height(10.dp))
                // Beautiful scrolling raw sensor telemetry feed to mimic actual COM port debugging
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val streamLog = "COM4: [DATASTREAM] RX_BUF: PM2.5=${String.format("%.2f", pm2_5Val)} VOC=${String.format("%.2f", vocVal)} CO=${String.format("%.2f", coVal)} Temp=${String.format("%.1f", tempVal)}C"
                    Text(
                        text = streamLog,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = Color(0xFF10B981),
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 5. Micro-Grid Gas Sensor Readings ---
        Text(
            text = "Micro-Grid Gas Telemetry",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            SensorCard(
                name = "Fine PM2.5",
                value = String.format("%.1f", pm2_5Val),
                unit = "µg/m³",
                icon = Icons.Default.Air,
                color = getAqiColor(currentAqiVal),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            SensorCard(
                name = "Coarse PM10",
                value = String.format("%.1f", pm10Val),
                unit = "µg/m³",
                icon = Icons.Default.Grain,
                color = if (pm10Val > 50f) Color(0xFFFFE300) else Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SensorCard(
                name = "VOCs",
                value = String.format("%.2f", vocVal),
                unit = "ppm",
                icon = Icons.Default.Waves,
                color = if (vocVal > 0.5f) Color.Red else Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            SensorCard(
                name = "Carbon Monoxide",
                value = String.format("%.2f", coVal),
                unit = "ppm",
                icon = Icons.Default.Co2,
                color = if (coVal > 1.5f) Color.Red else Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SensorCard(
                name = "Nitrogen Dioxide",
                value = String.format("%.1f", no2Val),
                unit = "ppb",
                icon = Icons.Default.Cyclone,
                color = if (no2Val > 40f) Color(0xFFF97316) else Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            SensorCard(
                name = "Ultrafine PM1.0",
                value = String.format("%.1f", pm1_0Val),
                unit = "µg/m³",
                icon = Icons.Default.FilterAlt,
                color = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 6. Weather Widget Panel ---
        Text(
            text = "Grid Meteorological State",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Thermostat, contentDescription = "Temperature", tint = Color(0xFFF97316), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Temperature", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text(text = "$tempVal°C", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.WaterDrop, contentDescription = "Humidity", tint = Color(0xFF3B82F6), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Humidity", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text(text = "${humVal.toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Air, contentDescription = "Wind Speed", tint = Color(0xFF10B981), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Wind Grid", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text(text = "$windVal km/h $windDirVal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 7. Personalized AI Health Modes Panel ---
        Text(
            text = "Personalized AI Health Modes",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        val healthProfiles = listOf(
            Pair("Asthma Mode", Icons.Default.Shield),
            Pair("Pregnancy Mode", Icons.Default.PregnantWoman),
            Pair("Child Mode", Icons.Default.ChildCare),
            Pair("Allergy Mode", Icons.Default.Face),
            Pair("Fitness Mode", Icons.Default.DirectionsRun),
            Pair("Senior Citizen Mode", Icons.Default.Elderly),
            Pair("Cycling Mode", Icons.Default.DirectionsBike),
            Pair("Pet Mode", Icons.Default.Pets)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(healthProfiles) { profile ->
                val isSelected = activeProfile?.profileName == profile.first
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectHealthProfile(profile.first) },
                    label = { Text(profile.first) },
                    leadingIcon = { Icon(imageVector = profile.second, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = getAqiColor(currentAqiVal).copy(alpha = 0.15f),
                        selectedLabelColor = getAqiColor(currentAqiVal),
                        selectedLeadingIconColor = getAqiColor(currentAqiVal),
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        iconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.testTag("health_profile_chip_${profile.first.replace(" ", "_")}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        activeProfile?.let { prof ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Active Profile: ${prof.profileName}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = getAqiColor(currentAqiVal))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = prof.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 8. AI Daily Activity Planner & Indoor Advisor ---
        Text(
            text = "AI Smart Guardians",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            // Indoor Advisor Card (Premium Guardian style with SleekDarkAccent)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF001D36)),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                    .height(175.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = "Indoor Advisor", tint = Color(0xFFD1E4FF), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Indoor Air Advisor", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    val indoorScore = maxOf(30, 100 - (currentAqiVal * 0.1f).toInt())
                    Text(text = "Safety Score: $indoorScore/100", fontSize = 11.sp, color = Color(0xFF00C853), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val advice = if (currentAqiVal > 120) "Close windows immediately. Run internal air purifier." else "Open windows for natural cross-aeration. PM2.5 is nominal."
                    Text(text = advice, fontSize = 10.sp, color = Color(0xFFD1E4FF).copy(alpha = 0.85f), lineHeight = 13.sp)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Daily Activity Planner Card (Sleek light design)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    .height(175.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(imageVector = Icons.Default.EventNote, contentDescription = "Daily Planner", tint = Color(0xFF0061A4), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "AI Activity Planner", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Best walking hour: 06:30 AM", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Best jogging window: 07:00 PM", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Child Play: Allowed inside park grid.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), lineHeight = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SensorCard(
    name: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = name,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = value,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = unit,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
