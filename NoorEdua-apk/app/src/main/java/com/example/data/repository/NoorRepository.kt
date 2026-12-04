package com.example.data.repository

import com.example.data.local.AmaalEntity
import com.example.data.local.AudioDownloadDao
import com.example.data.local.AyahEntity
import com.example.data.local.BookChapterEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.DuaEntity
import com.example.data.local.FiqhRulingEntity
import com.example.data.local.IslamicBookEntity
import com.example.data.local.KnowledgeDao
import com.example.data.local.KnowledgeTopicEntity
import com.example.data.local.LibraryDao
import com.example.data.local.MasoomEntity
import com.example.data.local.ParaEntity
import com.example.data.local.QuranDao
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.SupplicationDao
import com.example.data.local.SurahEntity
import com.example.data.local.UserLibraryDao
import com.example.data.local.ZiyaratEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

data class GlobalSearchResults(
    val surahs: List<SurahEntity> = emptyList(),
    val ayahs: List<AyahEntity> = emptyList(),
    val duas: List<DuaEntity> = emptyList(),
    val ziyarat: List<ZiyaratEntity> = emptyList(),
    val books: List<IslamicBookEntity> = emptyList(),
    val bookChapters: List<BookChapterEntity> = emptyList(),
    val masumeen: List<MasoomEntity> = emptyList(),
    val topics: List<KnowledgeTopicEntity> = emptyList(),
    val rulings: List<FiqhRulingEntity> = emptyList(),
    val amaal: List<AmaalEntity> = emptyList()
) {
    val isEmpty: Boolean
        get() = surahs.isEmpty() && ayahs.isEmpty() && duas.isEmpty() &&
            ziyarat.isEmpty() && books.isEmpty() && bookChapters.isEmpty() &&
            masumeen.isEmpty() && topics.isEmpty() && rulings.isEmpty() && amaal.isEmpty()
}

@Singleton
class NoorRepository @Inject constructor(
    private val quranDao: QuranDao,
    private val supplicationDao: SupplicationDao,
    private val libraryDao: LibraryDao,
    private val knowledgeDao: KnowledgeDao,
    private val userLibraryDao: UserLibraryDao,
    private val audioDownloadDao: AudioDownloadDao
) {
    // Quran
    fun getAllSurahs(): Flow<List<SurahEntity>> = quranDao.getAllSurahs()
    fun getSurahByNumber(surahNumber: Int): Flow<SurahEntity?> = quranDao.getSurahByNumber(surahNumber)
    fun getAllParas(): Flow<List<ParaEntity>> = quranDao.getAllParas()
    fun getAllAyahs(): Flow<List<AyahEntity>> = quranDao.getAllAyahs()
    fun getAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>> = quranDao.getAyahsBySurah(surahNumber)
    fun getAyahsByPara(paraNumber: Int): Flow<List<AyahEntity>> = quranDao.getAyahsByPara(paraNumber)

    // Duas, Ziyarat & Amaal
    fun getAllDuas(): Flow<List<DuaEntity>> = supplicationDao.getAllDuas()
    fun getDuaById(id: String): Flow<DuaEntity?> = supplicationDao.getDuaById(id)
    fun getAllZiyarat(): Flow<List<ZiyaratEntity>> = supplicationDao.getAllZiyarat()
    fun getZiyaratById(id: String): Flow<ZiyaratEntity?> = supplicationDao.getZiyaratById(id)
    fun getAllAmaal(): Flow<List<AmaalEntity>> = supplicationDao.getAllAmaal()
    fun getAmaalById(id: String): Flow<AmaalEntity?> = supplicationDao.getAmaalById(id)

    // Books & Masumeen
    fun getAllBooks(): Flow<List<IslamicBookEntity>> = libraryDao.getAllBooks()
    fun getBookById(bookId: String): Flow<IslamicBookEntity?> = libraryDao.getBookById(bookId)
    fun getChaptersForBook(bookId: String): Flow<List<BookChapterEntity>> = libraryDao.getChaptersForBook(bookId)
    suspend fun getChapterByIdOnce(chapterId: String): BookChapterEntity? = libraryDao.getChapterByIdOnce(chapterId)
    fun searchChaptersInBook(bookId: String, query: String): Flow<List<BookChapterEntity>> =
        if (query.isBlank()) libraryDao.getChaptersForBook(bookId)
        else libraryDao.searchChaptersInBook(bookId, query.trim())

    suspend fun toggleBookDownloaded(bookId: String, downloaded: Boolean) =
        libraryDao.updateBookDownloaded(bookId, downloaded)

    fun getAllMasumeen(): Flow<List<MasoomEntity>> = libraryDao.getAllMasumeen()
    fun getMasoomById(id: Int): Flow<MasoomEntity?> = libraryDao.getMasoomById(id)

    // Knowledge & Fiqh
    fun getAllTopics(): Flow<List<KnowledgeTopicEntity>> = knowledgeDao.getAllTopics()
    fun getTopicById(id: String): Flow<KnowledgeTopicEntity?> = knowledgeDao.getTopicById(id)
    fun getAllRulings(): Flow<List<FiqhRulingEntity>> = knowledgeDao.getAllRulings()

    // Bookmarks & History
    fun getAllBookmarks(): Flow<List<BookmarkEntity>> = userLibraryDao.getAllBookmarks()
    fun isBookmarked(itemType: String, itemId: String): Flow<Boolean> =
        userLibraryDao.isBookmarked("$itemType:$itemId")

    suspend fun toggleBookmark(
        itemType: String,
        itemId: String,
        title: String,
        subtitle: String,
        arabicSnippet: String = ""
    ): Boolean {
        val key = "$itemType:$itemId"
        return if (userLibraryDao.isBookmarkedOnce(key)) {
            userLibraryDao.deleteBookmark(key)
            false
        } else {
            userLibraryDao.insertBookmark(
                BookmarkEntity(
                    id = key,
                    itemType = itemType,
                    itemId = itemId,
                    title = title,
                    subtitle = subtitle,
                    arabicSnippet = arabicSnippet,
                    createdAt = System.currentTimeMillis()
                )
            )
            true
        }
    }

    suspend fun removeBookmark(id: String) = userLibraryDao.deleteBookmark(id)

    fun getRecentHistory(): Flow<List<ReadingHistoryEntity>> = userLibraryDao.getRecentHistory()

    suspend fun recordHistory(
        itemType: String,
        itemId: String,
        title: String,
        subtitle: String,
        progressLabel: String
    ) {
        userLibraryDao.upsertHistory(
            ReadingHistoryEntity(
                id = "$itemType:$itemId",
                itemType = itemType,
                itemId = itemId,
                title = title,
                subtitle = subtitle,
                progressLabel = progressLabel,
                openedAt = System.currentTimeMillis()
            )
        )
    }

    // Audio Downloads
    fun getAllAudioEntries(): Flow<List<DownloadedAudioEntity>> = audioDownloadDao.getAllAudioEntries()
    fun getAudioEntry(audioId: String): Flow<DownloadedAudioEntity?> = audioDownloadDao.getAudioEntry(audioId)

    // Global Search across all modules
    fun searchAll(rawQuery: String): Flow<GlobalSearchResults> {
        val q = rawQuery.trim()
        if (q.isBlank()) return flowOf(GlobalSearchResults())

        val quranFlow = combine(
            quranDao.searchSurahs(q),
            quranDao.searchAyahs(q)
        ) { surahs, ayahs -> surahs to ayahs }

        val supplicationFlow = combine(
            supplicationDao.searchDuas(q),
            supplicationDao.searchZiyarat(q),
            supplicationDao.searchAmaal(q)
        ) { duas, ziyarat, amaal -> Triple(duas, ziyarat, amaal) }

        val libraryFlow = combine(
            libraryDao.searchBooks(q),
            libraryDao.searchBookChapters(q),
            libraryDao.searchMasumeen(q),
            knowledgeDao.searchTopics(q),
            knowledgeDao.searchRulings(q)
        ) { books, chapters, masumeen, topics, rulings ->
            listOf(books, chapters, masumeen, topics, rulings)
        }

        return combine(quranFlow, supplicationFlow, libraryFlow) { quran, supp, lib ->
            @Suppress("UNCHECKED_CAST")
            GlobalSearchResults(
                surahs = quran.first,
                ayahs = quran.second,
                duas = supp.first,
                ziyarat = supp.second,
                amaal = supp.third,
                books = lib[0] as List<IslamicBookEntity>,
                bookChapters = lib[1] as List<BookChapterEntity>,
                masumeen = lib[2] as List<MasoomEntity>,
                topics = lib[3] as List<KnowledgeTopicEntity>,
                rulings = lib[4] as List<FiqhRulingEntity>
            )
        }
    }
}
