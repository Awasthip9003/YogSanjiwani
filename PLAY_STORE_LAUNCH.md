# Google Play Store Launch Guide — YogSanjeevani (योगसंजीवनी)

This guide covers every remaining step to publish **YogSanjeevani** on the Google Play Store using the automated GitHub Actions workflows already set up in this repository.

---

## 1. Automated Workflows Included

| Workflow | Purpose |
| :--- | :--- |
| [`.github/workflows/android-build.yml`](.github/workflows/android-build.yml) | Runs unit tests (`:app:testDebugUnitTest`) and builds a Debug APK on every push/PR (JDK 21). |
| [`.github/workflows/release-aab.yml`](.github/workflows/release-aab.yml) | Manually triggered (`workflow_dispatch`) to build a **signed Release `.aab` (App Bundle)** with R8 shrinking, resource shrinking, and ABI splits for Google Play. |

---

## 2. Generate Your Upload Keystore (One Time Only)

Run on your computer (with JDK installed) or in Termux if `keytool` is installed:

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias upload
```

> **IMPORTANT:** Keep `my-upload-key.jks` and your passwords backed up safely. Never commit `.jks` files to GitHub!

Encode the keystore to Base64 (copy the single-line output):

```bash
base64 -w 0 my-upload-key.jks
```

---

## 3. Add GitHub Secrets

Open **GitHub Repository → Settings → Secrets and variables → Actions → New repository secret** and add these 3 secrets:

1. `KEYSTORE_BASE64` — the Base64 output from step 2
2. `STORE_PASSWORD` — keystore password
3. `KEY_PASSWORD` — key password *(key alias must be `upload`)*

---

## 4. Build Your Signed Release `.aab`

1. Go to **GitHub → Actions → Release Signed AAB (Google Play) → Run workflow**.
2. Enter:
   - **`app_id`**: Your permanent unique Package ID (e.g. `com.awasthi.yogsanjeevani`) — **cannot be changed after first Play Store upload!**
   - **`version_code`**: `1` (increment for every Play Store update: `2`, `3`, ...)
   - **`version_name`**: `1.0.0`
3. When the workflow succeeds, download **`yogsanjeevani-release-aab-v1.0.0`** and upload the `.aab` file to **Google Play Console → Testing / Production → Create new release**.

---

## 5. Host Privacy Policy (Mandatory on Play Console)

1. Go to **GitHub Repository → Settings → Pages**.
2. Set Source to **Deploy from a branch** → `main` → `/ (root)` → **Save**.
3. Your hosted Privacy Policy URL will be:
   `https://awasthip9003.github.io/YogSanjiwani/PRIVACY_POLICY.html`
4. Paste that URL into **Play Console → App content → Privacy policy**.

---

## 6. Play Console Data Safety Form Answers

- **Does your app collect or share any user data types?** → **No** *(all personal data, health filters, metrics, and photos stay locally on-device).*
- **Does your app contain ads?** → **No**.
- **Target audience:** 13+ / General wellness audience (include Health/Fitness disclaimer).

---

## 7. Optional: Shrink `res/drawable` Size (22 MB → ~4–6 MB)

On a desktop machine with `cwebp` (or Android Studio → Right-click `res/drawable` → **Convert to WebP**):

- Convert non-animated PNG/JPG illustrations in `app/src/main/res/drawable/` to **WebP (quality 82–85)**.
- Keep `app/src/main/res/raw/*.gif` and Lottie JSON files untouched.
- With `bundle.abi.enableSplit = true` already enabled in `app/build.gradle.kts`, Play Store delivers only the matching CPU architecture from `sherpa-onnx.aar` to each phone.

---

## 8. Physical Device Testing Checklist Before Production

- [ ] Install and test the **release build** (with R8 enabled!) via **Internal Testing** on at least 2 real Android phones (ideally one older/low-RAM device).
- [ ] Verify Splash → Onboarding → Home → Plans → Progress → Profile → Player → Completion flows.
- [ ] Test **offline mode** (airplane mode) after voice pack download + Android TTS fallback before download.
- [ ] Test **Daily Yoga Reminder** notification + reboot persistence (`BOOT_COMPLETED`).
- [ ] Verify **Marathi, Hindi, and English** switching updates UI labels and voice instructions cleanly.
- [ ] Test custom photo picker & GIF picker (Android Photo Picker).

---

## 9. Suggested Play Store Listing Copy

- **App Name:** `योगसंजीवनी - Daily Yoga & Pranayama`
- **Short Description (EN, <80 chars):** `Daily Marathi, Hindi & English yoga, pranayama & offline voice coach.`
- **Short Description (MR, <80 chars):** `दररोज २० मिनिटे योग, प्राणायाम आणि ऑफलाईन मराठी आवाज मार्गदर्शन.`
