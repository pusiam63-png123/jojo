package com.example.ui

import android.app.Application
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.KaraokeAudioEngine
import com.example.audio.MixerPresets
import com.example.data.AppSettingsEntity
import com.example.data.ConnectedDeviceEntity
import com.example.data.HistoryItemEntity
import com.example.data.KaraokeDatabase
import com.example.data.KaraokeRepository
import com.example.data.MixerStateEntity
import com.example.data.OnlineMusicService
import com.example.data.OnlineTrackItem
import com.example.data.QueueItemEntity
import com.example.data.SongEntity
import com.example.util.QrCodeUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QueueEntry(
    val queueItem: QueueItemEntity,
    val song: SongEntity
)

class KaraokeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = KaraokeDatabase.getInstance(application)
    private val repo = KaraokeRepository(db.karaokeDao())
    val audioEngine = KaraokeAudioEngine(application)

    val allSongs: StateFlow<List<SongEntity>> = repo.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val rawQueue: StateFlow<List<QueueItemEntity>> = repo.queueItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val queueEntries: StateFlow<List<QueueEntry>> = combine(allSongs, rawQueue) { songs, queue ->
        val map = songs.associateBy { it.id }
        queue.mapNotNull { item -> map[item.songId]?.let { QueueEntry(item, it) } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyItems: StateFlow<List<HistoryItemEntity>> = repo.historyItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mixerState: StateFlow<MixerStateEntity> = repo.mixerState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MixerStateEntity())

    val connectedDevices: StateFlow<List<ConnectedDeviceEntity>> = repo.connectedDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettingsEntity> = repo.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    private val _currentRoute = MutableStateFlow(KaraokeRoute.DASHBOARD)
    val currentRoute: StateFlow<KaraokeRoute> = _currentRoute.asStateFlow()

    private val _backStack = MutableStateFlow<List<KaraokeRoute>>(emptyList())

    private val _currentSong = MutableStateFlow<SongEntity?>(null)
    val currentSong: StateFlow<SongEntity?> = _currentSong.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _isFullscreen = MutableStateFlow(false)
    val isFullscreen: StateFlow<Boolean> = _isFullscreen.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _recentSearches = MutableStateFlow(listOf("CJ-101", "หมอลำ", "ลูกทุ่ง", "Midnight"))
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _onlineQuery = MutableStateFlow("ลูกทุ่ง")
    val onlineQuery: StateFlow<String> = _onlineQuery.asStateFlow()

    private val _onlineResults = MutableStateFlow<List<OnlineTrackItem>>(emptyList())
    val onlineResults: StateFlow<List<OnlineTrackItem>> = _onlineResults.asStateFlow()

    private val _onlineLoading = MutableStateFlow(false)
    val onlineLoading: StateFlow<Boolean> = _onlineLoading.asStateFlow()

    private val _onlineError = MutableStateFlow<String?>(null)
    val onlineError: StateFlow<String?> = _onlineError.asStateFlow()

    private val _resolvingTrackId = MutableStateFlow<String?>(null)
    val resolvingTrackId: StateFlow<String?> = _resolvingTrackId.asStateFlow()

    val isPlaying = audioEngine.isPlaying
    val isFadingOut = audioEngine.isFadingOut
    val positionMs = audioEngine.positionMs
    val durationMs = audioEngine.durationMs
    val vuLeft = audioEngine.vuLeft
    val vuRight = audioEngine.vuRight
    val micLevel = audioEngine.micLevel
    val micActive = audioEngine.micActive
    val vocalGuide = audioEngine.vocalGuide
    val audioError = audioEngine.lastError

    private val _cutCountdownSec = MutableStateFlow<Int?>(null)
    val cutCountdownSec: StateFlow<Int?> = _cutCountdownSec.asStateFlow()

    private var autoCutTriggeredForSongId: Long? = null

    init {
        audioEngine.setOnTrackCompleteListener {
            viewModelScope.launch {
                val cfg = settings.value
                if (cfg.autoPlayNext) {
                    _cutCountdownSec.value = null
                    playNext()
                }
            }
        }
        viewModelScope.launch {
            repo.ensureSeeded()
            val initialMixer = repo.mixerState.first()
            audioEngine.applyMixer(initialMixer)
            val initialSettings = repo.settings.first()
            audioEngine.setVocalGuide(initialSettings.vocalGuideEnabled)
            val seededSongs = repo.allSongs.first()
            if (_currentSong.value == null && seededSongs.isNotEmpty()) {
                _currentSong.value = seededSongs.first()
            }
        }
        viewModelScope.launch {
            mixerState.collect { state ->
                audioEngine.applyMixer(state)
            }
        }
        // Auto-Cut / Seamless Transition watcher
        viewModelScope.launch {
            combine(positionMs, durationMs, isPlaying, settings) { pos, dur, playing, cfg ->
                Triple(pos, dur, Pair(playing, cfg))
            }.collect { (pos, dur, pair) ->
                val (playing, cfg) = pair
                val song = _currentSong.value
                if (!playing || song == null || !cfg.autoPlayNext || cfg.autoCutBeforeEndSec <= 0 || dur < 20_000L) {
                    if (_cutCountdownSec.value != null) _cutCountdownSec.value = null
                    return@collect
                }
                val remainingSec = ((dur - pos) / 1000L).toInt()
                val cutWindow = cfg.autoCutBeforeEndSec
                if (remainingSec in 0..(cutWindow + 10)) {
                    val secUntilCut = (remainingSec - cutWindow).coerceAtLeast(0)
                    _cutCountdownSec.value = secUntilCut
                    if (remainingSec <= cutWindow && autoCutTriggeredForSongId != song.id && !isFadingOut.value) {
                        autoCutTriggeredForSongId = song.id
                        showToast("ตัดเพลงอัตโนมัติ (Fade ${cfg.autoCutFadeSec} วิ) เข้าเพลงถัดไป...")
                        cutSongNow(smoothFade = cfg.autoCutFadeSec > 0)
                    }
                } else {
                    if (_cutCountdownSec.value != null) _cutCountdownSec.value = null
                }
            }
        }
    }

    fun navigateTo(route: KaraokeRoute) {
        if (_currentRoute.value == route) return
        _backStack.value = (_backStack.value + _currentRoute.value).takeLast(12)
        _currentRoute.value = route
    }

    fun navigateBack(): Boolean {
        val stack = _backStack.value
        return if (stack.isNotEmpty()) {
            _currentRoute.value = stack.last()
            _backStack.value = stack.dropLast(1)
            true
        } else if (_currentRoute.value != KaraokeRoute.DASHBOARD) {
            _currentRoute.value = KaraokeRoute.DASHBOARD
            true
        } else {
            false
        }
    }

    fun openSearchWith(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank()) {
            _recentSearches.value = (listOf(query.trim()) + _recentSearches.value).distinct().take(6)
        }
        navigateTo(KaraokeRoute.SEARCH)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        _recentSearches.value = (listOf(clean) + _recentSearches.value).distinct().take(6)
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
        navigateTo(KaraokeRoute.LIBRARY)
    }

    fun setLibraryCategoryFilter(category: String?) {
        _selectedCategory.value = category
    }

    fun toggleFullscreen() {
        _isFullscreen.value = !_isFullscreen.value
    }

    fun setFullscreen(enabled: Boolean) {
        _isFullscreen.value = enabled
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearAudioError() {
        audioEngine.clearError()
    }

    private fun showToast(msg: String) {
        _statusMessage.value = msg
    }

    fun playSong(song: SongEntity, openPlayer: Boolean = false) {
        autoCutTriggeredForSongId = null
        _cutCountdownSec.value = null
        _currentSong.value = song
        audioEngine.loadAndPlay(song, autoStart = true)
        viewModelScope.launch {
            repo.recordPlay(song)
        }
        if (openPlayer) {
            navigateTo(KaraokeRoute.PLAYER)
        }
    }

    /**
     * Cuts the current track (either smoothly fading out over autoCutFadeSec or instant hard cut)
     * and seamlessly launches the next song in queue!
     */
    fun cutSongNow(smoothFade: Boolean = true, requestedByLabel: String? = null) {
        val fadeMs = if (smoothFade) settings.value.autoCutFadeSec.coerceAtLeast(1) * 1000L else 0L
        _cutCountdownSec.value = null
        val notice = buildString {
            append(if (smoothFade) "เฟดเสียงตัดเพลง" else "สั่งตัดเพลงทันที")
            if (!requestedByLabel.isNullOrBlank()) append(" โดย $requestedByLabel")
        }
        showToast(notice)
        audioEngine.cutWithFade(fadeMs) {
            viewModelScope.launch {
                playNext()
            }
        }
    }

    fun cutAndPlaySong(song: SongEntity, smoothFade: Boolean = true) {
        val fadeMs = if (smoothFade) settings.value.autoCutFadeSec.coerceAtLeast(1) * 1000L else 0L
        _cutCountdownSec.value = null
        showToast("ตัดเข้าเพลง \"${song.title}\" ทันที...")
        audioEngine.cutWithFade(fadeMs) {
            viewModelScope.launch {
                playSong(song)
            }
        }
    }

    fun togglePlayPause() {
        val active = _currentSong.value
        if (active == null) {
            val first = queueEntries.value.firstOrNull()?.song ?: allSongs.value.firstOrNull()
            if (first != null) {
                playSong(first)
            } else {
                showToast("ยังไม่มีเพลงในคลัง กรุณานำเข้าหรือเพิ่มเพลงก่อน")
            }
            return
        }
        // If audio hasn't loaded this song yet (e.g. cold start preview), start it
        if (!isPlaying.value && positionMs.value == 0L) {
            audioEngine.loadAndPlay(active, autoStart = true)
            viewModelScope.launch { repo.recordPlay(active) }
        } else {
            audioEngine.togglePlayPause()
        }
    }

    fun playNext() {
        val queue = queueEntries.value
        if (queue.isNotEmpty()) {
            val nextEntry = queue.first()
            viewModelScope.launch {
                repo.removeQueueItem(nextEntry.queueItem.id)
                playSong(nextEntry.song)
            }
            return
        }
        val songs = allSongs.value
        if (songs.isEmpty()) return
        val idx = songs.indexOfFirst { it.id == _currentSong.value?.id }
        val next = songs[(idx + 1) % songs.size]
        playSong(next)
    }

    fun playPrevious() {
        val songs = allSongs.value
        if (songs.isEmpty()) return
        if (positionMs.value > 5000L) {
            audioEngine.seekTo(0L)
            return
        }
        val idx = songs.indexOfFirst { it.id == _currentSong.value?.id }
        val prevIdx = if (idx <= 0) songs.lastIndex else idx - 1
        playSong(songs[prevIdx])
    }

    fun seekTo(ms: Long) = audioEngine.seekTo(ms)

    fun syncVideoState(posMs: Long, durMs: Long, playing: Boolean) {
        audioEngine.syncVideoProgress(posMs, durMs, playing)
    }

    fun enqueueSong(song: SongEntity, requestedBy: String = "Host Console") {
        viewModelScope.launch {
            repo.enqueueSong(song.id, requestedBy)
            showToast("เพิ่ม \"${song.title}\" เข้าคิวแล้ว ($requestedBy)")
        }
    }

    fun enqueuePriorityTop(song: SongEntity, requestedBy: String = "VIP แทรกคิว") {
        viewModelScope.launch {
            repo.enqueueSongAtTop(song.id, requestedBy)
            showToast("แทรก \"${song.title}\" ขึ้นคิวอันดับ #1 แล้ว!")
        }
    }

    fun moveQueueToTop(queueItemId: Long) {
        viewModelScope.launch {
            repo.moveQueueItemToTop(queueItemId)
            showToast("ดันเพลงขึ้นคิวอันดับ #1 แล้ว")
        }
    }

    fun removeFromQueue(queueItemId: Long) {
        viewModelScope.launch {
            repo.removeQueueItem(queueItemId)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            repo.moveQueueItem(fromIndex, toIndex)
        }
    }

    fun clearQueue() {
        viewModelScope.launch {
            repo.clearQueue()
            showToast("ล้างคิวเพลงเรียบร้อย")
        }
    }

    fun toggleFavorite(song: SongEntity) {
        viewModelScope.launch {
            repo.toggleFavorite(song)
            val refreshed = song.copy(isFavorite = !song.isFavorite)
            if (_currentSong.value?.id == song.id) _currentSong.value = refreshed
            showToast(if (refreshed.isFavorite) "บันทึกในรายการโปรดแล้ว" else "นำออกจากรายการโปรดแล้ว")
        }
    }

    fun updateMixer(transform: (MixerStateEntity) -> MixerStateEntity) {
        val updated = transform(mixerState.value)
        audioEngine.applyMixer(updated)
        viewModelScope.launch {
            repo.saveMixer(updated)
        }
    }

    fun applyMixerPreset(presetName: String) {
        val preset = MixerPresets.forName(presetName, mixerState.value)
        audioEngine.applyMixer(preset)
        viewModelScope.launch {
            repo.saveMixer(preset)
            showToast("ใช้งาน Preset: $presetName")
        }
    }

    fun toggleVocalGuide() {
        val next = !vocalGuide.value
        audioEngine.setVocalGuide(next)
        viewModelScope.launch {
            repo.saveSettings(settings.value.copy(vocalGuideEnabled = next))
        }
    }

    fun setMicMonitoring(enabled: Boolean) {
        val ok = audioEngine.setMicMonitoringEnabled(enabled)
        if (!ok) {
            showToast("ไม่สามารถเปิดใช้งานไมค์ได้ในขณะนี้")
        } else {
            showToast(if (enabled) "เปิดรับสัญญาณไมค์สดแล้ว" else "ปิดการรับสัญญาณไมค์แล้ว")
        }
    }

    fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        viewModelScope.launch {
            val updated = transform(settings.value)
            repo.saveSettings(updated)
            audioEngine.setVocalGuide(updated.vocalGuideEnabled)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repo.clearHistory()
            showToast("ล้างประวัติการเล่นแล้ว")
        }
    }

    fun addManualSong(
        code: String,
        title: String,
        artist: String,
        category: String,
        durationSec: Int,
        key: String,
        lyrics: String
    ) {
        if (title.isBlank()) {
            showToast("กรุณากรอกชื่อเพลง")
            return
        }
        viewModelScope.launch {
            val finalCode = if (code.isBlank()) "CJ-${(200..999).random()}" else code.trim().uppercase()
            val cover = (title.hashCode().let { if (it < 0) -it else it }) % 3
            repo.addSong(
                SongEntity(
                    code = finalCode,
                    title = title.trim(),
                    artist = artist.trim().ifEmpty { "ไม่ระบุศิลปิน" },
                    category = category,
                    durationSec = durationSec.coerceIn(30, 1200),
                    musicalKey = key.ifBlank { "C" },
                    coverVariant = cover,
                    isDemo = true,
                    lyrics = lyrics.trim().ifEmpty { "0|♪ $title — $artist ♪\n10|พร้อมร้องคาราโอเกะได้เลย!" }
                )
            )
            showToast("เพิ่มเพลง \"$title\" ($finalCode) สำเร็จ")
        }
    }

    fun updateSong(song: SongEntity) {
        viewModelScope.launch {
            repo.updateSong(song)
            if (_currentSong.value?.id == song.id) _currentSong.value = song
            showToast("บันทึกการแก้ไข \"${song.title}\" แล้ว")
        }
    }

    fun deleteSong(song: SongEntity) {
        viewModelScope.launch {
            repo.deleteSong(song)
            if (_currentSong.value?.id == song.id) {
                audioEngine.pause()
                _currentSong.value = allSongs.value.firstOrNull { it.id != song.id }
            }
            showToast("ลบเพลง \"${song.title}\" แล้ว")
        }
    }

    fun importLocalMediaUri(uri: Uri) {
        val ctx = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                try {
                    ctx.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                    // Some providers grant temporary read access only
                }

                val mime = ctx.contentResolver.getType(uri).orEmpty()
                val isVideo = mime.startsWith("video/")

                var displayName = "ไฟล์เพลงนำเข้า"
                ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val name = c.getString(0)
                        if (!name.isNullOrBlank()) displayName = name.substringBeforeLast(".")
                    }
                }

                var artist = "Local Media"
                var durationSec = 210
                val mmr = MediaMetadataRetriever()
                try {
                    mmr.setDataSource(ctx, uri)
                    val metaTitle = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    val metaArtist = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    val metaDur = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                    if (!metaTitle.isNullOrBlank()) displayName = metaTitle
                    if (!metaArtist.isNullOrBlank()) artist = metaArtist
                    if (metaDur != null && metaDur > 1000L) durationSec = (metaDur / 1000L).toInt()
                } catch (_: Exception) {
                } finally {
                    try { mmr.release() } catch (_: Exception) { }
                }

                val entity = buildMediaSongEntity(ctx, uri, existingCount = allSongs.value.size)
                val newId = repo.addSong(entity)
                withContext(Dispatchers.Main) {
                    showToast("นำเข้า \"${entity.title}\" สำเร็จ!")
                    playSong(entity.copy(id = newId))
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showToast("นำเข้าไฟล์ไม่สำเร็จ: ${e.message ?: "Unknown error"}")
                }
            }
        }
    }

    fun importLocalMediaUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val ctx = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            val existingUris = allSongs.value.mapNotNull { it.sourceUri }.toMutableSet()
            var importedCount = 0
            var firstAdded: SongEntity? = null
            var baseCount = allSongs.value.size
            for (uri in uris) {
                if (existingUris.contains(uri.toString())) continue
                try {
                    val entity = buildMediaSongEntity(ctx, uri, existingCount = baseCount + importedCount)
                    val newId = repo.addSong(entity)
                    existingUris.add(uri.toString())
                    if (firstAdded == null) firstAdded = entity.copy(id = newId)
                    importedCount++
                } catch (_: Exception) { }
            }
            withContext(Dispatchers.Main) {
                if (importedCount > 0) {
                    showToast("นำเข้าไฟล์เพลง/วิดีโอสำเร็จ $importedCount รายการ!")
                    if (uris.size == 1 && firstAdded != null) playSong(firstAdded)
                } else {
                    showToast("ไม่พบไฟล์ใหม่ (ไฟล์อาจถูกนำเข้าไว้แล้ว)")
                }
            }
        }
    }

    fun scanKaraokeFolder(treeUri: Uri) {
        val ctx = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                try {
                    ctx.contentResolver.takePersistableUriPermission(
                        treeUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) { }

                val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
                val existingUris = allSongs.value.mapNotNull { it.sourceUri }.toMutableSet()
                val discovered = mutableListOf<Pair<Uri, String?>>() // Pair(uri, categoryHint)
                val audioVideoExts = setOf(
                    "mp3", "m4a", "wav", "ogg", "flac", "aac", "wma",
                    "mp4", "mkv", "webm", "mov", "avi", "3gp"
                )
                val knownCategories = listOf(
                    "ลูกทุ่ง", "หมอลำ", "สตริง", "เพื่อชีวิต", "ป๊อป", "ร็อก", "แจ๊ส", "สากล"
                )

                fun detectCategoryHint(folderName: String): String? {
                    val lower = folderName.lowercase()
                    return knownCategories.firstOrNull { folderName.contains(it) } ?: when {
                        lower.contains("lukthung") -> "ลูกทุ่ง"
                        lower.contains("morlam") -> "หมอลำ"
                        lower.contains("rock") -> "ร็อก"
                        lower.contains("pop") -> "ป๊อป"
                        lower.contains("jazz") -> "แจ๊ส"
                        lower.contains("inter") || lower.contains("eng") -> "สากล"
                        lower.contains("string") -> "สตริง"
                        else -> null
                    }
                }

                // BFS recursive scan across subfolders on USB/OTG/SD/internal storage (max 500 tracks safety cap)
                val queue = ArrayDeque<Pair<String, String?>>()
                queue.add(rootDocId to detectCategoryHint(rootDocId.substringAfterLast('/')))
                val visitedFolders = mutableSetOf<String>()

                while (queue.isNotEmpty() && discovered.size < 500) {
                    val (folderDocId, currentHint) = queue.removeFirst()
                    if (!visitedFolders.add(folderDocId)) continue
                    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, folderDocId)
                    try {
                        ctx.contentResolver.query(
                            childrenUri,
                            arrayOf(
                                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                                DocumentsContract.Document.COLUMN_MIME_TYPE
                            ),
                            null,
                            null,
                            null
                        )?.use { cursor ->
                            while (cursor.moveToNext() && discovered.size < 500) {
                                val docId = cursor.getString(0) ?: continue
                                val name = cursor.getString(1).orEmpty()
                                val mime = cursor.getString(2).orEmpty()
                                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                                    queue.add(docId to (detectCategoryHint(name) ?: currentHint))
                                } else {
                                    val ext = name.substringAfterLast('.', "").lowercase()
                                    val isMedia = mime.startsWith("audio/") ||
                                        mime.startsWith("video/") ||
                                        ext in audioVideoExts
                                    if (isMedia) {
                                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                                        if (!existingUris.contains(docUri.toString())) {
                                            discovered.add(docUri to currentHint)
                                        }
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {
                        // Skip unreadable subfolder cleanly
                    }
                }

                var added = 0
                val baseCount = allSongs.value.size
                for ((docUri, catHint) in discovered) {
                    try {
                        val entity = buildMediaSongEntity(
                            ctx = ctx,
                            uri = docUri,
                            existingCount = baseCount + added,
                            categoryHint = catHint
                        )
                        repo.addSong(entity)
                        existingUris.add(docUri.toString())
                        added++
                    } catch (_: Exception) { }
                }

                withContext(Dispatchers.Main) {
                    if (added > 0) {
                        showToast("สแกน USB/โฟลเดอร์สำเร็จ! เพิ่มเพลงจริง $added เพลงเข้าระบบแล้ว")
                    } else {
                        showToast("ไม่พบไฟล์เสียง/วิดีโอใหม่ใน USB หรือโฟลเดอร์ที่เลือก")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showToast("สแกน USB/โฟลเดอร์ไม่สำเร็จ: ${e.message ?: "กรุณาตรวจสอบว่าเสียบ USB อยู่"}")
                }
            }
        }
    }

    private fun buildMediaSongEntity(
        ctx: Application,
        uri: Uri,
        existingCount: Int,
        categoryHint: String? = null
    ): SongEntity {
        try {
            ctx.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) { }

        var rawFileName = ""
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                rawFileName = c.getString(0).orEmpty()
            }
        }
        val ext = rawFileName.substringAfterLast('.', "").lowercase()
        val mime = ctx.contentResolver.getType(uri).orEmpty()
        val isVideo = mime.startsWith("video/") || ext in setOf("mp4", "mkv", "webm", "mov", "avi", "3gp")

        var displayName = if (rawFileName.isNotBlank()) rawFileName.substringBeforeLast(".") else "ไฟล์เพลงนำเข้า"
        var artist = if (categoryHint != null) "USB • $categoryHint" else "USB / Local Media"
        var durationSec = 210
        val mmr = MediaMetadataRetriever()
        try {
            mmr.setDataSource(ctx, uri)
            val metaTitle = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val metaArtist = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val metaDur = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            if (!metaTitle.isNullOrBlank()) displayName = metaTitle
            if (!metaArtist.isNullOrBlank()) artist = metaArtist
            if (metaDur != null && metaDur > 1000L) durationSec = (metaDur / 1000L).toInt()
        } catch (_: Exception) {
        } finally {
            try { mmr.release() } catch (_: Exception) { }
        }

        val code = "USB-${100 + ((existingCount + 1) % 900)}"
        return SongEntity(
            code = code,
            title = displayName,
            artist = artist,
            category = categoryHint ?: "ไฟล์นำเข้า",
            durationSec = durationSec,
            coverVariant = if (isVideo) 1 else 2,
            sourceUri = uri.toString(),
            isVideo = isVideo,
            isDemo = false,
            lyrics = "0|♪ กำลังเล่นไฟล์จริงจาก USB/เครื่อง: $displayName ♪\n8|ปรับ EQ, Echo, Reverb, Pitch และ Tempo ได้ใน Audio Mixer"
        )
    }

    fun buildBackupText(): String {
        val sb = StringBuilder()
        sb.appendLine("=== ช่างโจ ช่างโจโจ้โกโกบา KARAOKE PRO — Backup ===")
        sb.appendLine("Room: ${settings.value.roomCode} (${settings.value.roomName})")
        sb.appendLine("Total Songs: ${allSongs.value.size} | Queue: ${queueEntries.value.size}")
        sb.appendLine()
        allSongs.value.forEach { s ->
            val src = if (s.isDemo) "DEMO" else "LOCAL"
            sb.appendLine("${s.code}\t${s.title}\t${s.artist}\t${s.category}\t${s.durationSec}s\t[$src]")
        }
        return sb.toString()
    }

    fun regenerateRoomCode() {
        viewModelScope.launch {
            val updated = repo.regenerateRoomCode(settings.value)
            showToast("สร้างรหัสห้องใหม่: ${updated.roomCode}")
        }
    }

    fun addDemoGuest(deviceName: String) {
        viewModelScope.launch {
            val label = deviceName.ifBlank { "มือถือแขก #${(10..99).random()} (Demo)" }
            repo.addDemoGuestDevice(label, "Guest Remote • Demo")
            showToast("เชื่อมต่อ $label แล้ว (โหมด Demo Local)")
        }
    }

    fun removeGuestDevice(id: Long) {
        viewModelScope.launch {
            repo.removeGuestDevice(id)
        }
    }

    fun decodeQrImage(uri: Uri, onDecoded: (String?) -> Unit) {
        val ctx = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            val result = try {
                ctx.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    bmp?.let { QrCodeUtil.decodeQrFromBitmap(it) }
                }
            } catch (_: Exception) {
                null
            }
            withContext(Dispatchers.Main) {
                onDecoded(result)
            }
        }
    }

    fun updateOnlineQuery(q: String) {
        _onlineQuery.value = q
    }

    fun searchOnlineMusic(query: String) {
        val clean = query.trim().ifEmpty { "instrumental karaoke" }
        _onlineQuery.value = query
        _onlineLoading.value = true
        _onlineError.value = null
        viewModelScope.launch {
            val res = OnlineMusicService.searchInternetArchive(clean)
            _onlineLoading.value = false
            res.onSuccess { list ->
                _onlineResults.value = list
                if (list.isEmpty()) {
                    _onlineError.value = "ไม่พบเพลงฟรีที่ตรงกับ \"$clean\" ลองคำอื่นหรือกดเปิดค้นหาคาราโอเกะบน YouTube"
                }
            }.onFailure { err ->
                _onlineResults.value = emptyList()
                _onlineError.value = err.message ?: "ไม่สามารถเชื่อมต่อคลังเพลงออนไลน์ได้ กรุณาตรวจเช็กอินเทอร์เน็ต"
            }
        }
    }

    fun addOnlineTrack(item: OnlineTrackItem, autoPlay: Boolean) {
        if (_resolvingTrackId.value != null) return
        _resolvingTrackId.value = item.identifier
        viewModelScope.launch {
            val res = OnlineMusicService.resolvePlayableAudio(item.identifier)
            _resolvingTrackId.value = null
            res.onSuccess { resolved ->
                val existing = allSongs.value.firstOrNull { it.sourceUri == resolved.streamUrl }
                if (existing != null) {
                    if (autoPlay) {
                        playSong(existing, openPlayer = true)
                    } else {
                        enqueueSong(existing, "Online Free")
                    }
                    return@onSuccess
                }
                val code = "WEB-${100 + ((allSongs.value.size + 1) % 900)}"
                val entity = SongEntity(
                    code = code,
                    title = item.title,
                    artist = "${item.artist} • ${item.sourceName}",
                    category = item.categoryHint,
                    durationSec = resolved.durationSec,
                    coverVariant = 1,
                    sourceUri = resolved.streamUrl,
                    isVideo = false,
                    isDemo = false,
                    lyrics = "0|♪ สตรีมเพลงฟรีออนไลน์: ${item.title} ♪\n8|ศิลปิน/แหล่งที่มา: ${item.artist} (${item.sourceName})\n16|ปรับ EQ, Echo, Reverb และ Pitch ได้ใน Audio Mixer"
                )
                val newId = repo.addSong(entity)
                val saved = entity.copy(id = newId)
                if (autoPlay) {
                    showToast("กำลังสตรีม \"${saved.title}\"...")
                    playSong(saved, openPlayer = true)
                } else {
                    repo.enqueueSong(newId, "Online Free")
                    showToast("เพิ่ม \"${saved.title}\" ($code) เข้าคิวและคลังแล้ว")
                }
            }.onFailure { err ->
                showToast(err.message ?: "ไม่สามารถดึงลิงก์ไฟล์เสียงได้")
            }
        }
    }

    fun addDirectStreamUrl(
        title: String,
        artist: String,
        category: String,
        url: String,
        isVideo: Boolean,
        autoPlay: Boolean
    ) {
        val cleanUrl = url.trim()
        if (!OnlineMusicService.isValidHttpUrl(cleanUrl)) {
            showToast("กรุณากรอกลิงก์ที่ขึ้นต้นด้วย http:// หรือ https://")
            return
        }
        val finalTitle = title.trim().ifEmpty {
            cleanUrl.substringAfterLast('/').substringBefore('?').substringBeforeLast('.').ifBlank { "เพลงสตรีมออนไลน์" }
        }
        val finalArtist = artist.trim().ifEmpty { "Online Stream" }
        viewModelScope.launch {
            val code = "URL-${100 + ((allSongs.value.size + 1) % 900)}"
            val entity = SongEntity(
                code = code,
                title = finalTitle,
                artist = finalArtist,
                category = category,
                durationSec = 240,
                coverVariant = if (isVideo) 1 else 0,
                sourceUri = cleanUrl,
                isVideo = isVideo,
                isDemo = false,
                lyrics = "0|♪ กำลังสตรีมจากลิงก์ออนไลน์: $finalTitle ♪\n8|ปรับ EQ, Echo, Reverb, Pitch และ Tempo ได้ทันที"
            )
            val newId = repo.addSong(entity)
            val saved = entity.copy(id = newId)
            if (autoPlay) {
                showToast("กำลังเล่นสตรีม \"$finalTitle\"...")
                playSong(saved, openPlayer = true)
            } else {
                showToast("บันทึก \"$finalTitle\" ($code) ลงคลังเพลงแล้ว")
            }
        }
    }

    fun resetDemoDatabase() {
        viewModelScope.launch {
            audioEngine.pause()
            repo.resetDemoDatabase()
            val refreshed = repo.allSongs.first()
            _currentSong.value = refreshed.firstOrNull()
            showToast("รีเซ็ตฐานข้อมูล Demo เรียบร้อยแล้ว")
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
