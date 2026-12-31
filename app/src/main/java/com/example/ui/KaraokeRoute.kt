package com.example.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MicExternalOn
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class KaraokeRoute(
    val id: String,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", "Dashboard", "หน้าหลัก", Icons.Rounded.Dashboard),
    LIBRARY("library", "คลังเพลง", "คลังเพลง", Icons.Rounded.LibraryMusic),
    MUGOKE("mugoke", "คาราโอเกะเว็บ", "เว็บเกะ", Icons.Rounded.OndemandVideo),
    ONLINE_HUB("online_hub", "เว็บเพลงฟรี", "ออนไลน์", Icons.Rounded.Public),
    SEARCH("search", "ค้นหาเพลง", "ค้นหา", Icons.Rounded.Search),
    CATEGORIES("categories", "หมวดหมู่เพลง", "หมวดหมู่", Icons.Rounded.Category),
    FAVORITES("favorites", "รายการโปรด", "โปรด", Icons.Rounded.Favorite),
    QUEUE("queue", "คิวเพลง", "คิวเพลง", Icons.Rounded.QueueMusic),
    PLAYER("player", "เครื่องเล่นคาราโอเกะ", "เล่นเพลง", Icons.Rounded.MicExternalOn),
    MIXER("mixer", "Audio Mixer", "Mixer", Icons.Rounded.Equalizer),
    QR_CONNECT("qr_connect", "QR Connect", "QR", Icons.Rounded.QrCode2),
    HISTORY("history", "ประวัติการเล่น", "ประวัติ", Icons.Rounded.History),
    ADMIN("admin", "จัดการเพลง", "จัดการ", Icons.Rounded.AdminPanelSettings),
    SETTINGS("settings", "ตั้งค่าระบบ", "ตั้งค่า", Icons.Rounded.Settings)
}
