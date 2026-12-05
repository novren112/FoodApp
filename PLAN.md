# BiteBuddy Android — plan, scope and estimate

**Status:** foundation implemented, built and running on a Pixel 8 / Android 16 (API 36) emulator.  
**Deadline:** Friday 11 December 2026 (6 days from this plan).  
**Target:** a live Android emulator demo in class.

---

## 1. The decision this foundation makes

Sleep is **out**. There is no sleep tracking, no screen-time permission and no bedtime logic. The buddy is driven only by meal times and check-ins:

- Log a meal up to 30 minutes after its planned time → **on time**, +10 XP.
- Log it later → **late**, +5 XP, still counted.
- Let the window pass → Buddy is **sad**, but you can still log it and nothing is deleted.
- All three meals logged → **happy**; all three on time → **proud**.
- A streak = consecutive days with all three meals logged.

This keeps the Pou-like emotional loop, removes the creepiest permission, and makes the app demoable without a sleep API.

If the group actually wanted to keep sleep, stop and say so before building further — this is the one decision that changes the data model.

---

## 2. What exists now

- A real Android Studio/Gradle project at `C:\Users\Joss\github\FoodApp\FoodApp`.
- Kotlin + Jetpack Compose, Material 3, minSdk 26, target/compile SDK 36.
- Four tabs: **Today**, **Plan**, **Buddy**, **Me**.
- Animated custom buddy with content/happy/waiting/sad faces.
- Three meals with an editable-time dialog.
- Check-ins, XP, level, streak, seven-day strip.
- DataStore persistence; app survives restarts.
- 12 unit tests for mood/XP/streak/time logic; all pass.
- No backend, no account, no internet permission.
- APK: `app/build/outputs/apk/debug/app-debug.apk`.

The app was installed and exercised on a real Pixel 8 / Android 16 (API 36) emulator with WHPX: launch, all three check-ins, mood change, Plan/Buddy navigation, and persistence after a force-stop. Remaining QA is edge cases (rotation, font scale, process death) and rehearsal.

Screenshots: [`docs/screenshots`](docs/screenshots).

---

## 3. Estimate

The numbers below are **focused developer-hours**, including implementation and basic testing. They assume the foundation above exists.

| Work package | Remaining | Notes |
| --- | ---: | --- |
| Buddy polish, copy, first-run name | 2–4 h | Mood is already implemented; this is animation/copy/empty-state polish |
| Recipes / meal ideas | 6–9 h | Local catalog, filters, “what can I eat now”; no network |
| Notifications / reminders | 4–6 h | Permission, channels, exact/inexact alarms, actions, API 36 testing |
| Onboarding & preferences | 2–4 h | Name, meal times, buddy colour; accessibility |
| Emulator/device QA + APK | 2–4 h | First run is done; edge cases, screenshots and rehearsal |
| Presentation integration | 2–3 h | Slides, demo script, backup video/screenshots |
| **Friday-ready minimum** (core + polish + QA) | **6–10 h** | No recipes or notifications |
| **Recommended Friday scope** (+ onboarding or static recipes) | **10–15 h** | Pick one, not both |
| **Full concept** (recipes + reminders + onboarding + QA) | **20–30 h** | 2–3 people, 3–5 evenings |

Add 1–2 hours if the team is new to Android Studio/emulator setup.

With two or three people working in parallel, Friday is feasible if scope is frozen by **Wednesday**. With one person, the Friday-ready minimum is still realistic; the full concept is not.

---

## 4. Recommended Friday scope

**Must have**

1. The current core loop: meal times → check-in → buddy mood → XP/streak.
2. First-run name + a clean empty state (or skip and set a name in Me).
3. One real Android Studio emulator run; APK installed and cold-started.
4. Screenshots and a 60-second fallback video/screen recording.
5. A 3-minute demo script.

**Should have**

- A small local “meal ideas” list tied to the next meal window. No images required; emoji or text is enough.
- A level-up / streak celebration.
- A simple app icon and splash polish. The icon is already replaced with an avocado.

**Could have (only if the core is stable)**

- Local notifications for the next meal. This is the biggest product gap, but also the riskiest feature to add two days before presenting: permissions, exact alarms, API 36 behavior, emulator testing.

**Won’t have**

- Backend, accounts, sync, social features, real sleep/screen-time access, analytics.
- A production-grade recipe database or nutrition data.

---

## 5. Why there is no backend

Correct: you do not need one for this product.

- One user, one phone, meal times and check-ins.
- DataStore + JSON is enough; it survives restarts and works offline.
- No login, no privacy surface, no server cost.
- The app has **no internet permission and no runtime permissions**. Android adds one internal signature permission for AndroidX; it is not a user permission.

Add a backend only if you later need cross-device sync, shared recipes, or analytics. Those are product decisions, not Friday requirements.

---

## 6. Prompt-by-prompt roadmap

Send one prompt at a time. Each one should end with a buildable app.

### Prompt 1 — Foundation ✅ done

Scaffold, theme, buddy, meal schedule, check-ins, XP/streak, persistence, tests.

### Prompt 2 — Buddy polish and demo flow (2–4 h)

- First-run name dialog / friendly empty states.
- Level-up or streak celebration.
- Copy pass for sad/waiting states (supportive, never guilt-tripping).
- A presenter-safe way to demo at any time of day (e.g. adjust meal times around the demo slot, or a debug “demo time” helper).
- Optional: buddy name customization.

**Info I need:** preferred tone, whether the buddy should ever be “angry” (recommend no), and whether a demo-time helper is acceptable.

### Prompt 3 — Recipes and meal ideas (6–9 h)

- Local list of 8–12 student meals with time, cost, tags and a short description.
- “What can I eat now?” filtered by the next free window and budget.
- Add a suggestion to today’s plan; no network.
- Images: emoji/SVG first; photos only with proper licensing.

**Info I need:** the recipe list (or approve generated ones), dietary rules, budget range, and whether photos matter for Friday.

### Prompt 4 — Reminders (4–6 h)

- Notification channel + POST_NOTIFICATIONS permission.
- Meal reminders before the window and a “still time” nudge.
- Optional notification actions (“Ate it” / “Snooze”).
- API 36 exact/inexact alarm behavior and battery considerations.

**Info I need:** exact vs approximate reminders, quiet hours, and whether this is in Friday scope. If it is, do it before the visual polish, not after.

### Prompt 5 — Onboarding and preferences (2–4 h)

- Name, meal count (3 fixed vs custom), meal times, buddy colour.
- Accessibility: font scaling, content descriptions, touch targets.
- Better empty states for a brand-new install.

**Info I need:** three fixed meals or allow snacks/custom meals (recommend fixed for Friday).

### Prompt 6 — Emulator, device QA and APK (2–4 h)

- First emulator run is done on Pixel 8 / API 36.
- Exercise rotation, font scaling, process death, and a cold start.
- Produce a launch checklist and a 60-second backup screen recording.

**Info I need:** the class projector resolution and whether you will use this emulator or a physical phone.

### Prompt 7 — Presentation integration (2–3 h)

- 2–3 slides: the insight, the buddy loop, the live demo.
- 3-minute and 60-second scripts.
- Backup screenshots/video in the deck.

**Info I need:** the current deck template and the time limit.

---

## 7. Emulator recommendation

**This PC is already set up:** emulator installed, Android 36 (Google APIs, x86_64) image, and the `BiteBuddy_Pixel_8_API_36` AVD. Double-click **`run-bitebuddy.cmd`** or run:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd BiteBuddy_Pixel_8_API_36 -gpu swiftshader_indirect
```

The APK is installed in that AVD. `emulator -accel-check` reports **WHPX usable**; Windows hides the VT-x flags because Hyper-V is active, but acceleration works. No Oracle VM is needed.

On another machine:

Use **Android Studio → Device Manager → Pixel 8 → API 36 (Google APIs, x86_64)**.

- Enable hardware virtualization (WHPX/Hyper-V on Windows; BIOS virtualization if needed).
- 2 GB RAM minimum; 4 GB is smoother.
- Boot it **before** class; install the APK; disable animations.
- If the laptop cannot virtualize, use a physical Android phone over USB. It is faster and less likely to fail on stage.

APK: `app/build/outputs/apk/debug/app-debug.apk`  
Install: `gradlew.bat :app:installDebug` with the emulator running.

---

## 8. Decisions I need from you

1. **Sleep:** confirm it is fully out (recommended) or coming back later.
2. **Friday scope:** core polish, or core + static recipes, or core + notifications? I recommend core polish + one small extra, not both.
3. **App name/package:** keep **BiteBuddy** / `com.bitebuddy.app`, or rename to FoodApp?
4. **Emulator:** which laptop/phone and API level will you actually present on?
5. **Open source:** choose a license before publishing (MIT or Apache-2.0).

---

## 9. Suggested next step

Start with **Prompt 2 (buddy polish + demo flow)**. It is cheap, it protects the demo, and it does not add new permissions. Then decide between recipes and notifications based on how much time is left after the first emulator run.

Suggested commit message for this foundation:

```
feat: add BiteBuddy Android foundation with buddy, meal check-ins and local persistence
```
