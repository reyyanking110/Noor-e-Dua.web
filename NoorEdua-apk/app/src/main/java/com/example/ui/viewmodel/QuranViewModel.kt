package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.ParaEntity
import com.example.data.local.SurahEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.NoorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuranListUiState(
    val surahs: List<SurahEntity> = emptyList(),
    val paras: List<ParaEntity> = emptyList(),
    val query: String = "",
    val selectedTab: Int = 0 // 0 = Surahs, 1 = Paras
)

@HiltViewModel
class QuranViewModel @Inject constructor(
    private val repository: NoorRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    val listState: StateFlow<QuranListUiState> = combine(
        repository.getAllSurahs(),
        repository.getAllParas(),
        _query,
        _selectedTab
    ) { surahs, paras, q, tab ->
        val trimmed = q.trim()
        val filteredSurahs = if (trimmed.isBlank()) surahs else {
            surahs.filter {
                it.englishName.contains(trimmed, ignoreCase = true) ||
                    it.englishMeaning.contains(trimmed, ignoreCase = true) ||
                    it.arabicName.contains(trimmed) ||
                    it.surahNumber.toString() == trimmed
            }
        }
        val filteredParas = if (trimmed.isBlank()) paras else {
            paras.filter {
                it.englishName.contains(trimmed, ignoreCase = true) ||
                    it.arabicName.contains(trimmed) ||
                    it.paraNumber.toString() == trimmed
            }
        }
        QuranListUiState(
            surahs = filteredSurahs,
            paras = filteredParas,
            query = q,
            selectedTab = tab
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuranListUiState())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateQuery(q: String) {
        _query.value = q
    }

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun getSurah(surahNumber: Int): Flow<SurahEntity?> = repository.getSurahByNumber(surahNumber)
    fun getAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>> = repository.getAyahsBySurah(surahNumber)
    fun getAyahsByPara(paraNumber: Int): Flow<List<AyahEntity>> = repository.getAyahsByPara(paraNumber)

    fun saveLastRead(surahNumber: Int, ayahNumber: Int, surahName: String) {
        viewModelScope.launch {
            preferencesRepository.saveLastQuranPosition(surahNumber, ayahNumber)
            repository.recordHistory(
                itemType = "SURAH",
                itemId = surahNumber.toString(),
                title = "Surah $surahName",
                subtitle = "Ayah $ayahNumber",
                progressLabel = "Surah $surahNumber • Ayah $ayahNumber"
            )
        }
    }

    fun toggleSurahBookmark(surah: SurahEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(
                itemType = "SURAH",
                itemId = surah.surahNumber.toString(),
                title = "${surah.surahNumber}. ${surah.englishName}",
                subtitle = "${surah.revelationType} • ${surah.ayahCount} Ayahs",
                arabicSnippet = surah.arabicName
            )
        }
    }

    fun toggleAyahBookmark(ayah: AyahEntity, surahName: String) {
        viewModelScope.launch {
            repository.toggleBookmark(
                itemType = "AYAH",
                itemId = ayah.id,
                title = "$surahName (${ayah.id})",
                subtitle = ayah.translationEn,
                arabicSnippet = ayah.arabicText
            )
        }
    }
}
