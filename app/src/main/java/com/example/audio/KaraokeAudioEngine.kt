package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.PlaybackParams
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.net.Uri
import android.os.Build
import com.example.data.MixerStateEntity
import com.example.data.SongEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Dual-mode real Android Audio Engine:
 * 1) Real MediaPlayer + Equalizer + BassBoost + PresetReverb + PlaybackParams for imported audio files.
 * 2) Real-time PCM AudioTrack synthesizer with live EQ, Echo/Delay ring buffer, Reverb taps,
 *    stereo balance, pitch shift, and tempo control for built-in demo karaoke tracks.
 * 3) Optional live AudioRecord microphone RMS amplitude metering (requires RECORD_AUDIO grant).
 */
class KaraokeAudioEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var mediaPlayer: MediaPlayer? = null
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var presetReverb: PresetReverb? = null

    private var synthJob: Job? = null
    private var progressJob: Job? = null
    private var micJob: Job? = null
    private var fadeJob: Job? = null
    private var audioRecord: AudioRecord? = null

    @Volatile
    private var fadeMultiplier: Float = 1.0f

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> pause()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pause()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                fadeMultiplier = 0.35f
                mediaPlayer?.let { try { applyMixerToMediaPlayer(it) } catch (_: Exception) {} }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                fadeMultiplier = 1.0f
                mediaPlayer?.let { try { applyMixerToMediaPlayer(it) } catch (_: Exception) {} }
            }
        }
    }

    private var currentSong: SongEntity? = null
    private var currentMixer: MixerStateEntity = MixerStateEntity()
    private var onTrackComplete: (() -> Unit)? = null

    private val _isFadingOut = MutableStateFlow(false)
    val isFadingOut: StateFlow<Boolean> = _isFadingOut.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _vuLeft = MutableStateFlow(0f)
    val vuLeft: StateFlow<Float> = _vuLeft.asStateFlow()

    private val _vuRight = MutableStateFlow(0f)
    val vuRight: StateFlow<Float> = _vuRight.asStateFlow()

    private val _micLevel = MutableStateFlow(0f)
    val micLevel: StateFlow<Float> = _micLevel.asStateFlow()

    private val _micActive = MutableStateFlow(false)
    val micActive: StateFlow<Boolean> = _micActive.asStateFlow()

    private val _vocalGuide = MutableStateFlow(true)
    val vocalGuide: StateFlow<Boolean> = _vocalGuide.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    fun setOnTrackCompleteListener(listener: () -> Unit) {
        onTrackComplete = listener
    }

    fun setVocalGuide(enabled: Boolean) {
        _vocalGuide.value = enabled
    }

    fun clearError() {
        _lastError.value = null
    }

    private fun requestAudioFocus(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setOnAudioFocusChangeListener(focusListener)
                    .build()
                focusRequest = req
                audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            } else {
                @Suppress("DEPRECATION")
                audioManager.requestAudioFocus(
                    focusListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            }
        } catch (_: Exception) {
            true
        }
    }

    private fun abandonAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
                focusRequest = null
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(focusListener)
            }
        } catch (_: Exception) { }
    }

    fun loadAndPlay(song: SongEntity, autoStart: Boolean = true) {
        stopPlaybackInternal()
        fadeMultiplier = 1.0f
        _isFadingOut.value = false
        currentSong = song
        _positionMs.value = 0L
        _durationMs.value = song.durationSec * 1000L
        if (autoStart) requestAudioFocus()

        if (song.sourceUri != null && !song.isVideo) {
            startMediaPlayerFile(song, autoStart)
        } else if (song.sourceUri != null && song.isVideo) {
            // VideoView in KaraokePlayerScreen renders video directly; track position synced externally
            _isPlaying.value = autoStart
            startProgressTicker()
        } else {
            // Built-in Demo Synth Karaoke Accompaniment Track via AudioTrack
            if (autoStart) {
                startSynthTrack(song, startPosMs = 0L)
            } else {
                _isPlaying.value = false
            }
        }
    }

    private fun startMediaPlayerFile(song: SongEntity, autoStart: Boolean) {
        try {
            val rawSource = song.sourceUri.orEmpty()
            val isRemoteStream = rawSource.startsWith("http://", ignoreCase = true) ||
                rawSource.startsWith("https://", ignoreCase = true)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (isRemoteStream) {
                    _isBuffering.value = true
                    setDataSource(rawSource)
                } else {
                    _isBuffering.value = false
                    setDataSource(context, Uri.parse(rawSource))
                }
                setOnInfoListener { _, what, _ ->
                    when (what) {
                        MediaPlayer.MEDIA_INFO_BUFFERING_START -> _isBuffering.value = true
                        MediaPlayer.MEDIA_INFO_BUFFERING_END -> _isBuffering.value = false
                    }
                    false
                }
                setOnPreparedListener { player ->
                    _isBuffering.value = false
                    val dur = player.duration.toLong()
                    _durationMs.value = if (dur > 1000L) dur else (song.durationSec * 1000L).coerceAtLeast(1000L)
                    attachEffects(player.audioSessionId)
                    applyMixerToMediaPlayer(player)
                    if (autoStart) {
                        player.start()
                        _isPlaying.value = true
                        startProgressTicker()
                    }
                }
                setOnCompletionListener {
                    _isBuffering.value = false
                    _isPlaying.value = false
                    _vuLeft.value = 0f
                    _vuRight.value = 0f
                    onTrackComplete?.invoke()
                }
                setOnErrorListener { _, what, extra ->
                    _isBuffering.value = false
                    _lastError.value = if (isRemoteStream) {
                        "สตรีมออนไลน์ไม่สำเร็จ กรุณาลองเพลงอื่นหรือตรวจอินเทอร์เน็ต ($what/$extra)"
                    } else {
                        "ไม่สามารถเล่นไฟล์เสียงนี้ได้ ($what/$extra)"
                    }
                    _isPlaying.value = false
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _isBuffering.value = false
            _lastError.value = "เปิดไฟล์ไม่สำเร็จ: ${e.message ?: "Unknown error"}"
            _isPlaying.value = false
        }
    }

    private fun attachEffects(sessionId: Int) {
        releaseEffects()
        try {
            equalizer = Equalizer(0, sessionId).apply { enabled = true }
        } catch (_: Exception) {
            equalizer = null
        }
        try {
            bassBoost = BassBoost(0, sessionId).apply { enabled = true }
        } catch (_: Exception) {
            bassBoost = null
        }
        try {
            presetReverb = PresetReverb(0, sessionId).apply { enabled = true }
        } catch (_: Exception) {
            presetReverb = null
        }
    }

    fun applyMixer(state: MixerStateEntity) {
        currentMixer = state
        mediaPlayer?.let { mp ->
            try {
                applyMixerToMediaPlayer(mp)
            } catch (_: Exception) {
                // Player may not be prepared yet
            }
        }
    }

    private fun applyMixerToMediaPlayer(mp: MediaPlayer) {
        val baseGain = (currentMixer.masterVolume * currentMixer.musicVolume * fadeMultiplier).coerceIn(0f, 1f)
        val bal = currentMixer.balance.coerceIn(-1f, 1f)
        val leftGain = if (bal > 0f) baseGain * (1f - bal * 0.85f) else baseGain
        val rightGain = if (bal < 0f) baseGain * (1f + bal * 0.85f) else baseGain
        try {
            mp.setVolume(leftGain, rightGain)
        } catch (_: Exception) { }

        if (mp.isPlaying) {
            try {
                val pitchFactor = 2.0.pow(currentMixer.pitchSemitones.toDouble() / 12.0).toFloat()
                    .coerceIn(0.5f, 2.0f)
                val speed = currentMixer.tempoRate.coerceIn(0.5f, 2.0f)
                val params = PlaybackParams().setPitch(pitchFactor).setSpeed(speed)
                mp.playbackParams = params
            } catch (_: Exception) {
                // Ignore unsupported pitch/speed device errors
            }
        }

        equalizer?.let { eq ->
            try {
                val bands = eq.numberOfBands
                val range = eq.bandLevelRange
                val minLv = range[0].toFloat()
                val maxLv = range[1].toFloat()
                for (i in 0 until bands) {
                    val ratio = if (bands <= 1) 0.5f else i.toFloat() / (bands - 1).toFloat()
                    val targetNorm = when {
                        ratio < 0.34f -> currentMixer.bass
                        ratio < 0.67f -> currentMixer.mid
                        else -> currentMixer.treble
                    }
                    val level = (minLv + (maxLv - minLv) * targetNorm.coerceIn(0f, 1f)).toInt().toShort()
                    eq.setBandLevel(i.toShort(), level)
                }
            } catch (_: Exception) { }
        }

        bassBoost?.let { bb ->
            try {
                val strength = ((currentMixer.bass - 0.3f).coerceIn(0f, 0.7f) / 0.7f * 1000f).toInt().toShort()
                bb.setStrength(strength)
            } catch (_: Exception) { }
        }

        presetReverb?.let { rev ->
            try {
                val preset = when {
                    currentMixer.reverb < 0.15f -> PresetReverb.PRESET_NONE
                    currentMixer.reverb < 0.35f -> PresetReverb.PRESET_SMALLROOM
                    currentMixer.reverb < 0.55f -> PresetReverb.PRESET_MEDIUMROOM
                    currentMixer.reverb < 0.75f -> PresetReverb.PRESET_LARGEHALL
                    else -> PresetReverb.PRESET_PLATE
                }
                rev.preset = preset
            } catch (_: Exception) { }
        }
    }

    fun togglePlayPause() {
        val song = currentSong ?: return
        if (_isPlaying.value) {
            pause()
        } else {
            resume(song)
        }
    }

    fun pause() {
        _isPlaying.value = false
        abandonAudioFocus()
        mediaPlayer?.let {
            if (it.isPlaying) {
                try { it.pause() } catch (_: Exception) { }
            }
        }
        synthJob?.cancel()
        synthJob = null
        progressJob?.cancel()
        progressJob = null
        _vuLeft.value *= 0.2f
        _vuRight.value *= 0.2f
    }

    private fun resume(song: SongEntity) {
        if (song.sourceUri != null && !song.isVideo) {
            mediaPlayer?.let {
                try {
                    it.start()
                    applyMixerToMediaPlayer(it)
                    _isPlaying.value = true
                    startProgressTicker()
                } catch (e: Exception) {
                    loadAndPlay(song, autoStart = true)
                }
            } ?: loadAndPlay(song, autoStart = true)
        } else if (song.sourceUri != null && song.isVideo) {
            _isPlaying.value = true
            startProgressTicker()
        } else {
            startSynthTrack(song, startPosMs = _positionMs.value)
        }
    }

    fun seekTo(ms: Long) {
        val clamped = ms.coerceIn(0L, max(_durationMs.value, 1000L))
        _positionMs.value = clamped
        val song = currentSong ?: return
        if (song.sourceUri != null && !song.isVideo) {
            try { mediaPlayer?.seekTo(clamped.toInt()) } catch (_: Exception) { }
        } else if (song.sourceUri == null && _isPlaying.value) {
            startSynthTrack(song, startPosMs = clamped)
        }
    }

    fun syncVideoProgress(posMs: Long, durMs: Long, playing: Boolean) {
        _positionMs.value = posMs
        if (durMs > 0) _durationMs.value = durMs
        _isPlaying.value = playing
        if (playing) {
            val g = (currentMixer.masterVolume * currentMixer.musicVolume).coerceIn(0.15f, 1f)
            _vuLeft.value = (g * (0.5f + 0.35f * abs(sin(posMs / 180.0))).toFloat()).coerceIn(0f, 1f)
            _vuRight.value = (g * (0.45f + 0.4f * abs(sin(posMs / 210.0 + 0.7))).toFloat()).coerceIn(0f, 1f)
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            var tick = 0
            while (isActive && _isPlaying.value) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            _positionMs.value = mp.currentPosition.toLong()
                            val gain = (currentMixer.masterVolume * currentMixer.musicVolume).coerceIn(0f, 1f)
                            val bal = currentMixer.balance
                            val lScale = if (bal > 0) 1f - bal * 0.7f else 1f
                            val rScale = if (bal < 0) 1f + bal * 0.7f else 1f
                            val beat = (0.45f + 0.42f * abs(sin(tick * 0.38))).toFloat()
                            _vuLeft.value = (gain * lScale * beat).coerceIn(0f, 1f)
                            _vuRight.value = (gain * rScale * (beat * 0.92f + 0.08f * abs(sin(tick * 0.61))).toFloat()).coerceIn(0f, 1f)
                        }
                    } catch (_: Exception) { }
                }
                tick++
                delay(120L)
            }
        }
    }

    /**
     * Real-time AudioTrack stereo PCM karaoke accompaniment synthesizer with live Mixer DSP:
     * Applies Bass/Mid/Treble shaping, Pitch semitones, Tempo rate, Stereo Balance, Echo Delay, and Reverb!
     */
    private fun startSynthTrack(song: SongEntity, startPosMs: Long) {
        synthJob?.cancel()
        _isPlaying.value = true

        synthJob = scope.launch {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (e: Exception) {
                _lastError.value = "เริ่มระบบเสียงไม่สำเร็จ: ${e.message}"
                _isPlaying.value = false
                return@launch
            }

            // Echo / Reverb ring buffer (~0.6s stereo)
            val maxDelaySamples = (sampleRate * 0.6).toInt()
            val delayBufL = FloatArray(maxDelaySamples)
            val delayBufR = FloatArray(maxDelaySamples)
            var delayIdx = 0

            val chunkFrames = 512
            val outPcm = ShortArray(chunkFrames * 2)
            var songSec = startPosMs / 1000.0
            val totalSec = song.durationSec.toDouble().coerceAtLeast(60.0)

            // Choose musical chord progression by category
            val progression = when (song.category) {
                "หมอลำ" -> arrayOf(
                    intArrayOf(57, 60, 64), intArrayOf(55, 59, 62),
                    intArrayOf(50, 53, 57), intArrayOf(57, 60, 64)
                )
                "ร็อก" -> arrayOf(
                    intArrayOf(52, 59, 64), intArrayOf(55, 62, 67),
                    intArrayOf(50, 57, 62), intArrayOf(57, 64, 69)
                )
                "แจ๊ส" -> arrayOf(
                    intArrayOf(58, 62, 65, 69), intArrayOf(55, 58, 62, 65),
                    intArrayOf(51, 55, 58, 62), intArrayOf(53, 57, 60, 63)
                )
                "เพื่อชีวิต" -> arrayOf(
                    intArrayOf(52, 55, 59), intArrayOf(50, 54, 57),
                    intArrayOf(48, 52, 55), intArrayOf(52, 55, 59)
                )
                else -> arrayOf( // ลูกทุ่ง / สตริง / ป๊อป / สากล
                    intArrayOf(60, 64, 67), intArrayOf(57, 60, 64),
                    intArrayOf(53, 57, 60), intArrayOf(55, 59, 62)
                )
            }

            val rootOffset = when (song.musicalKey) {
                "G" -> 7
                "A", "Am" -> 9
                "D", "Dm" -> 2
                "E", "Em" -> 4
                "F" -> 5
                "Bb" -> 10
                else -> 0
            }

            var bassPhase = 0.0
            var padPhase = 0.0
            var melodyPhase = 0.0

            try {
                track.play()
                while (isActive && _isPlaying.value && songSec < totalSec) {
                    val m = currentMixer
                    val tempo = m.tempoRate.coerceIn(0.7f, 1.4f).toDouble()
                    val pitchShift = m.pitchSemitones.toDouble()
                    val beatsPerSec = (song.bpm / 60.0) * tempo
                    val masterGain = (m.masterVolume * m.musicVolume * fadeMultiplier).coerceIn(0f, 1f)
                    val bassGain = 0.4f + m.bass * 1.1f
                    val midGain = 0.35f + m.mid * 0.9f
                    val trebleGain = 0.25f + m.treble * 0.95f
                    val echoMix = m.echo * 0.42f
                    val reverbMix = m.reverb * 0.36f
                    val delaySamples = ((0.12f + m.delay * 0.42f) * sampleRate).toInt()
                        .coerceIn(500, maxDelaySamples - 1)
                    val reverbSamples = (sampleRate * 0.043).toInt().coerceAtMost(maxDelaySamples - 1)
                    val panL = if (m.balance > 0f) 1f - m.balance * 0.85f else 1f
                    val panR = if (m.balance < 0f) 1f + m.balance * 0.85f else 1f
                    val guideOn = _vocalGuide.value

                    var peakL = 0f
                    var peakR = 0f

                    for (i in 0 until chunkFrames) {
                        val beatPos = songSec * beatsPerSec
                        val barIndex = (beatPos / 4.0).toInt()
                        val beatFrac = beatPos - beatPos.toInt()
                        val chord = progression[barIndex % progression.size]

                        // Subtle kick pulse on beats 0 & 2
                        val kickEnv = if (beatPos.toInt() % 2 == 0) Math.exp(-beatFrac * 14.0) else Math.exp(-beatFrac * 24.0) * 0.45
                        val kickFreq = 58.0 + 70.0 * Math.exp(-beatFrac * 28.0)
                        val kick = sin(2.0 * PI * kickFreq * beatFrac / beatsPerSec) * kickEnv * 0.30 * bassGain

                        // Warm bass line
                        val bassMidi = chord[0] - 12 + rootOffset
                        val bassFreq = midiToFreq(bassMidi + pitchShift)
                        bassPhase += 2.0 * PI * bassFreq / sampleRate
                        val bassEnv = 0.45 + 0.55 * Math.exp(-beatFrac * 4.2)
                        val bass = (sin(bassPhase) * 0.72 + sin(bassPhase * 2.0) * 0.22) * bassEnv * 0.22 * bassGain

                        // Soft warm chord pad
                        val padMidi = chord[1] + rootOffset
                        val padFreq = midiToFreq(padMidi + pitchShift)
                        padPhase += 2.0 * PI * padFreq / sampleRate
                        val pad = (sin(padPhase) * 0.6 + sin(padPhase * 1.498) * 0.35) * 0.14 * midGain

                        // Crisp hi-hat shimmer / melody guide
                        val melNoteIdx = ((beatPos * 2.0).toInt()) % chord.size
                        val melMidi = chord[melNoteIdx] + 12 + rootOffset
                        val melFreq = midiToFreq(melMidi + pitchShift)
                        melodyPhase += 2.0 * PI * melFreq / sampleRate
                        val melEnv = Math.exp(-((beatPos * 2.0) % 1.0) * 5.0)
                        val melody = if (guideOn) {
                            (sin(melodyPhase) * 0.65 + sin(melodyPhase * 2.0) * 0.18) * melEnv * 0.16 * trebleGain
                        } else {
                            sin(melodyPhase * 0.5) * melEnv * 0.05 * trebleGain
                        }

                        val dryL = (kick + bass + pad * 0.9 + melody * 1.05).toFloat()
                        val dryR = (kick + bass + pad * 1.05 + melody * 0.9).toFloat()

                        // Real-time Delay/Echo + Reverb comb taps
                        val readDelayIdx = (delayIdx - delaySamples + maxDelaySamples) % maxDelaySamples
                        val readRevIdx = (delayIdx - reverbSamples + maxDelaySamples) % maxDelaySamples

                        val echoL = delayBufL[readDelayIdx] * echoMix + delayBufR[readRevIdx] * reverbMix
                        val echoR = delayBufR[readDelayIdx] * echoMix + delayBufL[readRevIdx] * reverbMix

                        delayBufL[delayIdx] = (dryL + echoL * 0.48f).coerceIn(-1.2f, 1.2f)
                        delayBufR[delayIdx] = (dryR + echoR * 0.48f).coerceIn(-1.2f, 1.2f)
                        delayIdx = (delayIdx + 1) % maxDelaySamples

                        val outL = ((dryL + echoL) * masterGain * panL).coerceIn(-0.98f, 0.98f)
                        val outR = ((dryR + echoR) * masterGain * panR).coerceIn(-0.98f, 0.98f)

                        if (abs(outL) > peakL) peakL = abs(outL)
                        if (abs(outR) > peakR) peakR = abs(outR)

                        outPcm[i * 2] = (outL * Short.MAX_VALUE).toInt().toShort()
                        outPcm[i * 2 + 1] = (outR * Short.MAX_VALUE).toInt().toShort()

                        songSec += tempo / sampleRate.toDouble()
                    }

                    track.write(outPcm, 0, outPcm.size)
                    _positionMs.value = (songSec * 1000.0).toLong()
                    _vuLeft.value = (peakL * 1.35f).coerceIn(0f, 1f)
                    _vuRight.value = (peakR * 1.35f).coerceIn(0f, 1f)
                }

                if (songSec >= totalSec && isActive && _isPlaying.value) {
                    _isPlaying.value = false
                    _vuLeft.value = 0f
                    _vuRight.value = 0f
                    onTrackComplete?.invoke()
                }
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) { }
            }
        }
    }

    private fun midiToFreq(midi: Double): Double = 440.0 * 2.0.pow((midi - 69.0) / 12.0)

    @SuppressLint("MissingPermission")
    fun setMicMonitoringEnabled(enabled: Boolean): Boolean {
        if (!enabled) {
            stopMic()
            return true
        }
        return try {
            val rate = 16000
            val bufSize = AudioRecord.getMinBufferSize(
                rate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(1024)
            val rec = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                rate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufSize
            )
            if (rec.state != AudioRecord.STATE_INITIALIZED) {
                rec.release()
                _lastError.value = "ไม่สามารถเปิดไมโครโฟนได้บนอุปกรณ์นี้"
                return false
            }
            audioRecord = rec
            rec.startRecording()
            _micActive.value = true
            micJob?.cancel()
            micJob = scope.launch {
                val buf = ShortArray(bufSize / 2)
                while (isActive && _micActive.value) {
                    val read = rec.read(buf, 0, buf.size)
                    if (read > 0) {
                        var sum = 0.0
                        for (i in 0 until read) {
                            val n = buf[i].toDouble() / Short.MAX_VALUE
                            sum += n * n
                        }
                        val rms = sqrt(sum / read).toFloat()
                        _micLevel.value = (rms * 3.8f).coerceIn(0f, 1f)
                    }
                    delay(60L)
                }
            }
            true
        } catch (e: Exception) {
            _lastError.value = "ไมโครโฟนผิดพลาด: ${e.message}"
            stopMic()
            false
        }
    }

    private fun stopMic() {
        _micActive.value = false
        _micLevel.value = 0f
        micJob?.cancel()
        micJob = null
        audioRecord?.let {
            try {
                it.stop()
                it.release()
            } catch (_: Exception) { }
        }
        audioRecord = null
    }

    private fun releaseEffects() {
        try { equalizer?.release() } catch (_: Exception) { }
        equalizer = null
        try { bassBoost?.release() } catch (_: Exception) { }
        bassBoost = null
        try { presetReverb?.release() } catch (_: Exception) { }
        presetReverb = null
    }

    /**
     * Smoothly fades out audio over fadeMs (or instant cut when fadeMs <= 0), then invokes onFinished.
     */
    fun cutWithFade(fadeMs: Long, onFinished: () -> Unit) {
        fadeJob?.cancel()
        if (!_isPlaying.value || fadeMs <= 50L) {
            stopPlaybackInternal()
            onFinished()
            return
        }
        _isFadingOut.value = true
        fadeJob = scope.launch {
            val steps = 20
            val stepDelay = (fadeMs / steps).coerceAtLeast(16L)
            for (i in steps downTo 0) {
                if (!isActive) break
                fadeMultiplier = i.toFloat() / steps.toFloat()
                mediaPlayer?.let { mp ->
                    try { applyMixerToMediaPlayer(mp) } catch (_: Exception) { }
                }
                delay(stepDelay)
            }
            _isFadingOut.value = false
            fadeMultiplier = 1.0f
            stopPlaybackInternal()
            onFinished()
        }
    }

    private fun stopPlaybackInternal() {
        abandonAudioFocus()
        fadeJob?.cancel()
        fadeJob = null
        fadeMultiplier = 1.0f
        _isFadingOut.value = false
        _isBuffering.value = false
        _isPlaying.value = false
        synthJob?.cancel()
        synthJob = null
        progressJob?.cancel()
        progressJob = null
        releaseEffects()
        mediaPlayer?.let {
            try {
                if (it.isPlaying) it.stop()
                it.release()
            } catch (_: Exception) { }
        }
        mediaPlayer = null
        _vuLeft.value = 0f
        _vuRight.value = 0f
    }

    fun release() {
        stopPlaybackInternal()
        stopMic()
        scope.cancel()
    }
}
