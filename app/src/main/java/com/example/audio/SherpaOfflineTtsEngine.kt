package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.data.AppLanguage
import com.example.data.VoiceGender
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicLong

enum class SherpaVoicePack(
    val gender: VoiceGender,
    val modelId: String,
    val displayNameMr: String,
    val displayNameHi: String,
    val displayNameEn: String,
    val downloadUrls: List<String>
) {
    FEMALE_PRIYAMVADA(
        gender = VoiceGender.FEMALE,
        modelId = "vits-piper-hi_IN-priyamvada-medium",
        displayNameMr = "प्रियम्वदा (महिला AI)",
        displayNameHi = "प्रियम्वदा (महिला AI)",
        displayNameEn = "Priyamvada (Female AI)",
        downloadUrls = listOf(
            "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-hi_IN-priyamvada-medium.tar.bz2",
            "https://huggingface.co/4-alokk/piper-voices/resolve/main/vits-piper-hi_IN-priyamvada-medium.tar.bz2"
        )
    ),
    MALE_ROHAN(
        gender = VoiceGender.MALE,
        modelId = "vits-piper-hi_IN-rohan-medium",
        displayNameMr = "रोहन (पुरुष AI)",
        displayNameHi = "रोहन (पुरुष AI)",
        displayNameEn = "Rohan (Male AI)",
        downloadUrls = listOf(
            "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-hi_IN-rohan-medium.tar.bz2",
            "https://huggingface.co/4-alokk/piper-voices/resolve/main/vits-piper-hi_IN-rohan-medium.tar.bz2"
        )
    );

    fun displayName(language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> displayNameMr
        AppLanguage.HINDI -> displayNameHi
        AppLanguage.ENGLISH -> displayNameEn
    }

    companion object {
        fun forGender(gender: VoiceGender): SherpaVoicePack = when (gender) {
            VoiceGender.FEMALE -> FEMALE_PRIYAMVADA
            VoiceGender.MALE -> MALE_ROHAN
        }
    }
}

enum class SherpaVoiceStatus {
    NOT_INSTALLED,
    DOWNLOADING,
    EXTRACTING,
    READY,
    ERROR
}

data class SherpaEngineState(
    val femaleStatus: SherpaVoiceStatus = SherpaVoiceStatus.NOT_INSTALLED,
    val maleStatus: SherpaVoiceStatus = SherpaVoiceStatus.NOT_INSTALLED,
    val activeDownloadingGender: VoiceGender? = null,
    val downloadProgressPercent: Int = 0,
    val activeLoadedGender: VoiceGender? = null,
    val isNativeAvailable: Boolean = true,
    val lastError: String? = null
) {
    fun statusFor(gender: VoiceGender): SherpaVoiceStatus = when (gender) {
        VoiceGender.FEMALE -> femaleStatus
        VoiceGender.MALE -> maleStatus
    }

    fun isReady(gender: VoiceGender): Boolean = isNativeAvailable && statusFor(gender) == SherpaVoiceStatus.READY

    val isAnyBusy: Boolean
        get() = femaleStatus == SherpaVoiceStatus.DOWNLOADING ||
            femaleStatus == SherpaVoiceStatus.EXTRACTING ||
            maleStatus == SherpaVoiceStatus.DOWNLOADING ||
            maleStatus == SherpaVoiceStatus.EXTRACTING
}

/**
 * Hidden embedded Sherpa-ONNX offline neural TTS engine.
 *
 * - Native engine (libsherpa-onnx-jni.so + libonnxruntime.so) is statically bundled in the APK
 *   via Gradle (no runtime dynamic code loading, zero API keys).
 * - Automatically downloads the neural Piper VITS voice data packs ONCE over HTTPS into
 *   app-private storage (`filesDir/sherpa_voices/`):
 *       Female: vits-piper-hi_IN-priyamvada-medium (Priyamvada)
 *       Male:   vits-piper-hi_IN-rohan-medium (Rohan)
 * - Thereafter runs 100% offline forever with genuine, distinct, natural Male & Female voices.
 * - Falls back silently to MarathiVoiceGuide if native libs fail or while first download runs.
 */
class SherpaOfflineTtsEngine(context: Context) {

    private val appContext = context.applicationContext
    private val modelsRootDir: File = try {
        File(appContext.filesDir, "sherpa_voices").apply { mkdirs() }
    } catch (_: Throwable) {
        File(appContext.cacheDir, "sherpa_voices")
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadMutex = Mutex()
    private val engineMutex = Mutex()

    // Serialises native OfflineTts calls (generate/release/load) so releasing
    // or replacing the native instance can never race an in-flight generate
    // (use-after-free crash) when the voice gender is switched mid-speech.
    private val nativeMutex = Mutex()

    private val _state = MutableStateFlow(SherpaEngineState())
    val state: StateFlow<SherpaEngineState> = _state.asStateFlow()

    @Volatile
    private var loadedTts: OfflineTts? = null

    @Volatile
    private var loadedPack: SherpaVoicePack? = null

    @Volatile
    private var activeAudioTrack: AudioTrack? = null

    @Volatile
    private var speakJob: Job? = null

    private val playbackToken = AtomicLong(0L)

    // Smoothed speech gain carried across sentences (see SpeechLeveler).
    @Volatile
    private var lastSpeechGain: Float = 1.0f

    private var downloadJob: Job? = null

    init {
        scope.launch {
            try {
                refreshInstalledFlags()
            } catch (t: Throwable) {
                Log.w(TAG, "Initial voice pack check skipped: ${t.message}")
            }
        }
    }

    private fun packDir(pack: SherpaVoicePack): File = File(modelsRootDir, pack.modelId)

    private fun readyMarker(pack: SherpaVoicePack): File = File(packDir(pack), READY_MARKER_FILE)

    private fun findOnnxFile(dir: File): File? {
        if (!dir.exists()) return null
        return dir.walkTopDown()
            .maxDepth(3)
            .firstOrNull { it.isFile && it.extension.equals("onnx", ignoreCase = true) && it.length() > 1_000_000L }
    }

    private fun findTokensFile(dir: File): File? {
        if (!dir.exists()) return null
        return dir.walkTopDown()
            .maxDepth(3)
            .firstOrNull { it.isFile && it.name.equals("tokens.txt", ignoreCase = true) && it.length() > 10L }
    }

    private fun findEspeakDataDir(dir: File): File? {
        if (!dir.exists()) return null
        val local = dir.walkTopDown()
            .maxDepth(3)
            .firstOrNull { it.isDirectory && it.name == "espeak-ng-data" && (it.listFiles()?.isNotEmpty() == true) }
        if (local != null) return local
        val shared = File(modelsRootDir, "espeak-ng-data")
        return if (shared.isDirectory && (shared.listFiles()?.isNotEmpty() == true)) shared else null
    }

    fun isVoiceReady(gender: VoiceGender): Boolean {
        return try {
            if (!_state.value.isNativeAvailable) return false
            val pack = SherpaVoicePack.forGender(gender)
            val dir = packDir(pack)
            readyMarker(pack).exists() && findOnnxFile(dir) != null && findTokensFile(dir) != null
        } catch (_: Throwable) {
            false
        }
    }

    fun refreshInstalledFlags() {
        try {
            val femaleReady = isVoiceReady(VoiceGender.FEMALE)
            val maleReady = isVoiceReady(VoiceGender.MALE)
            _state.update { current ->
                current.copy(
                    femaleStatus = when {
                        femaleReady -> SherpaVoiceStatus.READY
                        current.femaleStatus == SherpaVoiceStatus.DOWNLOADING ||
                            current.femaleStatus == SherpaVoiceStatus.EXTRACTING -> current.femaleStatus
                        else -> SherpaVoiceStatus.NOT_INSTALLED
                    },
                    maleStatus = when {
                        maleReady -> SherpaVoiceStatus.READY
                        current.maleStatus == SherpaVoiceStatus.DOWNLOADING ||
                            current.maleStatus == SherpaVoiceStatus.EXTRACTING -> current.maleStatus
                        else -> SherpaVoiceStatus.NOT_INSTALLED
                    }
                )
            }
        } catch (_: Throwable) {
            // Keep UI alive if storage scan fails
        }
    }

    /**
     * Silently installs the requested neural voice first, then pre-caches the other gender voice
     * in the background so both Male (Rohan) and Female (Priyamvada) are permanently offline-ready.
     */
    fun ensureVoiceInstalled(
        priorityGender: VoiceGender,
        preloadOther: Boolean = true,
        initialDelayMs: Long = 0L
    ) {
        if (!_state.value.isNativeAvailable) return
        val order = if (preloadOther) {
            listOf(priorityGender, if (priorityGender == VoiceGender.FEMALE) VoiceGender.MALE else VoiceGender.FEMALE)
        } else {
            listOf(priorityGender)
        }
        val needsWork = order.any { !isVoiceReady(it) }
        if (!needsWork) {
            refreshInstalledFlags()
            return
        }
        if (downloadJob?.isActive == true && _state.value.activeDownloadingGender == priorityGender) {
            return
        }
        downloadJob = scope.launch {
            try {
                if (initialDelayMs > 0L) delay(initialDelayMs)
                for (gender in order) {
                    if (!isActive) break
                    if (isVoiceReady(gender)) {
                        setPackStatus(gender, SherpaVoiceStatus.READY, 100)
                        continue
                    }
                    val ok = downloadAndInstallPack(SherpaVoicePack.forGender(gender))
                    if (!ok) {
                        // Stop preloading second pack right away if offline/no internet
                        break
                    }
                }
            } catch (_: CancellationException) {
                // Cancelled cleanly
            } catch (t: Throwable) {
                Log.w(TAG, "Background voice install aborted safely: ${t.message}")
            }
        }
    }

    private suspend fun downloadAndInstallPack(pack: SherpaVoicePack): Boolean = downloadMutex.withLock {
        if (isVoiceReady(pack.gender)) {
            setPackStatus(pack.gender, SherpaVoiceStatus.READY, 100)
            return true
        }
        val targetDir = packDir(pack)
        val tmpArchive = File(modelsRootDir, "${pack.modelId}.tar.bz2.tmp")
        return try {
            _state.update {
                it.copy(
                    activeDownloadingGender = pack.gender,
                    downloadProgressPercent = 0,
                    lastError = null
                )
            }
            setPackStatus(pack.gender, SherpaVoiceStatus.DOWNLOADING, 0)

            var downloaded = false
            var lastErr: Throwable? = null
            for (url in pack.downloadUrls) {
                try {
                    downloadFileHttps(url, tmpArchive) { percent ->
                        _state.update { it.copy(downloadProgressPercent = percent) }
                        setPackStatus(pack.gender, SherpaVoiceStatus.DOWNLOADING, percent)
                    }
                    downloaded = true
                    break
                } catch (ce: CancellationException) {
                    throw ce
                } catch (t: Throwable) {
                    lastErr = t
                    Log.w(TAG, "Mirror failed for ${pack.modelId}: $url -> ${t.message}")
                    if (tmpArchive.exists()) tmpArchive.delete()
                }
            }
            if (!downloaded) {
                throw lastErr ?: IllegalStateException("Download failed for ${pack.modelId}")
            }

            setPackStatus(pack.gender, SherpaVoiceStatus.EXTRACTING, 100)
            if (targetDir.exists()) targetDir.deleteRecursively()
            targetDir.mkdirs()

            extractTarBz2Safely(tmpArchive, targetDir)
            if (tmpArchive.exists()) tmpArchive.delete()

            // Ensure espeak-ng-data exists (some mirrors ship it separately)
            if (findEspeakDataDir(targetDir) == null) {
                val espeakTmp = File(modelsRootDir, "espeak-ng-data.tar.bz2.tmp")
                try {
                    downloadFileHttps(ESPEAK_DATA_URL, espeakTmp) { /* silent companion fetch */ }
                    extractTarBz2Safely(espeakTmp, modelsRootDir)
                } catch (t: Throwable) {
                    Log.w(TAG, "Companion espeak-ng-data fetch failed: ${t.message}")
                } finally {
                    if (espeakTmp.exists()) espeakTmp.delete()
                }
            }

            val onnx = findOnnxFile(targetDir)
            val tokens = findTokensFile(targetDir)
            if (onnx == null || tokens == null) {
                throw IllegalStateException("Missing model.onnx or tokens.txt in ${pack.modelId}")
            }

            readyMarker(pack).writeText("ok:${pack.modelId}:${System.currentTimeMillis()}")
            setPackStatus(pack.gender, SherpaVoiceStatus.READY, 100)
            _state.update { it.copy(activeDownloadingGender = null, lastError = null) }
            Log.i(TAG, "Sherpa voice installed offline: ${pack.modelId}")
            true
        } catch (ce: CancellationException) {
            if (tmpArchive.exists()) tmpArchive.delete()
            throw ce
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to install Sherpa voice ${pack.modelId}", t)
            try {
                if (tmpArchive.exists()) tmpArchive.delete()
                if (targetDir.exists() && !readyMarker(pack).exists()) {
                    targetDir.deleteRecursively()
                }
            } catch (_: Throwable) {
                // Ignore cleanup failure
            }
            _state.update {
                it.copy(
                    activeDownloadingGender = null,
                    downloadProgressPercent = 0,
                    lastError = t.message ?: "Voice download error"
                )
            }
            setPackStatus(pack.gender, SherpaVoiceStatus.ERROR, 0)
            false
        }
    }

    private fun setPackStatus(gender: VoiceGender, status: SherpaVoiceStatus, progress: Int) {
        _state.update {
            when (gender) {
                VoiceGender.FEMALE -> it.copy(
                    femaleStatus = status,
                    downloadProgressPercent = if (it.activeDownloadingGender == gender) progress else it.downloadProgressPercent
                )
                VoiceGender.MALE -> it.copy(
                    maleStatus = status,
                    downloadProgressPercent = if (it.activeDownloadingGender == gender) progress else it.downloadProgressPercent
                )
            }
        }
    }

    private fun downloadFileHttps(
        initialUrl: String,
        outputFile: File,
        onProgress: (Int) -> Unit
    ) {
        require(initialUrl.startsWith("https://")) { "Only HTTPS downloads allowed" }
        var currentUrl = initialUrl
        var redirects = 0
        var connection: HttpURLConnection? = null
        try {
            while (true) {
                connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20_000
                    readTimeout = 45_000
                    instanceFollowRedirects = false
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "YogSanjeevani-Android/1.0")
                }
                val code = connection.responseCode
                if (code in 301..308) {
                    val location = connection.getHeaderField("Location")
                        ?: throw IllegalStateException("Redirect missing Location header")
                    require(location.startsWith("https://")) { "Unsafe redirect blocked" }
                    connection.disconnect()
                    redirects++
                    if (redirects > 6) throw IllegalStateException("Too many redirects")
                    currentUrl = location
                    continue
                }
                if (code !in 200..299) {
                    throw IllegalStateException("HTTP $code downloading voice model")
                }
                break
            }

            val totalBytes = connection.contentLengthLong
            var downloadedBytes = 0L
            var lastReportedPct = -1

            outputFile.parentFile?.mkdirs()
            if (outputFile.exists()) outputFile.delete()

            BufferedInputStream(connection.inputStream, 32 * 1024).use { input ->
                FileOutputStream(outputFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read
                        if (totalBytes > 0L) {
                            val pct = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                            if (pct != lastReportedPct) {
                                lastReportedPct = pct
                                onProgress(pct)
                            }
                        }
                    }
                    output.flush()
                }
            }
            if (outputFile.length() < 100_000L) {
                throw IllegalStateException("Downloaded archive unexpectedly small")
            }
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Secure .tar.bz2 extraction with strict path-traversal (Zip-Slip) protection and
     * executable/symlink rejection (data files only).
     */
    private fun extractTarBz2Safely(archive: File, destDir: File) {
        val canonicalDest = destDir.canonicalFile.path
        FileInputStream(archive).use { fis ->
            BufferedInputStream(fis, 64 * 1024).use { bis ->
                BZip2CompressorInputStream(bis, true).use { bzIn ->
                    TarArchiveInputStream(bzIn).use { tarIn ->
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            val entry = tarIn.nextEntry ?: break
                            val entryName = entry.name.replace('\\', '/')
                            if (entryName.isBlank() || entryName.startsWith("/") || entryName.contains("..")) {
                                continue
                            }
                            if (entry.isSymbolicLink || entry.isLink) {
                                continue
                            }
                            val outFile = File(destDir, entryName)
                            val canonicalOut = outFile.canonicalFile.path
                            if (canonicalOut != canonicalDest && !canonicalOut.startsWith(canonicalDest + File.separator)) {
                                Log.w(TAG, "Blocked unsafe archive path: $entryName")
                                continue
                            }
                            if (entry.isDirectory) {
                                outFile.mkdirs()
                            } else {
                                // Only extract model data files (never executable native binaries)
                                val lower = outFile.name.lowercase()
                                if (lower.endsWith(".so") || lower.endsWith(".dex") || lower.endsWith(".jar") || lower.endsWith(".sh")) {
                                    continue
                                }
                                outFile.parentFile?.mkdirs()
                                FileOutputStream(outFile).use { fos ->
                                    while (true) {
                                        val count = tarIn.read(buffer)
                                        if (count <= 0) break
                                        fos.write(buffer, 0, count)
                                    }
                                    fos.flush()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun getOrLoadTts(pack: SherpaVoicePack): OfflineTts? = engineMutex.withLock {
        if (!_state.value.isNativeAvailable) return null
        if (loadedPack == pack && loadedTts != null) return loadedTts

        val dir = packDir(pack)
        val onnxFile = findOnnxFile(dir) ?: return null
        val tokensFile = findTokensFile(dir) ?: return null
        val espeakDir = findEspeakDataDir(dir)

        // Release/replace under nativeMutex: waits for any in-flight
        // generate() on the previous instance to finish first.
        return nativeMutex.withLock {
        try {
            loadedTts?.release()
        } catch (_: Throwable) {
            // Ignore cleanup errors
        }
        loadedTts = null
        loadedPack = null

        try {
            val vitsConfig = OfflineTtsVitsModelConfig(
                model = onnxFile.absolutePath,
                lexicon = "",
                tokens = tokensFile.absolutePath,
                dataDir = espeakDir?.absolutePath.orEmpty(),
                // Slightly calmer, more natural prosody for yoga instruction.
                noiseScale = 0.60f,
                noiseScaleW = 0.75f,
                lengthScale = 1.03f
            )
            val cpuThreads = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
            val modelConfig = OfflineTtsModelConfig(
                vits = vitsConfig,
                numThreads = cpuThreads,
                debug = false,
                provider = "cpu"
            )
            val ttsConfig = OfflineTtsConfig(
                model = modelConfig,
                maxNumSentences = 4,
                silenceScale = 0.28f
            )
            val instance = OfflineTts(assetManager = null, config = ttsConfig)
            loadedTts = instance
            loadedPack = pack
            _state.update { it.copy(activeLoadedGender = pack.gender) }
            Log.i(TAG, "Loaded Sherpa-ONNX model: ${pack.modelId} (sr=${instance.sampleRate()})")
            instance
        } catch (t: Throwable) {
            Log.e(TAG, "Sherpa-ONNX native initialization failed", t)
            if (t is UnsatisfiedLinkError || t is NoClassDefFoundError) {
                _state.update { it.copy(isNativeAvailable = false, lastError = t.message) }
            } else {
                _state.update { it.copy(lastError = t.message) }
            }
            null
        }
        }
    }

    /**
     * Normalizes Marathi/Hindi Devanagari for crisp Piper VITS (hi_IN) pronunciation.
     */
    private fun prepareTextForPiper(raw: String, language: AppLanguage): String {
        return SpeechTextNormalizer.normalizeForSpeech(
            raw = raw,
            language = language,
            smoothMarathiRetroflex = true
        )
    }

    /**
     * Splits a message into natural short sentences/clauses so Sherpa-ONNX Piper VITS never
     * truncates long yoga instructions and starts speaking the first sentence right away.
     */
    private fun splitIntoSentences(cleanedText: String): List<String> {
        return SpeechTextNormalizer.splitIntoSentences(cleanedText)
    }

    fun speak(
        text: String,
        language: AppLanguage,
        voiceGender: VoiceGender,
        playbackSpeed: Float = 1.0f,
        onEvent: ((OfflineVoiceEvent) -> Unit)? = null
    ): Boolean {
        // These packs are hi_IN only — English must use Android en-IN TTS.
        // Returning false here makes every caller fall back correctly.
        if (!VoiceEngineRouter.useNeuralOfflineTts(language)) return false
        if (!isVoiceReady(voiceGender)) return false
        val cleaned = prepareTextForPiper(text, language)
        if (cleaned.isBlank()) {
            onEvent?.invoke(OfflineVoiceEvent.Error)
            return true
        }

        val sentences = splitIntoSentences(cleaned)
        stop()
        lastSpeechGain = 1.0f
        val myToken = playbackToken.incrementAndGet()
        val pack = SherpaVoicePack.forGender(voiceGender)

        speakJob = scope.launch {
            var track: AudioTrack? = null
            var totalFramesWritten = 0L
            var sampleRate = 0
            var announcedSpeaking = false

            try {
                val tts = getOrLoadTts(pack)
                if (tts == null || !isActive || playbackToken.get() != myToken) {
                    if (playbackToken.get() == myToken) onEvent?.invoke(OfflineVoiceEvent.Error)
                    return@launch
                }

                val effectiveSpeed = (0.97f * playbackSpeed).coerceIn(0.72f, 1.25f)

                // Pipeline sentence synthesis: pre-generate sentence i+1 while sentence i plays
                // to eliminate awkward silent pauses between sentences.
                var nextAudioDeferred = async(Dispatchers.Default) {
                    nativeMutex.withLock {
                        tts.generate(text = sentences.first(), sid = 0, speed = effectiveSpeed)
                    }
                }

                for (index in sentences.indices) {
                    if (!isActive || playbackToken.get() != myToken) {
                        nextAudioDeferred.cancel()
                        break
                    }

                    val audio = nextAudioDeferred.await()
                    if (index + 1 < sentences.size && isActive && playbackToken.get() == myToken) {
                        val upcomingSentence = sentences[index + 1]
                        nextAudioDeferred = async(Dispatchers.Default) {
                            nativeMutex.withLock {
                                tts.generate(text = upcomingSentence, sid = 0, speed = effectiveSpeed)
                            }
                        }
                    }

                    if (!isActive || playbackToken.get() != myToken) break

                    val samples = audio.samples
                    val sr = audio.sampleRate
                    if (samples.isEmpty() || sr <= 0) {
                        Log.w(TAG, "Empty audio chunk for sentence ${index + 1}/${sentences.size}")
                        continue
                    }

                    if (track == null || sampleRate != sr) {
                        if (track != null) {
                            drainAndReleaseTrack(track, totalFramesWritten, sampleRate, myToken)
                            totalFramesWritten = 0L
                        }
                        sampleRate = sr
                        track = createSpeechAudioTrack(sr)
                        activeAudioTrack = track
                        track.play()
                    }

                    if (!announcedSpeaking) {
                        announcedSpeaking = true
                        onEvent?.invoke(OfflineVoiceEvent.Speaking)
                    }

                    totalFramesWritten += writeFloatPcmToTrack(track, samples, myToken)

                    // Calm natural breath pause between sentences (and small drain tail after final sentence)
                    val pauseMs = if (index < sentences.lastIndex) 180 else 200
                    val pauseSamples = ((sr * pauseMs) / 1000).coerceAtLeast(1024)
                    totalFramesWritten += writeSilenceToTrack(track, pauseSamples, myToken)
                }

                if (!announcedSpeaking) {
                    if (playbackToken.get() == myToken) onEvent?.invoke(OfflineVoiceEvent.Error)
                    return@launch
                }

                if (track != null) {
                    drainAndReleaseTrack(track, totalFramesWritten, sampleRate, myToken)
                    if (activeAudioTrack === track) {
                        activeAudioTrack = null
                    }
                    track = null
                }

                if (isActive && playbackToken.get() == myToken) {
                    onEvent?.invoke(OfflineVoiceEvent.Finished)
                }
            } catch (_: CancellationException) {
                // Stopped intentionally
            } catch (t: Throwable) {
                Log.e(TAG, "Sherpa-ONNX playback failed", t)
                if (playbackToken.get() == myToken) onEvent?.invoke(OfflineVoiceEvent.Error)
            } finally {
                val remainingTrack = track
                if (remainingTrack != null) {
                    safeReleaseTrack(remainingTrack)
                    if (activeAudioTrack === remainingTrack) {
                        activeAudioTrack = null
                    }
                }
            }
        }
        return true
    }

    fun speakSample(
        language: AppLanguage,
        voiceGender: VoiceGender,
        onEvent: ((OfflineVoiceEvent) -> Unit)? = null
    ): Boolean {
        val sample = when (language) {
            AppLanguage.MARATHI -> if (voiceGender == VoiceGender.MALE) {
                "नमस्कार. मी तुमचा योग मार्गदर्शक रोहन आहे. शांतपणे दीर्घ श्वास घ्या आणि योगास सुरुवात करूया."
            } else {
                "नमस्कार. मी तुमची योग मार्गदर्शिका प्रियम्वदा आहे. शांतपणे दीर्घ श्वास घ्या आणि योगास सुरुवात करूया."
            }
            AppLanguage.HINDI -> if (voiceGender == VoiceGender.MALE) {
                "नमस्ते। मैं आपका योग मार्गदर्शक रोहन हूँ। धीरे से गहरी सांस लें और योग अभ्यास शुरू करें।"
            } else {
                "नमस्ते। मैं आपकी योग मार्गदर्शिका प्रियम्वदा हूँ। धीरे से गहरी सांस लें और योग अभ्यास शुरू करें।"
            }
            AppLanguage.ENGLISH -> if (voiceGender == VoiceGender.MALE) {
                "Namaste. I am Rohan, your yoga guide. Take a slow, deep breath and relax your shoulders."
            } else {
                "Namaste. I am Priyamvada, your yoga guide. Take a slow, deep breath and relax your shoulders."
            }
        }
        return speak(sample, language, voiceGender, playbackSpeed = 1.0f, onEvent = onEvent)
    }

    private fun createSpeechAudioTrack(sampleRate: Int): AudioTrack {
        val minBufBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        // ~0.4s buffer keeps streaming smooth without holding excessive tail latency
        val targetBufBytes = maxOf(minBufBytes, ((sampleRate * 4) / 10) * 2)

        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(targetBufBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    private fun writeFloatPcmToTrack(track: AudioTrack, samples: FloatArray, token: Long): Long {
        if (samples.isEmpty()) return 0L
        // Peak-aware, smoothed gain (no per-sentence pumping) with a soft-knee
        // limiter that only touches samples above the ceiling — see SpeechLeveler.
        val gain = SpeechLeveler.computeGain(samples, lastSpeechGain)
        lastSpeechGain = gain

        val pcm16 = ShortArray(samples.size)
        for (i in samples.indices) {
            val limited = SpeechLeveler.limitSample(samples[i] * gain)
            pcm16[i] = (limited * Short.MAX_VALUE).toInt().toShort()
        }
        var offset = 0
        val chunkSize = 2048
        while (offset < pcm16.size && playbackToken.get() == token) {
            val count = minOf(chunkSize, pcm16.size - offset)
            val written = track.write(pcm16, offset, count)
            if (written <= 0) break
            offset += written
        }
        return offset.toLong()
    }

    private fun writeSilenceToTrack(track: AudioTrack, sampleCount: Int, token: Long): Long {
        val silence = ShortArray(minOf(sampleCount, 4096))
        var remaining = sampleCount
        var writtenTotal = 0L
        while (remaining > 0 && playbackToken.get() == token) {
            val toWrite = minOf(remaining, silence.size)
            val written = track.write(silence, 0, toWrite)
            if (written <= 0) break
            remaining -= written
            writtenTotal += written
        }
        return writtenTotal
    }

    /**
     * Waits until AudioTrack has actually played ALL queued PCM frames out of the speaker
     * before stopping/releasing, preventing the last words of a message from being cut off.
     */
    private suspend fun drainAndReleaseTrack(
        track: AudioTrack,
        totalFramesWritten: Long,
        sampleRate: Int,
        token: Long
    ) {
        try {
            if (sampleRate > 0 && totalFramesWritten > 0L && playbackToken.get() == token) {
                val maxWaitMs = ((totalFramesWritten * 1000L) / sampleRate) + 1500L
                val deadline = System.currentTimeMillis() + maxWaitMs
                var lastPlayed = -1L
                var lastAdvanceAt = System.currentTimeMillis()
                while (playbackToken.get() == token && System.currentTimeMillis() < deadline) {
                    val played = track.playbackHeadPosition.toLong() and 0xFFFFFFFFL
                    if (played >= totalFramesWritten) break
                    val now = System.currentTimeMillis()
                    if (played > lastPlayed) {
                        lastPlayed = played
                        lastAdvanceAt = now
                    } else if (now - lastAdvanceAt > 450L) {
                        // Audio hardware stopped advancing near tail — finish cleanly
                        break
                    }
                    delay(25L)
                }
            }
        } catch (_: CancellationException) {
            // Stopped immediately on cancel
        } catch (_: Throwable) {
            // Proceed to release
        } finally {
            safeReleaseTrack(track)
        }
    }

    private fun safeReleaseTrack(track: AudioTrack) {
        try {
            track.pause()
            track.flush()
            track.stop()
        } catch (_: Throwable) {
            // Ignore
        }
        try {
            track.release()
        } catch (_: Throwable) {
            // Ignore
        }
    }

    fun stop() {
        playbackToken.incrementAndGet()
        speakJob?.cancel()
        speakJob = null
        val track = activeAudioTrack
        activeAudioTrack = null
        if (track != null) {
            safeReleaseTrack(track)
        }
    }

    fun release() {
        stop()
        downloadJob?.cancel()
        scope.cancel()
        try {
            loadedTts?.release()
        } catch (_: Throwable) {
            // Ignore
        }
        loadedTts = null
        loadedPack = null
    }

    companion object {
        private const val TAG = "SherpaOfflineTts"
        private const val READY_MARKER_FILE = ".ready"
        private const val ESPEAK_DATA_URL =
            "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/espeak-ng-data.tar.bz2"
    }
}
