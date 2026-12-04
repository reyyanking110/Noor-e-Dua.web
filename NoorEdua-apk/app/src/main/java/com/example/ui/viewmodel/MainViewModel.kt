package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioDownloadManager
import com.example.audio.AudioPlaybackManager
import com.example.audio.AudioPlaybackState
import com.example.core.localization.AppLanguage
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.seed.ContentImportManager
import com.example.data.seed.DatabaseSeeder
import com.example.data.seed.ImportResult
import com.example.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val audioPlaybackManager: AudioPlaybackManager,
    private val audioDownloadManager: AudioDownloadManager,
    private val contentImportManager: ContentImportManager,
    private val databaseSeeder: DatabaseSeeder
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val audioState: StateFlow<AudioPlaybackState> = audioPlaybackManager.state

    private val _importMessage = MutableStateFlow<String?>(null)
    val importMessage: StateFlow<String?> = _importMessage.asStateFlow()

    init {
        viewModelScope.launch {
            databaseSeeder.ensureSeeded()
        }
    }

    fun completeOnboarding(language: AppLanguage, themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.completeOnboarding(language, themeMode)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setAppLanguage(language)
        }
    }

    fun setTranslationLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setTranslationLanguage(language)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch {
            preferencesRepository.setArabicFontSize(sizeSp)
        }
    }

    fun setTranslationFontSize(sizeSp: Float) {
        viewModelScope.launch {
            preferencesRepository.setTranslationFontSize(sizeSp)
        }
    }

    fun playAudio(
        audioId: String,
        title: String,
        subtitle: String,
        category: String,
        remoteUrl: String
    ) {
        audioPlaybackManager.playTrack(audioId, title, subtitle, category, remoteUrl)
    }

    fun togglePlayPause() = audioPlaybackManager.togglePlayPause()
    fun seekTo(ms: Long) = audioPlaybackManager.seekTo(ms)
    fun seekBy(deltaMs: Long) = audioPlaybackManager.seekBy(deltaMs)
    fun setPlaybackSpeed(speed: Float) = audioPlaybackManager.setPlaybackSpeed(speed)
    fun cycleRepeatMode() = audioPlaybackManager.cycleRepeatMode()
    fun clearAudioError() = audioPlaybackManager.clearError()
    fun stopAudio() = audioPlaybackManager.stopAndDismiss()

    fun downloadAudio(
        audioId: String,
        title: String,
        subtitle: String,
        category: String,
        remoteUrl: String
    ) {
        audioDownloadManager.enqueueDownload(audioId, title, subtitle, category, remoteUrl)
    }

    fun importContentPack(uri: Uri) {
        viewModelScope.launch {
            when (val res = contentImportManager.importFromUri(uri)) {
                is ImportResult.Success -> _importMessage.value = "Imported ${res.count} verified ${res.packType} entries into local library."
                is ImportResult.Error -> _importMessage.value = res.message
            }
        }
    }

    fun clearImportMessage() {
        _importMessage.value = null
    }
}
