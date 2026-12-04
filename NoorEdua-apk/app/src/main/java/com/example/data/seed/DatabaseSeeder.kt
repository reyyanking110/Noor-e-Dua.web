package com.example.data.seed

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.DuaEntity
import com.example.data.local.NoorDatabase
import com.example.data.local.ZiyaratEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val database: NoorDatabase,
    @ApplicationContext private val context: Context?
) {
    constructor(database: NoorDatabase) : this(database, null)

    private val mutex = Mutex()

    suspend fun ensureSeeded() = mutex.withLock {
        withContext(Dispatchers.IO) {
            val quranDao = database.quranDao()
            val supplicationDao = database.supplicationDao()
            val libraryDao = database.libraryDao()
            val knowledgeDao = database.knowledgeDao()

            val bundleItems = context?.let {
                runCatching { BundledDatasetLoader.loadDuasAndZiyaratBundle(it) }.getOrNull()
            }.orEmpty()

            if (quranDao.countSurahs() == 0) {
                val ayahsToSeed = context?.let {
                    runCatching { BundledDatasetLoader.loadCompleteQuranAyahs(it) }.getOrNull()
                } ?: QuranSeedData.verifiedAyahs

                val enrichedDuas = DuaZiyaratSeedData.duas.map { mergeDuaWithBundle(it, bundleItems["dua:${it.id}"]) }
                val enrichedZiyarat = DuaZiyaratSeedData.ziyaratList.map { mergeZiyaratWithBundle(it, bundleItems["ziyarat:${it.id}"]) }

                database.withTransaction {
                    quranDao.insertParas(QuranSeedData.paras)
                    quranDao.insertSurahs(QuranSeedData.surahs)
                    ayahsToSeed.chunked(500).forEach { chunk ->
                        quranDao.insertAyahs(chunk)
                    }

                    supplicationDao.insertDuas(enrichedDuas)
                    supplicationDao.insertZiyarat(enrichedZiyarat)
                    supplicationDao.insertAmaal(FiqhAmaalSeedData.amaalList)

                    libraryDao.insertBooks(BooksSeedData.books)
                    libraryDao.insertBookChapters(BooksSeedData.chapters)
                    libraryDao.insertMasumeen(AhlulBaytKnowledgeSeedData.masumeen)

                    knowledgeDao.insertTopics(AhlulBaytKnowledgeSeedData.knowledgeTopics)
                    knowledgeDao.insertRulings(FiqhAmaalSeedData.rulings)
                }
            } else {
                // Backfill complete Quran if database previously only held curated subset, preserving user-imported Ayahs
                if (context != null && quranDao.countAyahs() < BundledDatasetMetadata.QURAN_TOTAL_AYAHS) {
                    val completeAyahs = runCatching { BundledDatasetLoader.loadCompleteQuranAyahs(context) }.getOrNull()
                    if (!completeAyahs.isNullOrEmpty()) {
                        val existingIds = quranDao.getAllAyahIds().toHashSet()
                        val missingAyahs = completeAyahs.filter { it.id !in existingIds }
                        if (missingAyahs.isNotEmpty()) {
                            database.withTransaction {
                                missingAyahs.chunked(500).forEach { chunk ->
                                    quranDao.insertAyahs(chunk)
                                }
                            }
                        }
                    }
                }

                // Sync Duas while preserving any user-imported custom full-text items
                val existingDuas = supplicationDao.getAllDuasOnce().associateBy { it.id }
                val updatedDuas = DuaZiyaratSeedData.duas.mapNotNull { seeded ->
                    val current = existingDuas[seeded.id] ?: return@mapNotNull mergeDuaWithBundle(seeded, bundleItems["dua:${seeded.id}"])
                    val bundleItem = bundleItems["dua:${seeded.id}"]
                    val hasLegacyDeadUrl = current.audioUrl.contains("_abather") ||
                        current.audioUrl.contains("dua_faraj_ali_fani")
                    val preferredAudio = bundleItem?.audioUrl?.takeIf { it.isNotBlank() } ?: seeded.audioUrl

                    if (!current.isFullTextIncluded && bundleItem != null) {
                        mergeDuaWithBundle(
                            current.copy(
                                audioUrl = if (hasLegacyDeadUrl || current.audioUrl.isBlank()) preferredAudio else current.audioUrl,
                                durationLabel = current.durationLabel.ifBlank { seeded.durationLabel }
                            ),
                            bundleItem
                        )
                    } else if (preferredAudio != current.audioUrl &&
                        (!current.isFullTextIncluded || hasLegacyDeadUrl || (current.audioUrl.isBlank() && preferredAudio.isNotBlank()))
                    ) {
                        current.copy(
                            audioUrl = preferredAudio,
                            durationLabel = current.durationLabel.ifBlank { seeded.durationLabel }
                        )
                    } else {
                        null
                    }
                }
                if (updatedDuas.isNotEmpty()) {
                    supplicationDao.insertDuas(updatedDuas)
                }

                // Sync Ziyarat while preserving any user-imported custom full-text items
                val existingZiyarat = supplicationDao.getAllZiyaratOnce().associateBy { it.id }
                val updatedZiyarat = DuaZiyaratSeedData.ziyaratList.mapNotNull { seeded ->
                    val current = existingZiyarat[seeded.id] ?: return@mapNotNull mergeZiyaratWithBundle(seeded, bundleItems["ziyarat:${seeded.id}"])
                    val bundleItem = bundleItems["ziyarat:${seeded.id}"]
                    val hasLegacyDeadUrl = current.audioUrl.contains("_abather")
                    val preferredAudio = bundleItem?.audioUrl?.takeIf { it.isNotBlank() } ?: seeded.audioUrl

                    if (!current.isFullTextIncluded && bundleItem != null) {
                        mergeZiyaratWithBundle(
                            current.copy(
                                audioUrl = if (hasLegacyDeadUrl || current.audioUrl.isBlank()) preferredAudio else current.audioUrl
                            ),
                            bundleItem
                        )
                    } else if (preferredAudio != current.audioUrl &&
                        (!current.isFullTextIncluded || hasLegacyDeadUrl || (current.audioUrl.isBlank() && preferredAudio.isNotBlank()))
                    ) {
                        current.copy(audioUrl = preferredAudio)
                    } else {
                        null
                    }
                }
                if (updatedZiyarat.isNotEmpty()) {
                    supplicationDao.insertZiyarat(updatedZiyarat)
                }

                // Refresh books metadata while preserving user's isDownloaded state, and refresh Sistani Fiqh metadata
                val existingBooks = libraryDao.getAllBooksOnce().associateBy { it.id }
                libraryDao.insertBooks(
                    BooksSeedData.books.map { seededBook ->
                        val prev = existingBooks[seededBook.id]
                        if (prev != null) seededBook.copy(isDownloaded = prev.isDownloaded) else seededBook
                    }
                )
                knowledgeDao.insertRulings(FiqhAmaalSeedData.rulings)
            }
        }
    }

    private fun mergeDuaWithBundle(dua: DuaEntity, item: SupplicationBundleItemDto?): DuaEntity {
        if (item == null) return dua
        val urWithNote = if (dua.translationUr.contains(BundledDatasetMetadata.URDU_SUMMARY_NOTE)) {
            dua.translationUr
        } else {
            "${BundledDatasetMetadata.URDU_SUMMARY_NOTE}\n${dua.translationUr}"
        }
        val refWithSource = if (item.sourceNote.isNotBlank() && !dua.sourceReference.contains("Duas.org")) {
            "${dua.sourceReference} • Source: ${item.sourceNote}"
        } else {
            dua.sourceReference
        }
        return dua.copy(
            arabicText = item.arabicText,
            translationEn = item.translationEn,
            transliterationRoman = item.transliterationRoman,
            translationUr = urWithNote,
            sourceReference = refWithSource,
            isFullTextIncluded = true,
            audioUrl = dua.audioUrl.ifBlank { item.audioUrl }
        )
    }

    private fun mergeZiyaratWithBundle(ziyarat: ZiyaratEntity, item: SupplicationBundleItemDto?): ZiyaratEntity {
        if (item == null) return ziyarat
        val urWithNote = if (ziyarat.translationUr.contains(BundledDatasetMetadata.URDU_SUMMARY_NOTE)) {
            ziyarat.translationUr
        } else {
            "${BundledDatasetMetadata.URDU_SUMMARY_NOTE}\n${ziyarat.translationUr}"
        }
        val refWithSource = if (item.sourceNote.isNotBlank() && !ziyarat.sourceReference.contains("Duas.org")) {
            "${ziyarat.sourceReference} • Source: ${item.sourceNote}"
        } else {
            ziyarat.sourceReference
        }
        return ziyarat.copy(
            arabicText = item.arabicText,
            translationEn = item.translationEn,
            transliterationRoman = item.transliterationRoman,
            translationUr = urWithNote,
            sourceReference = refWithSource,
            isFullTextIncluded = true,
            audioUrl = ziyarat.audioUrl.ifBlank { item.audioUrl }
        )
    }
}
