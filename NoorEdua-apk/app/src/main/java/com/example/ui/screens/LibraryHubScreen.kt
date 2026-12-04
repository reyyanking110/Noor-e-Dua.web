package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalStrings

private data class LibraryTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun LibraryHubScreen(
    onOpenDuas: () -> Unit,
    onOpenZiyarat: () -> Unit,
    onOpenAmaal: () -> Unit,
    onOpenBooks: () -> Unit,
    onOpenAhlulBayt: () -> Unit,
    onOpenKnowledge: () -> Unit,
    onOpenFiqh: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenOfflineAudio: () -> Unit,
    onImportJsonUri: (android.net.Uri) -> Unit
) {
    val strings = LocalStrings.current
    val jsonPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onImportJsonUri) }
    )

    val tiles = listOf(
        LibraryTile("duas", strings.duasLibrary, "12 Categories • Kumayl, Tawassul, Nudba…", Icons.Outlined.VolunteerActivism, onOpenDuas),
        LibraryTile("ziyarat", strings.ziyaratLibrary, "Ashura, Waritha, Arbaeen, Jamia Kabeera…", Icons.Outlined.Mosque, onOpenZiyarat),
        LibraryTile("amaal", strings.amaalTitle, "Daily, Ramadan, Laylatul Qadr & Tasbih", Icons.Outlined.AutoAwesome, onOpenAmaal),
        LibraryTile("books", strings.booksLibrary, "Nahjul Balagha, Sahifa, Mafatih, Al-Kafi…", Icons.AutoMirrored.Filled.MenuBook, onOpenBooks),
        LibraryTile("ahlulbayt", strings.ahlulBaytTitle, "Biographies, Dates & Verified Sayings", Icons.Outlined.Groups, onOpenAhlulBayt),
        LibraryTile("knowledge", strings.knowledgeTitle, "Usool, Furoo, Wilayat, Ghadir, Karbala", Icons.Outlined.School, onOpenKnowledge),
        LibraryTile("fiqh", strings.fiqhTitle, "Ayatullah Sistani Verified Rulings", Icons.Outlined.Balance, onOpenFiqh),
        LibraryTile("calendar", strings.calendarTitle, "Hijri-Gregorian & Wiladat/Shahadat", Icons.Filled.CalendarMonth, onOpenCalendar),
        LibraryTile("audio", strings.offlineAudioTitle, "Downloaded Recitations & Queue", Icons.Filled.Headphones, onOpenOfflineAudio)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = strings.navLibrary,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 164.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tiles, key = { it.id }) { tile ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clickable { tile.onClick() }
                        .testTag("library_tile_${tile.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.title,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tile.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tile.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Expand Verified Library", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Import verified Quran, Dua, or Book JSON packs offline.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        OutlinedButton(onClick = { jsonPicker.launch(arrayOf("application/json", "text/plain")) }) {
                            Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import")
                        }
                    }
                }
            }
        }
    }
}
