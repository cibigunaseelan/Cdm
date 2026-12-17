@file:Suppress("ktlint:standard:function-naming")

package com.cibi.cdm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cibi.cdm.data.DownloadInput
import com.cibi.cdm.data.DownloadLink
import com.cibi.cdm.data.DownloadLinkKind
import com.cibi.cdm.data.DownloadState
import com.cibi.cdm.data.DownloadTask
import com.cibi.cdm.data.TorrentEntry
import com.cibi.cdm.data.VideoDownload
import com.cibi.cdm.data.VideoDownloadStatus
import kotlin.math.roundToInt

private val Accent = Color(0xFF5856D6)

private data class DownloadItem(
    val id: String,
    override val name: String,
    val detail: String,
    override val progress: Float,
    val speed: String,
    val kind: DownloadFilter = DownloadFilter.All,
    val complete: Boolean = false,
    val paused: Boolean = false,
    val queued: Boolean = false,
    val failed: Boolean = false,
    override val state: QueueState,
    val taskId: Long? = null,
    val torrentId: Int? = null,
    val torrentFileId: Int? = null,
    val videoDownloadId: Long? = null,
    val filePath: String? = null
) : QueueRow

@Composable
fun DownloadTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val grouped = if (dark) Color.Black else Color(0xFFF2F2F7)
    val cell = if (dark) Color(0xFF1C1C1E) else Color.White
    val secondary = if (dark) Color(0xFF98989F) else Color(0xFF6E6E73)
    val fill = if (dark) Color(0xFF2C2C2E) else Color(0xFFE9E9EE)
    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFFBAB8FF),
            onPrimary = Color(0xFF252354),
            tertiary = Color(0xFF8BDBA7),
            primaryContainer = Color(0xFF26254F),
            onPrimaryContainer = Color(0xFFD9D8FF),
            background = grouped,
            onBackground = Color.White,
            surface = cell,
            onSurface = Color.White,
            surfaceVariant = fill,
            onSurfaceVariant = secondary,
            outline = Color(0xFF38383A)
        )
    } else {
        lightColorScheme(
            primary = Accent,
            onPrimary = Color.White,
            tertiary = Color(0xFF176735),
            primaryContainer = Color(0xFFE6E6FA),
            onPrimaryContainer = Color(0xFF2E2C8F),
            background = grouped,
            onBackground = Color(0xFF111114),
            surface = cell,
            onSurface = Color(0xFF111114),
            surfaceVariant = fill,
            onSurfaceVariant = secondary,
            outline = Color(0xFFC6C6C8)
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = MaterialTheme.typography.copy(
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 34.sp,
                lineHeight = 41.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp
            ),
            headlineSmall = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            ),
            titleMedium = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold
            ),
            bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 20.sp),
            labelMedium = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun DownloadHome(
    sharedLink: String? = null,
    tasks: List<DownloadTask> = emptyList(),
    torrents: List<TorrentEntry> = emptyList(),
    videoDownloads: List<VideoDownload> = emptyList(),
    videoSitesEnabled: Boolean = false,
    videoEngineVersion: String = "not-included",
    ffmpegEngineVersion: String = "not-included",
    videoEngineUpdate: String? = null,
    message: String? = null,
    queueReady: Boolean = true,
    wifiOnlyInitial: Boolean = false,
    folderLabel: String = "App downloads",
    onAddLinks: (List<DownloadLink>, Boolean) -> Unit = { _, _ -> },
    onAddVideoUrl: (String, Boolean, Int) -> Unit = { _, _, _ -> },
    onPause: (Long) -> Unit = {},
    onResume: (Long) -> Unit = {},
    onCancel: (Long) -> Unit = {},
    onPauseTorrent: (Int) -> Unit = {},
    onResumeTorrent: (Int) -> Unit = {},
    onRemoveTorrent: (Int) -> Unit = {},
    onResumeVideo: (Long) -> Unit = {},
    onCancelVideo: (Long) -> Unit = {},
    onRemoveVideo: (Long) -> Unit = {},
    onPlayTorrent: (Int, Int) -> Unit = { _, _ -> },
    onWifiOnlyChange: (Boolean) -> Unit = {},
    onChooseFolder: () -> Unit = {},
    onCheckVideoEngineUpdate: () -> Unit = {},
    onPlayFile: (Long, String) -> Unit = { _, _ -> },
    onShareHandled: () -> Unit = {},
    onOpenBrowser: () -> Unit = {}
) {
    var selected by rememberSaveable { mutableStateOf(DownloadFilter.All) }
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(QueueSort.Queue) }
    var sortOpen by remember { mutableStateOf(false) }
    var wifiOnly by rememberSaveable { mutableStateOf(wifiOnlyInitial) }
    var videoMaxHeight by rememberSaveable { mutableStateOf(720) }
    var linkError by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(wifiOnlyInitial) { wifiOnly = wifiOnlyInitial }

    LaunchedEffect(sharedLink) {
        if (!sharedLink.isNullOrBlank()) {
            link = sharedLink
            showAddSheet = true
            onShareHandled()
        }
    }

    val downloadItems = tasks.map { task ->
        val size = task.sizeBytes?.let(::formatBytes) ?: "Size unknown"
        val detail = when (task.state) {
            DownloadState.RUNNING -> "${formatBytes(task.doneBytes)} of $size · ${formatRate(task.rateBytesPerSecond)}"
            DownloadState.QUEUED -> "Waiting in queue · $size"
            DownloadState.PAUSED -> "Paused · ${formatBytes(task.doneBytes)} of $size"
            DownloadState.COMPLETED -> "$size · Downloaded"
            DownloadState.FAILED -> task.error ?: "Download failed"
            DownloadState.CANCELLED -> "Cancelled"
        }
        DownloadItem(
            id = "http-${task.id}",
            name = task.name,
            detail = detail,
            progress = task.fraction,
            speed = formatRate(task.rateBytesPerSecond),
            kind = if (task.url.contains(".m3u8") ||
                task.url.contains(".mpd")
            ) {
                DownloadFilter.Video
            } else {
                DownloadFilter.All
            },
            complete = task.state == DownloadState.COMPLETED,
            paused = task.state == DownloadState.PAUSED,
            queued = task.state == DownloadState.QUEUED,
            failed = task.state == DownloadState.FAILED || task.state == DownloadState.CANCELLED,
            state = when (task.state) {
                DownloadState.RUNNING -> QueueState.Downloading
                DownloadState.QUEUED -> QueueState.Waiting
                DownloadState.PAUSED -> QueueState.Paused
                DownloadState.COMPLETED -> QueueState.Complete
                DownloadState.FAILED -> QueueState.Failed
                DownloadState.CANCELLED -> QueueState.Cancelled
            },
            taskId = task.id,
            filePath = when (task.state) {
                DownloadState.COMPLETED -> task.completedFile.absolutePath
                else -> task.partialFile.absolutePath
            }
        )
    }
    val torrentItems = torrents.map { torrent ->
        val state = when {
            torrent.finished && torrent.paused -> "Download complete · Seeding paused"
            torrent.finished -> "Download complete"
            torrent.paused -> "Paused"
            else -> "Torrent · ${formatBytes(torrent.progressBytes)} of ${formatBytes(torrent.totalBytes)}"
        }
        DownloadItem(
            id = "torrent-${torrent.id}",
            name = torrent.name,
            detail = state,
            progress = torrent.fraction,
            speed = "",
            kind = DownloadFilter.Torrents,
            complete = torrent.finished,
            paused = torrent.paused,
            state = when {
                torrent.paused -> QueueState.Paused
                torrent.finished -> QueueState.Seeding
                else -> QueueState.Downloading
            },
            torrentId = torrent.id,
            torrentFileId = torrent.playableFile?.index,
            filePath = torrent.playableFile?.path
        )
    }
    val videoItems = videoDownloads.map { video ->
        val paused = video.status == VideoDownloadStatus.PAUSED || video.status == VideoDownloadStatus.QUEUED
        DownloadItem(
            id = "video-${video.id}",
            name = video.name,
            detail = when (video.status) {
                VideoDownloadStatus.QUEUED -> "Waiting for Wi-Fi"
                VideoDownloadStatus.RUNNING -> "Video site · ${(video.progress * 100).toInt()}%"
                VideoDownloadStatus.PAUSED -> "Paused · ${(video.progress * 100).toInt()}%"
                VideoDownloadStatus.COMPLETED -> "Video · Downloaded"
                VideoDownloadStatus.FAILED -> video.error ?: "Video download failed"
                VideoDownloadStatus.CANCELLED -> "Cancelled"
            },
            progress = video.progress,
            speed = "",
            kind = DownloadFilter.Video,
            complete = video.status == VideoDownloadStatus.COMPLETED,
            paused = paused,
            queued = video.status == VideoDownloadStatus.QUEUED,
            failed = video.status == VideoDownloadStatus.FAILED || video.status == VideoDownloadStatus.CANCELLED,
            state = when (video.status) {
                VideoDownloadStatus.RUNNING -> QueueState.Downloading
                VideoDownloadStatus.QUEUED -> QueueState.Waiting
                VideoDownloadStatus.PAUSED -> QueueState.Paused
                VideoDownloadStatus.COMPLETED -> QueueState.Complete
                VideoDownloadStatus.FAILED -> QueueState.Failed
                VideoDownloadStatus.CANCELLED -> QueueState.Cancelled
            },
            videoDownloadId = video.id,
            filePath = video.playbackRef
        )
    }
    val allItems = downloadItems + torrentItems + videoItems
    val queueCounts = allItems.queueCounts()
    val visibleItems = allItems.filter { item ->
        val inFilter = when (selected) {
            DownloadFilter.All -> true
            DownloadFilter.Active -> item.state.isInProgress()
            DownloadFilter.Done -> item.complete
            DownloadFilter.Paused -> item.state == QueueState.Paused
            DownloadFilter.Issues -> item.failed
            DownloadFilter.Torrents, DownloadFilter.Video -> item.kind == selected
        }
        inFilter && (search.isBlank() || item.name.contains(search.trim(), ignoreCase = true))
    }.sortQueue(sort)

    var removeCandidate by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (!showSettings) {
                ExtendedFloatingActionButton(
                    onClick = { showAddSheet = true },
                    icon = { Icon(Icons.Rounded.Download, contentDescription = null) },
                    text = { Text("Add download") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { insets ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(insets)) {
            val gutter = if (maxWidth < 360.dp) 12.dp else 20.dp
            Column(
                modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 720.dp)
                    .fillMaxSize().padding(horizontal = gutter)
            ) {
                if (showSettings) {
                    SettingsScreen(
                        wifiOnly = wifiOnly,
                        folderLabel = folderLabel,
                        videoSitesEnabled = videoSitesEnabled,
                        videoEngineVersion = videoEngineVersion,
                        ffmpegEngineVersion = ffmpegEngineVersion,
                        videoEngineUpdate = videoEngineUpdate,
                        onWifiOnlyChange = {
                            wifiOnly = it
                            onWifiOnlyChange(it)
                        },
                        onChooseFolder = onChooseFolder,
                        onCheckVideoEngineUpdate = onCheckVideoEngineUpdate,
                        onBack = { showSettings = false }
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Downloads",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.weight(1f).semantics { heading() }
                        )
                        IconButton(onClick = onOpenBrowser) {
                            Icon(Icons.Rounded.Language, contentDescription = "Open browser")
                        }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                        }
                    }
                    androidx.compose.foundation.lazy.LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        item {
                            QueueSummary(queueCounts, allItems.count { it.complete }, onSelect = { selected = it })
                        }
                        if (message != null) {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Text(
                                        message,
                                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                                            .semantics { liveRegion = LiveRegionMode.Polite },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                        item {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Search downloads") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (search.isNotEmpty()) {
                                        IconButton(onClick = { search = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear download search")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium
                            )
                        }
                        item {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DownloadFilter.entries.forEach { filter ->
                                    FilterChip(
                                        selected = filter == selected,
                                        onClick = { selected = filter },
                                        label = { Text(filter.label) },
                                        shape = CircleShape
                                    )
                                }
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${selected.label} · ${visibleItems.size}",
                                    modifier = Modifier.weight(1f).semantics { heading() },
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Box {
                                    TextButton(onClick = { sortOpen = true }) {
                                        Icon(Icons.Rounded.Sort, contentDescription = "Sort downloads")
                                        Text(sort.label, modifier = Modifier.padding(start = 4.dp))
                                    }
                                    DropdownMenu(expanded = sortOpen, onDismissRequest = { sortOpen = false }) {
                                        QueueSort.entries.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option.label) },
                                                onClick = {
                                                    sort = option
                                                    sortOpen = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        items(visibleItems.size, key = { visibleItems[it].id }) { index ->
                            val item = visibleItems[index]
                            DownloadCard(
                                item = item,
                                onTogglePause = {
                                    item.taskId?.let { if (item.paused || item.queued) onResume(it) else onPause(it) }
                                    item.torrentId?.let { if (item.paused) onResumeTorrent(it) else onPauseTorrent(it) }
                                    item.videoDownloadId?.let(onResumeVideo)
                                },
                                onCancelRunningVideo = { item.videoDownloadId?.let(onCancelVideo) },
                                onRemove = { removeCandidate = item.id },
                                onOpen = {
                                    when {
                                        item.torrentId != null && item.torrentFileId != null -> onPlayTorrent(
                                            item.torrentId,
                                            item.torrentFileId
                                        )
                                        item.taskId != null && item.filePath != null -> onPlayFile(
                                            item.taskId,
                                            item.filePath
                                        )
                                        item.videoDownloadId != null && item.filePath != null -> onPlayFile(
                                            item.videoDownloadId,
                                            item.filePath
                                        )
                                    }
                                }
                            )
                        }
                        if (visibleItems.isEmpty()) {
                            item {
                                EmptyDownloads(
                                    state = queueEmptyState(
                                        queueReady,
                                        allItems.size,
                                        message != null,
                                        search.isNotBlank(),
                                        selected
                                    ),
                                    loading = !queueReady && allItems.isEmpty() && message == null,
                                    onAction = { action ->
                                        when (action) {
                                            QueueEmptyAction.Add -> showAddSheet = true
                                            QueueEmptyAction.ClearSearch -> search = ""
                                            QueueEmptyAction.ShowAll -> selected = DownloadFilter.All
                                        }
                                    }
                                )
                            }
                        }
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Downloads are stored on this device.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingRemoval = allItems.firstOrNull { it.id == removeCandidate }
    if (pendingRemoval != null) {
        AlertDialog(
            onDismissRequest = { removeCandidate = null },
            title = { Text("Remove from queue?") },
            text = { Text(pendingRemoval.name) },
            confirmButton = {
                TextButton(
                    onClick = {
                        removeCandidate = null
                        pendingRemoval.taskId?.let(onCancel)
                        pendingRemoval.torrentId?.let(onRemoveTorrent)
                        pendingRemoval.videoDownloadId?.let(onRemoveVideo)
                    }
                ) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { removeCandidate = null }) { Text("Keep download") } }
        )
    }

    if (showAddSheet) {
        AddDownloadSheet(
            link = link,
            error = linkError,
            queueReady = queueReady,
            wifiOnly = wifiOnly,
            folderLabel = folderLabel,
            videoSitesEnabled = videoSitesEnabled,
            videoMaxHeight = videoMaxHeight,
            onLinkChange = {
                link = it
                linkError = null
            },
            onVideoMaxHeightChange = { videoMaxHeight = it },
            onWifiOnlyChange = {
                wifiOnly = it
                onWifiOnlyChange(it)
            },
            onDismiss = {
                showAddSheet = false
                linkError = null
            },
            onAdd = {
                runCatching { DownloadInput.parse(link) }.onSuccess { links ->
                    onAddLinks(links, wifiOnly)
                    selected = DownloadFilter.All
                    search = ""
                    link = ""
                    showAddSheet = false
                    linkError = null
                }.onFailure { linkError = it.message }
            },
            onAddVideo = {
                val video = runCatching { DownloadInput.parse(link).singleOrNull() }.getOrNull()
                if (video?.kind == DownloadLinkKind.WEB && link.lineSequence().count { it.isNotBlank() } == 1) {
                    onAddVideoUrl(video.value, wifiOnly, videoMaxHeight)
                    selected = DownloadFilter.Video
                    search = ""
                    link = ""
                    showAddSheet = false
                    linkError = null
                } else {
                    linkError = "Enter one http or https video page link."
                }
            }
        )
    }
}

@Composable
private fun QueueSummary(counts: Map<QueueState, Int>, completed: Int, onSelect: (DownloadFilter) -> Unit) {
    val active = (counts[QueueState.Downloading] ?: 0) + (counts[QueueState.Waiting] ?: 0)
    val tiles = listOf(
        DownloadFilter.Active to active,
        DownloadFilter.Paused to (counts[QueueState.Paused] ?: 0),
        DownloadFilter.Done to completed
    )
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text("Queue overview", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (stackQueueTiles(maxWidth.value, LocalDensity.current.fontScale)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        tiles.forEach { (filter, count) ->
                            QueueTile(filter, count, Modifier.fillMaxWidth(), onSelect, compact = true)
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tiles.forEach { (filter, count) ->
                            QueueTile(filter, count, Modifier.weight(1f), onSelect)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueTile(
    filter: DownloadFilter,
    count: Int,
    modifier: Modifier,
    onSelect: (DownloadFilter) -> Unit,
    compact: Boolean = false
) {
    Surface(
        onClick = { onSelect(filter) },
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.heightIn(min = 52.dp)
    ) {
        if (compact) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(filter.label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(count.toString(), style = MaterialTheme.typography.titleMedium)
            }
        } else {
            Column(Modifier.padding(10.dp)) {
                Text(count.toString(), style = MaterialTheme.typography.headlineSmall)
                Text(filter.label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun EmptyDownloads(state: QueueEmpty, loading: Boolean, onAction: (QueueEmptyAction) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
            } else {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(28.dp))
            }
            Text(state.title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                state.detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            state.action?.let { action ->
                Button(onClick = { onAction(action) }) { Text(action.label) }
            }
        }
    }
}

@Composable
private fun DownloadCard(
    item: DownloadItem,
    onTogglePause: () -> Unit,
    onCancelRunningVideo: () -> Unit,
    onRemove: () -> Unit,
    onOpen: () -> Unit
) {
    val playable = item.filePath != null && !item.failed
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(
                        42.dp
                    ).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (item.complete) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                        contentDescription = null,
                        tint = if (item.complete) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(
                        item.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        item.detail,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2
                    )
                }
                val finished = item.complete || item.failed
                val cancelVideo = item.videoDownloadId != null && item.state == QueueState.Downloading
                val onAction = when {
                    finished -> onRemove
                    cancelVideo -> onCancelRunningVideo
                    else -> onTogglePause
                }
                IconButton(onClick = onAction) {
                    Icon(
                        when {
                            finished || cancelVideo -> Icons.Rounded.Close
                            item.paused || item.queued -> Icons.Rounded.PlayArrow
                            else -> Icons.Rounded.Pause
                        },
                        contentDescription = when {
                            item.complete || item.failed -> "Remove download"
                            cancelVideo -> "Cancel video download"
                            item.paused || item.queued -> "Resume download"
                            else -> "Pause download"
                        },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            val statusColor = when {
                item.failed -> MaterialTheme.colorScheme.error
                item.state.isFinished() -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.primary
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { item.progress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${item.state.label} · ${(item.progress * 100).toInt()}%",
                    color = statusColor,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    if (item.state == QueueState.Downloading) item.speed else "",
                    modifier = Modifier.padding(start = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            if (playable) {
                TextButton(onClick = onOpen) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Text(if (item.complete) "Open file" else "Open preview")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddDownloadSheet(
    link: String,
    error: String?,
    queueReady: Boolean,
    wifiOnly: Boolean,
    folderLabel: String,
    videoSitesEnabled: Boolean,
    videoMaxHeight: Int,
    onLinkChange: (String) -> Unit,
    onVideoMaxHeightChange: (Int) -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onAdd: () -> Unit,
    onAddVideo: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp).padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "New download",
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        "Paste up to 50 direct links or magnets, one per line.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close add download")
                }
            }
            OutlinedTextField(
                value = link,
                onValueChange = onLinkChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                label = { Text("Links") },
                placeholder = { Text("https://example.com/file.zip") },
                isError = error != null,
                supportingText = error?.let { message -> ({ Text(message) }) },
                shape = RoundedCornerShape(14.dp)
            )
            if (videoSitesEnabled) {
                Column {
                    Text(
                        "Video quality limit",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(480, 720, 1080).forEach { height ->
                            FilterChip(
                                selected = videoMaxHeight == height,
                                onClick = { onVideoMaxHeightChange(height) },
                                label = { Text("${height}p") }
                            )
                        }
                    }
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = Accent)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("Save location", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                folderLabel,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Wi-Fi only", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Wait for Wi-Fi before downloading",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = wifiOnly,
                            onCheckedChange = onWifiOnlyChange,
                            modifier = Modifier.semantics { contentDescription = "Wi-Fi only" }
                        )
                    }
                }
            }
            Button(
                onClick = onAdd,
                enabled = queueReady && link.isNotBlank(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (queueReady) "Add to downloads" else "Starting download engine…",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            if (videoSitesEnabled) {
                TextButton(onClick = onAddVideo, modifier = Modifier.fillMaxWidth()) {
                    Text("Download video site link")
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    wifiOnly: Boolean,
    folderLabel: String,
    videoSitesEnabled: Boolean,
    videoEngineVersion: String,
    ffmpegEngineVersion: String,
    videoEngineUpdate: String?,
    onWifiOnlyChange: (Boolean) -> Unit,
    onChooseFolder: () -> Unit,
    onCheckVideoEngineUpdate: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("Downloads", fontWeight = FontWeight.Normal) }
            Text("Settings", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.size(82.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text("Settings", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Make downloads work your way.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "DOWNLOADS",
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            letterSpacing = 0.5.sp,
            fontWeight = FontWeight.Medium
        )
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Wi-Fi only", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Use mobile data only when this is off.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(checked = wifiOnly, onCheckedChange = onWifiOnlyChange)
            }
        }
        Text(
            "STORAGE",
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            letterSpacing = 0.5.sp,
            fontWeight = FontWeight.Medium
        )
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onChooseFolder)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = Accent)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Download folder", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        folderLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        if (videoSitesEnabled) {
            Text(
                "VIDEO SITES",
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.Medium
            )
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        "yt-dlp $videoEngineVersion · FFmpeg $ffmpegEngineVersion",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "Update bundled video tools with a Cdm Video app update.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = onCheckVideoEngineUpdate, modifier = Modifier.align(Alignment.End)) {
                        Text("Check for updates")
                    }
                    if (videoEngineUpdate != null) {
                        Text(
                            videoEngineUpdate,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        var openSourceNotices by remember { mutableStateOf<String?>(null) }
        val context = LocalContext.current
        TextButton(
            onClick = {
                val assets = context.assets
                val notices = listOf(
                    "opensource/THIRD-PARTY-NOTICES.txt",
                    "opensource/ytdlp/LICENSE.txt",
                    "opensource/ytdlp/THIRD-PARTY-NOTICES.txt"
                )
                    .mapNotNull { path ->
                        runCatching { assets.open(path).bufferedReader().use { it.readText() } }.getOrNull()
                    }
                    .distinct()
                val ffmpegNotices = runCatching {
                    val rawResources = Class.forName("com.cibi.cdm.R\$raw")
                    rawResources.declaredFields
                        .filter { it.name.startsWith("license") || it.name == "source" }
                        .sortedBy { it.name }
                        .mapNotNull { field ->
                            runCatching {
                                val text = context.resources.openRawResource(field.getInt(null)).bufferedReader().use {
                                    it.readText()
                                }
                                "${field.name}\n\n$text"
                            }.getOrNull()
                        }
                }.getOrDefault(emptyList())
                openSourceNotices = (notices + ffmpegNotices).joinToString("\n\n")
            },
            modifier = Modifier.padding(top = 12.dp)
        ) { Text("Open-source licenses") }
        openSourceNotices?.let { notices ->
            AlertDialog(
                onDismissRequest = { openSourceNotices = null },
                title = { Text("Open-source licenses") },
                text = {
                    Text(
                        notices.ifBlank {
                            "License notices are available in the app assets and Cdm source repository."
                        },
                        modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                confirmButton = { TextButton(onClick = { openSourceNotices = null }) { Text("Done") } }
            )
        }
        Text(
            "Downloads run in the background and save to your selected folder.",
            modifier = Modifier.padding(top = 18.dp, start = 4.dp, end = 4.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 0) return "Unknown size"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024 && unit < units.lastIndex) {
        value /= 1024
        unit++
    }
    return if (unit == 0) "$bytes ${units[unit]}" else "%.1f %s".format(value, units[unit])
}

private fun formatRate(bytesPerSecond: Double): String =
    if (bytesPerSecond <= 0) "—" else "${formatBytes(bytesPerSecond.roundToInt().toLong())}/s"
