package com.example.ui

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.BatteryManager
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Routine
import com.example.service.VolkanAssistant
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    assistant: VolkanAssistant,
    routines: List<Routine>,
    onNavigateToRoutines: () -> Unit,
    onNavigateToLogs: () -> Unit,
    onNavigateToCommands: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Drag offset states for autonomous floating co-pilot widget simulator
    var overlayOffsetX by remember { mutableStateOf(30f) }
    var overlayOffsetY by remember { mutableStateOf(1050f) }
    var isOverlayExpanded by remember { mutableStateOf(false) }

    // Live state streams
    var batteryPercent by remember { mutableStateOf(getBatteryPct(context)) }
    var musicVolumePct by remember { mutableStateOf(getVolumePct(context)) }
    val assistantState by assistant.assistantState.collectAsState()
    val speakText by assistant.speakText.collectAsState()
    val lastRecognized by assistant.lastRecognizedText.collectAsState()
    val isListening by assistant.isListening.collectAsState()
    val micVolume by assistant.micVolume.collectAsState()
    val decibelHistory by assistant.decibelHistory.collectAsState()

    // Status regular updates on compose focus/launch
    LaunchedEffect(Unit) {
        batteryPercent = getBatteryPct(context)
        musicVolumePct = getVolumePct(context)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = VolkanBgNearBlack
        ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            VolkanBgNearBlack,
                            VolkanSurfaceNavy.copy(alpha = 0.5f),
                            VolkanBgNearBlack
                        )
                    )
                )
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // SYSTEM HEADER with custom Logo & branding
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Small glowing adaptive branding logo inline
                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(CircleShape)
                            .background(VolkanBlue.copy(alpha = 0.15f))
                            .border(1.5.dp, VolkanBlue, CircleShape)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.volkan_arc_reactor),
                            contentDescription = "Volkan Mini Logo",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Column {
                        Text(
                            text = "VOLKAN SYSTEM",
                            color = VolkanBlue,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.5.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isListening) VolkanOrange else StringToColor("#00E5FF"))
                            )
                            Text(
                                text = "CO-PILOT CONSOLE v3.4",
                                color = VolkanMutedCyan,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // SECURITY STATUS BADGE COLUMN
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(VolkanDarkBlue.copy(alpha = 0.25f))
                            .border(1.dp, VolkanBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GppGood,
                                contentDescription = "Shield SECURE",
                                tint = VolkanOrange,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "LOCK_ON",
                                color = VolkanOrange,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(VolkanBlue.copy(alpha = 0.12f))
                            .border(0.8.dp, VolkanBlue.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "MASTER_AUTH_ACTIVE",
                            color = VolkanBlue,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // ARC REACTOR INTERACTIVE VISUALIZER
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VolkanBlue.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (isListening) {
                                    assistant.stopListening()
                                } else {
                                    assistant.startListening()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ArcReactorAnimation(isActive = isListening)

                        // Central core mic button
                        Box(
                            modifier = Modifier
                                .size(85.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            if (isListening) VolkanOrange.copy(alpha = 0.9f) else VolkanBlue.copy(alpha = 0.8f),
                                            VolkanDarkBlue.copy(alpha = 0.4f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .border(1.5.dp, if (isListening) VolkanOrange else VolkanBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Sesi dinlet",
                                tint = if (isListening) Color.Black else VolkanTextCyan,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isListening) "AKTİF DİNLEME PROTOKOLÜ ÇALIŞIYOR" else "TEK DOKUNUŞLA SESLİ KOMUT VERİN",
                        color = if (isListening) VolkanOrange else VolkanBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        letterSpacing = 1.sp
                    )

                    // Cybernetic real-time audio spectrum
                    SiriLikeSpectrumVisualizer(
                        isActive = isListening,
                        rmsDb = micVolume,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .padding(horizontal = 14.dp)
                    )

                    // Audio Decibel history logging graph (Audio Metrics Logging)
                    AudioDecibelHistoryGraph(
                        history = decibelHistory,
                        isActive = isListening,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp)
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                    )
                }
            }

            // REAL-TIME SYSTEM STATUS CONSOLE SUBTITLES
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.linearGradient(listOf(VolkanBlue.copy(alpha = 0.3f), Color.Transparent))
                        ),
                        RoundedCornerShape(14.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HOLOGRAFİK SES GÜNLÜĞÜ",
                            color = VolkanMutedCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isListening) VolkanOrange else VolkanBlue)
                        )
                    }

                    Text(
                        text = assistantState,
                        color = VolkanTextCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif
                    )

                    // Display user speech command
                    if (lastRecognized.isNotBlank()) {
                        Divider(color = VolkanBlue.copy(alpha = 0.1f), thickness = 1.dp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "GİRDİ:",
                                color = VolkanBlue,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "\"$lastRecognized\"",
                                color = VolkanTextCyan,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }

                    // Display vocal output string content
                    if (speakText.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(VolkanBlue.copy(alpha = 0.05f))
                                .padding(8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "VOLKAN RAPORU:",
                                    color = VolkanOrange,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = speakText,
                                    color = VolkanTextCyan,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                    }
                }
            }

            // HARDWARE INFOGRAPHICS (Progress Meters for Battery & Volume)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Battery metric card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, VolkanBlue.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = "Batarya",
                                tint = VolkanBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "BATARYA",
                                color = VolkanMutedCyan,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "%$batteryPercent",
                            color = VolkanTextCyan,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Visual level bar
                        LinearProgressIndicator(
                            progress = { batteryPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = VolkanBlue,
                            trackColor = VolkanCardNavy
                        )
                    }
                }

                // Sound level metric card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, VolkanBlue.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Sistem Sesi",
                                tint = VolkanOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "SES DÜZEYİ",
                                color = VolkanMutedCyan,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "%$musicVolumePct",
                            color = VolkanTextCyan,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Visual level bar
                        LinearProgressIndicator(
                            progress = { musicVolumePct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = VolkanOrange,
                            trackColor = VolkanCardNavy
                        )
                    }
                }
            }

            // AUTOMATION DOCK HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DOKUNMATİK OTO-PİLOTLAR",
                    color = VolkanBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "TAM LİSTE",
                    color = VolkanOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.clickable { onNavigateToRoutines() }
                )
            }

            // List custom automation routines
            if (routines.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .background(VolkanCardNavy.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .border(1.dp, VolkanBlue.copy(alpha = 0.08f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Henüz kayıtlı bir rutin hazırlığı yok. Otomasyon ekleyin.",
                        color = VolkanMutedCyan,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(routines) { routine ->
                        Card(
                            modifier = Modifier
                                .width(140.dp)
                                .clickable { assistant.runRoutine(routine) }
                                .border(1.dp, VolkanBlue.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                            colors = CardDefaults.cardColors(containerColor = VolkanCardNavy),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(VolkanBlue.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when(routine.category) {
                                                "OYUN" -> Icons.Default.Gamepad
                                                "SABAH" -> Icons.Default.LightMode
                                                "AKŞAM" -> Icons.Default.Nightlight
                                                else -> Icons.Default.FlashOn
                                            },
                                            contentDescription = "Category symbol",
                                            tint = VolkanBlue,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Çalıştır",
                                        tint = VolkanOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    text = routine.decryptedName,
                                    color = VolkanTextCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )

                                Text(
                                    text = "${routine.category} PROFiLİ",
                                    color = VolkanMutedCyan,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // FLOATING AR CO-PILOT HUD MODE CALL CARD (Minimum screen and beautiful)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToCommands() }
                    .border(
                        BorderStroke(
                            1.5.dp,
                            Brush.horizontalGradient(listOf(VolkanBlue, VolkanOrange))
                        ),
                        RoundedCornerShape(14.dp)
                    )
                    .testTag("navigate_to_commands_button"),
                colors = CardDefaults.cardColors(containerColor = VolkanCardNavy),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(VolkanBlue.copy(alpha = 0.15f))
                                .border(1.dp, VolkanBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Hub,
                                contentDescription = "Developer HUD Launcher",
                                tint = VolkanBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "KOPİLOT HUD EKRANINI AÇ",
                                color = VolkanTextCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Projeler ve holografik telemetri veri paneli",
                                color = VolkanMutedCyan,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Giriş yap",
                        tint = VolkanOrange,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // BOTTOM CONTROL PROTOCOLS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToRoutines,
                    modifier = Modifier.weight(1f).height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VolkanCardNavy),
                    border = BorderStroke(1.dp, VolkanBlue.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SettingsSuggest,
                            contentDescription = "Rutinler",
                            tint = VolkanBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("RUTİN DEPOSU", color = VolkanTextCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }

                Button(
                    onClick = onNavigateToLogs,
                    modifier = Modifier.weight(1f).height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VolkanCardNavy),
                    border = BorderStroke(1.dp, VolkanBlue.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.HistoryToggleOff,
                            contentDescription = "Günlük",
                            tint = VolkanBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("SİSTEM LOGU", color = VolkanTextCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }

    // 3. Autonomous Translucent Holographic Floating Overlay Bubble & HUD Simulator
    Box(
        modifier = Modifier
            .offset { IntOffset(overlayOffsetX.roundToInt(), overlayOffsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    overlayOffsetX = (overlayOffsetX + dragAmount.x).coerceIn(0f, 1000f)
                    overlayOffsetY = (overlayOffsetY + dragAmount.y).coerceIn(0f, 2000f)
                }
            }
            .wrapContentSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Floating Action Hub
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(VolkanSurfaceNavy, VolkanDarkBlue)
                        )
                    )
                    .border(
                        2.dp,
                        if (isListening) VolkanOrange else VolkanBlue,
                        CircleShape
                    )
                    .clickable { isOverlayExpanded = !isOverlayExpanded },
                contentAlignment = Alignment.Center
            ) {
                // Small spinning arc core inside overlay
                val progressTransition = rememberInfiniteTransition(label = "bubble_spin")
                val progressAngle by progressTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3500, easing = LinearEasing)
                    ),
                    label = "bub_rot"
                )
                
                Icon(
                    imageVector = Icons.Default.Hub,
                    contentDescription = "Floating Hub",
                    tint = if (isListening) VolkanOrange else VolkanTextCyan,
                    modifier = Modifier
                        .size(28.dp)
                        .rotate(progressAngle)
                )
            }

            // Expanded Overlay Floating Panel
            AnimatedVisibility(
                visible = isOverlayExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier
                        .width(230.dp)
                        .border(1.5.dp, VolkanBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy.copy(alpha = 0.94f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "VOLKAN CO-PILOT HUD",
                                color = VolkanOrange,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            IconButton(
                                onClick = { isOverlayExpanded = false },
                                modifier = Modifier.size(18.dp)
                              ) {
                                  Icon(
                                      imageVector = Icons.Default.Close,
                                      contentDescription = "Close HUD",
                                      tint = VolkanMutedCyan,
                                      modifier = Modifier.size(10.dp)
                                  )
                              }
                        }

                        HorizontalDivider(color = VolkanBlue.copy(alpha = 0.15f))

                        Text(
                            text = "Brawl Stars veya diğer oyunların üzerinde entegre çalışabilir.",
                            color = VolkanMutedCyan,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        // Assistant Status in Bubble
                        Text(
                            text = "SİNYAL: " + assistantState,
                            color = VolkanTextCyan,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold
                        )

                        // Action buttons
                        Button(
                            onClick = {
                                if (isListening) {
                                    assistant.stopListening()
                                } else {
                                    assistant.startListening()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isListening) VolkanOrange.copy(alpha = 0.3f) else VolkanBlue.copy(alpha = 0.3f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.fillMaxWidth().height(28.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isListening) {
                                    "DİNLEMEYİ DURDUR"
                                } else {
                                    "VOLKAN'A SESLEN"
                                },
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = { assistant.executeRoutineByName("optimizasyon") },
                                colors = ButtonDefaults.buttonColors(containerColor = VolkanDarkBlue),
                                modifier = Modifier.weight(1f).height(24.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Optimize Et", color = VolkanTextCyan, fontSize = 7.5.sp)
                            }
                            Button(
                                onClick = {
                                    try {
                                        val filter = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                                            addCategory(android.content.Intent.CATEGORY_HOME)
                                            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                        context.startActivity(filter)
                                    } catch (e: java.lang.Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VolkanDarkBlue),
                                modifier = Modifier.weight(1f).height(24.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Masaüstü", color = VolkanTextCyan, fontSize = 7.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
}

// Helper color resolver from Hex
fun StringToColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        VolkanBlue
    }
}

fun getBatteryPct(context: Context): Int {
    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    val batteryStatus = context.registerReceiver(null, filter)
    val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) {
        ((level.toFloat() / scale.toFloat()) * 100).toInt()
    } else {
        75
    }
}

fun getVolumePct(context: Context): Int {
    return try {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (max > 0) {
            ((current.toFloat() / max.toFloat()) * 100).toInt()
        } else {
            50
        }
    } catch (e: Exception) {
        50
    }
}

@Composable
fun ArcReactorAnimation(isActive: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "reactor")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 2200 else 6000, easing = LinearEasing)
        ),
        label = "reactor_spin"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 900 else 1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "reactor_pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize().scale(glowPulse)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radiusLimit = size.minDimension / 2f

        // 1. Outer background network ring
        drawCircle(
            color = VolkanBlue.copy(alpha = 0.05f),
            radius = radiusLimit * 0.95f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        // 2. High-tech dotted tracking ring
        drawCircle(
            color = VolkanBlue.copy(alpha = 0.15f),
            radius = radiusLimit * 0.82f,
            center = center,
            style = Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 16f), 0f)
            )
        )

        // 3. Thick segmented circular support rim
        drawCircle(
            color = VolkanBlue.copy(alpha = 0.08f),
            radius = radiusLimit * 0.70f,
            center = center,
            style = Stroke(width = 4.dp.toPx())
        )

        // 4. Double rotating high-energy arcs
        drawArc(
            color = if (isActive) VolkanOrange else VolkanBlue.copy(alpha = 0.45f),
            startAngle = angle,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(center.x - radiusLimit * 0.70f, center.y - radiusLimit * 0.70f),
            size = Size(radiusLimit * 1.4f, radiusLimit * 1.4f),
            style = Stroke(width = 3.dp.toPx())
        )

        drawArc(
            color = if (isActive) VolkanBlue else VolkanOrange.copy(alpha = 0.35f),
            startAngle = -angle + 180f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(center.x - radiusLimit * 0.58f, center.y - radiusLimit * 0.58f),
            size = Size(radiusLimit * 1.16f, radiusLimit * 1.16f),
            style = Stroke(width = 2.dp.toPx())
        )

        // 5. Symmetric Arc Reactor Copper-Wound Spokes (Rotates in 3D-space)
        val numSpokes = 10
        val angleRad = Math.toRadians(angle.toDouble())
        for (i in 0 until numSpokes) {
            val spokeAngle = angleRad + (2 * Math.PI * i / numSpokes)
            val startRadius = radiusLimit * 0.22f
            val endRadius = radiusLimit * 0.52f

            val startX = (center.x + startRadius * Math.cos(spokeAngle)).toFloat()
            val startY = (center.y + startRadius * Math.sin(spokeAngle)).toFloat()
            val endX = (center.x + endRadius * Math.cos(spokeAngle)).toFloat()
            val endY = (center.y + endRadius * Math.sin(spokeAngle)).toFloat()

            drawLine(
                color = if (isActive) VolkanOrange.copy(alpha = 0.7f) else VolkanBlue.copy(alpha = 0.38f),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 2.5.dp.toPx()
            )

            // Outer cap segment of Spokes
            drawCircle(
                color = if (isActive) VolkanOrange else VolkanBlue,
                radius = 3.dp.toPx(),
                center = Offset(endX, endY)
            )
        }

        // 6. Primary reactor inner glowing chamber
        drawCircle(
            color = if (isActive) VolkanOrange.copy(alpha = 0.25f) else VolkanBlue.copy(alpha = 0.15f),
            radius = radiusLimit * 0.20f,
            center = center
        )

        // 7. Smallest high-energy focal node
        drawCircle(
            color = if (isActive) VolkanOrange else VolkanTextCyan,
            radius = radiusLimit * 0.08f,
            center = center
        )
    }
}

@Composable
fun SiriLikeSpectrumVisualizer(
    isActive: Boolean,
    rmsDb: Float,
    modifier: Modifier = Modifier
) {
    // Collect active state or smooth amplitude transitions
    val animatedAmplitude by animateFloatAsState(
        targetValue = if (isActive) (rmsDb + 2f).coerceIn(0.5f, 18f) else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "spectrum_amp"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "speech_wave")
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing)
        ),
        label = "phase_1"
    )

    val phase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing)
        ),
        label = "phase_2"
    )

    val phase3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = LinearEasing)
        ),
        label = "phase_3"
    )

    Canvas(
        modifier = modifier
    ) {
        val width = size.width
        val height = size.height
        val centerY = height / 2f
        val baseAmp = animatedAmplitude * 1.5f // Amplify physical signal peaks for glowing neon representation

        if (isActive && baseAmp > 0.1f) {
            // Neon sine wave 1: Muted Cyan / Blue
            val path1 = androidx.compose.ui.graphics.Path()
            path1.moveTo(0f, centerY)
            for (x in 0..width.toInt() step 4) {
                val relativeX = x.toFloat() / width
                val sinValue = Math.sin((relativeX * 3.5f * Math.PI) + phase1).toFloat()
                // Gaussian envelope to smoothly taper wave edges at the side bounds
                val envelope = Math.sin(relativeX * Math.PI).toFloat()
                val y = centerY + (sinValue * baseAmp * 1.5f * envelope)
                path1.lineTo(x.toFloat(), y)
            }
            drawPath(
                path = path1,
                color = VolkanBlue.copy(alpha = 0.55f),
                style = Stroke(width = 2.dp.toPx())
            )

            // Neon sine wave 2: Dynamic Orange / Fire
            val path2 = androidx.compose.ui.graphics.Path()
            path2.moveTo(0f, centerY)
            for (x in 0..width.toInt() step 4) {
                val relativeX = x.toFloat() / width
                val sinValue = Math.sin((relativeX * 5.0f * Math.PI) + phase2).toFloat()
                val envelope = Math.sin(relativeX * Math.PI).toFloat()
                val y = centerY + (sinValue * baseAmp * 1.1f * envelope)
                path2.lineTo(x.toFloat(), y)
            }
            drawPath(
                path = path2,
                color = VolkanOrange.copy(alpha = 0.60f),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Neon sine wave 3: High energy center core (Glow White/Cyan)
            val path3 = androidx.compose.ui.graphics.Path()
            path3.moveTo(0f, centerY)
            for (x in 0..width.toInt() step 4) {
                val relativeX = x.toFloat() / width
                val sinValue = Math.sin((relativeX * 6.5f * Math.PI) + phase3).toFloat()
                val envelope = Math.sin(relativeX * Math.PI).toFloat()
                val y = centerY + (sinValue * baseAmp * 0.7f * envelope)
                path3.lineTo(x.toFloat(), y)
            }
            drawPath(
                path = path3,
                color = VolkanTextCyan,
                style = Stroke(width = 1.dp.toPx())
            )
        } else {
            // Silent/Ready state - Flat, clean holographic tracking sequence
            val path = androidx.compose.ui.graphics.Path()
            path.moveTo(0f, centerY)
            path.lineTo(width, centerY)
            drawPath(
                path = path,
                color = VolkanBlue.copy(alpha = 0.15f),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )
            )
        }
    }
}

@Composable
fun AudioDecibelHistoryGraph(
    history: List<Float>,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val paddingY = 8.dp.toPx()
        val usableHeight = height - (paddingY * 2)

        // 1. Draw cybernetic backing grid lines
        val gridLines = 3
        for (i in 0 until gridLines) {
            val gridY = paddingY + (usableHeight * i / (gridLines - 1))
            drawLine(
                color = VolkanBlue.copy(alpha = 0.08f),
                start = Offset(0f, gridY),
                end = Offset(width, gridY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
            )
        }

        // 2. Plot the decibel history trajectory
        if (history.isNotEmpty()) {
            val path = androidx.compose.ui.graphics.Path()
            var first = true

            val points = history.mapIndexed { index, rawVal ->
                val x = if (history.size > 1) {
                    (index.toFloat() / (history.size - 1)) * width
                } else {
                    0f
                }
                // Normalize value range: map -2f..13f smoothly to height bounds
                val normVal = ((rawVal + 2f) / 15f).coerceIn(0f, 1f)
                val y = height - paddingY - (normVal * usableHeight)
                Offset(x, y)
            }

            // Draw connecting line path
            points.forEach { pt ->
                if (first) {
                    path.moveTo(pt.x, pt.y)
                    first = false
                } else {
                    path.lineTo(pt.x, pt.y)
                }
            }

            if (!first) {
                drawPath(
                    path = path,
                    color = if (isActive) VolkanTextCyan.copy(alpha = 0.7f) else VolkanBlue.copy(alpha = 0.15f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    )
                )

                // Fill translucent area under curve
                val fillPath = androidx.compose.ui.graphics.Path().apply {
                    addPath(path)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isActive) VolkanBlue.copy(alpha = 0.18f) else VolkanBlue.copy(alpha = 0.02f),
                            Color.Transparent
                        )
                    )
                )

                // Draw end tracking cursor node
                if (isActive && points.isNotEmpty()) {
                    val lastPt = points.last()
                    drawCircle(
                        color = VolkanOrange,
                        radius = 4.dp.toPx(),
                        center = lastPt
                    )
                    drawCircle(
                        color = VolkanOrange.copy(alpha = 0.3f),
                        radius = 8.dp.toPx(),
                        center = lastPt,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }
    }
}
