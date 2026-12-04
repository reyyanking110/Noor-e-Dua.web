package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.core.calendar.HijriCalendarEngine
import com.example.core.calendar.HijriDate
import com.example.core.calendar.OccasionCategory
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppLanguage
import com.example.core.localization.LocalStrings
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.preferences.UserPreferences
import com.example.data.repository.GlobalSearchResults
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NoorTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.arabicScriptTextStyle
import com.example.ui.viewmodel.CalendarUiState
import java.io.File

// ---------------------------------------------------------------------------
// HIJRI CALENDAR SCREEN
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAdjustmentChange: (Int) -> Unit,
    onToggleReminder: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var pendingReminderKey by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                pendingReminderKey?.let(onToggleReminder)
            }
            pendingReminderKey = null
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.calendarTitle, onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Today Hijri Header Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("TODAY'S HIJRI DATE", style = MaterialTheme.typography.labelMedium, color = MetallicGold)
                        Text(
                            text = state.todayHijri.formattedEn(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = state.todayHijri.formattedAr(),
                            style = arabicScriptTextStyle(22f),
                            color = PureWhite.copy(alpha = 0.92f)
                        )
                        Text(
                            text = HijriCalendarEngine.hijriToGregorianString(
                                state.todayHijri.year,
                                state.todayHijri.month,
                                state.todayHijri.day,
                                state.adjustmentDays
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Moon-Sighting Adjustment Selector (-2..+2)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Moon-Sighting Day Adjustment", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(-2, -1, 0, 1, 2).forEach { offset ->
                                FilterChip(
                                    selected = state.adjustmentDays == offset,
                                    onClick = { onAdjustmentChange(offset) },
                                    label = { Text(if (offset > 0) "+$offset d" else "$offset d") },
                                    modifier = Modifier.testTag("hijri_offset_$offset")
                                )
                            }
                        }
                        Text(
                            text = strings.hijriDisclaimer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Month Navigation & Monthly Grid
            item {
                val monthNameEn = HijriDate.MONTH_NAMES_EN.getOrElse(state.viewingMonth - 1) { "" }
                val monthNameAr = HijriDate.MONTH_NAMES_AR.getOrElse(state.viewingMonth - 1) { "" }
                val monthLen = HijriCalendarEngine.hijriMonthLength(state.viewingYear, state.viewingMonth)
                val firstWeekday = HijriCalendarEngine.hijriWeekdayOffset(
                    state.viewingYear,
                    state.viewingMonth,
                    state.adjustmentDays
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPrevMonth,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("calendar_prev_month")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$monthNameEn ${state.viewingYear} AH", style = MaterialTheme.typography.titleMedium)
                                Text(monthNameAr, style = arabicScriptTextStyle(18f), color = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(
                                onClick = onNextMonth,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("calendar_next_month")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                            }
                        }

                        // Weekday Headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { dayLabel ->
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        val totalCells = firstWeekday + monthLen
                        val rows = (totalCells + 6) / 7
                        for (row in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (col in 0 until 7) {
                                    val cellIndex = row * 7 + col
                                    val dayNum = cellIndex - firstWeekday + 1
                                    if (dayNum in 1..monthLen) {
                                        val isToday = state.viewingYear == state.todayHijri.year &&
                                            state.viewingMonth == state.todayHijri.month &&
                                            dayNum == state.todayHijri.day
                                        val occasionsOnDay = state.monthOccasions.filter { it.day == dayNum }
                                        val gregShort = HijriCalendarEngine.hijriToGregorianString(
                                            state.viewingYear,
                                            state.viewingMonth,
                                            dayNum,
                                            state.adjustmentDays
                                        ).substringBeforeLast(' ')

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.95f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isToday -> MaterialTheme.colorScheme.primary
                                                        occasionsOnDay.isNotEmpty() -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                                    }
                                                )
                                                .padding(2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isToday) PureWhite else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = gregShort,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                color = if (isToday) PureWhite.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (occasionsOnDay.isNotEmpty()) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isToday) MetallicGold else MaterialTheme.colorScheme.secondary)
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Month Occasions List
            item {
                Text("Islamic Occasions This Month", style = MaterialTheme.typography.titleMedium)
            }

            if (state.monthOccasions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Major Listed Occasions",
                        body = "Use the arrows above to browse Muharram, Safar, Rajab, Sha'ban, Ramadan, and Dhu al-Hijjah occasions.",
                        icon = Icons.Filled.CalendarMonth
                    )
                }
            } else {
                items(state.monthOccasions, key = { it.key }) { occ ->
                    val isReminderOn = occ.key in state.reminderKeys
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (occ.category == OccasionCategory.SHAHADAT) {
                                        MaterialTheme.colorScheme.errorContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${occ.day} ${HijriDate.MONTH_NAMES_EN[occ.month - 1]} • ${occ.category.labelEn}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        if (!isReminderOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                onToggleReminder(occ.key)
                                            } else {
                                                pendingReminderKey = occ.key
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        } else {
                                            onToggleReminder(occ.key)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (isReminderOn) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                                        contentDescription = "Toggle occasion reminder",
                                        tint = if (isReminderOn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            val appLang = LocalAppLanguage.current
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> occ.titleUr.ifBlank { occ.titleEn }
                                    AppLanguage.ROMAN_URDU -> occ.titleRoman.ifBlank { occ.titleEn }
                                    else -> occ.titleEn
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> occ.descriptionUr.ifBlank { occ.descriptionEn }
                                    else -> occ.descriptionEn
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("Recommended Amaal: ${occ.amaalSuggestion}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// GLOBAL SEARCH SCREEN
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalSearchScreen(
    query: String,
    results: GlobalSearchResults,
    suggestions: List<String>,
    onQueryChange: (String) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenDua: (String) -> Unit,
    onOpenZiyarat: (String) -> Unit,
    onOpenBook: (String) -> Unit,
    onOpenMasoom: (Int) -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenFiqh: (String?) -> Unit,
    onOpenAmaal: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val appLang = LocalAppLanguage.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = "Search Library", onBack = onBack)

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("global_search_input"),
            placeholder = { Text(strings.searchPlaceholder) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        if (query.isBlank()) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("Suggested Searches", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        suggestions.forEach { term ->
                            AssistChip(
                                onClick = { onQueryChange(term) },
                                label = { Text(term) },
                                modifier = Modifier.testTag("search_suggestion_$term")
                            )
                        }
                    }
                }
                item {
                    EmptyStateCard(
                        title = strings.searchEmptyTitle,
                        body = strings.searchEmptyBody,
                        icon = Icons.Filled.Search
                    )
                }
            }
        } else if (results.isEmpty) {
            EmptyStateCard(
                title = "No Matches Found",
                body = "No Quran Surahs, Ayahs, Duas, Ziyarat, Books, or Fiqh entries matched \"$query\".",
                icon = Icons.Filled.Search
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (results.surahs.isNotEmpty()) {
                    item { SectionHeader("Surahs (${results.surahs.size})") }
                    items(results.surahs, key = { "s_${it.surahNumber}" }) { s ->
                        SearchHitRow("${s.surahNumber}. ${s.englishName}", "${s.arabicName} • ${s.revelationType}") {
                            onOpenSurah(s.surahNumber)
                        }
                    }
                }
                if (results.ayahs.isNotEmpty()) {
                    item { SectionHeader("Quran Ayahs (${results.ayahs.size})") }
                    items(results.ayahs, key = { "a_${it.id}" }) { a ->
                        SearchHitRow("Quran ${a.id}", a.translationEn.ifBlank { a.arabicText }) {
                            onOpenSurah(a.surahNumber)
                        }
                    }
                }
                if (results.duas.isNotEmpty()) {
                    item { SectionHeader("Duas (${results.duas.size})") }
                    items(results.duas, key = { "d_${it.id}" }) { d ->
                        SearchHitRow(d.titleEn, "${d.category} • ${d.titleAr}") { onOpenDua(d.id) }
                    }
                }
                if (results.ziyarat.isNotEmpty()) {
                    item { SectionHeader("Ziyarat (${results.ziyarat.size})") }
                    items(results.ziyarat, key = { "z_${it.id}" }) { z ->
                        SearchHitRow(z.titleEn, z.personality) { onOpenZiyarat(z.id) }
                    }
                }
                if (results.books.isNotEmpty()) {
                    item { SectionHeader("Books (${results.books.size})") }
                    items(results.books, key = { "b_${it.id}" }) { b ->
                        SearchHitRow(b.titleEn, b.author) { onOpenBook(b.id) }
                    }
                }
                if (results.bookChapters.isNotEmpty()) {
                    item { SectionHeader("Book Chapters (${results.bookChapters.size})") }
                    items(results.bookChapters, key = { "bc_${it.id}" }) { ch ->
                        val title = when (appLang) {
                            AppLanguage.URDU -> ch.titleUr.ifBlank { ch.titleEn }
                            AppLanguage.ARABIC -> ch.titleAr.ifBlank { ch.titleEn }
                            else -> ch.titleEn
                        }
                        SearchHitRow(title, "${ch.referenceNote} • ${ch.translationEn}") {
                            onOpenBook(ch.bookId)
                        }
                    }
                }
                if (results.masumeen.isNotEmpty()) {
                    item { SectionHeader("14 Masumeen (${results.masumeen.size})") }
                    items(results.masumeen, key = { "m_${it.id}" }) { m ->
                        SearchHitRow(m.titleEn, m.epithet) { onOpenMasoom(m.id) }
                    }
                }
                if (results.topics.isNotEmpty()) {
                    item { SectionHeader("Knowledge Topics (${results.topics.size})") }
                    items(results.topics, key = { "t_${it.id}" }) { t ->
                        SearchHitRow(t.titleEn, t.category) { onOpenTopic(t.id) }
                    }
                }
                if (results.rulings.isNotEmpty()) {
                    item { SectionHeader("Fiqh & Masail (${results.rulings.size})") }
                    items(results.rulings, key = { "f_${it.id}" }) { f ->
                        SearchHitRow(f.titleEn, "${f.topic} • ${f.marjaName}") { onOpenFiqh(f.topic) }
                    }
                }
                if (results.amaal.isNotEmpty()) {
                    item { SectionHeader("Amaal (${results.amaal.size})") }
                    items(results.amaal, key = { "am_${it.id}" }) { am ->
                        SearchHitRow(am.titleEn, am.category) { onOpenAmaal() }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHitRow(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ---------------------------------------------------------------------------
// BOOKMARKS & RECENT HISTORY SCREEN
// ---------------------------------------------------------------------------

private val BOOKMARK_TYPES = listOf("ALL", "SURAH", "AYAH", "DUA", "ZIYARAT", "BOOK", "BOOK_PASSAGE", "ARTICLE", "MASOOM")

@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkEntity>,
    history: List<ReadingHistoryEntity>,
    selectedType: String,
    query: String,
    onSelectType: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onOpenItem: (itemType: String, itemId: String) -> Unit
) {
    val strings = LocalStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = strings.navBookmarks,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("bookmarks_search_input"),
            placeholder = { Text("Filter bookmarks…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(BOOKMARK_TYPES) { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { onSelectType(type) },
                    label = { Text(type.replace('_', ' ')) },
                    modifier = Modifier.testTag("bookmark_filter_$type")
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (bookmarks.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = strings.bookmarksEmptyTitle,
                        body = strings.bookmarksEmptyBody,
                        icon = Icons.Outlined.BookmarkBorder
                    )
                }
            } else {
                items(bookmarks, key = { it.id }) { bm ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenItem(bm.itemType, bm.itemId) }
                            .testTag("bookmark_card_${bm.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(bm.itemType.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(bm.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (bm.subtitle.isNotBlank()) {
                                    Text(bm.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (bm.arabicSnippet.isNotBlank()) {
                                    Text(bm.arabicSnippet, style = arabicScriptTextStyle(17f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            IconButton(
                                onClick = { onRemoveBookmark(bm.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove bookmark")
                            }
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    SectionHeader(strings.recentlyOpened)
                }
                items(history, key = { "hist_${it.id}" }) { hist ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenItem(hist.itemType, hist.itemId) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hist.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${hist.itemType} • ${hist.progressLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// OFFLINE AUDIO MANAGER SCREEN
// ---------------------------------------------------------------------------

@Composable
fun OfflineAudioScreen(
    entries: List<DownloadedAudioEntity>,
    onPlay: (DownloadedAudioEntity) -> Unit,
    onRetry: (DownloadedAudioEntity) -> Unit,
    onCancel: (String) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.offlineAudioTitle, onBack = onBack)

        if (entries.isEmpty()) {
            EmptyStateCard(
                title = "No Downloaded Audio Yet",
                body = "Tap Download on any Quran Surah, Dua, or Ziyarat to save audio for offline listening with lock-screen controls.",
                icon = Icons.Outlined.Headphones
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(entries, key = { it.audioId }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                if (item.status == "DOWNLOADED") {
                                    Icon(Icons.Filled.CloudDone, contentDescription = "Downloaded", tint = MaterialTheme.colorScheme.primary)
                                }
                            }

                            if (item.status == "DOWNLOADING" || item.status == "QUEUED") {
                                LinearProgressIndicator(
                                    progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("${item.status} (${item.progressPercent}%)", style = MaterialTheme.typography.labelSmall)
                            } else if (item.status == "FAILED") {
                                Text(
                                    text = if (item.remoteUrl.isBlank()) {
                                        "Audio recording is unavailable for download."
                                    } else {
                                        "Download failed — check connection and retry."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (item.status == "DOWNLOADED") {
                                    Button(onClick = { onPlay(item) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Play Offline")
                                    }
                                }
                                if (item.status == "FAILED" && item.remoteUrl.isNotBlank()) {
                                    OutlinedButton(onClick = { onRetry(item) }) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Retry")
                                    }
                                }
                                if (item.status == "DOWNLOADING" || item.status == "QUEUED") {
                                    OutlinedButton(onClick = { onCancel(item.audioId) }) {
                                        Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Cancel")
                                    }
                                } else {
                                    TextButton(onClick = { onDelete(item.audioId) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Remove")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// PERSONAL PROFILE SCREEN – REYYAN ABBAS
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    preferences: UserPreferences,
    onPickProfilePhoto: (android.net.Uri) -> Unit,
    onRemoveProfilePhoto: () -> Unit,
    onAppLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onOpenOfflineAudio: () -> Unit,
    onImportJsonUri: (android.net.Uri) -> Unit
) {
    val strings = LocalStrings.current
    var showPrivacyPolicy by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onPickProfilePhoto) }
    )

    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onImportJsonUri) }
    )

    if (showPrivacyPolicy) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicy = false },
            title = { Text("Privacy Policy — Noor-e-Dua") },
            text = {
                Text(
                    "Noor-e-Dua stores your bookmarks, reading progress, Tasbih counter, Hijri adjustment, and optional profile photo locally on your device using Room and DataStore. " +
                        "No personal profile data is uploaded to third-party servers. Network access is used solely when you choose to stream or download Quran, Dua, or Ziyarat audio recitations or open official Marja reference links."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyPolicy = false }) { Text("Close") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.navProfile,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Reyyan Abbas Creator Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_creator_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val photoFile = preferences.profilePhotoPath?.let { File(it) }?.takeIf { it.exists() }

                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(MetallicGold.copy(alpha = 0.22f))
                            .border(2.5.dp, MetallicGold, CircleShape)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("profile_avatar_area"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoFile != null) {
                            AsyncImage(
                                model = photoFile,
                                contentDescription = "Reyyan Abbas profile photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = "RA",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MetallicGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Reyyan Abbas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Surface(
                        color = MetallicGold,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = strings.creatorRole,
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepEmerald,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = strings.creatorBio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("profile_upload_photo_btn")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (photoFile != null) "Change Photo" else "Upload Photo", color = PureWhite)
                        }

                        if (photoFile != null) {
                            TextButton(
                                onClick = onRemoveProfilePhoto,
                                modifier = Modifier.testTag("profile_remove_photo_btn")
                            ) {
                                Text("Remove", color = MetallicGold)
                            }
                        }
                    }
                }
            }
        }

        // Language Selection
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("App Language & RTL Layout", style = MaterialTheme.typography.titleMedium)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = preferences.appLanguage == lang,
                                onClick = { onAppLanguageChange(lang) },
                                label = { Text("${lang.nativeLabel} (${lang.displayName})") },
                                modifier = Modifier.testTag("profile_lang_${lang.code}")
                            )
                        }
                    }
                }
            }
        }

        // Theme Selection
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Appearance Theme", style = MaterialTheme.typography.titleMedium)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = {
                                    Text(
                                        when (mode) {
                                            ThemeMode.SYSTEM -> "System Default"
                                            ThemeMode.LIGHT -> "Light Mode"
                                            ThemeMode.DARK -> "Dark Mode"
                                        }
                                    )
                                },
                                modifier = Modifier.testTag("profile_theme_${mode.name}")
                            )
                        }
                    }
                }
            }
        }

        // Offline Audio & Verified JSON Import
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOfflineAudio() }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Headphones, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(strings.offlineAudioTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        Text("Manage", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { jsonPickerLauncher.launch(arrayOf("application/json", "text/plain")) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.UploadFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(strings.importPackLabel, style = MaterialTheme.typography.titleMedium)
                        }
                        Text("Import", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        // About Noor-e-Dua
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("About Noor-e-Dua", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "${strings.tagline}\nVersion 1.0.0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { showPrivacyPolicy = true },
                        modifier = Modifier.testTag("profile_privacy_policy_btn")
                    ) {
                        Icon(Icons.Outlined.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Privacy Policy")
                    }
                }
            }
        }
    }
}
