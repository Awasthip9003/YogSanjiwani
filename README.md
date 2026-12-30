# योगसंजीवनी (YogSanjeevani)

**योगसंजीवनी** हे दररोजच्या योग, प्राणायाम आणि ध्यानधारणेसाठी तयार केलेले आधुनिक **Native Android** अॅप आहे (**Kotlin + Jetpack Compose + Material 3**). हे अॅप **मराठी, हिंदी आणि इंग्रजी** भाषांमध्ये उपलब्ध असून ऑफलाइन आवाज मार्गदर्शनासह (Offline Neural TTS) कार्य करते.

> A native Android daily yoga, pranayama, and guided meditation app built with Kotlin and Jetpack Compose, supporting Marathi (`mr`), Hindi (`hi`), and English (`en`) with offline voice coaching.

---

## मुख्य वैशिष्ट्ये (Key Features)

- **आचार्या अनन्या (Human Instructor Stage):** प्रत्येक आसनाच्या स्टेप १ → स्टेप २ → स्टेप ३ नुसार नैसर्गिक योग शिक्षिकेचे दृश्य मार्गदर्शन.
- **Auto-Loop GIF कंटेनर:** प्रत्येक योगासन कार्डवर आणि स्टेप-बाय-स्टेप प्लेयरवर आपोआप लूपमध्ये चालणारे अ‍ॅनिमेटेड GIF (`Coil GIF`), मराठी सूचना आणि काउंटडाउन टायमरसह.
- **सलग आवाज मार्गदर्शन (Continuous Voice Guide):**
  - स्टेप बदलताना आणि विश्रांतीच्या वेळी आपोआप आवाज सूचना.
  - **Sherpa-ONNX** ऑफलाइन न्यूरल TTS (`प्रियम्वदा` / `रोहन`) + Android TTS फॉलबॅक.
- **ध्यान संगीत व ध्वनी:** 136.1 Hz `OM_DRONE`, मंदिर घंटा (Temple Bell) आणि प्राणायाम श्वास संकेत.
- **दैनिक दिनचर्या आणि टास्क रांग (Task Queue):** एकामागून एक चालणारे योगासनांचे सत्र, कस्टम प्रॅक्टिस बिल्डर आणि वैयक्तिकृत योजना (Personalized Plans).
- **प्रगती आणि स्मरणपत्रे:** सराव प्रगती ट्रॅकिंग (`ProgressScreen`), `DataStore` सेव्हिंग आणि दैनंदिन नोटिफिकेशन रिमाइंडर्स (`YogaReminderScheduler`).
- **३ भाषा समर्थन:** मराठी (`mr`), हिंदी (`hi`) आणि इंग्रजी (`en`).

---

## तंत्रज्ञान (Tech Stack)

| घटक | वापरलेले तंत्रज्ञान |
| :--- | :--- |
| Language & UI | Kotlin, Jetpack Compose, Material Design 3 |
| Architecture | MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`) |
| Persistence | Jetpack DataStore Preferences |
| Media & Animation | Coil `2.7.0` (`coil-compose`, `coil-gif`), Lottie Compose |
| Offline Voice TTS | Sherpa-ONNX Android AAR (`1.13.8`, static ONNX Runtime) |
| Compression | Apache Commons Compress (`.tar.bz2` voice pack extraction) |

---

## प्रोजेक्ट रचना (Project Structure)

```text
app/
├── build.gradle.kts                      # App dependencies & auto-download for sherpa-onnx.aar
├── libs/
│   ├── sherpa-onnx.aar                   # Sherpa-ONNX offline TTS native library (auto-downloaded if missing)
│   └── README.md                         # Direct AAR download link & SHA-256 checksum
└── src/main/
    ├── java/com/example/
    │   ├── MainActivity.kt               # Entry point & screen navigation
    │   ├── audio/                        # Sherpa-ONNX TTS, MarathiVoiceGuide, Om Drone & audio focus
    │   ├── data/                         # Routines, PoseVisualSteps, Localization, DataStore prefs
    │   ├── reminder/                     # Alarm & boot receivers for daily reminders
    │   └── ui/
    │       ├── YogaViewModel.kt          # Session timer, step sync & continuous voice logic
    │       ├── components/               # NaturalHumanInstructorStage, AutoLoopYogaGifContainer, sheets
    │       ├── screens/                  # Splash, Onboarding, Home, Plans, Player, Progress, Profile, Completion
    │       └── theme/                    # Material 3 colors, typography & shapes
    └── res/
        ├── drawable/                     # Instructor studio frames & pose visual sequences
        └── raw/                          # Bundled looping yoga GIFs & Lottie JSON animations
```

---

## बिल्ड आणि रन कसे करावे (Build & Run)

### आवश्यकता (Prerequisites)
- **Android Studio** (JDK 11+ / latest Gradle toolchain)
- Android `minSdk = 24`

### 1. प्रोजेक्ट क्लोन करा
```bash
git clone <your-repo-url>
cd <your-repo-folder>
```

### 2. `sherpa-onnx.aar` सेटअप
`app/libs/sherpa-onnx.aar` ही फाईल GitHub वर नसल्यास, Gradle sync/build दरम्यान **`app/build.gradle.kts` ती आपोआप डाउनलोड करून SHA-256 पडताळणी करते.**

तुम्हाला मॅन्युअली डाउनलोड करायचे असल्यास:
- **Official Docs:** https://k2-fsa.github.io/sherpa/onnx/index.html
- **Direct Download (`1.13.8`, ~36.6 MB):**  
  https://huggingface.co/csukuangfj2/sherpa-onnx-libs/resolve/main/android/aar/1.13.8/sherpa-onnx-static-link-onnxruntime-1.13.8.aar
- **Save as:** `app/libs/sherpa-onnx.aar`
- **SHA-256:** `0dca55c15b73ddfe1e36a9f969b413ec357f94984344a51278595e29aa05fbd8`

*(तपशील `app/libs/README.md` मध्येही दिला आहे.)*

### 3. Debug APK बिल्ड करा
```bash
./gradlew :app:assembleDebug
```

---

## GitHub Actions व CI बद्दल नोंद

- या प्रोजेक्टमध्ये `app/libs/sherpa-onnx.aar` चे ऑटो-डाउनलोड लॉजिक जोडलेले असल्याने बायनरी `.aar` फाईल रिपॉझिटरीमध्ये नसली तरी Android Studio/Gradle बिल्ड यशस्वीरीत्या पूर्ण होतो.
- नेटिव्ह **Kotlin/Gradle Android** अॅपसाठी [`.github/workflows/android-build.yml`](.github/workflows/android-build.yml) वर्कफ्लो जोडलेला आहे जो `:app:testDebugUnitTest` आणि `:app:assembleDebug` चालवतो.
- रूट मधील जुना `build-signed-apk-v2.yml` हा **Web/Capacitor** प्रोजेक्टसाठीचा नमुना वर्कफ्लो होता; नेटिव्ह अॅपसाठी तो वापरू नका.
- API कीज आणि कीस्टोअर पासवर्ड कधीही कोडमध्ये किंवा GitHub वर थेट ठेवू नका (`.env` / GitHub Secrets वापरा).
