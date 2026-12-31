package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KaraokeDao {
    // Songs
    @Query("SELECT * FROM songs ORDER BY code ASC")
    fun observeAllSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE id = :id LIMIT 1")
    suspend fun getSongById(id: Long): SongEntity?

    @Query("SELECT COUNT(*) FROM songs")
    suspend fun getSongCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<SongEntity>)

    @Update
    suspend fun updateSong(song: SongEntity)

    @Delete
    suspend fun deleteSong(song: SongEntity)

    @Query("UPDATE songs SET isFavorite = :favorite WHERE id = :songId")
    suspend fun setFavorite(songId: Long, favorite: Boolean)

    @Query("UPDATE songs SET playCount = playCount + 1 WHERE id = :songId")
    suspend fun incrementPlayCount(songId: Long)

    @Query("DELETE FROM songs")
    suspend fun deleteAllSongs()

    // Queue
    @Query("SELECT * FROM queue_items ORDER BY position ASC, id ASC")
    fun observeQueue(): Flow<List<QueueItemEntity>>

    @Query("SELECT * FROM queue_items ORDER BY position ASC, id ASC")
    suspend fun getQueueSnapshot(): List<QueueItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItem(item: QueueItemEntity): Long

    @Update
    suspend fun updateQueueItems(items: List<QueueItemEntity>)

    @Query("DELETE FROM queue_items WHERE id = :queueItemId")
    suspend fun deleteQueueItem(queueItemId: Long)

    @Query("DELETE FROM queue_items WHERE songId = :songId")
    suspend fun deleteQueueItemsBySong(songId: Long)

    @Query("DELETE FROM queue_items")
    suspend fun clearQueue()

    // History
    @Query("SELECT * FROM history_items ORDER BY playedAt DESC LIMIT 100")
    fun observeHistory(): Flow<List<HistoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: HistoryItemEntity)

    @Query("DELETE FROM history_items")
    suspend fun clearHistory()

    // Mixer
    @Query("SELECT * FROM mixer_state WHERE id = 1 LIMIT 1")
    fun observeMixerState(): Flow<MixerStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMixerState(state: MixerStateEntity)

    // Connected Devices
    @Query("SELECT * FROM connected_devices ORDER BY isHost DESC, connectedAt DESC")
    fun observeDevices(): Flow<List<ConnectedDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: ConnectedDeviceEntity): Long

    @Query("DELETE FROM connected_devices WHERE id = :id AND isHost = 0")
    suspend fun removeDevice(id: Long)

    @Query("DELETE FROM connected_devices")
    suspend fun clearDevices()

    // Settings
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)

    @Transaction
    suspend fun resetAllDemoData(seedSongs: List<SongEntity>) {
        deleteAllSongs()
        clearQueue()
        clearHistory()
        clearDevices()
        insertSongs(seedSongs)
        saveMixerState(MixerStateEntity())
        saveSettings(AppSettingsEntity())
        insertDevice(
            ConnectedDeviceEntity(
                deviceName = "เครื่องหลัก (Console นี้)",
                platform = "Android Host",
                status = "ออนไลน์",
                isHost = true
            )
        )
    }
}
