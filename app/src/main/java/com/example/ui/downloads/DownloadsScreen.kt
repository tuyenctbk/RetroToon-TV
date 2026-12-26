package com.example.ui.downloads

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Downloading
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.download.DownloadHelper
import com.example.data.local.DownloadStatus
import com.example.data.local.DownloadedCartoonEntity
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.RetroCream
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroRuby
import kotlinx.coroutines.delay

@Composable
fun DownloadsScreen(
    downloads: List<DownloadedCartoonEntity>,
    isWideScreen: Boolean,
    wifiOnlyDownloads: Boolean = false,
    downloadStorageCapMb: Int = 0,
    onPlayOffline: (DownloadedCartoonEntity) -> Unit,
    onPlayOfflineMarathon: () -> Unit,
    onRetryDownload: (DownloadedCartoonEntity) -> Unit,
    onCancelDownload: (DownloadedCartoonEntity) -> Unit,
    onDeleteDownload: (DownloadedCartoonEntity) -> Unit,
    onBrowseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val horizontalPad = if (isWideScreen) 28.dp else 16.dp
    val completedDownloads = remember(downloads) {
        downloads.filter { it.status == DownloadStatus.COMPLETED }
    }
    val totalStorageBytes = remember(completedDownloads) {
        completedDownloads.sumOf { it.totalBytes.coerceAtLeast(it.downloadedBytes) }
    }
    val formattedStorage = remember(totalStorageBytes, context) {
        DownloadHelper.formatStorageSize(context, totalStorageBytes)
    }

    val primaryFocusRequester = remember { FocusRequester() }
    LaunchedEffect(isWideScreen, downloads.isEmpty()) {
        if (isWideScreen) {
            delay(180)
            try {
                primaryFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("offline_downloads_screen"),
        contentPadding = PaddingValues(
            horizontal = horizontalPad,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Offline Library Header Banner
        item {
            Surface(
                color = CinemaDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RetroGold.copy(alpha = 0.38f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF1B5E20).copy(alpha = 0.28f),
                                    CinemaDark,
                                    RetroGold.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .padding(if (isWideScreen) 20.dp else 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color(0xFF2E7D32).copy(alpha = 0.28f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, Color(0xFF66BB6A)),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.OfflinePin,
                                            contentDescription = null,
                                            tint = Color(0xFF81C784),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.offline_downloads_title),
                                    color = Color.White,
                                    fontSize = if (isWideScreen) 22.sp else 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(
                                    R.string.offline_downloads_summary,
                                    completedDownloads.size,
                                    formattedStorage
                                ),
                                color = RetroCream.copy(alpha = 0.82f),
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp
                            )
                            if (wifiOnlyDownloads || downloadStorageCapMb > 0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (wifiOnlyDownloads) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = RetroGold.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, RetroGold.copy(alpha = 0.45f)),
                                            modifier = Modifier.testTag("downloads_wifi_only_badge")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Wifi,
                                                    contentDescription = null,
                                                    tint = RetroGold,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = stringResource(R.string.downloads_wifi_only_badge),
                                                    color = RetroGold,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    if (downloadStorageCapMb > 0) {
                                        val capBytes = downloadStorageCapMb.toLong() * 1024L * 1024L
                                        val capLabel = DownloadHelper.formatStorageSize(context, capBytes)
                                        Text(
                                            text = stringResource(R.string.downloads_cap_label, formattedStorage, capLabel),
                                            color = RetroCream.copy(alpha = 0.78f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.testTag("downloads_storage_cap_text")
                                        )
                                    }
                                }
                                if (downloadStorageCapMb > 0) {
                                    val capBytes = (downloadStorageCapMb.toLong() * 1024L * 1024L).coerceAtLeast(1L)
                                    val ratio = (totalStorageBytes.toFloat() / capBytes.toFloat()).coerceIn(0f, 1f)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        color = if (ratio >= 0.9f) RetroRuby else RetroGold,
                                        trackColor = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .testTag("downloads_storage_cap_bar")
                                    )
                                }
                            }
                        }

                        if (completedDownloads.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(12.dp))
                            var marathonFocused by remember { mutableStateOf(false) }
                            Button(
                                onClick = onPlayOfflineMarathon,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RetroGold,
                                    contentColor = CinemaBlack
                                ),
                                border = if (marathonFocused) BorderStroke(2.dp, Color.White) else null,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .focusRequester(primaryFocusRequester)
                                    .onFocusChanged { marathonFocused = it.isFocused }
                                    .testTag("downloads_marathon_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.play_offline_marathon),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        if (downloads.isEmpty()) {
            item {
                Surface(
                    color = CinemaDark,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CinemaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("downloads_empty_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            color = RetroGold.copy(alpha = 0.14f),
                            shape = CircleShape,
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.DownloadDone,
                                    contentDescription = null,
                                    tint = RetroGold,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.offline_downloads_empty_title),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.offline_downloads_empty_subtitle),
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        var browseFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = onBrowseClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RetroGold,
                                contentColor = CinemaBlack
                            ),
                            border = if (browseFocused) BorderStroke(2.dp, Color.White) else null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .focusRequester(primaryFocusRequester)
                                .onFocusChanged { browseFocused = it.isFocused }
                                .testTag("downloads_browse_button")
                        ) {
                            Text(
                                text = stringResource(R.string.browse_cartoons),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            itemsIndexed(downloads, key = { _, dl -> "dl_${dl.id}" }) { _, item ->
                DownloadLibraryCard(
                    item = item,
                    isWideScreen = isWideScreen,
                    onPlayOffline = { onPlayOffline(item) },
                    onRetry = { onRetryDownload(item) },
                    onCancel = { onCancelDownload(item) },
                    onDelete = { onDeleteDownload(item) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun DownloadLibraryCard(
    item: DownloadedCartoonEntity,
    isWideScreen: Boolean,
    onPlayOffline: () -> Unit,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    var cardFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (cardFocused) 1.015f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "download_card_scale"
    )
    val isCompleted = item.status == DownloadStatus.COMPLETED
    val isDownloading = item.status == DownloadStatus.DOWNLOADING
    val isFailed = item.status == DownloadStatus.FAILED
    val sizeLabel = remember(item.totalBytes, item.downloadedBytes, context) {
        val bytes = item.totalBytes.coerceAtLeast(item.downloadedBytes)
        if (bytes > 0L) DownloadHelper.formatStorageSize(context, bytes) else ""
    }

    Surface(
        color = if (cardFocused) CinemaSurface else CinemaDark,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (cardFocused) 2.dp else 1.dp,
            color = if (cardFocused) RetroGold else CinemaBorder
        ),
        tonalElevation = if (cardFocused) 8.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .onFocusChanged { cardFocused = it.isFocused }
            .then(
                if (isCompleted) Modifier.clickable(onClick = onPlayOffline)
                else if (isFailed) Modifier.clickable(onClick = onRetry)
                else Modifier
            )
            .testTag("download_card_${item.id}")
    ) {
        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DownloadThumbnailBox(
                    item = item,
                    modifier = Modifier.width(156.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadgePill(item = item)
                        if (sizeLabel.isNotBlank()) {
                            Text(
                                text = sizeLabel,
                                color = RetroCream.copy(alpha = 0.72f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = listOf(item.year, item.creator, item.runtime)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        color = RetroCream.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isDownloading) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                            color = RetroGold,
                            trackColor = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }

                // Wide TV Actions (all >= 48dp touch targets & focusable)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isCompleted) {
                        var playFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = onPlayOffline,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RetroGold,
                                contentColor = CinemaBlack
                            ),
                            border = if (playFocused) BorderStroke(2.dp, Color.White) else null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .onFocusChanged { playFocused = it.isFocused }
                                .testTag("play_offline_${item.id}")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.play_offline_action),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else if (isFailed) {
                        var retryFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RetroGold,
                                contentColor = CinemaBlack
                            ),
                            border = if (retryFocused) BorderStroke(2.dp, Color.White) else null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .onFocusChanged { retryFocused = it.isFocused }
                                .testTag("retry_download_${item.id}")
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.retry_download),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    var actionFocused by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = if (isDownloading) onCancel else onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .onFocusChanged { actionFocused = it.isFocused }
                            .background(
                                if (actionFocused) RetroRuby else CinemaSurfaceVariant,
                                CircleShape
                            )
                            .then(
                                if (actionFocused) Modifier.border(2.dp, Color.White, CircleShape)
                                else Modifier
                            )
                            .testTag(if (isDownloading) "cancel_download_${item.id}" else "delete_download_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isDownloading) Icons.Default.Close else Icons.Default.Delete,
                            contentDescription = stringResource(
                                if (isDownloading) R.string.cancel_download else R.string.delete_download
                            ),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            // Compact Mobile Layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DownloadThumbnailBox(
                        item = item,
                        modifier = Modifier.width(116.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadgePill(item = item)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.title,
                            color = Color.White,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = listOf(item.year, sizeLabel, item.runtime)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            color = RetroCream.copy(alpha = 0.72f),
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                        color = RetroGold,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCompleted) {
                        Button(
                            onClick = onPlayOffline,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RetroGold,
                                contentColor = CinemaBlack
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("play_offline_${item.id}")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.play_offline_action),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else if (isFailed) {
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RetroGold,
                                contentColor = CinemaBlack
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("retry_download_${item.id}")
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.retry_download),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = if (isDownloading) onCancel else onDelete,
                        border = BorderStroke(1.dp, RetroRuby.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .then(if (isDownloading) Modifier.fillMaxWidth() else Modifier)
                            .heightIn(min = 48.dp)
                            .testTag(if (isDownloading) "cancel_download_${item.id}" else "delete_download_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isDownloading) Icons.Default.Close else Icons.Default.Delete,
                            contentDescription = null,
                            tint = RetroRuby,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(
                                if (isDownloading) R.string.cancel_download else R.string.delete_download
                            ),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadThumbnailBox(
    item: DownloadedCartoonEntity,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(10.dp))
            .background(CinemaSurfaceVariant)
    ) {
        AsyncImage(
            model = item.thumbnailUrl,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            if (item.status == DownloadStatus.COMPLETED) {
                Surface(
                    color = Color.Black.copy(alpha = 0.68f),
                    shape = CircleShape,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = RetroGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(item: DownloadedCartoonEntity) {
    val (bgColor, textColor, icon, label) = when (item.status) {
        DownloadStatus.COMPLETED -> Quad(
            Color(0xFF2E7D32).copy(alpha = 0.28f),
            Color(0xFF81C784),
            Icons.Default.OfflinePin,
            stringResource(R.string.offline_ready_badge)
        )
        DownloadStatus.DOWNLOADING -> Quad(
            RetroGold.copy(alpha = 0.22f),
            RetroGold,
            Icons.Default.Downloading,
            stringResource(R.string.download_in_progress, item.progressPercent)
        )
        else -> Quad(
            RetroRuby.copy(alpha = 0.24f),
            RetroRuby,
            Icons.Default.ErrorOutline,
            stringResource(R.string.download_failed_badge)
        )
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                color = textColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
