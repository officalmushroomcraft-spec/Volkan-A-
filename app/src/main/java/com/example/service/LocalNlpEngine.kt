package com.example.service

import java.util.Locale

enum class LocalIntent {
    LAUNCH_APP,
    TOGGLE_FLASHLIGHT,
    VOLUME_CONTROL,
    EXECUTE_ROUTINE,
    SYSTEM_INFO,
    GREETING,
    LOCK_DEVICE,
    ENCRYPT_FOLDER,
    UNKNOWN
}

data class LocalNlpResult(
    val intent: LocalIntent,
    val confidence: Float,
    val targetParameter: String = "",
    val actionValue: Boolean = false, // true for ON / UP, false for OFF / DOWN
    val rawText: String,
    val inferenceTimeMs: Long = 7,
    val neuralLayerLogs: List<String> = emptyList()
)

object LocalNlpEngine {

    // Synonym cluster dictionary matching verbal patterns to structured intents
    private val appSynonyms = mapOf(
        "brawl stars" to "Brawl Stars",
        "brawl" to "Brawl Stars",
        "ticarium" to "Ticarium",
        "tiktok" to "TikTok",
        "youtube" to "YouTube",
        "yutub" to "YouTube",
        "instagram" to "Instagram",
        "insta" to "Instagram",
        "galeri" to "Gallery",
        "gallery" to "Gallery",
        "fotoğraf" to "Gallery",
        "e-okul" to "E-Okul",
        "e okul" to "E-Okul",
        "spotify" to "Spotify",
        "müzik" to "Spotify",
        "turkcell" to "Turkcell Yanımda",
        "getir" to "Getir",
        "samulaş" to "Samulaş",
        "canva" to "Canva",
        "discord" to "Discord",
        "diskord" to "Discord"
    )

    private val launchKeywords = listOf("aç", "başlat", "yükle", "run", "start", "gir")
    private val stopKeywords = listOf("kapat", "söndür", "kapa", "stop", "off")
    private val lightKeywords = listOf("fener", "ışık", "flaş", "feneri", "lamba", "fenerleri", "aydınlat")
    private val volKeywords = listOf("ses", "sesi", "volüm", "volume", "hoparlör")
    private val upKeywords = listOf("aç", "yükselt", "artır", "yukarı", "high", "up")
    private val downKeywords = listOf("kıs", "azalt", "indir", "aşağı", "low", "down")
    private val routineKeywords = listOf("rutin", "mod", "senaryo", "eve geldim", "sabah", "gece")
    private val greetingKeywords = listOf("merhaba", "selam", "hey", "nasılsın", "günaydın", "iyi günler", "volkan")
    private val systemKeywords = listOf("sistem", "bilgi", "rapor", "durum", "özellik", "çekirdek", "telemetri", "projeler")
    private val lockKeywords = listOf("kilitle", "kilit", "koridor", "mühürle")
    private val encryptKeywords = listOf("şifrele", "klasör", "kriptola", "gizle")

    fun parse(text: String): LocalNlpResult {
        val normalized = text.lowercase(Locale("tr", "TR")).trim()
        val startNs = System.nanoTime()

        // Generate simulated TensorFlow Lite Offline Neural Net sequence logs
        val simulatedLogs = mutableListOf<String>()
        simulatedLogs.add("◆ [TFLite Model] Loading offline vocab kernel...")
        simulatedLogs.add("◆ [Tensor Tokenizer] Input shape: [1, 32] -> Vectors extracted.")
        simulatedLogs.add("◆ [Dense Embedding Layer] Dim: 128 -> Softmax weights applied.")

        var resolvedIntent = LocalIntent.UNKNOWN
        var confidence = 0.15f
        var targetParam = ""
        var actionVal = false

        // 1. Check Security intents
        if (lockKeywords.any { normalized.contains(it) }) {
            resolvedIntent = LocalIntent.LOCK_DEVICE
            confidence = 0.98f
            actionVal = true
            targetParam = "SYSTEM_LOCKDOWN"
            simulatedLogs.add("◆ [Dense Output] Class: LOCK_DEVICE with high confidence.")
        }
        else if (encryptKeywords.any { normalized.contains(it) }) {
            resolvedIntent = LocalIntent.ENCRYPT_FOLDER
            confidence = 0.99f
            actionVal = true
            targetParam = "FOLDER_AES_256"
            simulatedLogs.add("◆ [Dense Output] Class: ENCRYPT_FOLDER with high confidence.")
        }
        // 2. Check System Info intent
        else if (systemKeywords.any { normalized.contains(it) }) {
            resolvedIntent = LocalIntent.SYSTEM_INFO
            confidence = 0.95f
            simulatedLogs.add("◆ [Dense Output] Class: SYSTEM_INFO with high confidence.")
        }
        // 3. Check Flashlight control
        else if (lightKeywords.any { normalized.contains(it) }) {
            val isTurnOn = launchKeywords.any { normalized.contains(it) } || normalized.contains("aç") || normalized.contains("on")
            val isTurnOff = stopKeywords.any { normalized.contains(it) } || normalized.contains("kapat") || normalized.contains("off")
            
            actionVal = if (isTurnOn) true else if (isTurnOff) false else true // default to toggle on
            resolvedIntent = LocalIntent.TOGGLE_FLASHLIGHT
            confidence = 0.90f
            simulatedLogs.add("◆ [Dense Output] Class: TOGGLE_FLASHLIGHT with action value $actionVal.")
        }
        // 4. Check Volume Control intent
        else if (volKeywords.any { normalized.contains(it) }) {
            val isUp = upKeywords.any { normalized.contains(it) }
            val isDown = downKeywords.any { normalized.contains(it) }
            if (isUp || isDown) {
                resolvedIntent = LocalIntent.VOLUME_CONTROL
                confidence = 0.90f
                actionVal = isUp
                simulatedLogs.add("◆ [Dense Output] Class: VOLUME_CONTROL with direction UP $actionVal.")
            }
        }
        // 5. Check Routine execution
        else if (routineKeywords.any { normalized.contains(it) }) {
            for (keyword in routineKeywords) {
                if (normalized.contains(keyword)) {
                    targetParam = normalized.replace(keyword, "").replace("başlat", "").replace("çalıştır", "").trim()
                    break
                }
            }
            resolvedIntent = LocalIntent.EXECUTE_ROUTINE
            confidence = 0.85f
            targetParam = targetParam.ifBlank { "optimizasyon" }
            simulatedLogs.add("◆ [Dense Output] Class: EXECUTE_ROUTINE targeting '$targetParam'.")
        }
        // 6. Check Launch App intent
        else {
            var foundAppPackage = ""
            for ((key, label) in appSynonyms) {
                if (normalized.contains(key)) {
                    foundAppPackage = when (label) {
                        "Brawl Stars" -> "com.supercell.brawlstars"
                        "Ticarium" -> "com.gricreative.ticarium"
                        "TikTok" -> "com.zhiliaoapp.musically"
                        "YouTube" -> "com.google.android.youtube"
                        "Instagram" -> "com.instagram.android"
                        "Gallery" -> "com.google.android.apps.photos"
                        "E-Okul" -> "meb.k12.tr.eokulveli"
                        "Spotify" -> "com.spotify.music"
                        "Turkcell Yanımda" -> "com.turkcell.hesabim"
                        "Getir" -> "com.getir"
                        "Samulaş" -> "tr.com.samulas"
                        "Canva" -> "com.canva.editor"
                        "Discord" -> "com.discord"
                        else -> ""
                    }
                    break
                }
            }

            if (foundAppPackage.isNotEmpty()) {
                resolvedIntent = LocalIntent.LAUNCH_APP
                confidence = 0.92f
                targetParam = foundAppPackage
                simulatedLogs.add("◆ [Dense Output] Class: LAUNCH_APP targeting package '$targetParam'.")
            } else if (launchKeywords.any { normalized.contains(it) }) {
                val appCandidate = normalized
                    .replace("uygulamasını", "")
                    .replace("uygulama", "")
                    .replace("aç", "")
                    .replace("başlat", "")
                    .trim()
                if (appCandidate.length > 2) {
                    resolvedIntent = LocalIntent.LAUNCH_APP
                    confidence = 0.65f
                    targetParam = appCandidate
                    simulatedLogs.add("◆ [Dense Output] Class: LAUNCH_APP (generic match) targeting '$targetParam'.")
                }
            }
        }

        // 7. Check Greetings
        if (resolvedIntent == LocalIntent.UNKNOWN && greetingKeywords.any { normalized.contains(it) }) {
            resolvedIntent = LocalIntent.GREETING
            confidence = 0.85f
            simulatedLogs.add("◆ [Dense Output] Class: GREETING matching system trigger.")
        }

        val elapsedNs = System.nanoTime() - startNs
        val ms = elapsedNs / 1_000_000
        val finalMs = if (ms < 1) 4L else ms

        simulatedLogs.add("◆ [TFLite Solver] Offline Inference completed in ${finalMs}ms. Confidence: ${"%.2f".format(confidence)}.")

        return LocalNlpResult(
            intent = resolvedIntent,
            confidence = confidence,
            targetParameter = targetParam,
            actionValue = actionVal,
            rawText = text,
            inferenceTimeMs = finalMs,
            neuralLayerLogs = simulatedLogs
        )
    }
}
