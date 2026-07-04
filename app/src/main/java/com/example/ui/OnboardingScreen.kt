package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.GuardianViewModel

@Composable
fun OnboardingScreen(
    viewModel: GuardianViewModel,
    modifier: Modifier = Modifier
) {
    var pagerState by remember { mutableStateOf(0) } // 0, 1, 2 = Carousel, 3 = Auth Screen
    val authModeVal by viewModel.authMode.collectAsState()
    val emailVal by viewModel.authEmail.collectAsState()
    val passwordVal by viewModel.authPassword.collectAsState()
    val feedbackMsg by viewModel.authMessage.collectAsState()

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f),
            MaterialTheme.colorScheme.background
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(24.dp)
            .testTag("onboarding_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        if (pagerState < 3) {
            // --- ONBOARDING CAROUSEL PAGES ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Feature Visual Hero Asset (Drawn on vector canvas)
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (pagerState) {
                        0 -> Icons.Default.BluetoothConnected
                        1 -> Icons.Default.Map
                        else -> Icons.Default.NotificationImportant
                    }
                    val iconColor = when (pagerState) {
                        0 -> MaterialTheme.colorScheme.primary
                        1 -> Color(0xFF00875A)
                        else -> MaterialTheme.colorScheme.error
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(64.dp)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Title & Copywriting
                val header = when (pagerState) {
                    0 -> "Simulated ESP32 IoT Sensor"
                    1 -> "AI-Powered GIS Smart Router"
                    else -> "Automatic Municipal Alerts"
                }

                val subHeader = when (pagerState) {
                    0 -> "Connect external PM2.5, PM10, VOC, and Carbon Monoxide hardware to stream live environmental intelligence directly to your dashboard."
                    1 -> "Calculate Cleanest vs Fastest corridors around city grids. r-Route through parklands to decrease respiratory particulate exposure by 74%."
                    else -> "When localized pollution spikes, the network flags emergency alerts automatically to dispatch sweeper trucks and inspect factory emissions."
                }

                Text(
                    text = header,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = subHeader,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f), lineHeight = 20.sp),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Dot progress indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0..2) {
                        Box(
                            modifier = Modifier
                                .size(if (pagerState == i) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (pagerState == i) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Action controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { pagerState = 3 },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("skip_onboarding_button")
                    ) {
                        Text("Skip")
                    }

                    Button(
                        onClick = { pagerState++ },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("next_onboarding_button")
                    ) {
                        Text("Continue", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        } else {
            // --- LOGIN / REGISTER FORM SCREEN ---
            GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Welcome to CleanAir",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "CleanAir Guardian Environmental System",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 20.dp),
                    textAlign = TextAlign.Center
                )

                // Input Emails
                OutlinedTextField(
                    value = emailVal,
                    onValueChange = { viewModel.authEmail.value = it },
                    label = { Text("Email Address", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Input Passwords
                OutlinedTextField(
                    value = passwordVal,
                    onValueChange = { viewModel.authPassword.value = it },
                    label = { Text("Password", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                )

                if (feedbackMsg.isNotEmpty()) {
                    Text(
                        text = feedbackMsg,
                        color = if (feedbackMsg.contains("Successful")) Color(0xFF00875A) else MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Master submission button
                Button(
                    onClick = { viewModel.performAuthAction() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_submit_button")
                ) {
                    Text(text = if (authModeVal == "Login") "Sign In" else "Create Account", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Google Login simulation button
                OutlinedButton(
                    onClick = { viewModel.performGoogleLogin() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().testTag("auth_google_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Connect with Google", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Toggle sign-in vs register modes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (authModeVal == "Login") "New to CleanAir?" else "Already have an account?",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (authModeVal == "Login") "Create account" else "Sign in",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.toggleAuthMode() }
                            .testTag("auth_mode_toggle")
                    )
                }
            }
        }
    }
}
