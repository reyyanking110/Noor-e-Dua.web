package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppLanguage
import com.example.core.localization.LocalStrings
import com.example.ui.components.SectionHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.arabicScriptTextStyle
import com.example.ui.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenSearch: () -> Unit,
    onOpenQuranSurah: (Int) -> Unit,
    onOpenDua: (String) -> Unit,
    onOpenDuasLibrary: () -> Unit,
    onOpenZiyarat: (String) -> Unit,
    onOpenZiyaratLibrary: () -> Unit,
    onOpenBook: (String) -> Unit,
    onOpenBooksLibrary: () -> Unit,
    onOpenKnowledgeTopic: (String) -> Unit,
    onOpenKnowledgeHub: () -> Unit,
    onOpenAmaal: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenOfflineAudio: () -> Unit,
    onPlayAudio: (audioId: String, title: String, subtitle: String, category: String, remoteUrl: String) -> Unit,
    onOpenMasoom: (Int) -> Unit = {}
) {
    val strings = LocalStrings.current
    val appLang = LocalAppLanguage.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Greeting + Hijri Date + Search Bar
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_art),
                            contentDescription = "Noor-e-Dua Logo",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MetallicGold, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.greeting,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    AssistChip(
                        onClick = onOpenCalendar,
                        leadingIcon = {
                            Icon(
                                Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        label = {
                            Text(
                                text = if (appLang == AppLanguage.URDU || appLang == AppLanguage.ARABIC) {
                                    state.hijriDate.formattedAr()
                                } else {
                                    state.hijriDate.formattedEn()
                                },
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("home_hijri_chip")
                    )
                }

                // Search Bar Trigger
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .clickable { onOpenSearch() }
                        .testTag("home_search_bar"),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = strings.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Hero Banner: Featured Dua & Ayah of the Day
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_hero),
                        contentDescription = "Islamic Archway Banner",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        DeepEmerald.copy(alpha = 0.92f),
                                        DeepEmerald.copy(alpha = 0.78f),
                                        DeepEmerald.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.duaOfTheDay.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MetallicGold,
                            fontWeight = FontWeight.Bold
                        )
                        state.featuredDua?.let { dua ->
                            val duaTitle = when (appLang) {
                                AppLanguage.URDU -> dua.titleUr.ifBlank { dua.titleEn }
                                AppLanguage.ARABIC -> dua.titleAr.ifBlank { dua.titleEn }
                                AppLanguage.ROMAN_URDU -> dua.titleRoman.ifBlank { dua.titleEn }
                                AppLanguage.ENGLISH -> dua.titleEn
                            }
                            Text(
                                text = duaTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dua.arabicText.take(120) + if (dua.arabicText.length > 120) "…" else "",
                                style = arabicScriptTextStyle(19f),
                                color = PureWhite.copy(alpha = 0.95f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenDua(dua.id) }
                                        .testTag("home_featured_dua_button"),
                                    color = MetallicGold
                                ) {
                                    Text(
                                        text = "Read Dua",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepEmerald,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                                if (dua.audioUrl.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            onPlayAudio(dua.id, dua.titleEn, dua.category, "Dua", dua.audioUrl)
                                        },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(PureWhite.copy(alpha = 0.16f))
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play Dua", tint = PureWhite)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Ayah of the Day
        state.featuredAyah?.let { ayah ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpenQuranSurah(ayah.surahNumber) }
                        .testTag("home_featured_ayah_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = MaterialTheme.shapes.medium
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
                            Text(
                                text = strings.ayahOfTheDay,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "Quran ${ayah.id}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = ayah.arabicText,
                            style = arabicScriptTextStyle(22f),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = when (appLang) {
                                AppLanguage.URDU -> ayah.translationUr.ifBlank { ayah.translationEn }
                                AppLanguage.ROMAN_URDU -> ayah.transliterationRoman.ifBlank { ayah.translationEn }
                                else -> ayah.translationEn
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Continue Reading Quran & Continue Listening Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenQuranSurah(state.continueSurah?.surahNumber ?: 1) }
                        .testTag("home_continue_reading_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.continueReading,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.continueSurah?.let { "${it.englishName} • Ayah ${state.continueAyahNumber}" } ?: "Al-Fatihah",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val audio = state.continueAudio
                            if (audio != null && audio.remoteUrl.isNotBlank()) {
                                onPlayAudio(audio.audioId, audio.title, audio.subtitle, audio.category, audio.remoteUrl)
                            } else {
                                onOpenOfflineAudio()
                            }
                        }
                        .testTag("home_continue_listening_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Filled.Headphones,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = strings.continueListening,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.continueAudio?.title ?: "Offline Audio Library",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Daily Amaal
        item {
            SectionHeader(title = strings.dailyAmaal, actionLabel = "View All", onActionClick = onOpenAmaal)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.dailyAmaal, key = { it.id }) { amaal ->
                    Card(
                        modifier = Modifier
                            .width(210.dp)
                            .clickable { onOpenAmaal() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Mosque, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> amaal.titleUr.ifBlank { amaal.titleEn }
                                    AppLanguage.ARABIC -> amaal.titleAr.ifBlank { amaal.titleEn }
                                    AppLanguage.ROMAN_URDU -> amaal.titleRoman.ifBlank { amaal.titleEn }
                                    AppLanguage.ENGLISH -> amaal.titleEn
                                },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(amaal.timing, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> amaal.instructionsUr.ifBlank { amaal.instructionsEn }
                                    AppLanguage.ROMAN_URDU -> amaal.instructionsRoman.ifBlank { amaal.instructionsEn }
                                    else -> amaal.instructionsEn
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Popular Duas
        item {
            SectionHeader(title = strings.popularDuas, actionLabel = "All Duas", onActionClick = onOpenDuasLibrary)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.popularDuas, key = { it.id }) { dua ->
                    Card(
                        modifier = Modifier
                            .width(200.dp)
                            .clickable { onOpenDua(dua.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(dua.titleAr, style = arabicScriptTextStyle(18f), color = MaterialTheme.colorScheme.primary, maxLines = 1)
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> dua.titleUr.ifBlank { dua.titleEn }
                                    AppLanguage.ROMAN_URDU -> dua.titleRoman.ifBlank { dua.titleEn }
                                    else -> dua.titleEn
                                },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(dua.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        // Popular Ziyarat
        item {
            SectionHeader(title = strings.popularZiyarat, actionLabel = "All Ziyarat", onActionClick = onOpenZiyaratLibrary)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.popularZiyarat, key = { it.id }) { ziyarat ->
                    Card(
                        modifier = Modifier
                            .width(205.dp)
                            .clickable { onOpenZiyarat(ziyarat.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(ziyarat.titleAr, style = arabicScriptTextStyle(17f), color = MaterialTheme.colorScheme.primary, maxLines = 1)
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> ziyarat.titleUr.ifBlank { ziyarat.titleEn }
                                    AppLanguage.ROMAN_URDU -> ziyarat.titleRoman.ifBlank { ziyarat.titleEn }
                                    else -> ziyarat.titleEn
                                },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(ziyarat.personality, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Islamic Knowledge
        item {
            SectionHeader(title = strings.islamicKnowledge, actionLabel = "Explore", onActionClick = onOpenKnowledgeHub)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.featuredKnowledge, key = { it.id }) { topic ->
                    Card(
                        modifier = Modifier
                            .width(220.dp)
                            .clickable { onOpenKnowledgeTopic(topic.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.School, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(6.dp))
                                Text(topic.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> topic.titleUr.ifBlank { topic.titleEn }
                                    AppLanguage.ARABIC -> topic.titleAr.ifBlank { topic.titleEn }
                                    AppLanguage.ROMAN_URDU -> topic.titleRoman.ifBlank { topic.titleEn }
                                    AppLanguage.ENGLISH -> topic.titleEn
                                },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> topic.beginnerSummaryUr.ifBlank { topic.beginnerSummaryEn }
                                    AppLanguage.ROMAN_URDU -> topic.beginnerSummaryRoman.ifBlank { topic.beginnerSummaryEn }
                                    else -> topic.beginnerSummaryEn
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Featured Islamic Books
        item {
            SectionHeader(title = strings.featuredBooks, actionLabel = "Library", onActionClick = onOpenBooksLibrary)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.featuredBooks, key = { it.id }) { book ->
                    Card(
                        modifier = Modifier
                            .width(190.dp)
                            .clickable { onOpenBook(book.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_books_pattern),
                                contentDescription = book.titleEn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = when (appLang) {
                                        AppLanguage.URDU -> book.titleUr.ifBlank { book.titleEn }
                                        AppLanguage.ARABIC -> book.titleAr.ifBlank { book.titleEn }
                                        else -> book.titleEn
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(book.author, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Islamic Occasions
        item {
            SectionHeader(title = strings.upcomingOccasions, actionLabel = "Calendar", onActionClick = onOpenCalendar)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.upcomingOccasions.forEach { (occasion, daysAway) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCalendar() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (appLang) {
                                        AppLanguage.URDU -> occasion.titleUr.ifBlank { occasion.titleEn }
                                        AppLanguage.ROMAN_URDU -> occasion.titleRoman.ifBlank { occasion.titleEn }
                                        else -> occasion.titleEn
                                    },
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "${occasion.day} ${com.example.core.calendar.HijriDate.MONTH_NAMES_EN[occasion.month - 1]} • ${occasion.category.labelEn}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (daysAway == 0) "Today" else "In ${daysAway}d",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recently Opened Content
        if (state.recentHistory.isNotEmpty()) {
            item {
                SectionHeader(title = strings.recentlyOpened)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.recentHistory, key = { it.id }) { hist ->
                        Card(
                            modifier = Modifier
                                .width(195.dp)
                                .clickable {
                                    when (hist.itemType) {
                                        "SURAH" -> hist.itemId.toIntOrNull()?.let(onOpenQuranSurah)
                                        "DUA" -> onOpenDua(hist.itemId)
                                        "ZIYARAT" -> onOpenZiyarat(hist.itemId)
                                        "BOOK" -> onOpenBook(hist.itemId)
                                        "ARTICLE" -> onOpenKnowledgeTopic(hist.itemId)
                                        "MASOOM" -> hist.itemId.toIntOrNull()?.let(onOpenMasoom)
                                    }
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.width(6.dp))
                                    Text(hist.itemType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text(hist.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(hist.progressLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
