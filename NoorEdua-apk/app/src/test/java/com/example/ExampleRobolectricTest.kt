package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import com.example.audio.AudioDownloadWorker
import com.example.core.calendar.HijriDate
import com.example.core.calendar.OccasionReminderWorker
import com.example.core.localization.AppLanguage
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.NoorDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.NoorRepository
import com.example.data.seed.BundledDatasetMetadata
import com.example.data.seed.ContentImportManager
import com.example.data.seed.DatabaseSeeder
import com.example.data.seed.ImportResult
import com.example.data.seed.QuranSeedData
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appName_matchesNoorEDua() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Noor-e-Dua", appName)
    }

    @Test
    fun roomDatabase_bookmarksAndHistoryPersistAcrossDatabaseCloseAndReopen() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "audit_persist_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)

        try {
            val db1 = Room.databaseBuilder(context, NoorDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .build()
            DatabaseSeeder(db1).ensureSeeded()
            val repo1 = NoorRepository(
                db1.quranDao(),
                db1.supplicationDao(),
                db1.libraryDao(),
                db1.knowledgeDao(),
                db1.userLibraryDao(),
                db1.audioDownloadDao()
            )
            assertTrue(repo1.toggleBookmark("DUA", "dua_kumayl", "Dua Kumayl", "Thursday Nights"))
            assertTrue(repo1.toggleBookmark("BOOK_PASSAGE", "nb_1", "Nahjul Balagha: Sermon 1", "Sermon 1"))
            repo1.recordHistory("MASOOM", "3", "Imam Hussain (AS)", "Martyrs", "Biography")
            db1.close()

            // Reopen database from disk to verify persistence after app restart
            val db2 = Room.databaseBuilder(context, NoorDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .build()
            val repo2 = NoorRepository(
                db2.quranDao(),
                db2.supplicationDao(),
                db2.libraryDao(),
                db2.knowledgeDao(),
                db2.userLibraryDao(),
                db2.audioDownloadDao()
            )
            val persistedBookmarks = repo2.getAllBookmarks().first()
            assertTrue(persistedBookmarks.any { it.id == "DUA:dua_kumayl" })
            assertTrue(persistedBookmarks.any { it.id == "BOOK_PASSAGE:nb_1" })
            assertEquals("nahjul_balagha", repo2.getChapterByIdOnce("nb_1")?.bookId)

            val persistedHistory = repo2.getRecentHistory().first()
            assertTrue(persistedHistory.any { it.id == "MASOOM:3" })
            db2.close()
        } finally {
            dbFile.delete()
            File("${dbFile.absolutePath}-wal").delete()
            File("${dbFile.absolutePath}-shm").delete()
        }
    }

    @Test
    fun databaseSeeder_upgradeMigratesLegacyDeadAudioUrlsWithoutClobberingImportedFullText() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NoorDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val seeder = DatabaseSeeder(db)
            seeder.ensureSeeded()

            // Simulate pre-existing user install with legacy dead URL + user-imported full text
            val oldKumayl = db.supplicationDao().getDuaByIdOnce("dua_kumayl")!!
            db.supplicationDao().insertDuas(
                listOf(
                    oldKumayl.copy(
                        arabicText = "CUSTOM_IMPORTED_FULL_KUMAYL_TEXT",
                        isFullTextIncluded = true,
                        audioUrl = "https://mp3.duas.org/kumayl_abather.mp3"
                    )
                )
            )
            val oldFaraj = db.supplicationDao().getDuaByIdOnce("dua_faraj")!!
            db.supplicationDao().insertDuas(
                listOf(oldFaraj.copy(audioUrl = "https://mp3.duas.org/Misc/dua_faraj_ali_fani.mp3"))
            )

            seeder.ensureSeeded()

            val migratedKumayl = db.supplicationDao().getDuaByIdOnce("dua_kumayl")!!
            assertEquals("CUSTOM_IMPORTED_FULL_KUMAYL_TEXT", migratedKumayl.arabicText)
            assertEquals("https://mp3.duas.org/kumayl_abdulhay.mp3", migratedKumayl.audioUrl)

            val migratedFaraj = db.supplicationDao().getDuaByIdOnce("dua_faraj")!!
            assertEquals("https://mp3.duas.org/Ramdhan%20Special/23Faraj.mp3", migratedFaraj.audioUrl)
        } finally {
            db.close()
        }
    }

    @Test
    fun databaseSeeder_loadsComplete6236AyahQuranAnd19FullDuasZiyaratFromAssets() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NoorDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            DatabaseSeeder(db, context).ensureSeeded()
            val quranDao = db.quranDao()
            val supplicationDao = db.supplicationDao()

            assertEquals(114, quranDao.countSurahs())
            assertEquals(6236, quranDao.countAyahs())

            // Verify all 30 Paras and exact Surah-by-Surah Ayah counts
            for (para in 1..30) {
                assertTrue("Para $para should have Ayahs", quranDao.getAyahsByPara(para).first().isNotEmpty())
            }
            for (surah in QuranSeedData.surahs) {
                val ayahs = quranDao.getAyahsBySurah(surah.surahNumber).first()
                assertEquals("Surah ${surah.surahNumber} Ayah count mismatch", surah.ayahCount, ayahs.size)
            }

            val fatiha1 = quranDao.getAyahById("1:1").first()!!
            assertFalse("Ayah 1:1 must not contain BOM", fatiha1.arabicText.startsWith("\uFEFF"))
            assertTrue(fatiha1.translationSource.contains("Qarai"))

            val kursi = quranDao.getAyahById("2:255").first()!!
            assertTrue(kursi.tafsirSource.contains("Tafsir al-Mizan"))

            val duas = supplicationDao.getAllDuasOnce()
            val ziyarat = supplicationDao.getAllZiyaratOnce()
            assertEquals(17, duas.size)
            assertEquals(9, ziyarat.size)
            assertTrue("All 17 Duas should now have full text", duas.all { it.isFullTextIncluded })
            assertTrue("All 9 Ziyarat should now have full text", ziyarat.all { it.isFullTextIncluded })

            val arafah = supplicationDao.getDuaByIdOnce("dua_arafah")!!
            assertTrue(arafah.arabicText.length > 20_000)
            assertTrue(arafah.translationUr.contains(BundledDatasetMetadata.URDU_SUMMARY_NOTE))
            assertEquals("https://mp3.duas.org/Arafah%20Dua%20Imam%20Hussain%20AbdulHayy.mp3", arafah.audioUrl)

            val jawshan = supplicationDao.getDuaByIdOnce("dua_jawshan_kabeer")!!
            assertTrue(jawshan.arabicText.length > 30_000)

            val ashura = supplicationDao.getZiyaratById("ziyarat_ashura").first()!!
            assertTrue(ashura.arabicText.length > 4_000)
            assertTrue(ashura.sourceReference.contains("Duas.org"))
        } finally {
            db.close()
        }
    }

    @Test
    fun databaseSeeder_backfillsCompleteQuranNonDestructivelyPreservingUserImportedAyah() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NoorDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            // Simulate legacy 47-Ayah seed without asset loader
            DatabaseSeeder(db).ensureSeeded()
            assertEquals(47, db.quranDao().countAyahs())

            val customAyah = QuranSeedData.verifiedAyahs.first().copy(
                id = "2:1",
                surahNumber = 2,
                ayahNumber = 1,
                paraNumber = 1,
                rukuNumber = 1,
                arabicText = "الم",
                translationEn = "USER_CUSTOM_IMPORTED_2_1"
            )
            db.quranDao().insertAyahs(listOf(customAyah))

            // Upgrade seed with asset context
            DatabaseSeeder(db, context).ensureSeeded()

            assertEquals(6236, db.quranDao().countAyahs())
            assertEquals("USER_CUSTOM_IMPORTED_2_1", db.quranDao().getAyahById("2:1").first()?.translationEn)
        } finally {
            db.close()
        }
    }

    @Test
    fun roomMigration1To2_preservesExistingUserDataAndAddsBookMetadataColumns() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_1_2_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)

        try {
            // Create schema matching Room tables, then downgrade islamic_books to v1 & user_version = 1
            val initDb = Room.databaseBuilder(context, NoorDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .build()
            DatabaseSeeder(initDb).ensureSeeded()
            val repoInit = NoorRepository(
                initDb.quranDao(),
                initDb.supplicationDao(),
                initDb.libraryDao(),
                initDb.knowledgeDao(),
                initDb.userLibraryDao(),
                initDb.audioDownloadDao()
            )
            repoInit.toggleBookmark("DUA", "dua_kumayl", "Dua Kumayl", "Thursday")
            repoInit.recordHistory("SURAH", "1", "Al-Fatiha", "Makki", "Ayah 1")
            initDb.close()

            val rawDb = SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READWRITE)
            rawDb.execSQL("ALTER TABLE islamic_books RENAME TO islamic_books_tmp")
            rawDb.execSQL(
                """
                CREATE TABLE islamic_books (
                    id TEXT NOT NULL PRIMARY KEY,
                    titleEn TEXT NOT NULL,
                    titleUr TEXT NOT NULL,
                    titleAr TEXT NOT NULL,
                    author TEXT NOT NULL,
                    era TEXT NOT NULL,
                    category TEXT NOT NULL,
                    descriptionEn TEXT NOT NULL,
                    descriptionUr TEXT NOT NULL,
                    descriptionRoman TEXT NOT NULL,
                    licensingNote TEXT NOT NULL,
                    isDownloaded INTEGER NOT NULL,
                    chapterCount INTEGER NOT NULL
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                INSERT INTO islamic_books (
                    id, titleEn, titleUr, titleAr, author, era, category,
                    descriptionEn, descriptionUr, descriptionRoman, licensingNote, isDownloaded, chapterCount
                )
                SELECT id, titleEn, titleUr, titleAr, author, era, category,
                       descriptionEn, descriptionUr, descriptionRoman, licensingNote, isDownloaded, chapterCount
                FROM islamic_books_tmp
                """.trimIndent()
            )
            rawDb.execSQL("DROP TABLE islamic_books_tmp")
            rawDb.execSQL(
                """
                INSERT INTO downloaded_audio (
                    audioId, title, subtitle, category, remoteUrl, localFilePath,
                    status, progressPercent, totalBytes, downloadedBytes, lastPositionMs, durationMs, updatedAt
                ) VALUES (
                    'dua_kumayl', 'Dua Kumayl', 'Thursday', 'Dua', 'https://mp3.duas.org/kumayl_abdulhay.mp3',
                    '/tmp/kumayl.mp3', 'DOWNLOADED', 100, 1024, 1024, 5000, 10000, 123456
                )
                """.trimIndent()
            )
            rawDb.version = 1
            rawDb.close()

            // Reopen with MIGRATION_1_2 and verify schema validation & user data survival
            val migratedDb = Room.databaseBuilder(context, NoorDatabase::class.java, dbName)
                .addMigrations(NoorDatabase.MIGRATION_1_2)
                .allowMainThreadQueries()
                .build()

            val bookmarks = migratedDb.userLibraryDao().getAllBookmarks().first()
            assertTrue(bookmarks.any { it.id == "DUA:dua_kumayl" })

            val history = migratedDb.userLibraryDao().getRecentHistory().first()
            assertTrue(history.any { it.id == "SURAH:1" })

            val downloaded = migratedDb.audioDownloadDao().getAudioEntryOnce("dua_kumayl")
            assertEquals(5000L, downloaded?.lastPositionMs)

            val bookBeforeRefresh = migratedDb.libraryDao().getBookById("nahjul_balagha").first()!!
            assertFalse(bookBeforeRefresh.isCompleteBook)
            assertEquals("Arabic, English, Urdu, Roman Urdu", bookBeforeRefresh.languages)
            migratedDb.close()
        } finally {
            dbFile.delete()
            File("${dbFile.absolutePath}-wal").delete()
            File("${dbFile.absolutePath}-shm").delete()
        }
    }

    @Test
    fun userPreferences_persistsProfilePhotoLanguageThemeTasbihAndReminders() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserPreferencesRepository(context)
        val photoFile = File(context.filesDir, "audit_profile.jpg").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }

        try {
            repo.setProfilePhotoPath(photoFile.absolutePath)
            repo.setAppLanguage(AppLanguage.URDU)
            repo.setThemeMode(ThemeMode.DARK)
            repo.saveTasbihProgress(19, 1)
            repo.toggleOccasionReminder("muharram_10")

            val prefs = repo.userPreferences.first()
            assertEquals(photoFile.absolutePath, prefs.profilePhotoPath)
            assertEquals(AppLanguage.URDU, prefs.appLanguage)
            assertEquals(ThemeMode.DARK, prefs.themeMode)
            assertEquals(19, prefs.tasbihCount)
            assertEquals(1, prefs.tasbihPhase)
            assertTrue("muharram_10" in prefs.reminderOccasionKeys)

            // Reset cleanly so Compose tests start in predictable English/no-photo state
            repo.setProfilePhotoPath(null)
            repo.setAppLanguage(AppLanguage.ENGLISH)
            repo.setThemeMode(ThemeMode.SYSTEM)
            repo.saveTasbihProgress(0, 0)
            repo.toggleOccasionReminder("muharram_10")
        } finally {
            photoFile.delete()
        }
    }

    @Test
    fun audioDownloadWorker_savesOfflineMp3AndRejects404OrHtmlErrorPages() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NoorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val fakeAudioBytes = ByteArray(1024) { (it % 251).toByte() }
        var offlineMode = false

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                if (offlineMode) throw IOException("Device offline")
                val url = chain.request().url.toString()
                when {
                    url.endsWith("valid.mp3") -> Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .header("Content-Type", "audio/mpeg")
                        .body(fakeAudioBytes.toResponseBody("audio/mpeg".toMediaType()))
                        .build()
                    url.endsWith("html_page.mp3") -> Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .header("Content-Type", "text/html")
                        .body("<html>404</html>".toResponseBody("text/html".toMediaType()))
                        .build()
                    else -> Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(404)
                        .message("Not Found")
                        .header("Content-Type", "text/html")
                        .body("Not Found".toResponseBody("text/html".toMediaType()))
                        .build()
                }
            }
            .build()

        try {
            val dao = db.audioDownloadDao()

            // 1. Valid MP3 download succeeds and file persists offline
            val resultOk = AudioDownloadWorker.executeDownload(
                appContext = context,
                okHttpClient = mockClient,
                audioDownloadDao = dao,
                audioId = "audit_kumayl",
                title = "Dua Kumayl",
                subtitle = "Ramadan",
                category = "Dua",
                remoteUrl = "https://example.org/valid.mp3"
            )
            assertEquals(ListenableWorker.Result.success(), resultOk)
            val saved = dao.getAudioEntryOnce("audit_kumayl")
            assertNotNull(saved)
            assertEquals(AudioDownloadWorker.STATUS_DOWNLOADED, saved!!.status)
            val savedFile = File(saved.localFilePath!!)
            assertTrue(savedFile.exists())

            // Simulate offline disconnection and verify local file bytes remain intact for offline playback
            offlineMode = true
            assertArrayEquals(fakeAudioBytes, savedFile.readBytes())
            offlineMode = false

            // 2. HTTP 404 fails permanently without retry and preserves prior lastPositionMs
            dao.upsertAudioEntry(
                DownloadedAudioEntity(
                    audioId = "audit_missing",
                    title = "Missing Track",
                    subtitle = "",
                    category = "Dua",
                    remoteUrl = "https://example.org/missing.mp3",
                    localFilePath = null,
                    status = AudioDownloadWorker.STATUS_QUEUED,
                    progressPercent = 0,
                    totalBytes = 0L,
                    downloadedBytes = 0L,
                    lastPositionMs = 42_000L,
                    durationMs = 0L,
                    updatedAt = System.currentTimeMillis()
                )
            )
            val result404 = AudioDownloadWorker.executeDownload(
                appContext = context,
                okHttpClient = mockClient,
                audioDownloadDao = dao,
                audioId = "audit_missing",
                title = "Missing Track",
                subtitle = "",
                category = "Dua",
                remoteUrl = "https://example.org/missing.mp3"
            )
            assertEquals(ListenableWorker.Result.failure(), result404)
            val failedEntry = dao.getAudioEntryOnce("audit_missing")!!
            assertEquals(AudioDownloadWorker.STATUS_FAILED, failedEntry.status)
            assertEquals(42_000L, failedEntry.lastPositionMs)

            // 3. HTML masquerading as MP3 fails cleanly
            val resultHtml = AudioDownloadWorker.executeDownload(
                appContext = context,
                okHttpClient = mockClient,
                audioDownloadDao = dao,
                audioId = "audit_html",
                title = "HTML Track",
                subtitle = "",
                category = "Dua",
                remoteUrl = "https://example.org/html_page.mp3"
            )
            assertEquals(ListenableWorker.Result.failure(), resultHtml)
            assertEquals(AudioDownloadWorker.STATUS_FAILED, dao.getAudioEntryOnce("audit_html")!!.status)
        } finally {
            File(context.filesDir, "audio").deleteRecursively()
            db.close()
        }
    }

    @Test
    fun globalSearch_queriesRealDatabaseAcrossArabicUrduEnglishRomanUrduAndBookChapters() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NoorDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            DatabaseSeeder(db).ensureSeeded()
            val repo = NoorRepository(
                db.quranDao(),
                db.supplicationDao(),
                db.libraryDao(),
                db.knowledgeDao(),
                db.userLibraryDao(),
                db.audioDownloadDao()
            )

            // English Surah / Ayah (Ali Quli Qarai translation of 2:255)
            val kursiy = repo.searchAll("All-sustainer").first()
            assertTrue(kursiy.ayahs.any { it.id == "2:255" })

            // Arabic query
            val arabicHit = repo.searchAll("كُرْسِيُّهُ").first()
            assertTrue(arabicHit.ayahs.any { it.id == "2:255" })

            // Urdu query
            val urduHit = repo.searchAll("کمیل").first()
            assertTrue(urduHit.duas.any { it.id == "dua_kumayl" })

            // Roman Urdu transliteration query
            val romanHit = repo.searchAll("waliyyikal-Hujjat").first()
            assertTrue(romanHit.duas.any { it.id == "dua_faraj" })

            // Book chapter query (previously unindexed in searchAll)
            val chapterHit = repo.searchAll("Kitab al-Aql").first()
            assertTrue(chapterHit.bookChapters.any { it.id == "ak_1" && it.bookId == "al_kafi" })

            // Fiqh & Masumeen
            val fiqhHit = repo.searchAll("Khums").first()
            assertTrue(fiqhHit.rulings.any { it.topic == "Khums" })
            val masoomHit = repo.searchAll("Karbala").first()
            assertTrue(masoomHit.masumeen.isNotEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun contentImportManager_importsQuranDuaZiyaratAndBookChaptersFromJson() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NoorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val tempJson = File(context.cacheDir, "test_pack.json")

        try {
            DatabaseSeeder(db).ensureSeeded()
            tempJson.writeText(
                """
                {
                  "packType": "verified_bundle",
                  "ayahs": [
                    {
                      "surahNumber": 2,
                      "ayahNumber": 1,
                      "paraNumber": 1,
                      "arabicText": "الم",
                      "translationEn": "Alif, Lam, Meem.",
                      "translationSource": "Ali Quli Qara'i"
                    }
                  ],
                  "duas": [
                    {
                      "id": "dua_faraj",
                      "titleEn": "Dua al-Faraj",
                      "arabicText": "اَللَّهُمَّ كُنْ لِوَلِيِّكَ",
                      "translationEn": "O Allah, be for Your representative...",
                      "sourceReference": "Mafatih ul Jinan"
                    }
                  ],
                  "ziyarat": [
                    {
                      "id": "ziyarat_ashura",
                      "titleEn": "Ziyarat Ashura",
                      "personality": "Imam Hussain (AS)",
                      "arabicText": "اَلسَّلَامُ عَلَيْكَ يَا أَبَا عَبْدِ اللَّهِ",
                      "translationEn": "Peace be upon you, O Aba Abdillah.",
                      "sourceReference": "Kamil al-Ziyarat"
                    }
                  ],
                  "bookChapters": [
                    {
                      "id": "nb_imported_1",
                      "bookId": "nahjul_balagha",
                      "chapterNumber": 4,
                      "titleEn": "Letter 53: To Malik al-Ashtar",
                      "translationEn": "Be merciful and loving to the people.",
                      "referenceNote": "Nahjul Balagha, Letter 53"
                    }
                  ]
                }
                """.trimIndent()
            )

            val manager = ContentImportManager(context, db)
            val result = manager.importFromUri(Uri.fromFile(tempJson))
            assertTrue(result is ImportResult.Success)
            assertEquals(4, (result as ImportResult.Success).count)

            assertNotNull(db.quranDao().getAyahById("2:1").first())
            assertTrue(db.supplicationDao().getZiyaratById("ziyarat_ashura").first()!!.isFullTextIncluded)
            assertEquals("nahjul_balagha", db.libraryDao().getChapterByIdOnce("nb_imported_1")?.bookId)
        } finally {
            tempJson.delete()
            db.close()
        }
    }

    @Test
    fun occasionReminderWorker_postsRealNotificationWhenPermissionGrantedAndOccasionMatches() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val countPosted = OccasionReminderWorker.dispatchMatchingReminders(
            appContext = context,
            reminderOccasionKeys = setOf("muharram_10"),
            hijriAdjustmentDays = 0,
            todayOverride = HijriDate(1447, 1, 10)
        )
        assertEquals(1, countPosted)
        assertTrue(Shadows.shadowOf(nm).allNotifications.isNotEmpty())
    }

    @Test
    fun composeUi_urduRtlProfileAndPartialZiyaratNoticeAndProfileCleanupWork() {
        composeRule.waitForIdle()

        val continueNodes = composeRule.onAllNodesWithTag("onboarding_continue_button").fetchSemanticsNodes()
        if (continueNodes.isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_continue_button")
                .performScrollTo()
                .performClick()
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("nav_profile").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("nav_profile_rail").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Profile checks (Reyyan Abbas visible, no placeholder contact string, switch to Urdu RTL & back)
        val profileTag = if (composeRule.onAllNodesWithTag("nav_profile").fetchSemanticsNodes().isNotEmpty()) {
            "nav_profile"
        } else {
            "nav_profile_rail"
        }
        composeRule.onNodeWithTag(profileTag).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Reyyan Abbas").assertIsDisplayed()
        composeRule.onAllNodesWithText("Contact: Contact details not yet added").assertCountEquals(0)

        composeRule.onNodeWithTag("profile_list").performScrollToIndex(2)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_lang_ur").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_list").performScrollToIndex(1)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("بانی نورِ دعا").assertIsDisplayed()

        // Switch back to English cleanly
        composeRule.onNodeWithTag("profile_list").performScrollToIndex(2)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_lang_en").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_list").performScrollToIndex(1)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Creator of Noor-e-Dua").assertIsDisplayed()

        // 2. Navigate to Library -> Ziyarat Ashura -> verify complete Duas.org text & absence of partial notice
        val libraryTag = if (composeRule.onAllNodesWithTag("nav_library").fetchSemanticsNodes().isNotEmpty()) {
            "nav_library"
        } else {
            "nav_library_rail"
        }
        composeRule.onNodeWithTag(libraryTag).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("library_tile_ziyarat").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ziyarat_list").performScrollToNode(hasTestTag("ziyarat_card_ziyarat_ashura"))
        composeRule.onNodeWithTag("ziyarat_card_ziyarat_ashura").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Duas.org", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Duas.org", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onAllNodesWithText("Verified Opening & Core Sections Included").assertCountEquals(0)
    }
}
