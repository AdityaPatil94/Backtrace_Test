# BacktraceCrashApp

A minimal Android application that demonstrates native C++ crash detection and reporting using the [Backtrace.io](https://backtrace.io) error reporting platform.

---

## Overview

This app intentionally triggers a native crash in a C++ layer via a null pointer dereference and sends the crash report to Backtrace.io for analysis. It demonstrates end-to-end native crash reporting on Android using JNI and the Backtrace Android SDK.

---

## Features

- Native C++ crash triggered via JNI (null pointer dereference)
- Crash reports captured and stored locally using `BacktraceDatabase`
- Reports uploaded to Backtrace.io on next app launch
- Native integration enabled via `setupNativeIntegration()`
- Minimal, clean UI with a single crash trigger button

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language (App) | Kotlin |
| Language (Native) | C++ (C++17) |
| Native Bridge | JNI (Java Native Interface) |
| Build System | Gradle (Kotlin DSL) |
| Crash Reporting | Backtrace Android SDK 3.11.0 |
| Min SDK | API 21 (Android 5.0) |
| Target SDK | API 37 |

---

## Project Structure

```
BacktraceCrashApp/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── cpp/
│   │       │   ├── CMakeLists.txt         # Native build configuration
│   │       │   └── native-lib.cpp         # C++ crash logic
│   │       ├── java/
│   │       │   └── com/example/backtracecrashapp/
│   │       │       └── MainActivity.kt    # App entry point + Backtrace init
│   │       ├── res/
│   │       │   └── layout/
│   │       │       └── activity_main.xml  # UI layout with crash button
│   │       └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

---

## How It Works

### 1. Native Crash (C++)

```cpp
extern "C" JNIEXPORT void JNICALL
Java_com_example_backtracecrashapp_MainActivity_triggerNativeCrash(
        JNIEnv* env, jobject /* this */) {
    volatile int* ptr = nullptr;
    *ptr = 1; // intentional null pointer dereference → SIGSEGV
}
```

`volatile` prevents the compiler from optimizing away the crash.

### 2. JNI Bridge (Kotlin → C++)

```kotlin
private external fun triggerNativeCrash()

companion object {
    init {
        System.loadLibrary("backtracecrashapp")
    }
}
```

### 3. Backtrace Initialization

```kotlin
private fun initBacktrace() {
    val credentials = BacktraceCredentials("<submission_url>")
    val database = BacktraceDatabase(applicationContext, filesDir.absolutePath)
    backtraceClient = BacktraceClient(applicationContext, credentials, database)
    database.start()                                           // upload pending reports
    database.setupNativeIntegration(backtraceClient, credentials) // enable NDK capture
}
```

### 4. Crash Flow

```
User taps button
      ↓
Kotlin calls triggerNativeCrash() via JNI
      ↓
C++ dereferences null pointer → SIGSEGV signal
      ↓
Backtrace SDK intercepts signal → saves report to disk
      ↓
App closes
      ↓
User relaunches app
      ↓
database.start() uploads saved report to Backtrace.io
      ↓
Report visible in Triage dashboard
```

---

## Setup & Run

### Prerequisites

- Android Studio Panda 2 (2025.3.2) or later
- NDK (Side by side) installed via SDK Manager
- CMake installed via SDK Manager
- A free [Backtrace.io](https://backtrace.io) account

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/BacktraceCrashApp.git
cd BacktraceCrashApp
```

**2. Set up Backtrace credentials**

In `MainActivity.kt`, replace the submission URL:
```kotlin
val credentials = BacktraceCredentials(
    "https://submit.backtrace.io/<universe>/<token>/json"
)
```

**3. Run the app**
- Open in Android Studio
- Select an emulator (Pixel 6, API 33+)
- Click Run ▶

**4. Trigger the crash**
- Tap the **"Trigger Native Crash"** button
- App will close (expected)
- Relaunch the app
- Check your Backtrace.io dashboard → Triage tab

---

## Backtrace Dashboard

After a crash and relaunch you will see:

| Field | Value |
|---|---|
| Signal | SIGSEGV / SEGV_MAPERR |
| Library | libbacktracecrashapp.so |
| Classifier | segv |
| Callstack | triggerNativeCrash → null dereference |

---

## Dependencies

```kotlin
// app/build.gradle.kts
implementation("com.github.backtrace-labs.backtrace-android:backtrace-library:3.11.0")
```

```kotlin
// settings.gradle.kts
maven { url = uri("https://jitpack.io") }
```

---

## Security Note

Never commit real Backtrace submission tokens to a public repository. After testing, revoke your token from **Backtrace.io → Project Settings → Submission Tokens** and generate a new one.

---

## License

MIT
