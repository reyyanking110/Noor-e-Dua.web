package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AmaalEntity
import com.example.data.local.BookChapterEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DuaEntity
import com.example.data.local.IslamicBookEntity
import com.example.data.local.ZiyaratEntity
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

@HiltViewModel
class DuasViewModel @Inject constructor(
    private val repository: NoorRepository
) : ViewModel() {
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val duas: StateFlow<List<DuaEntity>> = combine(
        repository.getAllDuas(),
        _selectedCategory,
        _query
    ) { all, cat, q ->
        all.filter { dua ->
            val matchesCat = cat == "All" || dua.category == cat
            val trimmed = q.trim()
            val matchesQ = trimmed.isBlank() ||
                dua.titleEn.contains(trimmed, true) ||
                dua.titleUr.contains(trimmed) ||
                dua.titleAr.contains(trimmed) ||
                dua.titleRoman.contains(trimmed, true)
            matchesCat && matchesQ
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun updateQuery(q: String) {
        _query.value = q
    }

    fun getDua(id: String): Flow<DuaEntity?> = repository.getDuaById(id)

    fun recordOpened(dua: DuaEntity) {
        viewModelScope.launch {
            repository.recordHistory("DUA", dua.id, dua.titleEn, dua.category, dua.titleAr)
        }
    }

    fun toggleBookmark(dua: DuaEntity) {
        viewModelScope.launch {
            repository.toggleBookmark("DUA", dua.id, dua.titleEn, dua.category, dua.titleAr)
        }
    }
}

@HiltViewModel
class ZiyaratViewModel @Inject constructor(
    private val repository: NoorRepository
) : ViewModel() {
    val ziyaratList: StateFlow<List<ZiyaratEntity>> = repository.getAllZiyarat()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getZiyarat(id: String): Flow<ZiyaratEntity?> = repository.getZiyaratById(id)

    fun recordOpened(item: ZiyaratEntity) {
        viewModelScope.launch {
            repository.recordHistory("ZIYARAT", item.id, item.titleEn, item.personality, item.titleAr)
        }
    }

    fun toggleBookmark(item: ZiyaratEntity) {
        viewModelScope.launch {
            repository.toggleBookmark("ZIYARAT", item.id, item.titleEn, item.personality, item.titleAr)
        }
    }
}

@HiltViewModel
class BooksViewModel @Inject constructor(
    private val repository: NoorRepository
) : ViewModel() {
    val books: StateFlow<List<IslamicBookEntity>> = repository.getAllBooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getBook(bookId: String): Flow<IslamicBookEntity?> = repository.getBookById(bookId)
    fun getChapters(bookId: String, query: String): Flow<List<BookChapterEntity>> =
        repository.searchChaptersInBook(bookId, query)

    fun toggleBookBookmark(book: IslamicBookEntity) {
        viewModelScope.launch {
            repository.toggleBookmark("BOOK", book.id, book.titleEn, book.author, book.titleAr)
        }
    }

    fun recordBookOpened(book: IslamicBookEntity) {
        viewModelScope.launch {
            repository.recordHistory("BOOK", book.id, book.titleEn, book.author, book.titleAr)
        }
    }

    fun togglePassageBookmark(book: IslamicBookEntity, chapter: BookChapterEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(
                itemType = "BOOK_PASSAGE",
                itemId = chapter.id,
                title = "${book.titleEn}: ${chapter.titleEn}",
                subtitle = chapter.referenceNote,
                arabicSnippet = chapter.arabicText
            )
        }
    }
}

@HiltViewModel
class AmaalViewModel @Inject constructor(
    private val repository: NoorRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val amaalList: StateFlow<List<AmaalEntity>> = combine(
        repository.getAllAmaal(),
        _selectedCategory
    ) { list, cat ->
        if (cat == "All") list else list.filter { it.category == cat }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun incrementTasbih(currentCount: Int, currentPhase: Int) {
        val (nextCount, nextPhase) = when (currentPhase) {
            0 -> if (currentCount + 1 >= 34) 0 to 1 else (currentCount + 1) to 0
            1 -> if (currentCount + 1 >= 33) 0 to 2 else (currentCount + 1) to 1
            else -> if (currentCount + 1 >= 33) 0 to 0 else (currentCount + 1) to 2
        }
        viewModelScope.launch {
            preferencesRepository.saveTasbihProgress(nextCount, nextPhase)
        }
    }

    fun resetTasbih() {
        viewModelScope.launch {
            preferencesRepository.saveTasbihProgress(0, 0)
        }
    }
}
