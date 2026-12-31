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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToQueue
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HistoryItemEntity
import com.example.data.SongEntity
import com.example.ui.QueueEntry
import com.example.ui.components.KaraokeCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongCodeChip
import com.example.ui.components.SongCoverImage
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.StatusError
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.util.Formatters

@Composable
fun QueueScreen(
    queue: List<QueueEntry>,
    autoPlayNext: Boolean,
    autoCutFadeSec: Int,
    autoCutBeforeEndSec: Int,
    onToggleAutoPlay: (Boolean) -> Unit,
    onCutNext: () -> Unit,
    onOpenQrRemote: () -> Unit,
    onPlayEntry: (QueueEntry) -> Unit,
    onMoveToTop: (Long) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemove: (Long) -> Unit,
    onClearQueue: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "คิวเพลง (${queue.size})",
                subtitle = "จัดลำดับคิวเพลงได้ทันที บันทึกอัตโนมัติในฐานข้อมูลเครื่อง",
                trailing = {
                    if (queue.isNotEmpty()) {
                        TextButton(
                            onClick = onClearQueue,
                            modifier = Modifier.testTag("queue_clear_all_btn")
                        ) {
                            Icon(
                                Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = StatusError,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("ล้างคิว", color = StatusError)
                        }
                    }
                }
            )
        }

        item {
            KaraokeCard(usePurpleBorder = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "เชื่อมต่อ & ตัดเพลงอัตโนมัติ (Auto-Cut)",
                                style = MaterialTheme.typography.titleSmall.copy(color = GoldBright)
                            )
                            Text(
                                text = if (autoCutBeforeEndSec > 0)
                                    "ตัดก่อนจบ ${autoCutBeforeEndSec} วิ • Fade Out ${autoCutFadeSec} วิ"
                                else
                                    "เล่นจนจบเพลง • Fade Out ${autoCutFadeSec} วิ",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = autoPlayNext,
                            onCheckedChange = onToggleAutoPlay,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = BgObsidian,
                                checkedTrackColor = GoldPrimary
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x33EF4444))
                                .border(1.dp, Color(0x88EF4444), RoundedCornerShape(10.dp))
                                .clickable(onClick = onCutNext)
                                .testTag("queue_cut_next_btn"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("สั่งตัดเข้าคิว #1", style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFFFCA5A5)))
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x338B5CF6))
                                .border(1.dp, Color(0x888B5CF6), RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenQrRemote)
                                .testTag("queue_open_qr_btn"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = PurpleBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("สแกน QR จัดคิว", style = MaterialTheme.typography.labelLarge.copy(color = TextWhite))
                        }
                    }
                }
            }
        }

        if (queue.isEmpty()) {
            item {
                KaraokeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = PurpleBright.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("ยังไม่มีเพลงในคิว", style = MaterialTheme.typography.titleMedium)
                        Text("กดปุ่ม + เข้าคิวจากคลังเพลงหรือหน้าค้นหา", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            // Table Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceCardElevated)
                        .border(1.dp, GoldBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#", style = MaterialTheme.typography.labelSmall.copy(color = GoldBright), modifier = Modifier.width(32.dp))
                    Text("เพลง / ศิลปิน", style = MaterialTheme.typography.labelMedium.copy(color = GoldBright), modifier = Modifier.weight(1f))
                    Text("จัดเรียง / จัดการ", style = MaterialTheme.typography.labelMedium.copy(color = GoldBright))
                }
            }

            itemsIndexed(queue, key = { _, e -> e.queueItem.id }) { idx, entry ->
                KaraokeCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("queue_row_${idx}"),
                    usePurpleBorder = idx == 0,
                    backgroundColor = if (idx == 0) SurfaceCardElevated else SurfaceCard
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DragIndicator,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (idx == 0) PurpleNeon else Color(0xFF232138)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = TextWhite,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        SongCoverImage(
                            coverVariant = entry.song.coverVariant,
                            contentDescription = entry.song.title,
                            modifier = Modifier.size(44.dp),
                            cornerRadius = 8.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SongCodeChip(code = entry.song.code)
                                Text(
                                    text = entry.song.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (idx == 0) GoldBright else TextWhite,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            Text(
                                text = "${entry.song.artist} • ขอโดย ${entry.queueItem.requestedBy} • ${Formatters.formatDuration(entry.song.durationSec)}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (idx > 0) {
                            IconButton(onClick = { onMoveToTop(entry.queueItem.id) }) {
                                Icon(
                                    Icons.Rounded.VerticalAlignTop,
                                    contentDescription = "ดันขึ้นคิว #1 (VIP)",
                                    tint = GoldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        IconButton(onClick = { onMoveUp(idx) }, enabled = idx > 0) {
                            Icon(
                                Icons.Rounded.ArrowUpward,
                                contentDescription = "เลื่อนขึ้น",
                                tint = if (idx > 0) GoldPrimary else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onMoveDown(idx) }, enabled = idx < queue.lastIndex) {
                            Icon(
                                Icons.Rounded.ArrowDownward,
                                contentDescription = "เลื่อนลง",
                                tint = if (idx < queue.lastIndex) GoldPrimary else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onPlayEntry(entry) }) {
                            Icon(
                                Icons.Rounded.ContentCut,
                                contentDescription = "ตัดเล่นเพลงนี้เลย",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onRemove(entry.queueItem.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "ลบออกจากคิว",
                                tint = StatusError,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    history: List<HistoryItemEntity>,
    songs: List<SongEntity>,
    onReplay: (SongEntity) -> Unit,
    onEnqueue: (SongEntity) -> Unit,
    onClearHistory: () -> Unit
) {
    val songMap = songs.associateBy { it.id }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "ประวัติการเล่น",
                subtitle = "บันทึกการร้องล่าสุด ${history.size} รายการ",
                trailing = {
                    if (history.isNotEmpty()) {
                        TextButton(onClick = onClearHistory) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ล้างประวัติ", color = StatusError)
                        }
                    }
                }
            )
        }

        if (history.isEmpty()) {
            item {
                KaraokeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.History,
                            contentDescription = null,
                            tint = GoldPrimary.copy(alpha = 0.5f),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("ยังไม่มีประวัติการเล่น", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            items(history, key = { it.id }) { item ->
                val matched = songMap[item.songId]
                KaraokeCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = matched != null) { matched?.let(onReplay) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x28D8AC55)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.History,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SongCodeChip(code = item.code)
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            Text(
                                text = "${item.artist} • ${item.singerName} • ${Formatters.formatTimestamp(item.playedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (matched != null) {
                            IconButton(onClick = { onEnqueue(matched) }) {
                                Icon(Icons.Rounded.AddToQueue, contentDescription = "เข้าคิวอีกครั้ง", tint = PurpleBright)
                            }
                            IconButton(onClick = { onReplay(matched) }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "เล่นซ้ำ", tint = GoldPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
