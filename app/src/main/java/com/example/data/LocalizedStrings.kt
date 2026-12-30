package com.example.data

import com.example.util.MarathiUtils

data class UiStrings(
    val appName: String,
    val tagline: String,
    val developedBy: String,
    val devInfoTitle: String,
    val devRole: String,
    val devMission: String,
    val devDisclaimer: String,
    val contactWhatsapp: String,
    val contactEmail: String,
    val contactInstagram: String,
    val closeBtn: String,
    val profileTitle: String,
    val profileSubtitle: String,
    val uploadPhoto: String,
    val removePhoto: String,
    val nameLabel: String,
    val namePlaceholder: String,
    val selectLanguage: String,
    val selectVoice: String,
    val voiceFemale: String,
    val voiceFemaleDesc: String,
    val voiceMale: String,
    val voiceMaleDesc: String,
    val reminderTitle: String,
    val reminderTimeLabel: String,
    val reminderTestBtn: String,
    val saveContinueBtn: String,
    val streakLabel: String,
    val streakDaysLabel: String,
    val totalSessionsLabel: String,
    val totalMinutesLabel: String,
    val completedTodayBadge: String,
    val startDailyCta: String,
    val startRoutineCta: String,
    val dailyBadge: String,
    val dailyTitle: String,
    val subhashitTitle: String,
    val routinesHeader: String,
    val routinesSubheader: String,
    val previewStepsTitle: String,
    val medicalNote: String,
    val stepWord: String,
    val minutesWord: String,
    val pauseBtn: String,
    val playBtn: String,
    val nextBtn: String,
    val prevBtn: String,
    val finishBtn: String,
    val replayVoiceBtn: String,
    val musicBtn: String,
    val uploadGifBtn: String,
    val resetGifBtn: String,
    val playlistTitle: String,
    val breatheIn: String,
    val breatheHold: String,
    val breatheOut: String,
    val secondsWord: String,
    val playingStatus: String,
    val pausedStatus: String,
    val completionTitle: String,
    val completionSubtitle: String,
    val backHomeBtn: String,
    val repeatRoutineBtn: String,
    val todayMinutesLabel: String,
    val voiceAiReady: String,
    val voiceAiPreparing: String,
    val voiceAiSpeaking: String,
    val voiceAiFallback: String,
    val reminderNotifTitle: String,
    val reminderSavedMsg: String,
    val reminderDisabledMsg: String
) {
    fun greeting(userName: String): String {
        val lang = when (this) {
            Marathi -> AppLanguage.MARATHI
            Hindi -> AppLanguage.HINDI
            else -> AppLanguage.ENGLISH
        }
        return MarathiUtils.greetingForHour(
            hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),
            language = lang,
            userName = userName
        )
    }

    fun formatCalories(calories: Int, language: AppLanguage): String {
        val unit = when (language) {
            AppLanguage.MARATHI -> "कॅल."
            AppLanguage.HINDI -> "कैलोरी"
            AppLanguage.ENGLISH -> "kcal"
        }
        return "${formatDigits(calories.coerceAtLeast(0), language)} $unit"
    }

    val loopWord: String
        get() = when (this) {
            Marathi -> "लूप"
            Hindi -> "लूप"
            else -> "Loop"
        }

    val kcalShort: String
        get() = when (this) {
            Marathi -> "कॅल."
            Hindi -> "कैलोरी"
            else -> "kcal"
        }

    fun reminderSpokenMessage(userName: String): String {
        val cleanName = userName.trim()
        return when (this) {
            Marathi -> if (cleanName.isNotEmpty()) "$cleanName, तुमच्या दररोजच्या योगाभ्यासाची वेळ झाली आहे." else "तुमच्या दररोजच्या योगाभ्यासाची वेळ झाली आहे."
            Hindi -> if (cleanName.isNotEmpty()) "$cleanName, आपके दैनिक योगाभ्यास का समय हो गया है।" else "आपके दैनिक योगाभ्यास का समय हो गया है।"
            else -> if (cleanName.isNotEmpty()) "$cleanName, it is time for your daily yoga practice." else "It is time for your daily yoga practice."
        }
    }

    fun formatDigits(number: Int, language: AppLanguage): String {
        return when (language) {
            AppLanguage.ENGLISH -> number.toString()
            else -> MarathiUtils.toMarathiDigits(number)
        }
    }

    fun formatDuration(seconds: Int, language: AppLanguage): String {
        val safe = seconds.coerceAtLeast(0)
        val mm = (safe / 60).toString().padStart(2, '0')
        val ss = (safe % 60).toString().padStart(2, '0')
        val raw = "$mm:$ss"
        return when (language) {
            AppLanguage.ENGLISH -> raw
            else -> with(MarathiUtils) { raw.toMarathiDigits() }
        }
    }

    fun formatMinutes(seconds: Int, language: AppLanguage): String {
        val mins = (seconds / 60).coerceAtLeast(1)
        return "${formatDigits(mins, language)} $minutesWord"
    }

    companion object {
        val Marathi = UiStrings(
            appName = "योगसंजीवनी",
            tagline = "दररोज २० मिनिटे निरोगी आयुष्यासाठी",
            developedBy = "Developed by Awasthi Pradeep",
            devInfoTitle = "डेव्हलपर माहिती",
            devRole = "App Creator & Developer",
            devMission = "मराठी माणसाच्या दैनंदिन आरोग्यासाठी आणि तणावमुक्त जीवनासाठी बनवलेले १००% ऑफलाईन योगा अँप.",
            devDisclaimer = "टीप: गंभीर आजार, शस्त्रक्रिया किंवा उच्च रक्तदाब असल्यास योगाभ्यास सुरू करण्यापूर्वी डॉक्टरांचा सल्ला अवश्य घ्यावा.",
            contactWhatsapp = "व्हॉट्सॲप • 9260609003",
            contactEmail = "ई-मेल • awasthip9003@gmail.com",
            contactInstagram = "इंस्टाग्राम • @awasthip1567",
            closeBtn = "बंद करा",
            profileTitle = "तुमचे प्रोफाइल",
            profileSubtitle = "भाषा, आवाज आणि दररोजचे रिमाइंडर निवडा",
            uploadPhoto = "फोटो निवडा",
            removePhoto = "फोटो काढा",
            nameLabel = "तुमचे नाव",
            namePlaceholder = "उदा. राजेश / सुनीता",
            selectLanguage = "भाषा निवडा (Language)",
            selectVoice = "आवाज निवडा (Voice)",
            voiceFemale = "महिला आवाज",
            voiceFemaleDesc = "शांत व मधुर आवाज",
            voiceMale = "पुरुष आवाज",
            voiceMaleDesc = "गंभीर व स्पष्ट आवाज",
            reminderTitle = "दररोजचे योग रिमाइंडर",
            reminderTimeLabel = "रिमाइंडरची वेळ",
            reminderTestBtn = "रिमाइंडर तपासा",
            saveContinueBtn = "जतन करा आणि सुरू करा",
            streakLabel = "नियमितपणा",
            streakDaysLabel = "सलग दिवस",
            totalSessionsLabel = "एकूण सराव",
            totalMinutesLabel = "एकूण मिनिटे",
            completedTodayBadge = "आजचा सराव पूर्ण ✓",
            startDailyCta = "आजचा २० मिनिटांचा सराव सुरू करा",
            startRoutineCta = "हा सराव सुरू करा",
            dailyBadge = "दररोजचा मुख्य सराव • ६ आसने • २० मिनिटे",
            dailyTitle = "आजचा २० मिनिटांचा संपूर्ण योग",
            subhashitTitle = "आजचा आरोग्य सुविचार",
            routinesHeader = "तुमच्या गरजेनुसार खास योग विभाग",
            routinesSubheader = "खालीलपैकी तुमच्या सोयीनुसार कोणताही सराव निवडा:",
            previewStepsTitle = "निवडलेल्या सरावाचे टप्पे",
            medicalNote = "टीप: गंभीर आजार, शस्त्रक्रिया किंवा उच्च रक्तदाब असल्यास डॉक्टरांच्या सल्ल्यानेच योग करावा.",
            stepWord = "टप्पा",
            minutesWord = "मिनिटे",
            pauseBtn = "थांबा",
            playBtn = "सुरू करा",
            nextBtn = "पुढील",
            prevBtn = "मागील",
            finishBtn = "पूर्ण",
            replayVoiceBtn = "आवाज पुन्हा ऐका",
            musicBtn = "पार्श्वसंगीत",
            uploadGifBtn = "GIF बदला",
            resetGifBtn = "मूळ GIF",
            playlistTitle = "६ योगासनांची यादी (२० मिनिटे)",
            breatheIn = "श्वास आत घ्या ⬆️",
            breatheHold = "थांबा ⏸",
            breatheOut = "श्वास बाहेर सोडा ⬇️",
            secondsWord = "सेकंद",
            playingStatus = "सराव सुरू आहे...",
            pausedStatus = "सराव थांबवला आहे",
            completionTitle = "खूप छान! आजची साधना पूर्ण झाली.",
            completionSubtitle = "तुमचा आरोग्य प्रवास असाच अखंड सुरू राहो. राम राम!",
            backHomeBtn = "मुख्य पानावर जा",
            repeatRoutineBtn = "पुन्हा सराव करा",
            todayMinutesLabel = "आजची मिनिटे",
            voiceAiReady = "ऑफलाईन आवाज तयार",
            voiceAiPreparing = "आवाज तयार होत आहे...",
            voiceAiSpeaking = "ऑफलाईन आवाज सुरू",
            voiceAiFallback = "स्थानिक ऑफलाईन आवाज",
            reminderNotifTitle = "योगसंजीवनी रिमाइंडर",
            reminderSavedMsg = "दररोजचे रिमाइंडर सेट झाले!",
            reminderDisabledMsg = "रिमाइंडर बंद केले."
        )

        val Hindi = UiStrings(
            appName = "योगसंजीवनी",
            tagline = "प्रतिदिन २० मिनट स्वस्थ जीवन के लिए",
            developedBy = "Developed by Awasthi Pradeep",
            devInfoTitle = "डेवलपर जानकारी",
            devRole = "App Creator & Developer",
            devMission = "दैनिक स्वास्थ्य और तनावमुक्त जीवन के लिए बनाया गया १००% ऑफलाइन योगा ऐप।",
            devDisclaimer = "नोट: गंभीर बीमारी, सर्जरी या उच्च रक्तचाप होने पर योगाभ्यास शुरू करने से पहले डॉक्टर की सलाह अवश्य लें।",
            contactWhatsapp = "व्हाट्सएप • 9260609003",
            contactEmail = "ई-मेल • awasthip9003@gmail.com",
            contactInstagram = "इंस्टाग्राम • @awasthip1567",
            closeBtn = "बंद करें",
            profileTitle = "आपकी प्रोफाइल",
            profileSubtitle = "भाषा, आवाज़ और दैनिक रिमाइंडर चुनें",
            uploadPhoto = "फोटो चुनें",
            removePhoto = "फोटो हटाएं",
            nameLabel = "आपका नाम",
            namePlaceholder = "उदा. राजेश / सुनीता",
            selectLanguage = "भाषा चुनें (Language)",
            selectVoice = "आवाज़ चुनें (Voice)",
            voiceFemale = "महिला आवाज़",
            voiceFemaleDesc = "शांत व मधुर आवाज़",
            voiceMale = "पुरुष आवाज़",
            voiceMaleDesc = "गंभीर व स्पष्ट आवाज़",
            reminderTitle = "दैनिक योग रिमाइंडर",
            reminderTimeLabel = "रिमाइंडर का समय",
            reminderTestBtn = "रिमाइंडर जांचें",
            saveContinueBtn = "सहेजें और शुरू करें",
            streakLabel = "नियमितता",
            streakDaysLabel = "लगातार दिन",
            totalSessionsLabel = "कुल अभ्यास",
            totalMinutesLabel = "कुल मिनट",
            completedTodayBadge = "आज का अभ्यास पूर्ण ✓",
            startDailyCta = "आज का २० मिनट का अभ्यास शुरू करें",
            startRoutineCta = "यह अभ्यास शुरू करें",
            dailyBadge = "मुख्य दैनिक अभ्यास • ६ आसन • २० मिनट",
            dailyTitle = "आज का २० मिनट का संपूर्ण योग",
            subhashitTitle = "आज का स्वास्थ्य सुविचार",
            routinesHeader = "आपकी आवश्यकता अनुसार योग विभाग",
            routinesSubheader = "नीचे दिए गए विकल्पों में से अपनी सुविधानुसार चुनें:",
            previewStepsTitle = "चुने गए अभ्यास के चरण",
            medicalNote = "नोट: गंभीर बीमारी, सर्जरी या उच्च रक्तचाप में डॉक्टर की सलाह से ही योग करें।",
            stepWord = "चरण",
            minutesWord = "मिनट",
            pauseBtn = "रुकें",
            playBtn = "शुरू करें",
            nextBtn = "अगला",
            prevBtn = "पिछला",
            finishBtn = "पूर्ण",
            replayVoiceBtn = "आवाज़ फिर सुनें",
            musicBtn = "ध्यान संगीत",
            uploadGifBtn = "GIF बदलें",
            resetGifBtn = "मूल GIF",
            playlistTitle = "६ योगासनों की सूची (२० मिनट)",
            breatheIn = "सांस अंदर लें ⬆️",
            breatheHold = "रोकें ⏸",
            breatheOut = "सांस बाहर छोड़ें ⬇️",
            secondsWord = "सेकंड",
            playingStatus = "अभ्यास जारी है...",
            pausedStatus = "अभ्यास रुका हुआ है",
            completionTitle = "बहुत बढ़िया! आज की साधना पूर्ण हुई।",
            completionSubtitle = "आपकी स्वास्थ्य यात्रा यूँ ही निरंतर चलती रहे। नमस्कार!",
            backHomeBtn = "मुख्य पृष्ठ पर जाएं",
            repeatRoutineBtn = "फिर से अभ्यास करें",
            todayMinutesLabel = "आज के मिनट",
            voiceAiReady = "ऑफ़लाइन आवाज़ तैयार",
            voiceAiPreparing = "आवाज़ तैयार हो रही है...",
            voiceAiSpeaking = "ऑफ़लाइन आवाज़ चालू",
            voiceAiFallback = "स्थानीय ऑफ़लाइन आवाज़",
            reminderNotifTitle = "योगसंजीवनी रिमाइंडर",
            reminderSavedMsg = "दैनिक रिमाइंडर सेट हो गया!",
            reminderDisabledMsg = "रिमाइंडर बंद किया गया।"
        )

        val English = UiStrings(
            appName = "YogSanjeevani",
            tagline = "20 Minutes Daily for a Healthy Life",
            developedBy = "Developed by Awasthi Pradeep",
            devInfoTitle = "Developer Info",
            devRole = "App Creator & Developer",
            devMission = "A calm, 100% offline-friendly daily yoga companion built for holistic health and stress-free living.",
            devDisclaimer = "Note: Please consult a doctor before starting yoga if you have pre-existing medical conditions, recent surgery, or high blood pressure.",
            contactWhatsapp = "WhatsApp • 9260609003",
            contactEmail = "Email • awasthip9003@gmail.com",
            contactInstagram = "Instagram • @awasthip1567",
            closeBtn = "Close",
            profileTitle = "Your Profile",
            profileSubtitle = "Choose language, voice & daily reminder",
            uploadPhoto = "Upload Photo",
            removePhoto = "Remove Photo",
            nameLabel = "Your Name",
            namePlaceholder = "e.g., Rajesh / Sunita",
            selectLanguage = "Select Language",
            selectVoice = "Select Voice",
            voiceFemale = "Female Voice",
            voiceFemaleDesc = "Calm & soothing tone",
            voiceMale = "Male Voice",
            voiceMaleDesc = "Clear & grounding tone",
            reminderTitle = "Daily Yoga Reminder",
            reminderTimeLabel = "Reminder Time",
            reminderTestBtn = "Test Reminder",
            saveContinueBtn = "Save & Continue",
            streakLabel = "Consistency",
            streakDaysLabel = "Streak Days",
            totalSessionsLabel = "Total Sessions",
            totalMinutesLabel = "Total Minutes",
            completedTodayBadge = "Completed Today ✓",
            startDailyCta = "Start 20-Minute Daily Yoga",
            startRoutineCta = "Start This Routine",
            dailyBadge = "Main Daily Routine • 6 Asanas • 20 Min",
            dailyTitle = "20-Minute Complete Daily Yoga",
            subhashitTitle = "Daily Wellness Thought",
            routinesHeader = "Quick Routines for Your Needs",
            routinesSubheader = "Choose any routine below that suits you best:",
            previewStepsTitle = "Routine Steps",
            medicalNote = "Note: Consult your physician before practicing if you have any medical conditions.",
            stepWord = "Step",
            minutesWord = "min",
            pauseBtn = "Pause",
            playBtn = "Play",
            nextBtn = "Next",
            prevBtn = "Prev",
            finishBtn = "Done",
            replayVoiceBtn = "Replay Voice",
            musicBtn = "Music",
            uploadGifBtn = "Change GIF",
            resetGifBtn = "Default GIF",
            playlistTitle = "6 Daily Asanas Playlist (20 Min)",
            breatheIn = "Inhale ⬆️",
            breatheHold = "Hold ⏸",
            breatheOut = "Exhale ⬇️",
            secondsWord = "sec",
            playingStatus = "Practice in progress...",
            pausedStatus = "Practice paused",
            completionTitle = "Wonderful! Today's session is complete.",
            completionSubtitle = "May your wellness journey continue strong every day. Namaste!",
            backHomeBtn = "Back to Home",
            repeatRoutineBtn = "Practice Again",
            todayMinutesLabel = "Today's Min",
            voiceAiReady = "Offline Voice Ready",
            voiceAiPreparing = "Preparing voice...",
            voiceAiSpeaking = "Offline voice active",
            voiceAiFallback = "Local offline voice",
            reminderNotifTitle = "YogSanjeevani Reminder",
            reminderSavedMsg = "Daily reminder scheduled!",
            reminderDisabledMsg = "Reminder turned off."
        )

        fun forLanguage(language: AppLanguage): UiStrings = when (language) {
            AppLanguage.MARATHI -> Marathi
            AppLanguage.HINDI -> Hindi
            AppLanguage.ENGLISH -> English
        }
    }
}
