package com.example.util

import com.example.data.AppLanguage
import java.util.Calendar

object MarathiUtils {
    private val marathiDigits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')

    fun toMarathiDigits(number: Int): String {
        return number.toString().toMarathiDigits()
    }

    fun String.toMarathiDigits(): String {
        val sb = StringBuilder(length)
        for (ch in this) {
            if (ch in '0'..'9') {
                sb.append(marathiDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDurationMarathi(totalSeconds: Int): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0)
        val mins = safeSeconds / 60
        val secs = safeSeconds % 60
        val mm = mins.toString().padStart(2, '0')
        val ss = secs.toString().padStart(2, '0')
        return "$mm:$ss".toMarathiDigits()
    }

    fun formatMinutesMarathi(totalSeconds: Int): String {
        val mins = (totalSeconds / 60).coerceAtLeast(1)
        return "${toMarathiDigits(mins)} मिनिटे"
    }

    fun greetingForCurrentTime(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return greetingForHour(hour, AppLanguage.MARATHI, "")
    }

    fun shortGreetingForHour(hour: Int, language: AppLanguage, userName: String = ""): String {
        val cleanName = userName.trim()
        val salutation = when (language) {
            AppLanguage.MARATHI -> when (hour) {
                in 4..11 -> "सुप्रभात"
                in 12..16 -> "नमस्कार"
                else -> "शुभ संध्या"
            }
            AppLanguage.HINDI -> when (hour) {
                in 4..11 -> "सुप्रभात"
                in 12..16 -> "नमस्ते"
                else -> "शुभ संध्या"
            }
            AppLanguage.ENGLISH -> when (hour) {
                in 4..11 -> "Good morning"
                in 12..16 -> "Good afternoon"
                else -> "Good evening"
            }
        }
        return if (cleanName.isNotEmpty()) "$salutation, $cleanName!" else "$salutation!"
    }

    fun greetingForHour(hour: Int, language: AppLanguage, userName: String = ""): String {
        val head = shortGreetingForHour(hour, language, userName)
        val tail = when (language) {
            AppLanguage.MARATHI -> when (hour) {
                in 4..11 -> "आरोग्य हीच खरी संपत्ती आहे."
                in 12..16 -> "दुपारच्या विश्रांतीनंतर मन शांत करा."
                else -> "दिवसभराचा ताण हलका करूया."
            }
            AppLanguage.HINDI -> when (hour) {
                in 4..11 -> "स्वास्थ्य ही सच्ची संपत्ति है।"
                in 12..16 -> "दोपहर के विश्राम के साथ मन शांत करें।"
                else -> "दिन भर का तनाव हल्का करें।"
            }
            AppLanguage.ENGLISH -> when (hour) {
                in 4..11 -> "Health is true wealth."
                in 12..16 -> "Pause and refresh your mind."
                else -> "Release the day's stress gently."
            }
        }
        return "$head $tail"
    }

    fun shortGreetingForCurrentTime(language: AppLanguage, userName: String = ""): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return shortGreetingForHour(hour, language, userName)
    }

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(year, month, day)
    }

    fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(year, month, day)
    }
}
