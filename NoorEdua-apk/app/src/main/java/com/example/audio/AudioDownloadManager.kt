package com.example.audio

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.local.AudioDownloadDao
import com.example.data.local.DownloadedAudioEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioDownloadManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioDownloadDao: AudioDownloadDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun enqueueDownload(
        audioId: String,
        title: String,
        subtitle: String,
        category: String,
        remoteUrl: String
    ) {
        if (remoteUrl.isBlank()) return

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<AudioDownloadWorker>()
            .setConstraints(constraints)
            .setInputData(
                workDataOf(
                    AudioDownloadWorker.KEY_AUDIO_ID to audioId,
                    AudioDownloadWorker.KEY_TITLE to title,
                    AudioDownloadWorker.KEY_SUBTITLE to subtitle,
                    AudioDownloadWorker.KEY_CATEGORY to category,
                    AudioDownloadWorker.KEY_REMOTE_URL to remoteUrl
                )
            )
            .addTag("audio_$audioId")
            .build()

        scope.launch {
            val existing = audioDownloadDao.getAudioEntryOnce(audioId)
            audioDownloadDao.upsertAudioEntry(
                DownloadedAudioEntity(
                    audioId = audioId,
                    title = title,
                    subtitle = subtitle,
                    category = category,
                    remoteUrl = remoteUrl,
                    localFilePath = existing?.localFilePath,
                    status = AudioDownloadWorker.STATUS_QUEUED,
                    progressPercent = 0,
                    totalBytes = existing?.totalBytes ?: 0L,
                    downloadedBytes = 0L,
                    lastPositionMs = existing?.lastPositionMs ?: 0L,
                    durationMs = existing?.durationMs ?: 0L,
                    updatedAt = System.currentTimeMillis()
                )
            )
            WorkManager.getInstance(context).enqueueUniqueWork(
                "download_$audioId",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    fun cancelDownload(audioId: String) {
        WorkManager.getInstance(context).cancelUniqueWork("download_$audioId")
        scope.launch {
            audioDownloadDao.deleteAudioEntry(audioId)
            val audioDir = File(context.filesDir, "audio")
            File(audioDir, "${AudioDownloadWorker.sanitizeFileName(audioId)}.mp3.part").delete()
        }
    }

    fun deleteDownload(audioId: String) {
        WorkManager.getInstance(context).cancelUniqueWork("download_$audioId")
        scope.launch {
            val entry = audioDownloadDao.getAudioEntryOnce(audioId)
            entry?.localFilePath?.let { path -> File(path).delete() }
            val audioDir = File(context.filesDir, "audio")
            File(audioDir, "${AudioDownloadWorker.sanitizeFileName(audioId)}.mp3").delete()
            File(audioDir, "${AudioDownloadWorker.sanitizeFileName(audioId)}.mp3.part").delete()
            audioDownloadDao.deleteAudioEntry(audioId)
        }
    }
}
