package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes a warm, organic Tibetan singing bowl / soft brass temple chime
 * with gentle rounded harmonics and a silky attack/release envelope.
 */
class TempleBellPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playBell(isCompletionBell: Boolean = false) {
        scope.launch {
            var audioTrack: AudioTrack? = null
            try {
                val sampleRate = 44100
                val durationSeconds = if (isCompletionBell) 3.8 else 2.8
                val numSamples = (sampleRate * durationSeconds).toInt()
                val pcmData = ShortArray(numSamples)

                // Warm peaceful singing bowl fundamental (OM-resonant 256Hz / 320Hz soft warmth)
                val baseFreq = if (isCompletionBell) 320.0 else 256.0
                val harmonics = listOf(
                    Triple(1.0, 0.58, 1.15),   // Deep warm root
                    Triple(1.998, 0.22, 1.85), // Gentle shimmer octave (slight natural detune)
                    Triple(2.756, 0.08, 2.75), // Soft bronze overtone
                    Triple(4.003, 0.025, 4.2)  // Airy halo
                )

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    // Smooth 45ms cosine-like attack eliminates harsh metallic click
                    val attack = ((t / 0.045).coerceIn(0.0, 1.0)).let { it * it }
                    // Soft fade-out tail in final 0.4s
                    val tailFade = ((durationSeconds - t) / 0.40).coerceIn(0.0, 1.0)
                    // Subtle warm acoustic beating (0.6 Hz shimmer)
                    val shimmer = 0.94 + 0.06 * sin(2.0 * PI * 0.65 * t)

                    var sample = 0.0
                    for ((ratio, amp, decay) in harmonics) {
                        val f = baseFreq * ratio
                        sample += amp * exp(-decay * t) * sin(2.0 * PI * f * t)
                        if (isCompletionBell && t >= 0.95) {
                            val t2 = t - 0.95
                            val a2 = ((t2 / 0.045).coerceIn(0.0, 1.0)).let { it * it }
                            val f2 = baseFreq * 1.25 * ratio // Gentle serene major-third chord chime
                            sample += amp * 0.62 * a2 * exp(-decay * t2) * sin(2.0 * PI * f2 * t2)
                        }
                    }

                    val scaled = (sample * attack * tailFade * shimmer * 0.42 * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcmData[i] = scaled.toShort()
                }

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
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

                audioTrack.write(pcmData, 0, pcmData.size)
                audioTrack.play()
                delay((durationSeconds * 1000).toLong() + 180L)
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/muted devices
            } finally {
                try {
                    audioTrack?.stop()
                } catch (_: Throwable) {
                }
                try {
                    audioTrack?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun release() {
        scope.cancel()
    }
}
