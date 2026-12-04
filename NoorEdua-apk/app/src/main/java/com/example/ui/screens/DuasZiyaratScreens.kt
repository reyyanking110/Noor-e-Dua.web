package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppLanguage
import com.example.core.localization.LocalStrings
import com.example.data.local.DuaEntity
import com.example.data.local.ZiyaratEntity
import com.example.data.preferences.UserPreferences
import com.example.data.seed.DuaZiyaratSeedData
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MultilingualReligiousTextBlock
import com.example.ui.components.NoorTopBar
import com.example.ui.components.ReadingSettingsSheet
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareTextContent
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.arabicScriptTextStyle
import com.example.ui.viewmodel.DuasViewModel
import com.example.ui.viewmodel.ZiyaratViewModel

@Composable
fun DuasListScreen(
    viewModel: DuasViewModel,
    onBack: () -> Unit,
    onOpenDua: (String) -> Unit,
    onPlayAudio: (audioId: String, title: String, subtitle: String, category: String, remoteUrl: String) -> Unit
) {
    val strings = LocalStrings.current
    val duas by viewModel.duas.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }
    val categories = remember { listOf("All") + DuaZiyaratSeedData.duaCategories }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.duasLibrary, onBack = onBack)

        OutlinedTextField(
            value = query,
            onValueChange = viewModel::updateQuery,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search Duas (Kumayl, Tawassul, Faraj…)") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("duas_search_input")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { viewModel.selectCategory(cat) },
                    label = { Text(cat) }
                )
            }
        }

        if (duas.isEmpty()) {
            EmptyStateCard(
                title = "No Supplications in This Filter",
                body = "Try another category or clear your search filter to view all verified Duas."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(duas, key = { it.id }) { dua ->
                    val bookmarked = "DUA:${dua.id}" in bookmarkIds
                    DuaListCard(
                        dua = dua,
                        isBookmarked = bookmarked,
                        onClick = { onOpenDua(dua.id) },
                        onToggleBookmark = { viewModel.toggleBookmark(dua) },
                        onPlay = {
                            onPlayAudio(dua.id, dua.titleEn, dua.category, "Dua", dua.audioUrl)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DuaListCard(
    dua: DuaEntity,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPlay: () -> Unit
) {
    val appLang = LocalAppLanguage.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("dua_card_${dua.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(dua.titleAr, style = arabicScriptTextStyle(20f), color = MaterialTheme.colorScheme.primary)
                Text(
                    text = when (appLang) {
                        AppLanguage.URDU -> dua.titleUr.ifBlank { dua.titleEn }
                        AppLanguage.ROMAN_URDU -> dua.titleRoman.ifBlank { dua.titleEn }
                        else -> dua.titleEn
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (dua.durationLabel.isNotBlank()) "${dua.category} • ${dua.durationLabel}" else dua.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            if (dua.audioUrl.isNotBlank()) {
                IconButton(onClick = onPlay, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${dua.titleEn}")
                }
            }
            IconButton(onClick = onToggleBookmark, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(
                    if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = "Bookmark Dua",
                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DuaDetailScreen(
    duaId: String,
    viewModel: DuasViewModel,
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
    val dua by viewModel.getDua(duaId).collectAsStateWithLifecycle(initialValue = null)
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val isBookmarked = remember(bookmarks, duaId) { bookmarks.any { it.id == "DUA:$duaId" } }
    var showSettings by remember { mutableStateOf(false) }

    val jsonPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onImportJsonUri) }
    )

    LaunchedEffect(dua) {
        dua?.let(viewModel::recordOpened)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(
            title = dua?.titleEn ?: "Dua",
            onBack = onBack,
            actions = {
                dua?.let { item ->
                    IconButton(onClick = { viewModel.toggleBookmark(item) }) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark"
                        )
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Filled.Tune, contentDescription = "Text Settings")
                    }
                }
            }
        )

        dua?.let { item ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(item.titleAr, style = arabicScriptTextStyle(26f), color = MaterialTheme.colorScheme.primary)
                        Text(item.titleEn, style = MaterialTheme.typography.headlineMedium)
                        Text(item.virtueNote, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Source: ${item.sourceReference}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        if (item.audioUrl.isNotBlank()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onPlayAudio(item.id, item.titleEn, item.category, "Dua", item.audioUrl) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Play Audio")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onDownloadAudio(item.id, item.titleEn, item.category, "Dua", item.audioUrl)
                                        Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Download")
                                }
                            }
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        MultilingualReligiousTextBlock(
                            arabicText = item.arabicText,
                            translationEn = item.translationEn,
                            translationUr = item.translationUr,
                            transliterationRoman = item.transliterationRoman,
                            translationLanguage = preferences.translationLanguage,
                            arabicFontSizeSp = preferences.arabicFontSizeSp,
                            translationFontSizeSp = preferences.translationFontSizeSp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    copyToClipboard(context, item.titleEn, "${item.arabicText}\n\n${item.translationEn}")
                                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = {
                                    shareTextContent(context, item.titleEn, "${item.arabicText}\n\n${item.translationEn}\n\nSource: ${item.sourceReference}")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }

                if (!item.isFullTextIncluded) {
                    EmptyStateCard(
                        title = "Verified Opening & Core Sections Included",
                        body = "To uphold religious text accuracy, Noor-e-Dua displays verified authentic sections bundled offline. You can import the complete verified Mafatih JSON pack to load every remaining stanza.",
                        actionLabel = "Import Full Text JSON",
                        onAction = { jsonPicker.launch(arrayOf("application/json", "text/plain")) }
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
fun ZiyaratListScreen(
    viewModel: ZiyaratViewModel,
    onBack: () -> Unit,
    onOpenZiyarat: (String) -> Unit,
    onPlayAudio: (audioId: String, title: String, subtitle: String, category: String, remoteUrl: String) -> Unit
) {
    val strings = LocalStrings.current
    val items by viewModel.ziyaratList.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.ziyaratLibrary, onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ziyarat_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = MaterialTheme.shapes.large) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ziyarat_dome),
                            contentDescription = "Shrine Dome",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(DeepEmerald.copy(alpha = 0.25f), DeepEmerald.copy(alpha = 0.88f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text("Ziyarat of Ahlul Bayt (AS)", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                            Text(
                                "Salutations from Kamil al-Ziyarat & Mafatih ul Jinan",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MetallicGold
                            )
                        }
                    }
                }
            }

            items(items, key = { it.id }) { z ->
                val isBookmarked = "ZIYARAT:${z.id}" in bookmarkIds
                val appLang = LocalAppLanguage.current
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenZiyarat(z.id) }
                        .testTag("ziyarat_card_${z.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(z.titleAr, style = arabicScriptTextStyle(20f), color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> z.titleUr.ifBlank { z.titleEn }
                                    AppLanguage.ROMAN_URDU -> z.titleRoman.ifBlank { z.titleEn }
                                    else -> z.titleEn
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(z.personality, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                        if (z.audioUrl.isNotBlank()) {
                            IconButton(
                                onClick = { onPlayAudio(z.id, z.titleEn, z.personality, "Ziyarat", z.audioUrl) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Play Ziyarat")
                            }
                        }
                        IconButton(
                            onClick = { viewModel.toggleBookmark(z) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark Ziyarat",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ZiyaratDetailScreen(
    ziyaratId: String,
    viewModel: ZiyaratViewModel,
    preferences: UserPreferences,
    onBack: () -> Unit,
    onTranslationLanguageChange: (AppLanguage) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onTranslationFontSizeChange: (Float) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPlayAudio: (audioId: String, title: String, subtitle: String, category: String, remoteUrl: String) -> Unit,
    onDownloadAudio: (audioId: String, title: String, subtitle: String, category: String, remoteUrl: String) -> Unit,
    onImportJsonUri: (android.net.Uri) -> Unit = {}
) {
    val context = LocalContext.current
    val item by viewModel.getZiyarat(ziyaratId).collectAsStateWithLifecycle(initialValue = null)
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val isBookmarked = remember(bookmarks, ziyaratId) { bookmarks.any { it.id == "ZIYARAT:$ziyaratId" } }
    var showSettings by remember { mutableStateOf(false) }

    val jsonPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onImportJsonUri) }
    )

    LaunchedEffect(item) {
        item?.let(viewModel::recordOpened)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(
            title = item?.titleEn ?: "Ziyarat",
            onBack = onBack,
            actions = {
                item?.let { z ->
                    IconButton(onClick = { viewModel.toggleBookmark(z) }) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark"
                        )
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Filled.Tune, contentDescription = "Text Settings")
                    }
                }
            }
        )

        item?.let { z ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(z.titleAr, style = arabicScriptTextStyle(26f), color = MaterialTheme.colorScheme.primary)
                        Text(z.titleEn, style = MaterialTheme.typography.headlineMedium)
                        Text(z.personality, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Text(
                            when (preferences.translationLanguage) {
                                AppLanguage.URDU -> z.contextUr
                                AppLanguage.ROMAN_URDU -> z.contextRoman
                                else -> z.contextEn
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text("Source: ${z.sourceReference}", style = MaterialTheme.typography.labelSmall)

                        if (z.audioUrl.isNotBlank()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onPlayAudio(z.id, z.titleEn, z.personality, "Ziyarat", z.audioUrl) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Play Audio")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onDownloadAudio(z.id, z.titleEn, z.personality, "Ziyarat", z.audioUrl)
                                        Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Download")
                                }
                            }
                        }
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MultilingualReligiousTextBlock(
                            arabicText = z.arabicText,
                            translationEn = z.translationEn,
                            translationUr = z.translationUr,
                            transliterationRoman = z.transliterationRoman,
                            translationLanguage = preferences.translationLanguage,
                            arabicFontSizeSp = preferences.arabicFontSizeSp,
                            translationFontSizeSp = preferences.translationFontSizeSp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    copyToClipboard(context, z.titleEn, "${z.arabicText}\n\n${z.translationEn}")
                                    Toast.makeText(context, "Ziyarat copied", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = { shareTextContent(context, z.titleEn, "${z.arabicText}\n\n${z.translationEn}") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }

                if (!z.isFullTextIncluded) {
                    EmptyStateCard(
                        title = "Verified Opening & Core Sections Included",
                        body = "To uphold religious text accuracy, Noor-e-Dua displays verified authentic sections bundled offline. You can import a verified Mafatih JSON pack to load all remaining stanzas.",
                        actionLabel = "Import Full Text JSON",
                        onAction = { jsonPicker.launch(arrayOf("application/json", "text/plain")) }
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
