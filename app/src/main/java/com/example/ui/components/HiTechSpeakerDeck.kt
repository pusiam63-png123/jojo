package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.MicExternalOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SongEntity
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDim
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import kotlin.math.abs
import kotlin.math.sin

/**
 * Futuristic Horizontal Dual-Woofer Speaker Array & Hi-Tech Console Deck.
 * Features beat-reactive left/right woofer cones driven by real-time vuLeft/vuRight audio levels,
 * carbon-obsidian acoustic mesh faceplate, neon center OLED spectrum display, and quick controls.
 */
@Composable
fun HiTechHorizontalSpeakerDeck(
    currentSong: SongEntity?,
    presetName: String,
    isPlaying: Boolean,
    isFadingOut: Boolean,
    cutCountdownSec: Int?,
    vuLeft: Float,
    vuRight: Float,
    isWide: Boolean,
    onPlayPause: () -> Unit,
    onOpenPlayer: () -> Unit,
    onCutNow: () -> Unit,
    onOpenMixer: () -> Unit,
    onOpenQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    val smoothL by animateFloatAsState(
        targetValue = if (isPlaying) vuLeft.coerceIn(0.08f, 1f) else 0.04f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "woofer_l"
    )
    val smoothR by animateFloatAsState(
        targetValue = if (isPlaying) vuRight.coerceIn(0.08f, 1f) else 0.04f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "woofer_r"
    )

    val infinite = rememberInfiniteTransition(label = "deck_anim")
    val pulsePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "deck_phase"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF171528), Color(0xFF0B0A14), Color(0xFF121022))
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    listOf(GoldPrimary, PurpleNeon, GoldBright, PurpleBright, GoldPrimary)
                ),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        // Subtle acoustic mesh & horizontal metallic deck rails behind content
        Canvas(modifier = Modifier.matchParentSize()) {
            val dotSpacing = 14.dp.toPx()
            val dotColor = Color(0x16D8AC55)
            var y = dotSpacing
            while (y < size.height - 6.dp.toPx()) {
                var x = dotSpacing
                while (x < size.width - 6.dp.toPx()) {
                    drawCircle(color = dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
                    x += dotSpacing
                }
                y += dotSpacing
            }

            // Top and bottom hi-tech LED accent light strips
            val stripBrush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    GoldPrimary.copy(alpha = 0.7f),
                    PurpleNeon.copy(alpha = 0.85f),
                    GoldBright.copy(alpha = 0.7f),
                    Color.Transparent
                )
            )
            drawRoundRect(
                brush = stripBrush,
                topLeft = Offset(24.dp.toPx(), 6.dp.toPx()),
                size = Size(size.width - 48.dp.toPx(), 2.5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawRoundRect(
                brush = stripBrush,
                topLeft = Offset(24.dp.toPx(), size.height - 8.5.dp.toPx()),
                size = Size(size.width - 48.dp.toPx(), 2.5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isWide) {
                // Classic Ultra-Modern Wide Horizontal Speaker Array: [WOOFER L] [OLED CENTER] [WOOFER R]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    HiTechWooferUnit(
                        level = smoothL,
                        phase = pulsePhase,
                        channelLabel = "CH-L • SUB",
                        accentPrimary = GoldPrimary,
                        accentSecondary = PurpleNeon,
                        modifier = Modifier.size(176.dp)
                    )

                    CenterOledDeck(
                        currentSong = currentSong,
                        presetName = presetName,
                        isPlaying = isPlaying,
                        isFadingOut = isFadingOut,
                        cutCountdownSec = cutCountdownSec,
                        avgLevel = (smoothL + smoothR) / 2f,
                        phase = pulsePhase,
                        modifier = Modifier.weight(1f)
                    )

                    HiTechWooferUnit(
                        level = smoothR,
                        phase = pulsePhase + 1.1f,
                        channelLabel = "CH-R • SUB",
                        accentPrimary = PurpleBright,
                        accentSecondary = GoldPrimary,
                        modifier = Modifier.size(176.dp)
                    )
                }
            } else {
                // Compact Phone Horizontal Speaker Front: Twin woofers side-by-side over sleek OLED deck
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HiTechWooferUnit(
                        level = smoothL,
                        phase = pulsePhase,
                        channelLabel = "CH-L",
                        accentPrimary = GoldPrimary,
                        accentSecondary = PurpleNeon,
                        modifier = Modifier.size(106.dp)
                    )
                    // Vertical mini hi-tech LED equalizer pillar between woofers
                    CenterMiniSpectrumPillar(
                        isPlaying = isPlaying,
                        level = (smoothL + smoothR) / 2f,
                        phase = pulsePhase,
                        modifier = Modifier
                            .width(64.dp)
                            .height(92.dp)
                    )
                    HiTechWooferUnit(
                        level = smoothR,
                        phase = pulsePhase + 1.1f,
                        channelLabel = "CH-R",
                        accentPrimary = PurpleBright,
                        accentSecondary = GoldPrimary,
                        modifier = Modifier.size(106.dp)
                    )
                }
                CenterOledDeck(
                    currentSong = currentSong,
                    presetName = presetName,
                    isPlaying = isPlaying,
                    isFadingOut = isFadingOut,
                    cutCountdownSec = cutCountdownSec,
                    avgLevel = (smoothL + smoothR) / 2f,
                    phase = pulsePhase,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Sleek Horizontal Deck Control Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xCC0D0C18))
                    .border(1.dp, GoldBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(GoldBright, GoldPrimary)))
                        .clickable(onClick = onPlayPause)
                        .testTag("speaker_deck_play_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "หยุด" else "เล่น",
                        tint = BgObsidian,
                        modifier = Modifier.size(26.dp)
                    )
                }

                DeckPillButton(
                    text = if (isWide) "เปิดเวทีคาราโอเกะ" else "เวทีร้อง",
                    icon = Icons.Rounded.MicExternalOn,
                    accent = GoldBright,
                    bgColor = Color(0x28D8AC55),
                    borderColor = GoldBorder,
                    onClick = onOpenPlayer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_open_player_btn")
                )

                DeckPillButton(
                    text = if (isFadingOut) "กำลังตัด..." else "ตัดเพลง",
                    icon = Icons.Rounded.ContentCut,
                    accent = Color(0xFFFCA5A5),
                    bgColor = Color(0x2EEF4444),
                    borderColor = Color(0x77EF4444),
                    onClick = onCutNow,
                    modifier = Modifier
                        .weight(0.85f)
                        .testTag("speaker_deck_cut_btn")
                )

                DeckPillButton(
                    text = "Mixer",
                    icon = Icons.Rounded.Equalizer,
                    accent = PurpleBright,
                    bgColor = Color(0x2B8B5CF6),
                    borderColor = PurpleBorder,
                    onClick = onOpenMixer,
                    modifier = Modifier.weight(0.75f)
                )

                DeckPillButton(
                    text = "QR",
                    icon = Icons.Rounded.QrCode2,
                    accent = StatusOnline,
                    bgColor = Color(0x2222C55E),
                    borderColor = Color(0x5522C55E),
                    onClick = onOpenQr,
                    modifier = Modifier.weight(0.62f)
                )
            }
        }
    }
}

@Composable
private fun HiTechWooferUnit(
    level: Float,
    phase: Float,
    channelLabel: String,
    accentPrimary: Color,
    accentSecondary: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = (minOf(size.width, size.height) / 2f) * 0.94f
                val pulse = level * 0.08f * (0.7f + 0.3f * abs(sin(phase * 2f)))

                // Outer glowing ambient halo
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            accentPrimary.copy(alpha = (0.28f + level * 0.32f).coerceAtMost(0.6f)),
                            accentSecondary.copy(alpha = level * 0.18f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR * (1.02f + pulse * 0.6f)
                    ),
                    radius = maxR * 1.02f,
                    center = center
                )

                // Outer machined aluminum bezel
                drawCircle(
                    color = Color(0xFF1F1D32),
                    radius = maxR * 0.92f,
                    center = center
                )
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(accentPrimary, accentSecondary, GoldDim, accentPrimary)
                    ),
                    radius = maxR * 0.92f,
                    center = center,
                    style = Stroke(width = 3.2.dp.toPx())
                )

                // 4 precision mounting bolts around the speaker ring
                val boltR = maxR * 0.85f
                listOf(45f, 135f, 225f, 315f).forEach { deg ->
                    val rad = Math.toRadians(deg.toDouble())
                    val bx = center.x + (kotlin.math.cos(rad) * boltR).toFloat()
                    val by = center.y + (sin(rad) * boltR).toFloat()
                    drawCircle(color = GoldBright.copy(alpha = 0.8f), radius = 2.6.dp.toPx(), center = Offset(bx, by))
                }

                // Rubber surround ring
                drawCircle(
                    color = Color(0xFF0A0912),
                    radius = maxR * 0.78f,
                    center = center
                )

                // Moving speaker cone (expands dynamically with bass energy)
                val coneR = maxR * (0.64f + pulse)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF2D2A45), Color(0xFF151424), Color(0xFF090810)),
                        center = center,
                        radius = coneR
                    ),
                    radius = coneR,
                    center = center
                )

                // Precision concentric rib rings
                drawCircle(
                    color = accentPrimary.copy(alpha = 0.45f + level * 0.4f),
                    radius = coneR * 0.88f,
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawCircle(
                    color = accentSecondary.copy(alpha = 0.35f + level * 0.45f),
                    radius = coneR * 0.62f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )

                // Center glowing hi-tech dust cap / tweeter dome
                val capR = maxR * (0.25f + pulse * 0.55f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFFF0C2).copy(alpha = 0.85f),
                            accentPrimary,
                            Color(0xFF181529)
                        ),
                        center = Offset(center.x - capR * 0.2f, center.y - capR * 0.2f),
                        radius = capR * 1.1f
                    ),
                    radius = capR,
                    center = center
                )
                drawCircle(
                    color = accentSecondary.copy(alpha = 0.8f),
                    radius = capR * 0.52f,
                    center = center,
                    style = Stroke(width = 1.3.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = channelLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                color = accentPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        )
    }
}

@Composable
private fun CenterMiniSpectrumPillar(
    isPlaying: Boolean,
    level: Float,
    phase: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC090812))
            .border(1.dp, PurpleBorder, RoundedCornerShape(10.dp))
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cols = 6
            val gap = 3.dp.toPx()
            val barW = ((size.width - gap * (cols - 1)) / cols).coerceAtLeast(2f)
            for (i in 0 until cols) {
                val wave = if (isPlaying) {
                    (0.25f + 0.75f * abs(sin(phase * 1.8f + i * 0.9f)) * level.coerceAtLeast(0.4f))
                } else 0.14f
                val h = size.height * wave
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        if (i % 2 == 0) listOf(GoldBright, GoldPrimary) else listOf(PurpleBright, PurpleNeon)
                    ),
                    topLeft = Offset(i * (barW + gap), size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun CenterOledDeck(
    currentSong: SongEntity?,
    presetName: String,
    isPlaying: Boolean,
    isFadingOut: Boolean,
    cutCountdownSec: Int?,
    avgLevel: Float,
    phase: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A0913), Color(0xFF141126)))
            )
            .border(1.dp, GoldBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DemoStatusPill()
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x338B5CF6))
                    .border(1.dp, PurpleBorder, RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "DSP: $presetName",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PurpleBright,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Text(
            text = "ช่างโจ ช่างโจโจ้โกโกบา",
            style = MaterialTheme.typography.headlineMedium.copy(
                color = GoldBright,
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "KARAOKE PRO — FULL OPTION",
            style = MaterialTheme.typography.labelLarge.copy(
                color = PurpleBright,
                fontFamily = JetBrainsMonoFamily,
                letterSpacing = 1.4.sp
            ),
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        // Wide OLED Spectrum Analyzer Bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
        ) {
            val bars = 24
            val gap = 3.dp.toPx()
            val barW = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(2f)
            for (i in 0 until bars) {
                val distFromCenter = abs(i - bars / 2f) / (bars / 2f)
                val wave = if (isPlaying) {
                    val env = 1f - distFromCenter * 0.45f
                    (0.18f + 0.82f * abs(sin(phase * 1.9f + i * 0.48f)) * avgLevel.coerceAtLeast(0.35f) * env)
                } else {
                    0.10f + 0.05f * (1f - distFromCenter)
                }
                val h = (size.height * wave).coerceAtLeast(3.dp.toPx())
                val x = i * (barW + gap)
                val y = (size.height - h) / 2f // mirrored center hi-tech soundwave!
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        if (i % 3 == 0) listOf(GoldBright, GoldPrimary) else listOf(PurpleBright, PurpleNeon)
                    ),
                    topLeft = Offset(x, y),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }
        }

        val statusLine = when {
            isFadingOut -> "กำลังเฟดตัดเพลงเข้าคิวถัดไป..."
            cutCountdownSec != null -> "ตัดเพลงอัตโนมัติในอีก ${cutCountdownSec} วิ • ${currentSong?.title.orEmpty()}"
            currentSong != null -> "${currentSong.code} • ${currentSong.title} — ${currentSong.artist}"
            else -> "ระบบลำโพงคู่ไฮเทคพร้อมขับขาน"
        }
        Text(
            text = statusLine,
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (isFadingOut || cutCountdownSec != null) Color(0xFFFCA5A5) else TextSecondary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeckPillButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    bgColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = text, tint = accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(color = TextWhite, fontSize = 12.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
