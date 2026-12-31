package com.example.audio

import com.example.data.AppLanguage

/**
 * Shared, pure speech text normalizer used by both Sherpa-ONNX Piper VITS and
 * Android TextToSpeech so Marathi, Hindi, and English yoga coaching cues sound
 * natural, complete, and properly paced with zero skipped symbols or abbreviations.
 */
object SpeechTextNormalizer {

    private val devanagariDigits = mapOf(
        '०' to '0', '१' to '1', '२' to '2', '३' to '3', '४' to '4',
        '५' to '5', '६' to '6', '७' to '7', '८' to '8', '९' to '9'
    )

    fun normalizeForSpeech(
        raw: String,
        language: AppLanguage,
        smoothMarathiRetroflex: Boolean = false
    ): String {
        val sb = StringBuilder(raw.length + 16)
        for (ch in raw) {
            sb.append(devanagariDigits[ch] ?: ch)
        }
        var text = sb.toString()
            .replace("ॐ", "ओम")
            .replace("।", ". ")
            .replace("॥", ". ")
            .replace("...", ", ")
            .replace("…", ", ")
            .replace("–", ", ")
            .replace("—", ", ")
            .replace("•", ". ")
            .replace(";", ", ")
            .replace(":", ", ")
            .replace("\n", ". ")
            .replace("+", when (language) {
                AppLanguage.MARATHI -> " अधिक "
                AppLanguage.HINDI -> " अधिक "
                AppLanguage.ENGLISH -> " plus "
            })
            .replace("%", when (language) {
                AppLanguage.MARATHI -> " टक्के"
                AppLanguage.HINDI -> " प्रतिशत"
                AppLanguage.ENGLISH -> " percent"
            })
            .replace("₹", when (language) {
                AppLanguage.MARATHI -> " रुपये"
                AppLanguage.HINDI -> " रुपये"
                AppLanguage.ENGLISH -> " rupees"
            })
            // Curly quotes confuse the Piper eSpeak phonemizer; straighten them
            // so contractions (don’t) and quoted cues are pronounced cleanly.
            .replace('‘', '\'')
            .replace('’', '\'')
            .replace('“', ' ')
            .replace('”', ' ')

        text = when (language) {
            AppLanguage.MARATHI -> text
                .replace("मि.", "मिनिटे")
                .replace("से.", "सेकंद")
                .replace("कॅल.", "कॅलरीज")
                .replace(Regex("\\bkcal\\b", RegexOption.IGNORE_CASE), "कॅलरीज")
            AppLanguage.HINDI -> text
                .replace("मि.", "मिनट")
                .replace("से.", "सेकंड")
                .replace(Regex("\\bkcal\\b", RegexOption.IGNORE_CASE), "कैलोरी")
            AppLanguage.ENGLISH -> text
                .replace(Regex("\\bmin\\.?\\b", RegexOption.IGNORE_CASE), "minutes")
                .replace(Regex("\\bsec\\.?\\b", RegexOption.IGNORE_CASE), "seconds")
                .replace(Regex("\\bkcal\\b", RegexOption.IGNORE_CASE), "calories")
        }

        text = text
            .replace(Regex("[\\p{So}\\p{Cn}]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        // Smooth Marathi retroflex 'ळ' for hi_IN eSpeak-ng phonemizer so words are never skipped
        if (smoothMarathiRetroflex && language == AppLanguage.MARATHI) {
            text = text.replace('ळ', 'ल')
        }
        return text
    }

    /**
     * Splits long instructions into short natural sentences/clauses so TTS starts
     * speaking immediately and never truncates trailing guidance cues.
     */
    fun splitIntoSentences(cleanedText: String, maxChunkLength: Int = 140): List<String> {
        val rawParts = cleanedText
            .split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.any(Char::isLetterOrDigit) }

        // Word-packing fallback: a long clause with no comma used to stay
        // oversized (Piper prosody degrades and can truncate). Pack words so
        // every chunk is <= maxChunkLength except a single very long word.
        fun packWords(text: String): List<String> {
            val packed = mutableListOf<String>()
            var chunk = StringBuilder()
            for (word in text.split(' ').filter { it.isNotBlank() }) {
                if (chunk.isNotEmpty() && chunk.length + 1 + word.length > maxChunkLength) {
                    packed.add(chunk.toString().trim())
                    chunk = StringBuilder(word)
                } else {
                    if (chunk.isNotEmpty()) chunk.append(' ')
                    chunk.append(word)
                }
            }
            if (chunk.isNotEmpty()) packed.add(chunk.toString().trim())
            return packed
        }

        val result = mutableListOf<String>()
        for (part in rawParts) {
            if (part.length <= maxChunkLength) {
                result.add(part)
            } else {
                val subParts = part.split(Regex("(?<=,)\\s+"))
                    .map { it.trim() }
                    .filter { it.any(Char::isLetterOrDigit) }
                var chunk = StringBuilder()
                for (sub in subParts) {
                    when {
                        sub.length > maxChunkLength -> {
                            if (chunk.isNotEmpty()) {
                                result.addAll(packWords(chunk.toString()))
                                chunk = StringBuilder()
                            }
                            result.addAll(packWords(sub))
                        }
                        chunk.isNotEmpty() && chunk.length + sub.length + 1 > maxChunkLength -> {
                            result.add(chunk.toString().trim())
                            chunk = StringBuilder(sub)
                        }
                        else -> {
                            if (chunk.isNotEmpty()) chunk.append(' ')
                            chunk.append(sub)
                        }
                    }
                }
                if (chunk.isNotEmpty()) {
                    result.add(chunk.toString().trim())
                }
            }
        }
        return result
            .map { s -> if (s.endsWith('.') || s.endsWith('!') || s.endsWith('?')) s else "$s." }
            .ifEmpty { if (cleanedText.isNotBlank()) listOf(cleanedText) else emptyList() }
    }
}
