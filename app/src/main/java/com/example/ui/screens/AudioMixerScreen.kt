package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.MixerPresets
import com.example.data.MixerStateEntity
import com.example.ui.components.KaraokeCard
import com.example.ui.components.SectionHeader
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

@Composable
fun AudioMixerScreen(
    mixer: MixerStateEntity,
    vuLeft: Float,
    vuRight: Float,
    micLevel: Float,
    micActive: Boolean,
    isWide: Boolean,
    onUpdateMixer: ((MixerStateEntity) -> MixerStateEntity) -> Unit,
    onApplyPreset: (String) -> Unit,
    onToggleMicMonitoring: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleMicMonitoring(true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Professional Audio Mixer",
                subtitle = "ควบคุมเสียงแบบเรียลไทม์ เชื่อมต่อ Android Audio Engine / DSP",
                trailing = {
                    TextButton(
                        onClick = { onUpdateMixer { MixerStateEntity() } },
                        modifier = Modifier.testTag("mixer_reset_btn")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("รีเซ็ต", color = GoldBright)
                    }
                }
            )
        }

        // 7 Presets Strip: JAZZ / POP / ROCK / COUNTRY / MORLAM / LIVE / CONCERT
        item {
            KaraokeCard(usePurpleBorder = true) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = PurpleBright, modifier = Modifier.size(18.dp))
                        Text("Preset เสียงสำเร็จรูป", style = MaterialTheme.typography.titleMedium)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MixerPresets.ALL_NAMES) { preset ->
                            val selected = mixer.presetName.equals(preset, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) Brush.linearGradient(listOf(GoldBright, GoldPrimary))
                                        else Brush.linearGradient(listOf(SurfaceCardElevated, SurfaceCardElevated))
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) GoldPrimary else PurpleBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onApplyPreset(preset) }
                                    .padding(horizontal = 18.dp)
                                    .testTag("preset_$preset"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) BgObsidian else TextWhite,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Output VU + Real Mic Monitor
        item {
            KaraokeCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("มิเตอร์สัญญาณเสียงสด (Real-Time VU)", style = MaterialTheme.typography.titleMedium)
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (micActive) Color(0x3322C55E) else Color(0x338B5CF6))
                                .border(1.dp, if (micActive) StatusOnline else PurpleBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (micActive) {
                                        onToggleMicMonitoring(false)
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) onToggleMicMonitoring(true)
                                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                                .padding(horizontal = 14.dp)
                                .testTag("mixer_mic_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (micActive) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                    contentDescription = "Mic Monitor",
                                    tint = if (micActive) StatusOnline else PurpleBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (micActive) "Mic สด: เปิด" else "เปิดวัดเสียงไมค์สด",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    VuMeterBar(level = vuLeft, label = "OUT L")
                    VuMeterBar(level = vuRight, label = "OUT R")
                    VuMeterBar(level = micLevel * mixer.mic1Volume, label = "MIC 1")
                    VuMeterBar(level = micLevel * mixer.mic2Volume * 0.85f, label = "MIC 2")
                }
            }
        }

        // Channel Faders (Master / Music / Mic 1 / Mic 2)
        item {
            KaraokeCard(usePurpleBorder = true) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Volume Faders (Master / Music / Mic)", style = MaterialTheme.typography.titleMedium.copy(color = GoldBright))
                    MixerFaderRow("Master", mixer.masterVolume, "${(mixer.masterVolume * 100).toInt()}%", GoldPrimary) { v ->
                        onUpdateMixer { it.copy(masterVolume = v) }
                    }
                    MixerFaderRow("Music", mixer.musicVolume, "${(mixer.musicVolume * 100).toInt()}%", GoldBright) { v ->
                        onUpdateMixer { it.copy(musicVolume = v) }
                    }
                    MixerFaderRow("Microphone 1", mixer.mic1Volume, "${(mixer.mic1Volume * 100).toInt()}%", PurpleBright) { v ->
                        onUpdateMixer { it.copy(mic1Volume = v) }
                    }
                    MixerFaderRow("Microphone 2", mixer.mic2Volume, "${(mixer.mic2Volume * 100).toInt()}%", PurpleNeon) { v ->
                        onUpdateMixer { it.copy(mic2Volume = v) }
                    }
                }
            }
        }

        // Equalizer (Bass / Mid / Treble) & FX (Echo / Reverb / Delay)
        item {
            if (isWide) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    EqualizerBlock(mixer = mixer, onUpdateMixer = onUpdateMixer, modifier = Modifier.weight(1f))
                    EffectsBlock(mixer = mixer, onUpdateMixer = onUpdateMixer, modifier = Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EqualizerBlock(mixer = mixer, onUpdateMixer = onUpdateMixer, modifier = Modifier.fillMaxWidth())
                    EffectsBlock(mixer = mixer, onUpdateMixer = onUpdateMixer, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Pitch / Tempo / Balance
        item {
            KaraokeCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Key / Tempo / Stereo Balance", style = MaterialTheme.typography.titleMedium.copy(color = GoldBright))
                    MixerFaderRow(
                        label = "Pitch (Key Shift)",
                        value = (mixer.pitchSemitones + 6f) / 12f,
                        valueText = "${if (mixer.pitchSemitones >= 0) "+" else ""}${mixer.pitchSemitones.toInt()} st",
                        accent = GoldPrimary
                    ) { v ->
                        val st = kotlin.math.round(v * 12f - 6f)
                        onUpdateMixer { it.copy(pitchSemitones = st) }
                    }
                    MixerFaderRow(
                        label = "Tempo (ความเร็ว)",
                        value = (mixer.tempoRate - 0.75f) / 0.60f,
                        valueText = String.format("%.2fx", mixer.tempoRate),
                        accent = PurpleBright
                    ) { v ->
                        val rate = 0.75f + v * 0.60f
                        onUpdateMixer { it.copy(tempoRate = rate) }
                    }
                    MixerFaderRow(
                        label = "Balance (L / R)",
                        value = (mixer.balance + 1f) / 2f,
                        valueText = when {
                            mixer.balance < -0.1f -> "L ${(-mixer.balance * 100).toInt()}"
                            mixer.balance > 0.1f -> "R ${(mixer.balance * 100).toInt()}"
                            else -> "CENTER"
                        },
                        accent = StatusOnline
                    ) { v ->
                        val bal = (v * 2f - 1f).coerceIn(-1f, 1f)
                        onUpdateMixer { it.copy(balance = bal) }
                    }
                }
            }
        }
    }
}

@Composable
private fun EqualizerBlock(
    mixer: MixerStateEntity,
    onUpdateMixer: ((MixerStateEntity) -> MixerStateEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    KaraokeCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Text("3-Band Equalizer", style = MaterialTheme.typography.titleMedium)
            }
            MixerFaderRow("Bass (Low)", mixer.bass, formatDb(mixer.bass), GoldPrimary) { v ->
                onUpdateMixer { it.copy(bass = v, presetName = "CUSTOM") }
            }
            MixerFaderRow("Mid (Vocal)", mixer.mid, formatDb(mixer.mid), PurpleBright) { v ->
                onUpdateMixer { it.copy(mid = v, presetName = "CUSTOM") }
            }
            MixerFaderRow("Treble (High)", mixer.treble, formatDb(mixer.treble), GoldBright) { v ->
                onUpdateMixer { it.copy(treble = v, presetName = "CUSTOM") }
            }
        }
    }
}

@Composable
private fun EffectsBlock(
    mixer: MixerStateEntity,
    onUpdateMixer: ((MixerStateEntity) -> MixerStateEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    KaraokeCard(modifier = modifier, usePurpleBorder = true) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("DSP Vocal & Space FX", style = MaterialTheme.typography.titleMedium.copy(color = PurpleBright))
            MixerFaderRow("Echo", mixer.echo, "${(mixer.echo * 100).toInt()}%", PurpleBright) { v ->
                onUpdateMixer { it.copy(echo = v, presetName = "CUSTOM") }
            }
            MixerFaderRow("Reverb", mixer.reverb, "${(mixer.reverb * 100).toInt()}%", PurpleNeon) { v ->
                onUpdateMixer { it.copy(reverb = v, presetName = "CUSTOM") }
            }
            MixerFaderRow("Delay", mixer.delay, "${(120 + (mixer.delay * 420)).toInt()} ms", GoldPrimary) { v ->
                onUpdateMixer { it.copy(delay = v, presetName = "CUSTOM") }
            }
        }
    }
}

@Composable
private fun MixerFaderRow(
    label: String,
    value: Float,
    valueText: String,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color(0xFF28263F)
            )
        )
    }
}

private fun formatDb(norm: Float): String {
    val db = ((norm - 0.5f) * 24f).toInt()
    return if (db >= 0) "+${db} dB" else "${db} dB"
}
