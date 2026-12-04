package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioDownloadManager
import com.example.core.calendar.HijriCalendarEngine
import com.example.core.calendar.HijriDate
import com.example.core.calendar.IslamicOccasion
import com.example.core.calendar.OccasionReminderScheduler
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.FiqhRulingEntity
import com.example.data.local.KnowledgeTopicEntity
import com.example.data.local.MasoomEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.GlobalSearchResults
import com.example.data.repository.NoorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class AhlulBaytViewModel @Inject constructor(
    private val repository: NoorRepository
) : ViewModel() {
    val masumeen: StateFlow<List<MasoomEntity>> = repository.getAllMasumeen()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getMasoom(id: Int): Flow<MasoomEntity?> = repository.getMasoomById(id)

    fun recordOpened(masoom: MasoomEntity) {
        viewModelScope.launch {
            repository.recordHistory("MASOOM", masoom.id.toString(), masoom.titleEn, masoom.epithet, masoom.titleAr)
        }
    }

    fun toggleBookmark(masoom: MasoomEntity) {
        viewModelScope.launch {
            repository.toggleBookmark("MASOOM", masoom.id.toString(), masoom.titleEn, masoom.epithet, masoom.titleAr)
        }
    }
}

@HiltViewModel
class KnowledgeViewModel @Inject constructor(
    private val repository: NoorRepository
) : ViewModel() {
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val topics: StateFlow<List<KnowledgeTopicEntity>> = combine(
        repository.getAllTopics(),
        _selectedCategory
    ) { list, cat ->
        if (cat == "All") list else list.filter { it.category == cat }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun getTopic(id: String): Flow<KnowledgeTopicEntity?> = repository.getTopicById(id)

    fun recordOpened(topic: KnowledgeTopicEntity) {
        viewModelScope.launch {
            repository.recordHistory("ARTICLE", topic.id, topic.titleEn, topic.category, topic.titleAr)
        }
    }

    fun toggleBookmark(topic: KnowledgeTopicEntity) {
        viewModelScope.launch {
            repository.toggleBookmark("ARTICLE", topic.id, topic.titleEn, topic.category, topic.titleAr)
        }
    }
}

@HiltViewModel
class FiqhViewModel @Inject constructor(
    repository: NoorRepository
) : ViewModel() {
    private val _selectedTopic = MutableStateFlow("All")
    val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val rulings: StateFlow<List<FiqhRulingEntity>> = combine(
        repository.getAllRulings(),
        _selectedTopic,
        _query
    ) { list, topic, q ->
        list.filter { r ->
            val matchesTopic = topic == "All" || r.topic == topic
            val trimmed = q.trim()
            val matchesQ = trimmed.isBlank() ||
                r.titleEn.contains(trimmed, true) ||
                r.titleUr.contains(trimmed) ||
                r.rulingTextEn.contains(trimmed, true) ||
                r.topic.contains(trimmed, true)
            matchesTopic && matchesQ
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTopic(topic: String) {
        _selectedTopic.value = topic
    }

    fun updateQuery(q: String) {
        _query.value = q
    }
}

data class CalendarUiState(
    val todayHijri: HijriDate = HijriCalendarEngine.todayHijri(0),
    val viewingYear: Int = todayHijri.year,
    val viewingMonth: Int = todayHijri.month,
    val adjustmentDays: Int = 0,
    val reminderKeys: Set<String> = emptySet(),
    val monthOccasions: List<IslamicOccasion> = emptyList()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _viewingMonthYear = MutableStateFlow(
        HijriCalendarEngine.todayHijri(0).let { it.year to it.month }
    )

    val uiState: StateFlow<CalendarUiState> = combine(
        preferencesRepository.userPreferences,
        _viewingMonthYear
    ) { prefs, (vy, vm) ->
        val today = HijriCalendarEngine.todayHijri(prefs.hijriAdjustmentDays)
        val occasions = HijriCalendarEngine.SHIA_OCCASIONS.filter { it.month == vm }
        CalendarUiState(
            todayHijri = today,
            viewingYear = vy,
            viewingMonth = vm,
            adjustmentDays = prefs.hijriAdjustmentDays,
            reminderKeys = prefs.reminderOccasionKeys,
            monthOccasions = occasions
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CalendarUiState())

    fun nextMonth() {
        val (y, m) = _viewingMonthYear.value
        _viewingMonthYear.value = if (m == 12) (y + 1) to 1 else y to (m + 1)
    }

    fun prevMonth() {
        val (y, m) = _viewingMonthYear.value
        _viewingMonthYear.value = if (m == 1) (y - 1) to 12 else y to (m - 1)
    }

    fun setAdjustmentDays(days: Int) {
        viewModelScope.launch {
            preferencesRepository.setHijriAdjustmentDays(days)
            val keys = preferencesRepository.userPreferences.first().reminderOccasionKeys
            if (keys.isNotEmpty()) {
                OccasionReminderScheduler.syncSchedule(context, keys)
            }
        }
    }

    fun toggleReminder(occasionKey: String) {
        viewModelScope.launch {
            preferencesRepository.toggleOccasionReminder(occasionKey)
            val updatedKeys = preferencesRepository.userPreferences.first().reminderOccasionKeys
            OccasionReminderScheduler.syncSchedule(context, updatedKeys)
        }
    }
}

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val repository: NoorRepository
) : ViewModel() {
    private val _selectedType = MutableStateFlow("ALL")
    val selectedType: StateFlow<String> = _selectedType.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val bookmarks: StateFlow<List<BookmarkEntity>> = combine(
        repository.getAllBookmarks(),
        _selectedType,
        _query
    ) { list, type, q ->
        list.filter { item ->
            val matchesType = type == "ALL" || item.itemType == type
            val trimmed = q.trim()
            val matchesQ = trimmed.isBlank() ||
                item.title.contains(trimmed, true) ||
                item.subtitle.contains(trimmed, true) ||
                item.arabicSnippet.contains(trimmed)
            matchesType && matchesQ
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<ReadingHistoryEntity>> = repository.getRecentHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectType(type: String) {
        _selectedType.value = type
    }

    fun updateQuery(q: String) {
        _query.value = q
    }

    fun removeBookmark(id: String) {
        viewModelScope.launch {
            repository.removeBookmark(id)
        }
    }

    suspend fun resolveBookIdForPassage(chapterId: String): String {
        repository.getChapterByIdOnce(chapterId)?.bookId?.let { return it }
        return when (chapterId.substringBefore('_')) {
            "nb" -> "nahjul_balagha"
            "ss" -> "sahifa_sajjadiya"
            "mj" -> "mafatih_ul_jinan"
            "ak" -> "al_kafi"
            "bh" -> "bihar_ul_anwar"
            "fq" -> "man_la_yahduruhu_al_faqih"
            "th" -> "tahdhib_al_ahkam"
            "is" -> "al_istibsar"
            "ir" -> "kitab_al_irshad"
            "kz" -> "kamil_al_ziyarat"
            else -> chapterId.substringBefore('_')
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: NoorRepository
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val results: StateFlow<GlobalSearchResults> = _query
        .flatMapLatest { q -> repository.searchAll(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GlobalSearchResults())

    val suggestions: List<String> = listOf(
        "Fatihah", "Ayat al-Kursi", "Kumayl", "Ashura",
        "Nahjul Balagha", "Imam Hussain", "Ghadeer", "Wuzu", "Sistani"
    )

    fun updateQuery(q: String) {
        _query.value = q
    }
}

@HiltViewModel
class OfflineAudioViewModel @Inject constructor(
    repository: NoorRepository,
    private val audioDownloadManager: AudioDownloadManager
) : ViewModel() {
    val audioEntries: StateFlow<List<DownloadedAudioEntity>> = repository.getAllAudioEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cancelDownload(audioId: String) = audioDownloadManager.cancelDownload(audioId)
    fun deleteDownload(audioId: String) = audioDownloadManager.deleteDownload(audioId)
    fun retryDownload(item: DownloadedAudioEntity) {
        audioDownloadManager.enqueueDownload(
            item.audioId,
            item.title,
            item.subtitle,
            item.category,
            item.remoteUrl
        )
    }
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    fun savePickedPhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                try {
                    val destFile = File(context.filesDir, "reyyan_profile_photo.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
                } catch (_: Exception) {
                    null
                }
            }
            if (savedPath != null) {
                preferencesRepository.setProfilePhotoPath(savedPath)
            }
        }
    }

    fun removeProfilePhoto() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                File(context.filesDir, "reyyan_profile_photo.jpg").delete()
            }
            preferencesRepository.setProfilePhotoPath(null)
        }
    }
}
