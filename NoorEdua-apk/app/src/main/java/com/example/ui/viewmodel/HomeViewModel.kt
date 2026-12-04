package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.calendar.HijriCalendarEngine
import com.example.core.calendar.HijriDate
import com.example.core.calendar.IslamicOccasion
import com.example.data.local.AmaalEntity
import com.example.data.local.AyahEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.DuaEntity
import com.example.data.local.IslamicBookEntity
import com.example.data.local.KnowledgeTopicEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.SurahEntity
import com.example.data.local.ZiyaratEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.NoorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

data class HomeUiState(
    val hijriDate: HijriDate = HijriCalendarEngine.todayHijri(0),
    val featuredDua: DuaEntity? = null,
    val featuredAyah: AyahEntity? = null,
    val continueSurah: SurahEntity? = null,
    val continueAyahNumber: Int = 1,
    val continueAudio: DownloadedAudioEntity? = null,
    val dailyAmaal: List<AmaalEntity> = emptyList(),
    val popularDuas: List<DuaEntity> = emptyList(),
    val popularZiyarat: List<ZiyaratEntity> = emptyList(),
    val featuredKnowledge: List<KnowledgeTopicEntity> = emptyList(),
    val featuredBooks: List<IslamicBookEntity> = emptyList(),
    val upcomingOccasions: List<Pair<IslamicOccasion, Int>> = emptyList(),
    val recentHistory: List<ReadingHistoryEntity> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: NoorRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    private val coreCollections = combine(
        repository.getAllDuas(),
        repository.getAllZiyarat(),
        repository.getAllAmaal(),
        repository.getAllBooks(),
        repository.getAllTopics()
    ) { duas, ziyarat, amaal, books, topics ->
        listOf(duas, ziyarat, amaal, books, topics)
    }

    private val quranAndPrefs = combine(
        repository.getAllSurahs(),
        repository.getAllAyahs(),
        repository.getAllAudioEntries(),
        repository.getRecentHistory(),
        preferencesRepository.userPreferences
    ) { surahs, verifiedAyahs, audios, history, prefs ->
        listOf(surahs, verifiedAyahs, audios, history, prefs)
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<HomeUiState> = combine(coreCollections, quranAndPrefs) { core, qp ->
        val duas = core[0] as List<DuaEntity>
        val ziyarat = core[1] as List<ZiyaratEntity>
        val amaal = core[2] as List<AmaalEntity>
        val books = core[3] as List<IslamicBookEntity>
        val topics = core[4] as List<KnowledgeTopicEntity>

        val surahs = qp[0] as List<SurahEntity>
        val verifiedAyahs = qp[1] as List<AyahEntity>
        val audios = qp[2] as List<DownloadedAudioEntity>
        val history = qp[3] as List<ReadingHistoryEntity>
        val prefs = qp[4] as com.example.data.preferences.UserPreferences

        val hijri = HijriCalendarEngine.todayHijri(prefs.hijriAdjustmentDays)
        val featuredDua = if (duas.isNotEmpty()) duas[dayOfYear % duas.size] else null
        val featuredAyah = if (verifiedAyahs.isNotEmpty()) verifiedAyahs[dayOfYear % verifiedAyahs.size] else null
        val continueSurah = surahs.firstOrNull { it.surahNumber == prefs.lastQuranSurahId } ?: surahs.firstOrNull()
        val continueAudio = audios.firstOrNull { it.audioId == prefs.lastAudioId } ?: audios.firstOrNull()

        HomeUiState(
            hijriDate = hijri,
            featuredDua = featuredDua,
            featuredAyah = featuredAyah,
            continueSurah = continueSurah,
            continueAyahNumber = prefs.lastQuranAyahNumber,
            continueAudio = continueAudio,
            dailyAmaal = amaal.take(4),
            popularDuas = duas.filter { it.isPopular }.take(6),
            popularZiyarat = ziyarat.take(5),
            featuredKnowledge = topics.take(5),
            featuredBooks = books.take(5),
            upcomingOccasions = HijriCalendarEngine.upcomingOccasions(hijri, limit = 4),
            recentHistory = history.take(6)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
