package com.example

import com.example.core.calendar.HijriCalendarEngine
import com.example.core.calendar.HijriDate
import com.example.core.localization.AppLanguage
import com.example.core.localization.stringsFor
import com.example.data.seed.AhlulBaytKnowledgeSeedData
import com.example.data.seed.BooksSeedData
import com.example.data.seed.DuaZiyaratSeedData
import com.example.data.seed.FiqhAmaalSeedData
import com.example.data.seed.QuranSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun quranSeedData_containsAll114Surahs30ParasAndVerifiedAyahs() {
        assertEquals(114, QuranSeedData.surahs.size)
        assertEquals((1..114).toList(), QuranSeedData.surahs.map { it.surahNumber })
        assertEquals(30, QuranSeedData.paras.size)
        assertEquals((1..30).toList(), QuranSeedData.paras.map { it.paraNumber })

        assertTrue(QuranSeedData.surahs.all {
            it.arabicName.isNotBlank() &&
                it.englishName.isNotBlank() &&
                it.audioUrl.startsWith("https://")
        })

        // 47 verified Ayahs across 14 Surahs (7 complete short Surahs + key verified verses)
        assertEquals(47, QuranSeedData.verifiedAyahs.size)
        val ayahsBySurah = QuranSeedData.verifiedAyahs.groupBy { it.surahNumber }
        listOf(1, 97, 103, 108, 112, 113, 114).forEach { sNum ->
            val expectedCount = QuranSeedData.surahs.first { it.surahNumber == sNum }.ayahCount
            assertEquals("Complete Surah $sNum count mismatch", expectedCount, ayahsBySurah[sNum]?.size)
        }
        assertTrue(QuranSeedData.verifiedAyahs.all {
            it.arabicText.isNotBlank() &&
                it.translationEn.isNotBlank() &&
                it.translationUr.isNotBlank() &&
                it.transliterationRoman.isNotBlank() &&
                it.audioUrl.startsWith("https://everyayah.com/")
        })
    }

    @Test
    fun duaZiyaratSeedData_coversCollectionsFlagsAndVerifiedAudioUrls() {
        assertEquals(12, DuaZiyaratSeedData.duaCategories.size)
        assertEquals(17, DuaZiyaratSeedData.duas.size)
        assertEquals(9, DuaZiyaratSeedData.ziyaratList.size)

        val duaIds = DuaZiyaratSeedData.duas.map { it.id }.toSet()
        listOf(
            "dua_kumayl", "dua_tawassul", "dua_nudba", "dua_arafah",
            "dua_jawshan_kabeer", "dua_iftitah", "dua_abu_hamza",
            "dua_faraj", "dua_mujeer", "dua_mashlool"
        ).forEach { id ->
            assertTrue("Missing required Dua: $id", id in duaIds)
        }

        // Complete vs partial-text integrity flags must be honest
        assertEquals(7, DuaZiyaratSeedData.duas.count { it.isFullTextIncluded })
        assertEquals(1, DuaZiyaratSeedData.ziyaratList.count { it.isFullTextIncluded })

        val allAudioUrls = (DuaZiyaratSeedData.duas.map { it.audioUrl } + DuaZiyaratSeedData.ziyaratList.map { it.audioUrl })
            .filter { it.isNotBlank() }
        assertTrue("Expected at least 22 audio URLs, found ${allAudioUrls.size}", allAudioUrls.size >= 22)
        allAudioUrls.forEach { url ->
            assertTrue("URL must be HTTPS: $url", url.startsWith("https://"))
            assertFalse("Unencoded space in URL: $url", url.contains(" "))
            assertFalse("Known dead _abather URL remains: $url", url.contains("_abather"))
            assertFalse("Known dead dua_faraj_ali_fani URL remains: $url", url.contains("dua_faraj_ali_fani"))
        }

        val duaMap = DuaZiyaratSeedData.duas.associateBy { it.id }
        val ziyaratMap = DuaZiyaratSeedData.ziyaratList.associateBy { it.id }
        assertEquals("https://mp3.duas.org/Ramdhan%20Special/23Faraj.mp3", duaMap["dua_faraj"]?.audioUrl)
        assertEquals("https://mp3.duas.org/Arafah%20Dua%20Imam%20Hussain%20AbdulHayy.mp3", duaMap["dua_arafah"]?.audioUrl)
        assertEquals("https://mp3.duas.org/Nudba_AbdulHayyQambar.mp3", duaMap["dua_nudba"]?.audioUrl)
        assertEquals("https://mp3.duas.org/thumali.abdulhay.mp3", duaMap["dua_abu_hamza"]?.audioUrl)
        assertEquals("https://mp3.duas.org/Ziyarat-Ale-Yasin.mp3", ziyaratMap["ziyarat_aal_e_yaseen"]?.audioUrl)
        assertEquals("https://mp3.duas.org/Ziarat-Aminullah-bouahmed.mp3", ziyaratMap["ziyarat_aminullah"]?.audioUrl)
        assertEquals("https://mp3.duas.org/sunday-ziyarat-imamali-as.mp3", ziyaratMap["ziyarat_imam_ali"]?.audioUrl)
        assertEquals("https://mp3.duas.org/sunday-ziyarat-ladyfatima-sa.mp3", ziyaratMap["ziyarat_bibi_fatima"]?.audioUrl)
        assertEquals("https://mp3.duas.org/Ziyarat-of-Imam-Ali-Rida-as.mp3", ziyaratMap["ziyarat_imam_reza"]?.audioUrl)
    }

    @Test
    fun booksMasumeenKnowledgeAndFiqh_containVerifiedContentAndValidSistaniUrls() {
        assertEquals(10, BooksSeedData.books.size)
        assertTrue(BooksSeedData.books.all {
            !it.isCompleteBook &&
                it.sourceAttribution.isNotBlank() &&
                it.edition.isNotBlank() &&
                it.languages.isNotBlank() &&
                it.licensingNote.contains("Curated")
        })
        assertEquals(15, BooksSeedData.chapters.size)
        assertTrue(BooksSeedData.chapters.all {
            it.arabicText.isNotBlank() &&
                it.translationEn.isNotBlank() &&
                it.translationUr.isNotBlank() &&
                it.referenceNote.isNotBlank()
        })

        assertEquals(14, AhlulBaytKnowledgeSeedData.masumeen.size)
        assertEquals((1..14).toList(), AhlulBaytKnowledgeSeedData.masumeen.map { it.id })
        assertTrue(AhlulBaytKnowledgeSeedData.masumeen.all {
            it.biographyEn.length >= 100 &&
                it.biographyUr.isNotBlank() &&
                it.sayingsReference.isNotBlank()
        })

        assertEquals(16, AhlulBaytKnowledgeSeedData.knowledgeTopics.size)
        assertEquals(11, FiqhAmaalSeedData.amaalList.size)
        assertEquals(13, FiqhAmaalSeedData.rulings.size)
        assertTrue(FiqhAmaalSeedData.rulings.all {
            it.marjaName.contains("Sistani") &&
                it.sourceUrl.startsWith("https://www.sistani.org/english/book/") &&
                it.sourceEdition.contains("Educational Summary") &&
                it.rulingTextEn.startsWith("[Educational Summary")
        })

        val legacyBadSegments = listOf("/2116/", "/2167/", "/2195/", "/2200/", "/2261/", "/2281/", "/2293/", "/2357/")
        FiqhAmaalSeedData.rulings.forEach { r ->
            legacyBadSegments.forEach { bad ->
                assertFalse("Legacy wrong Sistani chapter URL in ${r.id}: ${r.sourceUrl}", r.sourceUrl.contains(bad))
            }
        }
        val tayammum = FiqhAmaalSeedData.rulings.first { it.topic == "Tayammum" }
        assertTrue(tayammum.sourceUrl.contains("/2196/"))
        val hajj = FiqhAmaalSeedData.rulings.first { it.topic == "Hajj" }
        assertTrue(hajj.sourceUrl.contains("/2331/"))
    }

    @Test
    fun hijriCalendarEngine_convertsAppliesAdjustmentAndComputesExactUpcomingDays() {
        val base = HijriCalendarEngine.gregorianToHijri(2025, 3, 1, adjustmentDays = 0)
        val plusOne = HijriCalendarEngine.gregorianToHijri(2025, 3, 1, adjustmentDays = 1)
        val minusOne = HijriCalendarEngine.gregorianToHijri(2025, 3, 1, adjustmentDays = -1)

        assertTrue(base.year in 1445..1447)
        assertTrue(base.month in 1..12)
        assertTrue(base.day in 1..30)
        assertFalse(base == plusOne)
        assertFalse(base == minusOne)
        assertEquals(30, HijriCalendarEngine.hijriMonthLength(1446, 1))
        assertEquals(29, HijriCalendarEngine.hijriMonthLength(1446, 2))

        // 1446 is NOT a Hijri leap year (12th month = 29 days). From 25 Dhul Hijjah 1446 to 1 Muharram 1447 is 5 days (25->29 + 1)
        assertFalse(HijriCalendarEngine.isHijriLeapYear(1446))
        val endOf1446 = HijriDate(1446, 12, 25)
        val upcomingFromEnd = HijriCalendarEngine.upcomingOccasions(endOf1446, limit = 1).first()
        assertEquals("muharram_1", upcomingFromEnd.first.key)
        assertEquals(5, upcomingFromEnd.second)

        // From 29 Safar 1446 to 8 Rabi al-Awwal 1446 (month 2 has 29 days) is 9 days
        val endOfSafar = HijriDate(1446, 2, 29)
        val upcomingFromSafar = HijriCalendarEngine.upcomingOccasions(endOfSafar, limit = 2)
        assertEquals("safar_29_30", upcomingFromSafar[0].first.key)
        assertEquals(0, upcomingFromSafar[0].second)
        assertEquals("rabi1_8", upcomingFromSafar[1].first.key)
        assertEquals(8, upcomingFromSafar[1].second)
    }

    @Test
    fun localization_supportsAllFourLanguagesWithCorrectRtlFlags() {
        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.ROMAN_URDU.isRtl)
        assertTrue(AppLanguage.URDU.isRtl)
        assertTrue(AppLanguage.ARABIC.isRtl)

        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang)
            assertTrue(s.appName.isNotBlank())
            assertTrue(s.greeting.isNotBlank())
            assertTrue(s.fiqhDisclaimer.isNotBlank())
            assertTrue(s.hijriDisclaimer.isNotBlank())
        }
    }
}
