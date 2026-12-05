# BiteBuddy for Android

A local-first Android app where a small avocado buddy reacts to your meal schedule. Log breakfast, lunch and dinner on time and Buddy is happy; miss a window and he gets sad — gently, with no lost XP or streak removed mid-day.

The sleep tracking from the earlier concept is **removed**. There is no sleep permission, no screen-time access and no bedtime logic. Buddy is driven only by meal times and check-ins.

![BiteBuddy Today screen](docs/screenshots/today.png)

---

## Status

This is the **foundation** (v0.1.0): a real Android project that builds, runs and persists data locally.

Implemented:

- Jetpack Compose UI, custom BiteBuddy theme and fonts (Baloo 2 + Nunito).
- A hand-drawn Compose **buddy** with four faces: content, happy, waiting, sad. Animated bob, blink, sparkles.
- Three daily meals (breakfast, lunch, dinner) with editable times.
- Tap **Ate it** to log a meal. On-time = up to 30 minutes after the planned time (+10 XP); late is still allowed (+5 XP).
- Mood logic based entirely on the meal windows:
  - all meals on time → **Proud**
  - a meal logged → **Happy**
  - a window is open → **Waiting**
  - a window passed → **Sad**
- XP, level and a consecutive-day streak (all three meals logged).
- Seven-day rhythm strip.
- Four tabs: **Today**, **Plan**, **Buddy**, **Me**.
- Local persistence with DataStore + Kotlin Serialization.
- Unit tests for the buddy engine (12 tests).
- **No internet permission, no account, no backend.**

Not in this foundation yet:

- Onboarding / first-run name prompt (name can be set in **Me**).
- Recipes or meal suggestions.
- Notifications/reminders. This is the biggest gap to the full "Pou" loop and is the next recommended prompt.
- Light/dark theme toggle (the brand cream theme is fixed for now).

See [`PLAN.md`](PLAN.md) for the Friday scope, estimates and the prompt-by-prompt roadmap.

---

## Build and run

Requirements:

- JDK 21
- Android SDK **36** (`platforms;android-36`, `build-tools;36.0.0`)
- Android Studio (recommended) or the Gradle wrapper

```bash
# macOS / Linux
./gradlew :app:assembleDebug

# Windows
gradlew.bat :app:assembleDebug
```

APK:

```
app/build/outputs/apk/debug/app-debug.apk
```

Install on a running emulator or USB device:

```bash
./gradlew :app:installDebug
```

Open the project in Android Studio and press **Run** if you prefer.

### Emulator

#### Already set up on this PC

The emulator, Android 36 image and an AVD are installed. Double-click **`run-bitebuddy.cmd`**, or run:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd BiteBuddy_Pixel_8_API_36 -gpu swiftshader_indirect
```

BiteBuddy is already installed in that AVD — open it from the app drawer. If you need to install the APK again:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r "app\build\outputs\apk\debug\app-debug.apk"
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am start -n com.bitebuddy.app/.MainActivity
```

Stop the emulator with:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" emu kill
```

The first Compose launch on a cold emulator can take several seconds; wait for the splash to finish.

#### On another machine

Use **Android Studio → Device Manager → Pixel 8 (or similar) → API 36, Google APIs, x86_64**. Enable hardware virtualization and give the AVD at least 2 GB RAM. Before presenting:

1. Boot the emulator before class.
2. Install the APK.
3. Set the meal times in **Plan** around your demo slot.
4. Disable animations in the emulator's Developer Options.

If the laptop has no hardware virtualization, a physical Android phone over USB is faster and more reliable.

---

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

The pure Kotlin `BuddyEngine` is covered for on-time/late XP, meal windows, mood, streak, reset and week summaries.

---

## Project structure

```
app/src/main/kotlin/com/bitebuddy/app/
  MainActivity.kt          edge-to-edge Compose entry point
  BiteBuddyApp.kt          root scaffold, tabs, loading
  data/
    Models.kt              serializable AppState, meals, day logs
    AppRepository.kt       DataStore + JSON, one local source of truth
    AppViewModel.kt        actions: complete meal, edit time, reset
  domain/
    BuddyEngine.kt         mood, meal status, XP, streak, week
  ui/
    components/            buddy canvas, cards, status chips, week strip
    screens/               Today, Plan, Buddy, Me
    theme/                 colours, type, shapes
  res/font/                Baloo 2 + Nunito TTFs
```

There is deliberately no network layer. Everything lives in one JSON blob in DataStore on the phone.

---

## Verification

- `:app:assembleDebug` — passes.
- `:app:testDebugUnitTest` — 12/12 pass.
- `:app:lintDebug` — passes (warnings only).
- **Ran on a real Pixel 8 / Android 16 (API 36) emulator with WHPX:** install, launch, all three meal check-ins, mood change, Plan/Buddy tabs, and persistence after force-stop.
- Compose previews rendered with the Android CLI for all screens; see [`docs/screenshots`](docs/screenshots), including real emulator captures.

---

## Open source

The repo has no secrets; `local.properties` and build outputs are git-ignored. The bundled fonts (Baloo 2, Nunito) are under the SIL Open Font License; their texts are in [`docs/licenses`](docs/licenses). A project license has **not** been added yet — choose one before publishing (MIT or Apache-2.0 are the usual options for a student project).
