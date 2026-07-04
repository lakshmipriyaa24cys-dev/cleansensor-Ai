package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExposureRecord
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom glassmorphism layout modifier to mimic premium industrial design
 */
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    elevation: Dp = 4.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(elevation, RoundedCornerShape(28.dp), clip = false)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(28.dp)
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(28.dp)
            )
            .clip(RoundedCornerShape(28.dp))
            .padding(20.dp)
    ) {
        Column {
            content()
        }
    }
}

/**
 * Translates an AQI value to its representative Material 3 color
 */
fun getAqiColor(aqi: Int): Color {
    return when {
        aqi <= 50 -> Color(0xFF10B981)   // Good (Emerald Green)
        aqi <= 100 -> Color(0xFFF59E0B)  // Moderate (Amber Yellow)
        aqi <= 150 -> Color(0xFFF97316)  // Unhealthy for Sensitive (Orange)
        aqi <= 200 -> Color(0xFFEF4444)  // Unhealthy (Red)
        aqi <= 300 -> Color(0xFF8B5CF6)  // Very Unhealthy (Purple)
        else -> Color(0xFF991B1B)        // Hazardous (Maroon Red)
    }
}

fun getAqiLabel(aqi: Int): String {
    return when {
        aqi <= 50 -> "Good"
        aqi <= 100 -> "Moderate"
        aqi <= 150 -> "Unhealthy for Sensitive"
        aqi <= 200 -> "Unhealthy"
        aqi <= 300 -> "Very Unhealthy"
        else -> "Hazardous Emergency"
    }
}

/**
 * Animated AQI gauge resembling Apple/Tesla dashboard layouts
 */
@Composable
fun AqiCircularGauge(
    aqi: Int,
    modifier: Modifier = Modifier
) {
    val targetSweep = minOf(360f, (aqi.toFloat() / 300f) * 270f)
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "gauge"
    )

    val color = getAqiColor(aqi)
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        // Core Circular canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = (size.width / 2) - 15.dp.toPx()

            // Draw full base track arc (270 degrees)
            drawArc(
                color = Color.Black.copy(alpha = 0.08f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                size = Size(radius * 2, radius * 2),
                topLeft = Offset(center.x - radius, center.y - radius)
            )

            // Draw active dynamic AQI sweep
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(color.copy(alpha = 0.4f), color),
                    center = center
                ),
                startAngle = 135f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                size = Size(radius * 2, radius * 2),
                topLeft = Offset(center.x - radius, center.y - radius)
            )

            // Dynamic pointer node
            val pointerAngle = (135f + animatedSweep) * PI / 180f
            val pointerX = center.x + radius * cos(pointerAngle).toFloat()
            val pointerY = center.y + radius * sin(pointerAngle).toFloat()

            drawCircle(
                color = Color.White,
                radius = 8.dp.toPx(),
                center = Offset(pointerX, pointerY)
            )

            drawCircle(
                color = color,
                radius = 4.dp.toPx(),
                center = Offset(pointerX, pointerY)
            )
        }

        // Inner display text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$aqi",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 52.sp
                )
            )
            Text(
                text = "AQI INDEX",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.5.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                color = color.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
            ) {
                Text(
                    text = getAqiLabel(aqi),
                    color = color,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * Stacked Pollutant Source Fingerprint visualization with sleek indices
 */
@Composable
fun FingerprintStackedBar(
    sources: Map<String, Float>,
    modifier: Modifier = Modifier
) {
    val total = sources.values.sum()
    val colors = listOf(
        Color(0xFF3B82F6), // Blue for traffic
        Color(0xFFF59E0B), // Orange for construction
        Color(0xFFEF4444), // Red for garbage burning
        Color(0xFF10B981)  // Green for industry
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Forensic Source Attribution",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Visual stacked block
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            var colorIndex = 0
            sources.forEach { (source, value) ->
                val weight = if (total > 0) value / total else 0.25f
                val barColor = colors[colorIndex % colors.size]
                
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(weight)
                        .background(barColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (weight > 0.12f) {
                        Text(
                            text = "${value.toInt()}%",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                colorIndex++
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Legend row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            var colorIndex = 0
            sources.forEach { (source, value) ->
                val barColor = colors[colorIndex % colors.size]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = source,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                }
                colorIndex++
            }
        }
    }
}

/**
 * Canvas-rendered Line Chart plotting the Personal Pollution Passport history
 */
@Composable
fun ExposureLineChart(
    records: List<ExposureRecord>,
    modifier: Modifier = Modifier
) {
    if (records.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No historical exposure logs recorded yet.", color = Color.White.copy(alpha = 0.4f))
        }
        return
    }

    val displayRecords = records.take(7).reversed()
    val maxVal = maxOf(100f, displayRecords.maxOf { it.aqi.toFloat() })
    
    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by pulseAnim.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .testTag("exposure_passport_chart")
    ) {
        val width = size.width
        val height = size.height
        val paddingLeft = 40.dp.toPx()
        val paddingBottom = 20.dp.toPx()
        val chartWidth = width - paddingLeft
        val chartHeight = height - paddingBottom

        // Draw horizontal grid lines
        val gridCount = 4
        for (i in 0..gridCount) {
            val y = chartHeight - (chartHeight * (i.toFloat() / gridCount))
            drawLine(
                color = Color.White.copy(alpha = 0.05f),
                start = Offset(paddingLeft, y),
                end = Offset(width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Generate coordinate nodes
        val stepX = if (displayRecords.size > 1) chartWidth / (displayRecords.size - 1) else chartWidth
        val points = displayRecords.mapIndexed { index, record ->
            val x = paddingLeft + index * stepX
            val y = chartHeight - (record.aqi.toFloat() / maxVal) * chartHeight
            Offset(x, y)
        }

        // Draw gradient area below line
        if (points.isNotEmpty()) {
            val path = Path().apply {
                moveTo(paddingLeft, chartHeight)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, chartHeight)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF10B981).copy(alpha = 0.25f),
                        Color.Transparent
                    )
                )
            )
        }

        // Draw trend line
        if (points.size > 1) {
            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prevPoint = points[i - 1]
                    val currPoint = points[i]
                    // Bezier cubic smoothing
                    val controlX = (prevPoint.x + currPoint.x) / 2
                    cubicTo(
                        controlX, prevPoint.y,
                        controlX, currPoint.y,
                        currPoint.x, currPoint.y
                    )
                }
            }
            drawPath(
                path = strokePath,
                color = Color(0xFF10B981),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Draw nodes
        points.forEachIndexed { index, offset ->
            val record = displayRecords[index]
            val recordColor = getAqiColor(record.aqi)
            
            // Outer pulse glow
            drawCircle(
                color = recordColor.copy(alpha = alphaAnim),
                radius = 8.dp.toPx(),
                center = offset
            )

            // Core dot
            drawCircle(
                color = recordColor,
                radius = 4.dp.toPx(),
                center = offset
            )
        }
    }
}

/**
 * 100% Custom Vector GIS Map Canvas
 * Supports pan and zoom directly using gesture listeners,
 * and renders high-fidelity street grids, school buffers, industrial red zones,
 * active crowdsourced nodes, and the current simulated path moving live!
 */
@Composable
fun InteractiveGisCanvas(
    userLat: Float,
    userLon: Float,
    routeProgress: Float,
    selectedRouteType: String,
    isWalking: Boolean,
    municipalAlerts: List<com.example.data.MunicipalAlert>,
    modifier: Modifier = Modifier
) {
    // Zoom levels and pan Offsets for full interactive map capability
    var scale by remember { mutableStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val animatedHaloRadius by infiniteTransition.animateFloat(
        initialValue = 8.dp.value,
        targetValue = 24.dp.value,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo"
    )

    // Base coordinates map scale
    // We map a coordinate area in NY Manhattan around Lat: [40.7250, 40.7450], Lon: [-73.9450, -73.9300]
    val minLat = 40.7250f
    val maxLat = 40.7450f
    val minLon = -73.9480f
    val maxLon = -73.9280f

    // Route coordinates mapped to visual ratios
    val cleanestNodes = listOf(
        Pair(40.7306f, -73.9352f),
        Pair(40.7320f, -73.9380f),
        Pair(40.7342f, -73.9405f),
        Pair(40.7360f, -73.9420f),
        Pair(40.7385f, -73.9442f)
    )

    val fastestNodes = listOf(
        Pair(40.7306f, -73.9352f),
        Pair(40.7335f, -73.9338f),
        Pair(40.7358f, -73.9320f),
        Pair(40.7375f, -73.9312f),
        Pair(40.7385f, -73.9442f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF0F172A)) // Slate 900 Canvas
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.7f, 4f)
                    // Pan scaling relative to zoom
                    panOffset += pan * scale
                }
            }
            .testTag("gis_interactive_map")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Helper to translate GPS to relative Canvas offset, applying zoom and pan
            fun gpsToOffset(lat: Float, lon: Float): Offset {
                // Normalize GPS
                val normX = (lon - minLon) / (maxLon - minLon)
                // Latitude is inverted vertically on screen coordinates
                val normY = 1f - ((lat - minLat) / (maxLat - minLat))

                val rawX = normX * width
                val rawY = normY * height

                // Apply Zoom Scale relative to visual center of map, plus manual translation
                val centerX = width / 2
                val centerY = height / 2

                val scaledX = (rawX - centerX) * scale + centerX + panOffset.x
                val scaledY = (rawY - centerY) * scale + centerY + panOffset.y

                return Offset(scaledX, scaledY)
            }

            // 1. Draw grid backdrop coordinate lines
            val divisions = 10
            for (i in 0..divisions) {
                val lineX = (width / divisions) * i
                val lineY = (height / divisions) * i
                
                drawLine(
                    color = Color.White.copy(alpha = 0.02f),
                    start = Offset(lineX, 0f),
                    end = Offset(lineX, height),
                    strokeWidth = 0.5.dp.toPx()
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.02f),
                    start = Offset(0f, lineY),
                    end = Offset(width, lineY),
                    strokeWidth = 0.5.dp.toPx()
                )
            }

            // 2. Draw Green Zones / Parks (Botanical Garden and Central Greenway)
            val park1Start = gpsToOffset(40.7370f, -73.9435f)
            val park1End = gpsToOffset(40.7330f, -73.9390f)
            drawRoundRect(
                color = Color(0xFF10B981).copy(alpha = 0.15f),
                topLeft = Offset(minOf(park1Start.x, park1End.x), minOf(park1Start.y, park1End.y)),
                size = Size(Math.abs(park1Start.x - park1End.x), Math.abs(park1Start.y - park1End.y)),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )

            // 3. Draw Red Toxic Zones (Excavation pit, Industrial smelt stacks)
            val hotSpot1 = gpsToOffset(40.7358f, -73.9320f) // Excavation Zone
            val hotSpot2 = gpsToOffset(40.7375f, -73.9312f) // Industrial Stacks

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Red.copy(alpha = 0.25f), Color.Transparent),
                    center = hotSpot1,
                    radius = 48.dp.toPx() * scale
                ),
                radius = 48.dp.toPx() * scale,
                center = hotSpot1
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Red.copy(alpha = 0.25f), Color.Transparent),
                    center = hotSpot2,
                    radius = 52.dp.toPx() * scale
                ),
                radius = 52.dp.toPx() * scale,
                center = hotSpot2
            )

            // 4. Draw Streets (Grid overlay representing metropolitan highways)
            val roads = listOf(
                Pair(Pair(40.7300f, -73.9450f), Pair(40.7300f, -73.9280f)), // Lower Avenue
                Pair(Pair(40.7380f, -73.9450f), Pair(40.7380f, -73.9280f)), // High Street
                Pair(Pair(40.7300f, -73.9450f), Pair(40.7400f, -73.9450f)), // West Road
                Pair(Pair(40.7300f, -73.9300f), Pair(40.7400f, -73.9300f)), // East Road
                Pair(Pair(40.7306f, -73.9352f), Pair(40.7385f, -73.9312f))  // Central Highway Diagonal
            )

            roads.forEach { (startGps, endGps) ->
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = gpsToOffset(startGps.first, startGps.second),
                    end = gpsToOffset(endGps.first, endGps.second),
                    strokeWidth = 3.dp.toPx() * scale
                )
            }

            // 5. Draw the entire route choices (Fastest vs Cleanest)
            // Greenwood Cleanest Bypass in fluorescent emerald green
            val cleanestPath = Path()
            cleanestNodes.forEachIndexed { i, node ->
                val offset = gpsToOffset(node.first, node.second)
                if (i == 0) cleanestPath.moveTo(offset.x, offset.y) else cleanestPath.lineTo(offset.x, offset.y)
            }
            drawPath(
                path = cleanestPath,
                color = Color(0xFF10B981),
                style = Stroke(
                    width = (if (selectedRouteType == "Cleanest Route") 5.dp.toPx() else 2.dp.toPx()) * scale,
                    cap = StrokeCap.Round,
                    pathEffect = if (selectedRouteType != "Cleanest Route") PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
                )
            )

            // Highway Corridor in caution yellow-red
            val fastestPath = Path()
            fastestNodes.forEachIndexed { i, node ->
                val offset = gpsToOffset(node.first, node.second)
                if (i == 0) fastestPath.moveTo(offset.x, offset.y) else fastestPath.lineTo(offset.x, offset.y)
            }
            drawPath(
                path = fastestPath,
                color = Color(0xFFEF4444),
                style = Stroke(
                    width = (if (selectedRouteType == "Fastest Route") 5.dp.toPx() else 2.dp.toPx()) * scale,
                    cap = StrokeCap.Round,
                    pathEffect = if (selectedRouteType != "Fastest Route") PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
                )
            )

            // 6. Draw municipal active alert nodes
            municipalAlerts.forEach { alert ->
                if (alert.status == "Active") {
                    val alertOffset = gpsToOffset(alert.latitude, alert.longitude)
                    drawCircle(
                        color = Color.Red,
                        radius = 6.dp.toPx() * scale,
                        center = alertOffset
                    )
                    // Halo warning
                    drawCircle(
                        color = Color.Red.copy(alpha = 0.15f),
                        radius = 20.dp.toPx() * scale,
                        center = alertOffset
                    )
                }
            }

            // 7. Renders Landmark Pins: School, Hospital, Greenwood Gate
            val gateOffset = gpsToOffset(40.7306f, -73.9352f)
            val schoolOffset = gpsToOffset(40.7385f, -73.9442f)
            
            // Gate Landmark
            drawCircle(color = Color(0xFF3B82F6), radius = 5.dp.toPx() * scale, center = gateOffset)
            // School Landmark
            drawRoundRect(
                color = Color(0xFF8B5CF6),
                topLeft = Offset(schoolOffset.x - 4.dp.toPx() * scale, schoolOffset.y - 4.dp.toPx() * scale),
                size = Size(8.dp.toPx() * scale, 8.dp.toPx() * scale),
                cornerRadius = CornerRadius(2.dp.toPx())
            )

            // 8. Draw active blue GPS user marker (Pulsating)
            val userOffset = gpsToOffset(userLat, userLon)
            
            // Halo glow
            drawCircle(
                color = Color(0xFF3B82F6).copy(alpha = 0.3f),
                radius = animatedHaloRadius * scale,
                center = userOffset
            )
            // Blue Core
            drawCircle(
                color = Color(0xFF3B82F6),
                radius = 6.dp.toPx() * scale,
                center = userOffset
            )
            // White Border rim
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx() * scale,
                center = userOffset
            )
        }

        // Overlay Interactive Controls UI inside Map Panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    scale = 1f
                    panOffset = Offset.Zero
                },
                containerColor = Color(0xFF1E293B),
                contentColor = Color.White,
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("⌖", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FloatingActionButton(
                    onClick = { scale = (scale + 0.2f).coerceAtMost(4f) },
                    containerColor = Color(0xFF1E293B),
                    contentColor = Color.White,
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                FloatingActionButton(
                    onClick = { scale = (scale - 0.2f).coerceAtLeast(0.7f) },
                    containerColor = Color(0xFF1E293B),
                    contentColor = Color.White,
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Small Map Legend Overlay
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.85f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .border(0.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF10B981), RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cleanest", fontSize = 9.sp, color = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFEF4444), RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Highway", fontSize = 9.sp, color = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(Color.Red, RoundedCornerShape(4.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hotspot", fontSize = 9.sp, color = Color.White)
                }
            }
        }
    }
}
