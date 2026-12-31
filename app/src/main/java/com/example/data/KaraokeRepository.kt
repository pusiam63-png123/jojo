package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

class KaraokeRepository(private val dao: KaraokeDao) {
    val allSongs: Flow<List<SongEntity>> = dao.observeAllSongs()
    val queueItems: Flow<List<QueueItemEntity>> = dao.observeQueue()
    val historyItems: Flow<List<HistoryItemEntity>> = dao.observeHistory()
    val mixerState: Flow<MixerStateEntity> = dao.observeMixerState().map { it ?: MixerStateEntity() }
    val connectedDevices: Flow<List<ConnectedDeviceEntity>> = dao.observeDevices()
    val settings: Flow<AppSettingsEntity> = dao.observeSettings().map { it ?: AppSettingsEntity() }

    suspend fun ensureSeeded() {
        if (dao.getSongCount() == 0) {
            val seed = SeedCatalog.buildInitialSongs()
            dao.resetAllDemoData(seed)
            // Seed initial starter queue with 3 songs for immediate testing
            val all = dao.getSongById(1)
            val seededSongs = SeedCatalog.buildInitialSongs()
            // Query inserted songs safely via ids? Let's enqueue after reading count cleanly
            if (all != null) {
                dao.insertQueueItem(QueueItemEntity(songId = 2L, position = 0, requestedBy = "โต๊ะ VIP 1"))
                dao.insertQueueItem(QueueItemEntity(songId = 3L, position = 1, requestedBy = "ช่างโจ"))
                dao.insertQueueItem(QueueItemEntity(songId = 5L, position = 2, requestedBy = "โต๊ะ VIP 2"))
                dao.insertHistory(
                    HistoryItemEntity(
                        songId = 1L,
                        title = seededSongs.first().title,
                        artist = seededSongs.first().artist,
                        code = seededSongs.first().code,
                        playedAt = System.currentTimeMillis() - 180_000L,
                        singerName = "ช่างโจ VIP"
                    )
                )
            }
            dao.insertDevice(
                ConnectedDeviceEntity(
                    deviceName = "ตัวอย่างมือถือแขก (Demo)",
                    platform = "Mobile Remote",
                    status = "พร้อมรับคิว (Demo)",
                    isHost = false
                )
            )
        }
    }

    suspend fun addSong(song: SongEntity): Long = dao.insertSong(song)

    suspend fun updateSong(song: SongEntity) = dao.updateSong(song)

    suspend fun deleteSong(song: SongEntity) {
        dao.deleteQueueItemsBySong(song.id)
        dao.deleteSong(song)
    }

    suspend fun toggleFavorite(song: SongEntity) {
        dao.setFavorite(song.id, !song.isFavorite)
    }

    suspend fun recordPlay(song: SongEntity, singerName: String = "ช่างโจ VIP") {
        dao.incrementPlayCount(song.id)
        dao.insertHistory(
            HistoryItemEntity(
                songId = song.id,
                title = song.title,
                artist = song.artist,
                code = song.code,
                playedAt = System.currentTimeMillis(),
                singerName = singerName
            )
        )
    }

    suspend fun enqueueSong(songId: Long, requestedBy: String = "Host Console") {
        val current = dao.getQueueSnapshot()
        val nextPos = (current.maxOfOrNull { it.position } ?: -1) + 1
        dao.insertQueueItem(
            QueueItemEntity(
                songId = songId,
                position = nextPos,
                requestedBy = requestedBy
            )
        )
    }

    suspend fun enqueueSongAtTop(songId: Long, requestedBy: String = "VIP Priority") {
        val current = dao.getQueueSnapshot().toMutableList()
        val shifted = current.mapIndexed { idx, item -> item.copy(position = idx + 1) }
        if (shifted.isNotEmpty()) {
            dao.updateQueueItems(shifted)
        }
        dao.insertQueueItem(
            QueueItemEntity(
                songId = songId,
                position = 0,
                requestedBy = requestedBy
            )
        )
    }

    suspend fun moveQueueItemToTop(queueItemId: Long) {
        val current = dao.getQueueSnapshot().toMutableList()
        val idx = current.indexOfFirst { it.id == queueItemId }
        if (idx <= 0) return
        val item = current.removeAt(idx)
        current.add(0, item)
        val reindexed = current.mapIndexed { i, q -> q.copy(position = i) }
        dao.updateQueueItems(reindexed)
    }

    suspend fun removeQueueItem(queueItemId: Long) {
        dao.deleteQueueItem(queueItemId)
    }

    suspend fun clearQueue() = dao.clearQueue()

    suspend fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val current = dao.getQueueSnapshot().toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        val reindexed = current.mapIndexed { idx, q -> q.copy(position = idx) }
        dao.updateQueueItems(reindexed)
    }

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun saveMixer(state: MixerStateEntity) = dao.saveMixerState(state)

    suspend fun saveSettings(settings: AppSettingsEntity) = dao.saveSettings(settings)

    suspend fun regenerateRoomCode(current: AppSettingsEntity): AppSettingsEntity {
        val digits = Random.nextInt(1000, 9999)
        val updated = current.copy(roomCode = "CJ-$digits")
        dao.saveSettings(updated)
        return updated
    }

    suspend fun addDemoGuestDevice(name: String, platform: String) {
        dao.insertDevice(
            ConnectedDeviceEntity(
                deviceName = name,
                platform = platform,
                status = "เชื่อมต่อแล้ว",
                isHost = false
            )
        )
    }

    suspend fun removeGuestDevice(id: Long) {
        dao.removeDevice(id)
    }

    suspend fun resetDemoDatabase() {
        dao.resetAllDemoData(SeedCatalog.buildInitialSongs())
    }
}
