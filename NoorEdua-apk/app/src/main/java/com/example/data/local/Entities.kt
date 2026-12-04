package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val surahNumber: Int,
    val arabicName: String,
    val englishName: String,
    val englishMeaning: String,
    val revelationType: String, // "Makki" or "Madani"
    val ayahCount: Int,
    val juzStart: Int,
    val juzEnd: Int,
    val rukuCount: Int,
    val introductionEn: String,
    val introductionUr: String,
    val introductionRoman: String,
    val tafsirSummary: String,
    val tafsirSource: String,
    val audioUrl: String
)

@Entity(tableName = "paras")
data class ParaEntity(
    @PrimaryKey val paraNumber: Int,
    val arabicName: String,
    val englishName: String,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int
)

@Entity(
    tableName = "ayahs",
    indices = [Index(value = ["surahNumber"]), Index(value = ["paraNumber"])]
)
data class AyahEntity(
    @PrimaryKey val id: String, // e.g., "1:1"
    val surahNumber: Int,
    val ayahNumber: Int,
    val paraNumber: Int,
    val rukuNumber: Int,
    val arabicText: String,
    val translationEn: String,
    val translationUr: String,
    val transliterationRoman: String,
    val translationSource: String,
    val tafsirNote: String,
    val tafsirSource: String,
    val audioUrl: String
)

@Entity(tableName = "duas")
data class DuaEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleUr: String,
    val titleAr: String,
    val titleRoman: String,
    val category: String,
    val isPopular: Boolean,
    val arabicText: String,
    val translationEn: String,
    val translationUr: String,
    val transliterationRoman: String,
    val sourceReference: String,
    val virtueNote: String,
    val isFullTextIncluded: Boolean,
    val audioUrl: String,
    val durationLabel: String
)

@Entity(tableName = "ziyarat")
data class ZiyaratEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleUr: String,
    val titleAr: String,
    val titleRoman: String,
    val personality: String,
    val contextEn: String,
    val contextUr: String,
    val contextRoman: String,
    val arabicText: String,
    val translationEn: String,
    val translationUr: String,
    val transliterationRoman: String,
    val sourceReference: String,
    val isFullTextIncluded: Boolean,
    val audioUrl: String
)

@Entity(tableName = "islamic_books")
data class IslamicBookEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleUr: String,
    val titleAr: String,
    val author: String,
    val era: String,
    val category: String,
    val descriptionEn: String,
    val descriptionUr: String,
    val descriptionRoman: String,
    val licensingNote: String,
    val isDownloaded: Boolean,
    val chapterCount: Int,
    val isCompleteBook: Boolean = false,
    val sourceAttribution: String = "",
    val edition: String = "",
    val languages: String = "Arabic, English, Urdu, Roman Urdu"
)

@Entity(
    tableName = "book_chapters",
    indices = [Index(value = ["bookId"])]
)
data class BookChapterEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val chapterNumber: Int,
    val titleEn: String,
    val titleUr: String,
    val titleAr: String,
    val arabicText: String,
    val translationEn: String,
    val translationUr: String,
    val transliterationRoman: String,
    val referenceNote: String
)

@Entity(tableName = "masumeen")
data class MasoomEntity(
    @PrimaryKey val id: Int,
    val titleEn: String,
    val titleUr: String,
    val titleAr: String,
    val titleRoman: String,
    val epithet: String,
    val birthHijri: String,
    val birthGregorian: String,
    val birthPlace: String,
    val martyrdomHijri: String,
    val martyrdomGregorian: String,
    val burialPlace: String,
    val introEn: String,
    val introUr: String,
    val introRoman: String,
    val biographyEn: String,
    val biographyUr: String,
    val historicalBackground: String,
    val keyEvents: String,
    val teachings: String,
    val verifiedSayings: String,
    val sayingsReference: String
)

@Entity(tableName = "knowledge_topics")
data class KnowledgeTopicEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleUr: String,
    val titleAr: String,
    val titleRoman: String,
    val category: String,
    val beginnerSummaryEn: String,
    val beginnerSummaryUr: String,
    val beginnerSummaryRoman: String,
    val detailedEn: String,
    val detailedUr: String,
    val detailedRoman: String,
    val quranicReferences: String,
    val hadithReferences: String,
    val relatedTopicIds: String
)

@Entity(tableName = "fiqh_rulings")
data class FiqhRulingEntity(
    @PrimaryKey val id: String,
    val topic: String,
    val titleEn: String,
    val titleUr: String,
    val titleRoman: String,
    val marjaName: String,
    val rulingType: String, // OBLIGATORY, RECOMMENDED, OBLIGATORY_PRECAUTION, RECOMMENDED_PRECAUTION, PROHIBITED
    val rulingTextEn: String,
    val rulingTextUr: String,
    val rulingTextRoman: String,
    val sourceBook: String,
    val sourceEdition: String,
    val sourceUrl: String
)

@Entity(tableName = "amaal")
data class AmaalEntity(
    @PrimaryKey val id: String,
    val category: String,
    val titleEn: String,
    val titleUr: String,
    val titleAr: String,
    val titleRoman: String,
    val timing: String,
    val instructionsEn: String,
    val instructionsUr: String,
    val instructionsRoman: String,
    val arabicText: String,
    val translationEn: String,
    val translationUr: String,
    val transliterationRoman: String,
    val reference: String,
    val audioUrl: String,
    val hasTasbihCounter: Boolean
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // "{itemType}:{itemId}"
    val itemType: String,     // SURAH, AYAH, DUA, ZIYARAT, BOOK_PASSAGE, ARTICLE, MASOOM
    val itemId: String,
    val title: String,
    val subtitle: String,
    val arabicSnippet: String,
    val createdAt: Long
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey val id: String, // "{itemType}:{itemId}"
    val itemType: String,
    val itemId: String,
    val title: String,
    val subtitle: String,
    val progressLabel: String,
    val openedAt: Long
)

@Entity(tableName = "downloaded_audio")
data class DownloadedAudioEntity(
    @PrimaryKey val audioId: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val remoteUrl: String,
    val localFilePath: String?,
    val status: String, // QUEUED, DOWNLOADING, DOWNLOADED, FAILED
    val progressPercent: Int,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val lastPositionMs: Long,
    val durationMs: Long,
    val updatedAt: Long
)
