package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SurahEntity::class,
        ParaEntity::class,
        AyahEntity::class,
        DuaEntity::class,
        ZiyaratEntity::class,
        IslamicBookEntity::class,
        BookChapterEntity::class,
        MasoomEntity::class,
        KnowledgeTopicEntity::class,
        FiqhRulingEntity::class,
        AmaalEntity::class,
        BookmarkEntity::class,
        ReadingHistoryEntity::class,
        DownloadedAudioEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun supplicationDao(): SupplicationDao
    abstract fun libraryDao(): LibraryDao
    abstract fun knowledgeDao(): KnowledgeDao
    abstract fun userLibraryDao(): UserLibraryDao
    abstract fun audioDownloadDao(): AudioDownloadDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE islamic_books ADD COLUMN isCompleteBook INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE islamic_books ADD COLUMN sourceAttribution TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE islamic_books ADD COLUMN edition TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE islamic_books ADD COLUMN languages TEXT NOT NULL DEFAULT 'Arabic, English, Urdu, Roman Urdu'")
            }
        }
    }
}
