package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MicExternalOn
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ConnectedDeviceEntity
import com.example.data.HistoryItemEntity
import com.example.data.MixerStateEntity
import com.example.data.SongEntity
import com.example.ui.KaraokeRoute
import com.example.ui.components.DemoStatusPill
import com.example.ui.components.HiTechHorizontalSpeakerDeck
import com.example.ui.components.KaraokeCard
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongCoverImage
import com.example.ui.components.SongGridCard
import com.example.ui.components.SongListRow
import com.example.ui.components.VuMeterBar
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.util.Formatters

@Composable
fun DashboardScreen(
    songs: List<SongEntity>,
    queueCount: Int,
    currentSong: SongEntity?,
    devices: List<ConnectedDeviceEntity>,
    history: List<HistoryItemEntity>,
    mixer: MixerStateEntity,
    isPlaying: Boolean,
    isFadingOut: Boolean,
    cutCountdownSec: Int?,
    vuLeft: Float,
    vuRight: Float,
    isWide: Boolean,
    onPlaySong: (SongEntity) -> Unit,
    onEnqueueSong: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onTogglePlayPause: () -> Unit,
    onCutNow: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onNavigate: (KaraokeRoute) -> Unit
) {
    val popularSongs = songs.sortedByDescending { it.playCount }.take(6)
    val recentSongs = songs.sortedByDescending { it.addedAt }.take(5)
    val categoryTotals = songs.groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.playCount }.coerceAtLeast(1) }
        .entries.sortedByDescending { it.value }.take(6)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Futuristic Horizontal Dual-Woofer Speaker Array & Hi-Tech Console Front
        item {
            HiTechHorizontalSpeakerDeck(
                currentSong = currentSong,
                presetName = mixer.presetName,
                isPlaying = isPlaying,
                isFadingOut = isFadingOut,
                cutCountdownSec = cutCountdownSec,
                vuLeft = vuLeft,
                vuRight = vuRight,
                isWide = isWide,
                onPlayPause = onTogglePlayPause,
                onOpenPlayer = { onNavigate(KaraokeRoute.PLAYER) },
                onCutNow = onCutNow,
                onOpenMixer = { onNavigate(KaraokeRoute.MIXER) },
                onOpenQr = { onNavigate(KaraokeRoute.QR_CONNECT) }
            )
        }

        // Quick Shortcut to MugOke & Online Free Karaoke Hub
        item {
            KaraokeCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(KaraokeRoute.MUGOKE) }
                    .testTag("dashboard_mugoke_shortcut"),
                usePurpleBorder = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0x28D8AC55), Color(0x308B5CF6)))
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OndemandVideo,
                        contentDescription = "MugOke คาราโอเกะออนไลน์",
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MugOke คาราโอเกะออนไลน์ & เว็บเพลงฟรี",
                            style = MaterialTheme.typography.titleSmall.copy(color = GoldBright, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "แตะเพื่อเปิดร้อง mugoke.com/karaoke ในแอปทันที",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "เปิดเลย",
                        style = MaterialTheme.typography.labelLarge.copy(color = BgObsidian, fontWeight = FontWeight.Bold),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(GoldBright)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 4 KPI Metric Cards
        item {
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "เพลงทั้งหมด",
                        value = "${songs.size}",
                        sub = "พร้อมเล่น & นำเข้าได้",
                        icon = Icons.Rounded.LibraryMusic,
                        accent = GoldPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(KaraokeRoute.LIBRARY) }
                    )
                    StatCard(
                        title = "เพลงในคิว",
                        value = "$queueCount",
                        sub = "จัดเรียงลำดับได้",
                        icon = Icons.Rounded.QueueMusic,
                        accent = PurpleNeon,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(KaraokeRoute.QUEUE) }
                    )
                    StatCard(
                        title = "กำลังเล่น",
                        value = currentSong?.code ?: "-",
                        sub = currentSong?.title ?: "ยังไม่ได้เลือกเพลง",
                        icon = Icons.Rounded.GraphicEq,
                        accent = GoldBright,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(KaraokeRoute.PLAYER) }
                    )
                    StatCard(
                        title = "ผู้เชื่อมต่อ",
                        value = "${devices.size}",
                        sub = "โหมด Demo Local",
                        icon = Icons.Rounded.Devices,
                        accent = StatusOnline,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(KaraokeRoute.QR_CONNECT) }
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "เพลงทั้งหมด",
                            value = "${songs.size}",
                            sub = "ในคลังเครื่อง",
                            icon = Icons.Rounded.LibraryMusic,
                            accent = GoldPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(KaraokeRoute.LIBRARY) }
                        )
                        StatCard(
                            title = "เพลงในคิว",
                            value = "$queueCount",
                            sub = "รอขับขาน",
                            icon = Icons.Rounded.QueueMusic,
                            accent = PurpleNeon,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(KaraokeRoute.QUEUE) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "กำลังเล่น",
                            value = currentSong?.code ?: "-",
                            sub = currentSong?.title ?: "พร้อมใช้งาน",
                            icon = Icons.Rounded.GraphicEq,
                            accent = GoldBright,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(KaraokeRoute.PLAYER) }
                        )
                        StatCard(
                            title = "ผู้เชื่อมต่อ",
                            value = "${devices.size}",
                            sub = "QR Connect",
                            icon = Icons.Rounded.Devices,
                            accent = StatusOnline,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(KaraokeRoute.QR_CONNECT) }
                        )
                    }
                }
            }
        }

        // Playback Control Panel + Audio Status & Genre Chart
        item {
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickConsoleCard(
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        mixer = mixer,
                        vuLeft = vuLeft,
                        vuRight = vuRight,
                        onPrevious = onPrevious,
                        onPlayPause = onTogglePlayPause,
                        onNext = onNext,
                        onOpenMixer = { onNavigate(KaraokeRoute.MIXER) },
                        modifier = Modifier.weight(1f)
                    )
                    CategoryChartCard(
                        categoryTotals = categoryTotals,
                        historyCount = history.size,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickConsoleCard(
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        mixer = mixer,
                        vuLeft = vuLeft,
                        vuRight = vuRight,
                        onPrevious = onPrevious,
                        onPlayPause = onTogglePlayPause,
                        onNext = onNext,
                        onOpenMixer = { onNavigate(KaraokeRoute.MIXER) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    CategoryChartCard(
                        categoryTotals = categoryTotals,
                        historyCount = history.size,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Popular Songs
        item {
            SectionHeader(
                title = "เพลงยอดนิยม",
                subtitle = "เรียงตามจำนวนครั้งที่ร้องสูงสุดในเครื่องนี้",
                trailing = {
                    TextButton(onClick = { onNavigate(KaraokeRoute.LIBRARY) }) {
                        Text("ดูทั้งหมด", color = GoldBright)
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(popularSongs, key = { it.id }) { song ->
                    SongGridCard(
                        song = song,
                        isCurrent = song.id == currentSong?.id,
                        isPlaying = isPlaying,
                        onPlay = { onPlaySong(song) },
                        onEnqueue = { onEnqueueSong(song) },
                        onToggleFavorite = { onToggleFavorite(song) },
                        modifier = Modifier.width(196.dp)
                    )
                }
            }
        }

        // Recent Songs
        item {
            SectionHeader(
                title = "รายการเพลงล่าสุด",
                subtitle = "คลิกเพื่อเล่นทันที หรือเพิ่มเข้าคิวเพลง",
                trailing = {
                    TextButton(onClick = { onNavigate(KaraokeRoute.HISTORY) }) {
                        Text("ประวัติการเล่น", color = PurpleBright)
                    }
                }
            )
        }

        items(recentSongs, key = { "recent_${it.id}" }) { song ->
            SongListRow(
                song = song,
                isCurrent = song.id == currentSong?.id,
                isPlaying = isPlaying,
                onPlay = { onPlaySong(song) },
                onEnqueue = { onEnqueueSong(song) },
                onToggleFavorite = { onToggleFavorite(song) }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    sub: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    KaraokeCard(
        modifier = modifier.clickable(onClick = onClick),
        usePurpleBorder = accent == PurpleNeon
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary),
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = accent,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickConsoleCard(
    currentSong: SongEntity?,
    isPlaying: Boolean,
    mixer: MixerStateEntity,
    vuLeft: Float,
    vuRight: Float,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenMixer: () -> Unit,
    modifier: Modifier = Modifier
) {
    KaraokeCard(modifier = modifier, usePurpleBorder = true) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "แผงควบคุมการเล่น & สถานะเสียง",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                TextButton(onClick = onOpenMixer) {
                    Text("ปรับ Mixer", color = GoldBright)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                SongCoverImage(
                    coverVariant = currentSong?.coverVariant ?: 0,
                    contentDescription = currentSong?.title ?: "Now playing",
                    modifier = Modifier.size(58.dp),
                    cornerRadius = 12.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentSong?.title ?: "พร้อมเล่นเพลง",
                        style = MaterialTheme.typography.titleMedium.copy(color = GoldBright),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentSong?.let { "${it.artist} • Key ${it.musicalKey} • ${it.bpm} BPM" }
                            ?: "กดเล่นเพื่อเริ่มระบบเสียงสังเคราะห์หรือไฟล์จริง",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onPrevious) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "ก่อนหน้า", tint = TextWhite)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GoldPrimary)
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "เล่น/หยุด",
                        tint = BgObsidian
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "ถัดไป", tint = TextWhite)
                }
            }

            // Real-time stereo VU meters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0D0C17))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VuMeterBar(level = vuLeft, label = "CH L")
                VuMeterBar(level = vuRight, label = "CH R")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Master ${(mixer.masterVolume * 100).toInt()}% • Pitch ${if (mixer.pitchSemitones >= 0) "+" else ""}${mixer.pitchSemitones.toInt()}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "Tempo ${String.format("%.2fx", mixer.tempoRate)} • Echo ${(mixer.echo * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(color = PurpleBright)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChartCard(
    categoryTotals: List<Map.Entry<String, Int>>,
    historyCount: Int,
    modifier: Modifier = Modifier
) {
    KaraokeCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "สถิติการร้องแยกหมวดหมู่",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                Text(
                    text = "เล่นแล้ว $historyCount ครั้ง",
                    style = MaterialTheme.typography.labelSmall.copy(color = PurpleBright)
                )
            }

            if (categoryTotals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("ยังไม่มีข้อมูลสถิติ", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                val maxVal = categoryTotals.maxOf { it.value }.coerceAtLeast(1).toFloat()
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val count = categoryTotals.size
                    val slotW = size.width / count
                    val barW = (slotW * 0.56f).coerceAtMost(44.dp.toPx())
                    categoryTotals.forEachIndexed { idx, entry ->
                        val ratio = entry.value / maxVal
                        val barH = (size.height - 12.dp.toPx()) * ratio
                        val left = idx * slotW + (slotW - barW) / 2f
                        val top = size.height - barH
                        val brush = if (idx % 2 == 0) {
                            Brush.verticalGradient(listOf(GoldBright, GoldPrimary))
                        } else {
                            Brush.verticalGradient(listOf(PurpleBright, PurpleNeon))
                        }
                        drawRoundRect(
                            color = Color(0xFF201E33),
                            topLeft = Offset(left, 4.dp.toPx()),
                            size = Size(barW, size.height - 4.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(left, top),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    categoryTotals.forEach { entry ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = entry.key,
                                style = MaterialTheme.typography.labelSmall.copy(color = TextWhite),
                                maxLines = 1
                            )
                            Text(
                                text = "${entry.value}",
                                style = MaterialTheme.typography.labelSmall.copy(color = GoldPrimary)
                            )
                        }
                    }
                }
            }
        }
    }
}
