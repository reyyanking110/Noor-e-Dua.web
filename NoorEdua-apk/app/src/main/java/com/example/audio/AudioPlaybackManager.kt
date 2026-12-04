package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.local.AudioDownloadDao
import com.example.data.local.DownloadedAudioEntity
import com.example.data.preferences.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

enum class RepeatModeOption(val label: String) {
    OFF("Off"),
    ONE("Repeat One"),
    ALL("Repeat All")
}

data class AudioPlaybackState(
    val activeAudioId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "",
    val remoteUrl: String = "",
    val isPlayingOfflineFile: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
    val errorMessage: String? = null
) {
    val hasActiveTrack: Boolean get() = activeAudioId.isNotBlank()
}

@Singleton
class AudioPlaybackManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioDownloadDao: AudioDownloadDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var tickerJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying, isBuffering = false) }
            if (isPlaying) startProgressTicker() else saveProgressNow()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            val dur = controller?.duration?.takeIf { it > 0L } ?: _state.value.durationMs
            _state.update { it.copy(isBuffering = buffering, durationMs = dur) }
            if (playbackState == Player.STATE_ENDED) {
                saveProgressNow()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val offlineNote = if (_state.value.isPlayingOfflineFile) {
                "Offline audio file could not be decoded."
            } else {
                "Unable to stream audio. Check your internet connection or download for offline listening."
            }
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = offlineNote
                )
            }
        }
    }

    private suspend fun ensureController(): MediaController? {
        controller?.let { return it }
        return try {
            val token = SessionToken(context, ComponentName(context, NoorAudioService::class.java))
            val built = MediaController.Builder(context, token).buildAsync().await()
            built.addListener(playerListener)
            controller = built
            built
        } catch (_: Exception) {
            null
        }
    }

    fun playTrack(
        audioId: String,
        title: String,
        subtitle: String,
        category: String,
        remoteUrl: String,
        startFromSavedPosition: Boolean = true
    ) {
        scope.launch {
            val entry = audioDownloadDao.getAudioEntryOnce(audioId)
            val localFile = entry?.localFilePath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0L }

            val targetUri = when {
                localFile != null -> Uri.fromFile(localFile)
                remoteUrl.isNotBlank() -> Uri.parse(remoteUrl)
                else -> {
                    _state.update {
                        it.copy(
                            activeAudioId = audioId,
                            title = title,
                            subtitle = subtitle,
                            category = category,
                            isPlaying = false,
                            errorMessage = "Audio recitation source is not yet available for this entry."
                        )
                    }
                    return@launch
                }
            }

            val ctrl = ensureController()
            if (ctrl == null) {
                _state.update {
                    it.copy(
                        activeAudioId = audioId,
                        title = title,
                        subtitle = subtitle,
                        errorMessage = "Could not start media playback service."
                    )
                }
                return@launch
            }

            val resumeMs = if (startFromSavedPosition) (entry?.lastPositionMs ?: 0L) else 0L

            val metadata = MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(subtitle.ifBlank { "Noor-e-Dua" })
                .setAlbumTitle(category)
                .build()

            val mediaItem = MediaItem.Builder()
                .setMediaId(audioId)
                .setUri(targetUri)
                .setMediaMetadata(metadata)
                .build()

            _state.update {
                it.copy(
                    activeAudioId = audioId,
                    title = title,
                    subtitle = subtitle,
                    category = category,
                    remoteUrl = remoteUrl,
                    isPlayingOfflineFile = localFile != null,
                    isBuffering = localFile == null,
                    positionMs = resumeMs,
                    durationMs = entry?.durationMs ?: 0L,
                    errorMessage = null
                )
            }

            ctrl.setMediaItem(mediaItem, resumeMs)
            ctrl.playbackParameters = PlaybackParameters(_state.value.playbackSpeed)
            ctrl.repeatMode = when (_state.value.repeatMode) {
                RepeatModeOption.OFF -> Player.REPEAT_MODE_OFF
                RepeatModeOption.ONE -> Player.REPEAT_MODE_ONE
                RepeatModeOption.ALL -> Player.REPEAT_MODE_ALL
            }
            ctrl.prepare()
            ctrl.play()

            // Ensure an entry exists for resume tracking
            if (entry == null) {
                audioDownloadDao.upsertAudioEntry(
                    DownloadedAudioEntity(
                        audioId = audioId,
                        title = title,
                        subtitle = subtitle,
                        category = category,
                        remoteUrl = remoteUrl,
                        localFilePath = null,
                        status = "STREAM_HISTORY",
                        progressPercent = 0,
                        totalBytes = 0L,
                        downloadedBytes = 0L,
                        lastPositionMs = resumeMs,
                        durationMs = 0L,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            preferencesRepository.saveLastAudioPlayback(audioId, title, resumeMs)
        }
    }

    fun togglePlayPause() {
        val ctrl = controller ?: return
        if (ctrl.isPlaying) {
            ctrl.pause()
        } else {
            _state.update { it.copy(errorMessage = null) }
            if (ctrl.playbackState == Player.STATE_ENDED) {
                ctrl.seekTo(0L)
            }
            ctrl.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val ctrl = controller ?: return
        val clamped = positionMs.coerceAtLeast(0L)
        ctrl.seekTo(clamped)
        _state.update { it.copy(positionMs = clamped) }
        saveProgressNow()
    }

    fun seekBy(deltaMs: Long) {
        val ctrl = controller ?: return
        val target = (ctrl.currentPosition + deltaMs).coerceAtLeast(0L)
        seekTo(target)
    }

    fun setPlaybackSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        controller?.setPlaybackParameters(PlaybackParameters(speed))
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatModeOption.OFF -> RepeatModeOption.ONE
            RepeatModeOption.ONE -> RepeatModeOption.ALL
            RepeatModeOption.ALL -> RepeatModeOption.OFF
        }
        _state.update { it.copy(repeatMode = next) }
        controller?.repeatMode = when (next) {
            RepeatModeOption.OFF -> Player.REPEAT_MODE_OFF
            RepeatModeOption.ONE -> Player.REPEAT_MODE_ONE
            RepeatModeOption.ALL -> Player.REPEAT_MODE_ALL
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun stopAndDismiss() {
        saveProgressNow()
        tickerJob?.cancel()
        controller?.stop()
        _state.value = AudioPlaybackState()
    }

    private fun startProgressTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            var tick = 0
            while (true) {
                val ctrl = controller
                if (ctrl != null && ctrl.isPlaying) {
                    val pos = ctrl.currentPosition.coerceAtLeast(0L)
                    val dur = ctrl.duration.takeIf { it > 0L } ?: _state.value.durationMs
                    _state.update { it.copy(positionMs = pos, durationMs = dur) }
                    tick++
                    if (tick % 5 == 0) {
                        persistPosition(pos, dur)
                    }
                }
                delay(500L)
            }
        }
    }

    private fun saveProgressNow() {
        val pos = controller?.currentPosition?.coerceAtLeast(0L) ?: _state.value.positionMs
        val dur = controller?.duration?.takeIf { it > 0L } ?: _state.value.durationMs
        scope.launch { persistPosition(pos, dur) }
    }

    private suspend fun persistPosition(pos: Long, dur: Long) {
        val id = _state.value.activeAudioId
        val title = _state.value.title
        if (id.isNotBlank()) {
            audioDownloadDao.updatePlaybackPosition(id, pos, dur, System.currentTimeMillis())
            preferencesRepository.saveLastAudioPlayback(id, title, pos)
        }
    }
}
