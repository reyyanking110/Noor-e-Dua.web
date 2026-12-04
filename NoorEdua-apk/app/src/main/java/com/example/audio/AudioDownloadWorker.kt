package com.example.audio

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.local.AudioDownloadDao
import com.example.data.local.DownloadedAudioEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

@HiltWorker
class AudioDownloadWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val okHttpClient: OkHttpClient,
    private val audioDownloadDao: AudioDownloadDao
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = executeDownload(
        appContext = appContext,
        okHttpClient = okHttpClient,
        audioDownloadDao = audioDownloadDao,
        audioId = inputData.getString(KEY_AUDIO_ID),
        title = inputData.getString(KEY_TITLE),
        subtitle = inputData.getString(KEY_SUBTITLE),
        category = inputData.getString(KEY_CATEGORY),
        remoteUrl = inputData.getString(KEY_REMOTE_URL),
        runAttemptCount = runAttemptCount,
        isStoppedProvider = { isStopped },
        onProgress = { percent -> setProgress(workDataOf(KEY_PROGRESS to percent)) }
    )

    companion object {
        const val KEY_AUDIO_ID = "audio_id"
        const val KEY_TITLE = "title"
        const val KEY_SUBTITLE = "subtitle"
        const val KEY_CATEGORY = "category"
        const val KEY_REMOTE_URL = "remote_url"
        const val KEY_PROGRESS = "progress"

        const val STATUS_QUEUED = "QUEUED"
        const val STATUS_DOWNLOADING = "DOWNLOADING"
        const val STATUS_DOWNLOADED = "DOWNLOADED"
        const val STATUS_FAILED = "FAILED"

        fun sanitizeFileName(id: String): String =
            id.replace(Regex("[^a-zA-Z0-9._-]"), "_")

        internal suspend fun executeDownload(
            appContext: Context,
            okHttpClient: OkHttpClient,
            audioDownloadDao: AudioDownloadDao,
            audioId: String?,
            title: String?,
            subtitle: String?,
            category: String?,
            remoteUrl: String?,
            runAttemptCount: Int = 0,
            isStoppedProvider: () -> Boolean = { false },
            onProgress: suspend (Int) -> Unit = {}
        ): Result = withContext(Dispatchers.IO) {
            val safeAudioId = audioId ?: return@withContext Result.failure()
            val safeTitle = title ?: safeAudioId
            val safeSubtitle = subtitle ?: ""
            val safeCategory = category ?: "Audio"
            val safeUrl = remoteUrl ?: return@withContext Result.failure()

            if (safeUrl.isBlank()) {
                return@withContext Result.failure()
            }

            val audioDir = File(appContext.filesDir, "audio").apply { mkdirs() }
            val finalFile = File(audioDir, "${sanitizeFileName(safeAudioId)}.mp3")
            val partFile = File(audioDir, "${sanitizeFileName(safeAudioId)}.mp3.part")

            var preservedLastPos = 0L
            try {
                val existingBytes = if (partFile.exists()) partFile.length() else 0L
                val existingEntry = audioDownloadDao.getAudioEntryOnce(safeAudioId)
                preservedLastPos = existingEntry?.lastPositionMs ?: 0L

                audioDownloadDao.upsertAudioEntry(
                    DownloadedAudioEntity(
                        audioId = safeAudioId,
                        title = safeTitle,
                        subtitle = safeSubtitle,
                        category = safeCategory,
                        remoteUrl = safeUrl,
                        localFilePath = existingEntry?.localFilePath,
                        status = STATUS_DOWNLOADING,
                        progressPercent = 0,
                        totalBytes = existingEntry?.totalBytes ?: 0L,
                        downloadedBytes = existingBytes,
                        lastPositionMs = preservedLastPos,
                        durationMs = existingEntry?.durationMs ?: 0L,
                        updatedAt = System.currentTimeMillis()
                    )
                )

                val requestBuilder = Request.Builder().url(safeUrl)
                if (existingBytes > 0L) {
                    requestBuilder.addHeader("Range", "bytes=$existingBytes-")
                }

                okHttpClient.newCall(requestBuilder.build()).execute().use { response ->
                    if (!response.isSuccessful && response.code != 206) {
                        if (response.code == 416 && partFile.exists()) {
                            partFile.delete()
                        }
                        markFailed(
                            audioDownloadDao,
                            safeAudioId,
                            safeTitle,
                            safeSubtitle,
                            safeCategory,
                            safeUrl,
                            preservedLastPos,
                            existingEntry?.localFilePath
                        )
                        val isPermanentClientError = response.code in listOf(400, 401, 403, 404, 410)
                        return@withContext if (!isPermanentClientError && runAttemptCount < 2) {
                            Result.retry()
                        } else {
                            Result.failure()
                        }
                    }

                    val contentType = response.header("Content-Type")?.lowercase().orEmpty()
                    if (contentType.startsWith("text/") || contentType.contains("html") || contentType.contains("json")) {
                        if (partFile.exists()) partFile.delete()
                        markFailed(
                            audioDownloadDao,
                            safeAudioId,
                            safeTitle,
                            safeSubtitle,
                            safeCategory,
                            safeUrl,
                            preservedLastPos,
                            existingEntry?.localFilePath
                        )
                        return@withContext Result.failure()
                    }

                    val body = response.body ?: run {
                        markFailed(
                            audioDownloadDao,
                            safeAudioId,
                            safeTitle,
                            safeSubtitle,
                            safeCategory,
                            safeUrl,
                            preservedLastPos,
                            existingEntry?.localFilePath
                        )
                        return@withContext Result.failure()
                    }

                    val isResuming = response.code == 206 && existingBytes > 0L
                    val contentLength = body.contentLength()
                    val totalBytes = if (isResuming && contentLength > 0L) {
                        existingBytes + contentLength
                    } else if (contentLength > 0L) {
                        contentLength
                    } else {
                        0L
                    }

                    var downloaded = if (isResuming) existingBytes else 0L
                    var lastReportedPercent = -1

                    body.byteStream().use { input ->
                        FileOutputStream(partFile, isResuming).use { output ->
                            val buffer = ByteArray(8 * 1024)
                            while (true) {
                                if (isStoppedProvider()) {
                                    return@withContext Result.retry()
                                }
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read

                                val percent = if (totalBytes > 0L) {
                                    ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                } else {
                                    50
                                }
                                if (percent != lastReportedPercent && (percent % 5 == 0 || percent == 99)) {
                                    lastReportedPercent = percent
                                    onProgress(percent)
                                    audioDownloadDao.upsertAudioEntry(
                                        DownloadedAudioEntity(
                                            audioId = safeAudioId,
                                            title = safeTitle,
                                            subtitle = safeSubtitle,
                                            category = safeCategory,
                                            remoteUrl = safeUrl,
                                            localFilePath = existingEntry?.localFilePath,
                                            status = STATUS_DOWNLOADING,
                                            progressPercent = percent,
                                            totalBytes = totalBytes,
                                            downloadedBytes = downloaded,
                                            lastPositionMs = preservedLastPos,
                                            durationMs = existingEntry?.durationMs ?: 0L,
                                            updatedAt = System.currentTimeMillis()
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (finalFile.exists()) finalFile.delete()
                    if (!partFile.renameTo(finalFile)) {
                        partFile.copyTo(finalFile, overwrite = true)
                        partFile.delete()
                    }

                    audioDownloadDao.upsertAudioEntry(
                        DownloadedAudioEntity(
                            audioId = safeAudioId,
                            title = safeTitle,
                            subtitle = safeSubtitle,
                            category = safeCategory,
                            remoteUrl = safeUrl,
                            localFilePath = finalFile.absolutePath,
                            status = STATUS_DOWNLOADED,
                            progressPercent = 100,
                            totalBytes = finalFile.length(),
                            downloadedBytes = finalFile.length(),
                            lastPositionMs = preservedLastPos,
                            durationMs = existingEntry?.durationMs ?: 0L,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
                Result.success()
            } catch (_: Exception) {
                markFailed(audioDownloadDao, safeAudioId, safeTitle, safeSubtitle, safeCategory, safeUrl, preservedLastPos, null)
                if (runAttemptCount < 2) Result.retry() else Result.failure()
            }
        }

        private suspend fun markFailed(
            audioDownloadDao: AudioDownloadDao,
            audioId: String,
            title: String,
            subtitle: String,
            category: String,
            remoteUrl: String,
            lastPos: Long,
            localFilePath: String? = null
        ) {
            audioDownloadDao.upsertAudioEntry(
                DownloadedAudioEntity(
                    audioId = audioId,
                    title = title,
                    subtitle = subtitle,
                    category = category,
                    remoteUrl = remoteUrl,
                    localFilePath = localFilePath,
                    status = STATUS_FAILED,
                    progressPercent = 0,
                    totalBytes = 0L,
                    downloadedBytes = 0L,
                    lastPositionMs = lastPos,
                    durationMs = 0L,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }
}
