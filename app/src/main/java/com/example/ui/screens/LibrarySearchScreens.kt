package com.example.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OnlineMusicService
import com.example.data.SeedCatalog
import com.example.data.SongEntity
import com.example.ui.components.KaraokeCard
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongGridCard
import com.example.ui.components.SongListRow
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite

@Composable
fun SongLibraryScreen(
    songs: List<SongEntity>,
    selectedCategory: String?,
    currentSong: SongEntity?,
    isPlaying: Boolean,
    onSelectCategory: (String?) -> Unit,
    onImportMedia: () -> Unit,
    onScanFolder: () -> Unit,
    onOpenOnlineHub: () -> Unit = {},
    onPlaySong: (SongEntity) -> Unit,
    onEnqueueSong: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit
) {
    var isGridView by remember { mutableStateOf(true) }
    val filtered = remember(songs, selectedCategory) {
        if (selectedCategory == null) songs else songs.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SectionHeader(
            title = "คลังเพลงทั้งหมด",
            subtitle = "พบ ${filtered.size} เพลง ${selectedCategory?.let { "• หมวด $it" } ?: "• ทุกหมวดหมู่"}",
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { isGridView = true },
                        modifier = Modifier.testTag("library_grid_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = "มุมมองตาราง",
                            tint = if (isGridView) GoldBright else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = { isGridView = false },
                        modifier = Modifier.testTag("library_list_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewList,
                            contentDescription = "มุมมองรายการ",
                            tint = if (!isGridView) GoldBright else TextSecondary
                        )
                    }
                }
            }
        )

        Spacer(Modifier.height(10.dp))

        // Import Real Audio/Video + Folder Scan Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KaraokeCard(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onImportMedia)
                    .testTag("library_import_media_btn"),
                usePurpleBorder = true
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x338B5CF6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = PurpleBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("นำเข้าไฟล์เพลง/วิดีโอ", style = MaterialTheme.typography.titleSmall.copy(color = TextWhite), maxLines = 1)
                        Text("เลือกหลายไฟล์ MP3/MP4", style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
            }
            KaraokeCard(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onScanFolder)
                    .testTag("library_scan_folder_btn")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x28D8AC55)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Usb, contentDescription = "นำเข้าจาก USB หรือโฟลเดอร์", tint = GoldBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("นำเข้าจาก USB / โฟลเดอร์", style = MaterialTheme.typography.titleSmall.copy(color = GoldBright), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("เสียบแฟลชไดรฟ์สแกนอัตโนมัติ", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Quick banner button to Free Online Karaoke & Music Websites Hub
        KaraokeCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenOnlineHub)
                .testTag("library_open_online_hub_btn"),
            usePurpleBorder = true
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0x26D8AC55), Color(0x288B5CF6)))
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("เชื่อมต่อเว็บเพลงฟรี & คาราโอเกะออนไลน์", style = MaterialTheme.typography.titleSmall.copy(color = GoldBright), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("สตรีมฟรี Internet Archive • เปิด YouTube คาราโอเกะลูกทุ่ง/หมอลำ", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("ทั้งหมด (${songs.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = BgObsidian,
                        containerColor = SurfaceCard,
                        labelColor = TextSecondary
                    )
                )
            }
            items(SeedCatalog.CATEGORIES) { cat ->
                val count = songs.count { it.category == cat }
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                    label = { Text("$cat ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurpleNeon,
                        selectedLabelColor = TextWhite,
                        containerColor = SurfaceCard,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = null,
                        tint = GoldPrimary.copy(alpha = 0.6f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("ยังไม่มีเพลงในหมวดนี้", style = MaterialTheme.typography.titleMedium)
                    Text("ลองกดปุ่มนำเข้าไฟล์เพลงหรือเลือกหมวดอื่น", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 175.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { song ->
                    SongGridCard(
                        song = song,
                        isCurrent = song.id == currentSong?.id,
                        isPlaying = isPlaying,
                        onPlay = { onPlaySong(song) },
                        onEnqueue = { onEnqueueSong(song) },
                        onToggleFavorite = { onToggleFavorite(song) }
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { song ->
                    SongListRow(
                        song = song,
                        isCurrent = song.id == currentSong?.id,
                        isPlaying = isPlaying,
                        onPlay = { onPlaySong(song) },
                        onEnqueue = { onEnqueueSong(song) },
                        onToggleFavorite = { onToggleFavorite(song) }
                    )
                }
            }
        }
    }
}

@Composable
fun SearchSongsScreen(
    songs: List<SongEntity>,
    query: String,
    recentSearches: List<String>,
    currentSong: SongEntity?,
    isPlaying: Boolean,
    isWide: Boolean,
    onQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit,
    onOpenOnlineSearch: (String) -> Unit = {},
    onPlaySong: (SongEntity) -> Unit,
    onEnqueueSong: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit
) {
    val context = LocalContext.current
    val results = remember(songs, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) songs
        else songs.filter {
            it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                it.code.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "ค้นหาเพลงอัจฉริยะ",
                subtitle = "รองรับชื่อเพลง, ศิลปิน, หมวดหมู่ และรหัสเพลง (เช่น CJ-101)"
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        "พิมพ์ชื่อเพลง ศิลปิน หรือรหัสเพลง เช่น CJ-102...",
                        color = TextMuted
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = GoldPrimary)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "ล้างคำค้น", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(color = TextWhite),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceCardElevated,
                    unfocusedContainerColor = SurfaceCard,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = GoldBorder,
                    cursorColor = GoldPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_large_input")
            )
        }

        // One-tap Online Free Audio & YouTube Karaoke search actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onOpenOnlineSearch(query) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("search_online_free_btn")
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ค้นหาเว็บเพลงฟรี", color = GoldBright, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        OnlineMusicService.openExternalUrl(
                            context,
                            OnlineMusicService.buildYouTubeKaraokeSearchUrl(query)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("search_youtube_karaoke_btn")
                ) {
                    Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("YouTube คาราโอเกะ", color = TextWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Quick search chips + KTV numeric code keypad
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recentSearches) { term ->
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0x288B5CF6))
                                .border(1.dp, PurpleBorder, RoundedCornerShape(999.dp))
                                .clickable {
                                    onQueryChange(term)
                                    onCommitSearch(term)
                                }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = term,
                                style = MaterialTheme.typography.labelLarge.copy(color = PurpleBright)
                            )
                        }
                    }
                }

                // KTV Code Quick Keypad
                KaraokeCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ปุ่มลัดค้นหาด้วยรหัสเพลง (KTV Code)",
                            style = MaterialTheme.typography.labelMedium.copy(color = GoldBright)
                        )
                        Spacer(Modifier.height(8.dp))
                        val keys = listOf("CJ-", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(keys) { k ->
                                Box(
                                    modifier = Modifier
                                        .size(width = if (k == "CJ-") 54.dp else 48.dp, height = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SurfaceCardElevated)
                                        .border(1.dp, GoldBorder, RoundedCornerShape(10.dp))
                                        .clickable { onQueryChange(query + k) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = k,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            color = GoldBright
                                        )
                                    )
                                }
                            }
                            item {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x33EF4444))
                                        .clickable {
                                            if (query.isNotEmpty()) onQueryChange(query.dropLast(1))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Backspace,
                                        contentDescription = "ลบตัวอักษร",
                                        tint = TextWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "ผลการค้นหา (${results.size} รายการ)",
                style = MaterialTheme.typography.titleMedium.copy(color = GoldBright)
            )
        }

        if (results.isEmpty()) {
            item {
                KaraokeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("ไม่พบเพลงที่ตรงกับ \"$query\"", style = MaterialTheme.typography.titleMedium)
                        Text("ลองค้นหาด้วยคำสั้นลง หรือรหัสเช่น CJ-101", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            items(results, key = { it.id }) { song ->
                SongListRow(
                    song = song,
                    isCurrent = song.id == currentSong?.id,
                    isPlaying = isPlaying,
                    onPlay = {
                        onCommitSearch(query)
                        onPlaySong(song)
                    },
                    onEnqueue = { onEnqueueSong(song) },
                    onToggleFavorite = { onToggleFavorite(song) }
                )
            }
        }
    }
}

private data class CategoryMeta(
    val name: String,
    val subtitle: String,
    val icon: ImageVector,
    val usePurple: Boolean
)

@Composable
fun CategoriesScreen(
    songs: List<SongEntity>,
    onSelectCategory: (String) -> Unit
) {
    val metas = listOf(
        CategoryMeta("ลูกทุ่ง", "คลาสสิก & ลูกทุ่งยอดนิยม", Icons.Rounded.Album, false),
        CategoryMeta("หมอลำ", "ลำซิ่ง เต้ยม่วน สนุกสนาน", Icons.Rounded.Nightlife, true),
        CategoryMeta("สตริง", "ไทยสตริงโดนใจทุกยุค", Icons.Rounded.MusicNote, false),
        CategoryMeta("เพื่อชีวิต", "บทเพลงตำนานและพลังใจ", Icons.Rounded.Spa, false),
        CategoryMeta("ป๊อป", "จังหวะสดใส ร้องง่าย", Icons.Rounded.Mic, true),
        CategoryMeta("ร็อก", "พลังเสียงจัดเต็มบนเวที", Icons.Rounded.ElectricBolt, true),
        CategoryMeta("แจ๊ส", "นุ่มนวล ฟีลคาเฟ่ยามดึก", Icons.Rounded.LibraryMusic, false),
        CategoryMeta("สากล", "International Karaoke Hits", Icons.Rounded.Public, true),
        CategoryMeta("ไฟล์นำเข้า", "เพลง & วิดีโอจากเครื่องคุณ", Icons.Rounded.FileUpload, false)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .padding(16.dp)
    ) {
        SectionHeader(
            title = "หมวดหมู่เพลง",
            subtitle = "เลือกแนวเพลงที่ต้องการเพื่อเปิดคลังเพลงที่คัดกรองแล้ว"
        )
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 180.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(metas) { meta ->
                val count = songs.count { it.category == meta.name }
                val accent = if (meta.usePurple) PurpleBright else GoldBright
                KaraokeCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCategory(meta.name) }
                        .testTag("category_card_${meta.name}"),
                    usePurpleBorder = meta.usePurple
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        accent.copy(alpha = 0.14f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.18f))
                                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = meta.icon,
                                    contentDescription = meta.name,
                                    tint = accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = "$count เพลง",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                        Text(
                            text = meta.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = meta.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    songs: List<SongEntity>,
    currentSong: SongEntity?,
    isPlaying: Boolean,
    onPlaySong: (SongEntity) -> Unit,
    onEnqueueSong: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onQueueAllFavorites: (List<SongEntity>) -> Unit
) {
    val favs = remember(songs) { songs.filter { it.isFavorite } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "รายการโปรด",
                subtitle = "บันทึกไว้ทั้งหมด ${favs.size} เพลงในฐานข้อมูลเครื่อง",
                trailing = {
                    if (favs.isNotEmpty()) {
                        PrimaryGoldButton(
                            text = "เพิ่มเข้าคิวทั้งหมด",
                            onClick = { onQueueAllFavorites(favs) },
                            leadingIcon = {
                                Icon(Icons.Rounded.PlaylistPlay, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        )
                    }
                }
            )
        }
        if (favs.isEmpty()) {
            item {
                KaraokeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = GoldPrimary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("ยังไม่มีเพลงในรายการโปรด", style = MaterialTheme.typography.titleMedium)
                        Text("กดไอคอนหัวใจที่เพลงใดก็ได้เพื่อบันทึกไว้ที่นี่", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            items(favs, key = { it.id }) { song ->
                SongListRow(
                    song = song,
                    isCurrent = song.id == currentSong?.id,
                    isPlaying = isPlaying,
                    onPlay = { onPlaySong(song) },
                    onEnqueue = { onEnqueueSong(song) },
                    onToggleFavorite = { onToggleFavorite(song) }
                )
            }
        }
    }
}
