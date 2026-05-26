package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityLog
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityLogsScreen(
    logs: List<ActivityLog>,
    onClearLogs: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showVerifyDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = VolkanBgNearBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "SİSTEM GÜNLÜK PROTOKOLÜ",
                        color = VolkanBlue,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Geri Dön",
                            tint = VolkanBlue
                        )
                    }
                },
                actions = {
                    if (logs.isNotEmpty()) {
                        IconButton(onClick = { showVerifyDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = "Tümünü Temizle",
                                tint = VolkanOrange
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VolkanBgNearBlack
                )
            )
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
            
            // SECURITY AES BADGE CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(VolkanOrange.copy(alpha = 0.35f), Color.Transparent)),
                        RoundedCornerShape(14.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GppGood,
                            contentDescription = "AES Koruma",
                            tint = VolkanOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "AES 128-BIT VERİTABANI ŞİFRELEMESİ",
                            color = VolkanOrange,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Asistan veri tabanı adli dekompaj risklerine karşı tam korumalıdır. Tüm ses logları, rutine bağlı eylemler ve kullanıcı sorguları SQLite veri tabanına yazılmadan önce yerel kriptografik anahtarla şifrelenir ve yalnızca bu cihazda çözülür.",
                        color = VolkanMutedCyan,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Asistan Günlükleri (${logs.size})",
                    color = VolkanBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                
                Text(
                    text = "YEREL VERİERİŞİMİ",
                    color = VolkanMutedCyan,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            if (logs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Günlük Boş",
                            tint = VolkanMutedCyan.copy(alpha = 0.3f),
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            text = "Kayıt edilmiş bir cihaz faaliyeti yok.",
                            color = VolkanMutedCyan,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Gözetim paneli üzerinden sesli veya yazılı komut verin efendim.",
                            color = VolkanMutedCyan.copy(alpha = 0.6f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(logs) { log ->
                        val dateString = remember(log.timestamp) {
                            try {
                                val sdf = SimpleDateFormat("HH:mm:ss dd.MM.yyyy", Locale.getDefault())
                                sdf.format(Date(log.timestamp))
                            } catch (e: Exception) {
                                "-"
                            }
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, VolkanBlue.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (log.type) {
                                                    "VOICE_AI" -> VolkanBlue.copy(alpha = 0.15f)
                                                    "ROUTINE" -> VolkanOrange.copy(alpha = 0.15f)
                                                    else -> VolkanMutedCyan.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = log.type,
                                            color = when (log.type) {
                                                "VOICE_AI" -> VolkanBlue
                                                "ROUTINE" -> VolkanOrange
                                                else -> VolkanTextCyan
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = dateString,
                                        color = VolkanMutedCyan,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "KULLANICI SORGUSU:",
                                        color = VolkanMutedCyan,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = log.decryptedCommand,
                                        color = VolkanTextCyan,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "SİSTEM TARAFINDAN UYGULANAN ELEYM / CEVAP:",
                                        color = VolkanMutedCyan,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = log.decryptedResponse,
                                        color = VolkanBlue,
                                        fontSize = 12.sp
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))
                                    HorizontalDivider(color = VolkanBlue.copy(alpha = 0.08f), thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val shortEncData = log.encryptedCommand.take(15) + "..."
                                        Text(
                                            text = "[ŞİFRELİ SQL DEPOLAMA MUKAYESEMİZ]: $shortEncData",
                                            color = VolkanMutedCyan.copy(alpha = 0.45f),
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Şifreli Kolon",
                                            tint = VolkanOrange.copy(alpha = 0.4f),
                                            modifier = Modifier.size(11.dp)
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

    if (showVerifyDialog) {
        AlertDialog(
            onDismissRequest = { showVerifyDialog = false },
            containerColor = VolkanSurfaceNavy,
            title = {
                Text(
                    text = "GÜNLÜK PROTOKOLLERİ SİLİNSİN Mİ?",
                    color = VolkanOrange,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            },
            text = {
                Text(
                    text = "Bu işlem asistanınızda barınan geçmiş şifrelenmiş kayıtları tamamen imha edecektir efendim.",
                    color = VolkanTextCyan,
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearLogs()
                        showVerifyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VolkanOrange),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Evet, Verileri İmha Et", color = VolkanBgNearBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showVerifyDialog = false }) {
                    Text("İptal Et", color = VolkanMutedCyan, fontSize = 12.sp)
                }
            }
        )
    }
}
