package com.example.util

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
        return when (hour) {
            in 4..11 -> "सुप्रभात! आरोग्य हीच खरी संपत्ती आहे."
            in 12..16 -> "नमस्कार! दुपारच्या विश्रांतीनंतर मन शांत करा."
            else -> "शुभ संध्या! दिवसभराचा ताण हलका करूया."
        }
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
