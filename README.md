
# ☪ NOOR-E-DUA

<p align="center">
  <img src="assets/noor-e-dua-logo.png" alt="Noor-e-Dua Logo" width="120"/>
</p>

<h1 align="center">NOOR-E-DUA</h1>
<h3 align="center">A Complete Islamic Digital Companion</h3>

<p align="center"><em>Read. Reflect. Remember.</em></p>

<p align="center">
  An integrated Islamic application bringing Quran, Duas, Ziyarat, Islamic literature and spiritual knowledge into one experience.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/PLATFORM-ANDROID-101A16?style=for-the-badge&logo=android&logoColor=3DDC84"/>
  <img src="https://img.shields.io/badge/BUILT%20WITH-KOTLIN-101A16?style=for-the-badge&logo=kotlin&logoColor=7F52FF"/>
  <img src="https://img.shields.io/badge/UI-JETPACK%20COMPOSE-101A16?style=for-the-badge&logo=jetpackcompose&logoColor=4285F4"/>
  <img src="https://img.shields.io/badge/VERSION-1.0-C5A45B?style=for-the-badge"/>
</p>

<p align="center">
  <a href="#overview">Overview</a> •
  <a href="#features">Features</a> •
  <a href="#technology">Technology</a> •
  <a href="#architecture">Architecture</a> •
  <a href="#installation">Installation</a> •
  <a href="#development">Development</a>
</p>

---

## Overview

**Noor-e-Dua** is a comprehensive Android application designed to bring essential Islamic resources together in one organised digital environment.

It provides access to Quranic content, supplications, Ziyarat, Islamic literature, daily devotional activities, Hijri calendar information and educational resources.

The application combines modern Android development technologies with locally available content, personalised reading features and dedicated audio playback functionality.

### Core Philosophy

- Accessibility — Organised Islamic resources.
- Continuity — Reading progress and bookmarks.
- Availability — Locally bundled content and offline capabilities.
- Organisation — Structured content categories.
- Usability — Multilingual interface and reading preferences.

---

## Features

### 01. Holy Quran

- Complete collection of 114 Surahs.
- 30 Juz / Paras.
- Arabic Quranic text.
- Urdu, English and Roman Urdu translations.
- Tafsir notes.
- Adjustable reading font sizes.
- Bookmarks and reading progress.
- Audio recitation.
- Offline audio downloads.

### 02. Dua Library

- Dua Kumayl
- Dua Tawassul
- Dua Nudba
- Dua Arafah
- Dua Jawshan Kabeer
- Dua Iftitah
- Dua Abu Hamza Thumali
- Dua Faraj
- Dua Mujeer
- Dua Mashlool

### 03. Ziyarat Collection

- Ziyarat Ashura
- Ziyarat Waritha
- Ziyarat Arbaeen
- Ziyarat Aal-e-Yaseen
- Ziyarat Jamia Kabeera
- Ziyarat Aminullah
- Ziyarat of the Fourteen Masumeen (A.S.)

### 04. Islamic Library

- Nahjul Balagha
- Sahifa Sajjadiya
- Mafatih ul Jinan
- Al-Kafi
- Bihar ul Anwar
- Man La Yahduruhu al-Faqih
- Tahdhib al-Ahkam
- Al-Istibsar
- Kitab al-Irshad
- Kamil al-Ziyarat

### 05. Islamic Knowledge

Educational resources covering:

- Usool-e-Deen and Furoo-e-Deen
- Wilayat and Imamat
- Taqleed and Marjaiyat
- Ghadir Khumm
- Hadith al-Thaqalayn
- Karbala and Ashura
- Islamic ethics and terminology

### 06. Fiqh & Masail

A dedicated educational section covering Islamic jurisprudence and commonly referenced religious rulings.

Reference:

[Official Website of Ayatollah Sayyid Ali al-Sistani](https://www.sistani.org/)

*Noor-e-Dua is an informational resource and does not replace qualified religious guidance.*

### 07. Daily Amaal & Tasbih

- Daily devotional activities.
- Tasbih-e-Fatima Zahra (S.A.).
- Organised remembrance activities.

### 08. Hijri Calendar

- Islamic date display.
- Important Islamic occasions.
- Moon-sighting date adjustment.
- Occasion reminders.

### 09. Audio Experience

- Background audio playback.
- Media notification controls.
- Lock-screen controls.
- Playback speed adjustment.
- Repeat functionality.
- Playback progress and resume.
- Audio download management.

### 10. Personalisation

- Personal profile.
- Local profile photo selection.
- Bookmarks and reading history.
- Light, dark and system themes.
- Multiple language options.

---

## Technology

| Technology | Purpose |
|---|---|
| Kotlin | Primary development language |
| Jetpack Compose | UI development |
| Material 3 | Design system |
| Navigation Compose | Navigation |
| Room | Local database |
| DataStore | Preferences |
| Hilt | Dependency injection |
| WorkManager | Background tasks |
| Android Media3 | Audio playback |
| ExoPlayer | Media engine |
| OkHttp | Network operations |
| Kotlin Serialization | Data serialization |

### Development Principles

- Separation of concerns.
- Reusable UI components.
- Local data persistence.
- Offline-first content availability.
- Dependency injection.
- Background task management.

---

## Architecture

```text
Noor-e-Dua.web/
│
├── NoorEdua-apk/
│   ├── app/
│   │   └── src/
│   │       └── main/
│   │           ├── java/
│   │           ├── assets/
│   │           │   ├── quran_complete.json.gz
│   │           │   └── duas_ziyarat_complete.json.gz
│   │           └── AndroidManifest.xml
│   │
│   ├── gradle/
│   │   └── libs.versions.toml
│   │
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── README.md
│
└── README.md
```

### Local Content Resources

| Resource | Description |
|---|---|
| `quran_complete.json.gz` | Compressed Quran content |
| `duas_ziyarat_complete.json.gz` | Compressed Duas and Ziyarat content |

Supported content-pack categories:

```text
quran
duas
ziyarat
books
```

---

## Application Specifications

| Specification | Value |
|---|---|
| Application | Noor-e-Dua |
| Package ID | `com.aistudio.nooredua.rzkaqm` |
| Version Name | `1.0` |
| Version Code | `1` |
| Minimum SDK | 24 |
| Target SDK | 36 |
| Compile SDK | 36.1 |
| Java Compatibility | 11 |
| Primary Language | Kotlin |

### Supported Languages

- English
- Urdu (RTL)
- Arabic (RTL)
- Roman Urdu

---

## Screenshots

<p align="center">
  <img src="assets/screenshots/home.png" width="30%" alt="Home Dashboard"/>
  <img src="assets/screenshots/quran.png" width="30%" alt="Quran Reader"/>
  <img src="assets/screenshots/dua.png" width="30%" alt="Dua Library"/>
</p>

---

## Installation

### Requirements

- Android 7.0 or later.
- Compatible Android device.
- Available storage for application data and optional audio downloads.

### Repository

[View Noor-e-Dua on GitHub](https://github.com/reyyanking110/Noor-e-Dua.web)

### Download APK

[**Download from GitHub Releases**](https://github.com/reyyanking110/Noor-e-Dua.web/releases)

The APK will be available through the Releases page when a release artifact is published.

---

## Development

### Prerequisites

- Android Studio.
- JDK compatible with the Gradle configuration.
- Android SDK.
- Git.

### Clone Repository

```bash
git clone https://github.com/reyyanking110/Noor-e-Dua.web.git
```

### Open Android Project

Open:

```text
Noor-e-Dua.web/NoorEdua-apk/
```

Allow Android Studio to synchronise Gradle dependencies.

### Build Debug APK

**Windows**

```powershell
.\gradlew.bat assembleDebug
```

**Linux / macOS**

```bash
./gradlew assembleDebug
```

### APK Output

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Run Tests

**Windows**

```powershell
.\gradlew.bat test
```

**Linux / macOS**

```bash
./gradlew test
```

*Build and test results must be verified in the development environment.*

---

## Permissions & Privacy

The application declares permissions associated with its functionality, including:

- Internet access.
- Network state.
- Foreground media playback.
- Notifications.
- Wake lock.

Profile photo selection uses Android Photo Picker.

Actual permission behaviour depends on Android version and device configuration.

---

## Contribution Guidelines

Contributions that improve functionality, accessibility, reliability, documentation and maintainability are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Test the implementation.
5. Submit a pull request with a clear description.

For significant architectural changes, open an issue before implementation.

---

## Issue Reporting

Report bugs and feature requests through:

[GitHub Issues](https://github.com/reyyanking110/Noor-e-Dua.web/issues)

Please include:

- Issue description.
- Steps to reproduce.
- Expected behaviour.
- Actual behaviour.
- Android version.
- Device information, where relevant.

---

## Project Maintainer

<p align="center">
  <strong>REYYAN ABBAS</strong>
  <br/>
  Creator & Developer of Noor-e-Dua
</p>

<p align="center">
  <a href="https://github.com/reyyanking110">
    <img src="https://img.shields.io/badge/GITHUB-REYYAN%20ABBAS-101A16?style=for-the-badge&logo=github&logoColor=white"/>
  </a>
</p>

---

<p align="center">
  <strong>NOOR-E-DUA</strong>
  <br/>
  <em>Knowledge. Remembrance. Devotion.</em>
  <br/><br/>
  Designed and developed by <strong>Reyyan Abbas</strong>.
  <br/><br/>
  <sub>© Noor-e-Dua — All rights reserved unless otherwise specified.</sub>
</p>
