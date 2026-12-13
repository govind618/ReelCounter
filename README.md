# ReelCounter 📱

An Android utility application designed to track and display a live count of short-form videos (such as Instagram Reels or YouTube Shorts) watched in real time using a floating overlay.

## ✨ Features

* **Automatic Scroll Detection:** Uses an Android `AccessibilityService` (`ReelScrollService`) to detect vertical swipe gestures inside supported short-form video feeds.
* **Floating Live Counter:** Displays a non-intrusive, always-on-top counter badge over other apps via `OverlayManager` (`SYSTEM_ALERT_WINDOW`).
* **Persistent Storage:** Saves your accumulated reel count locally across app restarts and device reboots (`CounterStore`).
* **Permission Setup Dashboard:** Provides a straightforward interface (`MainActivity`) to view stats and grant required system permissions.

## 📂 Project Structure

```text
ReelCounter/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/reelcounter/
│       │   ├── MainActivity.kt          # Main UI & permission controls
│       │   ├── ReelScrollService.kt     # AccessibilityService for swipe detection
│       │   ├── OverlayManager.kt        # Floating window UI manager
│       │   └── CounterStore.kt          # Local data persistence
│       └── res/
│           ├── values/strings.xml
│           └── xml/accessibility_service_config.xml
├── gradle/
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## 🚀 How to Build the APK

### Option 1: Automated Cloud Build (GitHub Actions)
This repository is configured to compile the debug APK automatically in the cloud:
1. Navigate to the **Actions** tab in this repository.
2. Select the latest **Build Debug APK** workflow run.
3. Once the build completes, scroll down to the **Artifacts** section and download **`ReelCounter-debug-apk`**.
4. Extract the zip file to obtain `app-debug.apk`.

### Option 2: Build Locally with Android Studio
1. Clone or download this repository.
2. Open the project folder in **Android Studio**.
3. Allow Gradle to sync and download dependencies.
4. Go to **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Locate the compiled output at `app/build/outputs/apk/debug/app-debug.apk`.

## 📲 Installation & Setup

1. Transfer `app-debug.apk` to your Android device and tap to install *(enable "Install from unknown sources" if prompted)*.
2. Open **ReelCounter** from your app drawer.
3. Follow the on-screen prompts to enable:
   * **Display over other apps** (required for the floating counter overlay).
   * **Accessibility Service** (required to detect reel scroll events).
4. Open your preferred short-form video app and start scrolling—the floating counter will update automatically.

## 🔒 Privacy & Permissions

* **Accessibility Service (`BIND_ACCESSIBILITY_SERVICE`):** Used strictly on-device to detect scroll events on short-form video feeds. No screen content, keystrokes, or personal data are recorded or transmitted.
* **Draw Over Other Apps (`SYSTEM_ALERT_WINDOW`):** Used solely to render the floating reel counter widget.
