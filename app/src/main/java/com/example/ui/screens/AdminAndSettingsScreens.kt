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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppSettingsEntity
import com.example.data.ConnectedDeviceEntity
import com.example.data.SeedCatalog
import com.example.data.SongEntity
import com.example.ui.components.DemoStatusPill
import com.example.ui.components.KaraokeCard
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongCodeChip
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.StatusError
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.util.Formatters

@Composable
fun AdminManageSongsScreen(
    songs: List<SongEntity>,
    devices: List<ConnectedDeviceEntity>,
    onImportMedia: () -> Unit,
    onScanFolder: () -> Unit,
    onExportBackup: () -> Unit,
    onAddSong: (code: String, title: String, artist: String, category: String, dur: Int, key: String, lyrics: String) -> Unit,
    onUpdateSong: (SongEntity) -> Unit,
    onDeleteSong: (SongEntity) -> Unit,
    onResetDatabase: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSong by remember { mutableStateOf<SongEntity?>(null) }
    var deletingSong by remember { mutableStateOf<SongEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "จัดการเพลง & ฐานข้อมูล (Admin)",
                subtitle = "เพิ่ม/แก้ไข/ลบเพลงจริงใน Room SQLite • นำเข้าไฟล์เสียงและวิดีโอ",
                trailing = { DemoStatusPill() }
            )
        }

        // Action Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrimaryGoldButton(
                        text = "เพิ่มเพลงใหม่",
                        onClick = { showAddDialog = true },
                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_add_song_btn")
                    )
                    OutlinedButton(
                        onClick = onImportMedia,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_import_media_btn")
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = PurpleBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("นำเข้าหลายไฟล์", color = TextWhite)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onScanFolder,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_scan_folder_btn")
                    ) {
                        Icon(Icons.Rounded.Usb, contentDescription = "สแกนจาก USB หรือโฟลเดอร์", tint = GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("สแกนจาก USB / โฟลเดอร์", color = GoldBright, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onExportBackup,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_export_backup_btn")
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = TextWhite, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("แชร์สำรองรายชื่อ", color = TextWhite)
                    }
                }
            }
        }

        // DB Status Card
        item {
            KaraokeCard(usePurpleBorder = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Local SQLite (Room Database)", style = MaterialTheme.typography.titleSmall.copy(color = GoldBright))
                                Text(
                                    "เพลง ${songs.size} • ไฟล์นำเข้า ${songs.count { it.sourceUri != null }} • อุปกรณ์ ${devices.size}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        TextButton(onClick = { showResetConfirm = true }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("รีเซ็ต Demo", color = StatusError)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x1FD8AC55))
                            .border(1.dp, GoldBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Usb, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Text(
                            text = "รองรับแฟลชไดรฟ์ USB/OTG (FAT32/exFAT) แยกโฟลเดอร์ย่อยเช่น ลูกทุ่ง, หมอลำ, สตริง ระบบจะจัดหมวดอัตโนมัติ (กรุณาเสียบ USB ค้างไว้ขณะเปิดเล่นเพลงจากไดรฟ์)",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }
            }
        }

        items(songs, key = { it.id }) { song ->
            KaraokeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SongCodeChip(code = song.code)
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Text(
                            text = "${song.artist} • ${song.category} • ${Formatters.formatDuration(song.durationSec)} • ${if (song.isDemo) "Demo Synth" else "ไฟล์จริง"}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { editingSong = song }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "แก้ไขเพลง", tint = GoldPrimary)
                    }
                    IconButton(onClick = { deletingSong = song }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "ลบเพลง", tint = StatusError)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        SongFormDialog(
            titleHeader = "เพิ่มเพลงใหม่เข้าระบบ",
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { code, title, artist, cat, dur, key, lyrics ->
                onAddSong(code, title, artist, cat, dur, key, lyrics)
                showAddDialog = false
            }
        )
    }

    editingSong?.let { existing ->
        SongFormDialog(
            titleHeader = "แก้ไขข้อมูลเพลง",
            initial = existing,
            onDismiss = { editingSong = null },
            onSave = { code, title, artist, cat, dur, key, lyrics ->
                onUpdateSong(
                    existing.copy(
                        code = code.ifBlank { existing.code },
                        title = title,
                        artist = artist,
                        category = cat,
                        durationSec = dur,
                        musicalKey = key,
                        lyrics = lyrics
                    )
                )
                editingSong = null
            }
        )
    }

    deletingSong?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingSong = null },
            containerColor = SurfaceCardElevated,
            title = { Text("ยืนยันการลบเพลง") },
            text = { Text("ต้องการลบ \"${target.title}\" (${target.code}) ออกจากคลังเพลงใช่หรือไม่?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSong(target)
                        deletingSong = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = TextWhite)
                ) {
                    Text("ลบเพลง")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSong = null }) { Text("ยกเลิก") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SurfaceCardElevated,
            title = { Text("รีเซ็ตฐานข้อมูล Demo") },
            text = { Text("ข้อมูลเพลงที่เพิ่มใหม่ คิว และประวัติการเล่นจะถูกคืนค่าเริ่มต้นทั้งหมด") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDatabase()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = TextWhite)
                ) {
                    Text("รีเซ็ตทันที")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("ยกเลิก") }
            }
        )
    }
}

@Composable
private fun SongFormDialog(
    titleHeader: String,
    initial: SongEntity?,
    onDismiss: () -> Unit,
    onSave: (code: String, title: String, artist: String, category: String, durationSec: Int, key: String, lyrics: String) -> Unit
) {
    var code by remember { mutableStateOf(initial?.code ?: "") }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var artist by remember { mutableStateOf(initial?.artist ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "ลูกทุ่ง") }
    var key by remember { mutableStateOf(initial?.musicalKey ?: "C") }
    var duration by remember { mutableStateOf((initial?.durationSec ?: 200).toString()) }
    var lyrics by remember { mutableStateOf(initial?.lyrics ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCardElevated,
        title = { Text(titleHeader, color = GoldBright) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("รหัสเพลง") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = key,
                        onValueChange = { key = it },
                        label = { Text("คีย์") },
                        singleLine = true,
                        modifier = Modifier.width(80.dp)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("ชื่อเพลง *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("ศิลปิน") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { ch -> ch.isDigit() } },
                    label = { Text("ความยาว (วินาที)") },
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
                OutlinedTextField(
                    value = lyrics,
                    onValueChange = { lyrics = it },
                    label = { Text("เนื้อเพลง (รูปแบบ 0|ข้อความ)") },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(code, title, artist, category, duration.toIntOrNull() ?: 200, key, lyrics)
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgObsidian)
            ) {
                Text("บันทึก")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ยกเลิก") }
        }
    )
}

@Composable
fun SettingsScreen(
    settings: AppSettingsEntity,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onResetDatabase: () -> Unit
) {
    var roomNameInput by remember(settings.roomName) { mutableStateOf(settings.roomName) }
    var adminNameInput by remember(settings.adminName) { mutableStateOf(settings.adminName) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "ตั้งค่าระบบ",
                subtitle = "ช่างโจ ช่างโจโจ้โกโกบา KARAOKE PRO — FULL OPTION"
            )
        }

        item {
            KaraokeCard(usePurpleBorder = true) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ข้อมูลห้องและผู้ดูแลระบบ", style = MaterialTheme.typography.titleMedium.copy(color = GoldBright))
                    OutlinedTextField(
                        value = roomNameInput,
                        onValueChange = { roomNameInput = it },
                        label = { Text("ชื่อห้องคาราโอเกะ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adminNameInput,
                        onValueChange = { adminNameInput = it },
                        label = { Text("ชื่อโปรไฟล์ผู้ดูแล") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PrimaryGoldButton(
                        text = "บันทึกชื่อห้องและผู้ดูแล",
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    roomName = roomNameInput.ifBlank { it.roomName },
                                    adminName = adminNameInput.ifBlank { it.adminName }
                                )
                            }
                        }
                    )
                }
            }
        }

        item {
            KaraokeCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("การเล่นและเนื้อร้องคาราโอเกะ", style = MaterialTheme.typography.titleMedium.copy(color = GoldBright))

                    SettingsSwitchRow(
                        title = "เล่นเพลงในคิวถัดไปอัตโนมัติ (Auto-Cut)",
                        subtitle = "เชื่อมต่อเพลงต่อเนื่องและตัดเข้าคิว #1 อัตโนมัติ",
                        checked = settings.autoPlayNext,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoPlayNext = v) } }
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ตัดเพลงอัตโนมัติก่อนจบ (Outtro Skip)", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (settings.autoCutBeforeEndSec == 0) "เล่นจนจบ" else "${settings.autoCutBeforeEndSec} วินาที",
                                style = MaterialTheme.typography.labelLarge.copy(color = GoldBright)
                            )
                        }
                        Slider(
                            value = settings.autoCutBeforeEndSec.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(autoCutBeforeEndSec = v.toInt()) } },
                            valueRange = 0f..25f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldBright,
                                activeTrackColor = GoldPrimary
                            )
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ระยะเวลาเฟดเสียงตอนตัดเพลง (Fade Out)", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (settings.autoCutFadeSec == 0) "ตัดทันที" else "${settings.autoCutFadeSec} วินาที",
                                style = MaterialTheme.typography.labelLarge.copy(color = PurpleBright)
                            )
                        }
                        Slider(
                            value = settings.autoCutFadeSec.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(autoCutFadeSec = v.toInt()) } },
                            valueRange = 0f..6f,
                            colors = SliderDefaults.colors(
                                thumbColor = PurpleBright,
                                activeTrackColor = PurpleNeon
                            )
                        )
                    }

                    SettingsSwitchRow(
                        title = "อนุญาตให้แขกสั่งตัดเพลงจากโหมด QR Remote",
                        subtitle = "แขกที่สแกน QR เข้าห้องสามารถกดปุ่มตัดเพลงได้",
                        checked = settings.allowGuestCut,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(allowGuestCut = v) } }
                    )

                    SettingsSwitchRow(
                        title = "เปิดเสียงไกด์เมโลดี้ (Vocal Guide)",
                        subtitle = "ช่วยนำทำนองระหว่างร้องเพลง Demo Synth",
                        checked = settings.vocalGuideEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(vocalGuideEnabled = v) } }
                    )

                    SettingsSwitchRow(
                        title = "แสดงป้ายสถานะ Demo • Local DB",
                        subtitle = "แจ้งให้ทราบชัดเจนว่าใช้งานฐานข้อมูลในเครื่อง",
                        checked = settings.showDemoBanner,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showDemoBanner = v) } }
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ขนาดตัวอักษรเนื้อเพลง", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${(settings.lyricsFontScale * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(color = PurpleBright)
                            )
                        }
                        Slider(
                            value = settings.lyricsFontScale,
                            onValueChange = { v -> onUpdateSettings { it.copy(lyricsFontScale = v) } },
                            valueRange = 0.8f..1.4f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldBright,
                                activeTrackColor = PurpleNeon
                            )
                        )
                    }
                }
            }
        }

        item {
            KaraokeCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("รีเซ็ตข้อมูลทั้งหมดกลับเป็นค่าเริ่มต้น", style = MaterialTheme.typography.titleSmall.copy(color = StatusError))
                        Text("ล้างเพลงที่นำเข้า คิว และประวัติการเล่น", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = { showResetDialog = true }) {
                        Text("รีเซ็ต", color = StatusError)
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = SurfaceCardElevated,
            title = { Text("ยืนยันการรีเซ็ตระบบ") },
            text = { Text("ต้องการล้างข้อมูลใน Local Database และคืนค่า Demo เริ่มต้นใช่หรือไม่?") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDatabase()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = TextWhite)
                ) {
                    Text("ยืนยัน")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("ยกเลิก") }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = BgObsidian,
                checkedTrackColor = GoldPrimary
            )
        )
    }
}
