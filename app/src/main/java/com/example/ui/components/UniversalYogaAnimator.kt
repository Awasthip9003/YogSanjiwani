package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.ui.theme.yogColors
import kotlinx.coroutines.delay

data class UPose(
    val head: Offset,
    val shoulder: Offset,
    val frontElbow: Offset,
    val frontHand: Offset,
    val backElbow: Offset? = null,
    val backHand: Offset? = null,
    val hip: Offset,
    val frontKnee: Offset,
    val frontAnkle: Offset,
    val backKnee: Offset? = null,
    val backAnkle: Offset? = null,
    val breathRadiusScale: Float = 1.0f
)

data class UYogaStep(
    val titleMr: String,
    val titleHi: String,
    val titleEn: String,
    val instructionMr: String,
    val instructionHi: String,
    val instructionEn: String,
    val breathMr: String,
    val breathHi: String,
    val breathEn: String,
    val durationSec: Int = 4,
    val pose: UPose
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }
    fun instruction(lang: AppLanguage) = when (lang) {
        AppLanguage.MARATHI -> instructionMr
        AppLanguage.HINDI -> instructionHi
        AppLanguage.ENGLISH -> instructionEn
    }
    fun breath(lang: AppLanguage) = when (lang) {
        AppLanguage.MARATHI -> breathMr
        AppLanguage.HINDI -> breathHi
        AppLanguage.ENGLISH -> breathEn
    }
}

data class UYogaRoutine(
    val id: String,
    val titleMr: String,
    val titleHi: String,
    val titleEn: String,
    val steps: List<UYogaStep>
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }
}

private fun lerpOffset(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

fun interpolateUPose(start: UPose, end: UPose, t: Float): UPose {
    return UPose(
        head = lerpOffset(start.head, end.head, t),
        shoulder = lerpOffset(start.shoulder, end.shoulder, t),
        frontElbow = lerpOffset(start.frontElbow, end.frontElbow, t),
        frontHand = lerpOffset(start.frontHand, end.frontHand, t),
        backElbow = lerpOffset(start.backElbow ?: start.frontElbow, end.backElbow ?: end.frontElbow, t),
        backHand = lerpOffset(start.backHand ?: start.frontHand, end.backHand ?: end.frontHand, t),
        hip = lerpOffset(start.hip, end.hip, t),
        frontKnee = lerpOffset(start.frontKnee, end.frontKnee, t),
        frontAnkle = lerpOffset(start.frontAnkle, end.frontAnkle, t),
        backKnee = lerpOffset(start.backKnee ?: start.frontKnee, end.backKnee ?: end.frontKnee, t),
        backAnkle = lerpOffset(start.backAnkle ?: start.frontAnkle, end.backAnkle ?: end.frontAnkle, t),
        breathRadiusScale = start.breathRadiusScale + (end.breathRadiusScale - start.breathRadiusScale) * t
    )
}

object UniversalYogaRepository {
    val surya = UYogaRoutine(
        id = "surya",
        titleMr = "सूर्यनमस्कार (१२ पायऱ्या)",
        titleHi = "सूर्यनमस्कार (12 चरण)",
        titleEn = "Surya Namaskar (12 Steps)",
        steps = listOf(
            UYogaStep("१. प्रणामासन", "१. प्रणामासन", "1. Pranamasana", "पाय जोडून सरळ उभे राहा आणि छातीसमोर नमस्कार करा.", "पैर जोड़कर सीधे खड़े हों और नमस्कार करें।", "Stand tall with feet together and palms at chest.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(Offset(0.50f, 0.22f), Offset(0.50f, 0.32f), Offset(0.54f, 0.44f), Offset(0.58f, 0.36f), hip = Offset(0.50f, 0.54f), frontKnee = Offset(0.50f, 0.72f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 0.8f)),
            UYogaStep("२. हस्तउत्तानासन", "२. हस्तउत्तानासन", "2. Hasta Uttanasana", "दोन्ही हात कानाला लागून वर न्या आणि कंबरेतून किंचित मागे झुका.", "दोनों हाथ ऊपर उठाएं और हल्का पीछे झुकें।", "Raise arms overhead and gently arch back.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(Offset(0.45f, 0.24f), Offset(0.47f, 0.33f), Offset(0.41f, 0.21f), Offset(0.36f, 0.11f), hip = Offset(0.52f, 0.54f), frontKnee = Offset(0.51f, 0.72f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 1.3f)),
            UYogaStep("३. पादहस्तासन", "३. पादहस्तासन", "3. Padahastasana", "पुढे वाकून दोन्ही तळहात पायांच्या शेजारी जमिनीला टेकवा.", "आगे झुककर हथेलियाँ पैरों के पास रखें।", "Fold forward and place palms near feet.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(Offset(0.58f, 0.68f), Offset(0.57f, 0.60f), Offset(0.56f, 0.74f), Offset(0.55f, 0.88f), hip = Offset(0.48f, 0.52f), frontKnee = Offset(0.49f, 0.70f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 0.8f)),
            UYogaStep("४. अश्वसंचालनासन", "४. अश्वसंचालनासन", "4. Ashwa Sanchalanasana", "डावा पाय मागे न्या, उजवा पाय गुडघ्यात दुमडून वर पहा.", "बायाँ पैर पीछे लें, दायाँ घुटना मोड़ें और ऊपर देखें।", "Step one leg back, bend front knee, look up.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(Offset(0.68f, 0.46f), Offset(0.64f, 0.55f), Offset(0.64f, 0.72f), Offset(0.64f, 0.88f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.66f, 0.68f), frontAnkle = Offset(0.66f, 0.88f), backKnee = Offset(0.35f, 0.86f), backAnkle = Offset(0.20f, 0.88f), breathRadiusScale = 1.25f)),
            UYogaStep("५. पर्वतासन", "५. पर्वतासन", "5. Parvatasana", "दोन्ही पाय मागे नेऊन कंबर उंच उचला, शरीराचा पर्वत करा.", "दोनों पैर पीछे लेकर कूल्हे ऊपर उठाएं।", "Lift hips up into an inverted V.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(Offset(0.62f, 0.62f), Offset(0.66f, 0.68f), Offset(0.73f, 0.78f), Offset(0.78f, 0.88f), hip = Offset(0.50f, 0.45f), frontKnee = Offset(0.36f, 0.67f), frontAnkle = Offset(0.24f, 0.88f), breathRadiusScale = 0.85f)),
            UYogaStep("६. अष्टांग नमस्कार", "६. अष्टांग नमस्कार", "6. Ashtanga Namaskara", "गुडघे, छाती आणि हनुवटी जमिनीला टेकवा, कंबर किंचित वर ठेवा.", "घुटने, छाती और ठुड्डी जमीन से लगाएँ।", "Lower knees, chest and chin to the floor.", "श्वास रोखून धरा", "सांस रोकें", "Hold breath", 3,
                UPose(Offset(0.76f, 0.83f), Offset(0.68f, 0.85f), Offset(0.64f, 0.76f), Offset(0.68f, 0.88f), hip = Offset(0.50f, 0.74f), frontKnee = Offset(0.38f, 0.87f), frontAnkle = Offset(0.22f, 0.88f), breathRadiusScale = 0.9f)),
            UYogaStep("७. भुजंगासन", "७. भुजंगासन", "7. Bhujangasana", "हातांवर भार देऊन नाभीपर्यंतचा भाग नागाप्रमाणे वर उचला.", "हाथों पर भार देकर छाती ऊपर उठाएँ।", "Lift chest up into cobra pose.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(Offset(0.75f, 0.48f), Offset(0.70f, 0.58f), Offset(0.70f, 0.73f), Offset(0.71f, 0.88f), hip = Offset(0.48f, 0.85f), frontKnee = Offset(0.33f, 0.86f), frontAnkle = Offset(0.18f, 0.88f), breathRadiusScale = 1.3f)),
            UYogaStep("८. पर्वतासन", "८. पर्वतासन", "8. Parvatasana", "पुन्हा कंबर वर उचलून टाचा जमिनीकडे दाबा.", "फिर से कूल्हे ऊपर उठाएँ।", "Return to inverted V.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(Offset(0.62f, 0.62f), Offset(0.66f, 0.68f), Offset(0.73f, 0.78f), Offset(0.78f, 0.88f), hip = Offset(0.50f, 0.45f), frontKnee = Offset(0.36f, 0.67f), frontAnkle = Offset(0.24f, 0.88f), breathRadiusScale = 0.85f)),
            UYogaStep("९. अश्वसंचालनासन", "९. अश्वसंचालनासन", "9. Ashwa Sanchalanasana", "डावा पाय दोन्ही हातांच्या मधोमध पुढे आणा व वर पहा.", "बायाँ पैर आगे लाएँ और ऊपर देखें।", "Bring foot forward between hands and look up.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(Offset(0.68f, 0.46f), Offset(0.64f, 0.55f), Offset(0.64f, 0.72f), Offset(0.64f, 0.88f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.66f, 0.68f), frontAnkle = Offset(0.66f, 0.88f), backKnee = Offset(0.35f, 0.86f), backAnkle = Offset(0.20f, 0.88f), breathRadiusScale = 1.25f)),
            UYogaStep("१०. पादहस्तासन", "१०. पादहस्तासन", "10. Padahastasana", "दोन्ही पाय जवळ आणून गुडघे न वाकवता पुढे झुका.", "दोनों पैर पास लाकर आगे झुकें।", "Bring feet together and fold forward.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(Offset(0.58f, 0.68f), Offset(0.57f, 0.60f), Offset(0.56f, 0.74f), Offset(0.55f, 0.88f), hip = Offset(0.48f, 0.52f), frontKnee = Offset(0.49f, 0.70f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 0.8f)),
            UYogaStep("११. हस्तउत्तानासन", "११. हस्तउत्तानासन", "11. Hasta Uttanasana", "श्वास घेत दोन्ही हात वर नेऊन शरीर ताणा.", "सांस लेते हुए हाथ ऊपर उठाएँ।", "Inhale and stretch arms up.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(Offset(0.45f, 0.24f), Offset(0.47f, 0.33f), Offset(0.41f, 0.21f), Offset(0.36f, 0.11f), hip = Offset(0.52f, 0.54f), frontKnee = Offset(0.51f, 0.72f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 1.3f)),
            UYogaStep("१२. प्रणामासन", "१२. प्रणामासन", "12. Pranamasana", "हात खाली आणून नमस्कार मुद्रेत शांत उभे राहा.", "हाथ नीचे लाकर नमस्कार मुद्रा में खड़े रहें।", "Return to prayer pose.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(Offset(0.50f, 0.22f), Offset(0.50f, 0.32f), Offset(0.54f, 0.44f), Offset(0.58f, 0.36f), hip = Offset(0.50f, 0.54f), frontKnee = Offset(0.50f, 0.72f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 0.9f))
        )
    )

    val tadasana = UYogaRoutine(
        id = "tadasana",
        titleMr = "ताडासन (पूर्ण शरीर ताण)",
        titleHi = "ताड़ासन (पूर्ण शरीर खिंचाव)",
        titleEn = "Tadasana (Full Body Stretch)",
        steps = listOf(
            UYogaStep("पायरी १: समस्थिती", "चरण १: समस्थिति", "Step 1: Steady stance", "दोन्ही पाय जोडून पाठीचा कणा ताठ ठेवून उभे राहा.", "दोनों पैर जोड़कर सीधे खड़े हों।", "Stand tall with feet together.", "नैसर्गिक श्वास", "सामान्य सांस", "Natural breath", 3,
                UPose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.44f, 0.46f), Offset(0.43f, 0.58f), backElbow = Offset(0.56f, 0.46f), backHand = Offset(0.57f, 0.58f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.52f, 0.72f), backAnkle = Offset(0.52f, 0.88f), breathRadiusScale = 0.85f)),
            UYogaStep("पायरी २: हात खांद्यासमोर", "चरण २: हाथ सामने", "Step 2: Arms forward", "दोन्ही हातांची बोटे एकमेकांत गुंफून हात खांद्यांच्या पातळीवर आणा.", "उंगलियाँ फँसाकर हाथ कंधे की ऊँचाई पर लाएँ।", "Interlock fingers and bring arms to shoulder level.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.36f, 0.33f), Offset(0.26f, 0.33f), backElbow = Offset(0.64f, 0.33f), backHand = Offset(0.74f, 0.33f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.52f, 0.72f), backAnkle = Offset(0.52f, 0.88f), breathRadiusScale = 1.1f)),
            UYogaStep("पायरी ३: पूर्ण ताडासन", "चरण ३: पूर्ण ताड़ासन", "Step 3: Full stretch", "हात डोक्याच्या वर सरळ ताणा आणि पायांच्या टाचा वर उचला.", "हाथ ऊपर खींचें और एड़ियाँ उठाएँ।", "Stretch arms up and lift heels.", "दीर्घ श्वास घ्या", "गहरी सांस लें", "Deep breath", 4,
                UPose(Offset(0.50f, 0.19f), Offset(0.50f, 0.29f), Offset(0.46f, 0.18f), Offset(0.48f, 0.08f), backElbow = Offset(0.54f, 0.18f), backHand = Offset(0.52f, 0.08f), hip = Offset(0.50f, 0.51f), frontKnee = Offset(0.48f, 0.68f), frontAnkle = Offset(0.48f, 0.83f), backKnee = Offset(0.52f, 0.68f), backAnkle = Offset(0.52f, 0.83f), breathRadiusScale = 1.35f))
        )
    )

    val vrikshasana = UYogaRoutine(
        id = "vrikshasana",
        titleMr = "वृक्षासन (संतुलन)",
        titleHi = "वृक्षासन (संतुलन)",
        titleEn = "Vrikshasana (Balance)",
        steps = listOf(
            UYogaStep("पायरी १: संतुलन तयारी", "चरण १: संतुलन तैयारी", "Step 1: Prepare balance", "एका पायावर शरीराचा भार देऊन स्थिर उभे राहा.", "एक पैर पर संतुलन बनाएँ।", "Balance steadily on one leg.", "शांत श्वास", "शांत सांस", "Calm breath", 3,
                UPose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.44f, 0.46f), Offset(0.43f, 0.58f), backElbow = Offset(0.56f, 0.46f), backHand = Offset(0.57f, 0.58f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.54f, 0.70f), backAnkle = Offset(0.54f, 0.84f), breathRadiusScale = 0.9f)),
            UYogaStep("पायरी २: पाय मांडीवर ठेवा", "चरण २: पैर जाँघ पर", "Step 2: Foot on thigh", "उजवा पाय गुडघ्यात वाकवून डाव्या मांडीवर घट्ट टेकवा.", "दायाँ पैर मोड़कर बाएँ जाँघ पर रखें।", "Place the bent foot on the inner thigh.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.44f, 0.43f), Offset(0.50f, 0.38f), backElbow = Offset(0.56f, 0.43f), backHand = Offset(0.50f, 0.38f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.64f, 0.64f), backAnkle = Offset(0.49f, 0.64f), breathRadiusScale = 1.1f)),
            UYogaStep("पायरी ३: नमस्कार मुद्रा वर", "चरण ३: नमस्कार ऊपर", "Step 3: Prayer overhead", "दोन्ही हात डोक्याच्या वर नेऊन नमस्कार मुद्रेत जोडा व स्थिर रहा.", "हाथ ऊपर जोड़कर स्थिर रहें।", "Join hands overhead and hold.", "संथ श्वास सुरू ठेवा", "धीमी सांस रखें", "Keep breathing slowly", 4,
                UPose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.45f, 0.20f), Offset(0.50f, 0.10f), backElbow = Offset(0.55f, 0.20f), backHand = Offset(0.50f, 0.10f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.64f, 0.64f), backAnkle = Offset(0.49f, 0.64f), breathRadiusScale = 1.3f))
        )
    )

    val anulomVilom = UYogaRoutine(
        id = "anulom_vilom",
        titleMr = "अनुलोम-विलोम प्राणायाम",
        titleHi = "अनुलोम-विलोम प्राणायाम",
        titleEn = "Anulom Vilom Pranayama",
        steps = listOf(
            UYogaStep("पायरी १: सुखासन व ज्ञानमुद्रा", "चरण १: सुखासन", "Step 1: Comfortable seated pose", "मांडी घालून ताठ बसा, डावा हात गुडघ्यावर ज्ञानमुद्रेत ठेवा.", "पालथी मारकर सीधे बैठें।", "Sit comfortably with a straight spine.", "तयारी करा", "तैयारी करें", "Prepare", 3,
                UPose(Offset(0.50f, 0.28f), Offset(0.50f, 0.40f), Offset(0.36f, 0.56f), Offset(0.30f, 0.72f), backElbow = Offset(0.64f, 0.56f), backHand = Offset(0.70f, 0.72f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.30f, 0.78f), frontAnkle = Offset(0.52f, 0.82f), backKnee = Offset(0.70f, 0.78f), backAnkle = Offset(0.48f, 0.82f), breathRadiusScale = 0.85f)),
            UYogaStep("पायरी २: डाव्या नाकपुडीने श्वास घ्या", "चरण २: बाएँ से साँस लें", "Step 2: Inhale left", "उजव्या हाताच्या अंगठ्याने उजवी नाकपुडी बंद करा आणि डावीने दीर्घ श्वास घ्या.", "दाएँ नथुने को बंद कर बाएँ से सांस लें।", "Close right nostril and inhale through left.", "श्वास आत घ्या (४ सेकंद)", "सांस अंदर लें (4 सेकंड)", "Inhale (4 sec)", 4,
                UPose(Offset(0.50f, 0.28f), Offset(0.50f, 0.40f), Offset(0.36f, 0.56f), Offset(0.30f, 0.72f), backElbow = Offset(0.63f, 0.46f), backHand = Offset(0.52f, 0.30f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.30f, 0.78f), frontAnkle = Offset(0.52f, 0.82f), backKnee = Offset(0.70f, 0.78f), backAnkle = Offset(0.48f, 0.82f), breathRadiusScale = 1.45f)),
            UYogaStep("पायरी ३: उजव्या नाकपुडीने श्वास सोडा", "चरण ३: दाएँ से साँस छोड़ें", "Step 3: Exhale right", "अनामिकेने डावी नाकपुडी बंद करून उजव्या नाकपुडीने हळूहळू श्वास बाहेर सोडा.", "बायाँ नथुना बंद कर दाएँ से सांस छोड़ें।", "Close left nostril and exhale through right.", "श्वास बाहेर सोडा (६ सेकंद)", "सांस बाहर छोड़ें (6 सेकंड)", "Exhale (6 sec)", 4,
                UPose(Offset(0.50f, 0.28f), Offset(0.50f, 0.40f), Offset(0.36f, 0.56f), Offset(0.30f, 0.72f), backElbow = Offset(0.62f, 0.45f), backHand = Offset(0.49f, 0.30f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.30f, 0.78f), frontAnkle = Offset(0.52f, 0.82f), backKnee = Offset(0.70f, 0.78f), backAnkle = Offset(0.48f, 0.82f), breathRadiusScale = 0.80f))
        )
    )

    val vajrasana = UYogaRoutine(
        id = "vajrasana",
        titleMr = "वज्रासन (पचन व ध्यान)",
        titleHi = "वज्रासन (पाचन व ध्यान)",
        titleEn = "Vajrasana (Digestion & Calm)",
        steps = listOf(
            UYogaStep(
                "पायरी १: गुडघ्यांवर उभे राहा", "चरण १: घुटनों के बल आएँ", "Step 1: Kneel upright",
                "योगा मॅटवर दोन्ही गुडघे जमिनीवर टेकवून कंबर ताठ ठेवा.", "मैट पर दोनों घुटने टिकाकर कमर सीधी रखें।", "Kneel on the mat and keep your spine straight.",
                "नैसर्गिक श्वास", "सामान्य सांस", "Natural breath", 3,
                UPose(
                    head = Offset(0.50f, 0.30f), shoulder = Offset(0.50f, 0.40f),
                    frontElbow = Offset(0.45f, 0.54f), frontHand = Offset(0.45f, 0.66f),
                    backElbow = Offset(0.55f, 0.54f), backHand = Offset(0.55f, 0.66f),
                    hip = Offset(0.50f, 0.64f),
                    frontKnee = Offset(0.54f, 0.85f), frontAnkle = Offset(0.34f, 0.88f),
                    backKnee = Offset(0.50f, 0.85f), backAnkle = Offset(0.32f, 0.88f),
                    breathRadiusScale = 0.90f
                )
            ),
            UYogaStep(
                "पायरी २: टाचांवर बसा", "चरण २: एड़ियों पर बैठें", "Step 2: Sit on heels",
                "दोन्ही पायांचे अंगठे जवळ आणून टाचांवर हळूहळू खाली बसा.", "पैरों के अंगूठे पास लाकर धीरे से एड़ियों पर बैठें।", "Bring big toes together and gently sit back on your heels.",
                "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(
                    head = Offset(0.44f, 0.44f), shoulder = Offset(0.44f, 0.54f),
                    frontElbow = Offset(0.48f, 0.66f), frontHand = Offset(0.58f, 0.74f),
                    backElbow = Offset(0.46f, 0.66f), backHand = Offset(0.56f, 0.74f),
                    hip = Offset(0.42f, 0.76f),
                    frontKnee = Offset(0.62f, 0.85f), frontAnkle = Offset(0.36f, 0.88f),
                    backKnee = Offset(0.60f, 0.85f), backAnkle = Offset(0.35f, 0.88f),
                    breathRadiusScale = 1.05f
                )
            ),
            UYogaStep(
                "पायरी ३: पाठीचा कणा ताठ व स्थिर", "चरण ३: रीढ़ सीधी और स्थिर", "Step 3: Spine tall and still",
                "दोन्ही तळहात मांड्यांवर ठेवा, डोळे मिटून संथ श्वास सुरू ठेवा.", "हथेलियाँ जाँघों पर रखें, आँखें बंद करें और शांत सांस लें।", "Rest palms on thighs, close eyes, and breathe slowly.",
                "दीर्घ आणि शांत श्वास", "गहरी और शांत सांस", "Long calm breath", 5,
                UPose(
                    head = Offset(0.42f, 0.42f), shoulder = Offset(0.42f, 0.52f),
                    frontElbow = Offset(0.47f, 0.65f), frontHand = Offset(0.59f, 0.74f),
                    backElbow = Offset(0.45f, 0.65f), backHand = Offset(0.57f, 0.74f),
                    hip = Offset(0.42f, 0.76f),
                    frontKnee = Offset(0.62f, 0.85f), frontAnkle = Offset(0.36f, 0.88f),
                    backKnee = Offset(0.60f, 0.85f), backAnkle = Offset(0.35f, 0.88f),
                    breathRadiusScale = 1.30f
                )
            )
        )
    )

    val padmasana = UYogaRoutine(
        id = "padmasana",
        titleMr = "पद्मासन (ध्यान व एकाग्रता)",
        titleHi = "पद्मासन (ध्यान व एकाग्रता)",
        titleEn = "Padmasana (Meditation & Focus)",
        steps = listOf(
            UYogaStep(
                "पायरी १: दंडासनात बसा", "चरण १: दंडासन में बैठें", "Step 1: Sit in Dandasana",
                "दोन्ही पाय समोर सरळ पसरून पाठीचा कणा ताठ ठेवून बसा.", "दोनों पैर सामने फैलाकर सीधे बैठें।", "Sit with legs extended forward and spine tall.",
                "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(
                    head = Offset(0.34f, 0.34f), shoulder = Offset(0.34f, 0.46f),
                    frontElbow = Offset(0.34f, 0.62f), frontHand = Offset(0.36f, 0.78f),
                    backElbow = Offset(0.32f, 0.62f), backHand = Offset(0.34f, 0.78f),
                    hip = Offset(0.34f, 0.76f),
                    frontKnee = Offset(0.56f, 0.79f), frontAnkle = Offset(0.78f, 0.82f),
                    backKnee = Offset(0.54f, 0.78f), backAnkle = Offset(0.76f, 0.81f),
                    breathRadiusScale = 0.85f
                )
            ),
            UYogaStep(
                "पायरी २: पाय मांडीवर ठेवा", "चरण २: पैर जाँघ पर रखें", "Step 2: Cross legs into lotus",
                "उजवा पाय डाव्या मांडीवर आणि डावा पाय उजव्या मांडीवर ठेवा.", "दायाँ पैर बाएँ जाँघ पर और बायाँ दाएँ पर रखें।", "Place each foot on the opposite thigh comfortably.",
                "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(
                    head = Offset(0.50f, 0.28f), shoulder = Offset(0.50f, 0.40f),
                    frontElbow = Offset(0.38f, 0.56f), frontHand = Offset(0.32f, 0.72f),
                    backElbow = Offset(0.62f, 0.56f), backHand = Offset(0.68f, 0.72f),
                    hip = Offset(0.50f, 0.70f),
                    frontKnee = Offset(0.28f, 0.78f), frontAnkle = Offset(0.54f, 0.74f),
                    backKnee = Offset(0.72f, 0.78f), backAnkle = Offset(0.46f, 0.74f),
                    breathRadiusScale = 1.05f
                )
            ),
            UYogaStep(
                "पायरी ३: ज्ञानमुद्रा आणि ध्यान", "चरण ३: ज्ञानमुद्रा और ध्यान", "Step 3: Mudra and meditation",
                "दोन्ही हात गुडघ्यांवर ज्ञानमुद्रेत ठेवा, डोळे बंद करून श्वासावर लक्ष केंद्रित करा.", "हाथ ज्ञानमुद्रा में रखें, आँखें बंद कर सांस पर ध्यान दें।", "Rest hands in Gyan mudra, close eyes, and focus on breath.",
                "संथ व खोल श्वास", "धीमी और गहरी सांस", "Slow deep breath", 5,
                UPose(
                    head = Offset(0.50f, 0.27f), shoulder = Offset(0.50f, 0.39f),
                    frontElbow = Offset(0.36f, 0.55f), frontHand = Offset(0.28f, 0.73f),
                    backElbow = Offset(0.64f, 0.55f), backHand = Offset(0.72f, 0.73f),
                    hip = Offset(0.50f, 0.70f),
                    frontKnee = Offset(0.27f, 0.79f), frontAnkle = Offset(0.54f, 0.74f),
                    backKnee = Offset(0.73f, 0.79f), backAnkle = Offset(0.46f, 0.74f),
                    breathRadiusScale = 1.40f
                )
            )
        )
    )

    val trikonasana = UYogaRoutine(
        id = "trikonasana",
        titleMr = "त्रिकोणासन (कंबर लवचिकता)",
        titleHi = "त्रिकोणासन (कमर लचीलापन)",
        titleEn = "Trikonasana (Side Stretch)",
        steps = listOf(
            UYogaStep(
                "पायरी १: पायांमध्ये अंतर घ्या", "चरण १: पैरों में दूरी रखें", "Step 1: Wide stance",
                "दोन्ही पायांमध्ये सुमारे ३ फूट अंतर ठेवून सरळ उभे राहा.", "पैरों में लगभग 3 फुट दूरी रखकर सीधे खड़े हों।", "Stand with feet about 3 feet apart.",
                "नैसर्गिक श्वास", "सामान्य सांस", "Natural breath", 3,
                UPose(
                    head = Offset(0.50f, 0.23f), shoulder = Offset(0.50f, 0.34f),
                    frontElbow = Offset(0.43f, 0.48f), frontHand = Offset(0.42f, 0.60f),
                    backElbow = Offset(0.57f, 0.48f), backHand = Offset(0.58f, 0.60f),
                    hip = Offset(0.50f, 0.55f),
                    frontKnee = Offset(0.38f, 0.71f), frontAnkle = Offset(0.32f, 0.88f),
                    backKnee = Offset(0.62f, 0.71f), backAnkle = Offset(0.68f, 0.88f),
                    breathRadiusScale = 0.90f
                )
            ),
            UYogaStep(
                "पायरी २: हात खांद्यांच्या रेषेत पसरवा", "चरण २: हाथ फैलाएँ", "Step 2: Arms wide",
                "दोन्ही हात जमिनीला समांतर खांद्यांच्या पातळीवर सरळ पसरवा.", "दोनों हाथ कंधे की ऊँचाई पर फैलाएँ।", "Extend both arms out at shoulder level.",
                "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(
                    head = Offset(0.50f, 0.23f), shoulder = Offset(0.50f, 0.34f),
                    frontElbow = Offset(0.35f, 0.34f), frontHand = Offset(0.22f, 0.34f),
                    backElbow = Offset(0.65f, 0.34f), backHand = Offset(0.78f, 0.34f),
                    hip = Offset(0.50f, 0.55f),
                    frontKnee = Offset(0.38f, 0.71f), frontAnkle = Offset(0.32f, 0.88f),
                    backKnee = Offset(0.62f, 0.71f), backAnkle = Offset(0.68f, 0.88f),
                    breathRadiusScale = 1.25f
                )
            ),
            UYogaStep(
                "पायरी ३: डाव्या बाजूला झुका", "चरण ३: बाएँ झुकें", "Step 3: Bend left",
                "कंबरेतून डावीकडे झुकून डावा हात पायाच्या घोट्याला लावा व उजवा हात वर आकाशाकडे ताणा.", "कमर से बाएँ झुकें, बायाँ हाथ टखने पर, दायाँ ऊपर।", "Bend left from the waist, left hand to ankle, right arm up.",
                "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 4,
                UPose(
                    head = Offset(0.31f, 0.48f), shoulder = Offset(0.37f, 0.52f),
                    frontElbow = Offset(0.34f, 0.69f), frontHand = Offset(0.32f, 0.85f),
                    backElbow = Offset(0.38f, 0.35f), backHand = Offset(0.39f, 0.18f),
                    hip = Offset(0.53f, 0.56f),
                    frontKnee = Offset(0.41f, 0.72f), frontAnkle = Offset(0.32f, 0.88f),
                    backKnee = Offset(0.62f, 0.72f), backAnkle = Offset(0.68f, 0.88f),
                    breathRadiusScale = 1.15f
                )
            ),
            UYogaStep(
                "पायरी ४: उजव्या बाजूला झुका", "चरण ४: दाएँ झुकें", "Step 4: Bend right",
                "आता हळूहळू वर येऊन उजव्या बाजूला झुका आणि डावा हात वर ताणा.", "धीरे ऊपर आकर दाएँ झुकें, बायाँ हाथ ऊपर।", "Rise and bend to the right, left arm reaching up.",
                "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 4,
                UPose(
                    head = Offset(0.69f, 0.48f), shoulder = Offset(0.63f, 0.52f),
                    frontElbow = Offset(0.62f, 0.35f), frontHand = Offset(0.61f, 0.18f),
                    backElbow = Offset(0.66f, 0.69f), backHand = Offset(0.68f, 0.85f),
                    hip = Offset(0.47f, 0.56f),
                    frontKnee = Offset(0.38f, 0.72f), frontAnkle = Offset(0.32f, 0.88f),
                    backKnee = Offset(0.59f, 0.72f), backAnkle = Offset(0.68f, 0.88f),
                    breathRadiusScale = 1.15f
                )
            )
        )
    )

    val bhujangasana = UYogaRoutine(
        id = "bhujangasana",
        titleMr = "भुजंगासन (पाठदुखी निवारण)",
        titleHi = "भुजंगासन (पीठ दर्द राहत)",
        titleEn = "Bhujangasana (Back Relief)",
        steps = listOf(
            UYogaStep(
                "पायरी १: पोटावर सरळ झोपा", "चरण १: पेट के बल लेटें", "Step 1: Lie on stomach",
                "योगा मॅटवर पोटावर झोपा, कपाळ जमिनीला टेकवा आणि तळहात खांद्यांच्या खाली ठेवा.", "मैट पर पेट के बल लेटें, माथा जमीन पर रखें।", "Lie on your stomach with forehead down and palms under shoulders.",
                "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                UPose(
                    head = Offset(0.78f, 0.84f), shoulder = Offset(0.68f, 0.84f),
                    frontElbow = Offset(0.60f, 0.76f), frontHand = Offset(0.68f, 0.88f),
                    backElbow = Offset(0.58f, 0.76f), backHand = Offset(0.66f, 0.88f),
                    hip = Offset(0.46f, 0.85f),
                    frontKnee = Offset(0.30f, 0.86f), frontAnkle = Offset(0.14f, 0.88f),
                    backKnee = Offset(0.28f, 0.86f), backAnkle = Offset(0.12f, 0.88f),
                    breathRadiusScale = 0.80f
                )
            ),
            UYogaStep(
                "पायरी २: छाती अर्धी वर उचला", "चरण २: छाती आधी उठाएँ", "Step 2: Lift chest halfway",
                "हातांवर सौम्य भार देऊन हनुवटी आणि छाती जमिनीपासून हळूहळू वर उचला.", "हाथों पर हल्का भार देकर छाती ऊपर उठाएँ।", "Press gently and lift chin and chest off the mat.",
                "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                UPose(
                    head = Offset(0.76f, 0.64f), shoulder = Offset(0.69f, 0.70f),
                    frontElbow = Offset(0.63f, 0.77f), frontHand = Offset(0.69f, 0.88f),
                    backElbow = Offset(0.61f, 0.77f), backHand = Offset(0.67f, 0.88f),
                    hip = Offset(0.47f, 0.85f),
                    frontKnee = Offset(0.31f, 0.86f), frontAnkle = Offset(0.15f, 0.88f),
                    backKnee = Offset(0.29f, 0.86f), backAnkle = Offset(0.13f, 0.88f),
                    breathRadiusScale = 1.15f
                )
            ),
            UYogaStep(
                "पायरी ३: पूर्ण भुजंगासन स्थिती", "चरण ३: पूर्ण भुजंगासन", "Step 3: Full cobra pose",
                "नाभीपर्यंतचा भाग वर उचलून मान किंचित मागे झुकवा आणि वर पहा.", "नाभि तक ऊपर उठाएँ और ऊपर देखें।", "Lift up to the navel, gently arch back, and look up.",
                "दीर्घ श्वास घ्या", "गहरी सांस लें", "Deep breath", 4,
                UPose(
                    head = Offset(0.75f, 0.45f), shoulder = Offset(0.70f, 0.56f),
                    frontElbow = Offset(0.70f, 0.72f), frontHand = Offset(0.71f, 0.88f),
                    backElbow = Offset(0.68f, 0.72f), backHand = Offset(0.69f, 0.88f),
                    hip = Offset(0.48f, 0.85f),
                    frontKnee = Offset(0.32f, 0.86f), frontAnkle = Offset(0.16f, 0.88f),
                    backKnee = Offset(0.30f, 0.86f), backAnkle = Offset(0.14f, 0.88f),
                    breathRadiusScale = 1.40f
                )
            )
        )
    )

    fun byId(id: String): UYogaRoutine? = when (id) {
        "surya", "surya_namaskar" -> surya
        "tadasana" -> tadasana
        "vrikshasana" -> vrikshasana
        "anulom_vilom" -> anulomVilom
        "vajrasana" -> vajrasana
        "padmasana" -> padmasana
        "trikonasana" -> trikonasana
        "bhujangasana" -> bhujangasana
        else -> null
    }
}

@Composable
fun UniversalYogaAnimatedPlayer(
    routineId: String,
    language: AppLanguage = AppLanguage.MARATHI,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    showControls: Boolean = true
) {
    val routine = remember(routineId) { UniversalYogaRepository.byId(routineId) } ?: return
    val c = yogColors
    var currentIndex by remember(routineId) { mutableIntStateOf(0) }
    var previousIndex by remember(routineId) { mutableIntStateOf(0) }
    var isPlaying by remember(routineId) { mutableStateOf(autoPlay) }

    LaunchedEffect(autoPlay, routineId) { isPlaying = autoPlay }

    val activeStep = routine.steps[currentIndex]

    LaunchedEffect(isPlaying, currentIndex, routineId) {
        if (isPlaying) {
            delay(activeStep.durationSec * 1000L)
            previousIndex = currentIndex
            currentIndex = (currentIndex + 1) % routine.steps.size
        }
    }

    val transitionProgress = remember(routineId) { Animatable(1f) }
    LaunchedEffect(currentIndex, routineId) {
        transitionProgress.snapTo(0f)
        transitionProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val interpolatedPose = remember(currentIndex, transitionProgress.value, routineId) {
        interpolateUPose(routine.steps[previousIndex].pose, activeStep.pose, transitionProgress.value)
    }

    val stepLabel = "${currentIndex + 1} / ${routine.steps.size}"

    if (!showControls) {
        Box(
            modifier = modifier.background(
                Brush.verticalGradient(listOf(c.bg, c.primary.copy(alpha = 0.08f)))
            )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawUniversalYogaFigure(pose = interpolatedPose, isMini = false, sage = c.primary, accent = c.peach)
            }
            Surface(
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                shape = RoundedCornerShape(12.dp),
                color = c.card.copy(alpha = 0.92f)
            ) {
                Text(stepLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.peach, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.18f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(activeStep.title(language), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                Text("🌬️ ${activeStep.breath(language)}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.95f), textAlign = TextAlign.Center)
            }
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = c.card),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(routine.title(language), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.inkPrimary)
                    Surface(shape = RoundedCornerShape(12.dp), color = c.peach.copy(alpha = 0.18f)) {
                        Text(stepLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = c.peach, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1f) / routine.steps.size },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = c.primary,
                    trackColor = c.primary.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(c.bg, c.primary.copy(alpha = 0.08f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawUniversalYogaFigure(pose = interpolatedPose, isMini = false, sage = c.primary, accent = c.peach)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(activeStep.title(language), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = c.primary, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = c.cardElevated) {
                    Text("🌬️ ${activeStep.breath(language)}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.inkPrimary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(activeStep.instruction(language), fontSize = 15.sp, color = c.inkSecondary, textAlign = TextAlign.Center, lineHeight = 22.sp, modifier = Modifier.padding(horizontal = 8.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    IconButton(onClick = {
                        previousIndex = currentIndex
                        currentIndex = if (currentIndex == 0) routine.steps.lastIndex else currentIndex - 1
                    }, modifier = Modifier.size(44.dp).background(c.cardElevated, CircleShape)) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = c.primary)
                    }
                    Button(onClick = { isPlaying = !isPlaying }, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = c.peach), modifier = Modifier.size(58.dp), contentPadding = PaddingValues(0.dp)) {
                        Icon(imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = if (isPlaying) "Pause" else "Play", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    IconButton(onClick = {
                        previousIndex = currentIndex
                        currentIndex = (currentIndex + 1) % routine.steps.size
                    }, modifier = Modifier.size(44.dp).background(c.cardElevated, CircleShape)) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = c.primary)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawUniversalYogaFigure(pose: UPose, isMini: Boolean, sage: Color, accent: Color) {
    val w = size.width
    val h = size.height
    fun pt(o: Offset) = Offset(o.x * w, o.y * h)
    val strokeFactor = if (isMini) 0.45f else 1f

    drawCircle(color = sage.copy(alpha = 0.10f), radius = (h * 0.22f) * pose.breathRadiusScale, center = pt(pose.shoulder))
    drawLine(color = sage.copy(alpha = 0.25f), start = Offset(w * 0.12f, h * 0.89f), end = Offset(w * 0.88f, h * 0.89f), strokeWidth = 7f * strokeFactor, cap = StrokeCap.Round)

    val bKnee = pose.backKnee ?: pose.frontKnee
    val bAnkle = pose.backAnkle ?: pose.frontAnkle
    drawLine(sage.copy(alpha = 0.65f), pt(pose.hip), pt(bKnee), 11f * strokeFactor, StrokeCap.Round)
    drawLine(sage.copy(alpha = 0.65f), pt(bKnee), pt(bAnkle), 11f * strokeFactor, StrokeCap.Round)

    drawLine(sage, pt(pose.hip), pt(pose.frontKnee), 12f * strokeFactor, StrokeCap.Round)
    drawLine(sage, pt(pose.frontKnee), pt(pose.frontAnkle), 12f * strokeFactor, StrokeCap.Round)
    drawLine(sage, pt(pose.shoulder), pt(pose.hip), 14f * strokeFactor, StrokeCap.Round)

    val bElbow = pose.backElbow ?: pose.frontElbow
    val bHand = pose.backHand ?: pose.frontHand
    drawLine(sage.copy(alpha = 0.7f), pt(pose.shoulder), pt(bElbow), 10f * strokeFactor, StrokeCap.Round)
    drawLine(sage.copy(alpha = 0.7f), pt(bElbow), pt(bHand), 10f * strokeFactor, StrokeCap.Round)

    drawLine(sage, pt(pose.shoulder), pt(pose.frontElbow), 10f * strokeFactor, StrokeCap.Round)
    drawLine(sage, pt(pose.frontElbow), pt(pose.frontHand), 10f * strokeFactor, StrokeCap.Round)

    drawCircle(color = accent, radius = 17f * strokeFactor, center = pt(pose.head))
}
