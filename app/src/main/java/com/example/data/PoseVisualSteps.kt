package com.example.data

/**
 * Actionable 3-step visual breakdown captions aligned 1:1 with the 3 numbered panels
 * inside each pose's step-by-step watercolor illustration.
 */
data class VisualPoseSubStep(
    val stepNumber: Int,
    val label: LocalizedText,
    val voiceCue: LocalizedText
)

data class DemoStepState(
    val subStepIndex: Int,
    val subStepProgress: Float,
    val cycleIndex: Int,
    val subStepDurationSeconds: Int
)

object PoseVisualSteps {

    /**
     * Seconds each demonstrated sub-step stays active in the continuous 1 -> 2 -> 3 loop.
     * Long enough for Acharya Ananya's full voice sentence to finish cleanly, short enough
     * so users actively see her perform every step herself multiple times per pose.
     */
    fun subStepDurationFor(step: YogaStep): Int {
        val d = step.durationSeconds.coerceAtLeast(9)
        return when {
            d < 27 -> (d / 3).coerceAtLeast(4)
            else -> 9
        }
    }

    /**
     * Single source of truth computing the active sub-step (0..2), progress (0..1),
     * and repeat cycle index from elapsed pose seconds.
     */
    fun demoStateFor(step: YogaStep, elapsedSeconds: Int): DemoStepState {
        val segLen = subStepDurationFor(step)
        val clamped = elapsedSeconds.coerceAtLeast(0)
        val totalStepTicks = clamped / segLen
        val subStepIndex = totalStepTicks % 3
        val cycleIndex = totalStepTicks / 3
        val progress = ((clamped % segLen).toFloat() / segLen.toFloat()).coerceIn(0f, 1f)
        return DemoStepState(
            subStepIndex = subStepIndex,
            subStepProgress = progress,
            cycleIndex = cycleIndex,
            subStepDurationSeconds = segLen
        )
    }

    fun forAnimationType(type: YogaAnimationType): List<VisualPoseSubStep> = when (type) {
        YogaAnimationType.TADASANA,
        YogaAnimationType.SURYA_NAMASKAR -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("सरळ उभे राहा", "सीधे खड़े हों", "Stand tall"),
                voiceCue = LocalizedText(
                    "स्टेप १: दोन्ही पाय एकत्र ठेवून सरळ उभे राहा आणि दृष्टी समोर स्थिर ठेवा.",
                    "स्टेप १: दोनों पैर मिलाकर सीधे खड़े हों और सामने देखें।",
                    "Step 1: Stand straight with feet together and look softly ahead."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("हात वर न्या", "हाथ ऊपर उठाएं", "Raise arms"),
                voiceCue = LocalizedText(
                    "स्टेप २: दीर्घ श्वास आत घेत दोन्ही हात वर न्या आणि तळवे जोडा.",
                    "स्टेप २: गहरी सांस लेते हुए दोनों हाथ ऊपर उठाएं और हथेलियां जोड़ें।",
                    "Step 2: Inhale deeply and lift both arms straight overhead, joining palms."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("टाचांवर ताण", "एड़ियां ऊपर उठाएं", "Lift on toes"),
                voiceCue = LocalizedText(
                    "स्टेप ३: आता सावकाश टाचा वर उचला आणि संपूर्ण शरीर वरच्या दिशेने ताणा.",
                    "स्टेप ३: अब धीरे-धीरे एड़ियां ऊपर उठाएं और शरीर को ऊपर खींचें।",
                    "Step 3: Slowly lift your heels onto your toes and stretch your spine tall."
                )
            )
        )

        YogaAnimationType.ASANA_FLOW,
        YogaAnimationType.BACK_RELIEF -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("पोटावर झोपा", "पेट के बल लेटें", "Lie prone"),
                voiceCue = LocalizedText(
                    "स्टेप १: पोटावर सरळ झोपा आणि दोन्ही तळवे खांद्यांच्या बाजूला जमिनीवर ठेवा.",
                    "स्टेप १: पेट के बल सीधे लेटें और हथेलियां कंधों के पास जमीन पर रखें।",
                    "Step 1: Lie flat on your stomach and place both palms beside your shoulders."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("छाती उचला", "छाती थोड़ी उठाएं", "Lift halfway"),
                voiceCue = LocalizedText(
                    "स्टेप २: श्वास आत घेत हळुवार डोके आणि छातीचा भाग थोडा वर उचला.",
                    "स्टेप २: सांस लेते हुए सिर और छाती को धीरे-धीरे थोड़ा ऊपर उठाएं।",
                    "Step 2: Inhale and gently lift your head and chest halfway off the mat."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("पूर्ण भुजंगासन", "पूर्ण भुजंगासन", "Full cobra"),
                voiceCue = LocalizedText(
                    "स्टेप ३: कोपर शरीराजवळ ठेवत नाभीपर्यंत वर या आणि शांतपणे समोर किंवा वर पाहा.",
                    "स्टेप ३: कोहनियां पास रखते हुए नाभि तक ऊपर आएं और ऊपर देखें।",
                    "Step 3: Keep elbows softly close, lift up to your navel, and gaze upward."
                )
            )
        )

        YogaAnimationType.VAJRASANA -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("गुडघ्यांवर या", "घुटनों पर आएं", "Kneel tall"),
                voiceCue = LocalizedText(
                    "स्टेप १: मऊ चटईवर दोन्ही गुडघे टेकवून सरळ बसा.",
                    "स्टेप १: चटाई पर दोनों घुटनों के बल सीधे बैठें।",
                    "Step 1: Kneel upright on your mat with shins resting flat."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("टाचांवर बसा", "एड़ियों पर बैठें", "Sit on heels"),
                voiceCue = LocalizedText(
                    "स्टेप २: दोन्ही अंगठे जोडून सावकाश टाचांवर खाली बसा.",
                    "स्टेप २: पैरों के अंगूठे मिलाकर धीरे-धीरे एड़ियों पर बैठ जाएं।",
                    "Step 2: Lower your hips smoothly down onto your heels."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("पाठ ताठ ठेवा", "रीढ़ सीधी रखें", "Calm posture"),
                voiceCue = LocalizedText(
                    "स्टेप ३: दोन्ही तळहात मांड्यांवर ठेवा, मान व पाठ ताठ ठेवून शांत श्वास घ्या.",
                    "स्टेप ३: दोनों हाथ जांघों पर रखें और सीधी रीढ़ के साथ गहरी सांस लें।",
                    "Step 3: Rest palms on thighs, keep your spine straight, and breathe calmly."
                )
            )
        )

        YogaAnimationType.MANDUKASANA -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("वज्रासन स्थिती", "वज्रासन स्थिति", "Vajrasana seat"),
                voiceCue = LocalizedText(
                    "स्टेप १: सर्वप्रथम पाठ ताठ ठेवून आरामात वज्रासनात बसा.",
                    "स्टेप १: सबसे पहले रीढ़ सीधी रखकर वज्रासन में आराम से बैठें।",
                    "Step 1: Begin seated comfortably upright on your heels in Vajrasana."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("नाभीजवळ मुठी", "नाभि पर मुट्ठी", "Fists at navel"),
                voiceCue = LocalizedText(
                    "स्टेप २: दोन्ही हातांच्या मुठी वळून नाभीच्या दोन्ही बाजूंना हलक्या दाबाने ठेवा.",
                    "स्टेप २: दोनों हाथों की मुट्ठियां बंद कर नाभि के दोनों ओर रखें।",
                    "Step 2: Make soft fists with both hands and place them beside your navel."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("पुढे वाका", "आगे की ओर झुकें", "Bend forward"),
                voiceCue = LocalizedText(
                    "स्टेप ३: श्वास बाहेर सोडत पोट आत दाबा आणि समोर पाहत पुढे वाका.",
                    "स्टेप ३: सांस छोड़ते हुए पेट अंदर दबाकर आगे झुकें और सामने देखें।",
                    "Step 3: Exhale, press gently inward, and fold forward while looking ahead."
                )
            )
        )

        YogaAnimationType.PRANAYAMA -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("डाव्याने घ्या", "बाएं से सांस लें", "Inhale left"),
                voiceCue = LocalizedText(
                    "स्टेप १: उजव्या अंगठ्याने उजवी नाकपुडी बंद करून डाव्याने दीर्घ श्वास आत घ्या.",
                    "स्टेप १: दाएं अंगूठे से दाईं नासिका बंद कर बाईं से गहरी सांस लें।",
                    "Step 1: Close your right nostril and inhale slowly through your left."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("श्वास थांबवा", "सांस रोकें", "Hold softly"),
                voiceCue = LocalizedText(
                    "स्टेप २: दोन्ही नाकपुड्या हलके बंद करून २ सेकंद शांत थांबा.",
                    "स्टेप २: दोनों नासिका हल्के से बंद कर २ सेकंड शांत रुकें।",
                    "Step 2: Softly close both nostrils and pause calmly for 2 seconds."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("उजव्याने सोडा", "दाएं से छोड़ें", "Exhale right"),
                voiceCue = LocalizedText(
                    "स्टेप ३: आता डावी नाकपुडी बंद करून उजव्या नाकपुडीने हळुवार श्वास बाहेर सोडा.",
                    "स्टेप ३: अब बाईं नासिका बंद कर दाईं नासिका से धीरे-धीरे सांस छोड़ें।",
                    "Step 3: Close your left nostril and exhale gently through your right."
                )
            )
        )

        YogaAnimationType.SHAVASANA -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("सरळ झोपा", "सीधे लेटें", "Lie flat"),
                voiceCue = LocalizedText(
                    "स्टेप १: पाठीवर आरामात झोपा, पाय थोडे मोकळे आणि तळहात वर ठेवा.",
                    "स्टेप १: पीठ के बल आराम से लेटें और हथेलियां ऊपर की ओर रखें।",
                    "Step 1: Lie flat on your back with palms open upward and feet relaxed."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("पूर्ण विश्रांती", "पूर्ण विश्राम", "Deep calm"),
                voiceCue = LocalizedText(
                    "स्टेप २: डोळे मिटून संपूर्ण शरीर सैल सोडा आणि शांत श्वासाचा अनुभव घ्या.",
                    "स्टेप २: आंखें बंद कर पूरे शरीर को ढीला छोड़ दें और शांत सांस लें।",
                    "Step 2: Close your eyes, release all tension, and breathe effortlessly."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("उजव्या कुशीवर उठा", "दाईं करवट उठें", "Rise gently"),
                voiceCue = LocalizedText(
                    "स्टेप ३: समाप्तीपूर्वी सावकाश उजव्या कुशीवर वळून नंतर आरामात उठा.",
                    "स्टेप ३: समाप्त करने से पहले धीरे से दाईं करवट लें और फिर उठें।",
                    "Step 3: Gently turn onto your right side before slowly sitting up."
                )
            )
        )

        YogaAnimationType.CHAIR_YOGA -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("ताठ बसा", "सीधे बैठें", "Sit tall"),
                voiceCue = LocalizedText(
                    "स्टेप १: मजबूत खुर्चीवर पाय जमिनीवर टेकवून पाठ ताठ ठेवून बसा.",
                    "स्टेप १: मजबूत कुर्सी पर पैर जमीन पर टिकाकर सीधे बैठें।",
                    "Step 1: Sit upright on a sturdy chair with both feet flat on the floor."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("हात वर न्या", "हाथ ऊपर उठाएं", "Raise arms"),
                voiceCue = LocalizedText(
                    "स्टेप २: श्वास आत घेत दोन्ही हात हळुवार वर उचलून खांदे सैल करा.",
                    "स्टेप २: सांस लेते हुए दोनों हाथ धीरे-धीरे ऊपर उठाकर खिंचाव लें।",
                    "Step 2: Inhale deeply and raise both arms gently overhead."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("शांत विश्रांती", "शांत विश्राम", "Rest & calm"),
                voiceCue = LocalizedText(
                    "स्टेप ३: खुर्चीच्या पाठीला आरामात टेकून डोळे मिटून शांत श्वास घ्या.",
                    "स्टेप ३: कुर्सी की पीठ से टिककर आंखें बंद करें और शांत सांस लें।",
                    "Step 3: Lean back comfortably, close your eyes, and take slow calm breaths."
                )
            )
        )

        YogaAnimationType.WARMUP -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("सरळ बसा", "सीधे बैठें", "Sit easy"),
                voiceCue = LocalizedText(
                    "स्टेप १: सुखासनात आरामात पाठ ताठ ठेवून बसा.",
                    "स्टेप १: सुखासन में आराम से रीढ़ सीधी रखकर बैठें।",
                    "Step 1: Sit comfortably cross-legged with a tall relaxed spine."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("मान व खांदे", "गर्दन व कंधे", "Neck & shoulders"),
                voiceCue = LocalizedText(
                    "स्टेप २: खांदे आणि मान हळुवार गोल फिरवून ताण मोकळा करा.",
                    "स्टेप २: कंधों और गर्दन को धीरे-धीरे घुमाकर तनाव दूर करें।",
                    "Step 2: Gently roll your shoulders and neck to release stiffness."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("दीर्घ श्वास", "गहरी सांस", "Deep breath"),
                voiceCue = LocalizedText(
                    "स्टेप ३: शांत दीर्घ श्वास आत घ्या आणि हळुवार बाहेर सोडा.",
                    "स्टेप ३: शांत गहरी सांस अंदर लें और धीरे-धीरे बाहर छोड़ें।",
                    "Step 3: Take a slow deep breath in and exhale softly."
                )
            )
        )

        YogaAnimationType.KAPALBHATI -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("पाठ ताठ", "रीढ़ सीधी", "Tall spine"),
                voiceCue = LocalizedText(
                    "स्टेप १: सुखासनात किंवा वज्रासनात पाठ व मान सरळ ठेवून बसा, खांदे सैल सोडा.",
                    "स्टेप १: सुखासन या वज्रासन में रीढ़ सीधी रखकर बैठें और कंधे ढीले छोड़ें।",
                    "Step 1: Sit tall in Sukhasana or Vajrasana with relaxed shoulders."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("सौम्य झटका", "सौम्य झटका", "Soft exhale"),
                voiceCue = LocalizedText(
                    "स्टेप २: नाकातून हळुवार झटक्याने श्वास बाहेर सोडा, पोट नैसर्गिकपणे आत जाईल.",
                    "स्टेप २: नाक से धीरे-धीरे झटके से सांस बाहर छोड़ें, पेट स्वाभाविक रूप से अंदर जाएगा।",
                    "Step 2: Exhale gently and sharply through the nose while the belly draws softly inward."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("सहज श्वास", "सहज सांस", "Natural inhale"),
                voiceCue = LocalizedText(
                    "स्टेप ३: श्वास आत घेण्याचा प्रयत्न करू नका, तो आपोआप सहज येईल. लय कायम ठेवा.",
                    "स्टेप ३: सांस अंदर लेने का प्रयास न करें, वह अपने आप आएगी। यही लय रखें।",
                    "Step 3: Let the inhale happen passively and keep a steady comfortable rhythm."
                )
            )
        )

        YogaAnimationType.BHRAMARI -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("कान बंद", "कान बंद", "Gentle seal"),
                voiceCue = LocalizedText(
                    "स्टेप १: डोळे मिटून अंगठ्यांनी कान हलके बंद करा व बोटे कपाळ आणि डोळ्यांवर अलगद ठेवा.",
                    "स्टेप १: आंखें बंद करके अंगूठों से कान हल्के से बंद करें और उंगलियां माथे पर रखें।",
                    "Step 1: Close your eyes, gently rest thumbs over ear flaps, and place fingers lightly across the forehead."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("दीर्घ श्वास", "गहरी सांस", "Deep inhale"),
                voiceCue = LocalizedText(
                    "स्टेप २: नाकातून शांत व दीर्घ श्वास आत भरा.",
                    "स्टेप २: नाक से शांत और गहरी सांस अंदर भरें।",
                    "Step 2: Take a slow, deep breath in through your nose."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("भ्रमर गुंजन", "भौंरे की ध्वनि", "Calm hum"),
                voiceCue = LocalizedText(
                    "स्टेप ३: ओठ मिटलेले ठेवून श्वास सोडताना मऊ 'मऽऽ' असा गुंजारव करा आणि शांतता अनुभवा.",
                    "स्टेप ३: होंठ बंद रखकर सांस छोड़ते हुए कोमल 'मऽऽ' की ध्वनि करें और शांति महसूस करें।",
                    "Step 3: With lips softly closed, exhale with a gentle humming sound and feel deep calm."
                )
            )
        )

        YogaAnimationType.SUKSHMA_VYAYAM -> listOf(
            VisualPoseSubStep(
                stepNumber = 1,
                label = LocalizedText("बोटे व मनगटे", "उंगली व कलाई", "Wrists & fingers"),
                voiceCue = LocalizedText(
                    "स्टेप १: हात समोर धरून बोटे उघडा-बंद करा आणि मनगटे दोन्ही दिशांनी हळुवार गोल फिरवा.",
                    "स्टेप १: हाथ सामने रखकर उंगलियां खोलें-बंद करें और कलाइयां धीरे-धीरे गोल घुमाएं।",
                    "Step 1: Extend arms forward, open and close fingers, and gently circle your wrists."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 2,
                label = LocalizedText("मान व खांदे", "गर्दन व कंधे", "Neck & shoulders"),
                voiceCue = LocalizedText(
                    "स्टेप २: खांदे गोलाकार फिरवा आणि मान उजवीकडे-डावीकडे अतिशय संथ गतीने झुकवा.",
                    "स्टेप २: कंधे गोल घुमाएं और गर्दन दाएं-बाएं बहुत धीरे से झुकाएं।",
                    "Step 2: Roll shoulders smoothly and tilt your neck softly side to side."
                )
            ),
            VisualPoseSubStep(
                stepNumber = 3,
                label = LocalizedText("घोटे व कमर", "टखने व कमर", "Ankles & waist"),
                voiceCue = LocalizedText(
                    "स्टेप ३: दोन्ही पाय पुढे ताणून घोटे गोल फिरवा आणि श्वास घेत शरीर हलके ताणा.",
                    "स्टेप ३: दोनों पैर सामने फैलाकर टखने घुमाएं और सांस लेते हुए हल्का खिंचाव दें।",
                    "Step 3: Stretch legs forward to circle ankles gently, then take a soothing side stretch."
                )
            )
        )
    }
}
