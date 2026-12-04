package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AudioDownloadDao
import com.example.data.local.KnowledgeDao
import com.example.data.local.LibraryDao
import com.example.data.local.NoorDatabase
import com.example.data.local.QuranDao
import com.example.data.local.SupplicationDao
import com.example.data.local.UserLibraryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideNoorDatabase(@ApplicationContext context: Context): NoorDatabase {
        return Room.databaseBuilder(
            context,
            NoorDatabase::class.java,
            "noor_e_dua.db"
        ).addMigrations(NoorDatabase.MIGRATION_1_2).build()
    }

    @Provides
    fun provideQuranDao(db: NoorDatabase): QuranDao = db.quranDao()

    @Provides
    fun provideSupplicationDao(db: NoorDatabase): SupplicationDao = db.supplicationDao()

    @Provides
    fun provideLibraryDao(db: NoorDatabase): LibraryDao = db.libraryDao()

    @Provides
    fun provideKnowledgeDao(db: NoorDatabase): KnowledgeDao = db.knowledgeDao()

    @Provides
    fun provideUserLibraryDao(db: NoorDatabase): UserLibraryDao = db.userLibraryDao()

    @Provides
    fun provideAudioDownloadDao(db: NoorDatabase): AudioDownloadDao = db.audioDownloadDao()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }
}
