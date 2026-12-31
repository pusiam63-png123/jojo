package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class OnlineTrackItem(
    val identifier: String,
    val title: String,
    val artist: String,
    val sourceName: String = "Internet Archive",
    val categoryHint: String = "สากล",
    val year: String = ""
)

data class ResolvedOnlineAudio(
    val streamUrl: String,
    val fileTitle: String,
    val durationSec: Int
)

data class FreeMusicWebsite(
    val id: String,
    val name: String,
    val subtitle: String,
    val url: String,
    val badge: String,
    val isYouTubeKaraoke: Boolean = false
)

object OnlineMusicService {
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 12_000

    const val MUGOKE_KARAOKE_URL = "https://mugoke.com/karaoke"

    val MUGOKE_FEATURED = FreeMusicWebsite(
        id = "mugoke_karaoke",
        name = "MugOke คาราโอเกะออนไลน์",
        subtitle = "ร้องคาราโอเกะไทย & สากลฟรีผ่านเบราว์เซอร์ มีคิวเพลงและรีโมท QR",
        url = MUGOKE_KARAOKE_URL,
        badge = "แนะนำ",
        isYouTubeKaraoke = true
    )

    val QUICK_SEARCH_CHIPS = listOf(
        "เพลงวัยรุ่น",
        "เพลงสตริง",
        "T-Pop",
        "ลูกทุ่ง",
        "หมอลำ",
        "เพลงไทย",
        "Thai karaoke",
        "Karaoke",
        "Instrumental",
        "Rock",
        "Jazz",
        "Pop"
    )

    val YOUTUBE_KARAOKE_LINKS = listOf(
        MUGOKE_FEATURED,
        FreeMusicWebsite(
            id = "yt_teen_hit",
            name = "YouTube คาราโอเกะเพลงวัยรุ่นมาแรง",
            subtitle = "รวมเพลงวัยรุ่นยอดฮิต ติดกระแส ร้องมันส์ๆ พร้อมเนื้อร้อง",
            url = "https://www.youtube.com/results?search_query=%E0%B8%84%E0%B8%B2%E0%B8%A3%E0%B8%B2%E0%B9%82%E0%B8%AD%E0%B9%80%E0%B8%81%E0%B8%B0+%E0%B9%80%E0%B8%9E%E0%B8%A5%E0%B8%87%E0%B8%A7%E0%B8%B1%E0%B8%A2%E0%B8%A3%E0%B8%B8%E0%B9%88%E0%B8%99+%E0%B8%A1%E0%B8%B2%E0%B9%81%E0%B8%A3%E0%B8%87",
            badge = "วัยรุ่นฮิต",
            isYouTubeKaraoke = true
        ),
        FreeMusicWebsite(
            id = "yt_new_string",
            name = "YouTube คาราโอเกะสตริงใหม่ล่าสุด",
            subtitle = "เพลงสตริงไทยดังๆ มาใหม่ อัปเดตตลอดเวลา",
            url = "https://www.youtube.com/results?search_query=%E0%B8%84%E0%B8%B2%E0%B8%A3%E0%B8%B2%E0%B9%82%E0%B8%AD%E0%B9%80%E0%B8%81%E0%B8%B0+%E0%B9%80%E0%B8%9E%E0%B8%A5%E0%B8%87%E0%B8%AA%E0%B8%95%E0%B8%A3%E0%B8%B4%E0%B8%87+%E0%B9%83%E0%B8%AB%E0%B8%A1%E0%B9%88%E0%B8%A5%E0%B9%88%E0%B8%B2%E0%B8%AA%E0%B8%B8%E0%B8%94",
            badge = "สตริงใหม่",
            isYouTubeKaraoke = true
        ),
        FreeMusicWebsite(
            id = "yt_tpop_tiktok",
            name = "YouTube คาราโอเกะ T-Pop & TikTok ฮิต",
            subtitle = "เพลงป๊อปไทยและเพลงไวรัลฮิตใน TikTok ร้องตามได้ทันที",
            url = "https://www.youtube.com/results?search_query=%E0%B8%84%E0%B8%B2%E0%B8%A3%E0%B8%B2%E0%B9%82%E0%B8%AD%E0%B9%80%E0%B8%81%E0%B8%B0+T-Pop+%E0%B9%80%E0%B8%9E%E0%B8%A5%E0%B8%87%E0%B8%AE%E0%B8%B4%E0%B8%95+TikTok",
            badge = "T-Pop",
            isYouTubeKaraoke = true
        ),
        FreeMusicWebsite(
            id = "yt_indie_rap",
            name = "YouTube คาราโอเกะอินดี้ไทย & แร็ป",
            subtitle = "เพลงอินดี้ อัลเทอร์เนทีฟ และฮิปฮอป/แร็ปไทยยอดนิยม",
            url = "https://www.youtube.com/results?search_query=%E0%B8%84%E0%B8%B2%E0%B8%A3%E0%B8%B2%E0%B9%82%E0%B8%AD%E0%B9%80%E0%B8%81%E0%B8%B0+%E0%B9%80%E0%B8%9E%E0%B8%A5%E0%B8%87%E0%B8%AD%E0%B8%B4%E0%B8%99%E0%B8%94%E0%B8%B5%E0%B9%89%E0%B9%84%E0%B8%97%E0%B8%A2+%E0%B9%81%E0%B8%A3%E0%B9%87%E0%B8%9B",
            badge = "อินดี้/แร็ป",
            isYouTubeKaraoke = true
        ),
        FreeMusicWebsite(
            id = "yt_lukthung",
            name = "YouTube คาราโอเกะลูกทุ่ง",
            subtitle = "เพลงลูกทุ่งฮิต ดนตรีสด ร้องตามได้ทันที",
            url = "https://www.youtube.com/results?search_query=%E0%B8%84%E0%B8%B2%E0%B8%A3%E0%B8%B2%E0%B9%82%E0%B8%AD%E0%B9%80%E0%B8%81%E0%B8%B0+%E0%B8%A5%E0%B8%B9%E0%B8%81%E0%B8%97%E0%B8%B8%E0%B9%88%E0%B8%87",
            badge = "ลูกทุ่งฮิต",
            isYouTubeKaraoke = true
        ),
        FreeMusicWebsite(
            id = "yt_morlam",
            name = "YouTube คาราโอเกะหมอลำ",
            subtitle = "ลำซิ่ง เต้ยม่วน เปิดมันส์ได้ทั้งวง",
            url = "https://www.youtube.com/results?search_query=%E0%B8%84%E0%B8%B2%E0%B8%A3%E0%B8%B2%E0%B9%82%E0%B8%AD%E0%B9%80%E0%B8%81%E0%B8%B0+%E0%B8%AB%E0%B8%A1%E0%B8%AD%E0%B8%A5%E0%B8%B3+%E0%B8%A5%E0%B8%B3%E0%B8%8B%E0%B8%B4%E0%B9%88%E0%B8%87",
            badge = "หมอลำ",
            isYouTubeKaraoke = true
        ),
        FreeMusicWebsite(
            id = "yt_popular",
            name = "YouTube คาราโอเกะเพลงดัง",
            subtitle = "เพลงดังยอดนิยม อัปเดตตลอดเวลา",
            url = "https://www.youtube.com/results?search_query=%E0%B8%84%E0%B8%B2%E0%B8%A3%E0%B8%B2%E0%B9%82%E0%B8%AD%E0%B9%80%E0%B8%81%E0%B8%B0+%E0%B9%80%E0%B8%9E%E0%B8%A5%E0%B8%87%E0%B8%94%E0%B8%B1%E0%B8%87",
            badge = "ยอดฮิต",
            isYouTubeKaraoke = true
        ),
        FreeMusicWebsite(
            id = "yt_string",
            name = "YouTube คาราโอเกะสตริง & เพื่อชีวิต",
            subtitle = "เพลงไทยสตริงโดนใจ และเพลงเพื่อชีวิต",
            url = "https://www.youtube.com/results?search_query=%E0%B8%84%E0%B8%B2%E0%B8%A3%E0%B8%B2%E0%B9%82%E0%B8%AD%E0%B9%80%E0%B8%81%E0%B8%B0+%E0%B8%AA%E0%B8%95%E0%B8%A3%E0%B8%B4%E0%B8%87+%E0%B9%80%E0%B8%9E%E0%B8%B7%E0%B9%88%E0%B8%AD%E0%B8%8A%E0%B8%B5%E0%B8%A7%E0%B8%B4%E0%B8%95",
            badge = "สตริง",
            isYouTubeKaraoke = true
        ),
        FreeMusicWebsite(
            id = "yt_inter",
            name = "YouTube Karaoke International",
            subtitle = "English & Global Karaoke Backing Tracks",
            url = "https://www.youtube.com/results?search_query=karaoke+songs+with+lyrics",
            badge = "สากล",
            isYouTubeKaraoke = true
        )
    )

    val FREE_AUDIO_WEBSITES = listOf(
        FreeMusicWebsite(
            id = "archive",
            name = "Internet Archive Audio",
            subtitle = "คลังเสียงสาธารณะฟรี สตรีมในแอปนี้ได้โดยตรง",
            url = "https://archive.org/details/audio",
            badge = "เชื่อมต่อในแอป"
        ),
        FreeMusicWebsite(
            id = "pixabay",
            name = "Pixabay Music",
            subtitle = "เพลง MP3 ฟรีไม่มีลิขสิทธิ์ โหลดใส่ USB ได้เลย",
            url = "https://pixabay.com/music/",
            badge = "MP3 ฟรี"
        ),
        FreeMusicWebsite(
            id = "fma",
            name = "Free Music Archive",
            subtitle = "รวมเพลงอิสระ Creative Commons หลายแนว",
            url = "https://freemusicarchive.org/",
            badge = "CC License"
        ),
        FreeMusicWebsite(
            id = "jamendo",
            name = "Jamendo Music",
            subtitle = "ฟังและดาวน์โหลดเพลงฟรีจากศิลปินทั่วโลก",
            url = "https://www.jamendo.com/start",
            badge = "เพลงสากลฟรี"
        ),
        FreeMusicWebsite(
            id = "incompetech",
            name = "Incompetech Royalty-Free",
            subtitle = "ดนตรีบรรเลงฟรีสำหรับเปิดคลอและงานเลี้ยง",
            url = "https://incompetech.com/music/royalty-free/",
            badge = "บรรเลงฟรี"
        ),
        FreeMusicWebsite(
            id = "musopen",
            name = "Musopen Public Domain",
            subtitle = "เพลงคลาสสิกและเสียงดนตรี Public Domain ฟรี",
            url = "https://musopen.org/music/",
            badge = "Public Domain"
        )
    )

    fun buildYouTubeKaraokeSearchUrl(query: String): String {
        val clean = query.trim().ifEmpty { "ลูกทุ่ง" }
        val encoded = URLEncoder.encode("คาราโอเกะ $clean", "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    fun isValidHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        if (!isValidHttpUrl(url)) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun searchInternetArchive(query: String): Result<List<OnlineTrackItem>> =
        withContext(Dispatchers.IO) {
            try {
                val clean = query.trim().ifEmpty { "instrumental karaoke" }
                val lucene = "mediatype:audio AND ($clean)"
                val encodedQ = URLEncoder.encode(lucene, "UTF-8")
                val urlStr = "https://archive.org/advancedsearch.php" +
                    "?q=$encodedQ" +
                    "&fl[]=identifier&fl[]=title&fl[]=creator&fl[]=year" +
                    "&rows=20&page=1&output=json"

                val body = httpGet(urlStr)
                val root = JSONObject(body)
                val docs = root.optJSONObject("response")?.optJSONArray("docs")
                val items = mutableListOf<OnlineTrackItem>()
                val hint = detectCategory(clean)
                if (docs != null) {
                    for (i in 0 until docs.length()) {
                        val doc = docs.optJSONObject(i) ?: continue
                        val id = doc.optString("identifier").trim()
                        val title = doc.optString("title").trim()
                        if (id.isEmpty() || title.isEmpty()) continue
                        val creatorRaw = doc.opt("creator")
                        val artist = when (creatorRaw) {
                            is org.json.JSONArray -> creatorRaw.optString(0, "Internet Archive")
                            is String -> creatorRaw.ifBlank { "Internet Archive" }
                            else -> "Internet Archive"
                        }
                        val year = doc.optString("year").trim()
                        items.add(
                            OnlineTrackItem(
                                identifier = id,
                                title = title,
                                artist = artist,
                                sourceName = "Internet Archive",
                                categoryHint = hint,
                                year = year
                            )
                        )
                    }
                }
                Result.success(items)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun resolvePlayableAudio(identifier: String): Result<ResolvedOnlineAudio> =
        withContext(Dispatchers.IO) {
            try {
                val encodedId = URLEncoder.encode(identifier.trim(), "UTF-8")
                val metaUrl = "https://archive.org/metadata/$encodedId"
                val body = httpGet(metaUrl)
                val root = JSONObject(body)
                val server = root.optString("server").ifBlank { root.optString("d1") }
                val dir = root.optString("dir")
                val files = root.optJSONArray("files")
                if (server.isBlank() || dir.isBlank() || files == null) {
                    return@withContext Result.failure(IllegalStateException("ไม่พบไฟล์เสียงที่เปิดเล่นได้ในรายการนี้"))
                }

                var bestName: String? = null
                var bestLength = 210
                var fallbackName: String? = null
                var fallbackLength = 210

                for (i in 0 until files.length()) {
                    val f = files.optJSONObject(i) ?: continue
                    val name = f.optString("name").trim()
                    val lower = name.lowercase()
                    val format = f.optString("format").lowercase()
                    val lenSec = parseLengthSeconds(f.optString("length"))
                    if (lower.endsWith(".mp3") || format.contains("mp3")) {
                        // Prefer original MP3 or first clean MP3 derivative
                        if (f.optString("source").equals("original", ignoreCase = true) || bestName == null) {
                            bestName = name
                            bestLength = lenSec
                            if (f.optString("source").equals("original", ignoreCase = true)) break
                        }
                    } else if (fallbackName == null && (lower.endsWith(".m4a") || lower.endsWith(".ogg"))) {
                        fallbackName = name
                        fallbackLength = lenSec
                    }
                }

                val chosenName = bestName ?: fallbackName
                    ?: return@withContext Result.failure(IllegalStateException("รายการนี้ไม่มีไฟล์ MP3/M4A ที่รองรับการสตรีม"))
                val chosenLen = if (bestName != null) bestLength else fallbackLength

                // Encode path segments safely while preserving slashes
                val encodedFile = chosenName.split("/").joinToString("/") { seg ->
                    URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
                }
                val streamUrl = "https://$server$dir/$encodedFile"
                val fileTitle = chosenName.substringAfterLast("/").substringBeforeLast(".")
                Result.success(
                    ResolvedOnlineAudio(
                        streamUrl = streamUrl,
                        fileTitle = fileTitle,
                        durationSec = chosenLen
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun parseLengthSeconds(raw: String): Int {
        val clean = raw.trim()
        if (clean.isEmpty()) return 210
        if (clean.contains(":")) {
            val parts = clean.split(":").mapNotNull { it.toDoubleOrNull() }
            val total = when (parts.size) {
                2 -> parts[0] * 60 + parts[1]
                3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
                else -> 210.0
            }
            return total.toInt().coerceIn(30, 3600)
        }
        return clean.toDoubleOrNull()?.toInt()?.coerceIn(30, 3600) ?: 210
    }

    private fun detectCategory(query: String): String {
        val q = query.lowercase()
        return when {
            query.contains("ลูกทุ่ง") || q.contains("lukthung") -> "ลูกทุ่ง"
            query.contains("หมอลำ") || q.contains("morlam") -> "หมอลำ"
            query.contains("สตริง") -> "สตริง"
            query.contains("เพื่อชีวิต") -> "เพื่อชีวิต"
            query.contains("ร็อก") || q.contains("rock") -> "ร็อก"
            query.contains("ป๊อป") || q.contains("pop") -> "ป๊อป"
            query.contains("แจ๊ส") || q.contains("jazz") -> "แจ๊ส"
            else -> "สากล"
        }
    }

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "ChangJoKaraokePro/1.0 (Android)")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("เชื่อมต่อไม่สำเร็จ (HTTP $code)")
            }
            text
        } finally {
            conn.disconnect()
        }
    }
}
