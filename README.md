<p align="center">
  <strong>Your Complete Islamic Spiritual & Knowledge Companion</strong>
  <br />
  A dedicated space for Quran, Duas, Ziyarat, Islamic knowledge and spiritual reflection.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/Version-1.0-gold?style=flat-square" />
  <img src="https://img.shields.io/badge/Min%20Android-7.0%2B-brightgreen?style=flat-square" />
</p>

<p align="center">
  <a href="https://github.com/reyyanking110/Noor-e-Dua.web">Repository</a>
  •
  <a href="https://github.com/reyyanking110/Noor-e-Dua.web/issues">Report an Issue</a>
  •
  <a href="https://github.com/reyyanking110/Noor-e-Dua.web/releases">Download</a>
</p>

✨ About Noor-e-Dua
Noor-e-Dua is a native Android Islamic application designed to bring essential spiritual resources and Islamic knowledge together in one place.

From reading the Holy Quran and exploring authentic supplications to discovering Ziyarat, studying the teachings of Ahlul Bayt (AS), and accessing Islamic literature, Noor-e-Dua provides an integrated spiritual experience.

Built using modern Android technologies, the application combines an intuitive interface, multilingual support, local data persistence and background audio playback.
Our Vision
To make Islamic knowledge, spiritual literature and daily supplications more accessible through a thoughtfully designed digital experience.

🌙 Core Features
📖 1. Holy Quran
- Complete index of 114 Surahs and 30 Paras/Juz.
- Makki and Madani classification.
- Arabic Quranic text.
- Urdu, English and Roman Urdu translations.
- Tafsir notes and Surah introductions.
- Adjustable reading typography.
- Quran bookmarks and reading progress.
- Audio playback and offline audio downloads.
🤲 2. Duas Library
Explore an organized collection of Islamic supplications, including:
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
Features include multilingual text, references, audio playback and offline downloads.
🕌 3. Ziyarat Collection
Access important Ziyarat, including:
- Ziyarat Ashura
- Ziyarat Waritha
- Ziyarat Arbaeen
- Ziyarat Aal-e-Yaseen
- Ziyarat Jamia Kabeera
- Ziyarat Aminullah
- Ziyarat of the 14 Masumeen (AS)
Includes historical context and references.
📚 4. Islamic Book Library
Explore important Islamic literature:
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
Includes chapter reading, search, bookmarks and offline caching options.
🌹 5. Ahlul Bayt (AS)
Dedicated information about the 14 Masumeen (AS), including:
- Biographies
- Birth and martyrdom dates
- Historical backgrounds
- Important events
- Teachings and sayings
- Birth and burial locations
📜 6. Shia Islamic Knowledge
Structured educational articles covering:
- Usool-e-Deen
- Furoo-e-Deen
- Wilayat
- Taqleed and Marjaiyat
- Ghadir Khumm
- Hadith al-Thaqalayn
- Karbala and Ashura
- Islamic ethics
- Islamic terminology
⚖️ 7. Fiqh & Masail
A dedicated Islamic jurisprudence section featuring:
- Organized Islamic rulings.
- 12 subject categories.
- References to Ayatullah al-Uzma Sayyid Ali al-Husayni al-Sistani.
- Official reference links to sistani.org.
Important: The application does not present AI-generated fatwas as religious rulings.
📿 8. Amaal & Tasbih
Explore spiritual practices for different occasions:
- Daily Amaal
- Friday Amaal
- Ramadan Amaal
- Laylatul Qadr
- Muharram
- Eid
Also includes an interactive Tasbih-e-Fatima Zahra (SA) counter:
- 34 × Allahu Akbar
- 33 × Alhamdulillah
- 33 × SubhanAllah
Progress is saved locally.
🗓️ 9. Hijri Calendar
- Interactive monthly Hijri calendar.
- Gregorian date equivalents.
- Wiladat and Shahadat occasions.
- Islamic celebrations and important dates.
- Moon-sighting adjustment.
- Occasion reminder settings.
🎧 10. Offline Audio Experience
Powered by Android Media3 and ExoPlayer.
- Background audio playback.
- Lock-screen controls.
- Notification playback controls.
- Playback speed adjustment.
- Repeat modes.
- Resume playback position.
- Resumable audio downloads.
- Offline listening for downloaded content.
🌐 11. Multilingual Experience
Available interface languages:
- English
- Urdu
- Arabic
- Roman Urdu
Supports right-to-left layouts for Urdu and Arabic.
🎨 12. Personalization
- Light theme.
- Dark theme.
- System default theme.
- Adjustable reading preferences.
- Persistent user settings.
- Personal creator profile.
- Local profile photo selection.

🛠️ Technology Stack
Noor-e-Dua is developed using modern Android development technologies.
Technology	Purpose
Kotlin	Primary programming language
Jetpack Compose	Modern declarative UI
Material 3	UI components and design
MVVM	Application architecture
Room Database	Local structured storage
DataStore	Persistent preferences
Hilt	Dependency injection
Kotlin Coroutines	Asynchronous operations
WorkManager	Background tasks
Android Media3	Audio playback
ExoPlayer	Media playback engine
OkHttp	Network requests
Kotlin Serialization	JSON processing
Navigation Compose	Application navigation
🏗️ Architecture
The application follows a modular MVVM-oriented architecture.
Noor-e-Dua/
│
└── NoorEdua-apk/
    │
    ├── app/
    │   └── src/
    │       ├── main/
    │       │   ├── assets/
    │       │   │   ├── quran_complete.json.gz
    │       │   │   └── duas_ziyarat_complete.json.gz
    │       │   │
    │       │   ├── java/
    │       │   │   └── com/example/
    │       │   │       ├── audio/
    │       │   │       ├── core/
    │       │   │       ├── data/
    │       │   │       ├── di/
    │       │   │       └── ui/
    │       │   │
    │       │   └── AndroidManifest.xml
    │       │
    │       └── androidTest/
    │
    ├── gradle/
    ├── app/build.gradle.kts
    ├── build.gradle.kts
    ├── settings.gradle.kts
    ├── gradle.properties
    └── README.md
Data Management
- Room manages structured application data.
- DataStore maintains user preferences and persistent settings.
- Bundled JSON datasets provide locally available religious content.
- ContentImportManager supports importing additional JSON content packs.

📱 Installation
Android Requirements
Requirement	Specification
Operating System	Android
Minimum Version	Android 7.0 (Nougat)
Minimum SDK	API 24
Target SDK	API 36
Architecture	Native AndroidDownload APK
Visit the official GitHub Releases page:

Download Noor-e-Dua

Once an APK release is published, you can download the installation package from there.

💻 Development Setup
Want to explore or build the application yourself?
1. Clone the repository
git clone https://github.com/reyyanking110/Noor-e-Dua.web.git
2. Open the Android project
Open the following directory in Android Studio:
Noor-e-Dua.web/NoorEdua-apk/
3. Build the application
On Linux or macOS:
cd NoorEdua-apk
chmod +x gradlew
./gradlew assembleDebug
On Windows:
cd NoorEdua-apk
.\gradlew.bat assembleDebug
4. Locate the generated APK
NoorEdua-apk/
└── app/
    └── build/
        └── outputs/
            └── apk/
                └── debug/
                    └── app-debug.apk
5. Run Unit Tests
./gradlew :app:testDebugUnitTest
For Windows:
.\gradlew.bat :app:testDebugUnitTest
Note: Release builds require the appropriate signing configuration and keystore credentials.

📦 Offline Content Import
Noor-e-Dua includes a JSON Content Pack Importer for additional structured religious content.

Supported pack types:
{
  "packType": "quran"
}
Supported content categories:
- quran
- duas
- ziyarat
- books
Imported content must follow the application's corresponding data schema.

🔐 Content Integrity & Religious Accuracy
Religious content requires careful handling and reliable references.

Noor-e-Dua is designed around the following principles:
- Avoid inventing Quranic verses, Hadith and supplications.
- Preserve religious references wherever available.
- Provide source links for referenced jurisprudential material.
- Distinguish educational information from official religious rulings.
- Do not represent AI-generated religious answers as verified scholarship.
Users should independently consult qualified religious authorities for matters requiring a religious ruling.

🚀 Project Information
Property	Details
Project Name	Noor-e-Dua
Application Version	1.0
Version Code	1
Platform	Android
Application ID	com.aistudio.nooredua.rzkaqm
Primary Language	Kotlin
UI Framework	Jetpack Compose
Repository Owner	Reyyan Abbas
Repository	Noor-e-Dua.web
🤝 Contributions
Contributions, suggestions and improvements are welcome.

If you discover a bug or have an idea for improving Noor-e-Dua:
1. Open an issue in the repository.
2. Clearly describe the problem or suggestion.
3. Include relevant screenshots or logs when applicable.
4. Submit a pull request for proposed code changes.
Please ensure that religious content contributions include reliable references.

🐛 Issues & Support
Found something that needs attention?

Open a GitHub Issue

Please include:
- A clear description.
- Android version.
- Steps to reproduce the issue.
- Screenshots or error logs when available.

👨‍💻 Creator
<p align="center">
  <strong>Reyyan Abbas</strong>
  <br />
  Developer & Creator of Noor-e-Dua
  <br /><br />
  <a href="https://github.com/reyyanking110">
    <img src="https://img.shields.io/badge/GitHub-reyyanking110-181717?style=for-the-badge&logo=github" />
  </a>
</p>

❤️ A Note of Gratitude
Noor-e-Dua is built with the intention of making Islamic knowledge, supplications and spiritual resources more accessible.

May this effort become a source of beneficial knowledge, reflection and remembrance.

اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَآلِ مُحَمَّدٍ

Allahumma Salli Ala Muhammad wa Aali Muhammad.

<p align="center">
  <strong>NOOR-E-DUA</strong>
  <br />
  <sub>Knowledge • Remembrance • Spirituality</sub>
  <br /><br />
  Made with dedication by Reyyan Abbas.
</p>
