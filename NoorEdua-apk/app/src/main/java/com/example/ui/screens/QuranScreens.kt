package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalStrings
import com.example.data.local.AyahEntity
import com.example.data.local.ParaEntity
import com.example.data.local.SurahEntity
import com.example.data.preferences.UserPreferences
import com.example.data.seed.BundledDatasetMetadata
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MultilingualReligiousTextBlock
import com.example.ui.components.NoorTopBar
import com.example.ui.components.ReadingSettingsSheet
import com.example.ui.components.SurahNumberBadge
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareTextContent
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.arabicScriptTextStyle
import com.example.ui.viewmodel.QuranListUiState
import com.example.ui.viewmodel.QuranViewModel

@Composable
fun QuranListScreen(
    state: QuranListUiState,
    bookmarkedIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenPara: (Int) -> Unit,
    onToggleSurahBookmark: (SurahEntity) -> Unit,
    onPlaySurahAudio: (SurahEntity) -> Unit
) {
    val strings = LocalStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = strings.holyQuran,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        Text(
            text = "${BundledDatasetMetadata.QURAN_TOTAL_SURAHS} Surahs • ${BundledDatasetMetadata.QURAN_TOTAL_AYAHS} Ayahs • ${BundledDatasetMetadata.QURAN_TOTAL_JAZ} Juz • ${BundledDatasetMetadata.QURAN_ARABIC_EDITION} (v${BundledDatasetMetadata.QURAN_VERSION})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
        )
        Text(
            text = "${BundledDatasetMetadata.QURAN_TOTAL_SURAHS} Surahs • ${BundledDatasetMetadata.QURAN_TOTAL_AYAHS} Ayahs • ${BundledDatasetMetadata.QURAN_TOTAL_JAZ} Juz • ${BundledDatasetMetadata.QURAN_ARABIC_EDITION} (v${BundledDatasetMetadata.QURAN_VERSION})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
        )

        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search 114 Surahs or 30 Paras…") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("quran_search_input")
        )

        Spacer(Modifier.height(10.dp))

        TabRow(selectedTabIndex = state.selectedTab) {
            Tab(
                selected = state.selectedTab == 0,
                onClick = { onSelectTab(0) },
                text = { Text(strings.surahsTab) },
                modifier = Modifier.testTag("quran_surahs_tab")
            )
            Tab(
                selected = state.selectedTab == 1,
                onClick = { onSelectTab(1) },
                text = { Text(strings.parasTab) },
                modifier = Modifier.testTag("quran_paras_tab")
            )
        }

        if (state.selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.surahs, key = { it.surahNumber }) { surah ->
                    val isBookmarked = "SURAH:${surah.surahNumber}" in bookmarkedIds
                    SurahRowCard(
                        surah = surah,
                        isBookmarked = isBookmarked,
                        onClick = { onOpenSurah(surah.surahNumber) },
                        onToggleBookmark = { onToggleSurahBookmark(surah) },
                        onPlay = { onPlaySurahAudio(surah) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.paras, key = { it.paraNumber }) { para ->
                    ParaRowCard(para = para, onClick = { onOpenPara(para.paraNumber) })
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahEntity,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("surah_card_${surah.surahNumber}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SurahNumberBadge(number = surah.surahNumber)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.englishName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${surah.englishMeaning} • ${surah.revelationType} • ${surah.ayahCount} Ayahs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = surah.arabicName,
                style = arabicScriptTextStyle(22f),
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(onClick = onPlay, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${surah.englishName}")
            }
            IconButton(onClick = onToggleBookmark, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = "Bookmark Surah",
                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ParaRowCard(para: ParaEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("para_card_${para.paraNumber}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SurahNumberBadge(number = para.paraNumber)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Para ${para.paraNumber}: ${para.englishName}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Surah ${para.startSurah}:${para.startAyah} – ${para.endSurah}:${para.endAyah}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(para.arabicName, style = arabicScriptTextStyle(22f), color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun QuranReaderScreen(
    surahNumber: Int?,
    paraNumber: Int?,
    quranViewModel: QuranViewModel,
    preferences: UserPreferences,
    onBack: () -> Unit,
    onTranslationLanguageChange: (AppLanguage) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onTranslationFontSizeChange: (Float) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPlayAudio: (audioId: String, title: String, subtitle: String, category: String, remoteUrl: String) -> Unit,
    onDownloadAudio: (audioId: String, title: String, subtitle: String, category: String, remoteUrl: String) -> Unit,
    onImportJsonUri: (android.net.Uri) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val surah by (surahNumber?.let { quranViewModel.getSurah(it) } ?: kotlinx.coroutines.flow.flowOf(null))
        .collectAsStateWithLifecycle(initialValue = null)
    val ayahs by (
        when {
            surahNumber != null -> quranViewModel.getAyahsBySurah(surahNumber)
            paraNumber != null -> quranViewModel.getAyahsByPara(paraNumber)
            else -> kotlinx.coroutines.flow.flowOf(emptyList())
        }
        ).collectAsStateWithLifecycle(initialValue = emptyList())
    val bookmarks by quranViewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }

    var showSettings by remember { mutableStateOf(false) }
    var showTafsir by remember { mutableStateOf(false) }

    val jsonPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onImportJsonUri) }
    )

    LaunchedEffect(surah, ayahs) {
        surah?.let { s ->
            val firstAyahNum = ayahs.firstOrNull()?.ayahNumber ?: 1
            quranViewModel.saveLastRead(s.surahNumber, firstAyahNum, s.englishName)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(
            title = surah?.let { "${it.surahNumber}. ${it.englishName}" } ?: "Para ${paraNumber ?: 1}",
            onBack = onBack,
            actions = {
                surah?.let { s ->
                    val bookmarked = "SURAH:${s.surahNumber}" in bookmarkIds
                    IconButton(onClick = { quranViewModel.toggleSurahBookmark(s) }) {
                        Icon(
                            if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Surah"
                        )
                    }
                }
                IconButton(
                    onClick = { showSettings = true },
                    modifier = Modifier.testTag("quran_reading_settings_button")
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = "Reading Preferences")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            surah?.let { s ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = s.englishName,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${s.englishMeaning} • ${s.revelationType} • ${s.ayahCount} Ayahs • ${s.rukuCount} Ruku • Juz ${s.juzStart}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                Text(
                                    text = s.arabicName,
                                    style = arabicScriptTextStyle(28f),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Text(
                                text = when (preferences.translationLanguage) {
                                    AppLanguage.URDU -> s.introductionUr
                                    AppLanguage.ROMAN_URDU -> s.introductionRoman
                                    else -> s.introductionEn
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onPlayAudio(
                                            "surah_${s.surahNumber}",
                                            "Surah ${s.englishName}",
                                            "Recitation • ${s.ayahCount} Ayahs",
                                            "Quran",
                                            s.audioUrl
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Play Surah")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onDownloadAudio(
                                            "surah_${s.surahNumber}",
                                            "Surah ${s.englishName}",
                                            "Recitation • ${s.ayahCount} Ayahs",
                                            "Quran",
                                            s.audioUrl
                                        )
                                        Toast.makeText(context, "Download queued in background", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Offline")
                                }
                            }

                            TextButton(onClick = { showTafsir = !showTafsir }) {
                                Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (showTafsir) "Hide Tafsir Overview" else "Show Tafsir Overview (${s.tafsirSource})")
                            }

                            AnimatedVisibility(visible = showTafsir) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    HorizontalDivider()
                                    Spacer(Modifier.height(4.dp))
                                    Text(s.tafsirSummary, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "${strings.sourceLabel}: ${s.tafsirSource}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            } ?: item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Para $paraNumber Complete Text", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${BundledDatasetMetadata.QURAN_ARABIC_EDITION} • ${BundledDatasetMetadata.QURAN_ENGLISH_EDITION} • ${BundledDatasetMetadata.QURAN_URDU_EDITION}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            } ?: item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Para $paraNumber Complete Text", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${BundledDatasetMetadata.QURAN_ARABIC_EDITION} • ${BundledDatasetMetadata.QURAN_ENGLISH_EDITION} • ${BundledDatasetMetadata.QURAN_URDU_EDITION}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            if (ayahs.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Verified Verses Not Yet Bundled for This Section",
                        body = "Noor-e-Dua never fabricates Quranic Arabic text or translations. Complete verified Surahs (Al-Fatihah, Al-Qadr, Al-Asr, Al-Kawthar, Al-Ikhlas, Al-Falaq, An-Nas) and key verses (Ayat al-Kursi, Tatheer, Wilayah, Mawaddah, Ya-Sin) are ready offline. You can import additional verified JSON Quran packs anytime.",
                        actionLabel = strings.importPackLabel,
                        onAction = { jsonPicker.launch(arrayOf("application/json", "text/plain")) }
                    )
                }
            } else {
                items(ayahs, key = { it.id }) { ayah ->
                    val isBookmarked = "AYAH:${ayah.id}" in bookmarkIds
                    AyahCard(
                        ayah = ayah,
                        preferences = preferences,
                        isBookmarked = isBookmarked,
                        onPlay = {
                            onPlayAudio(
                                "ayah_${ayah.id}",
                                "Quran ${ayah.id}",
                                surah?.englishName ?: "Para ${ayah.paraNumber}",
                                "Quran Ayah",
                                ayah.audioUrl
                            )
                        },
                        onToggleBookmark = {
                            quranViewModel.toggleAyahBookmark(ayah, surah?.englishName ?: "Surah ${ayah.surahNumber}")
                        },
                        onCopy = {
                            copyToClipboard(
                                context,
                                "Quran ${ayah.id}",
                                "${ayah.arabicText}\n\n${ayah.translationEn}\n(${ayah.id})"
                            )
                            Toast.makeText(context, "Ayah ${ayah.id} copied", Toast.LENGTH_SHORT).show()
                        },
                        onShare = {
                            shareTextContent(
                                context,
                                "Holy Quran (${ayah.id})",
                                "${ayah.arabicText}\n\n${ayah.translationEn}\n\n${ayah.translationUr}"
                            )
                        }
                    )
                }
            }
        }
    }

    if (showSettings) {
        ReadingSettingsSheet(
            preferences = preferences,
            onDismiss = { showSettings = false },
            onTranslationLanguageChange = onTranslationLanguageChange,
            onArabicFontSizeChange = onArabicFontSizeChange,
            onTranslationFontSizeChange = onTranslationFontSizeChange,
            onThemeModeChange = onThemeModeChange
        )
    }
}

@Composable
private fun AyahCard(
    ayah: AyahEntity,
    preferences: UserPreferences,
    isBookmarked: Boolean,
    onPlay: () -> Unit,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    var showNote by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${ayah.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Ayah ${ayah.surahNumber}:${ayah.ayahNumber} • Para ${ayah.paraNumber} • Ruku ${ayah.rukuNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Row {
                    IconButton(onClick = onPlay, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play Ayah")
                    }
                    IconButton(onClick = onToggleBookmark, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Ayah",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onCopy, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Ayah")
                    }
                    IconButton(onClick = onShare, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Share, contentDescription = "Share Ayah")
                    }
                }
            }

            MultilingualReligiousTextBlock(
                arabicText = ayah.arabicText,
                translationEn = ayah.translationEn,
                translationUr = ayah.translationUr,
                transliterationRoman = ayah.transliterationRoman,
                translationLanguage = preferences.translationLanguage,
                arabicFontSizeSp = preferences.arabicFontSizeSp,
                translationFontSizeSp = preferences.translationFontSizeSp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Source: ${ayah.translationSource}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (ayah.tafsirNote.isNotBlank()) {
                    TextButton(onClick = { showNote = !showNote }) {
                        Text(if (showNote) "Hide Tafsir" else "Tafsir")
                    }
                }
            }

            AnimatedVisibility(visible = showNote) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(ayah.tafsirNote, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Ref: ${ayah.tafsirSource}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}
