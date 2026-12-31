package com.example.audio

import com.example.data.AppLanguage

/**
 * Single source of truth for which TTS engine may speak which language.
 *
 * The bundled Sherpa-ONNX Piper packs (Priyamvada / Rohan) are hi_IN models:
 * their eSpeak-ng phonemizer assumes Devanagari. Feeding English text to them
 * produces broken, heavily accented speech, so English always routes to
 * Android TextToSpeech with a genuine en-IN voice instead. Marathi and Hindi
 * share the Devanagari script and use the neural offline packs (with the
 * Android engine kept as automatic fallback).
 */
object VoiceEngineRouter {

    fun useNeuralOfflineTts(language: AppLanguage): Boolean =
        language == AppLanguage.MARATHI || language == AppLanguage.HINDI
}
