package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppLanguage
import com.example.core.localization.LocalStrings
import com.example.data.preferences.UserPreferences
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MultilingualReligiousTextBlock
import com.example.ui.components.NoorTopBar
import com.example.ui.theme.arabicScriptTextStyle
import com.example.ui.viewmodel.AhlulBaytViewModel
import com.example.ui.viewmodel.BooksViewModel

@Composable
fun BooksLibraryScreen(
    viewModel: BooksViewModel,
    onBack: () -> Unit,
    onOpenBook: (String) -> Unit
) {
    val strings = LocalStrings.current
    val appLang = LocalAppLanguage.current
    val books by viewModel.books.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.booksLibrary, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(books, key = { it.id }) { book ->
                val isBookmarked = "BOOK:${book.id}" in bookmarkIds
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBook(book.id) }
                        .testTag("book_card_${book.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_books_pattern),
                            contentDescription = book.titleEn,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(book.titleAr, style = arabicScriptTextStyle(18f), color = MaterialTheme.colorScheme.primary)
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
                            Text(book.author, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> book.descriptionUr.ifBlank { book.descriptionEn }
                                    AppLanguage.ROMAN_URDU -> book.descriptionRoman.ifBlank { book.descriptionEn }
                                    else -> book.descriptionEn
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                color = if (book.isCompleteBook) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (book.isCompleteBook) {
                                        "Complete Authorized Text • ${book.chapterCount} ch."
                                    } else {
                                        "Curated Excerpt (${book.chapterCount} ch.) • Not Complete Book"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (book.isCompleteBook) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.toggleBookBookmark(book) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove book bookmark" else "Bookmark book",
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
fun BookReaderScreen(
    bookId: String,
    viewModel: BooksViewModel,
    preferences: UserPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val appLang = LocalAppLanguage.current
    val book by viewModel.getBook(bookId).collectAsStateWithLifecycle(initialValue = null)
    var searchQuery by remember { mutableStateOf("") }
    val chapters by viewModel.getChapters(bookId, searchQuery).collectAsStateWithLifecycle(initialValue = emptyList())
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }
    val isBookBookmarked = "BOOK:$bookId" in bookmarkIds

    LaunchedEffect(book) {
        book?.let(viewModel::recordBookOpened)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(
            title = book?.let {
                when (appLang) {
                    AppLanguage.URDU -> it.titleUr.ifBlank { it.titleEn }
                    AppLanguage.ARABIC -> it.titleAr.ifBlank { it.titleEn }
                    else -> it.titleEn
                }
            } ?: "Book",
            onBack = onBack,
            actions = {
                book?.let { b ->
                    IconButton(
                        onClick = { viewModel.toggleBookBookmark(b) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isBookBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark book",
                            tint = if (isBookBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        )

        book?.let { b ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(b.titleAr, style = arabicScriptTextStyle(24f), color = MaterialTheme.colorScheme.primary)
                            Text(b.titleEn, style = MaterialTheme.typography.headlineMedium)
                            Text("${b.author} • ${b.era}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = when (preferences.translationLanguage) {
                                    AppLanguage.URDU -> b.descriptionUr.ifBlank { b.descriptionEn }
                                    AppLanguage.ROMAN_URDU -> b.descriptionRoman.ifBlank { b.descriptionEn }
                                    else -> b.descriptionEn
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(b.licensingNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (b.sourceAttribution.isNotBlank()) {
                                Text("Source: ${b.sourceAttribution}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            if (b.edition.isNotBlank()) {
                                Text("Edition: ${b.edition}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Text("Languages: ${b.languages}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (b.isCompleteBook) {
                                                "Complete Book Offline"
                                            } else {
                                                "Curated Excerpt (${b.chapterCount} ch.) — Not Full Book"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.toggleBookBookmark(b)
                                        Toast.makeText(
                                            context,
                                            if (!isBookBookmarked) "Book added to bookmarks" else "Removed from bookmarks",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                ) {
                                    Icon(
                                        if (isBookBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isBookBookmarked) "Bookmarked" else "Bookmark")
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        placeholder = { Text("Search inside ${b.titleEn}…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (chapters.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Matching Chapters",
                            body = "Clear your filter above to view the verified chapters bundled in this book."
                        )
                    }
                } else {
                    items(chapters, key = { it.id }) { chapter ->
                        val isBookmarked = "BOOK_PASSAGE:${chapter.id}" in bookmarkIds
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${chapter.chapterNumber}. " + when (appLang) {
                                            AppLanguage.URDU -> chapter.titleUr.ifBlank { chapter.titleEn }
                                            AppLanguage.ARABIC -> chapter.titleAr.ifBlank { chapter.titleEn }
                                            else -> chapter.titleEn
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.togglePassageBookmark(b, chapter) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = "Bookmark passage",
                                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                MultilingualReligiousTextBlock(
                                    arabicText = chapter.arabicText,
                                    translationEn = chapter.translationEn,
                                    translationUr = chapter.translationUr,
                                    transliterationRoman = chapter.transliterationRoman,
                                    translationLanguage = preferences.translationLanguage,
                                    arabicFontSizeSp = preferences.arabicFontSizeSp,
                                    translationFontSizeSp = preferences.translationFontSizeSp
                                )

                                Text(
                                    text = "Reference: ${chapter.referenceNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MasumeenListScreen(
    viewModel: AhlulBaytViewModel,
    onBack: () -> Unit,
    onOpenMasoom: (Int) -> Unit
) {
    val strings = LocalStrings.current
    val appLang = LocalAppLanguage.current
    val masumeen by viewModel.masumeen.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(title = strings.ahlulBaytTitle, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(masumeen, key = { it.id }) { m ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMasoom(m.id) }
                        .testTag("masoom_card_${m.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(m.id.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(m.titleAr, style = arabicScriptTextStyle(18f), color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = when (appLang) {
                                    AppLanguage.URDU -> m.titleUr.ifBlank { m.titleEn }
                                    AppLanguage.ARABIC -> m.titleAr.ifBlank { m.titleEn }
                                    else -> m.titleEn
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(m.epithet, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Text("Burial / Status: ${m.burialPlace}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MasoomDetailScreen(
    masoomId: Int,
    viewModel: AhlulBaytViewModel,
    onBack: () -> Unit,
    preferences: UserPreferences = UserPreferences()
) {
    val masoom by viewModel.getMasoom(masoomId).collectAsStateWithLifecycle(initialValue = null)
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val isBookmarked = remember(bookmarks, masoomId) { bookmarks.any { it.id == "MASOOM:$masoomId" } }
    val appLang = LocalAppLanguage.current
    val showUrduFirst = appLang == AppLanguage.URDU || preferences.translationLanguage == AppLanguage.URDU

    LaunchedEffect(masoom) {
        masoom?.let(viewModel::recordOpened)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorTopBar(
            title = masoom?.let {
                when (appLang) {
                    AppLanguage.URDU -> it.titleUr.ifBlank { it.titleEn }
                    AppLanguage.ARABIC -> it.titleAr.ifBlank { it.titleEn }
                    else -> it.titleEn
                }
            } ?: "Biography",
            onBack = onBack,
            actions = {
                masoom?.let { m ->
                    IconButton(onClick = { viewModel.toggleBookmark(m) }) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Biography"
                        )
                    }
                }
            }
        )

        masoom?.let { m ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(m.titleAr, style = arabicScriptTextStyle(26f), color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (showUrduFirst) m.titleUr.ifBlank { m.titleEn } else m.titleEn,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(m.epithet, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Text(
                            text = if (showUrduFirst) m.introUr.ifBlank { m.introEn } else m.introEn,
                            style = if (showUrduFirst) com.example.ui.theme.urduNastaliqTextStyle(17f) else MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                InfoSectionCard("Birth & Martyrdom / Station") {
                    Text("Birth: ${m.birthHijri} (${m.birthGregorian}) • ${m.birthPlace}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Passing / Martyrdom: ${m.martyrdomHijri} (${m.martyrdomGregorian})", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Shrine / Location: ${m.burialPlace}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }

                InfoSectionCard("Biography & Historical Context") {
                    if (showUrduFirst) {
                        Text(m.biographyUr, style = com.example.ui.theme.urduNastaliqTextStyle(17f))
                        Spacer(Modifier.height(8.dp))
                        Text(m.biographyEn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text(m.biographyEn, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(8.dp))
                        Text(m.biographyUr, style = com.example.ui.theme.urduNastaliqTextStyle(16f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Historical Context: ${m.historicalBackground}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                InfoSectionCard("Key Events & Teachings") {
                    Text(m.keyEvents, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    Text(m.teachings, style = MaterialTheme.typography.bodyMedium)
                }

                InfoSectionCard("Verified Saying & Reference") {
                    Text(m.verifiedSayings, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(6.dp))
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            "Source: ${m.sayingsReference}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoSectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}
