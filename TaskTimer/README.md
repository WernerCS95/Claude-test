# Task Timer

Capture a verbal instruction in a few seconds, then get nagged until it's done.

- Type `Load nuts into bakkie 15m` and the timer is set from the text (or tap 5 / 15 / 30 / 60 / Custom).
- When the timer runs out: loud alarm-volume sound, vibration, and **"Did you load nuts into bakkie yet?"** with **Done** and **Snooze 15 min** buttons.
- Ignore it and it reminds you again every 5 minutes, up to 3 more times (4 alerts total).
- Exact alarms (`setExactAndAllowWhileIdle`), re-armed after a reboot.
- Room database. Open tasks on top, late ones in red, done ones greyed out with **Clear done**.
- Glance home-screen widget: open and late tasks, ✓ to tick one off, **+** to quick-add.
- Aqua and amber colour scheme, light and dark.

---

## 1. Project layout

```
TaskTimer/
├── build.gradle.kts, settings.gradle.kts, gradle.properties, gradlew
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml          permissions, receivers, widget
        │   ├── java/com/tasktimer/
        │   │   ├── TaskTimerApp.kt          app singleton (repository, background scope)
        │   │   ├── data/                    Room: Task, TaskDao, AppDatabase, TaskRepository
        │   │   ├── alarm/                   AlarmScheduler, AlarmReceiver, BootReceiver,
        │   │   │                            NotificationActionReceiver, Notifications
        │   │   ├── parse/TaskTextParser.kt  "15m", "1h30m", "in 30 min", "1.5h"...
        │   │   ├── ui/                      MainActivity, MainScreen, QuickAddActivity,
        │   │   │                            QuickAddScreen, TaskViewModel, Theme
        │   │   ├── widget/                  TaskWidget (Glance), TaskWidgetReceiver
        │   │   └── util/Format.kt           time and duration formatting
        │   └── res/                         icons, theme, widget config
        └── test/                            parser unit tests (13 cases)
```

### How a reminder flows

1. **Add** → row saved in Room → exact alarm set for `dueAt` → widget refreshed.
2. **Alarm fires** → `AlarmReceiver` → `TaskRepository.onAlarmFired()` posts the notification and, if fewer than 3 repeats have gone off, books the next alarm 5 minutes later.
3. **Done** (notification, app checkbox or widget ✓) → alarm cancelled, notification cleared, task greyed out.
4. **Snooze 15 min** → next alarm in 15 minutes, nag counter reset (so you get a fresh 1 + 3 after it).
5. **Reboot / app update / app opened** → every open task with a pending alarm is re-armed from Room. Alarms missed while the phone was off fire about 5 seconds after boot.

---

## 2. Permissions

| Permission | Why | What you need to do |
|---|---|---|
| `POST_NOTIFICATIONS` | Show the "Did you … yet?" alert | Android 13+: tap **Allow** on first launch |
| `SCHEDULE_EXACT_ALARM` | Exact alarms on Android 12 | Granted automatically on install for Android 12 |
| `USE_EXACT_ALARM` | Exact alarms on Android 13+ without a settings trip | Granted automatically. (Play Store restricts it to alarm/reminder apps; for a sideloaded reminder app it's the right choice) |
| `RECEIVE_BOOT_COMPLETED` | Re-arm alarms after a restart | Nothing |
| `VIBRATE` | Vibration | Nothing |

If notifications or exact alarms are ever switched off, the app shows an amber banner with a button that takes you to the right settings screen.

---

## 3. Build the APK

### Option A: Android Studio (easiest)

1. Install **Android Studio** (Ladybug 2024.2 or newer) from developer.android.com/studio.
2. **File → Open** → pick the `TaskTimer` folder (the one with `settings.gradle.kts`).
3. Wait for Gradle sync to finish (first time downloads ~1 GB; give it a few minutes).
4. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
5. Click **locate** in the popup. The file is `app/build/outputs/apk/debug/app-debug.apk`.

### Option B: Command line

Needs JDK 17 or newer and the Android SDK (Android Studio installs both).

```bash
cd TaskTimer
# Tell Gradle where the SDK is (Studio does this for you):
echo "sdk.dir=C:\\Users\\<you>\\AppData\\Local\\Android\\Sdk" > local.properties   # Windows
# echo "sdk.dir=$HOME/Android/Sdk" > local.properties                              # Linux/macOS

./gradlew assembleDebug          # Windows: gradlew.bat assembleDebug
./gradlew testDebugUnitTest      # optional: runs the parser tests
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

`./gradlew assembleRelease` also works and gives a smaller, faster `app-release.apk`. It's signed with the debug key so it installs without any keystore setup. Fine for your own phone; don't publish it.

---

## 4. Install on the phone (sideload)

### Via USB cable (adb)

1. Phone: **Settings → About phone** → tap **Build number** 7 times → Developer options unlocked.
2. **Settings → System → Developer options → USB debugging** → on.
3. Plug in, tap **Allow** on the phone's "Allow USB debugging?" prompt.
4. On the PC:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   (`-r` reinstalls over an older version and keeps your tasks.)

### Without a cable

1. Copy `app-debug.apk` to the phone (WhatsApp to yourself, Google Drive, USB file copy).
2. Open it in the **Files** app.
3. When asked, allow **Install unknown apps** for that app (Files / Chrome / WhatsApp) → **Install**.
4. Play Protect may warn "unrecognised developer" → **More details → Install anyway**.

---

## 5. First-run setup (do this once, it matters)

1. Open **Task Timer** → tap **Allow** for notifications.
2. **Battery:** Settings → Apps → Task Timer → Battery → **Unrestricted** (wording varies: "Don't optimise", "No restrictions").
   Samsung, Xiaomi, Huawei, Oppo and similar phones kill background apps aggressively. Without this step reminders can be late or never come.
   - Samsung: also Settings → Battery → Background usage limits → **Never sleeping apps** → add Task Timer.
   - Xiaomi: also enable **Autostart** for Task Timer.
3. **Volume:** the reminder uses the **alarm** volume, not the ringer. Turn alarm volume up.
4. **Widget:** long-press the home screen → **Widgets** → **Task Timer** → drag it on. Resize to 4×2 or bigger.
5. **Test it:** add `Test 1m` → lock the phone → wait a minute. You should hear the alarm, feel vibration, and see "Did you test yet?". Ignore it and it comes back at +5 minutes.

---

## 6. Things to know

- **Doze limit.** When the phone has been lying still with the screen off for a long time, Android only lets an app fire one `setExactAndAllowWhileIdle` alarm every ~9 minutes. A 5-minute nag can then arrive at ~9 minutes. In a pocket on the factory floor this rarely kicks in. If it bothers you, change `setExactAndAllowWhileIdle` to `setAlarmClock` in `AlarmScheduler.kt`; it's never throttled but shows an alarm-clock icon in the status bar.
- **Looping sound.** `INSISTENT = true` in `Notifications.kt` makes the sound loop until you touch the notification. Set it to `false` for one play per reminder.
- **Changing sound or vibration later.** Android locks a notification channel's sound and vibration once it's created. If you edit them in `Notifications.kt`, also change `CHANNEL_ID` (e.g. `task_alarms_v2`).
- **Force stop** (Settings → Apps → Force stop) wipes all alarms. Opening the app re-arms them.
- **Late = past the original timer**, even after a snooze. The card shows when the next nag is due.
- **Text timer wins.** If you type a time in the text, the preset chips grey out and the sheet tells you "(from your text)". The last time in the text is used, so `Count 3 m of chain 20m` → 20 minutes. `15mm` and `M16` are ignored.

## Versions

AGP 8.7.3 · Kotlin 2.1.0 · Gradle 8.14.3 · Compose BOM 2024.12.01 · Room 2.6.1 · Glance 1.1.1 · minSdk 26 (Android 8.0) · targetSdk 35 (Android 15)
