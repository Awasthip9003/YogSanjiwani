package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class BreathCueType {
    INHALE, // 0: Soft rising flute/bowl glide + airy inward breeze (eyes-closed IN cue)
    HOLD,   // 1: Delicate serene crystal bell ping (eyes-closed PAUSE cue)
    EXHALE  // 2: Warm descending flute/bowl glide + soft outward breeze (eyes-closed OUT cue)
}

/**
 * Synthesizes ultra-calm, organic Indian acoustic sound cues for Anulom-Vilom Pranayama
 * so practitioners can follow Inhale -> Hold -> Exhale effortlessly with their eyes closed.
 * 100% offline PCM synthesis via AudioTrack — zero external audio file overhead.
 */
class PranayamaSoundCuePlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var activeJob: Job? = null
    @Volatile
    private var activeTrack: AudioTrack? = null

    fun playCueForPhase(
        phaseIndex: Int,
        playbackSpeed: Float = 1.0f,
        duckForVoice: Boolean = false
    ) {
        val cue = when (phaseIndex) {
            0 -> BreathCueType.INHALE
            1 -> BreathCueType.HOLD
            else -> BreathCueType.EXHALE
        }
        playCue(cue = cue, playbackSpeed = playbackSpeed, duckForVoice = duckForVoice)
    }

    fun playCue(
        cue: BreathCueType,
        playbackSpeed: Float = 1.0f,
        duckForVoice: Boolean = false
    ) {
        stop()
        activeJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val speed = playbackSpeed.coerceIn(0.75f, 1.25f)
                val durationSeconds = when (cue) {
                    BreathCueType.INHALE -> (2.4 / speed).coerceIn(1.8, 3.2)
                    BreathCueType.HOLD -> 1.15
                    BreathCueType.EXHALE -> (2.6 / speed).coerceIn(2.0, 3.5)
                }
                val numSamples = (sampleRate * durationSeconds).toInt()
                val pcmData = ShortArray(numSamples)
                val volumeScale = if (duckForVoice) 0.22 else 0.36
                val rng = Random(42)

                // Low-pass filter state for silky natural airy breeze (no harsh static)
                var lp1 = 0.0
                var lp2 = 0.0
                var phaseAccum1 = 0.0
                var phaseAccum2 = 0.0

                for (i in 0 until numSamples) {
                    if (!isActive) return@launch
                    val t = i.toDouble() / sampleRate
                    val progress = (t / durationSeconds).coerceIn(0.0, 1.0)

                    // White noise passed through double one-pole low-pass filter for velvety breath air
                    val white = rng.nextDouble(-1.0, 1.0)
                    val alphaNoise = when (cue) {
                        BreathCueType.INHALE -> 0.04 + 0.06 * progress      // Brightens gently inhaling
                        BreathCueType.HOLD -> 0.02
                        BreathCueType.EXHALE -> 0.09 - 0.055 * progress     // Softens warmly exhaling
                    }
                    lp1 += alphaNoise * (white - lp1)
                    lp2 += alphaNoise * (lp1 - lp2)

                    val sample = when (cue) {
                        BreathCueType.INHALE -> {
                            // Serene ascending Raga Bhupali bansuri-bowl glide: Sa (261.6Hz) -> Ga (329.6Hz) -> Pa (392.0Hz)
                            val eased = progress * progress * (3.0 - 2.0 * progress)
                            val freq1 = 261.63 + (392.00 - 261.63) * eased
                            val freq2 = freq1 * 1.5
                            phaseAccum1 += 2.0 * PI * freq1 / sampleRate
                            phaseAccum2 += 2.0 * PI * freq2 / sampleRate

                            val env = sin(progress * PI).let { it * it }
                            val tone = 0.62 * sin(phaseAccum1) + 0.16 * sin(phaseAccum2)
                            val breathAir = lp2 * 1.35 * sin(progress * PI)
                            (tone + breathAir) * env
                        }

                        BreathCueType.HOLD -> {
                            // Delicate peaceful stillness ping at high Sa' (523.25Hz) + soft fifth shimmer
                            val attack = ((t / 0.028).coerceIn(0.0, 1.0)).let { it * it }
                            val tail = ((durationSeconds - t) / 0.18).coerceIn(0.0, 1.0)
                            val tone = 0.65 * exp(-3.4 * t) * sin(2.0 * PI * 523.25 * t) +
                                0.22 * exp(-5.0 * t) * sin(2.0 * PI * 783.99 * t)
                            tone * attack * tail
                        }

                        BreathCueType.EXHALE -> {
                            // Warm descending bansuri-bowl glide: Pa (392.0Hz) -> Ga (329.6Hz) -> Sa (261.6Hz)
                            val eased = progress * progress * (3.0 - 2.0 * progress)
                            val freq1 = 392.00 - (392.00 - 261.63) * eased
                            val freq2 = freq1 * 1.25 // Soft soothing major-third warmth
                            phaseAccum1 += 2.0 * PI * freq1 / sampleRate
                            phaseAccum2 += 2.0 * PI * freq2 / sampleRate

                            val attack = ((t / 0.14).coerceIn(0.0, 1.0)).let { it * it }
                            val release = ((1.0 - progress) * 1.35).coerceIn(0.0, 1.0)
                            val env = attack * sin(progress * PI * 0.85 + 0.15 * PI) * (0.45 + 0.55 * release)
                            val tone = 0.62 * sin(phaseAccum1) + 0.14 * sin(phaseAccum2)
                            val breathAir = lp2 * 1.45 * (1.0 - 0.35 * progress)
                            (tone + breathAir) * env
                        }
                    }

                    val scaled = (sample * volumeScale * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcmData[i] = scaled.toShort()
                }

                if (!isActive) return@launch

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioContentTypeHelper.musicType())
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcmData.size * 2)
                    .build()

                activeTrack = track
                track.write(pcmData, 0, pcmData.size)
                track.play()
                Thread.sleep((durationSeconds * 1000).toLong() + 100L)
            } catch (_: InterruptedException) {
                // Stopped cleanly by pause/skip/new cue
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/muted devices
            } finally {
                try {
                    track?.stop()
                } catch (_: Throwable) {
                }
                try {
                    track?.release()
                } catch (_: Throwable) {
                }
                if (activeTrack === track) {
                    activeTrack = null
                }
            }
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        val current = activeTrack
        activeTrack = null
        if (current != null) {
            try {
                current.stop()
            } catch (_: Throwable) {
            }
            try {
                current.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        stop()
        scope.cancel()
    }
}

private object AudioContentTypeHelper {
    fun musicType(): Int = AudioAttributes.CONTENT_TYPE_MUSIC
}
