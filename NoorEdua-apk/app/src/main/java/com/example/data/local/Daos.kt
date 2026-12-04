package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM surahs ORDER BY surahNumber ASC")
    fun getAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE surahNumber = :surahNumber")
    fun getSurahByNumber(surahNumber: Int): Flow<SurahEntity?>

    @Query("SELECT * FROM surahs WHERE surahNumber = :surahNumber")
    suspend fun getSurahByNumberOnce(surahNumber: Int): SurahEntity?

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun countSurahs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<SurahEntity>)

    @Query("SELECT * FROM paras ORDER BY paraNumber ASC")
    fun getAllParas(): Flow<List<ParaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParas(paras: List<ParaEntity>)

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun getAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE paraNumber = :paraNumber ORDER BY surahNumber ASC, ayahNumber ASC")
    fun getAyahsByPara(paraNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs ORDER BY surahNumber ASC, ayahNumber ASC")
    fun getAllAyahs(): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE id = :ayahId")
    fun getAyahById(ayahId: String): Flow<AyahEntity?>

    @Query(
        "SELECT * FROM ayahs WHERE arabicText LIKE '%' || :query || '%' " +
            "OR translationEn LIKE '%' || :query || '%' " +
            "OR translationUr LIKE '%' || :query || '%' " +
            "OR transliterationRoman LIKE '%' || :query || '%' " +
            "ORDER BY surahNumber ASC, ayahNumber ASC LIMIT 40"
    )
    fun searchAyahs(query: String): Flow<List<AyahEntity>>

    @Query(
        "SELECT * FROM surahs WHERE arabicName LIKE '%' || :query || '%' " +
            "OR englishName LIKE '%' || :query || '%' " +
            "OR englishMeaning LIKE '%' || :query || '%' " +
            "ORDER BY surahNumber ASC"
    )
    fun searchSurahs(query: String): Flow<List<SurahEntity>>

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun countAyahs(): Int

    @Query("SELECT id FROM ayahs")
    suspend fun getAllAyahIds(): List<String>

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun countAyahs(): Int

    @Query("SELECT id FROM ayahs")
    suspend fun getAllAyahIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)
}

@Dao
interface SupplicationDao {
    @Query("SELECT * FROM duas ORDER BY isPopular DESC, titleEn ASC")
    fun getAllDuas(): Flow<List<DuaEntity>>

    @Query("SELECT * FROM duas")
    suspend fun getAllDuasOnce(): List<DuaEntity>

    @Query("SELECT * FROM duas WHERE id = :id")
    fun getDuaById(id: String): Flow<DuaEntity?>

    @Query("SELECT * FROM duas WHERE id = :id")
    suspend fun getDuaByIdOnce(id: String): DuaEntity?

    @Query(
        "SELECT * FROM duas WHERE titleEn LIKE '%' || :query || '%' " +
            "OR titleUr LIKE '%' || :query || '%' " +
            "OR titleAr LIKE '%' || :query || '%' " +
            "OR titleRoman LIKE '%' || :query || '%' " +
            "OR category LIKE '%' || :query || '%' " +
            "OR arabicText LIKE '%' || :query || '%' " +
            "OR translationEn LIKE '%' || :query || '%' " +
            "OR translationUr LIKE '%' || :query || '%' " +
            "OR transliterationRoman LIKE '%' || :query || '%'"
    )
    fun searchDuas(query: String): Flow<List<DuaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuas(duas: List<DuaEntity>)

    @Query("SELECT * FROM ziyarat ORDER BY titleEn ASC")
    fun getAllZiyarat(): Flow<List<ZiyaratEntity>>

    @Query("SELECT * FROM ziyarat")
    suspend fun getAllZiyaratOnce(): List<ZiyaratEntity>

    @Query("SELECT * FROM ziyarat WHERE id = :id")
    fun getZiyaratById(id: String): Flow<ZiyaratEntity?>

    @Query(
        "SELECT * FROM ziyarat WHERE titleEn LIKE '%' || :query || '%' " +
            "OR titleUr LIKE '%' || :query || '%' " +
            "OR titleAr LIKE '%' || :query || '%' " +
            "OR titleRoman LIKE '%' || :query || '%' " +
            "OR personality LIKE '%' || :query || '%' " +
            "OR arabicText LIKE '%' || :query || '%' " +
            "OR translationEn LIKE '%' || :query || '%' " +
            "OR translationUr LIKE '%' || :query || '%' " +
            "OR transliterationRoman LIKE '%' || :query || '%'"
    )
    fun searchZiyarat(query: String): Flow<List<ZiyaratEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZiyarat(items: List<ZiyaratEntity>)

    @Query("SELECT * FROM amaal ORDER BY category ASC, titleEn ASC")
    fun getAllAmaal(): Flow<List<AmaalEntity>>

    @Query("SELECT * FROM amaal WHERE id = :id")
    fun getAmaalById(id: String): Flow<AmaalEntity?>

    @Query(
        "SELECT * FROM amaal WHERE titleEn LIKE '%' || :query || '%' " +
            "OR titleUr LIKE '%' || :query || '%' " +
            "OR titleRoman LIKE '%' || :query || '%' " +
            "OR category LIKE '%' || :query || '%'"
    )
    fun searchAmaal(query: String): Flow<List<AmaalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAmaal(items: List<AmaalEntity>)
}

@Dao
interface LibraryDao {
    @Query("SELECT * FROM islamic_books ORDER BY titleEn ASC")
    fun getAllBooks(): Flow<List<IslamicBookEntity>>

    @Query("SELECT * FROM islamic_books")
    suspend fun getAllBooksOnce(): List<IslamicBookEntity>

    @Query("SELECT * FROM islamic_books WHERE id = :bookId")
    fun getBookById(bookId: String): Flow<IslamicBookEntity?>

    @Query("UPDATE islamic_books SET isDownloaded = :downloaded WHERE id = :bookId")
    suspend fun updateBookDownloaded(bookId: String, downloaded: Boolean)

    @Query("SELECT * FROM book_chapters WHERE bookId = :bookId ORDER BY chapterNumber ASC")
    fun getChaptersForBook(bookId: String): Flow<List<BookChapterEntity>>

    @Query("SELECT * FROM book_chapters WHERE id = :chapterId")
    fun getChapterById(chapterId: String): Flow<BookChapterEntity?>

    @Query("SELECT * FROM book_chapters WHERE id = :chapterId")
    suspend fun getChapterByIdOnce(chapterId: String): BookChapterEntity?

    @Query(
        "SELECT * FROM book_chapters WHERE bookId = :bookId AND (" +
            "titleEn LIKE '%' || :query || '%' OR titleUr LIKE '%' || :query || '%' " +
            "OR arabicText LIKE '%' || :query || '%' OR translationEn LIKE '%' || :query || '%'" +
            ") ORDER BY chapterNumber ASC"
    )
    fun searchChaptersInBook(bookId: String, query: String): Flow<List<BookChapterEntity>>

    @Query(
        "SELECT * FROM book_chapters WHERE titleEn LIKE '%' || :query || '%' " +
            "OR titleUr LIKE '%' || :query || '%' OR titleAr LIKE '%' || :query || '%' " +
            "OR arabicText LIKE '%' || :query || '%' OR translationEn LIKE '%' || :query || '%' " +
            "OR translationUr LIKE '%' || :query || '%' OR referenceNote LIKE '%' || :query || '%' " +
            "ORDER BY chapterNumber ASC LIMIT 30"
    )
    fun searchBookChapters(query: String): Flow<List<BookChapterEntity>>

    @Query(
        "SELECT * FROM islamic_books WHERE titleEn LIKE '%' || :query || '%' " +
            "OR titleUr LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%' " +
            "OR descriptionEn LIKE '%' || :query || '%'"
    )
    fun searchBooks(query: String): Flow<List<IslamicBookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<IslamicBookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookChapters(chapters: List<BookChapterEntity>)

    @Query("SELECT * FROM masumeen ORDER BY id ASC")
    fun getAllMasumeen(): Flow<List<MasoomEntity>>

    @Query("SELECT * FROM masumeen WHERE id = :id")
    fun getMasoomById(id: Int): Flow<MasoomEntity?>

    @Query(
        "SELECT * FROM masumeen WHERE titleEn LIKE '%' || :query || '%' " +
            "OR titleUr LIKE '%' || :query || '%' OR titleAr LIKE '%' || :query || '%' " +
            "OR epithet LIKE '%' || :query || '%' OR biographyEn LIKE '%' || :query || '%'"
    )
    fun searchMasumeen(query: String): Flow<List<MasoomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMasumeen(items: List<MasoomEntity>)
}

@Dao
interface KnowledgeDao {
    @Query("SELECT * FROM knowledge_topics ORDER BY category ASC, titleEn ASC")
    fun getAllTopics(): Flow<List<KnowledgeTopicEntity>>

    @Query("SELECT * FROM knowledge_topics WHERE id = :id")
    fun getTopicById(id: String): Flow<KnowledgeTopicEntity?>

    @Query(
        "SELECT * FROM knowledge_topics WHERE titleEn LIKE '%' || :query || '%' " +
            "OR titleUr LIKE '%' || :query || '%' OR titleRoman LIKE '%' || :query || '%' " +
            "OR category LIKE '%' || :query || '%' OR detailedEn LIKE '%' || :query || '%'"
    )
    fun searchTopics(query: String): Flow<List<KnowledgeTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<KnowledgeTopicEntity>)

    @Query("SELECT * FROM fiqh_rulings ORDER BY topic ASC, titleEn ASC")
    fun getAllRulings(): Flow<List<FiqhRulingEntity>>

    @Query("SELECT * FROM fiqh_rulings WHERE id = :id")
    fun getRulingById(id: String): Flow<FiqhRulingEntity?>

    @Query(
        "SELECT * FROM fiqh_rulings WHERE topic LIKE '%' || :query || '%' " +
            "OR titleEn LIKE '%' || :query || '%' OR titleUr LIKE '%' || :query || '%' " +
            "OR rulingTextEn LIKE '%' || :query || '%' OR marjaName LIKE '%' || :query || '%'"
    )
    fun searchRulings(query: String): Flow<List<FiqhRulingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRulings(rulings: List<FiqhRulingEntity>)
}

@Dao
interface UserLibraryDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :id)")
    fun isBookmarked(id: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :id)")
    suspend fun isBookmarkedOnce(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    @Query("SELECT * FROM reading_history ORDER BY openedAt DESC LIMIT 20")
    fun getRecentHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(item: ReadingHistoryEntity)
}

@Dao
interface AudioDownloadDao {
    @Query("SELECT * FROM downloaded_audio ORDER BY updatedAt DESC")
    fun getAllAudioEntries(): Flow<List<DownloadedAudioEntity>>

    @Query("SELECT * FROM downloaded_audio WHERE audioId = :audioId")
    fun getAudioEntry(audioId: String): Flow<DownloadedAudioEntity?>

    @Query("SELECT * FROM downloaded_audio WHERE audioId = :audioId")
    suspend fun getAudioEntryOnce(audioId: String): DownloadedAudioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudioEntry(entry: DownloadedAudioEntity)

    @Query("UPDATE downloaded_audio SET lastPositionMs = :positionMs, durationMs = :durationMs, updatedAt = :updatedAt WHERE audioId = :audioId")
    suspend fun updatePlaybackPosition(audioId: String, positionMs: Long, durationMs: Long, updatedAt: Long)

    @Query("DELETE FROM downloaded_audio WHERE audioId = :audioId")
    suspend fun deleteAudioEntry(audioId: String)
}
