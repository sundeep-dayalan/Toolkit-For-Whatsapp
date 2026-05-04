<div align="center">

# Toolkit for WhatsApp

**All-in-one WhatsApp companion app with 7 powerful modules**

*Broadcaster · Sticker Maker · Photo Editor · Video Trimmer · Insta Downloader · DP Editor · Memory Manager*

[![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://java.com)
[![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com)
[![Min SDK](https://img.shields.io/badge/Min_SDK-23_(Android_6.0)-brightgreen?style=for-the-badge)](https://developer.android.com)
[![Version](https://img.shields.io/badge/Version-2.8.7-blue?style=for-the-badge)](https://github.com/sundeep-dayalan/Toolkit-For-Whatsapp/releases)

</div>

---

## Overview

**Toolkit for WhatsApp** is a feature-rich Android companion app that extends WhatsApp with productivity and media tools missing from the core app. Built with Java and Firebase, it packs 7 fully independent modules — from bulk broadcasting and sticker creation to photo/video editing and storage management — all in one clean, unified interface.

> Built: Apr 2020 – Jan 2021 · **1M+ downloads**

---

## Architecture

```mermaid
flowchart TD
    APP[Toolkit for WhatsApp\nAndroid App] --> NAV[Bottom Navigation\nFragment Manager]

    NAV --> B[Broadcaster\nBulk Messaging]
    NAV --> SM[Sticker Maker\nWAStickerApps]
    NAV --> PE[Photo Editor\nFilters · Crop · Text]
    NAV --> VT[Video Trimmer\nMedia APIs]
    NAV --> ID[Insta Downloader\nStories + Posts]
    NAV --> DP[DP Editor\nProfile Photo Tools]
    NAV --> MM[Memory Manager\nStorage Cleaner]

    APP --> FB[(Firebase\nFCM · Analytics · Crashlytics)]
    APP --> ENC[Encryption Module\nSecure Storage]
    APP --> WA[WhatsApp\nContent Provider]

    style APP fill:#3DDC84,color:#000,stroke:none
    style FB fill:#FFCA28,color:#000,stroke:none
    style B fill:#25D366,color:#fff,stroke:none
    style SM fill:#25D366,color:#fff,stroke:none
```

---

## 7 Modules

### 1. Broadcaster
Send bulk messages to multiple contacts simultaneously. Supports custom message templates, scheduled sends, and contact list management — all without leaving the app.

### 2. Sticker Maker
Create and publish custom WhatsApp sticker packs. Supports image cropping, background removal, and direct pack installation to WhatsApp via the `WAStickerApps` Content Provider API.

### 3. Photo Editor
Full-featured photo editing suite with:
- 20+ artistic filters (B&W, Vintage, Cross Process, Fish Eye, and more)
- Crop, rotate, and flip tools
- Text overlay with custom fonts and styles
- Brightness, contrast, and saturation adjustments
- Direct save and share to WhatsApp

### 4. Video Trimmer
Precision video trimming with a seekbar UI — cut clips to the exact length you need before sharing. Supports WhatsApp's video size constraints.

### 5. Insta Downloader
Download Instagram posts, reels, and stories directly to your device for sharing on WhatsApp. Includes a download history view.

### 6. DP Editor
Profile picture editing suite — crop, resize, add frames, filters, and text to create the perfect WhatsApp display picture.

### 7. Memory Manager
Smart WhatsApp storage cleaner — browse and bulk-delete received images, videos, audio files, and documents. Includes file count caching for instant load times.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java |
| Platform | Android (Min SDK 23 / Android 6.0) |
| Build | Gradle |
| Backend | Firebase (FCM, Analytics, Crashlytics) |
| Storage | Firebase Firestore, Android ContentProvider |
| Media | Android Media APIs, Image Cropper, PhotoEditor SDK |
| Stickers | WAStickerApps Content Provider |
| Security | Custom Encryption Module (AES) |
| Push | Firebase Cloud Messaging (FCM) |

---

## Project Structure

```
app/src/main/java/com/cradoapps/toolkit_for_whatsapp/
├── Addons/
│   ├── ImageCropper/       # Image crop utility
│   ├── InstaDownloader/    # Instagram media downloader
│   ├── PhotoEditor/        # Photo editing engine + filters
│   └── StickerGenerator/   # Sticker pack creation + WA integration
├── Bottom_Fragment/        # Bottom navigation controller
├── Encryption/             # Secure local storage
├── Listeners/              # Event callbacks
├── Utils/                  # Shared utilities + cache loader
├── Widgets/                # Custom UI components
├── activity/               # Main entry-point activities
├── adapters/               # RecyclerView adapters
├── data/                   # Data models
└── fragments/              # Module fragment screens
```

---

## Getting Started

### Prerequisites

- Android Studio Hedgehog or later
- Android device / emulator running API 23+
- Firebase project with `google-services.json`

### Setup

```bash
git clone https://github.com/sundeep-dayalan/Toolkit-For-Whatsapp.git
cd Toolkit-For-Whatsapp
```

1. Open the project in **Android Studio**
2. Add your `google-services.json` to `app/`
3. Sync Gradle and build:

```bash
./gradlew assembleDebug
```

4. Install on device:

```bash
./gradlew installDebug
```

---

## Release History

| Version | Date | Highlights |
|---------|------|-----------|
| 2.8.7 | Nov 2021 | Android 11 compatibility, FCM push |
| 2.8.6 | Jan 2021 | Quick access bug fixes |
| 2.8.5 | Jan 2021 | Performance improvements |
| 2.8.4 | Jan 2021 | Memory Manager cache loader |
| 2.7 | Dec 2020 | Video Trimmer seekbar update |
| 2.5 | Dec 2020 | Sticker editor improvements |
| 2.0 | Nov 2020 | Initial public release |

---

## Authors

| Name | Role |
|------|------|
| **Sundeep Dayalan** | Co-founder & Android Developer |
| **Rathish Uday** | Co-founder & Android Developer |

**Sundeep Dayalan** · [Portfolio](https://sundeepdayalan.in) · [LinkedIn](https://linkedin.com/in/sundeep-dayalan)
