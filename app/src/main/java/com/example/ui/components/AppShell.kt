package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SongEntity
import com.example.ui.KaraokeRoute
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfacePlayerBar
import com.example.ui.theme.SurfaceSidebar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.util.Formatters
import kotlinx.coroutines.delay

@Composable
fun KaraokeSidebar(
    currentRoute: KaraokeRoute,
    queueCount: Int,
    onSelectRoute: (KaraokeRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(248.dp)
            .fillMaxHeight()
            .background(SurfaceSidebar)
            .border(width = 1.dp, color = Color(0x28D8AC55))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        // Brand Logo Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFF1F1A33), Color(0xFF141222)))
                )
                .border(1.dp, GoldBorder, RoundedCornerShape(14.dp))
                .clickable { onSelectRoute(KaraokeRoute.DASHBOARD) }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.ic_karaoke_logo_1798712237353)
            } else null
            AsyncImage(
                model = R.drawable.ic_karaoke_logo_1798712237353,
                contentDescription = "โลโก้ ช่างโจ Karaoke Pro",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, GoldPrimary, RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ช่างโจ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = "ช่างโจโจ้โกโกบา",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextWhite,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "KARAOKE PRO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PurpleBright,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = DividerSubtle)
        Spacer(Modifier.height(10.dp))

        // Scrollable 12 menu items
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KaraokeRoute.entries.forEach { route ->
                val selected = route == currentRoute
                val bgBrush = if (selected) {
                    Brush.horizontalGradient(listOf(Color(0x38D8AC55), Color(0x388B5CF6)))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgBrush)
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) GoldBorder else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectRoute(route) }
                        .padding(horizontal = 12.dp)
                        .testTag("nav_${route.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = route.icon,
                        contentDescription = route.label,
                        tint = if (selected) GoldBright else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = route.label,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) TextWhite else TextSecondary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (route == KaraokeRoute.QUEUE && queueCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(PurpleNeon)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$queueCount",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = DividerSubtle)
        Spacer(Modifier.height(10.dp))
        DemoStatusPill(modifier = Modifier.fillMaxWidth())
    }
}

/**
 * Slim persistent Navigation Rail tailored for Medium tablets (portrait 7"-10" screens, 600-839dp).
 * Keeps all 12 Karaoke Pro routes one tap away while maximizing stage/mixer workspace.
 */
@Composable
fun KaraokeNavigationRail(
    currentRoute: KaraokeRoute,
    queueCount: Int,
    onSelectRoute: (KaraokeRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(80.dp)
            .fillMaxHeight()
            .background(SurfaceSidebar)
            .border(width = 1.dp, color = Color(0x28D8AC55))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.ic_karaoke_logo_1798712237353)
        } else null
        AsyncImage(
            model = R.drawable.ic_karaoke_logo_1798712237353,
            contentDescription = "ช่างโจ Karaoke Pro",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, GoldPrimary, RoundedCornerShape(10.dp))
                .clickable { onSelectRoute(KaraokeRoute.DASHBOARD) }
        )

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = DividerSubtle)
        Spacer(Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KaraokeRoute.entries.forEach { route ->
                val selected = route == currentRoute
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) Color(0x388B5CF6) else Color.Transparent)
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) GoldBorder else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectRoute(route) }
                        .padding(vertical = 8.dp)
                        .testTag("rail_${route.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (route == KaraokeRoute.QUEUE && queueCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = PurpleNeon, contentColor = TextWhite) {
                                    Text("$queueCount")
                                }
                            }
                        ) {
                            Icon(
                                imageVector = route.icon,
                                contentDescription = route.label,
                                tint = if (selected) GoldBright else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = route.icon,
                            contentDescription = route.label,
                            tint = if (selected) GoldBright else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = route.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (selected) GoldBright else TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun KaraokeTopHeader(
    isCompact: Boolean,
    showDemoBanner: Boolean,
    isPlaying: Boolean,
    isFullscreen: Boolean,
    adminName: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowShortcuts: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var clockMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            clockMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xE60E0D19),
        border = BorderStroke(1.dp, DividerSubtle)
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isCompact) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("open_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "เปิดเมนู",
                            tint = GoldPrimary
                        )
                    }
                }

                Column(modifier = if (isCompact) Modifier.weight(1f) else Modifier) {
                    Text(
                        text = "ช่างโจ ช่างโจโจ้โกโกบา",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "KARAOKE PRO — FULL OPTION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PurpleBright,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!isCompact) {
                    Spacer(Modifier.width(12.dp))
                    // Inline quick search bar on wider screens
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF19182A))
                            .border(1.dp, GoldBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "ค้นหาชื่อเพลง ศิลปิน หรือรหัสเพลง...",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                                        maxLines = 1
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextWhite),
                                    cursorBrush = SolidColor(GoldPrimary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(searchQuery) }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("header_search_input")
                                )
                            }
                        }
                    }

                    LiveAudioDot(isPlaying = isPlaying)

                    if (showDemoBanner) {
                        DemoStatusPill()
                    }

                    Text(
                        text = Formatters.formatClock(clockMs),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldBright,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF19182A))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                } else {
                    LiveAudioDot(isPlaying = isPlaying)
                }

                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.testTag("header_fullscreen_button")
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = "เต็มหน้าจอ",
                        tint = TextWhite
                    )
                }

                if (!isCompact) {
                    IconButton(
                        onClick = onShowShortcuts,
                        modifier = Modifier.testTag("header_shortcuts_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = "คีย์ลัดคอมพิวเตอร์ (F11 / Space)",
                            tint = PurpleBright
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("header_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "ตั้งค่าระบบ",
                            tint = TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF1B1930))
                            .border(1.dp, PurpleBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = adminName,
                            style = MaterialTheme.typography.labelMedium.copy(color = TextWhite),
                            maxLines = 1
                        )
                    }
                }
            }
            if (isCompact && showDemoBanner) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x18F59E0B))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "โหมด DEMO • บันทึกข้อมูลในเครื่อง (Local DB)",
                        style = MaterialTheme.typography.labelSmall.copy(color = GoldBright),
                        maxLines = 1
                    )
                    Text(
                        text = Formatters.formatClock(clockMs),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun KaraokeBottomPlayerBar(
    currentSong: SongEntity?,
    isPlaying: Boolean,
    isFadingOut: Boolean,
    cutCountdownSec: Int?,
    positionMs: Long,
    durationMs: Long,
    masterVolume: Float,
    queueCount: Int,
    onOpenPlayer: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onCutNow: () -> Unit,
    onSeek: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showVolumePopover by remember { mutableStateOf(false) }
    val safeDur = durationMs.coerceAtLeast(1000L)
    val progress = (positionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfacePlayerBar,
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Interactive progress seekbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = Formatters.formatDurationMs(positionMs),
                    style = MaterialTheme.typography.labelSmall.copy(color = GoldBright)
                )
                Slider(
                    value = progress,
                    onValueChange = { onSeek((it * safeDur).toLong()) },
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = GoldBright,
                        activeTrackColor = GoldPrimary,
                        inactiveTrackColor = Color(0xFF2B2842)
                    )
                )
                Text(
                    text = Formatters.formatDurationMs(safeDur),
                    style = MaterialTheme.typography.labelSmall
                )
            }

            // Transport & Info row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Song thumbnail & meta (tap to open full Karaoke Player)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenPlayer)
                        .testTag("bottom_player_open_stage"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SongCoverImage(
                        coverVariant = currentSong?.coverVariant ?: 0,
                        contentDescription = currentSong?.title ?: "Karaoke Track",
                        modifier = Modifier.size(46.dp),
                        cornerRadius = 10.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentSong?.title ?: "เลือกเพลงเพื่อเริ่มร้อง",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextWhite,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentSong?.let { "${it.artist} • ${it.code}" } ?: "ช่างโจ ช่างโจโจ้โกโกบา",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Transport buttons (all >= 48dp touch targets)
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("player_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "เพลงก่อนหน้า",
                        tint = TextWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(GoldBright, GoldPrimary))
                        )
                        .clickable(onClick = onPlayPause)
                        .testTag("player_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "หยุดชั่วคราว" else "เล่นเพลง",
                        tint = BgObsidian,
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("player_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "เพลงถัดไป",
                        tint = TextWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // One-tap CUT button (smooth fade cut to next song)
                IconButton(
                    onClick = onCutNow,
                    modifier = Modifier.testTag("player_cut_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (isFadingOut || (cutCountdownSec != null && cutCountdownSec <= 10)) {
                                Badge(
                                    containerColor = Color(0xFFEF4444),
                                    contentColor = TextWhite
                                ) {
                                    Text(if (isFadingOut) "…" else "${cutCountdownSec}s")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCut,
                            contentDescription = "ตัดเพลงเข้าเพลงถัดไป",
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = { showVolumePopover = true },
                        modifier = Modifier.testTag("player_volume_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "ระดับเสียง",
                            tint = GoldPrimary
                        )
                    }
                    DropdownMenu(
                        expanded = showVolumePopover,
                        onDismissRequest = { showVolumePopover = false },
                        modifier = Modifier
                            .background(SurfaceCardElevated)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .width(200.dp)
                    ) {
                        Text(
                            text = "Master Volume: ${(masterVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge.copy(color = GoldBright)
                        )
                        Slider(
                            value = masterVolume,
                            onValueChange = onVolumeChange,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldPrimary,
                                activeTrackColor = PurpleNeon,
                                inactiveTrackColor = Color(0xFF2E2C47)
                            )
                        )
                    }
                }

                IconButton(
                    onClick = onOpenQueue,
                    modifier = Modifier.testTag("player_queue_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (queueCount > 0) {
                                Badge(
                                    containerColor = PurpleNeon,
                                    contentColor = TextWhite
                                ) {
                                    Text("$queueCount")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QueueMusic,
                            contentDescription = "คิวเพลง",
                            tint = PurpleBright
                        )
                    }
                }
            }
        }
    }
}
