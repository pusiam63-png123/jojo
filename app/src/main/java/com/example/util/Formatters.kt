package com.example.util

import com.example.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LyricLine(val timeSec: Int, val text: String)

object Formatters {
    fun formatDuration(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return String.format(Locale.US, "%02d:%02d", m, s)
    }

    fun formatDurationMs(ms: Long): String = formatDuration((ms / 1000L).toInt())

    fun formatTimestamp(epochMs: Long): String {
        val sdf = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun formatClock(epochMs: Long): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun coverDrawableFor(variant: Int): Int = when (variant % 3) {
        0 -> R.drawable.img_cover_gold_1798712239957
        1 -> R.drawable.img_cover_morlam_1798712239657
        else -> R.drawable.img_cover_studio_1798712239430
    }

    fun parseLyrics(raw: String): List<LyricLine> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@mapNotNull null
            val parts = trimmed.split("|", limit = 2)
            if (parts.size == 2) {
                val t = parts[0].trim().toIntOrNull() ?: 0
                LyricLine(t, parts[1].trim())
            } else {
                LyricLine(0, trimmed)
            }
        }.sortedBy { it.timeSec }
    }
}
