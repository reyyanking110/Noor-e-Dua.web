package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.core.localization.LocalStrings
import com.example.data.preferences.UserPreferences
import com.example.ui.components.FullAudioPlayerSheet
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.AmaalScreen
import com.example.ui.screens.BookReaderScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.BooksLibraryScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DuaDetailScreen
import com.example.ui.screens.DuasListScreen
import com.example.ui.screens.FiqhScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KnowledgeDetailScreen
import com.example.ui.screens.KnowledgeHubScreen
import com.example.ui.screens.LibraryHubScreen
import com.example.ui.screens.MasoomDetailScreen
import com.example.ui.screens.MasumeenListScreen
import com.example.ui.screens.OfflineAudioScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuranListScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.ZiyaratDetailScreen
import com.example.ui.screens.ZiyaratListScreen
import com.example.ui.viewmodel.AhlulBaytViewModel
import com.example.ui.viewmodel.AmaalViewModel
import com.example.ui.viewmodel.BookmarksViewModel
import com.example.ui.viewmodel.BooksViewModel
import com.example.ui.viewmodel.CalendarViewModel
import com.example.ui.viewmodel.DuasViewModel
import com.example.ui.viewmodel.FiqhViewModel
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.KnowledgeViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.OfflineAudioViewModel
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.QuranViewModel
import com.example.ui.viewmodel.SearchViewModel
import com.example.ui.viewmodel.ZiyaratViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// ---------------------------------------------------------------------------
// TYPE-SAFE NAVIGATION ROUTES (@Serializable)
// ---------------------------------------------------------------------------

@Serializable object HomeRoute
@Serializable object QuranRoute
@Serializable data class QuranSurahRoute(val surahNumber: Int)
@Serializable data class QuranParaRoute(val paraNumber: Int)
@Serializable object LibraryRoute
@Serializable object BookmarksRoute
@Serializable object ProfileRoute
@Serializable object DuasRoute
@Serializable data class DuaDetailRoute(val duaId: String)
@Serializable object ZiyaratRoute
@Serializable data class ZiyaratDetailRoute(val ziyaratId: String)
@Serializable object BooksRoute
@Serializable data class BookDetailRoute(val bookId: String)
@Serializable object MasumeenRoute
@Serializable data class MasoomDetailRoute(val masoomId: Int)
@Serializable object KnowledgeRoute
@Serializable data class KnowledgeDetailRoute(val topicId: String)
@Serializable data class FiqhRoute(val initialTopic: String? = null)
@Serializable object AmaalRoute
@Serializable object CalendarRoute
@Serializable object SearchRoute
@Serializable object OfflineAudioRoute

private data class TopLevelTab(
    val route: Any,
    val tag: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun NoorAppShell(
    mainViewModel: MainViewModel,
    preferences: UserPreferences
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val strings = LocalStrings.current

    val audioState by mainViewModel.audioState.collectAsStateWithLifecycle()
    val importMessage by mainViewModel.importMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showFullPlayer by remember { mutableStateOf(false) }

    LaunchedEffect(importMessage) {
        importMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearImportMessage()
        }
    }

    val topTabs = listOf(
        TopLevelTab(HomeRoute, "nav_home", strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        TopLevelTab(QuranRoute, "nav_quran", strings.navQuran, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
        TopLevelTab(LibraryRoute, "nav_library", strings.navLibrary, Icons.AutoMirrored.Filled.LibraryBooks, Icons.AutoMirrored.Outlined.LibraryBooks),
        TopLevelTab(BookmarksRoute, "nav_bookmarks", strings.navBookmarks, Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks),
        TopLevelTab(ProfileRoute, "nav_profile", strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person)
    )

    val showTopLevelNav = currentDestination == null || topTabs.any { tab ->
        currentDestination.hasRoute(tab.route::class)
    }

    fun navigateTopTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (showFullPlayer && audioState.hasActiveTrack) {
        FullAudioPlayerSheet(
            audioState = audioState,
            onDismiss = { showFullPlayer = false },
            onTogglePlayPause = mainViewModel::togglePlayPause,
            onSeekTo = mainViewModel::seekTo,
            onSeekBy = mainViewModel::seekBy,
            onSpeedChange = mainViewModel::setPlaybackSpeed,
            onCycleRepeat = mainViewModel::cycleRepeatMode
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                Column {
                    MiniAudioPlayerBar(
                        audioState = audioState,
                        onOpenFullPlayer = { showFullPlayer = true },
                        onTogglePlayPause = mainViewModel::togglePlayPause,
                        onClose = mainViewModel::stopAudio
                    )
                    if (!useRail && showTopLevelNav) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentDestination?.hasRoute(tab.route::class) == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && showTopLevelNav) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("${tab.tag}_rail")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        modifier = Modifier
                            .widthIn(max = 960.dp)
                            .fillMaxSize()
                    ) {
                        composable<HomeRoute> {
                            val homeVm: HomeViewModel = hiltViewModel()
                            val state by homeVm.uiState.collectAsStateWithLifecycle()
                            HomeScreen(
                                state = state,
                                onOpenSearch = { navController.navigate(SearchRoute) },
                                onOpenQuranSurah = { s -> navController.navigate(QuranSurahRoute(s)) },
                                onOpenDua = { id -> navController.navigate(DuaDetailRoute(id)) },
                                onOpenDuasLibrary = { navController.navigate(DuasRoute) },
                                onOpenZiyarat = { id -> navController.navigate(ZiyaratDetailRoute(id)) },
                                onOpenZiyaratLibrary = { navController.navigate(ZiyaratRoute) },
                                onOpenBook = { id -> navController.navigate(BookDetailRoute(id)) },
                                onOpenBooksLibrary = { navController.navigate(BooksRoute) },
                                onOpenKnowledgeTopic = { id -> navController.navigate(KnowledgeDetailRoute(id)) },
                                onOpenKnowledgeHub = { navController.navigate(KnowledgeRoute) },
                                onOpenAmaal = { navController.navigate(AmaalRoute) },
                                onOpenCalendar = { navController.navigate(CalendarRoute) },
                                onOpenOfflineAudio = { navController.navigate(OfflineAudioRoute) },
                                onPlayAudio = mainViewModel::playAudio,
                                onOpenMasoom = { id -> navController.navigate(MasoomDetailRoute(id)) }
                            )
                        }

                        composable<QuranRoute> {
                            val quranVm: QuranViewModel = hiltViewModel()
                            val state by quranVm.listState.collectAsStateWithLifecycle()
                            val bookmarks by quranVm.bookmarks.collectAsStateWithLifecycle()
                            val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }
                            QuranListScreen(
                                state = state,
                                bookmarkedIds = bookmarkedIds,
                                onQueryChange = quranVm::updateQuery,
                                onSelectTab = quranVm::selectTab,
                                onOpenSurah = { s -> navController.navigate(QuranSurahRoute(s)) },
                                onOpenPara = { p -> navController.navigate(QuranParaRoute(p)) },
                                onToggleSurahBookmark = quranVm::toggleSurahBookmark,
                                onPlaySurahAudio = { s ->
                                    mainViewModel.playAudio(
                                        audioId = "surah_${s.surahNumber}",
                                        title = "Surah ${s.englishName}",
                                        subtitle = "${s.arabicName} • ${s.revelationType}",
                                        category = "Quran",
                                        remoteUrl = s.audioUrl
                                    )
                                }
                            )
                        }

                        composable<QuranSurahRoute> { entry ->
                            val route = entry.toRoute<QuranSurahRoute>()
                            val quranVm: QuranViewModel = hiltViewModel()
                            QuranReaderScreen(
                                surahNumber = route.surahNumber,
                                paraNumber = null,
                                quranViewModel = quranVm,
                                preferences = preferences,
                                onBack = { navController.popBackStack() },
                                onTranslationLanguageChange = mainViewModel::setTranslationLanguage,
                                onArabicFontSizeChange = mainViewModel::setArabicFontSize,
                                onTranslationFontSizeChange = mainViewModel::setTranslationFontSize,
                                onThemeModeChange = mainViewModel::setThemeMode,
                                onPlayAudio = mainViewModel::playAudio,
                                onDownloadAudio = mainViewModel::downloadAudio,
                                onImportJsonUri = mainViewModel::importContentPack
                            )
                        }

                        composable<QuranParaRoute> { entry ->
                            val route = entry.toRoute<QuranParaRoute>()
                            val quranVm: QuranViewModel = hiltViewModel()
                            QuranReaderScreen(
                                surahNumber = null,
                                paraNumber = route.paraNumber,
                                quranViewModel = quranVm,
                                preferences = preferences,
                                onBack = { navController.popBackStack() },
                                onTranslationLanguageChange = mainViewModel::setTranslationLanguage,
                                onArabicFontSizeChange = mainViewModel::setArabicFontSize,
                                onTranslationFontSizeChange = mainViewModel::setTranslationFontSize,
                                onThemeModeChange = mainViewModel::setThemeMode,
                                onPlayAudio = mainViewModel::playAudio,
                                onDownloadAudio = mainViewModel::downloadAudio,
                                onImportJsonUri = mainViewModel::importContentPack
                            )
                        }

                        composable<LibraryRoute> {
                            LibraryHubScreen(
                                onOpenDuas = { navController.navigate(DuasRoute) },
                                onOpenZiyarat = { navController.navigate(ZiyaratRoute) },
                                onOpenAmaal = { navController.navigate(AmaalRoute) },
                                onOpenBooks = { navController.navigate(BooksRoute) },
                                onOpenAhlulBayt = { navController.navigate(MasumeenRoute) },
                                onOpenKnowledge = { navController.navigate(KnowledgeRoute) },
                                onOpenFiqh = { navController.navigate(FiqhRoute()) },
                                onOpenCalendar = { navController.navigate(CalendarRoute) },
                                onOpenOfflineAudio = { navController.navigate(OfflineAudioRoute) },
                                onImportJsonUri = mainViewModel::importContentPack
                            )
                        }

                        composable<DuasRoute> {
                            val duasVm: DuasViewModel = hiltViewModel()
                            DuasListScreen(
                                viewModel = duasVm,
                                onBack = { navController.popBackStack() },
                                onOpenDua = { id -> navController.navigate(DuaDetailRoute(id)) },
                                onPlayAudio = mainViewModel::playAudio
                            )
                        }

                        composable<DuaDetailRoute> { entry ->
                            val route = entry.toRoute<DuaDetailRoute>()
                            val duasVm: DuasViewModel = hiltViewModel()
                            DuaDetailScreen(
                                duaId = route.duaId,
                                viewModel = duasVm,
                                preferences = preferences,
                                onBack = { navController.popBackStack() },
                                onTranslationLanguageChange = mainViewModel::setTranslationLanguage,
                                onArabicFontSizeChange = mainViewModel::setArabicFontSize,
                                onTranslationFontSizeChange = mainViewModel::setTranslationFontSize,
                                onThemeModeChange = mainViewModel::setThemeMode,
                                onPlayAudio = mainViewModel::playAudio,
                                onDownloadAudio = mainViewModel::downloadAudio,
                                onImportJsonUri = mainViewModel::importContentPack
                            )
                        }

                        composable<ZiyaratRoute> {
                            val ziyaratVm: ZiyaratViewModel = hiltViewModel()
                            ZiyaratListScreen(
                                viewModel = ziyaratVm,
                                onBack = { navController.popBackStack() },
                                onOpenZiyarat = { id -> navController.navigate(ZiyaratDetailRoute(id)) },
                                onPlayAudio = mainViewModel::playAudio
                            )
                        }

                        composable<ZiyaratDetailRoute> { entry ->
                            val route = entry.toRoute<ZiyaratDetailRoute>()
                            val ziyaratVm: ZiyaratViewModel = hiltViewModel()
                            ZiyaratDetailScreen(
                                ziyaratId = route.ziyaratId,
                                viewModel = ziyaratVm,
                                preferences = preferences,
                                onBack = { navController.popBackStack() },
                                onTranslationLanguageChange = mainViewModel::setTranslationLanguage,
                                onArabicFontSizeChange = mainViewModel::setArabicFontSize,
                                onTranslationFontSizeChange = mainViewModel::setTranslationFontSize,
                                onThemeModeChange = mainViewModel::setThemeMode,
                                onPlayAudio = mainViewModel::playAudio,
                                onDownloadAudio = mainViewModel::downloadAudio,
                                onImportJsonUri = mainViewModel::importContentPack
                            )
                        }

                        composable<BooksRoute> {
                            val booksVm: BooksViewModel = hiltViewModel()
                            BooksLibraryScreen(
                                viewModel = booksVm,
                                onBack = { navController.popBackStack() },
                                onOpenBook = { id -> navController.navigate(BookDetailRoute(id)) }
                            )
                        }

                        composable<BookDetailRoute> { entry ->
                            val route = entry.toRoute<BookDetailRoute>()
                            val booksVm: BooksViewModel = hiltViewModel()
                            BookReaderScreen(
                                bookId = route.bookId,
                                viewModel = booksVm,
                                preferences = preferences,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<MasumeenRoute> {
                            val vm: AhlulBaytViewModel = hiltViewModel()
                            MasumeenListScreen(
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                                onOpenMasoom = { id -> navController.navigate(MasoomDetailRoute(id)) }
                            )
                        }

                        composable<MasoomDetailRoute> { entry ->
                            val route = entry.toRoute<MasoomDetailRoute>()
                            val vm: AhlulBaytViewModel = hiltViewModel()
                            MasoomDetailScreen(
                                masoomId = route.masoomId,
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                                preferences = preferences
                            )
                        }

                        composable<KnowledgeRoute> {
                            val vm: KnowledgeViewModel = hiltViewModel()
                            val topics by vm.topics.collectAsStateWithLifecycle()
                            val cat by vm.selectedCategory.collectAsStateWithLifecycle()
                            KnowledgeHubScreen(
                                topics = topics,
                                selectedCategory = cat,
                                onSelectCategory = vm::selectCategory,
                                onOpenTopic = { id -> navController.navigate(KnowledgeDetailRoute(id)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<KnowledgeDetailRoute> { entry ->
                            val route = entry.toRoute<KnowledgeDetailRoute>()
                            val vm: KnowledgeViewModel = hiltViewModel()
                            val topic by vm.getTopic(route.topicId).collectAsStateWithLifecycle(initialValue = null)
                            val allTopics by vm.topics.collectAsStateWithLifecycle()
                            val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
                            KnowledgeDetailScreen(
                                topic = topic,
                                allTopics = allTopics,
                                bookmarks = bookmarks,
                                preferences = preferences,
                                onRecordOpened = vm::recordOpened,
                                onToggleBookmark = vm::toggleBookmark,
                                onOpenRelatedTopic = { id -> navController.navigate(KnowledgeDetailRoute(id)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<FiqhRoute> { entry ->
                            val route = entry.toRoute<FiqhRoute>()
                            val vm: FiqhViewModel = hiltViewModel()
                            LaunchedEffect(route.initialTopic) {
                                route.initialTopic?.let(vm::selectTopic)
                            }
                            val rulings by vm.rulings.collectAsStateWithLifecycle()
                            val topic by vm.selectedTopic.collectAsStateWithLifecycle()
                            val query by vm.query.collectAsStateWithLifecycle()
                            FiqhScreen(
                                rulings = rulings,
                                selectedTopic = topic,
                                query = query,
                                preferences = preferences,
                                onSelectTopic = vm::selectTopic,
                                onQueryChange = vm::updateQuery,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<AmaalRoute> {
                            val vm: AmaalViewModel = hiltViewModel()
                            val amaal by vm.amaalList.collectAsStateWithLifecycle()
                            val cat by vm.selectedCategory.collectAsStateWithLifecycle()
                            AmaalScreen(
                                amaalList = amaal,
                                selectedCategory = cat,
                                preferences = preferences,
                                onSelectCategory = vm::selectCategory,
                                onIncrementTasbih = vm::incrementTasbih,
                                onResetTasbih = vm::resetTasbih,
                                onPlayAudio = mainViewModel::playAudio,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<CalendarRoute> {
                            val vm: CalendarViewModel = hiltViewModel()
                            val state by vm.uiState.collectAsStateWithLifecycle()
                            CalendarScreen(
                                state = state,
                                onPrevMonth = vm::prevMonth,
                                onNextMonth = vm::nextMonth,
                                onAdjustmentChange = vm::setAdjustmentDays,
                                onToggleReminder = vm::toggleReminder,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<SearchRoute> {
                            val vm: SearchViewModel = hiltViewModel()
                            val query by vm.query.collectAsStateWithLifecycle()
                            val results by vm.results.collectAsStateWithLifecycle()
                            GlobalSearchScreen(
                                query = query,
                                results = results,
                                suggestions = vm.suggestions,
                                onQueryChange = vm::updateQuery,
                                onOpenSurah = { s -> navController.navigate(QuranSurahRoute(s)) },
                                onOpenDua = { id -> navController.navigate(DuaDetailRoute(id)) },
                                onOpenZiyarat = { id -> navController.navigate(ZiyaratDetailRoute(id)) },
                                onOpenBook = { id -> navController.navigate(BookDetailRoute(id)) },
                                onOpenMasoom = { id -> navController.navigate(MasoomDetailRoute(id)) },
                                onOpenTopic = { id -> navController.navigate(KnowledgeDetailRoute(id)) },
                                onOpenFiqh = { topic -> navController.navigate(FiqhRoute(topic)) },
                                onOpenAmaal = { navController.navigate(AmaalRoute) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<OfflineAudioRoute> {
                            val vm: OfflineAudioViewModel = hiltViewModel()
                            val entries by vm.audioEntries.collectAsStateWithLifecycle()
                            OfflineAudioScreen(
                                entries = entries,
                                onPlay = { item ->
                                    mainViewModel.playAudio(
                                        audioId = item.audioId,
                                        title = item.title,
                                        subtitle = item.subtitle,
                                        category = item.category,
                                        remoteUrl = item.remoteUrl
                                    )
                                },
                                onRetry = vm::retryDownload,
                                onCancel = vm::cancelDownload,
                                onDelete = vm::deleteDownload,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<BookmarksRoute> {
                            val vm: BookmarksViewModel = hiltViewModel()
                            val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
                            val history by vm.history.collectAsStateWithLifecycle()
                            val selectedType by vm.selectedType.collectAsStateWithLifecycle()
                            val query by vm.query.collectAsStateWithLifecycle()
                            BookmarksScreen(
                                bookmarks = bookmarks,
                                history = history,
                                selectedType = selectedType,
                                query = query,
                                onSelectType = vm::selectType,
                                onQueryChange = vm::updateQuery,
                                onRemoveBookmark = vm::removeBookmark,
                                onOpenItem = { itemType, itemId ->
                                    when (itemType) {
                                        "SURAH" -> itemId.toIntOrNull()?.let { navController.navigate(QuranSurahRoute(it)) }
                                        "AYAH" -> itemId.substringBefore(':').toIntOrNull()?.let { navController.navigate(QuranSurahRoute(it)) }
                                        "DUA" -> navController.navigate(DuaDetailRoute(itemId))
                                        "ZIYARAT" -> navController.navigate(ZiyaratDetailRoute(itemId))
                                        "BOOK" -> navController.navigate(BookDetailRoute(itemId))
                                        "BOOK_PASSAGE" -> coroutineScope.launch {
                                            val bookId = vm.resolveBookIdForPassage(itemId)
                                            if (bookId.isNotBlank()) navController.navigate(BookDetailRoute(bookId))
                                        }
                                        "ARTICLE" -> navController.navigate(KnowledgeDetailRoute(itemId))
                                        "MASOOM" -> itemId.toIntOrNull()?.let { navController.navigate(MasoomDetailRoute(it)) }
                                    }
                                }
                            )
                        }

                        composable<ProfileRoute> {
                            val vm: ProfileViewModel = hiltViewModel()
                            ProfileScreen(
                                preferences = preferences,
                                onPickProfilePhoto = vm::savePickedPhoto,
                                onRemoveProfilePhoto = vm::removeProfilePhoto,
                                onAppLanguageChange = mainViewModel::setAppLanguage,
                                onThemeModeChange = mainViewModel::setThemeMode,
                                onOpenOfflineAudio = { navController.navigate(OfflineAudioRoute) },
                                onImportJsonUri = mainViewModel::importContentPack
                            )
                        }
                    }
                }
            }
        }
    }
}
