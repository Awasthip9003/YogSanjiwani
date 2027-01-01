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

// Universal body skeleton model for smooth pose-to-pose yoga animation.
data class YogaFigurePose(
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

data class YogaAnimStep(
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
    val pose: YogaFigurePose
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

data class YogaAnimRoutine(
    val id: String,
    val titleMr: String,
    val titleHi: String,
    val titleEn: String,
    val steps: List<YogaAnimStep>
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }
}

fun interpolateYogaPose(start: YogaFigurePose, end: YogaFigurePose, t: Float): YogaFigurePose {
    fun lerpPt(a: Offset, b: Offset) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
    return YogaFigurePose(
        head = lerpPt(start.head, end.head),
        shoulder = lerpPt(start.shoulder, end.shoulder),
        frontElbow = lerpPt(start.frontElbow, end.frontElbow),
        frontHand = lerpPt(start.frontHand, end.frontHand),
        backElbow = lerpPt(start.backElbow ?: start.frontElbow, end.backElbow ?: end.frontElbow),
        backHand = lerpPt(start.backHand ?: start.frontHand, end.backHand ?: end.frontHand),
        hip = lerpPt(start.hip, end.hip),
        frontKnee = lerpPt(start.frontKnee, end.frontKnee),
        frontAnkle = lerpPt(start.frontAnkle, end.frontAnkle),
        backKnee = lerpPt(start.backKnee ?: start.frontKnee, end.backKnee ?: end.frontKnee),
        backAnkle = lerpPt(start.backAnkle ?: start.frontAnkle, end.backAnkle ?: end.frontAnkle),
        breathRadiusScale = start.breathRadiusScale + (end.breathRadiusScale - start.breathRadiusScale) * t
    )
}

object YogaPosePreviewRepository {
    val surya = YogaAnimRoutine(
        id = "surya",
        titleMr = "सूर्यनमस्कार (१२ पायऱ्या)",
        titleHi = "सूर्यनमस्कार (12 चरण)",
        titleEn = "Surya Namaskar (12 Steps)",
        steps = listOf(
            YogaAnimStep("१. प्रणामासन", "१. प्रणामासन", "1. Pranamasana", "पाय जोडून सरळ उभे राहा आणि छातीसमोर नमस्कार करा.", "पैर जोड़कर सीधे खड़े हों और नमस्कार करें।", "Stand tall with palms together at chest.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                YogaFigurePose(Offset(0.50f, 0.22f), Offset(0.50f, 0.32f), Offset(0.54f, 0.44f), Offset(0.58f, 0.36f), hip = Offset(0.50f, 0.54f), frontKnee = Offset(0.50f, 0.72f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 0.8f)),
            YogaAnimStep("२. हस्तउत्तानासन", "२. हस्तउत्तानासन", "2. Hasta Uttanasana", "दोन्ही हात कानाला लागून वर न्या आणि किंचित मागे झुका.", "दोनों हाथ ऊपर उठाकर हल्का पीछे झुकें।", "Raise arms up and gently arch back.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                YogaFigurePose(Offset(0.45f, 0.24f), Offset(0.47f, 0.33f), Offset(0.41f, 0.21f), Offset(0.36f, 0.11f), hip = Offset(0.52f, 0.54f), frontKnee = Offset(0.51f, 0.72f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 1.3f)),
            YogaAnimStep("३. पादहस्तासन", "३. पादहस्तासन", "3. Padahastasana", "पुढे वाकून तळहात पायांच्या शेजारी टेकवा.", "आगे झुककर हथेलियां पैरों के पास रखें।", "Fold forward and place palms near feet.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                YogaFigurePose(Offset(0.58f, 0.68f), Offset(0.57f, 0.60f), Offset(0.56f, 0.74f), Offset(0.55f, 0.88f), hip = Offset(0.48f, 0.52f), frontKnee = Offset(0.49f, 0.70f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 0.8f)),
            YogaAnimStep("४. अश्वसंचालनासन", "४. अश्वसंचालनासन", "4. Ashwa Sanchalanasana", "एक पाय मागे न्या, पुढचा पाय दुमडा आणि वर पहा.", "एक पैर पीछे ले जाएं, सामने वाला मोड़ें और ऊपर देखें।", "Step one leg back, bend front knee, look up.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                YogaFigurePose(Offset(0.68f, 0.46f), Offset(0.64f, 0.55f), Offset(0.64f, 0.72f), Offset(0.64f, 0.88f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.66f, 0.68f), frontAnkle = Offset(0.66f, 0.88f), backKnee = Offset(0.35f, 0.86f), backAnkle = Offset(0.20f, 0.88f), breathRadiusScale = 1.25f)),
            YogaAnimStep("५. पर्वतासन", "५. पर्वतासन", "5. Parvatasana", "दोन्ही पाय मागे नेऊन कंबर उंच उचला.", "दोनों पैर पीछे ले जाकर कूल्हे ऊपर उठाएं।", "Lift hips up into an inverted V.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                YogaFigurePose(Offset(0.62f, 0.62f), Offset(0.66f, 0.68f), Offset(0.73f, 0.78f), Offset(0.78f, 0.88f), hip = Offset(0.50f, 0.45f), frontKnee = Offset(0.36f, 0.67f), frontAnkle = Offset(0.24f, 0.88f), breathRadiusScale = 0.85f)),
            YogaAnimStep("६. अष्टांग नमस्कार", "६. अष्टांग नमस्कार", "6. Ashtanga Namaskara", "गुडघे, छाती आणि हनुवटी जमिनीला टेकवा.", "घुटने, छाती और ठुड्डी जमीन से लगाएं।", "Lower knees, chest, and chin to the floor.", "श्वास रोखून धरा", "सांस रोकें", "Hold breath", 3,
                YogaFigurePose(Offset(0.76f, 0.83f), Offset(0.68f, 0.85f), Offset(0.64f, 0.76f), Offset(0.68f, 0.88f), hip = Offset(0.50f, 0.74f), frontKnee = Offset(0.38f, 0.87f), frontAnkle = Offset(0.22f, 0.88f), breathRadiusScale = 0.9f)),
            YogaAnimStep("७. भुजंगासन", "७. भुजंगासन", "7. Bhujangasana", "छाती वर उचला आणि वर पहा.", "छाती ऊपर उठाएं और ऊपर देखें।", "Lift chest up and look forward/up.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                YogaFigurePose(Offset(0.75f, 0.48f), Offset(0.70f, 0.58f), Offset(0.70f, 0.73f), Offset(0.71f, 0.88f), hip = Offset(0.48f, 0.85f), frontKnee = Offset(0.33f, 0.86f), frontAnkle = Offset(0.18f, 0.88f), breathRadiusScale = 1.3f)),
            YogaAnimStep("८. पर्वतासन", "८. पर्वतासन", "8. Parvatasana", "पुन्हा कंबर वर उचलून टाचा जमिनीकडे दाबा.", "फिर से कूल्हे ऊपर उठाएं।", "Lift hips back into inverted V.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                YogaFigurePose(Offset(0.62f, 0.62f), Offset(0.66f, 0.68f), Offset(0.73f, 0.78f), Offset(0.78f, 0.88f), hip = Offset(0.50f, 0.45f), frontKnee = Offset(0.36f, 0.67f), frontAnkle = Offset(0.24f, 0.88f), breathRadiusScale = 0.85f)),
            YogaAnimStep("९. अश्वसंचालनासन", "९. अश्वसंचालनासन", "9. Ashwa Sanchalanasana", "दुसरा पाय पुढे आणा आणि वर पहा.", "दूसरा पैर आगे लाएं और ऊपर देखें।", "Bring other foot forward and look up.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                YogaFigurePose(Offset(0.68f, 0.46f), Offset(0.64f, 0.55f), Offset(0.64f, 0.72f), Offset(0.64f, 0.88f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.66f, 0.68f), frontAnkle = Offset(0.66f, 0.88f), backKnee = Offset(0.35f, 0.86f), backAnkle = Offset(0.20f, 0.88f), breathRadiusScale = 1.25f)),
            YogaAnimStep("१०. पादहस्तासन", "१०. पादहस्तासन", "10. Padahastasana", "दोन्ही पाय जवळ आणून पुढे झुका.", "दोनों पैरों को पास लाकर आगे झुकें।", "Bring feet together and fold forward.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                YogaFigurePose(Offset(0.58f, 0.68f), Offset(0.57f, 0.60f), Offset(0.56f, 0.74f), Offset(0.55f, 0.88f), hip = Offset(0.48f, 0.52f), frontKnee = Offset(0.49f, 0.70f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 0.8f)),
            YogaAnimStep("११. हस्तउत्तानासन", "११. हस्तउत्तानासन", "11. Hasta Uttanasana", "श्वास घेत हात वर नेऊन शरीर ताणा.", "सांस लेते हुए हाथ ऊपर उठाएं।", "Inhale and stretch arms up.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                YogaFigurePose(Offset(0.45f, 0.24f), Offset(0.47f, 0.33f), Offset(0.41f, 0.21f), Offset(0.36f, 0.11f), hip = Offset(0.52f, 0.54f), frontKnee = Offset(0.51f, 0.72f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 1.3f)),
            YogaAnimStep("१२. प्रणामासन", "१२. प्रणामासन", "12. Pranamasana", "हात खाली आणून नमस्कार मुद्रेत शांत उभे राहा.", "हाथ नीचे लाकर नमस्कार मुद्रा में खड़े रहें।", "Return to prayer pose.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 3,
                YogaFigurePose(Offset(0.50f, 0.22f), Offset(0.50f, 0.32f), Offset(0.54f, 0.44f), Offset(0.58f, 0.36f), hip = Offset(0.50f, 0.54f), frontKnee = Offset(0.50f, 0.72f), frontAnkle = Offset(0.50f, 0.88f), breathRadiusScale = 0.9f))
        )
    )

    val tadasana = YogaAnimRoutine(
        id = "tadasana",
        titleMr = "ताडासन",
        titleHi = "ताड़ासन",
        titleEn = "Tadasana",
        steps = listOf(
            YogaAnimStep("पायरी १: समस्थिती", "चरण 1: समस्थिति", "Step 1: Steady stance", "दोन्ही पाय जोडून ताठ उभे राहा.", "दोनों पैर जोड़कर सीधे खड़े हों।", "Stand tall with feet together.", "नैसर्गिक श्वास", "सामान्य सांस", "Natural breath", 3,
                YogaFigurePose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.44f, 0.46f), Offset(0.43f, 0.58f), backElbow = Offset(0.56f, 0.46f), backHand = Offset(0.57f, 0.58f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.52f, 0.72f), backAnkle = Offset(0.52f, 0.88f), breathRadiusScale = 0.85f)),
            YogaAnimStep("पायरी २: हात समोर", "चरण 2: हाथ सामने", "Step 2: Arms forward", "हात खांद्यांच्या पातळीवर आणा.", "हाथ कंधों की ऊंचाई पर लाएं।", "Bring arms to shoulder level.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                YogaFigurePose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.36f, 0.33f), Offset(0.26f, 0.33f), backElbow = Offset(0.64f, 0.33f), backHand = Offset(0.74f, 0.33f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.52f, 0.72f), backAnkle = Offset(0.52f, 0.88f), breathRadiusScale = 1.1f)),
            YogaAnimStep("पायरी ३: पूर्ण ताडासन", "चरण 3: पूर्ण ताड़ासन", "Step 3: Full stretch", "हात वर ताणा आणि टाच उचला.", "हाथ ऊपर खींचें और एड़ियां उठाएं।", "Stretch arms up and lift heels.", "दीर्घ श्वास घ्या", "गहरी सांस लें", "Deep breath", 4,
                YogaFigurePose(Offset(0.50f, 0.19f), Offset(0.50f, 0.29f), Offset(0.46f, 0.18f), Offset(0.48f, 0.08f), backElbow = Offset(0.54f, 0.18f), backHand = Offset(0.52f, 0.08f), hip = Offset(0.50f, 0.51f), frontKnee = Offset(0.48f, 0.68f), frontAnkle = Offset(0.48f, 0.83f), backKnee = Offset(0.52f, 0.68f), backAnkle = Offset(0.52f, 0.83f), breathRadiusScale = 1.35f))
        )
    )

    val vrikshasana = YogaAnimRoutine(
        id = "vrikshasana",
        titleMr = "वृक्षासन",
        titleHi = "वृक्षासन",
        titleEn = "Vrikshasana",
        steps = listOf(
            YogaAnimStep("पायरी १: संतुलन तयारी", "चरण 1: संतुलन तैयारी", "Step 1: Prepare balance", "एका पायावर स्थिर उभे राहा.", "एक पैर पर स्थिर खड़े हों।", "Stand steady on one leg.", "शांत श्वास", "शांत सांस", "Calm breath", 3,
                YogaFigurePose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.44f, 0.46f), Offset(0.43f, 0.58f), backElbow = Offset(0.56f, 0.46f), backHand = Offset(0.57f, 0.58f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.54f, 0.70f), backAnkle = Offset(0.54f, 0.84f), breathRadiusScale = 0.9f)),
            YogaAnimStep("पायरी २: पाय मांडीवर", "चरण 2: पैर जांघ पर", "Step 2: Foot on thigh", "दुसरा पाय मांडीवर टेकवा.", "दूसरा पैर जांघ पर रखें।", "Place the other foot on thigh.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                YogaFigurePose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.44f, 0.43f), Offset(0.50f, 0.38f), backElbow = Offset(0.56f, 0.43f), backHand = Offset(0.50f, 0.38f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.64f, 0.64f), backAnkle = Offset(0.49f, 0.64f), breathRadiusScale = 1.1f)),
            YogaAnimStep("पायरी ३: नमस्कार मुद्रा", "चरण 3: नमस्कार मुद्रा", "Step 3: Prayer pose up", "हात वर जोडून संतुलन ठेवा.", "हाथ ऊपर जोड़कर संतुलन रखें।", "Join hands above and hold balance.", "संथ श्वास", "धीमी सांस", "Slow breath", 4,
                YogaFigurePose(Offset(0.50f, 0.23f), Offset(0.50f, 0.33f), Offset(0.45f, 0.20f), Offset(0.50f, 0.10f), backElbow = Offset(0.55f, 0.20f), backHand = Offset(0.50f, 0.10f), hip = Offset(0.50f, 0.55f), frontKnee = Offset(0.48f, 0.72f), frontAnkle = Offset(0.48f, 0.88f), backKnee = Offset(0.64f, 0.64f), backAnkle = Offset(0.49f, 0.64f), breathRadiusScale = 1.3f))
        )
    )

    val bhujangasana = YogaAnimRoutine(
        id = "bhujangasana",
        titleMr = "भुजंगासन",
        titleHi = "भुजंगासन",
        titleEn = "Bhujangasana",
        steps = listOf(
            YogaAnimStep("पायरी १: आरंभ", "चरण 1: प्रारंभ", "Step 1: Start", "पोटावर सरळ झोपा.", "पेट के बल सीधे लेटें।", "Lie down on your belly.", "नैसर्गिक श्वास", "सामान्य सांस", "Natural breath", 3,
                YogaFigurePose(Offset(0.78f, 0.72f), Offset(0.68f, 0.74f), Offset(0.62f, 0.82f), Offset(0.58f, 0.88f), hip = Offset(0.48f, 0.80f), frontKnee = Offset(0.33f, 0.84f), frontAnkle = Offset(0.18f, 0.88f), breathRadiusScale = 0.85f)),
            YogaAnimStep("पायरी २: छाती उचला", "चरण 2: छाती उठाएं", "Step 2: Lift chest", "हातांवर आधार देत छाती हळूहळू उचला.", "हाथों के सहारे छाती धीरे उठाएं।", "Gently lift chest with hand support.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 3,
                YogaFigurePose(Offset(0.75f, 0.58f), Offset(0.70f, 0.64f), Offset(0.68f, 0.76f), Offset(0.68f, 0.88f), hip = Offset(0.48f, 0.82f), frontKnee = Offset(0.33f, 0.85f), frontAnkle = Offset(0.18f, 0.88f), breathRadiusScale = 1.15f)),
            YogaAnimStep("पायरी ३: पूर्ण भुजंगासन", "चरण 3: पूर्ण भुजंगासन", "Step 3: Full cobra", "छाती नीट उचला आणि शांत रहा.", "छाती अच्छे से उठाएं और शांत रहें।", "Lift chest comfortably and hold.", "श्वास सोडा", "सांस छोड़ें", "Exhale", 4,
                YogaFigurePose(Offset(0.75f, 0.48f), Offset(0.70f, 0.58f), Offset(0.70f, 0.73f), Offset(0.71f, 0.88f), hip = Offset(0.48f, 0.85f), frontKnee = Offset(0.33f, 0.86f), frontAnkle = Offset(0.18f, 0.88f), breathRadiusScale = 1.3f))
        )
    )

    val anulomVilom = YogaAnimRoutine(
        id = "pranayama",
        titleMr = "अनुलोम-विलोम",
        titleHi = "अनुलोम-विलोम",
        titleEn = "Anulom Vilom",
        steps = listOf(
            YogaAnimStep("पायरी १: सुखासन", "चरण 1: सुखासन", "Step 1: Seated pose", "मांडी घालून ताठ बसा.", "पालथी मारकर सीधे बैठें।", "Sit cross-legged with straight spine.", "तयारी", "तैयारी", "Prepare", 3,
                YogaFigurePose(Offset(0.50f, 0.28f), Offset(0.50f, 0.40f), Offset(0.36f, 0.56f), Offset(0.30f, 0.72f), backElbow = Offset(0.64f, 0.56f), backHand = Offset(0.70f, 0.72f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.30f, 0.78f), frontAnkle = Offset(0.52f, 0.82f), backKnee = Offset(0.70f, 0.78f), backAnkle = Offset(0.48f, 0.82f), breathRadiusScale = 0.85f)),
            YogaAnimStep("पायरी २: डावीकडून श्वास", "चरण 2: बाईं ओर से सांस", "Step 2: Inhale left", "डाव्या नाकपुडीने श्वास घ्या.", "बाईं नासिका से सांस लें।", "Inhale through left nostril.", "श्वास आत घ्या", "सांस अंदर लें", "Inhale", 4,
                YogaFigurePose(Offset(0.50f, 0.28f), Offset(0.50f, 0.40f), Offset(0.36f, 0.56f), Offset(0.30f, 0.72f), backElbow = Offset(0.63f, 0.46f), backHand = Offset(0.52f, 0.30f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.30f, 0.78f), frontAnkle = Offset(0.52f, 0.82f), backKnee = Offset(0.70f, 0.78f), backAnkle = Offset(0.48f, 0.82f), breathRadiusScale = 1.45f)),
            YogaAnimStep("पायरी ३: उजवीकडून श्वास सोडा", "चरण 3: दाईं ओर से छोड़ें", "Step 3: Exhale right", "उजव्या नाकपुडीने श्वास सोडा.", "दाईं नासिका से सांस छोड़ें।", "Exhale through right nostril.", "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale", 4,
                YogaFigurePose(Offset(0.50f, 0.28f), Offset(0.50f, 0.40f), Offset(0.36f, 0.56f), Offset(0.30f, 0.72f), backElbow = Offset(0.62f, 0.45f), backHand = Offset(0.49f, 0.30f), hip = Offset(0.50f, 0.68f), frontKnee = Offset(0.30f, 0.78f), frontAnkle = Offset(0.52f, 0.82f), backKnee = Offset(0.70f, 0.78f), backAnkle = Offset(0.48f, 0.82f), breathRadiusScale = 0.80f))
        )
    )

    fun forId(id: String): YogaAnimRoutine? = when (id.lowercase()) {
        "surya", "suryanamaskar", "surya_namaskar" -> surya
        "tadasana" -> tadasana
        "vrikshasana", "tree" -> vrikshasana
        "bhujangasana", "cobra" -> bhujangasana
        "pranayama", "anulom_vilom", "anulom-vilom", "breathing" -> anulomVilom
        else -> null
    }
}

@Composable
fun MiniLoopingYogaPreview(
    routine: YogaAnimRoutine,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    var stepIdx by remember(routine.id) { mutableIntStateOf(0) }
    var prevIdx by remember(routine.id) { mutableIntStateOf(0) }

    LaunchedEffect(routine.id) {
        while (true) {
            delay(1800L)
            prevIdx = stepIdx
            stepIdx = (stepIdx + 1) % routine.steps.size
        }
    }

    val anim = remember(routine.id) { Animatable(1f) }
    LaunchedEffect(stepIdx, routine.id) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }

    val currentPose = remember(stepIdx, anim.value, routine.id) {
        interpolateYogaPose(routine.steps[prevIdx].pose, routine.steps[stepIdx].pose, anim.value)
    }

    Canvas(modifier = modifier) {
        drawUniversalYogaFigure(currentPose, isMini = true, sage = c.primary, accent = c.peach)
    }
}

@Composable
fun UniversalYogaRoutinePlayer(
    routine: YogaAnimRoutine,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    showControls: Boolean = true
) {
    val c = yogColors
    var currentIndex by remember(routine.id) { mutableIntStateOf(0) }
    var previousIndex by remember(routine.id) { mutableIntStateOf(0) }
    var isPlaying by remember(routine.id, autoPlay) { mutableStateOf(autoPlay) }
    val activeStep = routine.steps[currentIndex]

    LaunchedEffect(isPlaying, currentIndex, routine.id) {
        if (isPlaying) {
            delay(activeStep.durationSec * 1000L)
            previousIndex = currentIndex
            currentIndex = (currentIndex + 1) % routine.steps.size
        }
    }

    val transition = remember(routine.id) { Animatable(1f) }
    LaunchedEffect(currentIndex, routine.id) {
        transition.snapTo(0f)
        transition.animateTo(1f, tween(durationMillis = 1000, easing = FastOutSlowInEasing))
    }

    val pose = remember(currentIndex, transition.value, routine.id) {
        interpolateYogaPose(routine.steps[previousIndex].pose, activeStep.pose, transition.value)
    }

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        LinearProgressIndicator(
            progress = { (currentIndex + 1f) / routine.steps.size },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
            color = c.primary,
            trackColor = c.primary.copy(alpha = 0.12f)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth().height(290.dp), shape = RoundedCornerShape(26.dp), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
            Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.bg, c.primary.copy(alpha = 0.08f))))) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawUniversalYogaFigure(pose, isMini = false, sage = c.primary, accent = c.peach)
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(activeStep.title(language), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.primary, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(6.dp))
        Surface(shape = RoundedCornerShape(12.dp), color = c.cardElevated) {
            Text("🌬️ ${activeStep.breath(language)}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.peach, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(activeStep.instruction(language), fontSize = 14.sp, color = c.inkPrimary, textAlign = TextAlign.Center, lineHeight = 20.sp, modifier = Modifier.padding(horizontal = 8.dp))
        if (showControls) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                IconButton(onClick = { previousIndex = currentIndex; currentIndex = if (currentIndex == 0) routine.steps.lastIndex else currentIndex - 1 }, modifier = Modifier.size(48.dp).background(c.cardElevated, CircleShape)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = c.primary)
                }
                Button(onClick = { isPlaying = !isPlaying }, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = c.peach), modifier = Modifier.size(58.dp), contentPadding = PaddingValues(0.dp)) {
                    Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = if (isPlaying) "Pause" else "Play", tint = Color.White)
                }
                IconButton(onClick = { previousIndex = currentIndex; currentIndex = (currentIndex + 1) % routine.steps.size }, modifier = Modifier.size(48.dp).background(c.cardElevated, CircleShape)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = c.primary)
                }
            }
        }
    }
}

private fun DrawScope.drawUniversalYogaFigure(pose: YogaFigurePose, isMini: Boolean, sage: Color, accent: Color) {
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
