package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToQueue
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettingsEntity
import com.example.data.ConnectedDeviceEntity
import com.example.data.SeedCatalog
import com.example.data.SongEntity
import com.example.ui.QueueEntry
import com.example.ui.components.DemoStatusPill
import com.example.ui.components.KaraokeCard
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongCodeChip
import com.example.ui.components.SongCoverImage
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.util.Formatters
import com.example.util.QrCodeUtil

@Composable
fun QrConnectScreen(
    settings: AppSettingsEntity,
    devices: List<ConnectedDeviceEntity>,
    songs: List<SongEntity>,
    queue: List<QueueEntry>,
    currentSong: SongEntity?,
    isWide: Boolean,
    onRegenerateRoom: () -> Unit,
    onAddDemoGuest: (String) -> Unit,
    onRemoveGuest: (Long) -> Unit,
    onDecodeQrImage: (Uri, (String?) -> Unit) -> Unit,
    onRemoteEnqueue: (SongEntity, String) -> Unit,
    onRemotePriorityTop: (SongEntity, String) -> Unit,
    onRemoteCutNow: (String) -> Unit,
    onMoveToTop: (Long) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveQueue: (Long) -> Unit
) {
    val context = LocalContext.current
    val qrPayload = remember(settings.roomCode, settings.roomName) {
        "changjo-karaoke://join?room=${settings.roomCode}&name=${settings.roomName}"
    }
    val qrBitmap = remember(qrPayload) {
        QrCodeUtil.generateQrBitmap(qrPayload, sizePx = 560)
    }

    var decodedResult by remember { mutableStateOf<String?>(null) }
    var showAddGuestDialog by remember { mutableStateOf(false) }
    var guestNameInput by remember { mutableStateOf("") }
    var activeRemoteMode by remember { mutableStateOf(false) }
    var remoteSingerName by remember { mutableStateOf("โต๊ะ VIP 1") }
    var roomCodeInput by remember { mutableStateOf("") }
    var joinError by remember { mutableStateOf<String?>(null) }

    val qrPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onDecodeQrImage(uri) { text ->
                if (text != null && text.contains(settings.roomCode, ignoreCase = true)) {
                    decodedResult = "ยืนยันรหัสห้อง ${settings.roomCode} สำเร็จ! เปิดโหมดรีโมทแล้ว"
                    activeRemoteMode = true
                } else {
                    decodedResult = text ?: "ไม่พบ QR Code ในรูปภาพที่เลือก"
                }
            }
        }
    }

    if (activeRemoteMode) {
        QrGuestRemoteFullOptionPanel(
            roomCode = settings.roomCode,
            roomName = settings.roomName,
            singerName = remoteSingerName,
            onSingerNameChange = { remoteSingerName = it },
            songs = songs,
            queue = queue,
            currentSong = currentSong,
            allowGuestCut = settings.allowGuestCut,
            onEnqueue = { song -> onRemoteEnqueue(song, remoteSingerName.ifBlank { "แขก QR" }) },
            onPriorityTop = { song -> onRemotePriorityTop(song, "VIP • ${remoteSingerName.ifBlank { "แขก QR" }}") },
            onCutNow = { onRemoteCutNow(remoteSingerName.ifBlank { "แขก QR" }) },
            onMoveToTop = onMoveToTop,
            onMoveUp = onMoveUp,
            onMoveDown = onMoveDown,
            onRemoveQueue = onRemoveQueue,
            onExitRemote = { activeRemoteMode = false }
        )
        return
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
                title = "QR Connect — สแกนเลือกเพลง & จัดคิว Full Option",
                subtitle = "สร้าง QR Code จริงด้วย ZXing • สแกนหรือกรอกรหัสห้องเพื่อเลือกเพลงและจัดอันดับคิว",
                trailing = { DemoStatusPill() }
            )
        }

        // Quick launch banner for Full-Option QR Mobile Remote
        item {
            KaraokeCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activeRemoteMode = true }
                    .testTag("open_qr_remote_mode_btn"),
                usePurpleBorder = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0x338B5CF6), Color(0x33D8AC55)))
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GoldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = BgObsidian, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "เปิดโหมดรีโมทมือถือเลือกเพลง & จัดอันดับคิว",
                                style = MaterialTheme.typography.titleMedium.copy(color = GoldBright, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "ใช้งานง่าย: ค้นหาเพลง • จองคิว • แทรกคิว #1 (VIP) • สั่งตัดเพลง",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextWhite)
                            )
                        }
                    }
                    Text(
                        text = "เปิดใช้งาน",
                        style = MaterialTheme.typography.labelLarge.copy(color = GoldBright)
                    )
                }
            }
        }

        item {
            if (isWide) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    QrDisplayCard(
                        qrBitmap = qrBitmap,
                        roomCode = settings.roomCode,
                        roomName = settings.roomName,
                        onCopy = { copyRoomCode(context, settings.roomCode) },
                        onRegenerate = onRegenerateRoom,
                        onScanImage = {
                            qrPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        JoinByRoomCodeCard(
                            roomCodeInput = roomCodeInput,
                            expectedCode = settings.roomCode,
                            errorText = joinError,
                            onInputChange = {
                                roomCodeInput = it.uppercase()
                                joinError = null
                            },
                            onJoin = {
                                if (roomCodeInput.trim().equals(settings.roomCode, ignoreCase = true) || roomCodeInput.isBlank()) {
                                    activeRemoteMode = true
                                } else {
                                    joinError = "รหัสห้องไม่ตรง (รหัสห้องนี้คือ ${settings.roomCode})"
                                }
                            }
                        )
                        DevicesListCard(
                            devices = devices,
                            decodedResult = decodedResult,
                            onClearDecoded = { decodedResult = null },
                            onAddGuestClick = { showAddGuestDialog = true },
                            onRemoveGuest = onRemoveGuest,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    QrDisplayCard(
                        qrBitmap = qrBitmap,
                        roomCode = settings.roomCode,
                        roomName = settings.roomName,
                        onCopy = { copyRoomCode(context, settings.roomCode) },
                        onRegenerate = onRegenerateRoom,
                        onScanImage = {
                            qrPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    JoinByRoomCodeCard(
                        roomCodeInput = roomCodeInput,
                        expectedCode = settings.roomCode,
                        errorText = joinError,
                        onInputChange = {
                            roomCodeInput = it.uppercase()
                            joinError = null
                        },
                        onJoin = {
                            if (roomCodeInput.trim().equals(settings.roomCode, ignoreCase = true) || roomCodeInput.isBlank()) {
                                activeRemoteMode = true
                            } else {
                                joinError = "รหัสห้องไม่ตรง (รหัสห้องนี้คือ ${settings.roomCode})"
                            }
                        }
                    )
                    DevicesListCard(
                        devices = devices,
                        decodedResult = decodedResult,
                        onClearDecoded = { decodedResult = null },
                        onAddGuestClick = { showAddGuestDialog = true },
                        onRemoveGuest = onRemoveGuest,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showAddGuestDialog) {
        AlertDialog(
            onDismissRequest = { showAddGuestDialog = false },
            containerColor = SurfaceCardElevated,
            title = { Text("เพิ่มอุปกรณ์แขก (โหมด Demo Local)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "จำลองการเชื่อมต่ออุปกรณ์จากแขกในห้องเพื่อทดสอบการแสดงสถานะ (ข้อมูลเก็บใน Local DB)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = guestNameInput,
                        onValueChange = { guestNameInput = it },
                        label = { Text("ชื่อโต๊ะ / อุปกรณ์") },
                        placeholder = { Text("เช่น โต๊ะ VIP 3 - iPhone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddDemoGuest(guestNameInput)
                        guestNameInput = ""
                        showAddGuestDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgObsidian)
                ) {
                    Text("เชื่อมต่อ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGuestDialog = false }) { Text("ยกเลิก") }
            }
        )
    }
}

@Composable
private fun JoinByRoomCodeCard(
    roomCodeInput: String,
    expectedCode: String,
    errorText: String?,
    onInputChange: (String) -> Unit,
    onJoin: () -> Unit
) {
    KaraokeCard(usePurpleBorder = true) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("เข้าห้องด้วยรหัส (Room Code)", style = MaterialTheme.typography.titleMedium.copy(color = GoldBright))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = roomCodeInput,
                    onValueChange = onInputChange,
                    placeholder = { Text(expectedCode, color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                PrimaryGoldButton(
                    text = "เข้าเลือกเพลง",
                    onClick = onJoin,
                    modifier = Modifier.testTag("qr_join_room_btn")
                )
            }
            if (errorText != null) {
                Text(errorText, style = MaterialTheme.typography.bodySmall.copy(color = StatusError))
            }
        }
    }
}

@Composable
private fun QrGuestRemoteFullOptionPanel(
    roomCode: String,
    roomName: String,
    singerName: String,
    onSingerNameChange: (String) -> Unit,
    songs: List<SongEntity>,
    queue: List<QueueEntry>,
    currentSong: SongEntity?,
    allowGuestCut: Boolean,
    onEnqueue: (SongEntity) -> Unit,
    onPriorityTop: (SongEntity) -> Unit,
    onCutNow: () -> Unit,
    onMoveToTop: (Long) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveQueue: (Long) -> Unit,
    onExitRemote: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = เลือกเพลง, 1 = จัดอันดับคิว
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf<String?>(null) }

    val filtered = remember(songs, query, selectedCat) {
        songs.filter { s ->
            val matchCat = selectedCat == null || s.category == selectedCat
            val q = query.trim().lowercase()
            val matchQ = q.isEmpty() ||
                s.title.lowercase().contains(q) ||
                s.artist.lowercase().contains(q) ||
                s.code.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Remote Header
        KaraokeCard(usePurpleBorder = true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "รีโมทเลือกเพลง • ห้อง $roomCode",
                        style = MaterialTheme.typography.titleMedium.copy(color = GoldBright, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "$roomName • Demo Local Remote",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (allowGuestCut) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x33EF4444))
                            .border(1.dp, Color(0x88EF4444), RoundedCornerShape(10.dp))
                            .clickable(onClick = onCutNow)
                            .padding(horizontal = 12.dp)
                            .testTag("remote_cut_now_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                        Text("ตัดเพลง", style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFFFCA5A5)))
                    }
                    Spacer(Modifier.width(6.dp))
                }
                IconButton(onClick = onExitRemote) {
                    Icon(Icons.Rounded.Close, contentDescription = "ออกจากโหมดรีโมท", tint = TextWhite)
                }
            }
        }

        // Singer / Table name & Current playing indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = singerName,
                onValueChange = onSingerNameChange,
                label = { Text("ชื่อผู้ร้อง / โต๊ะ") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = GoldBorder,
                    focusedContainerColor = SurfaceCardElevated,
                    unfocusedContainerColor = SurfaceCard
                ),
                modifier = Modifier.weight(1f)
            )
            KaraokeCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text("กำลังร้องตอนนี้", style = MaterialTheme.typography.labelSmall.copy(color = PurpleBright))
                    Text(
                        text = currentSong?.title ?: "-",
                        style = MaterialTheme.typography.titleSmall.copy(color = GoldBright),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Tabs: เลือกเพลง | จัดอันดับคิว
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RemoteTabButton(
                text = "เลือกเพลง (${filtered.size})",
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                modifier = Modifier.weight(1f)
            )
            RemoteTabButton(
                text = "จัดอันดับคิว (${queue.size})",
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                modifier = Modifier.weight(1f)
            )
        }

        if (activeTab == 0) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("พิมพ์ชื่อเพลง ศิลปิน หรือรหัส CJ-101...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = GoldPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("remote_song_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedCat == null,
                        onClick = { selectedCat = null },
                        label = { Text("ทั้งหมด") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = BgObsidian
                        )
                    )
                }
                items(SeedCatalog.CATEGORIES) { cat ->
                    FilterChip(
                        selected = selectedCat == cat,
                        onClick = { selectedCat = if (selectedCat == cat) null else cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurpleNeon,
                            selectedLabelColor = TextWhite
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { song ->
                    KaraokeCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SongCoverImage(
                                coverVariant = song.coverVariant,
                                contentDescription = song.title,
                                modifier = Modifier.size(46.dp),
                                cornerRadius = 8.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SongCodeChip(code = song.code)
                                    Text(
                                        song.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                Text("${song.artist} • ${song.category}", style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                            // VIP Priority (#1) button
                            IconButton(onClick = { onPriorityTop(song) }) {
                                Icon(Icons.Rounded.Star, contentDescription = "แทรกคิว #1 (VIP)", tint = GoldBright)
                            }
                            // Normal Enqueue button
                            IconButton(onClick = { onEnqueue(song) }) {
                                Icon(Icons.Rounded.AddToQueue, contentDescription = "จองคิวปกติ", tint = PurpleBright)
                            }
                        }
                    }
                }
            }
        } else {
            // Queue Ranking Tab
            if (queue.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = TextMuted, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("ยังไม่มีเพลงในคิว กดเลือกเพลงเพื่อจองคิวได้เลย", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(queue, key = { _, e -> e.queueItem.id }) { idx, entry ->
                        KaraokeCard(
                            modifier = Modifier.fillMaxWidth(),
                            usePurpleBorder = idx == 0,
                            backgroundColor = if (idx == 0) SurfaceCardElevated else SurfaceCard
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (idx == 0) GoldPrimary else Color(0xFF282542)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (idx == 0) BgObsidian else TextWhite,
                                            fontFamily = JetBrainsMonoFamily
                                        )
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.song.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = if (idx == 0) GoldBright else TextWhite,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ขอโดย ${entry.queueItem.requestedBy} • ${entry.song.code}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1
                                    )
                                }
                                if (idx > 0) {
                                    IconButton(onClick = { onMoveToTop(entry.queueItem.id) }) {
                                        Icon(Icons.Rounded.VerticalAlignTop, contentDescription = "ดันขึ้นอันดับ #1", tint = GoldBright)
                                    }
                                }
                                IconButton(onClick = { onMoveUp(idx) }, enabled = idx > 0) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "เลื่อนขึ้น", tint = if (idx > 0) PurpleBright else TextMuted)
                                }
                                IconButton(onClick = { onMoveDown(idx) }, enabled = idx < queue.lastIndex) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "เลื่อนลง", tint = if (idx < queue.lastIndex) PurpleBright else TextMuted)
                                }
                                IconButton(onClick = { onRemoveQueue(entry.queueItem.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "ลบ", tint = StatusError)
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
private fun RemoteTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) GoldPrimary else SurfaceCard)
            .border(1.dp, if (selected) GoldPrimary else PurpleBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (selected) BgObsidian else TextWhite,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun QrDisplayCard(
    qrBitmap: android.graphics.Bitmap?,
    roomCode: String,
    roomName: String,
    onCopy: () -> Unit,
    onRegenerate: () -> Unit,
    onScanImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    KaraokeCard(modifier = modifier, usePurpleBorder = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(roomName, style = MaterialTheme.typography.titleMedium.copy(color = GoldBright))

            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(2.dp, GoldPrimary, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR Code สำหรับเข้าห้อง $roomCode",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("สร้าง QR ไม่สำเร็จ", color = Color.Black)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("รหัสห้องคาราโอเกะ", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = roomCode,
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = GoldBright,
                        fontFamily = JetBrainsMonoFamily,
                        letterSpacing = 3.sp
                    )
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryGoldButton(
                    text = "คัดลอกรหัส",
                    onClick = onCopy,
                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("qr_copy_btn")
                )
                OutlinedButton(
                    onClick = onRegenerate,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = PurpleBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("สุ่มรหัสใหม่", color = TextWhite)
                }
            }

            OutlinedButton(
                onClick = onScanImage,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("qr_scan_image_btn")
            ) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = GoldBright)
                Spacer(Modifier.width(8.dp))
                Text("สแกน QR Code จากรูปภาพในเครื่อง", color = GoldBright)
            }

            Text(
                text = "หมายเหตุ: การเชื่อมมือถือหลายเครื่องข้ามอุปกรณ์ต้องต่อ Firebase/Supabase เพิ่มเติม ปัจจุบันทดสอบโหมดรีโมทได้ทันทีในเครื่อง (Demo Local)",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
            )
        }
    }
}

@Composable
private fun DevicesListCard(
    devices: List<ConnectedDeviceEntity>,
    decodedResult: String?,
    onClearDecoded: () -> Unit,
    onAddGuestClick: () -> Unit,
    onRemoveGuest: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    KaraokeCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Devices, contentDescription = null, tint = GoldPrimary)
                    Text("อุปกรณ์ที่เชื่อมต่อ (${devices.size})", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onAddGuestClick, modifier = Modifier.testTag("qr_add_demo_guest_btn")) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = PurpleBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("เพิ่ม (Demo)", color = PurpleBright)
                }
            }

            if (decodedResult != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x288B5CF6))
                        .border(1.dp, PurpleBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ผลการสแกน QR Code", style = MaterialTheme.typography.labelSmall.copy(color = GoldBright))
                            Text(decodedResult, style = MaterialTheme.typography.bodyMedium.copy(color = TextWhite))
                        }
                        TextButton(onClick = onClearDecoded) { Text("ปิด", color = PurpleBright) }
                    }
                }
            }

            devices.forEach { dev ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1A182D))
                        .border(1.dp, if (dev.isHost) GoldBorder else PurpleBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (dev.isHost) StatusOnline else GoldPrimary)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dev.deviceName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        Text(
                            "${dev.platform} • ${dev.status} • ${Formatters.formatTimestamp(dev.connectedAt)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (!dev.isHost) {
                        IconButton(onClick = { onRemoveGuest(dev.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "ตัดการเชื่อมต่อ", tint = StatusError)
                        }
                    }
                }
            }
        }
    }
}

private fun copyRoomCode(context: Context, code: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cb?.setPrimaryClip(ClipData.newPlainText("Karaoke Room Code", code))
}
