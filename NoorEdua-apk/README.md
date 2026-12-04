# Noor-e-Dua
**Your Complete Islamic Spiritual & Knowledge Companion**

Noor-e-Dua is a native Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3** following an offline-first MVVM architecture.

## Core Modules
- **Home Dashboard**: Assalamu Alaikum greeting, live astronomical Hijri date, global search bar, Featured Dua & Ayah of the Day, Continue Reading Quran, Continue Listening, Daily Amaal, Popular Duas & Ziyarat, Islamic Knowledge, Featured Books, Upcoming Occasions, and Recently Opened history.
- **Holy Quran**: Complete index of all **114 Surahs** and **30 Paras/Juz**, Makki/Madani classification, Ruku counts, Surah introductions, verified Arabic script, Urdu, English, and Roman Urdu translations, Tafsir notes, adjustable font sizes, bookmarks, continue-reading state, Surah/Ayah audio playback, and offline audio downloads.
- **Duas Library**: 12 categories including **Dua Kumayl, Dua Tawassul, Dua Nudba, Dua Arafah, Dua Jawshan Kabeer, Dua Iftitah, Dua Abu Hamza Thumali, Dua Faraj, Dua Mujeer, Dua Mashlool**, and daily supplications with multilingual text, verified references, audio playback, and offline downloads.
- **Ziyarat Module**: **Ziyarat Ashura, Ziyarat Waritha, Ziyarat Arbaeen, Ziyarat Aal-e-Yaseen, Ziyarat Jamia Kabeera, Ziyarat Aminullah**, and Ziyarat of the Masumeen (AS) with historical context and sources.
- **Islamic Book Library**: **Nahjul Balagha, Sahifa Sajjadiya, Mafatih ul Jinan, Al-Kafi, Bihar ul Anwar, Man La Yahduruhu al-Faqih, Tahdhib al-Ahkam, Al-Istibsar, Kitab al-Irshad, Kamil al-Ziyarat** with chapter reading, in-book search, passage bookmarks, and offline cache toggles.
- **Ahlul Bayt (AS) — 14 Masumeen**: Individual biographies with Hijri/Gregorian dates, birth/burial locations, historical background, key events, teachings, and verified sayings.
- **Shia Islamic Knowledge**: 16 structured articles covering Usool-e-Deen, Furoo-e-Deen, Wilayat, Taqleed & Marjaiyat, Ghadir Khumm, Hadith al-Thaqalayn, Karbala & Ashura, Islamic Ethics, and Terminology.
- **Fiqh & Masail**: Verified rulings across 12 topics featuring a dedicated section for **Ayatullah al-Uzma Sayyid Ali al-Husayni al-Sistani** with book/edition references and official `sistani.org` source links. No AI-generated fatwas.
- **Amaal & Tasbih**: Daily, Friday, Ramadan, Laylatul Qadr, Muharram, and Eid Amaal plus an interactive persistent **Tasbih-e-Fatima Zahra (SA)** counter (34 Allahu Akbar, 33 Alhamdulillah, 33 SubhanAllah).
- **Hijri Calendar**: Interactive Hijri monthly calendar with Gregorian equivalents, Shia Wiladat/Shahadat/Eid occasions, moon-sighting day adjustment (`-2` to `+2`), and reminder toggles.
- **Offline Audio System**: Background **Media3 ExoPlayer** (`MediaSessionService`) with lock-screen/notification controls, playback speed, repeat modes, resume position, and **WorkManager** + **OkHttp** resumable audio downloads.
- **Multi-Language & RTL**: English, Urdu (RTL), Arabic (RTL), and Roman Urdu with Light, Dark, and System Default themes.
- **Personal Profile – Reyyan Abbas**: Creator profile with persistent local photo selection via Android Photo Picker (`PickVisualMedia`), language/theme preferences, and Privacy Policy.

## Technical Architecture
- **UI**: Jetpack Compose, Material 3, Navigation Compose (`@Serializable` type-safe routes), adaptive `NavigationBar` / `NavigationRail`, custom typography (`Amiri`, `Noto Nastaliq Urdu`, `Playfair Display`, `Plus Jakarta Sans`).
- **Persistence**: Room (`NoorDatabase`) for structured content, bookmarks, reading history, and download states; DataStore Preferences (`UserPreferencesRepository`) for settings, Tasbih state, Hijri offset, and profile photo path.
- **DI & Background**: Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltWorker`) + WorkManager + Media3.

## Verified Content & JSON Pack Import
To preserve religious accuracy, Noor-e-Dua never invents Quran verses, Hadith, or Duas. Where full external volumes are excluded for bundle size, verified excerpts and references are displayed along with an offline **JSON Content Pack Importer** (`ContentImportManager`) supporting:
- `packType`: `"quran"`, `"duas"`, `"ziyarat"`, or `"books"`
- Array of `ayahs`, `duas`, `ziyarat`, or `bookChapters` objects matching the local schema.

## Building & Testing
```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```
