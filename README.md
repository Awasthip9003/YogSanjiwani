# YogSanjeevani

**YogSanjeevani** is a modern **native Android** app for daily yoga, pranayama, and guided meditation, built with **Kotlin + Jetpack Compose + Material 3**. The app supports **Marathi, Hindi, and English** and includes offline voice guidance.

## Key Features

- **Guided Yoga Sessions:** Step-by-step yoga routines with clear pose instructions, timers, and a structured practice flow.
- **Animated Instructor Experience:** A visual instructor stage and animated pose guidance, including auto-looping GIF pose visuals and animated asana step cards.
- **Continuous Voice Guidance:** Automatic voice cues during pose transitions and rest periods.
  - Offline neural TTS via **Sherpa-ONNX** (`Priyamvada` / `Rohan` voice packs for Marathi/Hindi).
  - Android Text-to-Speech fallback (including English `en-IN` support).
- **Meditation Audio:** Meditation sound support including a 136.1 Hz OM drone, temple bell, and breathing cues.
- **Daily Routine and Practice Planning:** Daily routine flow, task queue-style session progression, custom practice builder, and personalized plans.
- **Progress Tracking and Reminders:** Practice progress tracking, local persistence with DataStore, and daily reminder notifications.
- **Multi-language Support:** Marathi (`mr`), Hindi (`hi`), and English (`en`).

## Download the Latest APK

The newest debug APK is published automatically through GitHub Releases after each successful build on the `main` branch.

- **[Download YogSanjeevani Latest APK](https://github.com/Awasthip9003/YogSanjiwani/releases/tag/latest)**
- [Open the Latest APK Release Page](https://github.com/Awasthip9003/YogSanjiwani/releases/latest)
- [View GitHub Actions Build History](https://github.com/Awasthip9003/YogSanjiwani/actions)

## Tech Stack

| Area | Technology |
|---|---|
| Language & UI | Kotlin, Jetpack Compose, Material Design 3 |
| Architecture | MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`) |
| Persistence | Jetpack DataStore Preferences |
| Media & Animation | Coil 2.7.0 (`coil-compose`, `coil-gif`), Lottie Compose |
| Offline Voice TTS | Sherpa-ONNX Android AAR (`1.13.8`, static ONNX Runtime) |
| Archive Extraction | Apache Commons Compress (`.tar.bz2` voice pack extraction) |

## Project Structure

```text
app/
├── build.gradle.kts                      # App dependencies & auto-download for sherpa-onnx.aar
├── libs/
│   ├── sherpa-onnx.aar                   # Sherpa-ONNX offline TTS library (auto-downloaded if missing)
│   └── README.md                         # Direct AAR download link & SHA-256 checksum
└── src/main/
    ├── java/com/example/
    │   ├── MainActivity.kt               # App entry point and navigation
    │   ├── audio/                        # Sherpa-ONNX TTS, voice guide, audio focus, meditation audio
    │   ├── data/                         # Routines, pose visuals, localization, DataStore preferences
    │   ├── reminder/                     # Alarm/boot receivers for daily reminders
    │   └── ui/
    │       ├── YogaViewModel.kt          # Session state, timers, voice and playback coordination
    │       ├── components/               # Reusable UI components (instructor stage, GIF container, cards, sheets)
    │       ├── screens/                  # Splash, onboarding, home, plans, player, progress, profile, completion
    │       └── theme/                    # Material 3 colors, typography, and theme setup
    └── res/
        ├── drawable/                     # Pose visuals and instructor assets
        ├── font/                         # Devanagari font resources
        └── raw/                          # Bundled GIF/Lottie animation assets
```

## Build and Run

### Prerequisites

- **Android Studio** (latest stable recommended)
- **JDK 11+** (or the JDK configured for your Android Gradle setup)
- Android `minSdk = 24`

### 1. Clone the Repository

```bash
git clone <your-repo-url>
cd <your-repo-folder>
```

### 2. Sherpa-ONNX AAR Setup

`app/libs/sherpa-onnx.aar` is not stored in the repository. During Gradle sync/build, `app/build.gradle.kts` automatically downloads the required AAR and verifies its SHA-256 checksum.

If you prefer to download it manually:

- **Official docs:** https://k2-fsa.github.io/sherpa/onnx/index.html
- **Direct download (`1.13.8`, ~36.6 MB):**  
  https://huggingface.co/csukuangfj2/sherpa-onnx-libs/resolve/main/android/aar/1.13.8/sherpa-onnx-static-link-onnxruntime-1.13.8.aar
- **Save as:** `app/libs/sherpa-onnx.aar`
- **SHA-256:** `0dca55c15b73ddfe1e36a9f969b413ec357f94984344a51278595e29aa05fbd8`

See `app/libs/README.md` for details.

### 3. Build a Debug APK

```bash
./gradlew :app:assembleDebug
```

### 4. Run Unit Tests (Optional)

```bash
./gradlew :app:testDebugUnitTest
```

## CI / GitHub Actions

- [`.github/workflows/android-build.yml`](.github/workflows/android-build.yml) runs unit tests and assembles the debug APK for the native Android app.
- [`.github/workflows/release-aab.yml`](.github/workflows/release-aab.yml) is available for release AAB builds (requires the appropriate signing secrets/configuration).
- `build-signed-apk-v2.yml` in the repository root is a legacy sample workflow intended for a web/Capacitor-style project and should not be used for this native Android app.

## Notes

- Do not commit API keys, keystore files, or passwords to the repository. Use environment variables or GitHub Secrets.
- The first use of Sherpa-ONNX neural voices may require downloading the selected voice model pack on the device.

## Related Documents

- [Privacy Policy](PRIVACY_POLICY.md)
- [Play Store Launch Notes](PLAY_STORE_LAUNCH.md)
