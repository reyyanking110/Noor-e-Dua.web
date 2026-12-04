package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Verified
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppLanguage
import com.example.core.localization.LocalStrings
import com.example.data.local.AmaalEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.FiqhRulingEntity
import com.example.data.local.KnowledgeTopicEntity
import com.example.data.preferences.UserPreferences
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MultilingualReligiousTextBlock
import com.example.ui.components.NoorTopBar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareTextContent
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.arabicScriptTextStyle

private val KNOWLEDGE_CATEGORIES = listOf(
    "All",
    "Foundations",
    "Usool-e-Deen",
    "Furoo-e-Deen",
    "Theology & Wilayah",
    "Jurisprudence & Scholarship",
    "History",
    "Hadith & Guidance",
    "Ethics & Spirituality",
    "Reference"
)

@Composable
fun KnowledgeHubScreen(
    topics: List<KnowledgeTopicEntity>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.knowledgeTitle, onBack = onBack)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(KNOWLEDGE_CATEGORIES) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat) },
                    modifier = Modifier.testTag("knowledge_cat_$cat")
                )
            }
        }

        if (topics.isEmpty()) {
            EmptyStateCard(
                title = "No Knowledge Articles in This Category",
                body = "Select another category chip above to view verified Shia Islamic knowledge articles.",
                icon = Icons.Outlined.School
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(topics, key = { it.id }) { topic ->
                    val appLang = LocalAppLanguage.current
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTopic(topic.id) }
                            .testTag("knowledge_card_${topic.id}"),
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
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = topic.category,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = topic.titleAr,
                                    style = arabicScriptTextStyle(18f),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> topic.titleUr.ifBlank { topic.titleEn }
                                    AppLanguage.ARABIC -> topic.titleAr.ifBlank { topic.titleEn }
                                    AppLanguage.ROMAN_URDU -> topic.titleRoman.ifBlank { topic.titleEn }
                                    AppLanguage.ENGLISH -> topic.titleEn
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> topic.beginnerSummaryUr.ifBlank { topic.beginnerSummaryEn }
                                    AppLanguage.ROMAN_URDU -> topic.beginnerSummaryRoman.ifBlank { topic.beginnerSummaryEn }
                                    else -> topic.beginnerSummaryEn
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnowledgeDetailScreen(
    topic: KnowledgeTopicEntity?,
    allTopics: List<KnowledgeTopicEntity>,
    bookmarks: List<BookmarkEntity>,
    preferences: UserPreferences,
    onRecordOpened: (KnowledgeTopicEntity) -> Unit,
    onToggleBookmark: (KnowledgeTopicEntity) -> Unit,
    onOpenRelatedTopic: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    var detailedMode by remember { mutableStateOf(true) }

    LaunchedEffect(topic?.id) {
        topic?.let(onRecordOpened)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isBookmarked = topic != null && bookmarks.any { it.id == "ARTICLE:${topic.id}" }
        NoorTopBar(
            title = topic?.titleEn ?: strings.knowledgeTitle,
            onBack = onBack,
            actions = {
                if (topic != null) {
                    IconButton(
                        onClick = { onToggleBookmark(topic) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("knowledge_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = strings.bookmarkAction,
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            shareTextContent(
                                context,
                                topic.titleEn,
                                "${topic.beginnerSummaryEn}\n\n${topic.detailedEn}\n\nQuran: ${topic.quranicReferences}\nHadith: ${topic.hadithReferences}"
                            )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = strings.shareAction)
                    }
                }
            }
        )

        if (topic == null) {
            EmptyStateCard(title = "Article Not Found", body = "Please select a topic from Shia Knowledge.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = topic.category.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = topic.titleAr,
                                style = arabicScriptTextStyle(24f),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = topic.titleEn,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = topic.titleUr,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = !detailedMode,
                            onClick = { detailedMode = false },
                            label = { Text("Beginner Summary") }
                        )
                        FilterChip(
                            selected = detailedMode,
                            onClick = { detailedMode = true },
                            label = { Text("Detailed Study") }
                        )
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val enBody = if (detailedMode) "${topic.beginnerSummaryEn}\n\n${topic.detailedEn}" else topic.beginnerSummaryEn
                            val urBody = if (detailedMode) "${topic.beginnerSummaryUr}\n\n${topic.detailedUr}" else topic.beginnerSummaryUr
                            val romanBody = if (detailedMode) "${topic.beginnerSummaryRoman}\n\n${topic.detailedRoman}" else topic.beginnerSummaryRoman

                            MultilingualReligiousTextBlock(
                                arabicText = "",
                                translationEn = enBody,
                                translationUr = urBody,
                                transliterationRoman = romanBody,
                                translationLanguage = preferences.translationLanguage,
                                arabicFontSizeSp = preferences.arabicFontSizeSp,
                                translationFontSizeSp = preferences.translationFontSizeSp
                            )
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Verified Quran & Hadith References", style = MaterialTheme.typography.titleMedium)
                            if (topic.quranicReferences.isNotBlank()) {
                                Text("Quran: ${topic.quranicReferences}", style = MaterialTheme.typography.bodyMedium)
                            }
                            if (topic.hadithReferences.isNotBlank()) {
                                Text("Hadith & Texts: ${topic.hadithReferences}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                val relatedIds = topic.relatedTopicIds.split(",").map { it.trim() }.filter { it.isNotBlank() }
                val related = allTopics.filter { it.id in relatedIds }
                if (related.isNotEmpty()) {
                    item {
                        Text("Related Topics", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            related.forEach { rel ->
                                AssistChip(
                                    onClick = { onOpenRelatedTopic(rel.id) },
                                    label = { Text(rel.titleEn) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val FIQH_TOPICS = listOf(
    "All",
    "Taqleed",
    "Taharat",
    "Wuzu",
    "Ghusl",
    "Tayammum",
    "Namaz",
    "Roza",
    "Khums",
    "Zakat",
    "Hajj",
    "Halal and Haram",
    "Daily Religious Responsibilities"
)

@Composable
fun FiqhScreen(
    rulings: List<FiqhRulingEntity>,
    selectedTopic: String,
    query: String,
    preferences: UserPreferences,
    onSelectTopic: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.fiqhTitle, onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Dedicated Ayatullah Sistani Banner + Non-AI Disclaimer
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Verified, contentDescription = null, tint = MetallicGold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Ayatullah al-Uzma Sayyid Ali al-Husayni al-Sistani",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = strings.fiqhDisclaimer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fiqh_search_input"),
                    placeholder = { Text("Search masail (e.g., Wuzu, Khums, Taqleed…)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FIQH_TOPICS) { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = { onSelectTopic(topic) },
                            label = { Text(topic) },
                            modifier = Modifier.testTag("fiqh_topic_$topic")
                        )
                    }
                }
            }

            if (rulings.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Rulings Match Your Filter",
                        body = "Try selecting 'All' topics or clearing your search query.",
                        icon = Icons.Outlined.Balance
                    )
                }
            } else {
                items(rulings, key = { it.id }) { ruling ->
                    FiqhRulingCard(
                        ruling = ruling,
                        translationLanguage = preferences.translationLanguage,
                        onOpenSource = { url ->
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FiqhRulingCard(
    ruling: FiqhRulingEntity,
    translationLanguage: AppLanguage,
    onOpenSource: (String) -> Unit
) {
    val badgeColors = when (ruling.rulingType) {
        "OBLIGATORY" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        "RECOMMENDED" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        "PROHIBITED" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fiqh_card_${ruling.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.large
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
                Text(
                    text = ruling.topic,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Surface(
                    color = badgeColors.first,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = ruling.rulingType.replace('_', ' '),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColors.second,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = when (translationLanguage) {
                    AppLanguage.URDU -> ruling.titleUr
                    AppLanguage.ROMAN_URDU -> ruling.titleRoman
                    else -> ruling.titleEn
                },
                style = MaterialTheme.typography.titleMedium
            )

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "Educational Summary — Refer to Official Source for Complete Ruling",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "Educational Summary — Refer to Official Source for Complete Ruling",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Text(
                text = when (translationLanguage) {
                    AppLanguage.URDU -> ruling.rulingTextUr
                    AppLanguage.ROMAN_URDU -> ruling.rulingTextRoman
                    else -> ruling.rulingTextEn
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ruling.marjaName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${ruling.sourceBook} (${ruling.sourceEdition})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (ruling.sourceUrl.isNotBlank()) {
                    TextButton(onClick = { onOpenSource(ruling.sourceUrl) }) {
                        Text("Official Ref")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open official source", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

private val AMAAL_CATEGORIES = listOf(
    "All",
    "Amaal after Namaz",
    "Daily Amaal",
    "Morning and Evening Amaal",
    "Friday Amaal",
    "Monthly Amaal",
    "Ramadan Amaal",
    "Laylatul Qadr Amaal",
    "Muharram Amaal",
    "Eid Amaal",
    "Recommended Prayers"
)

@Composable
fun AmaalScreen(
    amaalList: List<AmaalEntity>,
    selectedCategory: String,
    preferences: UserPreferences,
    onSelectCategory: (String) -> Unit,
    onIncrementTasbih: (Int, Int) -> Unit,
    onResetTasbih: () -> Unit,
    onPlayAudio: (audioId: String, title: String, subtitle: String, category: String, remoteUrl: String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.amaalTitle, onBack = onBack)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AMAAL_CATEGORIES) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat) },
                    modifier = Modifier.testTag("amaal_cat_$cat")
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Interactive Tasbih-e-Fatima Zahra (SA) Counter Card
            item {
                TasbihFatimaCard(
                    count = preferences.tasbihCount,
                    phase = preferences.tasbihPhase,
                    onTap = { onIncrementTasbih(preferences.tasbihCount, preferences.tasbihPhase) },
                    onReset = onResetTasbih
                )
            }

            items(amaalList, key = { it.id }) { amaal ->
                AmaalExpandableCard(
                    amaal = amaal,
                    preferences = preferences,
                    onPlay = {
                        if (amaal.audioUrl.isNotBlank()) {
                            onPlayAudio(amaal.id, amaal.titleEn, amaal.timing, "Amaal", amaal.audioUrl)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TasbihFatimaCard(
    count: Int,
    phase: Int,
    onTap: () -> Unit,
    onReset: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val (phraseAr, phraseEn, target) = when (phase) {
        0 -> Triple("سُبْحَانَ اللَّهِ وَاَللَّهُ أَكْبَرُ", "Allahu Akbar (Allah is the Greatest)", 34)
        1 -> Triple("الْحَمْدُ لِلَّهِ", "Alhamdulillah (All praise is for Allah)", 33)
        else -> Triple("سُبْحَانَ اللَّهِ", "SubhanAllah (Glory be to Allah)", 33)
    }
    val totalDone = when (phase) {
        0 -> count
        1 -> 34 + count
        else -> 67 + count
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MetallicGold.copy(alpha = 0.6f), MaterialTheme.shapes.large)
            .testTag("tasbih_fatima_card"),
        colors = CardDefaults.cardColors(containerColor = DeepEmerald),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tasbih-e-Fatima Zahra (SA)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MetallicGold,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onReset,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("tasbih_reset_btn")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset Tasbih", tint = PureWhite)
                }
            }

            Text(
                text = phraseAr,
                style = arabicScriptTextStyle(26f),
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = phraseEn,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(MetallicGold)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTap()
                    }
                    .testTag("tasbih_tap_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$count / $target",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TAP",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepEmerald
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (totalDone / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MetallicGold,
                trackColor = PureWhite.copy(alpha = 0.2f)
            )

            Text(
                text = "Phase ${phase + 1} of 3 • Total: $totalDone / 100 (34 Allahu Akbar • 33 Alhamdulillah • 33 SubhanAllah)",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AmaalExpandableCard(
    amaal: AmaalEntity,
    preferences: UserPreferences,
    onPlay: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val strings = LocalStrings.current
    val appLang = LocalAppLanguage.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { expanded = !expanded }
            .testTag("amaal_card_${amaal.id}"),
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
                    Text(amaal.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = when (appLang) {
                            AppLanguage.URDU -> amaal.titleUr.ifBlank { amaal.titleEn }
                            AppLanguage.ARABIC -> amaal.titleAr.ifBlank { amaal.titleEn }
                            AppLanguage.ROMAN_URDU -> amaal.titleRoman.ifBlank { amaal.titleEn }
                            AppLanguage.ENGLISH -> amaal.titleEn
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(amaal.timing, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }

            if (expanded) {
                HorizontalDivider()
                Text(
                    text = when (preferences.translationLanguage) {
                        AppLanguage.URDU -> amaal.instructionsUr
                        AppLanguage.ROMAN_URDU -> amaal.instructionsRoman
                        else -> amaal.instructionsEn
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (amaal.arabicText.isNotBlank()) {
                    MultilingualReligiousTextBlock(
                        arabicText = amaal.arabicText,
                        translationEn = amaal.translationEn,
                        translationUr = amaal.translationUr,
                        transliterationRoman = amaal.transliterationRoman,
                        translationLanguage = preferences.translationLanguage,
                        arabicFontSizeSp = preferences.arabicFontSizeSp,
                        translationFontSizeSp = preferences.translationFontSizeSp
                    )
                }
                Text(
                    text = "${strings.sourceLabel}: ${amaal.reference}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (amaal.audioUrl.isNotBlank()) {
                        Button(onClick = onPlay) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.playAction)
                        }
                    }
                    OutlinedButton(onClick = {
                        copyToClipboard(context, amaal.titleEn, "${amaal.instructionsEn}\n\n${amaal.arabicText}")
                    }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.copyAction)
                    }
                }
            }
        }
    }
}
