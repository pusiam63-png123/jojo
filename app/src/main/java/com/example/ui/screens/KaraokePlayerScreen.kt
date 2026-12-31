package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.rounded.AddToQueue
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.VerticalAlignTop
import com.example.ui.QueueEntry
import com.example.ui.components.DemoStatusPill
import com.example.ui.components.SongCoverImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MixerStateEntity
import com.example.data.SongEntity
import com.example.ui.components.KaraokeCard
import com.example.ui.components.SongCodeChip
import com.example.ui.components.VuMeterBar
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.util.Formatters
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun KaraokePlayerScreen(
    currentSong: SongEntity?,
    upNextSong: SongEntity?,
    queue: List<QueueEntry>,
    allSongs: List<SongEntity>,
    isWide: Boolean,
    isPlaying: Boolean,
    isFadingOut: Boolean,
    cutCountdownSec: Int?,
    autoCutFadeSec: Int,
    positionMs: Long,
    durationMs: Long,
    vuLeft: Float,
    vuRight: Float,
    mixer: MixerStateEntity,
    vocalGuide: Boolean,
    lyricsFontScale: Float,
    isFullscreen: Boolean,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCutInstant: () -> Unit,
    onCutFade: () -> Unit,
    onCutToQueueEntry: (QueueEntry) -> Unit,
    onMoveToTop: (Long) -> Unit,
    onPlaySong: (SongEntity) -> Unit,
    onEnqueueSong: (SongEntity) -> Unit,
    onSeek: (Long) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onToggleVocalGuide: () -> Unit,
    onPitchDelta: (Float) -> Unit,
    onTempoDelta: (Float) -> Unit,
    onToggleFullscreen: () -> Unit,
    onOpenMixer: () -> Unit,
    onVideoSync: (Long, Long, Boolean) -> Unit,
    onVideoCompleted: () -> Unit
) {
    val lyrics = remember(currentSong?.lyrics) {
        Formatters.parseLyrics(currentSong?.lyrics.orEmpty())
    }
    val currentSec = (positionMs / 1000L).toInt()
    val activeLyricIndex = remember(lyrics, currentSec) {
        if (lyrics.isEmpty()) -1
        else lyrics.indexOfLast { it.timeSec <= currentSec }.coerceAtLeast(0)
    }

    val listState = rememberLazyListState()
    LaunchedEffect(activeLyricIndex) {
        if (activeLyricIndex >= 0) {
            listState.animateScrollToItem((activeLyricIndex - 1).coerceAtLeast(0))
        }
    }

    val safeDur = durationMs.coerceAtLeast(1000L)
    val progress = (positionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var videoPlayerRef by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var videoError by remember(currentSong?.sourceUri) { mutableStateOf<String?>(null) }

    val handleSeek: (Long) -> Unit = { targetMs ->
        if (currentSong?.isVideo == true && currentSong.sourceUri != null) {
            try { videoViewRef?.seekTo(targetMs.toInt()) } catch (_: Exception) { }
        }
        onSeek(targetMs)
    }

    // Keep MP4 VideoView volume synced with Mixer Master/Music faders
    LaunchedEffect(videoPlayerRef, mixer.masterVolume, mixer.musicVolume, isFadingOut) {
        val vol = if (isFadingOut) 0.25f else (mixer.masterVolume * mixer.musicVolume).coerceIn(0f, 1f)
        try { videoPlayerRef?.setVolume(vol, vol) } catch (_: Exception) { }
    }

    // Reliable real-time polling for real VideoView playback (fixes stale progress/lyrics on MP4s)
    LaunchedEffect(videoViewRef, currentSong?.sourceUri, isPlaying) {
        val vv = videoViewRef ?: return@LaunchedEffect
        if (currentSong?.isVideo != true || currentSong.sourceUri == null) return@LaunchedEffect
        while (true) {
            try {
                val dur = vv.duration.toLong().coerceAtLeast(0L)
                val pos = vv.currentPosition.toLong().coerceAtLeast(0L)
                if (dur > 0L) onVideoSync(pos, dur, vv.isPlaying)
            } catch (_: Exception) { }
            delay(250L)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(if (isWide && !isFullscreen) 1.75f else 1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Large Stage / Video Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.15f)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, if (isPlaying) GoldPrimary else PurpleBorder, RoundedCornerShape(14.dp))
                    .background(Color(0xFF0A0915))
            ) {
                if (currentSong?.isVideo == true && currentSong.sourceUri != null) {
                    val sourceStr = currentSong.sourceUri
                    androidx.compose.runtime.key(sourceStr) {
                        val uri = remember(sourceStr) { Uri.parse(sourceStr) }
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    videoViewRef = this
                                    videoError = null
                                    setVideoURI(uri)
                                    setOnPreparedListener { mp ->
                                        videoPlayerRef = mp
                                        videoError = null
                                        val vol = (mixer.masterVolume * mixer.musicVolume).coerceIn(0f, 1f)
                                        try { mp.setVolume(vol, vol) } catch (_: Exception) { }
                                        if (isPlaying) start()
                                    }
                                    setOnErrorListener { _, what, extra ->
                                        videoError = "ไม่สามารถเปิดไฟล์วิดีโอนี้ได้ ($what/$extra) — กรุณาตรวจสอบไฟล์หรือ USB"
                                        true
                                    }
                                    setOnCompletionListener {
                                        onVideoCompleted()
                                    }
                                }
                            },
                            update = { view ->
                                videoViewRef = view
                                try {
                                    if (isPlaying && !view.isPlaying && videoError == null) {
                                        view.start()
                                    } else if (!isPlaying && view.isPlaying) {
                                        view.pause()
                                    }
                                } catch (_: Exception) { }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    videoError?.let { errText ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xCC080810))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = errText,
                                color = Color(0xFFF87171),
                                style = MaterialTheme.typography.titleSmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                // Luxury Neon Stage Backdrop + Live Equalizer Visualizer + Lyrics Overlay
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_stage_banner_1798712239461)
                } else null
                AsyncImage(
                    model = R.drawable.img_stage_banner_1798712239461,
                    contentDescription = "Karaoke Stage",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xCC080810), Color(0x99080810), Color(0xE8080810))
                            )
                        )
                )

                // Top Stage Metadata
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        SongCoverImage(
                            coverVariant = currentSong?.coverVariant ?: 0,
                            contentDescription = currentSong?.title ?: "Track",
                            modifier = Modifier.size(48.dp),
                            cornerRadius = 10.dp
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                currentSong?.let { SongCodeChip(code = it.code) }
                                Text(
                                    text = currentSong?.title ?: "เลือกเพลงเพื่อเริ่มร้อง",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = currentSong?.let {
                                    "${it.artist} • ${it.category} • Key ${it.musicalKey} • ${it.bpm} BPM"
                                } ?: "ช่างโจ ช่างโจโจ้โกโกบา KARAOKE PRO",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                maxLines = 1
                            )
                        }
                    }
                    Row {
                        currentSong?.let { s ->
                            IconButton(onClick = { onToggleFavorite(s) }) {
                                Icon(
                                    imageVector = if (s.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "รายการโปรด",
                                    tint = if (s.isFavorite) GoldPrimary else TextWhite
                                )
                            }
                        }
                        IconButton(onClick = onToggleFullscreen) {
                            Icon(
                                imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = "เต็มหน้าจอ",
                                tint = TextWhite
                            )
                        }
                    }
                }

                // Highlighted Karaoke Lyrics View
                if (lyrics.isEmpty()) {
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        Text(
                            text = "♪ ไม่มีเนื้อเพลงสำหรับแทร็กนี้ ♪",
                            style = MaterialTheme.typography.headlineMedium.copy(color = GoldBright)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.62f)
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(lyrics) { idx, line ->
                            val isActive = idx == activeLyricIndex
                            val isPast = idx < activeLyricIndex
                            val textColor by animateColorAsState(
                                targetValue = when {
                                    isActive -> GoldBright
                                    isPast -> PurpleBright.copy(alpha = 0.7f)
                                    else -> TextWhite.copy(alpha = 0.5f)
                                },
                                label = "lyric_color"
                            )
                            Text(
                                text = line.text,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = textColor,
                                    fontSize = ((if (isActive) 26f else 18f) * lyricsFontScale).sp,
                                    lineHeight = ((if (isActive) 34f else 26f) * lyricsFontScale).sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isActive) Color(0x408B5CF6) else Color.Transparent)
                                    .border(
                                        width = if (isActive) 1.dp else 0.dp,
                                        color = if (isActive) GoldBorder else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { handleSeek(line.timeSec * 1000L) }
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Bottom Visualizer Waveform Bars
                StageVisualizerBar(
                    isPlaying = isPlaying,
                    level = (vuLeft + vuRight) / 2f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }

        // Player Controls Console
        KaraokeCard(usePurpleBorder = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = Formatters.formatDurationMs(positionMs),
                        style = MaterialTheme.typography.labelSmall.copy(color = GoldBright)
                    )
                    Slider(
                        value = progress,
                        onValueChange = { handleSeek((it * safeDur).toLong()) },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = GoldBright,
                            activeTrackColor = GoldPrimary,
                            inactiveTrackColor = Color(0xFF282540)
                        )
                    )
                    Text(
                        text = Formatters.formatDurationMs(safeDur),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Key Shift control
                    QuickStepChip(
                        label = "KEY",
                        value = "${if (mixer.pitchSemitones >= 0) "+" else ""}${mixer.pitchSemitones.toInt()}",
                        onMinus = { onPitchDelta(-1f) },
                        onPlus = { onPitchDelta(+1f) }
                    )

                    // Main Transport
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onPrevious) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "ก่อนหน้า", tint = TextWhite, modifier = Modifier.size(30.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(GoldBright, GoldPrimary)))
                                .clickable(onClick = onTogglePlayPause)
                                .testTag("stage_play_pause_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "หยุด" else "เล่น",
                                tint = BgObsidian,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        IconButton(onClick = onNext) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "ถัดไป", tint = TextWhite, modifier = Modifier.size(30.dp))
                        }
                    }

                    // Tempo control
                    QuickStepChip(
                        label = "TEMPO",
                        value = String.format("%.2fx", mixer.tempoRate),
                        onMinus = { onTempoDelta(-0.05f) },
                        onPlus = { onTempoDelta(+0.05f) }
                    )
                }

                // Up Next / Auto-Cut Countdown & Quick Cut Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF141226))
                        .border(
                            1.dp,
                            if (isFadingOut || (cutCountdownSec != null && cutCountdownSec <= 5)) Color(0xAAEF4444) else GoldBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val badgeText = when {
                            isFadingOut -> "กำลังเฟดตัดเพลงเข้าคิวถัดไป..."
                            cutCountdownSec != null -> "ตัดอัตโนมัติในอีก ${cutCountdownSec} วินาที"
                            else -> "เพลงถัดไปในคิว"
                        }
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isFadingOut || cutCountdownSec != null) Color(0xFFF87171) else PurpleBright,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = upNextSong?.let { "${it.code} • ${it.title} (${it.artist})" }
                                ?: "เล่นต่อเนื่องตามลำดับคลังเพลง",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextWhite),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x338B5CF6))
                                .border(1.dp, PurpleBorder, RoundedCornerShape(10.dp))
                                .clickable(onClick = onCutFade)
                                .padding(horizontal = 10.dp)
                                .testTag("stage_fade_cut_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = PurpleBright, modifier = Modifier.size(16.dp))
                                Text("Fade ${autoCutFadeSec}s", style = MaterialTheme.typography.labelLarge.copy(color = TextWhite))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x33EF4444))
                                .border(1.dp, Color(0x88EF4444), RoundedCornerShape(10.dp))
                                .clickable(onClick = onCutInstant)
                                .padding(horizontal = 12.dp)
                                .testTag("stage_instant_cut_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                                Text("ตัดเพลง", style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFFFCA5A5)))
                            }
                        }
                    }
                }

                // Bottom utility strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (vocalGuide) Color(0x338B5CF6) else SurfaceCard)
                                .border(1.dp, if (vocalGuide) PurpleNeon else GoldBorder, RoundedCornerShape(10.dp))
                                .clickable(onClick = onToggleVocalGuide)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (vocalGuide) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                                    contentDescription = "Vocal Guide",
                                    tint = if (vocalGuide) PurpleBright else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (vocalGuide) "Guide ON" else "Guide OFF",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x28D8AC55))
                                .border(1.dp, GoldBorder, RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenMixer)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Equalizer,
                                    contentDescription = "Mixer",
                                    tint = GoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("Mixer (${mixer.presetName})", style = MaterialTheme.typography.labelLarge.copy(color = GoldBright))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.width(180.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VuMeterBar(level = vuLeft, label = "L", segments = 8, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        } // End left stage Column

        // Tablet Supporting Pane: Live Queue & Quick Pick right next to the stage!
        if (isWide && !isFullscreen) {
            KaraokeCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                usePurpleBorder = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                            Text(
                                text = "คิวสด (${queue.size})",
                                style = MaterialTheme.typography.titleMedium.copy(color = GoldBright, fontWeight = FontWeight.Bold)
                            )
                        }
                        DemoStatusPill()
                    }

                    if (queue.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("ยังไม่มีคิว — กดเลือกเพลงด้านล่าง", style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(queue, key = { _, e -> e.queueItem.id }) { idx, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (idx == 0) Color(0x338B5CF6) else Color(0xFF1A182D))
                                        .border(
                                            1.dp,
                                            if (idx == 0) GoldBorder else Color.Transparent,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (idx == 0) GoldBright else PurpleBright,
                                            fontFamily = JetBrainsMonoFamily
                                        ),
                                        modifier = Modifier.width(28.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.song.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = TextWhite,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${entry.queueItem.requestedBy} • ${entry.song.code}",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                    if (idx > 0) {
                                        IconButton(onClick = { onMoveToTop(entry.queueItem.id) }) {
                                            Icon(Icons.Rounded.VerticalAlignTop, contentDescription = "ดันขึ้น #1", tint = GoldBright, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    IconButton(onClick = { onCutToQueueEntry(entry) }) {
                                        Icon(Icons.Rounded.ContentCut, contentDescription = "ตัดเล่นเลย", tint = Color(0xFFF87171), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "เพลงแนะนำกดเล่น / เข้าคิวด่วน",
                        style = MaterialTheme.typography.labelLarge.copy(color = PurpleBright)
                    )
                    LazyColumn(
                        modifier = Modifier.weight(0.75f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(allSongs.take(8), key = { _, s -> "quick_${s.id}" }) { _, s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF171528))
                                    .clickable { onPlaySong(s) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SongCoverImage(
                                    coverVariant = s.coverVariant,
                                    contentDescription = s.title,
                                    modifier = Modifier.size(34.dp),
                                    cornerRadius = 6.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.title, style = MaterialTheme.typography.bodySmall.copy(color = TextWhite, fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${s.code} • ${s.artist}", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                                IconButton(onClick = { onEnqueueSong(s) }) {
                                    Icon(Icons.Rounded.AddToQueue, contentDescription = "เข้าคิว", tint = GoldBright, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStepChip(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A182B))
            .border(1.dp, GoldBorder, RoundedCornerShape(12.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMinus) {
            Icon(Icons.Rounded.Remove, contentDescription = "ลด $label", tint = TextWhite, modifier = Modifier.size(18.dp))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 9.sp))
            Text(
                value,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = GoldBright,
                    fontFamily = JetBrainsMonoFamily
                )
            )
        }
        IconButton(onClick = onPlus) {
            Icon(Icons.Rounded.Add, contentDescription = "เพิ่ม $label", tint = TextWhite, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun StageVisualizerBar(
    isPlaying: Boolean,
    level: Float,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "stage_viz")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "viz_phase"
    )
    Canvas(modifier = modifier) {
        val barCount = 32
        val gap = 4.dp.toPx()
        val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
        for (i in 0 until barCount) {
            val wave = if (isPlaying) {
                (0.25f + 0.75f * abs(sin(phase + i * 0.42f)) * level.coerceAtLeast(0.35f))
            } else {
                0.12f
            }
            val barH = (size.height * wave).coerceAtLeast(4f)
            val x = i * (barW + gap)
            val y = size.height - barH
            val brush = Brush.verticalGradient(
                if (i % 2 == 0) listOf(GoldBright, GoldPrimary) else listOf(PurpleBright, PurpleNeon)
            )
            drawRoundRect(
                brush = brush,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }
    }
}
