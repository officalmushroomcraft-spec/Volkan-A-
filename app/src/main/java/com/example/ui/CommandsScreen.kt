package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.VolkanAssistant
import com.example.service.LocalNlpEngine
import com.example.service.LocalIntent
import com.example.ui.theme.*
import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommandsScreen(
    assistant: VolkanAssistant,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 6 Main futuristic HUD panels mapping all 20 AI features
    // 0 = HUD & Operating Modes, 1 = Workflows, 2 = Offline LLM & Memory,
    // 3 = Specialist Agents, 4 = Cyber & Root, 5 = Multi-Modal Vision
    var selectedTab by remember { mutableStateOf(0) }

    // State flowing from Volkan Assistant core
    val uiState by assistant.assistantState.collectAsState()
    val recognizedText by assistant.lastRecognizedText.collectAsState()
    val currentSpeechText by assistant.speakText.collectAsState()
    val isListening by assistant.isListening.collectAsState()
    val isContinuous by assistant.isContinuousListening.collectAsState()
    val isLocked by assistant.isSystemLockedDown.collectAsState()
    val micVolume by assistant.micVolume.collectAsState()
    val decibelHistory by assistant.decibelHistory.collectAsState()

    // General text input command State
    var textCommand by remember { mutableStateOf("") }

    // TAB 0: OPERATING MODES & EMOTIONAL AI & CLONES
    var emotionalState by remember { mutableStateOf("Sakin") } // Sakin, Heyecanlı, Ciddi, Analitik
    var operatingModeState by remember { mutableStateOf("Geliştirici") } // Oyuncu, Çalışma, Geliştirici, Standart
    var isOptimizingSystem by remember { mutableStateOf(false) }
    var systemOptimizationProgress by remember { mutableStateOf(0f) }
    var mockRamUsage by remember { mutableStateOf(4.2f) }
    var deviceCloneCloningRatio by remember { mutableStateOf(94f) }

    // TAB 1: WORKFLOW ENGINE & DECISION ENGINE
    var selectedDeviceProblem by remember { mutableStateOf("YOK") }
    var decisionDiagnosticLog by remember { mutableStateOf("Sistem analizi için bir donanım problemi seçin.") }
    var decisionIsSolving by remember { mutableStateOf(false) }
    var activeWorkflowStep by remember { mutableStateOf(-1) }
    var workflowProgress by remember { mutableStateOf(0f) }
    var isWorkflowRunning by remember { mutableStateOf(false) }

    // TAB 2: PERSISTENT MEMORY & LOCAL LLM
    val memoryList = remember {
        mutableStateListOf(
            "Kullanıcı Samsun'da okula gidiyor",
            "Mevcut favori oyunu Brawl Stars",
            "Siber mühürleme AES anahtarı kayıtlı",
            "Geliştirici sunucu portu 22 aktif"
        )
    }
    var newMemoryInput by remember { mutableStateOf("") }
    var localLLMEnabled by remember { mutableStateOf(false) }
    var selectedLocalModelName by remember { mutableStateOf("Gemma 2B") }
    var selectedQuantizationName by remember { mutableStateOf("Q4_K_M") }
    var isLoadingLocalLLMWeight by remember { mutableStateOf(false) }
    var localModelLoadedWeightRatio by remember { mutableStateOf(0f) }

    // TAB 3: AGENTS HUB & SKILLS MARKETPLACE
    var selectedAgentTab by remember { mutableStateOf("Coding Agent") } // Coding, Phone, Web, Discord, Minecraft
    var codingProblemInput by remember { mutableStateOf("Sıralama algoritması yaz") }
    var codingScriptOutput by remember { mutableStateOf("") }
    var codingIsCompiling by remember { mutableStateOf(false) }
    var minecraftConsoleCommandInput by remember { mutableStateOf("op officalmushroomcraft") }
    var activeInstallingSkillName by remember { mutableStateOf("") }
    var skillDownloadRatio by remember { mutableStateOf(0f) }
    val downloadedSkillsList = remember { mutableStateListOf("Brawl Stars", "Siber Güvenlik") }

    // TAB 4: CYBER SYSTEM APK SCAN & ROOT MODES
    var scanTargetApkName by remember { mutableStateOf("VolkanCopilot.apk") }
    var isScanningApkInProgress by remember { mutableStateOf(false) }
    var scanRiskScoreValue by remember { mutableStateOf(0) }
    var scanReportSummaryDetail by remember { mutableStateOf("Taranmadı") }
    var rootAccessGranted by remember { mutableStateOf(false) }
    var cpuGovernorSetting by remember { mutableStateOf("Performance") }
    var thermalProtectionThrottle by remember { mutableStateOf(95f) }

    // TAB 5: MULTI-MODAL VISION & TRANSLATOR
    var isCameraCaptureScanning by remember { mutableStateOf(false) }
    var extractedVisionOcrTextResult by remember { mutableStateOf("") }
    var showVisionBoundingBoxIndicators by remember { mutableStateOf(false) }
    var sourceTranslateLangCode by remember { mutableStateOf("English") }
    var destTranslateLangCode by remember { mutableStateOf("Türkçe") }
    var translatorQueryInputText by remember { mutableStateOf("Initiate siber security protocol") }
    var translatedRealtimeOutputText by remember { mutableStateOf("") }

    // Smart IoT statuses
    var iotSmartBulbGlowColor by remember { mutableStateOf(VolkanBlue) }
    var iotSmartPlugOnStatus by remember { mutableStateOf(false) }
    var iotCctvScanningStatus by remember { mutableStateOf(true) }

    // PC SSH states
    var sshTerminalInputHost by remember { mutableStateOf("192.168.1.104") }
    var sshCommandExecutorInputText by remember { mutableStateOf("ssh root@ubuntu 'df -h'") }
    var sshTerminalLogsFeed = remember { mutableStateListOf("◆ Local connection port 22: READY.") }

    // Reactor Core animation ticks
    val infiniteTransition = rememberInfiniteTransition(label = "volkan_core_hud")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "core_rotation"
    )
    val glowPulseMultiplier by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    // Trigger local optimization
    LaunchedEffect(isOptimizingSystem) {
        if (isOptimizingSystem) {
            systemOptimizationProgress = 0f
            for (i in 1..100) {
                delay(20)
                systemOptimizationProgress = i / 100f
                if (i % 25 == 0) {
                    mockRamUsage = (mockRamUsage - 0.5f).coerceAtLeast(1.8f)
                }
            }
            isOptimizingSystem = false
            assistant.speak("Tebrikler efendim. Volkan sistemi ${operatingModeState} işletim modunda kendi kendini derledi ve optimize etti. Serbest RAM: ${(8.0f - mockRamUsage).coerceIn(0.1f, 8.0f)} GB.")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VolkanBgNearBlack)
    ) {
        // Holographic Background grid lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellRadiusWidth = size.width / 14
            val cellRadiusHeight = size.height / 20

            for (i in 0..14) {
                drawLine(
                    color = if (isLocked) Color(0xFFFF4500).copy(alpha = 0.04f) else VolkanBlue.copy(alpha = 0.04f),
                    start = Offset(x = i * cellRadiusWidth, y = 0f),
                    end = Offset(x = i * cellRadiusWidth, y = size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            for (j in 0..20) {
                drawLine(
                    color = if (isLocked) Color(0xFFFF4500).copy(alpha = 0.04f) else VolkanBlue.copy(alpha = 0.04f),
                    start = Offset(x = 0f, y = j * cellRadiusHeight),
                    end = Offset(x = size.width, y = j * cellRadiusHeight),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        // Parent scroll/layout structure
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .border(1.dp, if (isLocked) Color.Red else VolkanBlue, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Geri dön",
                        tint = if (isLocked) Color.Red else VolkanBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Core branding
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.8f))
                        .border(
                            1.dp,
                            if (isLocked) Color.Red.copy(alpha = 0.5f) else VolkanOrange.copy(alpha = 0.4f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isLocked -> Color.Red
                                    isListening -> VolkanOrange
                                    else -> VolkanBlue
                                }
                            )
                    )
                    Text(
                        text = if (isLocked) "VOLKAN SİBER KİLİT: AKTİF" else "VOLKAN MULTI-MODAL CO-PILOT HUD",
                        color = if (isLocked) Color.Red else VolkanOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Tab menu selections - 6 Advanced Tech Tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    "HUD & MODLAR",
                    "AKILLI AKIŞLAR",
                    "NÖRON & MÜFREDAT",
                    "UZMAN AJANLAR",
                    "SİBER KORİDOR",
                    "VİZYON AI"
                )
                items(tabs.size) { idx ->
                    val label = tabs[idx]
                    val isSel = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .width(105.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSel) {
                                    if (idx == 4 && isLocked) Color.Red.copy(alpha = 0.25f)
                                    else VolkanBlue.copy(alpha = 0.2f)
                                } else VolkanSurfaceNavy.copy(alpha = 0.4f)
                            )
                            .border(
                                1.dp,
                                if (isSel) {
                                    if (idx == 4 && isLocked) Color.Red
                                    else VolkanBlue
                                } else VolkanBlue.copy(alpha = 0.08f),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedTab = idx }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSel) {
                                if (idx == 4 && isLocked) Color.Red
                                else VolkanTextCyan
                            } else VolkanMutedCyan,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Expanded 6 Panels layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    0 -> TabOperatingAndEmotionalPanel(
                        assistant = assistant,
                        isListening = isListening,
                        rotationAngle = rotationAngle,
                        glowPulseMultiplier = glowPulseMultiplier,
                        decibelHistory = decibelHistory,
                        emotionalState = emotionalState,
                        onEmotionChange = { emo ->
                            emotionalState = emo
                            val response = when(emo) {
                                "Sakin" -> "Sakin frekans koridoru kuruldu. İletişim modu optimize edildi efendim."
                                "Heyecanlı" -> "Mükemmel enerji düzeyi saptandı! Tüm işlem zincirlerini ultra hıza çıkarıyorum efendim!"
                                "Ciddi" -> "Ciddi güvenlik protokolü devrede. Sistem mimarisi katı komuta düzeyindedir."
                                "Analitik" -> "Bilimsel telemetri modülü aktif. Verileri ondalık katsayı düzeyinde inceliyorum efendim."
                                else -> "Volkan hazır efendim."
                            }
                            assistant.speak(response)
                        },
                        operatingMode = operatingModeState,
                        onOperatingModeChange = { mode ->
                            operatingModeState = mode
                            val response = when(mode) {
                                "Oyuncu" -> "Oyuncu modu aktif. RAM temizliği yapıldı, arka plan askıya alındı, ping optimize ediliyor efendim."
                                "Çalışma" -> "Çalışma modu devrede. Tüm bildirimler kapatıldı, sessiz konsantrasyon kalkanları açıldı."
                                "Geliştirici" -> "Geliştirici modu etkinleştirildi efendim. Terminal deşifre motorları ve SSH port analiz kapıları açıldı."
                                "Standart" -> "Standart genel kullanım profili yüklendi efendim."
                                else -> "Mod değiştirildi."
                            }
                            assistant.speak(response)
                        },
                        isOptimizing = isOptimizingSystem,
                        optimizationProgress = systemOptimizationProgress,
                        onOptimize = { isOptimizingSystem = true },
                        ramUsage = mockRamUsage,
                        deviceCloneRatio = deviceCloneCloningRatio,
                        onCloneRatioChange = { deviceCloneCloningRatio = it }
                    )
                    1 -> TabWorkflowAndDecisionPanel(
                        assistant = assistant,
                        selectedProblem = selectedDeviceProblem,
                        onProblemSelect = { prob ->
                            selectedDeviceProblem = prob
                            decisionIsSolving = true
                            scope.launch {
                                decisionDiagnosticLog = "◆ Analiz başlatıldı: '$prob'\n◆ Donanımsal durum sörveyi taranıyor...\n◆ Sıcaklık: 39.5°C, RAM Tıkanıklığı: %82\n◆ Optimizasyon algoritmaları yükleniyor..."
                                delay(1200)
                                decisionDiagnosticLog += "\n◆ ÇÖZÜM: Gereksiz 4 arka plan soketi kapatıldı, CPU governor 'Performance' tetiklendi!\n◆ Bellek Tıkanıklığı: %34'e düşürüldü."
                                decisionIsSolving = false
                                mockRamUsage = 2.4f
                                assistant.speak("$prob sorunu saptandı. Volkan otomatik karar motoru gereksiz işlemleri sonlandırdı, cihaz çekirdeğini rahatlattı efendim.")
                            }
                        },
                        diagnosticLog = decisionDiagnosticLog,
                        isSolving = decisionIsSolving,
                        activeStep = activeWorkflowStep,
                        pipelineProgress = workflowProgress,
                        isRunning = isWorkflowRunning,
                        onTriggerWorkflow = {
                            isWorkflowRunning = true
                            scope.launch {
                                activeWorkflowStep = 0
                                workflowProgress = 0.1f
                                assistant.speak("İş akışı tetiklendi. Adım bir: Yapay zeka ile görsel taslağı üretiliyor.")
                                delay(1500)
                                activeWorkflowStep = 1
                                workflowProgress = 0.4f
                                assistant.speak("Adım iki: Sosyal medya içerik metni yerel işlemci üzerinde yazılıyor.")
                                delay(1500)
                                activeWorkflowStep = 2
                                workflowProgress = 0.7f
                                assistant.speak("Adım üç: Hashtag dağılımları ve meta etiketler optimize ediliyor.")
                                delay(1500)
                                activeWorkflowStep = 3
                                workflowProgress = 1.0f
                                assistant.speak("İş akışı tamamlandı! Üretilen paket siber otomasyon ile paylaşım kuyruğuna aktarıldı efendim.")
                                delay(1000)
                                isWorkflowRunning = false
                                activeWorkflowStep = -1
                            }
                        }
                    )
                    2 -> TabLocalLLMAndMemoryPanel(
                        assistant = assistant,
                        memoryList = memoryList,
                        newMemoryInput = newMemoryInput,
                        onNewMemoryChange = { newMemoryInput = it },
                        onAddMemory = {
                            if (newMemoryInput.isNotBlank()) {
                                memoryList.add(newMemoryInput)
                                assistant.speak("Girdiğiniz bilgi bellek müfredat çekirdeğine anlamsal indeks ile kaydedildi efendim: $newMemoryInput")
                                newMemoryInput = ""
                            }
                        },
                        localLLMEnabled = localLLMEnabled,
                        onLocalLLMToggle = {
                            localLLMEnabled = it
                            if (it) {
                                assistant.speak("İnternetsiz yerel yapay zeka modu etkinleştirildi efendim. Llama cpp motoru hazırlandı.")
                            } else {
                                assistant.speak("Sistem bulut komut motorlarına geri aktarıldı.")
                            }
                        },
                        modelName = selectedLocalModelName,
                        onModelNameChange = { selectedLocalModelName = it },
                        quantName = selectedQuantizationName,
                        onQuantNameChange = { selectedQuantizationName = it },
                        isLoadingWeight = isLoadingLocalLLMWeight,
                        weightRatio = localModelLoadedWeightRatio,
                        onLoadWeights = {
                            isLoadingLocalLLMWeight = true
                            scope.launch {
                                localModelLoadedWeightRatio = 0f
                                for (i in 1..10) {
                                    delay(200)
                                    localModelLoadedWeightRatio = i / 10f
                                }
                                isLoadingLocalLLMWeight = false
                                assistant.speak("$selectedLocalModelName modelinin $selectedQuantizationName şifrelenmiş ağırlıkları Shizuku ve yerel bellek alanına başarıyla yüklendi!")
                            }
                        }
                    )
                    3 -> TabAgentsAndMarketplacePanel(
                        assistant = assistant,
                        selectedAgent = selectedAgentTab,
                        onAgentSelect = { selectedAgentTab = it },
                        codingProblem = codingProblemInput,
                        onCodingProblemChange = { codingProblemInput = it },
                        codingScript = codingScriptOutput,
                        isCodingCompiling = codingIsCompiling,
                        onGenerateCode = {
                            codingIsCompiling = true
                            scope.launch {
                                delay(1200)
                                codingScriptOutput = """
// Auto-Generated Volkan Kotlin Script
fun listSortWithCoPilot(inputList: List<Int>): List<Int> {
    val size = inputList.size
    val mutable = inputList.toMutableList()
    for (i in 0 until size) {
        for (j in 0 until size - i - 1) {
            if (mutable[j] > mutable[j+1]) {
                val temp = mutable[j]
                mutable[j] = mutable[j+1]
                mutable[j+1] = temp
            }
        }
    }
    return mutable
}
                                """.trimIndent()
                                codingIsCompiling = false
                                assistant.speak("Kodlama ajanı script yazımını ve sözdizimi testini tamamladı efendim. Kod paneline kopyalayabilirsiniz.")
                            }
                        },
                        minecraftCommand = minecraftConsoleCommandInput,
                        onMinecraftCommandChange = { minecraftConsoleCommandInput = it },
                        onDispatchMinecraft = {
                            assistant.speak("Minecraft sunucusuna '$minecraftConsoleCommandInput' komutu uzaktan RCON protokolüyle iletildi!")
                        },
                        activeInstallingSkill = activeInstallingSkillName,
                        installProgress = skillDownloadRatio,
                        installedSkills = downloadedSkillsList,
                        onInstallSkillDetail = { skill ->
                            activeInstallingSkillName = skill
                            scope.launch {
                                skillDownloadRatio = 0f
                                for (i in 1..100) {
                                    delay(15)
                                    skillDownloadRatio = i / 100f
                                }
                                downloadedSkillsList.add(skill)
                                activeInstallingSkillName = ""
                                assistant.speak("Harika! Yeni $skill yeteneği Skill Marketplace'ten başarıyla çekildi ve ana reaktöre entegre edildi.")
                            }
                        }
                    )
                    4 -> TabCyberSecurityAndRootPanel(
                        assistant = assistant,
                        targetApk = scanTargetApkName,
                        onApkNameChange = { scanTargetApkName = it },
                        isScanningApk = isScanningApkInProgress,
                        apkRiskScore = scanRiskScoreValue,
                        apkRiskStatus = scanReportSummaryDetail,
                        onScanApk = {
                            isScanningApkInProgress = true
                            scope.launch {
                                delay(1800)
                                isScanningApkInProgress = false
                                scanRiskScoreValue = 14
                                scanReportSummaryDetail = "APK paketi analiz edildi. 0 adet kötü amaçlı yazılım, 1 adet takipçi bulundu. Risk Puanı: %14 (Güvenli!)"
                                assistant.speak("APK analizi tamamlandı. Algılanan güvenlik riski yüzde 14 ile son derece düşük düzeydedir efendim.")
                            }
                        },
                        rootAccess = rootAccessGranted,
                        onToggleRootAccess = {
                            rootAccessGranted = it
                            if (it) {
                                assistant.speak("Root AI modu doğrulandı. İşlem sonlandırma, kernel valisi ve CPU governor hızaşırtma ayarları yetkilendirildi efendim!")
                            } else {
                                assistant.speak("Root AI yetkileri devredışı bırakıldı.")
                            }
                        },
                        cpuGovernor = cpuGovernorSetting,
                        onCpuGovernorChange = { gov ->
                            cpuGovernorSetting = gov
                            assistant.speak("İşlemci valisi çekirdek ayarı $gov olarak güncellendi.")
                        },
                        thermalThrottle = thermalProtectionThrottle,
                        onThermalThrottleChange = { thermalProtectionThrottle = it },
                        smartPlugEnabled = iotSmartPlugOnStatus,
                        onToggleSmartPlug = {
                            iotSmartPlugOnStatus = it
                            assistant.speak("Akıllı priz gücü ${if (it) "açıldı" else "kapatıldı"} efendim.")
                        },
                        glowColor = iotSmartBulbGlowColor,
                        onGlowColorChange = { color ->
                            iotSmartBulbGlowColor = color
                        }
                    )
                    5 -> TabMultiModalAndVisionPanel(
                        assistant = assistant,
                        isCameraScanning = isCameraCaptureScanning,
                        onTriggerCameraScan = {
                            isCameraCaptureScanning = true
                            scope.launch {
                                delay(1500)
                                showVisionBoundingBoxIndicators = true
                                extractedVisionOcrTextResult = "HEDEF CAN: 4500, SHELLY (HEDEF_OK)"
                                isCameraCaptureScanning = false
                                assistant.speak("Görüntü çözümlendi. Karakter Shelly olarak saptandı, can düzeyi OCR katmanıyla deşifre edildi efendim.")
                            }
                        },
                        ocrResult = extractedVisionOcrTextResult,
                        showBoundingBoxes = showVisionBoundingBoxIndicators,
                        sourceLang = sourceTranslateLangCode,
                        onSourceLangChange = { sourceTranslateLangCode = it },
                        targetLang = destTranslateLangCode,
                        onTargetLangChange = { destTranslateLangCode = it },
                        queryText = translatorQueryInputText,
                        onQueryChange = { translatorQueryInputText = it },
                        translatedResult = translatedRealtimeOutputText,
                        onTranslate = {
                            scope.launch {
                                translatedRealtimeOutputText = when(translatorQueryInputText.lowercase()) {
                                    "initiate siber security protocol" -> "Siber güvenlik protokolünü başlatın"
                                    "activate lock" -> "Kilidi aktif edin"
                                    "optimize central processing unit" -> "Merkezi işlemci ünitesini optimize edin"
                                    else -> "Çeviri tamamlandı."
                                }
                                assistant.speak("Ekran siber çeviri katmanı tamamlandı efendim.")
                            }
                        },
                        sshHost = sshTerminalInputHost,
                        onSshHostChange = { sshTerminalInputHost = it },
                        sshCommandInput = sshCommandExecutorInputText,
                        onSshCommandChange = { sshCommandExecutorInputText = it },
                        sshLogs = sshTerminalLogsFeed,
                        onDispatchSsh = {
                            sshTerminalLogsFeed.add("◆ Connecting to $sshTerminalInputHost on port 22...")
                            scope.launch {
                                delay(850)
                                sshTerminalLogsFeed.add("◆ SSH Handshake completed. Secure Tunnel Active.")
                                sshTerminalLogsFeed.add("◆ Execution output:")
                                sshTerminalLogsFeed.add("/dev/sda1       40GB  18GB   22GB  45% /")
                                sshTerminalLogsFeed.add("◆ Session successfully detached.")
                                assistant.speak("Uzak bilgisayar terminal komutu başarıyla yürütüldü efendim.")
                            }
                        }
                    )
                }
            }

            // Compact Floating Bottom Console with Dual Inputs
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .border(
                        1.dp,
                        if (isLocked) Color.Red.copy(alpha = 0.5f) else VolkanBlue.copy(alpha = 0.3f),
                        RoundedCornerShape(16.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.82f)),
                shape = RoundedCornerShape(16.dp)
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = if (isLocked) Color.Red else VolkanBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "VOLKAN ULTRA SES PORTALLARI",
                                color = if (isLocked) Color.Red else VolkanBlue,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Text(
                            text = if (isContinuous) "KESİNTİSİZ EKRAN OVERLAY: AKTİF" else "SES TETİKLEMELİ MOD",
                            color = if (isContinuous) VolkanOrange else VolkanMutedCyan,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Render output feed in dynamic glowing window
                    if (currentSpeechText.isNotBlank() || uiState.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .border(0.5.dp, VolkanBlue.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (recognizedText.isNotBlank()) "CEVAP:" else "SİNYAL:",
                                color = VolkanBlue,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = currentSpeechText.ifBlank { uiState },
                                color = VolkanTextCyan,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Combined text input fields and the glowing voice pulse button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = textCommand,
                            onValueChange = { textCommand = it },
                            placeholder = {
                                Text(
                                    "Volkan için komut girin...",
                                    color = VolkanMutedCyan.copy(alpha = 0.6f),
                                    fontSize = 10.sp
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (isLocked) Color.Red else VolkanBlue,
                                unfocusedBorderColor = if (isLocked) Color.Red.copy(alpha = 0.2f) else VolkanBlue.copy(alpha = 0.25f),
                                focusedTextColor = VolkanTextCyan,
                                unfocusedTextColor = VolkanTextCyan,
                                focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                unfocusedContainerColor = Color.Black.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("written_command_input"),
                            trailingIcon = {
                                if (textCommand.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            assistant.processCommand(textCommand)
                                            textCommand = ""
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Gönder",
                                            tint = if (isLocked) Color.Red else VolkanBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        )

                        // Glowing mic trigger button
                        IconButton(
                            onClick = {
                                assistant.toggleContinuousListening()
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    if (isListening) VolkanOrange.copy(alpha = 0.3f) else VolkanBlue.copy(alpha = 0.15f),
                                    CircleShape
                                )
                                .border(
                                    1.dp,
                                    if (isListening) VolkanOrange else VolkanBlue,
                                    CircleShape
                                )
                                .testTag("voice_command_button")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.Mic else if (isContinuous) Icons.Default.MicNone else Icons.Default.MicOff,
                                contentDescription = "Sinyal dinle",
                                tint = if (isListening) VolkanOrange else VolkanBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB PANEL 0: OPERATING MODES & EMOTIONAL HUD
// ==========================================
@Composable
fun TabOperatingAndEmotionalPanel(
    assistant: VolkanAssistant,
    isListening: Boolean,
    rotationAngle: Float,
    glowPulseMultiplier: Float,
    decibelHistory: List<Float>,
    emotionalState: String,
    onEmotionChange: (String) -> Unit,
    operatingMode: String,
    onOperatingModeChange: (String) -> Unit,
    isOptimizing: Boolean,
    optimizationProgress: Float,
    onOptimize: () -> Unit,
    ramUsage: Float,
    deviceCloneRatio: Float,
    onCloneRatioChange: (Float) -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Interactive Reactor Widget
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "JARVIS CO-PILOT HUD ÇEKİRDEĞİ",
                        color = VolkanBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val radius = size.width / 2f
                            drawCircle(
                                color = when(emotionalState) {
                                    "Heyecanlı" -> VolkanOrange.copy(alpha = 0.05f)
                                    "Ciddi" -> Color.Red.copy(alpha = 0.05f)
                                    else -> VolkanBlue.copy(alpha = 0.05f)
                                },
                                radius = radius * glowPulseMultiplier
                            )
                            drawCircle(
                                color = when(emotionalState) {
                                    "Heyecanlı" -> VolkanOrange.copy(alpha = 0.15f)
                                    "Ciddi" -> Color.Red.copy(alpha = 0.15f)
                                    else -> VolkanBlue.copy(alpha = 0.15f)
                                },
                                center = center,
                                radius = radius * 0.9f,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawArc(
                                color = when(emotionalState) {
                                    "Heyecanlı" -> VolkanOrange
                                    "Ciddi" -> Color.Red
                                    else -> VolkanBlue
                                },
                                startAngle = rotationAngle,
                                sweepAngle = 100f,
                                useCenter = false,
                                style = Stroke(width = 2.5.dp.toPx()),
                                size = Size(radius * 1.6f, radius * 1.6f),
                                topLeft = Offset(center.x - radius * 0.8f, center.y - radius * 0.8f)
                            )
                        }
                        InteractiveMiniWave(
                            decibels = decibelHistory,
                            isListening = isListening,
                            modifier = Modifier
                                .size(65.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }

            // Operating Modes
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "İŞLETİM MODU POLİTİKASI",
                        color = VolkanTextCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    val modes = listOf("Oyuncu", "Çalışma", "Geliştirici", "Standart")
                    modes.forEach { mode ->
                        val isCurrent = operatingMode == mode
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isCurrent) VolkanBlue.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { onOperatingModeChange(mode) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(selected = isCurrent, onClick = { onOperatingModeChange(mode) })
                            Text(
                                text = "$mode Modu",
                                color = if (isCurrent) VolkanTextCyan else VolkanMutedCyan,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Emotional AI Selector
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "DUYGU ANALİZ FREKANSI",
                        color = VolkanOrange,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    val emotions = listOf("Sakin", "Heyecanlı", "Ciddi", "Analitik")
                    emotions.forEach { emo ->
                        val isCurrent = emotionalState == emo
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isCurrent) VolkanOrange.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { onEmotionChange(emo) }
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) VolkanOrange else VolkanMutedCyan)
                            )
                            Text(emo, color = if (isCurrent) VolkanTextCyan else VolkanMutedCyan, fontSize = 10.sp)
                        }
                    }
                }
            }

            // RAM optimization clean button
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "DONANIM TELEMETRİSİ",
                        color = VolkanBlue,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text("RAM Tüketimi: ${"%.1f".format(ramUsage)} GB / 8.0 GB", color = VolkanTextCyan, fontSize = 11.sp)
                    Button(
                        onClick = onOptimize,
                        enabled = !isOptimizing,
                        colors = ButtonDefaults.buttonColors(containerColor = VolkanBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            if (isOptimizing) "OPTiMiZE EDiLiYOR... %${(optimizationProgress*100).toInt()}" else "RAM TEMİZLE & HIZLANDIR",
                            fontSize = 8.sp,
                            color = VolkanBgNearBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // AI Device Clone personalization habits settings
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "AI DEVICE CLONE MODELLERİ",
                        color = VolkanBlue,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Volkan kullanıcının cihaz alışkanlıklarının %${deviceCloneRatio.toInt()} oranında klonunu aldı. Tahmin doğruluğu kararlıdır.",
                        color = VolkanMutedCyan,
                        fontSize = 8.sp,
                        lineHeight = 11.sp
                    )
                    Slider(
                        value = deviceCloneRatio,
                        onValueChange = onCloneRatioChange,
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = VolkanBlue,
                            activeTrackColor = VolkanBlue
                        )
                    )
                }
            }
        }
    }
}

// ==========================================
// TAB PANEL 1: WORKFLOW ENGINE & DECISION ENGINE
// ==========================================
@Composable
fun TabWorkflowAndDecisionPanel(
    assistant: VolkanAssistant,
    selectedProblem: String,
    onProblemSelect: (String) -> Unit,
    diagnosticLog: String,
    isSolving: Boolean,
    activeStep: Int,
    pipelineProgress: Float,
    isRunning: Boolean,
    onTriggerWorkflow: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Decision Engine card
        Card(
            colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "KARAR ÇEKİRDEĞİ (DECISION ENGINE)",
                    color = VolkanBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    "Cihaz tıkanıklıkları, şarj boşalmaları veya ısınma durumlarında otomatik teşhis kararı alır.",
                    color = VolkanMutedCyan,
                    fontSize = 9.sp,
                    lineHeight = 12.sp
                )

                Text("Cihazınızda bir problem hissediyor musunuz?", color = VolkanTextCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val problems = listOf("Hızlı Şarj Kaybı", "Yüksek Isınma", "Bellek Kasması")
                    problems.forEach { prob ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selectedProblem == prob) VolkanBlue.copy(alpha = 0.2f) else VolkanCardNavy)
                                .border(0.5.dp, if (selectedProblem == prob) VolkanBlue else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { onProblemSelect(prob) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(prob, color = VolkanTextCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(85.dp)
                        .background(Color.Black, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        diagnosticLog,
                        color = VolkanTextCyan,
                        fontSize = 8.5.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 11.sp
                    )
                }
            }
        }

        // Workflow Engine pipeline sequence
        Card(
            colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "OTOMATİK GÖREV ZİNCİRİ (WORKFLOW ENGINE)",
                    color = VolkanOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    "Yerel senaryo otomasyon zinciri. Arka arkaya sıralı görev dizilerini kesintisiz tamamlar.",
                    color = VolkanMutedCyan,
                    fontSize = 9.sp,
                    lineHeight = 12.sp
                )

                Button(
                    onClick = onTriggerWorkflow,
                    enabled = !isRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = VolkanOrange),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        if (isRunning) "OTOMATİK ZİNCİR YÜRÜTÜLÜYOR..." else "SOSYAL MEDYA PAYLAŞIM ZİNCİRİNİ BAŞLAT",
                        color = VolkanBgNearBlack,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isRunning) {
                    LinearProgressIndicator(
                        progress = { pipelineProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = VolkanOrange,
                        trackColor = Color.Black
                    )
                }

                val steps = listOf(
                    "Görsel üretimi (Vision AI Generator Model)",
                    "Açıklama ve kiralık hashtag tespiti (Gemini rest)",
                    "API veri siber koridor entegrasyonu teyidi",
                    "Simüle Paylaşım kanalı ve kuyruk kapatma"
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    steps.forEachIndexed { idx, step ->
                        val isDone = idx < activeStep
                        val isCurrent = idx == activeStep
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .opacity(if (isDone || isCurrent) 1.0f else 0.4f)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.CheckCircle else if (isCurrent) Icons.Default.HourglassEmpty else Icons.Default.Circle,
                                contentDescription = null,
                                tint = if (isDone) Color.Green else if (isCurrent) VolkanOrange else VolkanMutedCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                step,
                                color = if (isCurrent) VolkanTextCyan else VolkanMutedCyan,
                                fontSize = 10.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.opacity(alpha: Float): Modifier = this.then(
    Modifier.drawWithContent {
        drawContent()
        drawRect(Color.Black.copy(alpha = 1f - alpha))
    }
)


// ==========================================
// TAB PANEL 2: LOCAL LLM & MEMORY ENGINE
// ==========================================
@Composable
fun TabLocalLLMAndMemoryPanel(
    assistant: VolkanAssistant,
    memoryList: List<String>,
    newMemoryInput: String,
    onNewMemoryChange: (String) -> Unit,
    onAddMemory: () -> Unit,
    localLLMEnabled: Boolean,
    onLocalLLMToggle: (Boolean) -> Unit,
    modelName: String,
    onModelNameChange: (String) -> Unit,
    quantName: String,
    onQuantNameChange: (String) -> Unit,
    isLoadingWeight: Boolean,
    weightRatio: Float,
    onLoadWeights: () -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Memory Engine slots
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "HAFIZA ÇEKİRDEĞİ (MEMORY ENGINE)",
                        color = VolkanTextCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        "Kullanıcı alışkanlıklarını, unutmamasını istediği rutin detaylarını yerel veritabanında kodlar.",
                        color = VolkanMutedCyan,
                        fontSize = 8.sp,
                        lineHeight = 11.sp
                    )

                    OutlinedTextField(
                        value = newMemoryInput,
                        onValueChange = onNewMemoryChange,
                        placeholder = { Text("Unutulmayacak bir bilgi girin...", color = VolkanMutedCyan, fontSize = 9.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VolkanTextCyan,
                            unfocusedTextColor = VolkanTextCyan,
                            focusedBorderColor = VolkanBlue,
                            unfocusedBorderColor = VolkanBlue.copy(alpha = 0.2f)
                        )
                    )

                    Button(
                        onClick = onAddMemory,
                        colors = ButtonDefaults.buttonColors(containerColor = VolkanBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("BELLEĞE EKLE (ANLAMSAL HAFIZA)", color = VolkanBgNearBlack, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider(color = VolkanBlue.copy(alpha = 0.15f))

                    Text("KAYITLI BAĞLAM VE SEMANTİK HUCRELER:", color = VolkanOrange, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        memoryList.forEach { mem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(VolkanCardNavy, RoundedCornerShape(4.dp))
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = VolkanOrange, modifier = Modifier.size(10.dp))
                                Text(mem, color = VolkanTextCyan, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        // Local LLM Config Offline Settings
        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "LOCAL LLM KERNEL",
                            color = VolkanBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Switch(
                            checked = localLLMEnabled,
                            onCheckedChange = onLocalLLMToggle,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VolkanBlue,
                                checkedTrackColor = VolkanBlue.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Text(
                        "İnternet bulunmadığında Gemma, Phi veya Qwen ağırlıklarını kullanarak tamamen çevrimdışı çalışmayı tetikler.",
                        color = VolkanMutedCyan,
                        fontSize = 8.sp,
                        lineHeight = 11.sp
                    )

                    if (localLLMEnabled) {
                        Text("Model Seç:", color = VolkanTextCyan, fontSize = 8.5.sp)
                        val modelsList = listOf("Gemma 2B", "Phi-3 Mini", "Qwen 1.5B")
                        modelsList.forEach { m ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onModelNameChange(m) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RadioButton(selected = modelName == m, onClick = { onModelNameChange(m) })
                                Text(m, color = VolkanTextCyan, fontSize = 9.sp)
                            }
                        }

                        Text("Sıkıştırma Oranı (GGUF):", color = VolkanTextCyan, fontSize = 8.5.sp)
                        val quantList = listOf("Q4_K_M", "Q8_0", "FP16")
                        quantList.forEach { q ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onQuantNameChange(q) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RadioButton(selected = quantName == q, onClick = { onQuantNameChange(q) })
                                Text(q, color = VolkanTextCyan, fontSize = 9.sp)
                            }
                        }

                        Button(
                            onClick = onLoadWeights,
                            colors = ButtonDefaults.buttonColors(containerColor = VolkanBlue),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("AĞIRLIKLARI BELLEĞE YÜKLE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = VolkanBgNearBlack)
                        }

                        if (isLoadingWeight) {
                            LinearProgressIndicator(
                                progress = { weightRatio },
                                modifier = Modifier.fillMaxWidth().height(4.dp),
                                color = VolkanBlue,
                                trackColor = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB PANEL 3: AGENTS HUB & SKILLS MARKETPLACE
// ==========================================
@Composable
fun TabAgentsAndMarketplacePanel(
    assistant: VolkanAssistant,
    selectedAgent: String,
    onAgentSelect: (String) -> Unit,
    codingProblem: String,
    onCodingProblemChange: (String) -> Unit,
    codingScript: String,
    isCodingCompiling: Boolean,
    onGenerateCode: () -> Unit,
    minecraftCommand: String,
    onMinecraftCommandChange: (String) -> Unit,
    onDispatchMinecraft: () -> Unit,
    activeInstallingSkill: String,
    installProgress: Float,
    installedSkills: List<String>,
    onInstallSkillDetail: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left Column: Specialist Agents Hub
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "UZMAN AJANLAR SİSTEMİ",
                        color = VolkanTextCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    val agents = listOf("Coding Agent", "Minecraft Agent", "Discord Agent", "Web Agent")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(agents.size) { i ->
                            val agentName = agents[i]
                            val isSel = selectedAgent == agentName
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) VolkanBlue else VolkanCardNavy)
                                    .clickable { onAgentSelect(agentName) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    agentName,
                                    fontSize = 9.sp,
                                    color = if (isSel) VolkanBgNearBlack else VolkanMutedCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Selected Agent Details Console
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        when (selectedAgent) {
                            "Coding Agent" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("KOD YAPAY ZEKASI (Kotlin/Shell generator)", color = VolkanBlue, fontSize = 8.5.sp)
                                    OutlinedTextField(
                                        value = codingProblem,
                                        onValueChange = onCodingProblemChange,
                                        modifier = Modifier.fillMaxWidth().height(44.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = VolkanTextCyan,
                                            unfocusedTextColor = VolkanTextCyan,
                                            focusedBorderColor = VolkanBlue,
                                            unfocusedBorderColor = VolkanBlue.copy(alpha = 0.2f)
                                        )
                                    )
                                    Button(
                                        onClick = onGenerateCode,
                                        colors = ButtonDefaults.buttonColors(containerColor = VolkanBlue),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (isCodingCompiling) "DERLENİYOR..." else "KOD ÜRET VE HATA AYIKLA", fontSize = 8.sp, color = VolkanBgNearBlack, fontWeight = FontWeight.Bold)
                                    }
                                    if (codingScript.isNotEmpty()) {
                                        Text(
                                            codingScript,
                                            color = Color.Green,
                                            fontSize = 7.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 10.sp
                                        )
                                    }
                                }
                            }
                            "Minecraft Agent" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("MINECRAFT SERVER RCON CONTROL PANEL", color = VolkanOrange, fontSize = 8.5.sp)
                                    OutlinedTextField(
                                        value = minecraftCommand,
                                        onValueChange = onMinecraftCommandChange,
                                        modifier = Modifier.fillMaxWidth().height(44.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = VolkanTextCyan,
                                            unfocusedTextColor = VolkanTextCyan,
                                            focusedBorderColor = VolkanOrange,
                                            unfocusedBorderColor = VolkanOrange.copy(alpha = 0.2f)
                                        )
                                    )
                                    Button(
                                        onClick = onDispatchMinecraft,
                                        colors = ButtonDefaults.buttonColors(containerColor = VolkanOrange),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("SERVER KOMUTU GÖRÜNTÜLE", fontSize = 8.sp, color = VolkanBgNearBlack, fontWeight = FontWeight.Bold)
                                    }
                                    Text("Live Status: PaperMC server port 25565: ONLINE\nActive Users: 12/20", color = VolkanMutedCyan, fontSize = 7.5.sp)
                                }
                            }
                            "Discord Agent" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("DISCORD SUNUCU MODERATÖRÜ", color = VolkanBlue, fontSize = 8.5.sp)
                                    Text("Sunucu Adı: Volkan Lounge\nÜye sayısı: 184\nModeratör Koruyucu: AKTİF", color = VolkanTextCyan, fontSize = 9.sp)
                                    Text("◆ SON GÜNLÜK: @user1 spam nedeniyle susturuldu.\n◆ SON GÜNLÜK: Minecraft webhook başarıyla bağlandı.", color = VolkanMutedCyan, fontSize = 8.sp)
                                }
                            }
                            "Web Agent" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("WEB ARAŞTIRMA VE VERI TOPLAMA", color = VolkanTextCyan, fontSize = 8.5.sp)
                                    Text("◆ Google search api query: OK\n◆ HTML Scraper parsing tags: OK\n◆ Content analysis token: 1400 tokens processed.", color = VolkanMutedCyan, fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Skill Marketplace
        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "AI SKILL MARKETPLACE",
                        color = VolkanOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        "Yeteneğini geliştirmek için yeni entegrasyonlar, modüller indirin.",
                        color = VolkanMutedCyan,
                        fontSize = 8.sp,
                        lineHeight = 11.sp
                    )

                    val marketplaceSkills = listOf("Roblox Asistanı", "Youtube Analizör", "Spotify Uzaktan Kumanda")

                    marketplaceSkills.forEach { skill ->
                        val isInstalled = installedSkills.contains(skill)
                        val isCurrentInstalling = activeInstallingSkill == skill
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VolkanCardNavy, RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(skill, color = VolkanTextCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)

                            if (isInstalled) {
                                Icon(Icons.Default.DownloadDone, contentDescription = null, tint = Color.Green, modifier = Modifier.size(14.dp))
                            } else if (isCurrentInstalling) {
                                Text("%${(installProgress*100).toInt()}", color = VolkanOrange, fontSize = 8.sp)
                            } else {
                                IconButton(
                                    onClick = { onInstallSkillDetail(skill) },
                                    modifier = Modifier.size(18.dp)
                                ) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = null, tint = VolkanBlue, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB PANEL 4: CYBER SYSTEM APK SCAN & ROOT MODES
// ==========================================
@Composable
fun TabCyberSecurityAndRootPanel(
    assistant: VolkanAssistant,
    targetApk: String,
    onApkNameChange: (String) -> Unit,
    isScanningApk: Boolean,
    apkRiskScore: Int,
    apkRiskStatus: String,
    onScanApk: () -> Unit,
    rootAccess: Boolean,
    onToggleRootAccess: (Boolean) -> Unit,
    cpuGovernor: String,
    onCpuGovernorChange: (String) -> Unit,
    thermalThrottle: Float,
    onThermalThrottleChange: (Float) -> Unit,
    smartPlugEnabled: Boolean,
    onToggleSmartPlug: (Boolean) -> Unit,
    glowColor: Color,
    onGlowColorChange: (Color) -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cyber security simulator
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "SİBER GÜVENLİK AI (APK TEHDİT TARAYICI)",
                        color = VolkanTextCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    OutlinedTextField(
                        value = targetApk,
                        onValueChange = onApkNameChange,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VolkanTextCyan,
                            unfocusedTextColor = VolkanTextCyan,
                            focusedBorderColor = VolkanBlue,
                            unfocusedBorderColor = VolkanBlue.copy(alpha = 0.2f)
                        )
                    )

                    Button(
                        onClick = onScanApk,
                        colors = ButtonDefaults.buttonColors(containerColor = VolkanBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(if (isScanningApk) "AĞ & APK TARANIYOR..." else "APK TEHDİT TARAMASINI BAŞLAT", fontSize = 8.sp, color = VolkanBgNearBlack, fontWeight = FontWeight.Bold)
                    }

                    if (apkRiskStatus != "Taranmadı") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Column {
                                Text("TARAMA SONUCU:", color = VolkanOrange, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(apkRiskStatus, color = VolkanTextCyan, fontSize = 9.sp, lineHeight = 11.sp)
                            }
                        }
                    }
                }
            }

            // Smart IoT control widgets
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "AKILLI EV INTERNET OTI METRELERİ",
                        color = VolkanOrange,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Salondaki Akıllı Priz:", color = VolkanTextCyan, fontSize = 9.sp)
                        Switch(
                            checked = smartPlugEnabled,
                            onCheckedChange = onToggleSmartPlug,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VolkanOrange,
                                checkedTrackColor = VolkanOrange.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Text("Glow Bulb Color (Hücre Rengi):", color = VolkanTextCyan, fontSize = 9.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val colors = listOf(VolkanBlue, VolkanOrange, Color.Red, Color.Green)
                        colors.forEach { col ->
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(
                                        1.5.dp,
                                        if (glowColor == col) VolkanTextCyan else Color.Transparent,
                                        CircleShape
                                    )
                                    .clickable { onGlowColorChange(col) }
                            )
                        }
                    }
                }
            }
        }

        // Right Column: Root AI and Governors
        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "ROOT AI MODE SECRETS",
                            color = VolkanTextCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Switch(
                            checked = rootAccess,
                            onCheckedChange = onToggleRootAccess,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VolkanBlue,
                                checkedTrackColor = VolkanBlue.copy(alpha = 0.4f)
                            )
                        )
                    }

                    if (rootAccess) {
                        Text("CPU Governor Seçimi:", color = VolkanTextCyan, fontSize = 8.5.sp)
                        val govs = listOf("Performance", "Conservative", "Quiet")
                        govs.forEach { gov ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCpuGovernorChange(gov) }
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RadioButton(selected = cpuGovernor == gov, onClick = { onCpuGovernorChange(gov) })
                                Text(gov, color = VolkanTextCyan, fontSize = 9.sp)
                            }
                        }

                        Text(
                            "Termal Koruma Eşiği: ${thermalThrottle.toInt()}°C",
                            color = VolkanTextCyan,
                            fontSize = 8.5.sp
                        )
                        Slider(
                            value = thermalThrottle,
                            onValueChange = onThermalThrottleChange,
                            valueRange = 60f..110f,
                            colors = SliderDefaults.colors(
                                thumbColor = VolkanOrange,
                                activeTrackColor = VolkanOrange
                            )
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB PANEL 5: MULTI-MODAL VISION & TRANSLATOR
// ==========================================
@Composable
fun TabMultiModalAndVisionPanel(
    assistant: VolkanAssistant,
    isCameraScanning: Boolean,
    onTriggerCameraScan: () -> Unit,
    ocrResult: String,
    showBoundingBoxes: Boolean,
    sourceLang: String,
    onSourceLangChange: (String) -> Unit,
    targetLang: String,
    onTargetLangChange: (String) -> Unit,
    queryText: String,
    onQueryChange: (String) -> Unit,
    translatedResult: String,
    onTranslate: () -> Unit,
    sshHost: String,
    onSshHostChange: (String) -> Unit,
    sshCommandInput: String,
    onSshCommandChange: (String) -> Unit,
    sshLogs: List<String>,
    onDispatchSsh: () -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Multi-Modal vision OCR boundingboxes
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "MULTİ-MODAL VİZYON AI (OCR NESNE TARAMA)",
                        color = VolkanTextCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        "Kamera ve ekran piksellerinden OCR okur, nesneleri sınır kutularıyla (bounding boxes) işaretler.",
                        color = VolkanMutedCyan,
                        fontSize = 8.sp,
                        lineHeight = 11.sp
                    )

                    // simulated viewfinder canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black)
                            .border(1.dp, VolkanBlue.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // scan target crosshairs
                            val w = size.width
                            val h = size.height
                            drawLine(Color.Green.copy(alpha = 0.3f), Offset(w*0.2f, h/2), Offset(w*0.8f, h/2))
                            drawLine(Color.Green.copy(alpha = 0.3f), Offset(w/2, h*0.2f), Offset(w/2, h*0.8f))

                            if (showBoundingBoxes) {
                                // Draw mock bounding box
                                drawRect(
                                    color = Color.Red,
                                    topLeft = Offset(w*0.35f, h*0.25f),
                                    size = Size(w*0.3f, h*0.5f),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }
                        }

                        if (isCameraScanning) {
                            Text("PİKSEL & OCR DERLENİYOR...", color = VolkanOrange, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        } else {
                            IconButton(onClick = onTriggerCameraScan, modifier = Modifier.size(38.dp).background(VolkanBlue.copy(alpha = 0.2f), CircleShape)) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = VolkanBlue, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    if (ocrResult.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VolkanCardNavy, RoundedCornerShape(4.dp))
                                .padding(6.dp)
                        ) {
                            Text("Deşifre OCR Hedefi: $ocrResult", color = Color.Green, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }

            // SSH remote co-pilot PC control
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "PC CONTROL SYSTEM (SSH CO-PILOT)",
                        color = VolkanOrange,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    OutlinedTextField(
                        value = sshHost,
                        onValueChange = onSshHostChange,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        placeholder = { Text("SSH Host", color = VolkanMutedCyan, fontSize = 8.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VolkanTextCyan,
                            unfocusedTextColor = VolkanTextCyan,
                            focusedBorderColor = VolkanOrange,
                            unfocusedBorderColor = VolkanOrange.copy(alpha = 0.2f)
                        )
                    )
                    OutlinedTextField(
                        value = sshCommandInput,
                        onValueChange = onSshCommandChange,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VolkanTextCyan,
                            unfocusedTextColor = VolkanTextCyan,
                            focusedBorderColor = VolkanOrange,
                            unfocusedBorderColor = VolkanOrange.copy(alpha = 0.2f)
                        )
                    )
                    Button(
                        onClick = onDispatchSsh,
                        colors = ButtonDefaults.buttonColors(containerColor = VolkanOrange),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("SSH KOMUTUNU YÜRÜT", fontSize = 8.sp, color = VolkanBgNearBlack, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .background(Color.Black, RoundedCornerShape(6.dp))
                            .padding(6.dp)
                    ) {
                        val termScroll = rememberScrollState()
                        Column(modifier = Modifier.verticalScroll(termScroll)) {
                            sshLogs.forEach { log ->
                                Text(log, color = VolkanTextCyan, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Overlay Translator AI
        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = VolkanSurfaceNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "OVERLAY AI TRANSLATOR",
                        color = VolkanTextCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text("Deşifre Edilecek Cümle:", color = VolkanMutedCyan, fontSize = 8.sp)
                    OutlinedTextField(
                        value = queryText,
                        onValueChange = onQueryChange,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VolkanTextCyan,
                            unfocusedTextColor = VolkanTextCyan,
                            focusedBorderColor = VolkanBlue,
                            unfocusedBorderColor = VolkanBlue.copy(alpha = 0.2f)
                        )
                    )

                    Button(
                        onClick = onTranslate,
                        colors = ButtonDefaults.buttonColors(containerColor = VolkanBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("EKRANDA HIZLI ÇEVİR", fontSize = 8.sp, color = VolkanBgNearBlack, fontWeight = FontWeight.Bold)
                    }

                    if (translatedResult.isNotEmpty()) {
                        Text("Çeviri Sonucu:", color = VolkanOrange, fontSize = 8.sp)
                        Text(translatedResult, color = VolkanTextCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Draw sinusoidal interactive fluid wave that reacts to decibel history
@Composable
fun InteractiveMiniWave(
    decibels: List<Float>,
    isListening: Boolean,
    modifier: Modifier = Modifier
) {
    val phaseShift = rememberInfiniteTransition(label = "wave_phase")
    val animOffset by phaseShift.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_offset"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val midY = height / 2f
        val pointsCount = 40

        // Subtly dark circular base inside Reactor Core
        drawCircle(
            color = VolkanSurfaceNavy,
            radius = size.width / 2f
        )

        val path = androidx.compose.ui.graphics.Path()
        val path2 = androidx.compose.ui.graphics.Path()

        // Active amplitude calculated from live mic dB flow
        val baseAmp = if (isListening) {
            val maxDb = decibels.maxOrNull() ?: 0f
            (maxDb + 10f).coerceIn(4f, 25f) * 1.3f
        } else {
            4f // steady state vibration
        }

        for (i in 0 until pointsCount) {
            val progress = i.toFloat() / (pointsCount - 1)
            val x = progress * width
            val wave1 = Math.sin((progress * Math.PI * 4) + animOffset).toFloat() * baseAmp
            val wave2 = Math.cos((progress * Math.PI * 2.5) - animOffset * 0.8f).toFloat() * (baseAmp * 0.5f)
            val y = midY + wave1 + wave2

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        for (i in 0 until pointsCount) {
            val progress = i.toFloat() / (pointsCount - 1)
            val x = progress * width
            val wave1 = Math.sin((progress * Math.PI * 3.2) - animOffset * 1.2f).toFloat() * (baseAmp * 0.7f)
            val wave2 = Math.cos((progress * Math.PI * 1.8) + animOffset * 0.4f).toFloat() * (baseAmp * 0.3f)
            val y = midY + wave1 + wave2

            if (i == 0) {
                path2.moveTo(x, y)
            } else {
                path2.lineTo(x, y)
            }
        }

        // Render waves with linear glow brush
        drawPath(
            path = path,
            color = VolkanBlue.copy(alpha = 0.8f),
            style = Stroke(width = 2.dp.toPx())
        )

        drawPath(
            path = path2,
            color = VolkanOrange.copy(alpha = 0.6f),
            style = Stroke(width = 1.3.dp.toPx())
        )
    }
}
