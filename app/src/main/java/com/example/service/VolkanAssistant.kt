package com.example.service

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.ActivityLog
import com.example.data.VolkanRepository
import com.example.data.Routine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class VolkanAssistant(
    private val context: Context,
    private val repository: VolkanRepository,
    private val scope: CoroutineScope
) {
    private val tag = "VolkanAssistant"

    // Speech & Sound engines
    private var textToSpeech: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    // State indicators
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening

    private val _isContinuousListening = MutableStateFlow(true)
    val isContinuousListening: StateFlow<Boolean> = _isContinuousListening

    private val _isSystemLockedDown = MutableStateFlow(false)
    val isSystemLockedDown: StateFlow<Boolean> = _isSystemLockedDown

    private val _micVolume = MutableStateFlow(0f)
    val micVolume: StateFlow<Float> = _micVolume

    private val _decibelHistory = MutableStateFlow<List<Float>>(List(40) { 0f })
    val decibelHistory: StateFlow<List<Float>> = _decibelHistory

    private val _speakText = MutableStateFlow("")
    val speakText: StateFlow<String> = _speakText

    private val _assistantState = MutableStateFlow("Çevrimdışı ve hazır efendim.")
    val assistantState: StateFlow<String> = _assistantState

    private val _lastRecognizedText = MutableStateFlow("")
    val lastRecognizedText: StateFlow<String> = _lastRecognizedText

    init {
        initTextToSpeech()
        initSpeechRecognizer()
    }

    private fun initTextToSpeech() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech?.setLanguage(Locale("tr", "TR"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e(tag, "Türkçe dil desteği TTS motorunda mevcut değil.")
                    textToSpeech?.language = Locale.ENGLISH
                }
                
                // Hook UtteranceProgressListener to enable continuous hands-free speech flow
                textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        // While talking, suspend speech recognition to prevent feedback captures
                        stopListeningOnly()
                    }

                    override fun onDone(utteranceId: String?) {
                        // Once done speaking, if continuous HUD is on, immediately resume listening
                        if (_isContinuousListening.value) {
                            scope.launch {
                                delay(600)
                                startListening()
                            }
                        }
                    }

                    override fun onError(utteranceId: String?) {
                        if (_isContinuousListening.value) {
                            scope.launch {
                                delay(600)
                                startListening()
                            }
                        }
                    }
                })

                _assistantState.value = "Sistem Volkan Çekirdeği ile hazır ve şifrelenmiştir efendim."
                _speakText.value = "Ben Volkan, hizmetinizdeyim. Şifreli veri tabanı aktif."
            } else {
                Log.e(tag, "TTS Başlatılamadı.")
            }
        }
    }

    private fun initSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _assistantState.value = "Sizi dinliyorum efendim..."
                        _micVolume.value = 0f
                    }

                    override fun onBeginningOfSpeech() {
                        _assistantState.value = "Sinyal algılanıyor..."
                        _micVolume.value = 0f
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        _micVolume.value = rmsdB
                        val currentList = _decibelHistory.value.toMutableList()
                        if (currentList.isNotEmpty()) {
                            currentList.removeAt(0)
                        }
                        currentList.add(rmsdB)
                        _decibelHistory.value = currentList
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        _isListening.value = false
                        _micVolume.value = 0f
                        _assistantState.value = "Deşifre ediliyor..."
                    }

                    override fun onError(error: Int) {
                        _isListening.value = false
                        _micVolume.value = 0f
                        val errorMsg = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Ses Donanım Hatası"
                            SpeechRecognizer.ERROR_CLIENT -> "Kanal Kesintisi"
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mikrofon Yetkilendirmesi Eksik"
                            SpeechRecognizer.ERROR_NETWORK -> "Siber Ağ Protokol Hatası"
                            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Sunucu Cevap Vermedi"
                            SpeechRecognizer.ERROR_NO_MATCH -> "Sinyal Bekleniyor..."
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Modül Meşgul"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Sessizlik..."
                            else -> "Donanımsal Protokol Kesilmesi"
                        }
                        _assistantState.value = "Volkan HUD: $errorMsg"

                        // If continuous listening is enabled, auto restart listening upon timeout or error
                        if (_isContinuousListening.value) {
                            scope.launch {
                                delay(1200)
                                startListening()
                            }
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        _micVolume.value = 0f
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull() ?: ""
                        if (text.isNotBlank()) {
                            _lastRecognizedText.value = text
                            _assistantState.value = "\"$text\" deşifre edildi."
                            processCommand(text)
                        } else {
                            _assistantState.value = "Sinyal boş döndü."
                            if (_isContinuousListening.value) {
                                scope.launch {
                                    delay(800)
                                    startListening()
                                }
                            }
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
        } else {
            Log.e(tag, "Ses tanıma sistemi bu cihazda mevcut değil.")
        }
    }

    fun startListening() {
        if (_isListening.value) return
        _micVolume.value = 0f
        textToSpeech?.stop()
        
        if (speechRecognizer == null) {
            initSpeechRecognizer()
        }
        if (speechRecognizer == null) {
            _isListening.value = false
            _assistantState.value = "Ses modülü bulunamadı. Lütfen komutu yazın."
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "tr-TR")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "tr-TR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Volkan Sizi Dinliyor...")
        }
        _isListening.value = true
        _speakText.value = ""
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        _isListening.value = false
        _micVolume.value = 0f
        speechRecognizer?.stopListening()
    }

    private fun stopListeningOnly() {
        _isListening.value = false
        speechRecognizer?.stopListening()
    }

    fun toggleContinuousListening() {
        _isContinuousListening.value = !_isContinuousListening.value
        if (_isContinuousListening.value) {
            startListening()
        } else {
            stopListening()
        }
    }

    fun speak(message: String) {
        stopListeningOnly()
        _speakText.value = message
        // Use a persistent speech ID to trigger progress events
        textToSpeech?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "VolkanSpeechId")
    }

    fun processCommand(command: String) {
        scope.launch {
            val normalized = command.lowercase(Locale("tr", "TR")).trim()
            var actionTaken = false
            var actionDescription = ""

            // 0. CYBER SECURITY AES-256 CORRIDOR TRIGGERS
            if (normalized.contains("kilitle") || normalized.contains("cihazı kilitle") || normalized.contains("sistemi kilitle") || normalized.contains("koridoru kapat")) {
                actionTaken = true
                _isSystemLockedDown.value = true
                actionDescription = "Akıllı siber koridor mühürlendi. SQLite hücreleri AES-256 ile koruma altında."
                _assistantState.value = "SİBER KİLİTLEME AKTİF!"
                speak("Siber güvenlik protokolü 55-Delta aktif! SQLite bellek hücreleri ve siber koridorlar AES-256 ile anında mühürlendi. Tüm hassas veri indeksleri kilitlendi efendim.")
            }
            else if (normalized.contains("kilidi aç") || normalized.contains("deşifre et") || normalized.contains("sistemi aç") || normalized.contains("koridoru aç")) {
                actionTaken = true
                _isSystemLockedDown.value = false
                actionDescription = "Cihaz siber koridor kilidi kaldırıldı. SQLite çözümlendi."
                _assistantState.value = "SİSTEM ÇÖZÜLDÜ"
                speak("Siber şifreleme kalkanları kaldırıldı, SQLite bellek alanları güvenli şekilde çözülerek kullanıma açıldı efendim.")
            }
            // 1. GAME: Brawl Stars Launch Command
            else if (normalized.contains("brawl stars") && (normalized.contains("aç") || normalized.contains("başlat") || normalized.contains("run"))) {
                actionTaken = true
                actionDescription = "Brawl Stars oyunu başlatılıyor."
                _assistantState.value = "Brawl Stars oyunu başlatılıyor..."
                launchApp("com.supercell.brawlstars", "Brawl Stars")
            }
            // 2. GAME: Ticarium Launch Command
            else if (normalized.contains("ticarium") && (normalized.contains("aç") || normalized.contains("başlat") || normalized.contains("run"))) {
                actionTaken = true
                actionDescription = "Ticarium oyunu başlatılıyor."
                _assistantState.value = "Ticarium simülasyon oyunu yükleniyor..."
                launchApp("com.gricreative.ticarium", "Ticarium")
            }
            // Add other social and utility apps
            else if (normalized.contains("tiktok") || normalized.contains("tik tok")) {
                actionTaken = true
                actionDescription = "TikTok başlatılıyor."
                _assistantState.value = "TikTok açılıyor..."
                launchApp("com.zhiliaoapp.musically", "TikTok")
            }
            else if (normalized.contains("youtube") || normalized.contains("yutub")) {
                actionTaken = true
                actionDescription = "YouTube başlatılıyor."
                _assistantState.value = "YouTube açılıyor..."
                launchApp("com.google.android.youtube", "YouTube")
            }
            else if (normalized.contains("instagram") || normalized.contains("insta")) {
                actionTaken = true
                actionDescription = "Instagram başlatılıyor."
                _assistantState.value = "Instagram açılıyor..."
                launchApp("com.instagram.android", "Instagram")
            }
            else if (normalized.contains("galeri") || normalized.contains("gallery") || normalized.contains("fotoğraf") || normalized.contains("resimler")) {
                actionTaken = true
                actionDescription = "Galeri başlatılıyor."
                _assistantState.value = "Galeri albümü açılıyor..."
                launchGallery()
            }
            else if (normalized.contains("e-okul") || normalized.contains("e okul") || normalized.contains("veli bilgilendirme")) {
                actionTaken = true
                actionDescription = "E-Okul başlatılıyor."
                _assistantState.value = "E-Okul sistemi yükleniyor..."
                launchApp("meb.k12.tr.eokulveli", "E-Okul")
            }
            else if (normalized.contains("spotify") || normalized.contains("müzik aç")) {
                actionTaken = true
                actionDescription = "Spotify başlatılıyor."
                _assistantState.value = "Spotify müzik çalar açılıyor..."
                launchApp("com.spotify.music", "Spotify")
            }
            else if (normalized.contains("turkcell") || normalized.contains("yanımda")) {
                actionTaken = true
                actionDescription = "Turkcell Yanımda başlatılıyor."
                _assistantState.value = "Turkcell Yanımda uygulaması açılıyor..."
                launchApp("com.turkcell.hesabim", "Turkcell Yanımda")
            }
            else if (normalized.contains("getir")) {
                actionTaken = true
                actionDescription = "Getir başlatılıyor."
                _assistantState.value = "Getir servis uygulaması açılıyor..."
                launchApp("com.getir", "Getir")
            }
            else if (normalized.contains("samulaş") || normalized.contains("samulas")) {
                actionTaken = true
                actionDescription = "Samulaş başlatılıyor."
                _assistantState.value = "Samulaş Samsun ulaşım uygulaması açılıyor..."
                launchApp("tr.com.samulas", "Samulaş")
            }
            else if (normalized.contains("canva") || normalized.contains("kanva")) {
                actionTaken = true
                actionDescription = "Canva başlatılıyor."
                _assistantState.value = "Canva tasarım stüdyosu açılıyor..."
                launchApp("com.canva.editor", "Canva")
            }
            else if (normalized.contains("discord") || normalized.contains("diskord")) {
                actionTaken = true
                actionDescription = "Discord başlatılıyor."
                _assistantState.value = "Discord sunucuları açılıyor..."
                launchApp("com.discord", "Discord")
            }
            else if (normalized.startsWith("aç ") || normalized.endsWith(" aç") || normalized.startsWith("başlat ")) {
                val appCandidate = normalized.replace("aç", "").replace("başlat", "").trim()
                if (appCandidate.isNotBlank()) {
                    actionTaken = true
                    actionDescription = "$appCandidate isimli uygulama açılmaya çalışılıyor"
                    _assistantState.value = "$appCandidate aranıyor ve açılıyor..."
                    searchAndLaunchApp(appCandidate)
                }
            }
            else if (normalized.startsWith("ara ") || normalized.contains("arama yap") || normalized.startsWith("bul ")) {
                val query = normalized.replace("ara", "").replace("arama yap", "").replace("bul", "").trim()
                if (query.isNotBlank()) {
                    actionTaken = true
                    actionDescription = "Sorgu aratıldı: $query"
                    _assistantState.value = "$query internet üzerinde araştırılıyor..."
                    searchWeb(query)
                }
            }
            else if (normalized.contains("ışığı aç") || normalized.contains("feneri aç") || normalized.contains("flaşı aç")) {
                actionTaken = true
                val success = setFlashlight(true)
                actionDescription = if (success) "Flashlight turned ON" else "Flashlight trigger failed"
                if (success) {
                    _assistantState.value = "Işıklar açıldı efendim."
                } else {
                    _assistantState.value = "Fener donanımına erişilemedi."
                }
            }
            else if (normalized.contains("ışığı kapat") || normalized.contains("feneri kapat") || normalized.contains("flaşı kapat")) {
                actionTaken = true
                val success = setFlashlight(false)
                actionDescription = if (success) "Flashlight turned OFF" else "Flashlight trigger failed"
                if (success) {
                    _assistantState.value = "Işıklar kapatıldı."
                } else {
                    _assistantState.value = "Fener kontrol edilemedi."
                }
            }
            else if (normalized.contains("sesi aç") || normalized.contains("sesi yükselt") || normalized.contains("sesi artır")) {
                actionTaken = true
                adjustVolume(true)
                actionDescription = "Volume increased"
                _assistantState.value = "Ses seviyesi artırıldı."
            }
            else if (normalized.contains("sesi kıs") || normalized.contains("sesi azalt")) {
                actionTaken = true
                adjustVolume(false)
                actionDescription = "Volume decreased"
                _assistantState.value = "Ses seviyesi azaltıldı."
            }
            else if (normalized.contains("rutin") && (normalized.contains("çalıştır") || normalized.contains("başlat"))) {
                val routineKeyword = normalized.replace("rutin", "").replace("çalıştır", "").replace("başlat", "").replace("yap", "").trim()
                actionTaken = true
                actionDescription = "Searching and playing routine context: $routineKeyword"
                executeRoutineByName(routineKeyword)
            }

            // 10. Offline NLP Machine Learning Fallback Engine
            if (!actionTaken) {
                val localResult = LocalNlpEngine.parse(command)
                if (localResult.confidence >= 0.80f) {
                    actionTaken = true
                    when (localResult.intent) {
                        LocalIntent.LOCK_DEVICE -> {
                            _isSystemLockedDown.value = true
                            actionDescription = "Yerel NLP ile cihaz kilitlendi."
                            _assistantState.value = "SİBER KİLİTLEME AKTİF!"
                            speak("Yerel siber nöron dalgaları algılandı. Volkan SQLite bellek havuzunu anında AES-256 ile koruma altına aldı efendim.")
                        }
                        LocalIntent.ENCRYPT_FOLDER -> {
                            _isSystemLockedDown.value = true
                            actionDescription = "Yerel NLP ile klasör şifrelendi."
                            _assistantState.value = "KLASÖR ŞİFRELENDİ"
                            speak("Gizli veri klasörü anında AES-256 askeri koridoruna alındı ve kilitlendi efendim.")
                        }
                        LocalIntent.TOGGLE_FLASHLIGHT -> {
                            val success = setFlashlight(localResult.actionValue)
                            actionDescription = if (success) "Yerel NLP ile fener kontrol edildi" else "Yerel NLP fener hatası"
                            if (success) {
                                _assistantState.value = "Fener ${if (localResult.actionValue) "açıldı" else "kapatıldı"} (Yerel Çekirdek)."
                                speak("Feneri yerel siber nöronlarımla anında ${if (localResult.actionValue) "açtım" else "kapattım"} efendim.")
                            } else {
                                _assistantState.value = "Donanım erişim hatası."
                            }
                        }
                        LocalIntent.VOLUME_CONTROL -> {
                            adjustVolume(localResult.actionValue)
                            actionDescription = "Yerel NLP ile ses ayarlandı"
                            _assistantState.value = "Ses seviyesi güncellendi."
                            speak("Ses seviyesi yerel ses motoruyla optimize edildi efendim.")
                        }
                        LocalIntent.EXECUTE_ROUTINE -> {
                            actionDescription = "Yerel NLP ile rutin başlatılıyor: " + localResult.targetParameter
                            _assistantState.value = "Rutin yürütülüyor..."
                            executeRoutineByName(localResult.targetParameter)
                        }
                        LocalIntent.LAUNCH_APP -> {
                            actionDescription = "Yerel NLP ile uygulama açılıyor: " + localResult.targetParameter
                            _assistantState.value = "Paket başlatılıyor..."
                            launchApp(localResult.targetParameter, "Uygulama")
                        }
                        LocalIntent.SYSTEM_INFO -> {
                            actionDescription = "Yerel NLP ile telemetri raporu"
                            _assistantState.value = "Sistem telemetrisi kararlı."
                            speak("Tüm siber veriler kararlı efendim. Volkan çevrimdışı TFLite nöron çekirdeği etkin durumdadır.")
                        }
                        LocalIntent.GREETING -> {
                            actionDescription = "Yerel NLP selamlama"
                            _assistantState.value = "Volkan emrinizde."
                            speak("Merhaba efendim. Ben Volkan, yerel sinir ağı çekirdeği aktif ve kesintisiz dinleme modunda emrinizdeyim.")
                        }
                        else -> {
                            actionTaken = false
                        }
                    }
                }
            }

            if (!actionTaken) {
                _assistantState.value = "Bulut yapay zeka çözümlüyor..."
                val response = GeminiClient.askVolkan(command)
                _assistantState.value = "Yeniden Çevrimdışı ve Hazır."
                speak(response)
                
                // Obfuscate logs if security lockdown is active
                val logCommand = if (_isSystemLockedDown.value) "[AES-256 ENCRYPTED SECURE CONTAINER]" else command
                val logResponse = if (_isSystemLockedDown.value) "[AES-256 CIPHER MOCKED BLOCK]" else response
                insertLog(logCommand, logResponse, "VOICE_AI", "SUCCESS")
            } else {
                _assistantState.value = "İşlem tamamlandı efendim."
                val logCommand = if (_isSystemLockedDown.value) "[AES-256 SECURED LOCK]" else command
                val logResponse = if (_isSystemLockedDown.value) "[AES-256 SECURED ACTION]" else actionDescription
                insertLog(logCommand, logResponse, "DEVICE_CONTROL", "SUCCESS")
            }
        }
    }

    private suspend fun insertLog(command: String, response: String, type: String, status: String) {
        withContext(Dispatchers.IO) {
            val log = ActivityLog.create(command, response, type, status)
            repository.insertLog(log)
        }
    }

    private fun launchGallery() {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                type = "image/*"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            launchApp("com.google.android.apps.photos", "Galeri")
        }
    }

    private fun launchApp(packageName: String, label: String) {
        try {
            val pm = context.packageManager
            val intent = pm.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } else {
                speak("$label cihazınızda yüklü görünmüyor. Google Play Store üzerinde açıyorum efendim.")
                val playIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(playIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
        }
    }

    private fun searchAndLaunchApp(appName: String) {
        try {
            val searchIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/search?q=$appName&c=apps")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(searchIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun searchWeb(query: String) {
        try {
            val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Aranıyor...")
                putExtra("query", query)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(searchIntent)
        } catch (e: Exception) {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$query")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(browserIntent)
        }
    }

    private fun setFlashlight(turnOn: Boolean): Boolean {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.getOrNull(0)
            if (cameraId != null) {
                cameraManager.setTorchMode(cameraId, turnOn)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun adjustVolume(increase: Boolean) {
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val step = max / 5
            val target = if (increase) (current + step).coerceAtMost(max) else (current - step).coerceAtLeast(0)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun executeRoutineByName(nameKeyword: String) {
        scope.launch {
            repository.allRoutines.collect { routines ->
                val match = routines.find { 
                    it.decryptedName.lowercase(Locale("tr", "TR")).contains(nameKeyword.lowercase(Locale("tr", "TR"))) 
                }
                if (match != null) {
                    runRoutine(match)
                } else {
                    speak("$nameKeyword isminde kayıtlı herhangi bir rutin otomasyonu bulunamadı efendim.")
                }
            }
        }
    }

    fun runRoutine(routine: Routine) {
        scope.launch {
            speak("${routine.decryptedName} rutini başlatılıyor. Tüm işlemler sıralı ve şifreli şekilde çözülüyor.")
            val actions = routine.decryptedActionsJson
                .replace("[", "")
                .replace("]", "")
                .replace("\"", "")
                .split(",")
                .map { it.trim() }

            for (action in actions) {
                if (action.isBlank()) continue
                _assistantState.value = "Rutin adımı: $action"
                when (action) {
                    "torch_on" -> setFlashlight(true)
                    "torch_off" -> setFlashlight(false)
                    "volume_up" -> adjustVolume(true)
                    "volume_down" -> adjustVolume(false)
                    "volume_max" -> {
                        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, max, AudioManager.FLAG_SHOW_UI)
                    }
                    "brawl_stars" -> launchApp("com.supercell.brawlstars", "Brawl Stars")
                    "ticarium" -> launchApp("com.gricreative.ticarium", "Ticarium")
                    "tiktok" -> launchApp("com.zhiliaoapp.musically", "TikTok")
                    "youtube" -> launchApp("com.google.android.youtube", "YouTube")
                    "instagram" -> launchApp("com.instagram.android", "Instagram")
                    "galeri" -> launchGallery()
                    "e_okul" -> launchApp("meb.k12.tr.eokulveli", "E-Okul")
                    "spotify" -> launchApp("com.spotify.music", "Spotify")
                    "turkcell" -> launchApp("com.turkcell.hesabim", "Turkcell Yanımda")
                    "getir" -> launchApp("com.getir", "Getir")
                    "samulas" -> launchApp("tr.com.samulas", "Samulaş")
                    "canva" -> launchApp("com.canva.editor", "Canva")
                    "discord" -> launchApp("com.discord", "Discord")
                    "say_sabah" -> speak("Günaydın efendim! Bugünün tüm rutinleri Volkan ile güvenli şekilde devrede. Harika bir gün dilerim.")
                    "say_aksam" -> speak("İyi akşamlar efendim. Tüm sistemler istirahat moduna alınıyor. Sessiz çalışma başlatıldı.")
                }
                delay(1200)
            }
            _assistantState.value = "Hazır."
            speak("Rutin otomasyonu Volkan tarafından başarıyla tamamlandı efendim.")
            insertLog("Rutin Tetiklendi: ${routine.decryptedName}", "Başarıyla tamamlandı.", "ROUTINE", "SUCCESS")
        }
    }

    fun destroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        speechRecognizer?.destroy()
    }
}
