package com.example.data

object YogaRoutinesRepository {

    val subhashits: List<MarathiSubhashit> = listOf(
        MarathiSubhashit(
            text = "पहाटेचा वारा आणि योगाचा सहारा, राहील आजारपण नेहमीच दूर सारा.",
            meaning = "सकाळची शुद्ध हवा आणि नियमित योग तुम्हाला दीर्घायुष्य व आरोग्य देतो.",
            localizedText = LocalizedText(
                mr = "पहाटेचा वारा आणि योगाचा सहारा, राहील आजारपण नेहमीच दूर सारा.",
                hi = "सुबह की ताज़ी हवा और योग का सहारा, रखे बीमारी हमेशा से दूर सारा।",
                en = "Morning breeze and daily yoga keep illness away and fill the day with energy."
            ),
            localizedMeaning = LocalizedText(
                mr = "सकाळची शुद्ध हवा आणि नियमित योग तुम्हाला दीर्घायुष्य व आरोग्य देतो.",
                hi = "सुबह की शुद्ध हवा और नियमित योग दीर्घायु व उत्तम स्वास्थ्य देते हैं।",
                en = "Fresh dawn air combined with mindful movement builds lasting immunity."
            )
        ),
        MarathiSubhashit(
            text = "शरीरमाद्यं खलु धर्मसाधनम्। आरोग्य हीच खरी संपत्ती आहे.",
            meaning = "जीवनातील सर्व कर्तव्ये आनंदाने पार पाडण्यासाठी निरोगी शरीर सर्वात महत्त्वाचे आहे.",
            localizedText = LocalizedText(
                mr = "शरीरमाद्यं खलु धर्मसाधनम्। आरोग्य हीच खरी संपत्ती आहे.",
                hi = "शरीरमाद्यं खलु धर्मसाधनम्। अच्छा स्वास्थ्य ही सबसे बड़ी संपत्ति है।",
                en = "A healthy body is the foundation of every joy and duty in life."
            ),
            localizedMeaning = LocalizedText(
                mr = "जीवनातील सर्व कर्तव्ये आनंदाने पार पाडण्यासाठी निरोगी शरीर सर्वात महत्त्वाचे आहे.",
                hi = "जीवन के सभी कार्य प्रसन्नता से करने के लिए स्वस्थ शरीर अत्यंत आवश्यक है।",
                en = "Caring for your body each morning empowers everything you love."
            )
        ),
        MarathiSubhashit(
            text = "थोडा वेळ स्वतःसाठी, दररोज २० मिनिटे योगासाठी.",
            meaning = "कामाच्या धावपळीतही रोज थोडा सराव केल्यास दिवसभर उत्साह टिकून राहतो.",
            localizedText = LocalizedText(
                mr = "थोडा वेळ स्वतःसाठी, दररोज २० मिनिटे योगासाठी.",
                hi = "थोड़ा समय अपने लिए, रोज़ाना २० मिनट योग के लिए।",
                en = "A little time for yourself — 20 mindful minutes of yoga every day."
            ),
            localizedMeaning = LocalizedText(
                mr = "कामाच्या धावपळीतही रोज थोडा सराव केल्यास दिवसभर उत्साह टिकून राहतो.",
                hi = "काम की व्यस्तता में भी रोज़ थोड़ा अभ्यास पूरे दिन ऊर्जा बनाए रखता है।",
                en = "Even on busy days, gentle consistency brings calm and lasting stamina."
            )
        ),
        MarathiSubhashit(
            text = "नियमित प्राणायाम म्हणजे शांत मन आणि प्रसन्न सकाळ.",
            meaning = "दीर्घ श्वासोच्छ्वासाने ताण कमी होतो आणि मनाला नवी ऊर्जा मिळते.",
            localizedText = LocalizedText(
                mr = "नियमित प्राणायाम म्हणजे शांत मन आणि प्रसन्न सकाळ.",
                hi = "नियमित प्राणायाम मतलब शांत मन और प्रसन्न सुबह।",
                en = "Daily pranayama brings a quiet mind and a brighter morning."
            ),
            localizedMeaning = LocalizedText(
                mr = "दीर्घ श्वासोच्छ्वासाने ताण कमी होतो आणि मनाला नवी ऊर्जा मिळते.",
                hi = "गहरी सांस लेने से तनाव कम होता है और मन में नई ऊर्जा आती है।",
                en = "Slow rhythmic breathing eases stress and renews focus naturally."
            )
        )
    )

    val allRoutines: List<YogaRoutine> = listOf(
        // १. दररोजचा संपूर्ण योग — ६ प्रमुख आसने (२० मिनिटे = 1200s)
        YogaRoutine(
            id = "daily_20",
            category = RoutineCategory.DAILY_COMPLETE,
            title = "दररोजचा संपूर्ण योग (२० मिनिटे)",
            shortTitle = "संपूर्ण योग",
            audienceTag = "संपूर्ण कुटुंबासाठी • ६ आसने",
            description = "ताडासन, भुजंगासन, वज्रासन, मंडूकासन, अनुलोम-विलोम प्राणायाम आणि शवासनाचा परिपूर्ण २० मिनिटांचा सराव.",
            totalDurationSeconds = 1200,
            isPrimaryDaily = true,
            localizedTitle = LocalizedText(
                mr = "दररोजचा संपूर्ण योग (२० मिनिटे)",
                hi = "दैनिक संपूर्ण योग (२० मिनट)",
                en = "Complete Daily Yoga (20 Min)"
            ),
            localizedShortTitle = LocalizedText(
                mr = "६ योगासने",
                hi = "६ योगासन",
                en = "6 Daily Asanas"
            ),
            localizedAudience = LocalizedText(
                mr = "संपूर्ण कुटुंबासाठी • ६ आसने",
                hi = "पूरे परिवार के लिए • ६ आसन",
                en = "For the whole family • 6 asanas"
            ),
            localizedDescription = LocalizedText(
                mr = "ताडासन, भुजंगासन, वज्रासन, मंडूकासन, अनुलोम-विलोम प्राणायाम आणि शवासनाचा परिपूर्ण २० मिनिटांचा सराव.",
                hi = "ताड़ासन, भुजंगासन, वज्रासन, मंडूकासन, अनुलोम-विलोम प्राणायाम और शवासन का पूर्ण २० मिनट का अभ्यास।",
                en = "A balanced 20-minute flow of Tadasana, Bhujangasana, Vajrasana, Mandukasana, Anulom-Vilom, and Shavasana."
            ),
            steps = listOf(
                YogaStep(
                    id = "asana_1_tadasana",
                    stepNumber = 1,
                    title = "ताडासन",
                    subtitle = "संपूर्ण शरीराचा ताण व समतोल",
                    durationSeconds = 180,
                    voiceInstruction = "सुप्रभात! पहिले आसन आहे ताडासन. दोन्ही पाय एकत्र ठेवून सरळ उभे राहा. दीर्घ श्वास आत घेत दोन्ही हात वर न्या आणि टाचा वर उचलून संपूर्ण शरीर वरच्या दिशेने ताणा. हळुवार श्वास सोडत खाली या.",
                    tips = listOf(
                        "दोन्ही पाय एकत्र आणि दृष्टी समोर एका बिंदूवर स्थिर ठेवा.",
                        "श्वास आत घेत हात वर न्या व सावकाश टाचा उचला."
                    ),
                    animationType = YogaAnimationType.TADASANA,
                    localizedTitle = LocalizedText("ताडासन", "ताड़ासन", "Tadasana"),
                    localizedSubtitle = LocalizedText(
                        mr = "संपूर्ण शरीराचा ताण व समतोल",
                        hi = "पूरे शरीर का खिंचाव व संतुलन",
                        en = "Mountain Pose • Full-body stretch & posture"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "सुप्रभात! पहिले आसन आहे ताडासन. दोन्ही पाय एकत्र ठेवून सरळ उभे राहा. दीर्घ श्वास आत घेत दोन्ही हात वर न्या आणि टाचा वर उचलून संपूर्ण शरीर वरच्या दिशेने ताणा. हळुवार श्वास सोडत खाली या.",
                        hi = "सुप्रभात! पहला आसन है ताड़ासन। दोनों पैरों को मिलाकर सीधे खड़े हो जाएं। गहरी सांस अंदर लेते हुए दोनों हाथ ऊपर उठाएं और एड़ियों को ऊपर उठाकर पूरे शरीर को ऊपर की ओर खींचें। धीरे-धीरे सांस छोड़ते हुए नीचे आएं।",
                        en = "Good morning! Our first pose is Tadasana. Stand straight with feet together. Inhale deeply, raise both arms overhead, lift your heels, and stretch upward. Exhale slowly and return."
                    )
                ),
                YogaStep(
                    id = "asana_2_bhujangasana",
                    stepNumber = 2,
                    title = "भुजंगासन",
                    subtitle = "पाठदुखी कमी करून मणक्याची लवचिकता",
                    durationSeconds = 180,
                    voiceInstruction = "आता पोटावर झोपून भुजंगासन करूया. दोन्ही तळवे खांद्यांच्या बाजूला जमिनीवर ठेवा. श्वास आत घेत नाभीपर्यंतचा भाग हळुवार वर उचला आणि समोर किंवा वर पाहा.",
                    tips = listOf(
                        "कोपर शरीराच्या जवळ व खांदे सैल ठेवा.",
                        "मानेवर अनावश्यक ताण येऊ देऊ नका."
                    ),
                    animationType = YogaAnimationType.ASANA_FLOW,
                    localizedTitle = LocalizedText("भुजंगासन", "भुजंगासन", "Bhujangasana"),
                    localizedSubtitle = LocalizedText(
                        mr = "पाठदुखी कमी करून मणक्याची लवचिकता",
                        hi = "कमर दर्द में राहत व रीढ़ की लचक",
                        en = "Cobra Pose • Spine strength & flexibility"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "आता पोटावर झोपून भुजंगासन करूया. दोन्ही तळवे खांद्यांच्या बाजूला जमिनीवर ठेवा. श्वास आत घेत नाभीपर्यंतचा भाग हळुवार वर उचला आणि समोर किंवा वर पाहा.",
                        hi = "अब पेट के बल लेटकर भुजंगासन करें। दोनों हथेलियों को कंधों के पास जमीन पर रखें। सांस अंदर लेते हुए नाभि तक के हिस्से को धीरे-धीरे ऊपर उठाएं और सामने या ऊपर देखें।",
                        en = "Now lie on your stomach for Bhujangasana. Place palms under your shoulders. Inhale, gently lift your chest up to your navel, and look slightly upward."
                    )
                ),
                YogaStep(
                    id = "asana_3_vajrasana",
                    stepNumber = 3,
                    title = "वज्रासन",
                    subtitle = "पचन सुधारणा व शांत बैठक",
                    durationSeconds = 180,
                    voiceInstruction = "आता दोन्ही गुडघे वाकवून टाचांवर सरळ बसा. पाठीचा कणा आणि मान ताठ ठेवा. दोन्ही हात मांड्यांवर ठेवून शांतपणे दीर्घ श्वास घ्या आणि सोडा.",
                    tips = listOf(
                        "गुडघ्याखाली मऊ चटई किंवा घडी केलेली चादर ठेवा.",
                        "जेवणानंतरही हे आसन सहज करता येते."
                    ),
                    animationType = YogaAnimationType.VAJRASANA,
                    localizedTitle = LocalizedText("वज्रासन", "वज्रासन", "Vajrasana"),
                    localizedSubtitle = LocalizedText(
                        mr = "पचन सुधारणा व शांत बैठक",
                        hi = "पाचन सुधार व शांत बैठक",
                        en = "Thunderbolt Pose • Calm posture & digestion"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "आता दोन्ही गुडघे वाकवून टाचांवर सरळ बसा. पाठीचा कणा आणि मान ताठ ठेवा. दोन्ही हात मांड्यांवर ठेवून शांतपणे दीर्घ श्वास घ्या आणि सोडा.",
                        hi = "अब दोनों घुटनों को मोड़कर एड़ियों पर सीधे बैठ जाएं। रीढ़ की हड्डी और गर्दन सीधी रखें। दोनों हाथों को जांघों पर रखकर शांत मन से गहरी सांस लें और छोड़ें।",
                        en = "Now bend your knees and sit upright on your heels in Vajrasana. Keep your spine straight, rest hands on thighs, and take slow, deep breaths."
                    )
                ),
                YogaStep(
                    id = "asana_4_mandukasana",
                    stepNumber = 4,
                    title = "मंडूकासन",
                    subtitle = "पोटाचे आरोग्य व मधुमेह नियंत्रण",
                    durationSeconds = 180,
                    voiceInstruction = "वज्रासनात बसून दोन्ही हातांच्या मुठी वळा आणि नाभीच्या दोन्ही बाजूंना ठेवा. दीर्घ श्वास घ्या आणि श्वास बाहेर सोडत पोट आत दाबून पुढे वाका.",
                    tips = listOf(
                        "उच्च रक्तदाब असल्यास डोकं जास्त खाली नेऊ नका.",
                        "पुढे वाकल्यावर समोर पाहत सामान्य श्वास घ्या."
                    ),
                    animationType = YogaAnimationType.MANDUKASANA,
                    localizedTitle = LocalizedText("मंडूकासन", "मंडूकासन", "Mandukasana"),
                    localizedSubtitle = LocalizedText(
                        mr = "पोटाचे आरोग्य व मधुमेह नियंत्रण",
                        hi = "पेट का स्वास्थ्य व मधुमेह नियंत्रण",
                        en = "Frog Pose • Digestion & glucose balance"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "वज्रासनात बसून दोन्ही हातांच्या मुठी वळा आणि नाभीच्या दोन्ही बाजूंना ठेवा. दीर्घ श्वास घ्या आणि श्वास बाहेर सोडत पोट आत दाबून पुढे वाका.",
                        hi = "वज्रासन में बैठकर दोनों हाथों की मुट्ठियां बंद करें और नाभि के दोनों ओर रखें। गहरी सांस लें और सांस बाहर छोड़ते हुए पेट को अंदर दबाकर आगे की ओर झुकें।",
                        en = "Sitting in Vajrasana, make fists with both hands and place them beside your navel. Inhale deeply, then exhale as you press your abdomen inward and bend forward."
                    )
                ),
                YogaStep(
                    id = "asana_5_anulom_vilom",
                    stepNumber = 5,
                    title = "अनुलोम-विलोम प्राणायाम",
                    subtitle = "मानसिक शांतता व श्वास संतुलन",
                    durationSeconds = 300,
                    voiceInstruction = "आता सुखासनात शांत बसा. उजव्या हाताच्या अंगठ्याने उजवी नाकपुडी बंद करा आणि डाव्या नाकपुडीने हळुवार दीर्घ श्वास आत घ्या. आता डावी नाकपुडी बंद करून उजव्या नाकपुडीने श्वास बाहेर सोडा.",
                    tips = listOf(
                        "श्वास घेताना आणि सोडताना कोणताही आवाज करू नका.",
                        "४ सेकंद आत घ्या, २ सेकंद थांबा, ४ सेकंद बाहेर सोडा."
                    ),
                    animationType = YogaAnimationType.PRANAYAMA,
                    hasBreathingGuide = true,
                    localizedTitle = LocalizedText("अनुलोम-विलोम प्राणायाम", "अनुलोम-विलोम प्राणायाम", "Anulom-Vilom"),
                    localizedSubtitle = LocalizedText(
                        mr = "मानसिक शांतता व श्वास संतुलन",
                        hi = "मानसिक शांति व श्वास संतुलन",
                        en = "Alternate Nostril Breathing • Calm & clarity"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "आता सुखासनात शांत बसा. उजव्या हाताच्या अंगठ्याने उजवी नाकपुडी बंद करा आणि डाव्या नाकपुडीने हळुवार दीर्घ श्वास आत घ्या. आता डावी नाकपुडी बंद करून उजव्या नाकपुडीने श्वास बाहेर सोडा.",
                        hi = "अब सुखासन में शांत बैठें। दाएं हाथ के अंगूठे से दाईं नासिका बंद करें और बाईं नासिका से धीरे-धीरे गहरी सांस लें। अब बाईं नासिका बंद करके दाईं नासिका से सांस बाहर छोड़ें।",
                        en = "Sit comfortably in Sukhasana. Close your right nostril with your right thumb and inhale slowly through your left nostril. Close your left nostril and exhale gently through your right nostril."
                    )
                ),
                YogaStep(
                    id = "asana_6_shavasana",
                    stepNumber = 6,
                    title = "शवासन",
                    subtitle = "संपूर्ण विश्रांती व ताणमुक्ती",
                    durationSeconds = 180,
                    voiceInstruction = "आता पाठीवर पूर्णपणे सैल पडून शवासनात विश्रांती घ्या. संपूर्ण शरीर शांत सोडा. दीर्घ श्वास घेत हळुवार डोळे उघडा. धन्यवाद!",
                    tips = listOf(
                        "पाय व हात थोडे मोकळे आणि तळहात वरच्या दिशेने ठेवा.",
                        "संपल्यावर उजव्या कुशीवर वळून सावकाश बसा."
                    ),
                    animationType = YogaAnimationType.SHAVASANA,
                    localizedTitle = LocalizedText("शवासन", "शवासन", "Shavasana"),
                    localizedSubtitle = LocalizedText(
                        mr = "संपूर्ण विश्रांती व ताणमुक्ती",
                        hi = "संपूर्ण विश्राम व तनाव मुक्ति",
                        en = "Corpse Pose • Deep relaxation & rest"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "आता पाठीवर पूर्णपणे सैल पडून शवासनात विश्रांती घ्या. संपूर्ण शरीर शांत सोडा. दीर्घ श्वास घेत हळुवार डोळे उघडा. धन्यवाद!",
                        hi = "अब पीठ के बल पूरी तरह ढीला छोड़कर शवासन में विश्राम करें। पूरे शरीर को शांत छोड़ दें। गहरी सांस लेते हुए धीरे-धीरे आंखें खोलें। धन्यवाद!",
                        en = "Lie flat on your back in Shavasana and relax completely. Let go of all tension. Take a deep breath and gently open your eyes. Thank you!"
                    )
                )
            )
        ),

        // २. पाठ व कंबरदुखीसाठी (१० मिनिटे)
        YogaRoutine(
            id = "back_pain_10",
            category = RoutineCategory.BACK_PAIN,
            title = "पाठ व कंबरदुखीसाठी (१० मिनिटे)",
            shortTitle = "पाठ व कंबरदुखी",
            audienceTag = "ऑफिस कर्मचारी, शेतकरी व गृहिणी",
            description = "दिवसभराच्या कामामुळे होणारी मान, खांदे आणि कंबरदुखी कमी करण्यासाठी खास सौम्य सराव.",
            totalDurationSeconds = 600,
            localizedTitle = LocalizedText(
                mr = "पाठ व कंबरदुखीसाठी (१० मिनिटे)",
                hi = "पीठ व कमर दर्द के लिए (१० मिनट)",
                en = "Back & Lower Back Relief (10 Min)"
            ),
            localizedShortTitle = LocalizedText("पाठदुखी", "कमर दर्द", "Back Relief"),
            localizedAudience = LocalizedText(
                mr = "ऑफिस कर्मचारी, शेतकरी व गृहिणी",
                hi = "ऑफिस कर्मी, किसान व गृहिणी",
                en = "Desk workers, farmers & homemakers"
            ),
            localizedDescription = LocalizedText(
                mr = "दिवसभराच्या कामामुळे होणारी मान, खांदे आणि कंबरदुखी कमी करण्यासाठी खास सौम्य सराव.",
                hi = "दिनभर के काम से होने वाले गर्दन, कंधे और कमर दर्द के लिए सौम्य अभ्यास।",
                en = "Gentle stretches designed to release neck, shoulder, and lower back tension."
            ),
            steps = listOf(
                YogaStep(
                    id = "back_step_1",
                    stepNumber = 1,
                    title = "खांदे व मणक्याची चालना",
                    subtitle = "हळुवार स्ट्रेचिंग व ताडासन",
                    durationSeconds = 180,
                    voiceInstruction = "नमस्कार! पाठ आणि कंबरेचा ताण हलका करूया. शांत उभे राहून खांदे गोल फिरवा आणि दीर्घ श्वास घेत हात वर ताणा.",
                    tips = listOf("झटके देऊ नका, संथ गतीने हालचाल करा."),
                    animationType = YogaAnimationType.TADASANA,
                    localizedTitle = LocalizedText("खांदे व मणक्याची चालना", "कंधे व रीढ़ की चालना", "Gentle Spine Stretch"),
                    localizedSubtitle = LocalizedText("हळुवार स्ट्रेचिंग व ताडासन", "हल्की स्ट्रेचिंग व ताड़ासन", "Soft stretch & Tadasana"),
                    localizedVoice = LocalizedText(
                        mr = "नमस्कार! पाठ आणि कंबरेचा ताण हलका करूया. शांत उभे राहून खांदे गोल फिरवा आणि दीर्घ श्वास घेत हात वर ताणा.",
                        hi = "नमस्कार! पीठ और कमर का तनाव हल्का करते हैं। शांत खड़े होकर कंधे गोल घुमाएं और गहरी सांस लेते हुए हाथ ऊपर खींचें।",
                        en = "Let us gently release back tension. Stand softly, roll your shoulders, and inhale as you stretch your arms upward."
                    )
                ),
                YogaStep(
                    id = "back_step_2",
                    stepNumber = 2,
                    title = "भुजंगासन",
                    subtitle = "कंबर व खालच्या पाठीसाठी बळकटी",
                    durationSeconds = 240,
                    voiceInstruction = "आता पोटावर झोपा. दोन्ही हात खांद्याजवळ ठेवून सावकाश छाती वर उचला आणि पाठीचा ताण अनुभवा.",
                    tips = listOf("वेदना जाणवल्यास लगेच थांबा."),
                    animationType = YogaAnimationType.ASANA_FLOW,
                    localizedTitle = LocalizedText("भुजंगासन", "भुजंगासन", "Bhujangasana"),
                    localizedSubtitle = LocalizedText("कंबर व खालच्या पाठीसाठी बळकटी", "कमर व निचली पीठ के लिए मजबूती", "Strengthen lower back"),
                    localizedVoice = LocalizedText(
                        mr = "आता पोटावर झोपा. दोन्ही हात खांद्याजवळ ठेवून सावकाश छाती वर उचला आणि पाठीचा ताण अनुभवा.",
                        hi = "अब पेट के बल लेटें। दोनों हाथ कंधों के पास रखकर धीरे-धीरे छाती ऊपर उठाएं और पीठ को आराम दें।",
                        en = "Lie on your stomach, place your palms beside your shoulders, and gently lift your chest."
                    )
                ),
                YogaStep(
                    id = "back_step_3",
                    stepNumber = 3,
                    title = "शवासन विश्रांती",
                    subtitle = "पाठीच्या स्नायूंसाठी आराम",
                    durationSeconds = 180,
                    voiceInstruction = "आता पाठीवर आरामात पडा आणि श्वासावर लक्ष केंद्रित करा. तुमची पाठ पूर्णपणे हलकी झाली आहे.",
                    tips = listOf("गुडघ्याखाली उशी ठेवल्यास अधिक आराम मिळतो."),
                    animationType = YogaAnimationType.SHAVASANA,
                    localizedTitle = LocalizedText("शवासन विश्रांती", "शवासन विश्राम", "Shavasana Rest"),
                    localizedSubtitle = LocalizedText("पाठीच्या स्नायूंसाठी आराम", "पीठ की मांसपेशियों को आराम", "Relax spinal muscles"),
                    localizedVoice = LocalizedText(
                        mr = "आता पाठीवर आरामात पडा आणि श्वासावर लक्ष केंद्रित करा. तुमची पाठ पूर्णपणे हलकी झाली आहे.",
                        hi = "अब पीठ के बल आराम से लेटें और सांस पर ध्यान दें। आपकी पीठ पूरी तरह हल्की हो गई है।",
                        en = "Lie comfortably on your back and focus on slow breathing. Feel your back relax completely."
                    )
                )
            )
        ),

        // ३. ज्येष्ठ नागरिकांसाठी खुर्चीवरील योग (१० मिनिटे)
        YogaRoutine(
            id = "senior_chair_10",
            category = RoutineCategory.SENIOR_CHAIR,
            title = "ज्येष्ठ नागरिकांसाठी खुर्चीवरील योग (१० मिनिटे)",
            shortTitle = "खुर्चीवरील योग",
            audienceTag = "आजोबा-आजी व ज्येष्ठ नागरिकांसाठी",
            description = "खाली बसण्याची अडचण असलेल्यांसाठी खुर्चीवर सुरक्षित, हलका आणि प्रसन्न योग सराव.",
            totalDurationSeconds = 600,
            localizedTitle = LocalizedText(
                mr = "ज्येष्ठ नागरिकांसाठी खुर्चीवरील योग (१० मिनिटे)",
                hi = "वरिष्ठ नागरिकों के लिए कुर्सी योग (१० मिनट)",
                en = "Gentle Chair Yoga for Seniors (10 Min)"
            ),
            localizedShortTitle = LocalizedText("खुर्ची योग", "कुर्सी योग", "Chair Yoga"),
            localizedAudience = LocalizedText(
                mr = "आजोबा-आजी व ज्येष्ठ नागरिकांसाठी",
                hi = "दादा-दादी व वरिष्ठ नागरिकों के लिए",
                en = "Safe seated practice for elders"
            ),
            localizedDescription = LocalizedText(
                mr = "खाली बसण्याची अडचण असलेल्यांसाठी खुर्चीवर सुरक्षित, हलका आणि प्रसन्न योग सराव.",
                hi = "नीचे बैठने में कठिनाई वाले लोगों के लिए कुर्सी पर सुरक्षित व हल्का योगाभ्यास।",
                en = "A safe, gentle seated yoga routine performed comfortably on a sturdy chair."
            ),
            steps = listOf(
                YogaStep(
                    id = "chair_step_1",
                    stepNumber = 1,
                    title = "मान व खांदे हलका व्यायाम",
                    subtitle = "खुर्चीवर बसून सुरक्षित चालना",
                    durationSeconds = 210,
                    voiceInstruction = "राम राम! मजबूत खुर्चीवर आरामात बसा आणि दोन्ही पाय जमिनीवर टेकवा. श्वास घेत हात हलके वर उचला आणि सावकाश खाली आणा.",
                    tips = listOf("चाके नसलेली स्थिर खुर्ची वापरा."),
                    animationType = YogaAnimationType.CHAIR_YOGA,
                    localizedTitle = LocalizedText("मान व खांदे हलका व्यायाम", "गर्दन व कंधे का हल्का व्यायाम", "Seated Mobility"),
                    localizedSubtitle = LocalizedText("खुर्चीवर बसून सुरक्षित चालना", "कुर्सी पर सुरक्षित अभ्यास", "Safe chair shoulder & neck flow"),
                    localizedVoice = LocalizedText(
                        mr = "राम राम! मजबूत खुर्चीवर आरामात बसा आणि दोन्ही पाय जमिनीवर टेकवा. श्वास घेत हात हलके वर उचला आणि सावकाश खाली आणा.",
                        hi = "नमस्कार! मजबूत कुर्सी पर आराम से बैठें और दोनों पैर जमीन पर रखें। सांस लेते हुए हाथ धीरे-धीरे ऊपर उठाएं और नीचे लाएं।",
                        en = "Sit comfortably on a sturdy chair with feet flat on the floor. Inhale, gently raise your arms, and exhale as you lower them."
                    )
                ),
                YogaStep(
                    id = "chair_step_2",
                    stepNumber = 2,
                    title = "शांत अनुलोम-विलोम",
                    subtitle = "मन व फुफ्फुसांच्या आरोग्यासाठी",
                    durationSeconds = 240,
                    voiceInstruction = "आता दोन्ही हात मांडीवर सैल ठेवा, डोळे हलके मिटा आणि शांतपणे अनुलोम-विलोम व दीर्घ श्वास घ्या.",
                    tips = listOf("नाकातून शांतपणे श्वास आत घ्या व बाहेर सोडा."),
                    animationType = YogaAnimationType.PRANAYAMA,
                    hasBreathingGuide = true,
                    localizedTitle = LocalizedText("शांत अनुलोम-विलोम", "शांत अनुलोम-विलोम", "Seated Pranayama"),
                    localizedSubtitle = LocalizedText("मन व फुफ्फुसांच्या आरोग्यासाठी", "मन व फेफड़ों के स्वास्थ्य के लिए", "Gentle breathing for calm"),
                    localizedVoice = LocalizedText(
                        mr = "आता दोन्ही हात मांडीवर सैल ठेवा, डोळे हलके मिटा आणि शांतपणे अनुलोम-विलोम व दीर्घ श्वास घ्या.",
                        hi = "अब दोनों हाथ जांघों पर ढीले रखें, आंखें बंद करें और शांत मन से अनुलोम-विलोम व गहरी सांस लें।",
                        en = "Rest your hands softly, close your eyes, and practice calm alternate-nostril breathing."
                    )
                ),
                YogaStep(
                    id = "chair_step_3",
                    stepNumber = 3,
                    title = "खुर्चीवर विश्रांती व प्रार्थना",
                    subtitle = "मनःशांती व सकारात्मकता",
                    durationSeconds = 150,
                    voiceInstruction = "आता खुर्चीच्या पाठीला आरामात टेकून बसा. स्वतःच्या चांगल्या आरोग्यासाठी आभार माना. सावकाश डोळे उघडा!",
                    tips = listOf("संपल्यावर कोमट पाणी प्या."),
                    animationType = YogaAnimationType.SHAVASANA,
                    localizedTitle = LocalizedText("खुर्चीवर विश्रांती व प्रार्थना", "कुर्सी पर विश्राम व प्रार्थना", "Seated Relaxation"),
                    localizedSubtitle = LocalizedText("मनःशांती व सकारात्मकता", "मन की शांति व सकारात्मकता", "Gratitude & calm rest"),
                    localizedVoice = LocalizedText(
                        mr = "आता खुर्चीच्या पाठीला आरामात टेकून बसा. स्वतःच्या चांगल्या आरोग्यासाठी आभार माना. सावकाश डोळे उघडा!",
                        hi = "अब कुर्सी की पीठ से आराम से टिककर बैठें। अपने अच्छे स्वास्थ्य के लिए धन्यवाद दें। धीरे-धीरे आंखें खोलें!",
                        en = "Lean back comfortably, give thanks for your well-being, and gently open your eyes."
                    )
                )
            )
        ),

        // ४. बाबा रामदेव दैनिक सोपा प्राणायाम पॅकेज (१५ मिनिटे)
        YogaRoutine(
            id = "ramdev_pranayama_15",
            category = RoutineCategory.DIABETES_BP,
            title = "रामदेव बाबा दैनिक प्राणायाम (१५ मिनिटे)",
            shortTitle = "दैनिक प्राणायाम",
            audienceTag = "रोज सकाळी सोपा सराव • ५ प्राणायाम",
            description = "भस्त्रिका, कपालभाती, अनुलोम-विलोम, भ्रामरी व उद्गीथ यांचा घरबसल्या करण्यासारखा सोपा व सुरक्षित दैनिक प्राणायाम सराव.",
            totalDurationSeconds = 900,
            localizedTitle = LocalizedText(
                mr = "रामदेव बाबा दैनिक प्राणायाम (१५ मिनिटे)",
                hi = "बाबा रामदेव दैनिक प्राणायाम (१५ मिनट)",
                en = "Baba Ramdev Daily Pranayama (15 Min)"
            ),
            localizedShortTitle = LocalizedText(
                mr = "रामदेव प्राणायाम",
                hi = "दैनिक प्राणायाम",
                en = "Daily Pranayama"
            ),
            localizedAudience = LocalizedText(
                mr = "रोज सकाळी सोपा सराव • ५ टप्पे",
                hi = "रोज़ सुबह आसान अभ्यास • ५ चरण",
                en = "Easy morning routine • 5 steps"
            ),
            localizedDescription = LocalizedText(
                mr = "भस्त्रिका, कपालभाती, अनुलोम-विलोम, भ्रामरी आणि उद्गीथ यांचा सोपा, शांत व ऊर्जावर्धक दैनिक सराव.",
                hi = "भस्त्रिका, कपालभाति, अनुलोम-विलोम, भ्रामरी और उद्गीथ का सरल, शांत व ऊर्जावान दैनिक अभ्यास।",
                en = "An easy, energizing daily breathwork package covering Bhastrika, Kapalbhati, Anulom-Vilom, Bhramari, and Udgeeth."
            ),
            steps = listOf(
                YogaStep(
                    id = "ramdev_p1_bhastrika",
                    stepNumber = 1,
                    title = "भस्त्रिका प्राणायाम",
                    subtitle = "सकाळची ताजी ऊर्जा व फुफ्फुसांची क्षमता",
                    durationSeconds = 180,
                    voiceInstruction = "सुप्रभात! बाबा रामदेव दैनिक प्राणायामाची सुरुवात भस्त्रिकाने करूया. सुखासनात पाठ ताठ ठेवून बसा. नाकातून संथ पण पूर्ण दीर्घ श्वास छातीत भरा आणि हळुवार बाहेर सोडा. उच्च रक्तदाब किंवा हृदयविकार असल्यास अगदी संथ गतीने करा.",
                    tips = listOf(
                        "पोटाऐवजी छातीत पूर्ण दीर्घ श्वास भरा.",
                        "उच्च बीपी किंवा उन्हाळ्यात सौम्य गतीनेच करा."
                    ),
                    animationType = YogaAnimationType.PRANAYAMA,
                    hasBreathingGuide = true,
                    localizedTitle = LocalizedText("भस्त्रिका प्राणायाम", "भस्त्रिका प्राणायाम", "Bhastrika Pranayama"),
                    localizedSubtitle = LocalizedText(
                        mr = "सकाळची ताजी ऊर्जा व दीर्घ श्वास",
                        hi = "सुबह की ताज़ी ऊर्जा व गहरी सांस",
                        en = "Energizing deep rhythmic breathing"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "सुप्रभात! बाबा रामदेव दैनिक प्राणायामाची सुरुवात भस्त्रिकाने करूया. सुखासनात पाठ ताठ ठेवून बसा. नाकातून संथ पण पूर्ण दीर्घ श्वास छातीत भरा आणि हळुवार बाहेर सोडा. उच्च रक्तदाब असल्यास अगदी संथ गतीने करा.",
                        hi = "सुप्रभात! दैनिक प्राणायाम की शुरुआत भस्त्रिका से करते हैं। सुखासन में रीढ़ सीधी रखें। नाक से धीमी पर पूरी गहरी सांस छाती में भरें और धीरे से बाहर छोड़ें। उच्च बीपी में केवल धीमी गति रखें।",
                        en = "Good morning! Begin with Bhastrika. Sit tall, breathe in deeply into your chest through your nose, and exhale smoothly. Keep a gentle pace if you have high blood pressure."
                    )
                ),
                YogaStep(
                    id = "ramdev_p2_kapalbhati",
                    stepNumber = 2,
                    title = "कपालभाती प्राणायाम",
                    subtitle = "पचन सुधारणा व पोटाचा हलकेपणा",
                    durationSeconds = 240,
                    voiceInstruction = "आता करूया कपालभाती प्राणायाम. पाठ व मान सरळ ठेवा, डोळे हलके मिटा. एका सेकंदाला एक या सौम्य गतीने नाकातून श्वास बाहेर झटक्याने सोडा, पोट नैसर्गिकपणे आत जाईल. श्वास आत घेण्याचा जोर करू नका.",
                    tips = listOf(
                        "रिकाम्या पोटीच करा व खांदे हालवू नका.",
                        "गर्भावस्था, शस्त्रक्रिया किंवा उच्च बीपीमध्ये डॉक्टरांचा सल्ला घ्या."
                    ),
                    animationType = YogaAnimationType.KAPALBHATI,
                    localizedTitle = LocalizedText("कपालभाती प्राणायाम", "कपालभाति प्राणायाम", "Kapalbhati Pranayama"),
                    localizedSubtitle = LocalizedText(
                        mr = "पचन सहाय्य व शरीरात चैतन्य",
                        hi = "पाचन सहयोग व शरीर में स्फूर्ति",
                        en = "Gentle active-exhale vitality breath"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "आता करूया कपालभाती प्राणायाम. पाठ व मान सरळ ठेवा, डोळे हलके मिटा. एका सेकंदाला एक या सौम्य गतीने नाकातून श्वास बाहेर झटक्याने सोडा, पोट नैसर्गिकपणे आत जाईल. श्वास आत घेण्याचा जोर करू नका.",
                        hi = "अब करते हैं कपालभाति प्राणायाम। रीढ़ व गर्दन सीधी रखें। एक सेकंड में एक बार नाक से सौम्य झटके से सांस बाहर छोड़ें, पेट अंदर जाएगा। सांस अंदर लेने का प्रयास न करें।",
                        en = "Now practice Kapalbhati. Sit upright and close your eyes softly. Exhale gently through the nose once per second while letting the abdomen draw inward naturally. Allow each inhale to happen passively."
                    )
                ),
                YogaStep(
                    id = "ramdev_p3_anulom_vilom",
                    stepNumber = 3,
                    title = "अनुलोम-विलोम प्राणायाम",
                    subtitle = "मनाची एकाग्रता व श्वास संतुलन",
                    durationSeconds = 240,
                    voiceInstruction = "आता शांतपणे अनुलोम-विलोम करूया. उजव्या अंगठ्याने उजवी नाकपुडी बंद करून डावीकडून श्वास आत घ्या, क्षणभर थांबा आणि डावी नाकपुडी बंद करून उजवीकडून हळुवार बाहेर सोडा. पुन्हा उजवीकडून घेऊन डावीकडून सोडा.",
                    tips = listOf(
                        "श्वास घेताना व सोडताना आवाज न करता संथ लय ठेवा.",
                        "आवाजाच्या इशाऱ्यासोबत आरामात सराव करा."
                    ),
                    animationType = YogaAnimationType.PRANAYAMA,
                    hasBreathingGuide = true,
                    localizedTitle = LocalizedText("अनुलोम-विलोम प्राणायाम", "अनुलोम-विलोम प्राणायाम", "Anulom-Vilom"),
                    localizedSubtitle = LocalizedText(
                        mr = "मानसिक शांतता व समतोल श्वास",
                        hi = "मानसिक शांति व संतुलित श्वास",
                        en = "Alternate nostril balancing breath"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "आता शांतपणे अनुलोम-विलोम करूया. उजव्या अंगठ्याने उजवी नाकपुडी बंद करून डावीकडून श्वास आत घ्या, क्षणभर थांबा आणि डावी नाकपुडी बंद करून उजवीकडून हळुवार बाहेर सोडा. पुन्हा उजवीकडून घेऊन डावीकडून सोडा.",
                        hi = "अब शांत मन से अनुलोम-विलोम करें। दाएं अंगूठे से दाईं नासिका बंद कर बाईं ओर से सांस लें, पल भर रुकें और बाईं बंद कर दाईं ओर से बाहर छोड़ें। फिर यही क्रम दोहराएं।",
                        en = "Now practice Anulom-Vilom. Close your right nostril and inhale through the left, pause briefly, then close the left and exhale slowly through the right. Continue gently following the sound cues."
                    )
                ),
                YogaStep(
                    id = "ramdev_p4_bhramari",
                    stepNumber = 4,
                    title = "भ्रामरी प्राणायाम",
                    subtitle = "ताणमुक्ती व शांत झोपेसाठी सहाय्य",
                    durationSeconds = 120,
                    voiceInstruction = "आता करूया भ्रामरी प्राणायाम. अंगठ्यांनी कान अलगद बंद करा, तीन बोटे डोळ्यांवर व पहिले बोट कपाळावर ठेवा. दीर्घ श्वास भरून ओठ बंद ठेवत भुंग्यासारखा मऊ 'मऽऽ' गुंजारव करा.",
                    tips = listOf(
                        "डोळ्यांवर जोर देऊ नका, स्पर्श अगदी हलका ठेवा.",
                        "गुंजारव डोक्यात व मनात शांत लहरी निर्माण करतो."
                    ),
                    animationType = YogaAnimationType.BHRAMARI,
                    localizedTitle = LocalizedText("भ्रामरी प्राणायाम", "भ्रामरी प्राणायाम", "Bhramari Pranayama"),
                    localizedSubtitle = LocalizedText(
                        mr = "मनःशांती व डोके हलके होणे",
                        hi = "मन की शांति व तनाव में राहत",
                        en = "Soothing humming-bee calming breath"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "आता करूया भ्रामरी प्राणायाम. अंगठ्यांनी कान अलगद बंद करा, तीन बोटे डोळ्यांवर व पहिले बोट कपाळावर ठेवा. दीर्घ श्वास भरून ओठ बंद ठेवत भुंग्यासारखा मऊ 'मऽऽ' गुंजारव करा.",
                        hi = "अब करते हैं भ्रामरी प्राणायाम। अंगूठों से कान हल्के बंद करें, तीन उंगलियां आंखों पर व तर्जनी माथे पर रखें। गहरी सांस भरकर होंठ बंद रखते हुए कोमल 'मऽऽ' ध्वनि करें।",
                        en = "Now practice Bhramari. Lightly close your ears with your thumbs and place fingers softly on your forehead and eyes. Inhale deeply, then exhale with a gentle humming sound."
                    )
                ),
                YogaStep(
                    id = "ramdev_p5_udgeeth",
                    stepNumber = 5,
                    title = "उद्गीथ प्राणायाम (शांत ध्यान)",
                    subtitle = "सकारात्मक ऊर्जा व संपूर्ण विश्रांती",
                    durationSeconds = 120,
                    voiceInstruction = "शेवटी ध्यानमुद्रेत हात मांड्यांवर ठेवून बसा. दीर्घ श्वास घ्या आणि संथपणे 'ओम्' किंवा शांत दीर्घ उच्छ्वास सोडा. काही क्षण शांत बसून दोन्ही तळवे एकमेकांवर घासून डोळ्यांवर ठेवा. धन्यवाद!",
                    tips = listOf(
                        "अंतर्मुख होऊन स्वतःच्या श्वासाचा आनंद घ्या.",
                        "संपल्यावर चेहऱ्यावर हसू ठेवून सावकाश डोळे उघडा."
                    ),
                    animationType = YogaAnimationType.SHAVASANA,
                    localizedTitle = LocalizedText("उद्गीथ प्राणायाम (ध्यान)", "उद्गीथ प्राणायाम (ध्यान)", "Udgeeth Meditation"),
                    localizedSubtitle = LocalizedText(
                        mr = "मनःशांती व सकारात्मक सकाळ",
                        hi = "गहरी शांति व सकारात्मक शुरुआत",
                        en = "Gentle chanting breath & quiet rest"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "शेवटी ध्यानमुद्रेत हात मांड्यांवर ठेवून बसा. दीर्घ श्वास घ्या आणि संथपणे शांत दीर्घ उच्छ्वास सोडा किंवा ओमचा जप करा. काही क्षण शांत बसून दोन्ही तळवे एकमेकांवर घासून डोळ्यांवर ठेवा. धन्यवाद!",
                        hi = "अंत में ध्यानमुद्रा में शांत बैठें। गहरी सांस लें और धीरे से ॐ का शांत उच्चारण करें। अंत में दोनों हथेलियों को रगड़कर आंखों पर रखें और धीरे से आंखें खोलें। धन्यवाद!",
                        en = "Finish sitting quietly in meditation posture. Inhale deeply and exhale smoothly with a calm chant or soft sigh. Rub your palms gently over your eyes before opening them. Thank you!"
                    )
                )
            )
        ),

        // ५. रामदेव बाबा सोपे सूक्ष्म व्यायाम (१० मिनिटे)
        YogaRoutine(
            id = "ramdev_sukshma_10",
            category = RoutineCategory.DAILY_COMPLETE,
            title = "रामदेव बाबा सूक्ष्म व्यायाम (१० मिनिटे)",
            shortTitle = "सूक्ष्म व्यायाम",
            audienceTag = "लहान-मोठ्यांसाठी रोजचा हलका व्यायाम",
            description = "बोटे, मनगटे, खांदे, मान, गुडघे आणि कंबरेची सकाळची ताठरता घालवण्यासाठी अतिशय सोपे दैनंदिन सूक्ष्म व्यायाम.",
            totalDurationSeconds = 600,
            localizedTitle = LocalizedText(
                mr = "रामदेव बाबा सूक्ष्म व्यायाम (१० मिनिटे)",
                hi = "बाबा रामदेव सूक्ष्म व्यायाम (१० मिनट)",
                en = "Baba Ramdev Sukshma Vyayam (10 Min)"
            ),
            localizedShortTitle = LocalizedText(
                mr = "सूक्ष्म व्यायाम",
                hi = "सूक्ष्म व्यायाम",
                en = "Easy Warm-Up"
            ),
            localizedAudience = LocalizedText(
                mr = "संपूर्ण कुटुंबासाठी सोपा रोजचा सराव",
                hi = "हर उम्र के लिए आसान रोज़ाना अभ्यास",
                en = "Super easy daily joint mobility"
            ),
            localizedDescription = LocalizedText(
                mr = "बोटे, मनगटे, खांदे, मान आणि पायांसाठी अतिशय सोपा व झटपट सकाळचा वॉर्म-अप व्यायाम.",
                hi = "उंगलियों, कलाई, कंधों, गर्दन और पैरों के लिए अत्यंत आसान सुबह का वॉर्म-अप।",
                en = "Simple everyday joint-loosening exercises for fingers, wrists, shoulders, neck, ankles, and waist."
            ),
            steps = listOf(
                YogaStep(
                    id = "sukshma_1_hands",
                    stepNumber = 1,
                    title = "बोटे, मूठ व मनगट व्यायाम",
                    subtitle = "हातांच्या सांध्यांची ताठरता दूर करणे",
                    durationSeconds = 120,
                    voiceInstruction = "सुप्रभात! सूक्ष्म व्यायामात दोन्ही हात समोर सरळ धरा. श्वास घेत बोटे पूर्ण पसरवा व सोडत घट्ट मूठ बंद करा. त्यानंतर दोन्ही मनगटे पाच वेळा सरळ आणि पाच वेळा उलट्या दिशेने गोल फिरवा.",
                    tips = listOf(
                        "कोपर सरळ ठेवून फक्त बोटे आणि मनगटे हलवा.",
                        "मोबाईल व लॅपटॉप वापरणाऱ्यांसाठी अत्यंत उपयुक्त."
                    ),
                    animationType = YogaAnimationType.SUKSHMA_VYAYAM,
                    localizedTitle = LocalizedText("बोटे व मनगट व्यायाम", "उंगली व कलाई व्यायाम", "Fingers & Wrists"),
                    localizedSubtitle = LocalizedText(
                        mr = "हातांच्या सांध्यांसाठी सोपी चालना",
                        hi = "हाथों के जोड़ों के लिए हल्की चालना",
                        en = "Wake up fingers, fists & wrists"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "सुप्रभात! दोन्ही हात समोर सरळ धरा. श्वास घेत बोटे पूर्ण पसरवा व सोडत घट्ट मूठ बंद करा. त्यानंतर दोन्ही मनगटे हळुवार दोन्ही दिशांनी गोल फिरवा.",
                        hi = "सुप्रभात! दोनों हाथ सामने सीधे रखें। सांस लेते हुए उंगलियां फैलाएं और छोड़ते हुए मुट्ठी बंद करें। फिर दोनों कलाइयां धीरे-धीरे गोल घुमाएं।",
                        en = "Extend both arms forward. Inhale to spread your fingers wide and exhale to close soft fists. Then circle both wrists slowly in each direction."
                    )
                ),
                YogaStep(
                    id = "sukshma_2_shoulders_neck",
                    stepNumber = 2,
                    title = "खांदे व मान गोलाकार व्यायाम",
                    subtitle = "मानेचा आणि खांद्याचा ताण मोकळा",
                    durationSeconds = 150,
                    voiceInstruction = "आता दोन्ही हातांची बोटे खांद्यांवर ठेवा आणि कोपर एकत्र आणत खांदे मोठे गोलाकार फिरवा. त्यानंतर आरामात बसून मान हळुवार उजवीकडे आणि डावीकडे झुकवा व समोर पाहा.",
                    tips = listOf(
                        "मानेचे झटके अजिबात देऊ नका.",
                        "चक्कर येत असल्यास डोळे उघडे ठेवूनच करा."
                    ),
                    animationType = YogaAnimationType.CHAIR_YOGA,
                    localizedTitle = LocalizedText("खांदे व मान व्यायाम", "कंधे व गर्दन व्यायाम", "Shoulders & Neck"),
                    localizedSubtitle = LocalizedText(
                        mr = "सकाळची ताठरता घालवून लवचिकता",
                        hi = "अकड़न दूर कर हल्कापन लाएं",
                        en = "Gentle shoulder circles & neck relief"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "दोन्ही हातांची बोटे खांद्यांवर ठेवा आणि कोपर एकत्र आणत खांदे गोलाकार फिरवा. नंतर मान हळुवार उजवीकडे व डावीकडे झुकवून ताण मोकळा करा.",
                        hi = "दोनों हाथों की उंगलियां कंधों पर रखकर कोहनियों से बड़े गोले बनाएं। फिर गर्दन को धीरे से दाएं और बाएं झुकाएं।",
                        en = "Touch your fingertips to your shoulders and draw big gentle circles with your elbows. Then softly tilt your neck side to side."
                    )
                ),
                YogaStep(
                    id = "sukshma_3_legs_ankles",
                    stepNumber = 3,
                    title = "घोटे, पंजे व गुडघे चालना",
                    subtitle = "पायांच्या स्नायूंना हलकेपणा व रक्तप्रवाह",
                    durationSeconds = 150,
                    voiceInstruction = "आता जमिनीवर किंवा खुर्चीवर पाय पुढे सरळ पसरवा. दोन्ही पायांचे पंजे पुढे-मागे झुकवा. त्यानंतर दोन्ही घोटे हळुवार गोल फिरवा आणि गुडघे सौम्यपणे वर-खाली ताणा.",
                    tips = listOf(
                        "पाठीचा कणा शक्य तितका सरळ ठेवा.",
                        "ज्येष्ठ नागरिकांना खुर्चीवर बसूनही हा व्यायाम सहज करता येतो."
                    ),
                    animationType = YogaAnimationType.VAJRASANA,
                    localizedTitle = LocalizedText("घोटे व गुडघे चालना", "टखने व घुटने व्यायाम", "Ankles & Knees"),
                    localizedSubtitle = LocalizedText(
                        mr = "पायांच्या सांध्यांची सहज लवचिकता",
                        hi = "पैरों के जोड़ों की आसान लचक",
                        en = "Easy toe flex & ankle rotations"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "पाय पुढे सरळ पसरवून बसा. दोन्ही पायांचे पंजे सावकाश पुढे-मागे करा आणि घोटे गोल फिरवा. गुडघे हलके सैल करून आराम मिळवा.",
                        hi = "पैर सामने फैलाकर बैठें। दोनों पैरों के पंजे धीरे-धीरे आगे-पीछे करें और टखनों को गोल घुमाएं। घुटनों को हल्का आराम दें।",
                        en = "Stretch your legs forward comfortably. Flex your toes forward and back, then slowly rotate both ankles to ease stiffness."
                    )
                ),
                YogaStep(
                    id = "sukshma_4_tiryak",
                    stepNumber = 4,
                    title = "तिर्यक ताडासन व कमर स्ट्रेच",
                    subtitle = "संपूर्ण शरीरात उत्साह व मोकळेपणा",
                    durationSeconds = 180,
                    voiceInstruction = "शेवटी सावकाश उभे राहा. पायांमध्ये थोडे अंतर ठेवून दोन्ही हात वर न्या. श्वास सोडत हळुवार उजवीकडे वाका, पुन्हा सरळ या आणि मग डावीकडे वाका. आता दीर्घ श्वास घेऊन विश्रांती घ्या!",
                    tips = listOf(
                        "कंबर फक्त बाजूस वाकवा, पुढे झुकू नका.",
                        "दररोज फक्त १० मिनिटांत शरीर दिवसभर ताजेतवाने राहते."
                    ),
                    animationType = YogaAnimationType.TADASANA,
                    localizedTitle = LocalizedText("तिर्यक ताडासन", "तिर्यक ताड़ासन", "Side Stretch Tadasana"),
                    localizedSubtitle = LocalizedText(
                        mr = "कंबर लवचिकता व सकाळचा उत्साह",
                        hi = "कमर लचक व सुबह की स्फूर्ति",
                        en = "Easy standing side bend for freshness"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "सावकाश उभे राहा. पायांमध्ये थोडे अंतर ठेवून हात वर न्या. श्वास सोडत हळुवार उजवीकडे आणि नंतर डावीकडे वाका. दीर्घ श्वास घेत दिवसभराची ऊर्जा अनुभवा!",
                        hi = "धीरे से खड़े हो जाएं। पैरों में थोड़ा अंतर रखकर हाथ ऊपर उठाएं। सांस छोड़ते हुए दाईं ओर और फिर बाईं ओर हल्का झुकें। गहरी सांस लें!",
                        en = "Stand up comfortably with feet slightly apart and raise both arms overhead. Exhale as you gently bend to the right, return center, and bend to the left."
                    )
                )
            )
        ),
        // ६. वजन कमी करा योग — जलद कॅलरी बर्न व पोटाची चरबी कमी (१५ मिनिटे = 900s)
        YogaRoutine(
            id = "weight_loss_15",
            category = RoutineCategory.WEIGHT_LOSS,
            title = "वजन कमी करा योग (१५ मिनिटे)",
            shortTitle = "वजन कमी करा",
            audienceTag = "फॅट बर्न • पोटाची चरबी कमी",
            description = "सूर्यनमस्कार, कपालभाती, तिर्यक ताडासन, भुजंगासन आणि शवासनाचा प्रभावी १५ मिनिटांचा वजन घटवणारा सराव.",
            totalDurationSeconds = 900,
            isPrimaryDaily = false,
            localizedTitle = LocalizedText(
                mr = "वजन कमी करा योग (१५ मिनिटे)",
                hi = "वज़न घटाने वाला योग (१५ मिनट)",
                en = "Weight Loss Yoga Flow (15 Min)"
            ),
            localizedShortTitle = LocalizedText(
                mr = "वजन कमी करा",
                hi = "वज़न घटाएं",
                en = "Weight Loss"
            ),
            localizedAudience = LocalizedText(
                mr = "फॅट बर्न • स्टॅमिना वाढ",
                hi = "फैट बर्न • स्टेमिना",
                en = "Fat Burn • Stamina"
            ),
            localizedDescription = LocalizedText(
                mr = "चयापचय (Metabolism) वाढवण्यासाठी व पोटाची चरबी कमी करण्यासाठी ५ प्रभावी आसने.",
                hi = "चयापचय बढ़ाने और पेट की चर्बी कम करने हेतु ५ असरदार अभ्यास।",
                en = "5 energizing poses designed to boost metabolism and tone your core."
            ),
            steps = listOf(
                YogaStep(
                    id = "wl_1_surya_namaskar",
                    stepNumber = 1,
                    title = "ऊर्जावान सूर्यनमस्कार",
                    subtitle = "संपूर्ण शरीरातील कॅलरी बर्न",
                    durationSeconds = 240,
                    voiceInstruction = "सूर्यनमस्काराने सुरुवात करूया! दोन्ही हात जोडून सरळ उभे राहा. श्वास घेत हात वर ताणा, श्वास सोडत खाली वाका, मग भुजंगासनात जा आणि लयबद्ध गतीने ३ ते ५ फेऱ्या पूर्ण करा.",
                    tips = listOf(
                        "सुरुवातीला ३ फेऱ्या सावकाश करा, नंतर दररोज वाढवा.",
                        "श्वासोच्छ्वास आणि हालचाल यांचा सुंदर मेळ राखा."
                    ),
                    animationType = YogaAnimationType.SURYA_NAMASKAR,
                    localizedTitle = LocalizedText("सूर्यनमस्कार", "सूर्यनमस्कार", "Sun Salutation"),
                    localizedSubtitle = LocalizedText(
                        mr = "संपूर्ण शरीर कॅलरी बर्न",
                        hi = "पूरे शरीर की कैलोरी बर्न",
                        en = "Full-body calorie burn flow"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "वजन कमी करण्यासाठी सूर्यनमस्कार सर्वोत्तम आहे! श्वास घेत हात वर न्या, श्वास सोडत खाली वाका आणि लयबद्ध गतीने हालचाली सुरू करा.",
                        hi = "वज़न घटाने के लिए सूर्यनमस्कार सर्वश्रेष्ठ है! सांस लेते हुए हाथ ऊपर उठाएं, सांस छोड़ते हुए झुकें और लय में अभ्यास करें।",
                        en = "Start your fat-burn session with Sun Salutations! Move smoothly with your breath through each gentle cycle."
                    )
                ),
                YogaStep(
                    id = "wl_2_kapalbhati",
                    stepNumber = 2,
                    title = "कपालभाती प्राणायाम",
                    subtitle = "पोटाची चरबी कमी करण्यासाठी खास",
                    durationSeconds = 210,
                    voiceInstruction = "पाठीचा कणा सरळ ठेवून बसा. नाकातून झटक्याने श्वास बाहेर सोडा आणि पोट आपोआप आत घ्या. दर सेकंदाला एक शांत स्ट्रोक करत ३ ते ४ मिनिटे सराव करा.",
                    tips = listOf(
                        "रिकाम्या पोटी केलेला कपालभाती सर्वाधिक फायदेशीर असतो.",
                        "चेहऱ्यावर ताण येऊ देऊ नका."
                    ),
                    animationType = YogaAnimationType.KAPALBHATI,
                    localizedTitle = LocalizedText("कपालभाती प्राणायाम", "कपालभाति प्राणायाम", "Kapalbhati Pranayama"),
                    localizedSubtitle = LocalizedText(
                        mr = "पोटाची चरबी व मेटाबॉलिझम वाढ",
                        hi = "पेट की चर्बी व मेटाबॉलिज़्म",
                        en = "Core toning & metabolism boost"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "ताठ बसा आणि कपालभाती करा. नाकातून झटक्याने श्वास बाहेर सोडून पोट आत घ्या. यामुळे पोटाची चरबी कमी होण्यास मोठी मदत होते.",
                        hi = "सीधे बैठें और कपालभाति करें। नाक से झटके में सांस बाहर छोड़ते हुए पेट अंदर खींचें।",
                        en = "Sit tall for Kapalbhati. Exhale briskly through the nose, gently drawing your navel inward with each steady rhythm."
                    )
                ),
                YogaStep(
                    id = "wl_3_tiryak_power",
                    stepNumber = 3,
                    title = "तिर्यक ताडासन व कमर ट्विस्ट",
                    subtitle = "बाजूची व पोटाभोवतीची चरबी कमी",
                    durationSeconds = 180,
                    voiceInstruction = "उभे राहून पायांमध्ये खांद्यांएवढे अंतर ठेवा. हात वर गुंफून श्वास सोडत उजवीकडे आणि डावीकडे लयबद्ध झुकत रहा. कमर व पोटाच्या स्नायूंवर छान ताण अनुभवा.",
                    tips = listOf(
                        "गुडघे सरळ आणि कंबर एका रेषेत ठेवा.",
                        "संतुलित गतीने डावी-उजवीकडे १० ते १५ वेळा करा."
                    ),
                    animationType = YogaAnimationType.TADASANA,
                    localizedTitle = LocalizedText("कमर ट्विस्ट व ताडासन", "तिर्यक ताड़ासन", "Side Bend Stretch"),
                    localizedSubtitle = LocalizedText(
                        mr = "कंबरेची चरबी घटवण्यासाठी",
                        hi = "कमर की चर्बी कम करने हेतु",
                        en = "Side waist toning & balance"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "हात वर ताणून श्वास सोडत उजवीकडे वाका, मग डावीकडे वाका. या लयबद्ध हालचालीने कंबरेभोवतीची चरबी वेगाने कमी होते.",
                        hi = "हाथ ऊपर उठाकर सांस छोड़ते हुए दाईं और बाईं ओर लय में झुकें।",
                        en = "Reach high and bend rhythmically side to side on your exhales to tone your waist and obliques."
                    )
                ),
                YogaStep(
                    id = "wl_4_bhujangasana_core",
                    stepNumber = 4,
                    title = "सक्रिय भुजंगासन",
                    subtitle = "पोटाचे स्नायू मजबूत व पाठ लवचिक",
                    durationSeconds = 150,
                    voiceInstruction = "पोटावर झोपून दोन्ही हात खांद्यांजवळ ठेवा. श्वास घेत छाती सावकाश वर उचला, ५ सेकंद थांबा आणि श्वास सोडत खाली या. हा क्रम ५ ते ७ वेळा उत्साहाने करा.",
                    tips = listOf(
                        "फक्त नाभीपर्यंतचा भाग वर उचला.",
                        "कंबरदुखी असल्यास खूप वर जाऊ नका."
                    ),
                    animationType = YogaAnimationType.ASANA_FLOW,
                    localizedTitle = LocalizedText("सक्रिय भुजंगासन", "सक्रिय भुजंगासन", "Dynamic Cobra Flow"),
                    localizedSubtitle = LocalizedText(
                        mr = "पोटाचे स्नायू व पाठ मजबुती",
                        hi = "पेट व कमर की मज़बूती",
                        en = "Core activation & spine flow"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "पोटावर झोपून श्वास घेत छाती वर उचला आणि श्वास सोडत खाली या. यामुळे पोटाच्या स्नायूंना छान आकार व मजबुती मिळते.",
                        hi = "पेट के बल लेटकर सांस लेते हुए छाती ऊपर उठाएं और सांस छोड़ते हुए नीचे आएं।",
                        en = "Lie on your stomach, inhale to lift your chest into Cobra, pause briefly, and exhale down with control."
                    )
                ),
                YogaStep(
                    id = "wl_5_shavasana_cooldown",
                    stepNumber = 5,
                    title = "शांत शवासन विश्रांती",
                    subtitle = "शरीराची ऊर्जा संतुलन व आराम",
                    durationSeconds = 120,
                    voiceInstruction = "खूप छान मेहनत घेतलीत! आता पाठीवर आरामात झोपा. डोळे बंद करून संपूर्ण शरीर सैल सोडा आणि नैसर्गिक श्वासावर लक्ष केंद्रित करून विश्रांती घ्या.",
                    tips = listOf(
                        "हात-पाय थोडे सैल पसरवून तळहात आकाशाकडे ठेवा.",
                        "ध्यान संगीत ऐकत मनाला शांत करा."
                    ),
                    animationType = YogaAnimationType.SHAVASANA,
                    localizedTitle = LocalizedText("शांत शवासन", "शांत शवासन", "Recovery Shavasana"),
                    localizedSubtitle = LocalizedText(
                        mr = "ऊर्जा संतुलन व थकवा दूर",
                        hi = "ऊर्जा संतुलन व आराम",
                        en = "Cool down & full body recovery"
                    ),
                    localizedVoice = LocalizedText(
                        mr = "खूप उत्तम सराव झाला! आता पाठीवर झोपून डोळे बंद करा, संपूर्ण शरीर सैल सोडा आणि दीर्घ श्वासाने आराम अनुभवा.",
                        hi = "बहुत बढ़िया अभ्यास हुआ! अब पीठ के बल लेटकर आंखें बंद करें और पूरा शरीर ढीला छोड़ दें।",
                        en = "Great work! Lie comfortably on your back, close your eyes, and let your breath restore calm energy."
                    )
                )
            )
        )
    )

    fun findRoutineById(id: String): YogaRoutine {
        return allRoutines.firstOrNull { it.id == id } ?: allRoutines.first()
    }
}
