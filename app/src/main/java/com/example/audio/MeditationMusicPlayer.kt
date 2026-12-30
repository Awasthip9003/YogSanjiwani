package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.data.MeditationMusicTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private const val TAG = "MeditationMusicPlayer"
private const val SAMPLE_RATE = 22050
private const val FRAMES_PER_CHUNK = 1024

/**
 * 100% offline meditation music engine with Om Resonance (136.1 Hz) as the permanent default:
 * 1. OM_DRONE — lush 136.1 Hz harmonic Om resonance synthesized in stereo
 * 2. GENTLE_RAIN — warm low-pass filtered ambient rain & breeze in stereo
 * 3. SINGING_BOWLS — resonant Tibetan bronze singing bowl harmonic swells
 *
 * Includes real-time user volume control and smooth ducking whenever the voice coach speaks.
 */
class MeditationMusicPlayer(@Suppress("UNUSED_PARAMETER") context: Context) {

    private var synthThread: Thread? = null

    @Volatile
    private var activeTrack: MeditationMusicTrack = MeditationMusicTrack.OM_DRONE

    @Volatile
    private var userVolume: Float = 0.65f

    @Volatile
    private var isDucked: Boolean = false

    @Volatile
    private var isPlayingRequested: Boolean = false

    @Volatile
    private var isSynthRunning: Boolean = false

    private val effectiveVolume: Float
        get() {
            val base = userVolume.coerceIn(0.15f, 1.0f)
            return if (isDucked) (base * 0.40f).coerceIn(0.08f, 0.45f) else base
        }

    fun setTrack(track: MeditationMusicTrack) {
        if (activeTrack == track) return
        activeTrack = track
        if (isPlayingRequested) {
            stopSynth()
            startSynth(activeTrack)
        } else {
            stopSynth()
        }
    }

    fun setVolume(volume: Float) {
        userVolume = volume.coerceIn(0.15f, 1.0f)
    }

    fun start() {
        isPlayingRequested = true
        startSynth(activeTrack)
    }

    fun pause() {
        isPlayingRequested = false
        stopSynth()
    }

    fun stop() {
        isPlayingRequested = false
        stopSynth()
    }

    fun setDucked(ducked: Boolean) {
        isDucked = ducked
    }

    fun release() {
        isPlayingRequested = false
        stopSynth()
    }

    private fun startSynth(track: MeditationMusicTrack) {
        if (isSynthRunning && synthThread?.isAlive == true) return
        stopSynth()
        isSynthRunning = true

        synthThread = thread(start = true, isDaemon = true, name = "YogMeditationSynth") {
            var audioTrack: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(FRAMES_PER_CHUNK * 4)

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(buildStereoPcmFormat())
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack.play()

                val pcm = ShortArray(FRAMES_PER_CHUNK * 2)
                var sampleIndex = 0L
                var smoothGain = 0f

                // Filter states for warm gentle rain
                var lpL1 = 0.0
                var lpL2 = 0.0
                var lpR1 = 0.0
                var lpR2 = 0.0
                val rng = Random(42)

                // Singing bowl trigger state
                val bowlIntervalSamples = (SAMPLE_RATE * 5.8).toLong()
                var bowlBaseFreq = 256.0
                var bowlIndex = 0
                val bowlFreqs = doubleArrayOf(256.0, 288.0, 320.0, 384.0, 224.0)

                while (isSynthRunning && activeTrack == track && isPlayingRequested) {
                    val targetGain = effectiveVolume
                    for (i in 0 until FRAMES_PER_CHUNK) {
                        val t = sampleIndex.toDouble() / SAMPLE_RATE
                        smoothGain += (targetGain - smoothGain) * 0.0018f

                        val left: Double
                        val right: Double

                        when (track) {
                            MeditationMusicTrack.OM_DRONE -> {
                                // Deep 136.1 Hz Earth/Om fundamental with warm fifth & subtle binaural shimmer
                                val breath = 0.72 + 0.28 * sin(2.0 * PI * t / 11.0)
                                val f0 = 136.1
                                val sL = 0.44 * sin(2.0 * PI * f0 * t) +
                                    0.22 * sin(2.0 * PI * (f0 * 1.5 - 0.18) * t) +
                                    0.18 * sin(2.0 * PI * (f0 * 2.0 + 0.12) * t) +
                                    0.08 * sin(2.0 * PI * (f0 * 0.5) * t)
                                val sR = 0.44 * sin(2.0 * PI * (f0 + 0.32) * t) +
                                    0.22 * sin(2.0 * PI * (f0 * 1.5 + 0.18) * t) +
                                    0.18 * sin(2.0 * PI * (f0 * 2.0 - 0.12) * t) +
                                    0.08 * sin(2.0 * PI * (f0 * 0.5) * t)
                                left = sL * breath * 0.46
                                right = sR * breath * 0.46
                            }
                            MeditationMusicTrack.GENTLE_RAIN -> {
                                val breezeL = 0.74 + 0.26 * sin(2.0 * PI * t / 9.5)
                                val breezeR = 0.74 + 0.26 * sin(2.0 * PI * t / 10.7 + 1.1)
                                val nL = rng.nextDouble(-1.0, 1.0)
                                val nR = rng.nextDouble(-1.0, 1.0)
                                lpL1 += 0.06 * (nL - lpL1)
                                lpL2 += 0.16 * (lpL1 - lpL2)
                                lpR1 += 0.06 * (nR - lpR1)
                                lpR2 += 0.16 * (lpR1 - lpR2)
                                left = (lpL2 * 1.65 + lpL1 * 0.55) * breezeL
                                right = (lpR2 * 1.65 + lpR1 * 0.55) * breezeR
                            }
                            MeditationMusicTrack.SINGING_BOWLS -> {
                                val phasePos = sampleIndex % bowlIntervalSamples
                                if (phasePos == 0L && sampleIndex > 0L) {
                                    bowlIndex = (bowlIndex + 1) % bowlFreqs.size
                                    bowlBaseFreq = bowlFreqs[bowlIndex]
                                }
                                val bt = phasePos.toDouble() / SAMPLE_RATE
                                val attack = (bt / 0.18).coerceIn(0.0, 1.0)
                                val env = attack * exp(-bt * 0.52)
                                val bed = 0.10 * sin(2.0 * PI * 128.0 * t)
                                val hL = 0.46 * sin(2.0 * PI * bowlBaseFreq * bt) +
                                    0.22 * sin(2.0 * PI * (bowlBaseFreq * 2.71) * bt) * exp(-bt * 0.9) +
                                    0.11 * sin(2.0 * PI * (bowlBaseFreq * 4.82) * bt) * exp(-bt * 1.4)
                                val hR = 0.46 * sin(2.0 * PI * (bowlBaseFreq + 1.1) * bt) +
                                    0.22 * sin(2.0 * PI * (bowlBaseFreq * 2.71 - 0.8) * bt) * exp(-bt * 0.9) +
                                    0.11 * sin(2.0 * PI * (bowlBaseFreq * 4.82 + 0.6) * bt) * exp(-bt * 1.4)
                                left = (hL * env + bed) * 0.48
                                right = (hR * env + bed) * 0.48
                            }
                        }

                        val outL = (left * smoothGain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        val outR = (right * smoothGain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[i * 2] = outL.toShort()
                        pcm[i * 2 + 1] = outR.toShort()
                        sampleIndex++
                    }
                    audioTrack.write(pcm, 0, pcm.size)
                }

                // Gentle click-free fade-out tail on pause/stop so headphones never pop
                if (smoothGain > 0.005f) {
                    val fadeFrames = FRAMES_PER_CHUNK
                    for (i in 0 until fadeFrames) {
                        val fade = 1f - (i.toFloat() / fadeFrames.toFloat())
                        val outL = (pcm[i * 2] * fade).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        val outR = (pcm[i * 2 + 1] * fade).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[i * 2] = outL.toShort()
                        pcm[i * 2 + 1] = outR.toShort()
                    }
                    audioTrack.write(pcm, 0, pcm.size)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Synth playback stopped: ${t.message}")
            } finally {
                try {
                    audioTrack?.pause()
                    audioTrack?.flush()
                    audioTrack?.release()
                } catch (_: Throwable) {
                    // Ignore cleanup errors
                }
                isSynthRunning = false
            }
        }
    }

    private fun stopSynth() {
        isSynthRunning = false
        synthThread = null
    }
}

private fun buildStereoPcmFormat(): AudioFormat {
    return AudioFormat.Builder()
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(SAMPLE_RATE)
        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
        .build()
}
