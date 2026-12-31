package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val title: String,
    val artist: String,
    val category: String,
    val durationSec: Int,
    val bpm: Int = 110,
    val musicalKey: String = "C",
    val coverVariant: Int = 0, // 0=gold vinyl, 1=morlam neon, 2=studio mic
    val sourceUri: String? = null, // null = built-in demo synth accompaniment track
    val isVideo: Boolean = false,
    val isFavorite: Boolean = false,
    val isDemo: Boolean = true,
    val playCount: Int = 0,
    val lyrics: String = "", // timestamped lines: "0|เนื้อร้อง..."
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "queue_items")
data class QueueItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val position: Int,
    val requestedBy: String = "Host Console",
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history_items")
data class HistoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val title: String,
    val artist: String,
    val code: String,
    val playedAt: Long = System.currentTimeMillis(),
    val singerName: String = "ช่างโจ VIP"
)

@Entity(tableName = "mixer_state")
data class MixerStateEntity(
    @PrimaryKey val id: Int = 1,
    val presetName: String = "LIVE",
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.82f,
    val mic1Volume: Float = 0.72f,
    val mic2Volume: Float = 0.65f,
    val bass: Float = 0.58f,       // 0..1 (0.5 = 0dB)
    val mid: Float = 0.52f,        // 0..1
    val treble: Float = 0.60f,     // 0..1
    val echo: Float = 0.35f,       // 0..1
    val reverb: Float = 0.40f,     // 0..1
    val delay: Float = 0.25f,      // 0..1
    val pitchSemitones: Float = 0f, // -6..+6
    val tempoRate: Float = 1.0f,    // 0.75..1.35
    val balance: Float = 0f         // -1 (L) .. +1 (R)
)

@Entity(tableName = "connected_devices")
data class ConnectedDeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceName: String,
    val platform: String,
    val status: String = "เชื่อมต่อแล้ว",
    val isHost: Boolean = false,
    val connectedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val roomCode: String = "CJ-8842",
    val roomName: String = "VIP Stage • ช่างโจโจ้โกโกบา",
    val autoPlayNext: Boolean = true,
    val autoCutFadeSec: Int = 2,          // 0 = ตัดทันที, 1..6 = เฟดเสียงออกก่อนเปลี่ยนเพลง
    val autoCutBeforeEndSec: Int = 10,    // 0 = เล่นจนจบ, 5..25 = ตัดอัตโนมัติก่อนจบเพลง
    val allowGuestCut: Boolean = true,    // อนุญาตให้สั่งตัดเพลงจากโหมด QR Remote
    val lyricsFontScale: Float = 1.0f,
    val showDemoBanner: Boolean = true,
    val vocalGuideEnabled: Boolean = true,
    val vocalGuideLevel: Float = 0.55f,
    val adminName: String = "ช่างโจ (Admin)"
)
