package com.example.audio

import kotlin.math.sqrt

/**
 * Pure loudness maths for the Sherpa-ONNX speech pipeline.
 *
 * Replaces the old per-sentence RMS gain + tanh waveshaping on every sample:
 * - Gain is chosen from the stricter of RMS target and peak ceiling, so a
 *   sentence normally needs no limiting at all (no distortion harmonics).
 * - Gain is smoothed against the previous sentence (max ±33%/−25% step) so
 *   consecutive sentences do not pump up and down in volume — one of the
 *   most obvious "robotic" tells in synthetic speech.
 * - Near-silence keeps the previous gain instead of exploding to max gain.
 */
object SpeechLeveler {

    const val TARGET_RMS = 0.16f
    const val TARGET_PEAK = 0.89f
    const val MIN_GAIN = 0.60f
    const val MAX_GAIN = 1.80f

    fun computeGain(
        samples: FloatArray,
        previousGain: Float,
        targetRms: Float = TARGET_RMS,
        targetPeak: Float = TARGET_PEAK
    ): Float {
        val previous = previousGain.coerceIn(MIN_GAIN, MAX_GAIN)
        if (samples.isEmpty()) return previous

        var sumSq = 0.0
        var peak = 0f
        for (sample in samples) {
            val abs = kotlin.math.abs(sample)
            if (abs > peak) peak = abs
            sumSq += (sample * sample).toDouble()
        }
        val rms = sqrt(sumSq / samples.size).toFloat()
        if (rms < 0.005f || peak < 0.005f) return previous

        val desired = minOf(targetRms / rms, targetPeak / peak)
            .coerceIn(MIN_GAIN, MAX_GAIN)
        // Smooth against previous sentence to avoid audible pumping.
        return desired.coerceIn(previous * 0.75f, previous * 1.33f)
            .coerceIn(MIN_GAIN, MAX_GAIN)
    }

    /**
     * Soft-knee limiter applied only above [TARGET_PEAK]; samples below the
     * knee pass through untouched (linear), preserving natural timbre.
     */
    fun limitSample(value: Float): Float {
        val abs = kotlin.math.abs(value)
        if (abs <= TARGET_PEAK) return value
        val sign = if (value < 0f) -1f else 1f
        val knee = (1f - TARGET_PEAK)
        val compressed = kotlin.math.tanh((abs - TARGET_PEAK) / knee) * knee
        return sign * (TARGET_PEAK + compressed).coerceAtMost(0.999f)
    }
}
