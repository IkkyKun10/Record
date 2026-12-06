<div align="center">

<img src="docs/images/app_icon.png" alt="Record App Icon" width="110" height="110" />

# Record (`Rekam`)

**Smartboard Screen Recorder, PiP Camera & Live Broadcast Suite for Android**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.02-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-API%2026--36-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Hilt](https://img.shields.io/badge/DI-Dagger%20Hilt-2C3E50?style=for-the-badge)](https://dagger.dev/hilt/)
[![Version](https://img.shields.io/badge/Version-1.0.0-FF4952?style=for-the-badge)](#)

[Features](#-features) • [UI Showcase](#-ui-showcase) • [Architecture](#-architecture) • [Tech Stack](#-tech-stack) • [Getting Started](#-getting-started)

</div>

---

## 📖 Overview

**Record** (`org.riezki.record`, localized as **Rekam**) is an Android Jetpack Compose application built for interactive smartboards and large-format displays (**Sentuh / Senpress**). It combines low-latency screen recording, floating Picture-in-Picture (PiP) camera overlays, dual-mode live broadcasting (RTMP & VideoSDK RTC), instant local Wi-Fi file sharing via QR code, and real-time CMS dashboard integration in a unified landscape interface.

---

## ✨ Features

| Feature | Description | Core Components |
| :--- | :--- | :--- |
| **🎥 Screen Recording** | High-quality screen capture with configurable video quality, audio source selection (mic/internal), and a floating timer overlay. | `HBRecorder`, `RecordService`, `TimerFloatingComponent` |
| **📷 Floating & PiP Camera** | Movable floating camera bubble and full-screen/Picture-in-Picture camera mode for presenter overlays during recordings. | `CameraX`, `FullCameraActivity`, `CameraFloatingPip` |
| **📡 Live Broadcast & Viewer** | Dual-mode streaming: **Live Broadcast (Penyiar)** over RTMP or VideoSDK RTC screen sharing, and **Viewer (Pengamat)** playback. | `RootEncoder`, `VideoSDK RTC`, `RtmpService`, `Media3` |
| **📁 File Manager & Preview** | Built-in smartboard recording browser with total storage metrics, video playback dialog, and file management. | `FileManagerScreen`, `VideoPreviewDialog`, `ExoPlayer` |
| **🔗 Instant QR File Share** | Spins up an embedded local HTTP server and generates a scannable QR code so audiences can download recordings directly. | `NanoHTTPD` (`FileHttpServer`), `ZXing` (`QRCodeShareComponent`) |
| **🖥️ CMS & Screen Saver** | Connects to Senpress CMS/WebSocket for remote content sync, real-time dashboard viewing, and automated screen saver scheduling. | `Room`, `DataStore`, `ScreenSaverService`, `WorkManager` |

---

## 🖼️ UI Showcase

> *Illustrations below are rendered directly from the application's Jetpack Compose UI layouts, color tokens, and component hierarchy.*

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/images/screen_home.png" alt="Home Screen" width="100%" />
      <br />
      <b>Home Screen</b><br />
      <sub>Quick access to Video Recording, Real-Time Dashboard, CMS Config, and Camera</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/images/screen_record.png" alt="Record Control & Timer" width="100%" />
      <br />
      <b>Record Control & Floating Timer</b><br />
      <sub>Start/stop recording controls, live timer pill, and Camera / Live / Share / Setting actions</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/images/screen_file_manager_qr.png" alt="File Manager & QR Share" width="100%" />
      <br />
      <b>File Manager & QR Code Share</b><br />
      <sub>Browse recorded MP4s and share instantly via embedded NanoHTTPD server &amp; QR code</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/images/screen_live_broadcast_pip.png" alt="Live Broadcast & PiP Camera" width="100%" />
      <br />
      <b>Live Broadcast &amp; PiP Camera Overlay</b><br />
      <sub>Choose between Live Broadcast (Penyiar) or Viewer (Pengamat) with active CameraX PiP</sub>
    </td>
  </tr>
</table>

---

## 🏗️ Architecture

The project follows a **Clean Architecture + MVVM** pattern with **Dagger Hilt** for dependency injection and **Jetpack Navigation Compose** with shared element transitions.

```mermaid
flowchart TD
    subgraph Presentation["Presentation Layer (Jetpack Compose)"]
        Home["HomeScreen"]
        Record["RecordPageScreen"]
        Rtmp["RtmpScreen"]
        Cam["FullCameraActivity (PiP)"]
        VM["MainViewModel (StateFlow)"]
        Home & Record & Rtmp --> VM
    end

    subgraph Domain["Domain Layer"]
        RepoInt["SenpressRepository"]
        Models["Domain Models (FileInfo, ContentCms, WebSocket)"]
        VM --> RepoInt
    end

    subgraph Data["Data & Background Services"]
        RepoImpl["SenpressRepositoryImpl"]
        DB["Room (SenpressDb)"]
        DS["DataStore (SenpressDataStore)"]
        RecSvc["RecordService (HBRecorder)"]
        RtmpSvc["RtmpService (RootEncoder / VideoSDK)"]
        HttpSvc["FileHttpServer (NanoHTTPD)"]
        RepoInt --> RepoImpl
        RepoImpl --> DB & DS
        VM --> RecSvc & RtmpSvc & HttpSvc
    end
```

---

## 🛠️ Tech Stack

| Category | Libraries & Frameworks |
| :--- | :--- |
| **Language & Build** | Kotlin `2.0.21`, Gradle KTS, AGP `8.12.0`, KSP, Java `17` |
| **UI & Animations** | Jetpack Compose (BOM `2025.02.00`), Material 3, ConstraintLayout Compose, Haze, Lottie Compose, Coil |
| **Media & Recording** | `HBRecorder` `3.0.7`, `CameraX` `1.4.1`, `Media3 ExoPlayer` `1.5.0` (DASH, RTMP, RTSP) |
| **Streaming & RTC** | `RootEncoder` `2.3.2`, `VideoSDK RTC` `0.1.37` |
| **Sharing & QR** | `NanoHTTPD` `2.3.1`, `ZXing Core` `3.4.1` & `ZXing Android Embedded` `4.3.0` |
| **DI, Storage & Async** | Dagger Hilt `2.51.1`, Room `2.6.1`, DataStore `1.0.0`, WorkManager `2.10.0`, Coroutines `1.9.0` |
| **Overlays** | `floating-bubble-view` `0.6.5`, `compose-floating-window` `1.0` |

---

## 📂 Project Structure

```text
app/src/main/java/org/riezki/record/
├── camera/                  # Full-screen & Picture-in-Picture CameraX activity
├── core/
│   ├── data/
│   │   ├── http_share/      # Embedded NanoHTTPD file server
│   │   ├── local/           # Room DB, DAOs, Entities, DataStore
│   │   ├── receiver/        # Boot, ScreenDetect, and PiP broadcast receivers
│   │   ├── remote/          # CMS, Location, and WebSocket DTOs
│   │   ├── repository/      # SenpressRepositoryImpl
│   │   └── service/         # RecordService, RtmpService, ScreenSaverService
│   └── domain/              # Repository interfaces, listeners, and domain models
├── di/                      # Hilt modules (AppModule, RepositoryModule)
├── main/
│   ├── presenter/
│   │   ├── ui/component/    # Modular Compose UI components (home, record, camera, settings)
│   │   ├── ui/screen/       # HomeScreen, RecordPageScreen, RtmpScreen
│   │   ├── MainActivity.kt
│   │   └── MainViewModel.kt
│   └── utils/               # FileUtils, SenpressUtils, Compose & Context extensions
└── ui/theme/                # Material 3 colors, typography, and theme setup
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Ladybug / Meerkat or newer
- **JDK 17**
- **Android SDK** with `compileSdk 36` (`minSdk 26`, `targetSdk 36`)

### Build & Run

1. **Clone the repository**
   ```bash
   git clone https://github.com/IkkyKun10/Record.git
   cd Record
   ```

2. **Build the debug APK**
   ```bash
   ./gradlew assembleDebug
   ```

3. **Install on a connected Android device / smartboard**
   ```bash
   ./gradlew installDebug
   ```

### Key Runtime Permissions

Because the app performs screen capture, floating overlays, and local file sharing, it requests the following permissions at runtime:
- `FOREGROUND_SERVICE_MEDIA_PROJECTION` — Screen recording & screen sharing
- `SYSTEM_ALERT_WINDOW` — Floating recording timer & PiP camera bubble
- `CAMERA` & `RECORD_AUDIO` — Presenter camera overlay & audio capture
- `READ_MEDIA_VIDEO` / `MANAGE_EXTERNAL_STORAGE` — Reading & serving recorded `.mp4` files

---

<div align="center">
  <sub>Built with Kotlin &amp; Jetpack Compose • <code>org.riezki.record</code></sub>
</div>
