package com.example.data.seed

import android.content.Context
import android.net.Uri
import com.example.data.local.AyahEntity
import com.example.data.local.BookChapterEntity
import com.example.data.local.DuaEntity
import com.example.data.local.NoorDatabase
import com.example.data.local.ZiyaratEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ContentPackJson(
    val packType: String, // "quran_ayahs", "duas", "ziyarat", "book_chapters"
    val ayahs: List<AyahImportDto> = emptyList(),
    val duas: List<DuaImportDto> = emptyList(),
    val ziyarat: List<ZiyaratImportDto> = emptyList(),
    val bookChapters: List<BookChapterImportDto> = emptyList()
)

@Serializable
data class AyahImportDto(
    val surahNumber: Int,
    val ayahNumber: Int,
    val paraNumber: Int = 1,
    val rukuNumber: Int = 1,
    val arabicText: String,
    val translationEn: String,
    val translationUr: String = "",
    val transliterationRoman: String = "",
    val translationSource: String,
    val tafsirNote: String = "",
    val tafsirSource: String = "",
    val audioUrl: String = ""
)

@Serializable
data class DuaImportDto(
    val id: String,
    val titleEn: String,
    val titleUr: String = "",
    val titleAr: String = "",
    val titleRoman: String = "",
    val category: String = "Special Occasion Duas",
    val isPopular: Boolean = false,
    val arabicText: String,
    val translationEn: String,
    val translationUr: String = "",
    val transliterationRoman: String = "",
    val sourceReference: String,
    val virtueNote: String = "",
    val audioUrl: String = "",
    val durationLabel: String = ""
)

@Serializable
data class BookChapterImportDto(
    val id: String,
    val bookId: String,
    val chapterNumber: Int,
    val titleEn: String,
    val titleUr: String = "",
    val titleAr: String = "",
    val arabicText: String = "",
    val translationEn: String,
    val translationUr: String = "",
    val transliterationRoman: String = "",
    val referenceNote: String
)

@Serializable
data class ZiyaratImportDto(
    val id: String,
    val titleEn: String,
    val titleUr: String = "",
    val titleAr: String = "",
    val titleRoman: String = "",
    val personality: String,
    val contextEn: String = "",
    val contextUr: String = "",
    val contextRoman: String = "",
    val arabicText: String,
    val translationEn: String,
    val translationUr: String = "",
    val transliterationRoman: String = "",
    val sourceReference: String,
    val audioUrl: String = ""
)

sealed class ImportResult {
    data class Success(val count: Int, val packType: String) : ImportResult()
    data class Error(val message: String) : ImportResult()
}

@Singleton
class ContentImportManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: NoorDatabase
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun importFromUri(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        try {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return@withContext ImportResult.Error("Unable to open selected JSON file.")
            val pack = json.decodeFromString<ContentPackJson>(raw)
            var importedCount = 0

            if (pack.ayahs.isNotEmpty()) {
                val entities = pack.ayahs.map { dto ->
                    val sPad = dto.surahNumber.toString().padStart(3, '0')
                    val aPad = dto.ayahNumber.toString().padStart(3, '0')
                    AyahEntity(
                        id = "${dto.surahNumber}:${dto.ayahNumber}",
                        surahNumber = dto.surahNumber,
                        ayahNumber = dto.ayahNumber,
                        paraNumber = dto.paraNumber,
                        rukuNumber = dto.rukuNumber,
                        arabicText = dto.arabicText,
                        translationEn = dto.translationEn,
                        translationUr = dto.translationUr,
                        transliterationRoman = dto.transliterationRoman,
                        translationSource = dto.translationSource,
                        tafsirNote = dto.tafsirNote,
                        tafsirSource = dto.tafsirSource,
                        audioUrl = dto.audioUrl.ifBlank {
                            "https://everyayah.com/data/Alafasy_128kbps/${sPad}${aPad}.mp3"
                        }
                    )
                }
                database.quranDao().insertAyahs(entities)
                importedCount += entities.size
            }

            if (pack.duas.isNotEmpty()) {
                val entities = pack.duas.map { dto ->
                    DuaEntity(
                        id = dto.id,
                        titleEn = dto.titleEn,
                        titleUr = dto.titleUr,
                        titleAr = dto.titleAr,
                        titleRoman = dto.titleRoman,
                        category = dto.category,
                        isPopular = dto.isPopular,
                        arabicText = dto.arabicText,
                        translationEn = dto.translationEn,
                        translationUr = dto.translationUr,
                        transliterationRoman = dto.transliterationRoman,
                        sourceReference = dto.sourceReference,
                        virtueNote = dto.virtueNote,
                        isFullTextIncluded = true,
                        audioUrl = dto.audioUrl,
                        durationLabel = dto.durationLabel
                    )
                }
                database.supplicationDao().insertDuas(entities)
                importedCount += entities.size
            }

            if (pack.ziyarat.isNotEmpty()) {
                val entities = pack.ziyarat.map { dto ->
                    ZiyaratEntity(
                        id = dto.id,
                        titleEn = dto.titleEn,
                        titleUr = dto.titleUr,
                        titleAr = dto.titleAr,
                        titleRoman = dto.titleRoman,
                        personality = dto.personality,
                        contextEn = dto.contextEn,
                        contextUr = dto.contextUr,
                        contextRoman = dto.contextRoman,
                        arabicText = dto.arabicText,
                        translationEn = dto.translationEn,
                        translationUr = dto.translationUr,
                        transliterationRoman = dto.transliterationRoman,
                        sourceReference = dto.sourceReference,
                        isFullTextIncluded = true,
                        audioUrl = dto.audioUrl
                    )
                }
                database.supplicationDao().insertZiyarat(entities)
                importedCount += entities.size
            }

            if (pack.bookChapters.isNotEmpty()) {
                val entities = pack.bookChapters.map { dto ->
                    BookChapterEntity(
                        id = dto.id,
                        bookId = dto.bookId,
                        chapterNumber = dto.chapterNumber,
                        titleEn = dto.titleEn,
                        titleUr = dto.titleUr,
                        titleAr = dto.titleAr,
                        arabicText = dto.arabicText,
                        translationEn = dto.translationEn,
                        translationUr = dto.translationUr,
                        transliterationRoman = dto.transliterationRoman,
                        referenceNote = dto.referenceNote
                    )
                }
                database.libraryDao().insertBookChapters(entities)
                importedCount += entities.size
            }

            if (importedCount == 0) {
                ImportResult.Error("No valid Quran, Dua, Ziyarat, or Book entries found in JSON pack.")
            } else {
                ImportResult.Success(importedCount, pack.packType)
            }
        } catch (e: Exception) {
            ImportResult.Error(e.localizedMessage ?: "Failed to parse content pack.")
        }
    }
}
