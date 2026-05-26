package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Routine
import com.example.service.VolkanAssistant
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutinesScreen(
    assistant: VolkanAssistant,
    routines: List<Routine>,
    onAddRoutine: (String, List<String>, String, String) -> Unit,
    onDeleteRoutine: (Routine) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = VolkanBgNearBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "OTOMASYON MERKEZİ",
                        color = VolkanBlue,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Geri Çık",
                            tint = VolkanBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VolkanBgNearBlack
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = VolkanBlue,
                contentColor = VolkanBgNearBlack,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Yeni Rutin Ekle",
                    tint = VolkanBgNearBlack,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(VolkanBgNearBlack, VolkanSurfaceNavy.copy(alpha = 0.4f), VolkanBgNearBlack)
                    )
                )
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            
            // INTRO CONSOLE DESCRIPTIVE CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(VolkanBlue.copy(alpha = 0.3f), Color.Transparent)),
                        RoundedCornerShape(14.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(VolkanOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Otomasyon simgesi",
                            tint = VolkanOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "ZİNCİRLEME PROTOKOLLER",
                            color = VolkanTextCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Sıralı kontrol makroları tanımlayın. Belirttiğiniz eylemleri ses veya tek bir dokunma tetiklemesiyle ardı ardına yürütebilirsiniz.",
                            color = VolkanMutedCyan,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Text(
                text = "Kayıtlı Profil Otomasyonları (${routines.size})",
                color = VolkanMutedCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            if (routines.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SettingsSuggest,
                            contentDescription = "Rutinler Yok",
                            tint = VolkanMutedCyan.copy(alpha = 0.3f),
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            text = "Hazır bir otomasyon şeması bulunamadı.",
                            color = VolkanMutedCyan,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = VolkanBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("İlk Şemayı Tanımla", color = VolkanBgNearBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp) // Leave screen space for FloatingActionButtons
                ) {
                    items(routines) { routine ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, VolkanBlue.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy.copy(alpha = 0.8f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(VolkanBlue.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when(routine.category) {
                                                    "OYUN" -> Icons.Default.Gamepad
                                                    "SABAH" -> Icons.Default.LightMode
                                                    "AKŞAM" -> Icons.Default.Nightlight
                                                    else -> Icons.Default.FlashOn
                                                },
                                                contentDescription = "Category",
                                                tint = VolkanBlue,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = routine.decryptedName,
                                                color = VolkanTextCyan,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "PROFİL: ${routine.category} • ZAMANLAYICI: OFF",
                                                color = VolkanMutedCyan,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Run Macro button
                                        IconButton(
                                            onClick = { assistant.runRoutine(routine) },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .background(VolkanBlue.copy(alpha = 0.15f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Çalıştır",
                                                tint = VolkanBlue,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Delete Routine button
                                        IconButton(
                                            onClick = { onDeleteRoutine(routine) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Sil",
                                                tint = VolkanOrange,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = VolkanBlue.copy(alpha = 0.1f))
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Text(
                                    text = "YÜRÜTÜLECEK SIRALI EYLEMLER:",
                                    color = VolkanMutedCyan,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                
                                // Scrollable Row for layout flexibility
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val actionList = routine.decryptedActionsJson
                                        .replace("[", "")
                                        .replace("]", "")
                                        .replace("\"", "")
                                        .split(",")
                                        .map { it.trim() }

                                    actionList.forEach { action ->
                                        if (action.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(VolkanCardNavy)
                                                    .border(1.dp, VolkanBlue.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = when(action) {
                                                        "torch_on" -> "Fener Aç"
                                                        "torch_off" -> "Fener Kapat"
                                                        "volume_up" -> "Sesi Aç"
                                                        "volume_down" -> "Sesi Azalt"
                                                        "volume_max" -> "Sesi Maks"
                                                        "brawl_stars" -> "Brawl Stars"
                                                        "ticarium" -> "Ticarium"
                                                        "tiktok" -> "TikTok"
                                                        "youtube" -> "YouTube"
                                                        "instagram" -> "Instagram"
                                                        "galeri" -> "Galeri"
                                                        "e_okul" -> "E-Okul"
                                                        "spotify" -> "Spotify"
                                                        "turkcell" -> "Turkcell"
                                                        "getir" -> "Getir"
                                                        "samulas" -> "Samulaş"
                                                        "canva" -> "Canva"
                                                        "discord" -> "Discord"
                                                        "say_sabah" -> "Sabah Karşılama"
                                                        "say_aksam" -> "Gece Raporu"
                                                        else -> action
                                                    },
                                                    color = VolkanBlue,
                                                    fontSize = 9.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // MODERN SHADOW BUILDER OTOMASYON DIALOG
    if (showCreateDialog) {
        var routineName by remember { mutableStateOf("") }
        var selectedCategory by remember { mutableStateOf("GENEL") }
        val actionsPool = listOf(
            "say_sabah" to "Vokal Sabah Karşılaması",
            "say_aksam" to "Vokal Gece Brifingi",
            "torch_on" to "Cihaz Flaş Işığını Aç",
            "torch_off" to "Cihaz Flaş Işığını Kapat",
            "volume_max" to "Sistem Sesini Maks seviye Yap",
            "volume_down" to "Sistem Sesini %20'ye Kıs",
            "brawl_stars" to "Brawl Stars Başlat",
            "ticarium" to "Ticarium Başlat",
            "tiktok" to "TikTok Başlat",
            "youtube" to "YouTube Başlat",
            "instagram" to "Instagram Başlat",
            "galeri" to "Medya Galerisini Aç",
            "e_okul" to "E-Okul Veliyi Aç",
            "spotify" to "Spotify Müzik Aç",
            "turkcell" to "Turkcell Aç",
            "getir" to "Getir Servisini Aç",
            "samulas" to "Samulaş Samsun Aç",
            "canva" to "Canva Editör Aç",
            "discord" to "Discord Sohbet Aç"
        )
        val selectedActions = remember { mutableStateListOf<String>() }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = VolkanSurfaceNavy,
            title = {
                Text(
                    text = "YENİ OTOMASYON ŞEMASI",
                    color = VolkanBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp) // Limits heights to prevent over-running compact screens
                ) {
                    item {
                        OutlinedTextField(
                            value = routineName,
                            onValueChange = { routineName = it },
                            label = { Text("Otomasyon İsmi", color = VolkanMutedCyan, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VolkanBlue,
                                unfocusedBorderColor = VolkanBlue.copy(alpha = 0.3f),
                                focusedLabelColor = VolkanBlue,
                                focusedTextColor = VolkanTextCyan,
                                unfocusedTextColor = VolkanTextCyan
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Text(
                            text = "TETİKLEYİCİ SINIF:",
                            color = VolkanMutedCyan,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            val categories = listOf("GENEL", "SABAH", "AKŞAM", "OYUN")
                            categories.forEach { cat ->
                                val selected = cat == selectedCategory
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) VolkanBlue.copy(alpha = 0.18f) else VolkanBgNearBlack)
                                        .border(
                                            1.dp,
                                            if (selected) VolkanBlue else VolkanBlue.copy(alpha = 0.15f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedCategory = cat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (selected) VolkanBlue else VolkanMutedCyan,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "AKSESUAR VE ENTEGRASYONLAR:",
                            color = VolkanMutedCyan,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    items(actionsPool) { (key, label) ->
                        val isChecked = selectedActions.contains(key)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isChecked) VolkanCardNavy else Color.Transparent)
                                .clickable {
                                    if (isChecked) selectedActions.remove(key) else selectedActions.add(key)
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = {
                                    if (isChecked) selectedActions.remove(key) else selectedActions.add(key)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = VolkanBlue,
                                    checkmarkColor = VolkanBgNearBlack
                                )
                            )
                            Text(
                                text = label,
                                color = VolkanTextCyan,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (routineName.isNotBlank() && selectedActions.isNotEmpty()) {
                            onAddRoutine(
                                routineName,
                                selectedActions.toList(),
                                selectedCategory,
                                "08:15"
                            )
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VolkanBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Değişiklikleri Kaydet", color = VolkanBgNearBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("İptal Et", color = VolkanOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
