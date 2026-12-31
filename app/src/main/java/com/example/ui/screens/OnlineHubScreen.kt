package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.FreeMusicWebsite
import com.example.data.OnlineMusicService
import com.example.data.OnlineTrackItem
import com.example.data.SeedCatalog
import com.example.ui.components.KaraokeCard
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.StatusError
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite

@Composable
fun OnlineHubScreen(
    onlineQuery: String,
    onlineResults: List<OnlineTrackItem>,
    onlineLoading: Boolean,
    onlineError: String?,
    resolvingTrackId: String?,
    onOnlineQueryChange: (String) -> Unit,
    onSearchOnline: (String) -> Unit,
    onPlayOnlineTrack: (OnlineTrackItem) -> Unit,
    onEnqueueOnlineTrack: (OnlineTrackItem) -> Unit,
    onAddStreamUrl: (title: String, artist: String, category: String, url: String, isVideo: Boolean, autoPlay: Boolean) -> Unit,
    onPauseLocalAudio: () -> Unit = {},
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Search Online, 1=Free Sites & YT, 2=Direct URL
    var embeddedUrl by remember { mutableStateOf<String?>(null) }

    val openWebsite: (String) -> Unit = { url ->
        val ok = OnlineMusicService.openExternalUrl(context, url)
        if (!ok) {
            onNotify("ไม่สามารถเปิดลิงก์นี้บนอุปกรณ์ได้")
        }
    }

    val openInApp: (String) -> Unit = { url ->
        if (OnlineMusicService.isValidHttpUrl(url)) {
            onPauseLocalAudio()
            embeddedUrl = url
        }
    }

    // Auto-load first batch of free playable tracks when entering Online Hub
    LaunchedEffect(Unit) {
        if (onlineResults.isEmpty() && !onlineLoading && onlineError == null) {
            onSearchOnline(onlineQuery.ifBlank { "เพลงวัยรุ่น" })
        }
    }

    embeddedUrl?.let { activeUrl ->
        WebKaraokeStageScreen(
            initialUrl = activeUrl,
            isFullscreen = false,
            onToggleFullscreen = {},
            onPauseLocalAudio = onPauseLocalAudio,
            onClose = { embeddedUrl = null },
            onNotify = onNotify
        )
        return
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
                title = "เว็บเพลงฟรี & คาราโอเกะออนไลน์",
                subtitle = "เชื่อมต่อ MugOke • Internet Archive • YouTube คาราโอเกะ • วางลิงก์สตรีมตรง"
            )
        }

        // Featured MugOke.com Quick Card
        item {
            KaraokeCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("featured_mugoke_card"),
                usePurpleBorder = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0x30D8AC55), Color(0x388B5CF6)))
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x2EF87171))
                                .border(1.dp, Color(0x66F87171), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.OndemandVideo, contentDescription = "MugOke Karaoke", tint = Color(0xFFF87171), modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "MugOke คาราโอเกะออนไลน์",
                                    style = MaterialTheme.typography.titleMedium.copy(color = GoldBright, fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Text(
                                    text = "ลิงก์หลัก",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BgObsidian,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GoldBright)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "mugoke.com/karaoke • ร้องคาราโอเกะฟรีทั้งเพลงไทยและสากล",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextWhite),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryGoldButton(
                            text = "เปิดร้องในแอป",
                            onClick = { openInApp(OnlineMusicService.MUGOKE_KARAOKE_URL) },
                            leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mugoke_open_in_app_btn")
                        )
                        OutlinedButton(
                            onClick = { openWebsite(OnlineMusicService.MUGOKE_KARAOKE_URL) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mugoke_open_browser_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = TextWhite, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("เปิดในเบราว์เซอร์", color = TextWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Top Mode Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HubTabButton(
                    label = "ค้นหาเพลงฟรี",
                    icon = Icons.Rounded.CloudQueue,
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("online_tab_search")
                )
                HubTabButton(
                    label = "เว็บ & YouTube",
                    icon = Icons.Rounded.Language,
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("online_tab_sites")
                )
                HubTabButton(
                    label = "วางลิงก์ URL",
                    icon = Icons.Rounded.Link,
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("online_tab_url")
                )
            }
        }

        when (selectedTab) {
            0 -> {
                // Live Search Internet Archive
                item {
                    KaraokeCard(usePurpleBorder = true) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Public, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "ค้นหาและสตรีมฟรีจาก Internet Archive (ไม่ต้องใช้ API Key)",
                                    style = MaterialTheme.typography.titleSmall.copy(color = GoldBright)
                                )
                            }

                            OutlinedTextField(
                                value = onlineQuery,
                                onValueChange = onOnlineQueryChange,
                                placeholder = {
                                    Text("พิมพ์ชื่อแนวเพลง เช่น ลูกทุ่ง, หมอลำ, karaoke, jazz...", color = TextMuted)
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Search, contentDescription = null, tint = GoldPrimary)
                                },
                                trailingIcon = {
                                    if (onlineQuery.isNotEmpty()) {
                                        IconButton(onClick = { onOnlineQueryChange("") }) {
                                            Icon(Icons.Rounded.Clear, contentDescription = "ล้างคำค้น", tint = TextSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { onSearchOnline(onlineQuery) }),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceCardElevated,
                                    unfocusedContainerColor = SurfaceCard,
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = GoldBorder,
                                    cursorColor = GoldPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("online_search_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(OnlineMusicService.QUICK_SEARCH_CHIPS) { chip ->
                                    FilterChip(
                                        selected = onlineQuery.equals(chip, ignoreCase = true),
                                        onClick = {
                                            onOnlineQueryChange(chip)
                                            onSearchOnline(chip)
                                        },
                                        label = { Text(chip) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PurpleNeon,
                                            selectedLabelColor = TextWhite,
                                            containerColor = SurfaceCardElevated,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PrimaryGoldButton(
                                    text = if (onlineLoading) "กำลังค้นหา..." else "ค้นหาเพลงฟรี",
                                    onClick = { onSearchOnline(onlineQuery) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("online_search_btn")
                                )
                                OutlinedButton(
                                    onClick = {
                                        openWebsite(OnlineMusicService.buildYouTubeKaraokeSearchUrl(onlineQuery))
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("online_open_yt_search_btn")
                                ) {
                                    Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("ค้นหาบน YouTube", color = TextWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                if (onlineLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = GoldBright)
                                Text("กำลังเชื่อมต่อ Internet Archive Audio...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                } else if (!onlineError.isNullOrBlank()) {
                    item {
                        KaraokeCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(onlineError, color = StatusError, style = MaterialTheme.typography.bodyMedium)
                                OutlinedButton(
                                    onClick = {
                                        openWebsite(OnlineMusicService.buildYouTubeKaraokeSearchUrl(onlineQuery))
                                    }
                                ) {
                                    Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("เปิดค้นหาคาราโอเกะใน YouTube แทน", color = TextWhite)
                                }
                            }
                        }
                    }
                } else if (onlineResults.isEmpty()) {
                    item {
                        KaraokeCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CloudQueue, contentDescription = null, tint = GoldPrimary.copy(alpha = 0.7f), modifier = Modifier.size(44.dp))
                                Text("กดปุ่ม \"ค้นหาเพลงฟรี\" หรือแตะหมวดด้านบน", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "ระบบจะดึงรายการไฟล์ MP3 สาธารณะจาก Internet Archive มาเปิดเล่นพร้อม EQ / Reverb / Auto-Cut ในแอปได้เลย",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "ผลลัพธ์ออนไลน์ (${onlineResults.size} รายการ) • แตะเล่นเพื่อสตรีมเข้าเครื่องเล่น",
                            style = MaterialTheme.typography.labelLarge.copy(color = GoldBright)
                        )
                    }
                    items(onlineResults, key = { it.identifier }) { item ->
                        val isResolving = resolvingTrackId == item.identifier
                        KaraokeCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x2E8B5CF6))
                                        .border(1.dp, PurpleBorder, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isResolving) {
                                        CircularProgressIndicator(
                                            color = GoldBright,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = PurpleBright)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(color = TextWhite, fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append(item.artist)
                                            if (item.year.isNotBlank()) append(" • ${item.year}")
                                            append(" • ${item.sourceName}")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    enabled = resolvingTrackId == null,
                                    onClick = { onEnqueueOnlineTrack(item) },
                                    modifier = Modifier.testTag("online_queue_${item.identifier}")
                                ) {
                                    Icon(Icons.Rounded.QueueMusic, contentDescription = "เพิ่มเข้าคิว", tint = PurpleBright)
                                }
                                IconButton(
                                    enabled = resolvingTrackId == null,
                                    onClick = { onPlayOnlineTrack(item) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("online_play_${item.identifier}")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "สตรีมเล่นทันที", tint = GoldBright, modifier = Modifier.size(28.dp))
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Curated YouTube Karaoke & Legal Free Music Sites
                item {
                    Text(
                        text = "คาราโอเกะเพลงลูกทุ่ง • หมอลำ • เพลงดัง (YouTube)",
                        style = MaterialTheme.typography.titleMedium.copy(color = GoldBright)
                    )
                }
                items(OnlineMusicService.YOUTUBE_KARAOKE_LINKS, key = { it.id }) { site ->
                    WebsiteLinkCard(
                        site = site,
                        onOpen = {
                            if (site.id == "mugoke_karaoke") {
                                openInApp(site.url)
                            } else {
                                openWebsite(site.url)
                            }
                        }
                    )
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "เว็บไซต์เพลงฟรี / Creative Commons (โหลด MP3 ใส่ USB ได้)",
                        style = MaterialTheme.typography.titleMedium.copy(color = PurpleBright)
                    )
                }
                items(OnlineMusicService.FREE_AUDIO_WEBSITES, key = { it.id }) { site ->
                    WebsiteLinkCard(site = site, onOpen = { openWebsite(site.url) })
                }

                item {
                    KaraokeCard(usePurpleBorder = true) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Usb, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
                            Text(
                                text = "เคล็ดลับ: สามารถดาวน์โหลดไฟล์ MP3 ฟรีจาก Soundimage / Free Music Archive / Internet Archive ใส่แฟลชไดรฟ์ USB แล้วเสียบสแกนเข้าแอปเพื่อร้องออฟไลน์ได้ทันที (เพลงที่มีลิขสิทธิ์แนะนำเปิดผ่าน YouTube คาราโอเกะโดยตรง)",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                }
            }

            2 -> {
                item {
                    DirectStreamUrlCard(onAddStreamUrl = onAddStreamUrl)
                }
            }
        }
    }
}

@Composable
private fun HubTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (selected) {
        Brush.horizontalGradient(listOf(Color(0x40D8AC55), Color(0x408B5CF6)))
    } else {
        Brush.horizontalGradient(listOf(SurfaceCard, SurfaceCard))
    }
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgBrush)
            .border(1.dp, if (selected) GoldBright else Color(0x30FFFFFF), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) GoldBright else TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (selected) TextWhite else TextSecondary,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WebsiteLinkCard(
    site: FreeMusicWebsite,
    onOpen: () -> Unit
) {
    val accent = if (site.isYouTubeKaraoke) Color(0xFFF87171) else GoldBright
    KaraokeCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("website_card_${site.id}"),
        usePurpleBorder = !site.isYouTubeKaraoke
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (site.isYouTubeKaraoke) Icons.Rounded.OndemandVideo else Icons.Rounded.Language,
                    contentDescription = site.name,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = site.name,
                        style = MaterialTheme.typography.titleSmall.copy(color = TextWhite, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = site.badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = site.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "เปิดเว็บไซต์",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DirectStreamUrlCard(
    onAddStreamUrl: (title: String, artist: String, category: String, url: String, isVideo: Boolean, autoPlay: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("ลูกทุ่ง") }
    var isVideo by remember { mutableStateOf(false) }

    KaraokeCard(usePurpleBorder = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "เพิ่มลิงก์สตรีมตรงจากเว็บเพลงฟรี (Direct MP3 / MP4 URL)",
                style = MaterialTheme.typography.titleMedium.copy(color = GoldBright)
            )
            Text(
                text = "วางลิงก์ไฟล์เสียงหรือวิดีโอที่ลงท้ายด้วย .mp3, .m4a หรือ .mp4 เพื่อสตรีมเข้าเวทีคาราโอเกะและปรับ EQ / Echo / Auto-Cut ได้ทันที",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("ลิงก์ URL (https://...mp3 หรือ .mp4) *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("direct_url_input")
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("ชื่อเพลง") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = artist,
                onValueChange = { artist = it },
                label = { Text("ศิลปิน / แหล่งที่มา") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(SeedCatalog.CATEGORIES.filter { it != "ไฟล์นำเข้า" }) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("เป็นไฟล์วิดีโอ MP4 (แสดงภาพบนเวที)", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = isVideo,
                    onCheckedChange = { isVideo = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = BgObsidian, checkedTrackColor = GoldPrimary)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onAddStreamUrl(title, artist, category, url, isVideo, false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = TextWhite, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("บันทึกเข้าคลัง", color = TextWhite)
                }
                PrimaryGoldButton(
                    text = "สตรีมเล่นทันที",
                    onClick = { onAddStreamUrl(title, artist, category, url, isVideo, true) },
                    leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("direct_url_play_btn")
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebKaraokeStageScreen(
    initialUrl: String = OnlineMusicService.MUGOKE_KARAOKE_URL,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    onPauseLocalAudio: () -> Unit,
    onClose: (() -> Unit)? = null,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var activeUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    var activeTitle by remember { mutableStateOf("MugOke คาราโอเกะออนไลน์") }
    var urlInput by remember(initialUrl) { mutableStateOf(initialUrl) }
    var showUrlBar by remember { mutableStateOf(false) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var pageError by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var customVideoView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val quickLinks = remember { OnlineMusicService.YOUTUBE_KARAOKE_LINKS }

    LaunchedEffect(Unit) {
        onPauseLocalAudio()
    }

    val loadTarget: (String, String) -> Unit = { newUrl, newTitle ->
        if (OnlineMusicService.isValidHttpUrl(newUrl)) {
            val clean = newUrl.trim()
            activeUrl = clean
            activeTitle = newTitle
            urlInput = clean
            showUrlBar = false
            pageError = null
            onPauseLocalAudio()
            webViewRef?.loadUrl(clean)
        } else {
            onNotify("ลิงก์ต้องขึ้นต้นด้วย http:// หรือ https://")
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try { customViewCallback?.onCustomViewHidden() } catch (_: Exception) { }
            customVideoView = null
            customViewCallback = null
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    BackHandler(enabled = customVideoView != null || showUrlBar || webViewRef?.canGoBack() == true || onClose != null) {
        when {
            customVideoView != null -> {
                customViewCallback?.onCustomViewHidden()
                customVideoView = null
                customViewCallback = null
            }
            showUrlBar -> showUrlBar = false
            webViewRef?.canGoBack() == true -> webViewRef?.goBack()
            onClose != null -> onClose()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact stage toolbar (hidden only when app fullscreen mode hides chrome? Keep slim for switching)
            if (!isFullscreen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCardElevated)
                        .border(1.dp, GoldBorder)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onClose != null || webViewRef?.canGoBack() == true) {
                        IconButton(
                            onClick = {
                                val wv = webViewRef
                                if (wv != null && wv.canGoBack()) wv.goBack() else onClose?.invoke()
                            },
                            modifier = Modifier.testTag("webview_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ย้อนกลับ", tint = GoldBright)
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.OndemandVideo,
                            contentDescription = null,
                            tint = Color(0xFFF87171),
                            modifier = Modifier.padding(horizontal = 10.dp).size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeTitle,
                            style = MaterialTheme.typography.titleSmall.copy(color = GoldBright, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeUrl,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { showUrlBar = !showUrlBar },
                        modifier = Modifier.testTag("webview_edit_url_btn")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "เปลี่ยนลิงก์คาราโอเกะ", tint = GoldPrimary)
                    }
                    IconButton(
                        onClick = { webViewRef?.reload() },
                        modifier = Modifier.testTag("webview_reload_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "โหลดใหม่", tint = TextWhite)
                    }
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("webview_fullscreen_btn")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            contentDescription = "เต็มหน้าจอ",
                            tint = GoldBright
                        )
                    }
                    IconButton(
                        onClick = {
                            if (!OnlineMusicService.openExternalUrl(context, activeUrl)) {
                                onNotify("ไม่สามารถเปิดเบราว์เซอร์ได้")
                            }
                        },
                        modifier = Modifier.testTag("webview_external_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "เปิดในเบราว์เซอร์", tint = PurpleBright)
                    }
                    if (onClose != null) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("webview_close_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "ปิดหน้าต่างเว็บ", tint = TextWhite)
                        }
                    }
                }

                // Editable URL bar (collapsible)
                if (showUrlBar) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceCard)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            placeholder = { Text("วางลิงก์เว็บคาราโอเกะ https://...") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { loadTarget(urlInput, "ลิงก์คาราโอเกะ") }),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("webview_url_input")
                        )
                        PrimaryGoldButton(
                            text = "เปิด",
                            onClick = { loadTarget(urlInput, "ลิงก์คาราโอเกะ") },
                            modifier = Modifier.testTag("webview_url_go_btn")
                        )
                    }
                }

                // Quick karaoke link switcher chips
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0E0D19))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickLinks, key = { it.id }) { site ->
                        val selected = if (site.id == "mugoke_karaoke") {
                            activeUrl.contains("mugoke.com")
                        } else {
                            activeUrl == site.url || activeTitle == site.name
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { loadTarget(site.url, site.name) },
                            label = {
                                Text(
                                    text = if (site.id == "mugoke_karaoke") "MugOke" else site.badge,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = BgObsidian,
                                containerColor = SurfaceCardElevated,
                                labelColor = TextWhite
                            )
                        )
                    }
                }
            }

            if (loadProgress in 1..99) {
                LinearProgressIndicator(
                    progress = { loadProgress / 100f },
                    color = GoldBright,
                    trackColor = SurfaceCard,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (pageError != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x33EF4444))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pageError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFFCA5A5)),
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                loadTarget("https://mugoke.com/", "MugOke คาราโอเกะ")
                            }
                        ) {
                            Text("หน้าหลัก", color = GoldBright)
                        }
                        OutlinedButton(
                            onClick = {
                                pageError = null
                                webViewRef?.reload()
                            }
                        ) {
                            Text("ลองใหม่", color = TextWhite)
                        }
                    }
                }
            }

            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(android.graphics.Color.parseColor("#080810"))
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        // Remove '; wv' marker so YouTube/MugOke HTML5 players render cleanly
                        val defaultUa = settings.userAgentString.orEmpty()
                        if (defaultUa.contains("; wv")) {
                            settings.userAgentString = defaultUa.replace("; wv", "")
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                pageError = null
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                if (!url.isNullOrBlank()) {
                                    activeUrl = url
                                    urlInput = url
                                }
                                view?.title?.takeIf { it.isNotBlank() }?.let { activeTitle = it }
                            }

                            override fun onReceivedHttpError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                errorResponse: WebResourceResponse?
                            ) {
                                val code = errorResponse?.statusCode ?: return
                                if (request?.isForMainFrame == true && code >= 400) {
                                    pageError = if (code == 404) {
                                        "ไม่พบหน้าเว็บนี้ (404) — กด \"หน้าหลัก\" เพื่อเปิดคาราโอเกะที่ใช้ได้ทันที"
                                    } else {
                                        "เว็บไซต์ตอบกลับผิดพลาด (HTTP $code) — ลองกดเปิดหน้าหลักหรือในเบราว์เซอร์"
                                    }
                                }
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    pageError = "โหลดหน้าเว็บไม่สำเร็จ กรุณาตรวจอินเทอร์เน็ต หรือกดปุ่มเปิดในเบราว์เซอร์"
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val reqUri = request?.url ?: return true
                                val scheme = reqUri.scheme?.lowercase()
                                if (scheme == "http" || scheme == "https") {
                                    return false
                                }
                                return try {
                                    OnlineMusicService.openExternalUrl(context, reqUri.toString())
                                    true
                                } catch (_: Exception) {
                                    true
                                }
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                            }

                            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                if (customVideoView != null) {
                                    callback?.onCustomViewHidden()
                                    return
                                }
                                customVideoView = view
                                customViewCallback = callback
                            }

                            override fun onHideCustomView() {
                                customVideoView = null
                                customViewCallback = null
                            }
                        }
                        loadUrl(activeUrl)
                        webViewRef = this
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("mugoke_webview")
            )
        }

        // Native overlay for HTML5 fullscreen music video playback inside the app
        customVideoView?.let { fullView ->
            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        (fullView.parent as? android.view.ViewGroup)?.removeView(fullView)
                        addView(
                            fullView,
                            FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

