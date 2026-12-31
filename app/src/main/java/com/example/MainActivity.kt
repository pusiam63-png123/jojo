package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.KaraokeRoute
import com.example.ui.KaraokeViewModel
import com.example.ui.components.KaraokeBottomPlayerBar
import com.example.ui.components.KaraokeNavigationRail
import com.example.ui.components.KaraokeSidebar
import com.example.ui.components.KaraokeTopHeader
import com.example.ui.screens.AdminManageSongsScreen
import com.example.ui.screens.AudioMixerScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HistoryScreen
import com.example.data.OnlineMusicService
import com.example.ui.screens.KaraokePlayerScreen
import com.example.ui.screens.OnlineHubScreen
import com.example.ui.screens.WebKaraokeStageScreen
import com.example.ui.screens.QrConnectScreen
import com.example.ui.screens.QueueScreen
import com.example.ui.screens.SearchSongsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SongLibraryScreen
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.KaraokeTheme
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            KaraokeTheme {
                val vm: KaraokeViewModel = viewModel()
                val isFullscreen by vm.isFullscreen.collectAsStateWithLifecycle()
                val isPlaying by vm.isPlaying.collectAsStateWithLifecycle()
                val route by vm.currentRoute.collectAsStateWithLifecycle()

                LaunchedEffect(isFullscreen) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                        window.attributes = window.attributes.apply {
                            layoutInDisplayCutoutMode =
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                                } else {
                                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                                }
                        }
                    }
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    if (isFullscreen) {
                        controller.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                    } else {
                        controller.show(WindowInsetsCompat.Type.systemBars())
                    }
                }

                // Keep tablet screen awake while singing or playing music
                LaunchedEffect(isPlaying, route) {
                    if (isPlaying || route == KaraokeRoute.PLAYER) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                KaraokeProApp(vm = vm)
            }
        }
    }
}

@Composable
private fun KaraokeProApp(vm: KaraokeViewModel) {
    val currentRoute by vm.currentRoute.collectAsStateWithLifecycle()
    val songs by vm.allSongs.collectAsStateWithLifecycle()
    val queue by vm.queueEntries.collectAsStateWithLifecycle()
    val history by vm.historyItems.collectAsStateWithLifecycle()
    val mixer by vm.mixerState.collectAsStateWithLifecycle()
    val devices by vm.connectedDevices.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val currentSong by vm.currentSong.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val recentSearches by vm.recentSearches.collectAsStateWithLifecycle()
    val isFullscreen by vm.isFullscreen.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
    val audioError by vm.audioError.collectAsStateWithLifecycle()

    val isPlaying by vm.isPlaying.collectAsStateWithLifecycle()
    val isFadingOut by vm.isFadingOut.collectAsStateWithLifecycle()
    val cutCountdownSec by vm.cutCountdownSec.collectAsStateWithLifecycle()
    val positionMs by vm.positionMs.collectAsStateWithLifecycle()
    val durationMs by vm.durationMs.collectAsStateWithLifecycle()
    val vuLeft by vm.vuLeft.collectAsStateWithLifecycle()
    val vuRight by vm.vuRight.collectAsStateWithLifecycle()
    val micLevel by vm.micLevel.collectAsStateWithLifecycle()
    val micActive by vm.micActive.collectAsStateWithLifecycle()
    val vocalGuide by vm.vocalGuide.collectAsStateWithLifecycle()
    val onlineQuery by vm.onlineQuery.collectAsStateWithLifecycle()
    val onlineResults by vm.onlineResults.collectAsStateWithLifecycle()
    val onlineLoading by vm.onlineLoading.collectAsStateWithLifecycle()
    val onlineError by vm.onlineError.collectAsStateWithLifecycle()
    val resolvingTrackId by vm.resolvingTrackId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showShortcutsDialog by remember { mutableStateOf(false) }
    val rootFocusRequester = remember { FocusRequester() }

    val context = LocalContext.current

    // Zero-permission multi-file media importer (MP3, WAV, M4A, MP4, etc.)
    val multiMediaImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            vm.importLocalMediaUris(uris)
        }
    }

    // Zero-permission whole-folder karaoke scanner
    val folderScanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            vm.scanKaraokeFolder(treeUri)
        }
    }

    val openImportPicker: () -> Unit = {
        multiMediaImportLauncher.launch(arrayOf("audio/*", "video/*"))
    }

    val openFolderScanner: () -> Unit = {
        folderScanLauncher.launch(null)
    }

    val shareCatalogBackup: () -> Unit = {
        val text = vm.buildBackupText()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ChangJo Karaoke Pro — Song Backup")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "แชร์สำรองรายชื่อเพลง"))
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    LaunchedEffect(audioError) {
        audioError?.let { err ->
            snackbarHostState.showSnackbar("ข้อผิดพลาดระบบเสียง: $err")
            vm.clearAudioError()
        }
    }

    BackHandler(enabled = isFullscreen || currentRoute != KaraokeRoute.DASHBOARD) {
        if (isFullscreen) {
            vm.setFullscreen(false)
        } else {
            vm.navigateBack()
        }
    }

    LaunchedEffect(Unit) {
        try { rootFocusRequester.requestFocus() } catch (_: Exception) { }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                    Key.F11 -> {
                        vm.toggleFullscreen()
                        true
                    }
                    Key.Escape -> {
                        when {
                            showShortcutsDialog -> {
                                showShortcutsDialog = false
                                true
                            }
                            isFullscreen -> {
                                vm.setFullscreen(false)
                                true
                            }
                            else -> vm.navigateBack()
                        }
                    }
                    Key.MediaPlayPause -> {
                        vm.togglePlayPause()
                        true
                    }
                    Key.MediaNext -> {
                        vm.cutSongNow(smoothFade = settings.autoCutFadeSec > 0)
                        true
                    }
                    Key.MediaPrevious -> {
                        vm.playPrevious()
                        true
                    }
                    else -> false
                }
            }
    ) {
        val isExpanded = maxWidth >= 840.dp
        val isMedium = maxWidth >= 600.dp && maxWidth < 840.dp
        val isWide = maxWidth >= 880.dp // spacious side-by-side split panes on landscape tablets & PCs

        val mainContent: @Composable () -> Unit = {
            Row(modifier = Modifier.fillMaxSize()) {
                if (!isFullscreen) {
                    when {
                        isExpanded -> KaraokeSidebar(
                            currentRoute = currentRoute,
                            queueCount = queue.size,
                            onSelectRoute = { vm.navigateTo(it) }
                        )
                        isMedium -> KaraokeNavigationRail(
                            currentRoute = currentRoute,
                            queueCount = queue.size,
                            onSelectRoute = { vm.navigateTo(it) }
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (!isFullscreen) {
                        KaraokeTopHeader(
                            isCompact = !isExpanded && !isMedium,
                            showDemoBanner = settings.showDemoBanner,
                            isPlaying = isPlaying,
                            isFullscreen = isFullscreen,
                            adminName = settings.adminName,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { vm.updateSearchQuery(it) },
                            onSearchSubmit = { vm.openSearchWith(it) },
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onToggleFullscreen = { vm.toggleFullscreen() },
                            onOpenSettings = { vm.navigateTo(KaraokeRoute.SETTINGS) },
                            onShowShortcuts = { showShortcutsDialog = true }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(BgObsidian)
                    ) {
                        AnimatedContent(
                            targetState = currentRoute,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "route_transition"
                        ) { route ->
                            when (route) {
                                KaraokeRoute.DASHBOARD -> DashboardScreen(
                                    songs = songs,
                                    queueCount = queue.size,
                                    currentSong = currentSong,
                                    devices = devices,
                                    history = history,
                                    mixer = mixer,
                                    isPlaying = isPlaying,
                                    isFadingOut = isFadingOut,
                                    cutCountdownSec = cutCountdownSec,
                                    vuLeft = vuLeft,
                                    vuRight = vuRight,
                                    isWide = isWide,
                                    onPlaySong = { vm.playSong(it) },
                                    onEnqueueSong = { vm.enqueueSong(it) },
                                    onToggleFavorite = { vm.toggleFavorite(it) },
                                    onTogglePlayPause = { vm.togglePlayPause() },
                                    onCutNow = { vm.cutSongNow(smoothFade = settings.autoCutFadeSec > 0) },
                                    onPrevious = { vm.playPrevious() },
                                    onNext = { vm.playNext() },
                                    onNavigate = { vm.navigateTo(it) }
                                )

                                KaraokeRoute.LIBRARY -> SongLibraryScreen(
                                    songs = songs,
                                    selectedCategory = selectedCategory,
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    onSelectCategory = { vm.setLibraryCategoryFilter(it) },
                                    onImportMedia = openImportPicker,
                                    onScanFolder = openFolderScanner,
                                    onOpenOnlineHub = { vm.navigateTo(KaraokeRoute.ONLINE_HUB) },
                                    onPlaySong = { vm.playSong(it) },
                                    onEnqueueSong = { vm.enqueueSong(it) },
                                    onToggleFavorite = { vm.toggleFavorite(it) }
                                )

                                KaraokeRoute.MUGOKE -> WebKaraokeStageScreen(
                                    initialUrl = OnlineMusicService.MUGOKE_KARAOKE_URL,
                                    isFullscreen = isFullscreen,
                                    onToggleFullscreen = { vm.toggleFullscreen() },
                                    onPauseLocalAudio = {
                                        if (isPlaying) vm.togglePlayPause()
                                    },
                                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                )

                                KaraokeRoute.ONLINE_HUB -> OnlineHubScreen(
                                    onlineQuery = onlineQuery,
                                    onlineResults = onlineResults,
                                    onlineLoading = onlineLoading,
                                    onlineError = onlineError,
                                    resolvingTrackId = resolvingTrackId,
                                    onOnlineQueryChange = { vm.updateOnlineQuery(it) },
                                    onSearchOnline = { vm.searchOnlineMusic(it) },
                                    onPlayOnlineTrack = { vm.addOnlineTrack(it, autoPlay = true) },
                                    onEnqueueOnlineTrack = { vm.addOnlineTrack(it, autoPlay = false) },
                                    onAddStreamUrl = { title, artist, cat, url, isVideo, autoPlay ->
                                        vm.addDirectStreamUrl(title, artist, cat, url, isVideo, autoPlay)
                                    },
                                    onPauseLocalAudio = {
                                        if (isPlaying) vm.togglePlayPause()
                                    },
                                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                )

                                KaraokeRoute.SEARCH -> SearchSongsScreen(
                                    songs = songs,
                                    query = searchQuery,
                                    recentSearches = recentSearches,
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    isWide = isWide,
                                    onQueryChange = { vm.updateSearchQuery(it) },
                                    onCommitSearch = { vm.addRecentSearch(it) },
                                    onOpenOnlineSearch = { q ->
                                        vm.updateOnlineQuery(q.ifBlank { "ลูกทุ่ง" })
                                        vm.navigateTo(KaraokeRoute.ONLINE_HUB)
                                        if (q.isNotBlank()) vm.searchOnlineMusic(q)
                                    },
                                    onPlaySong = { vm.playSong(it) },
                                    onEnqueueSong = { vm.enqueueSong(it) },
                                    onToggleFavorite = { vm.toggleFavorite(it) }
                                )

                                KaraokeRoute.CATEGORIES -> CategoriesScreen(
                                    songs = songs,
                                    onSelectCategory = { vm.selectCategory(it) }
                                )

                                KaraokeRoute.FAVORITES -> FavoritesScreen(
                                    songs = songs,
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    onPlaySong = { vm.playSong(it) },
                                    onEnqueueSong = { vm.enqueueSong(it) },
                                    onToggleFavorite = { vm.toggleFavorite(it) },
                                    onQueueAllFavorites = { favList ->
                                        favList.forEach { vm.enqueueSong(it, "รายการโปรด") }
                                    }
                                )

                                KaraokeRoute.QUEUE -> QueueScreen(
                                    queue = queue,
                                    autoPlayNext = settings.autoPlayNext,
                                    autoCutFadeSec = settings.autoCutFadeSec,
                                    autoCutBeforeEndSec = settings.autoCutBeforeEndSec,
                                    onToggleAutoPlay = { v -> vm.updateSettings { it.copy(autoPlayNext = v) } },
                                    onCutNext = { vm.cutSongNow(smoothFade = settings.autoCutFadeSec > 0) },
                                    onOpenQrRemote = { vm.navigateTo(KaraokeRoute.QR_CONNECT) },
                                    onPlayEntry = { entry ->
                                        vm.removeFromQueue(entry.queueItem.id)
                                        vm.cutAndPlaySong(entry.song, smoothFade = settings.autoCutFadeSec > 0)
                                    },
                                    onMoveToTop = { vm.moveQueueToTop(it) },
                                    onMoveUp = { idx -> vm.moveQueueItem(idx, idx - 1) },
                                    onMoveDown = { idx -> vm.moveQueueItem(idx, idx + 1) },
                                    onRemove = { vm.removeFromQueue(it) },
                                    onClearQueue = { vm.clearQueue() }
                                )

                                KaraokeRoute.PLAYER -> KaraokePlayerScreen(
                                    currentSong = currentSong,
                                    upNextSong = queue.firstOrNull()?.song,
                                    queue = queue,
                                    allSongs = songs,
                                    isWide = isWide,
                                    isPlaying = isPlaying,
                                    isFadingOut = isFadingOut,
                                    cutCountdownSec = cutCountdownSec,
                                    autoCutFadeSec = settings.autoCutFadeSec,
                                    positionMs = positionMs,
                                    durationMs = durationMs,
                                    vuLeft = vuLeft,
                                    vuRight = vuRight,
                                    mixer = mixer,
                                    vocalGuide = vocalGuide,
                                    lyricsFontScale = settings.lyricsFontScale,
                                    isFullscreen = isFullscreen,
                                    onTogglePlayPause = { vm.togglePlayPause() },
                                    onPrevious = { vm.playPrevious() },
                                    onNext = { vm.playNext() },
                                    onCutInstant = { vm.cutSongNow(smoothFade = false) },
                                    onCutFade = { vm.cutSongNow(smoothFade = true) },
                                    onCutToQueueEntry = { entry ->
                                        vm.removeFromQueue(entry.queueItem.id)
                                        vm.cutAndPlaySong(entry.song, smoothFade = settings.autoCutFadeSec > 0)
                                    },
                                    onMoveToTop = { vm.moveQueueToTop(it) },
                                    onPlaySong = { vm.playSong(it) },
                                    onEnqueueSong = { vm.enqueueSong(it) },
                                    onSeek = { vm.seekTo(it) },
                                    onToggleFavorite = { vm.toggleFavorite(it) },
                                    onToggleVocalGuide = { vm.toggleVocalGuide() },
                                    onPitchDelta = { d ->
                                        vm.updateMixer {
                                            it.copy(pitchSemitones = (it.pitchSemitones + d).coerceIn(-6f, 6f))
                                        }
                                    },
                                    onTempoDelta = { d ->
                                        vm.updateMixer {
                                            it.copy(tempoRate = (it.tempoRate + d).coerceIn(0.75f, 1.35f))
                                        }
                                    },
                                    onToggleFullscreen = { vm.toggleFullscreen() },
                                    onOpenMixer = { vm.navigateTo(KaraokeRoute.MIXER) },
                                    onVideoSync = { pos, dur, play -> vm.syncVideoState(pos, dur, play) },
                                    onVideoCompleted = {
                                        if (settings.autoPlayNext) vm.playNext()
                                    }
                                )

                                KaraokeRoute.MIXER -> AudioMixerScreen(
                                    mixer = mixer,
                                    vuLeft = vuLeft,
                                    vuRight = vuRight,
                                    micLevel = micLevel,
                                    micActive = micActive,
                                    isWide = isWide,
                                    onUpdateMixer = { vm.updateMixer(it) },
                                    onApplyPreset = { vm.applyMixerPreset(it) },
                                    onToggleMicMonitoring = { vm.setMicMonitoring(it) }
                                )

                                KaraokeRoute.QR_CONNECT -> QrConnectScreen(
                                    settings = settings,
                                    devices = devices,
                                    songs = songs,
                                    queue = queue,
                                    currentSong = currentSong,
                                    isWide = isWide,
                                    onRegenerateRoom = { vm.regenerateRoomCode() },
                                    onAddDemoGuest = { vm.addDemoGuest(it) },
                                    onRemoveGuest = { vm.removeGuestDevice(it) },
                                    onDecodeQrImage = { uri, cb -> vm.decodeQrImage(uri, cb) },
                                    onRemoteEnqueue = { song, by -> vm.enqueueSong(song, by) },
                                    onRemotePriorityTop = { song, by -> vm.enqueuePriorityTop(song, by) },
                                    onRemoteCutNow = { by -> vm.cutSongNow(smoothFade = settings.autoCutFadeSec > 0, requestedByLabel = by) },
                                    onMoveToTop = { vm.moveQueueToTop(it) },
                                    onMoveUp = { idx -> vm.moveQueueItem(idx, idx - 1) },
                                    onMoveDown = { idx -> vm.moveQueueItem(idx, idx + 1) },
                                    onRemoveQueue = { vm.removeFromQueue(it) }
                                )

                                KaraokeRoute.HISTORY -> HistoryScreen(
                                    history = history,
                                    songs = songs,
                                    onReplay = { vm.playSong(it, openPlayer = true) },
                                    onEnqueue = { vm.enqueueSong(it) },
                                    onClearHistory = { vm.clearHistory() }
                                )

                                KaraokeRoute.ADMIN -> AdminManageSongsScreen(
                                    songs = songs,
                                    devices = devices,
                                    onImportMedia = openImportPicker,
                                    onScanFolder = openFolderScanner,
                                    onExportBackup = shareCatalogBackup,
                                    onAddSong = { code, title, artist, cat, dur, key, lyrics ->
                                        vm.addManualSong(code, title, artist, cat, dur, key, lyrics)
                                    },
                                    onUpdateSong = { vm.updateSong(it) },
                                    onDeleteSong = { vm.deleteSong(it) },
                                    onResetDatabase = { vm.resetDemoDatabase() }
                                )

                                KaraokeRoute.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    onUpdateSettings = { vm.updateSettings(it) },
                                    onResetDatabase = { vm.resetDemoDatabase() }
                                )
                            }
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                        ) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = SurfaceCardElevated,
                                contentColor = TextWhite,
                                actionColor = GoldBright
                            )
                        }

                        // Floating Exit-Fullscreen pill for mouse/PC users on any screen
                        if (isFullscreen) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = androidx.compose.ui.graphics.Color(0xCC11101D),
                                border = BorderStroke(1.dp, GoldBorder),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .statusBarsPadding()
                                    .padding(14.dp)
                                    .clickable { vm.setFullscreen(false) }
                                    .testTag("floating_exit_fullscreen_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FullscreenExit,
                                        contentDescription = "ออกจากเต็มหน้าจอ",
                                        tint = GoldBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "ออกจากเต็มหน้าจอ (ESC)",
                                        style = MaterialTheme.typography.labelLarge.copy(color = TextWhite)
                                    )
                                }
                            }
                        }
                    }

                    if (!isFullscreen && currentRoute != KaraokeRoute.MUGOKE) {
                        KaraokeBottomPlayerBar(
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            isFadingOut = isFadingOut,
                            cutCountdownSec = cutCountdownSec,
                            positionMs = positionMs,
                            durationMs = durationMs,
                            masterVolume = mixer.masterVolume,
                            queueCount = queue.size,
                            onOpenPlayer = { vm.navigateTo(KaraokeRoute.PLAYER) },
                            onPrevious = { vm.playPrevious() },
                            onPlayPause = { vm.togglePlayPause() },
                            onNext = { vm.playNext() },
                            onCutNow = { vm.cutSongNow(smoothFade = settings.autoCutFadeSec > 0) },
                            onSeek = { vm.seekTo(it) },
                            onVolumeChange = { v -> vm.updateMixer { it.copy(masterVolume = v) } },
                            onOpenQueue = { vm.navigateTo(KaraokeRoute.QUEUE) }
                        )
                    }
                }
            }
        }

        if (isExpanded || isMedium) {
            mainContent()
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    KaraokeSidebar(
                        currentRoute = currentRoute,
                        queueCount = queue.size,
                        onSelectRoute = { route ->
                            vm.navigateTo(route)
                            scope.launch { drawerState.close() }
                        }
                    )
                },
                content = mainContent
            )
        }

        if (showShortcutsDialog) {
            DesktopShortcutsDialog(onDismiss = { showShortcutsDialog = false })
        }
    }
}

@Composable
private fun DesktopShortcutsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCardElevated,
        icon = { Icon(Icons.Rounded.Keyboard, contentDescription = null, tint = GoldBright) },
        title = { Text("คีย์ลัดสำหรับคอมพิวเตอร์ (PC / Desktop)", color = GoldBright) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShortcutRow("F11", "สลับโหมดเต็มหน้าจอ / ปกติ")
                ShortcutRow("ESC", "ออกจากเต็มหน้าจอ / ย้อนกลับ")
                ShortcutRow("Media Play/Pause", "เล่น / หยุดชั่วคราว")
                ShortcutRow("Media Next", "ตัดเพลงเข้าคิวถัดไป (Fade)")
                ShortcutRow("Media Previous", "ย้อนเพลงก่อนหน้า")
                Text(
                    text = "เคล็ดลับ: เปิดแบบเต็มหน้าจอบนคอมผ่าน Chrome/Edge, Chromebook หรือ Google Play Games ได้เต็มความละเอียดและปรับขนาดหน้าต่างได้อิสระครับ",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ตกลง", color = GoldBright)
            }
        }
    )
}

@Composable
private fun ShortcutRow(keyLabel: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = keyLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                color = GoldBright,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(BgObsidian)
                .border(1.dp, GoldBorder, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall.copy(color = TextWhite),
            modifier = Modifier.weight(1f)
        )
    }
}
