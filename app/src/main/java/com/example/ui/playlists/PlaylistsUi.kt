package com.example.ui.playlists

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.CustomPlaylistWithItems
import com.example.data.model.CartoonItem
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.RetroCream
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroRuby
import com.example.ui.theme.RetroTeal
import kotlinx.coroutines.delay

fun playlistIconForKey(iconKey: String): ImageVector = when (iconKey) {
    CustomPlaylistEntity.ICON_MORNING -> Icons.Default.WbSunny
    CustomPlaylistEntity.ICON_BEDTIME -> Icons.Default.Bedtime
    CustomPlaylistEntity.ICON_SLAPSTICK -> Icons.Default.AutoAwesome
    CustomPlaylistEntity.ICON_HERO -> Icons.Default.Bolt
    else -> Icons.Default.Star
}

private val playlistIconChoices = listOf(
    CustomPlaylistEntity.ICON_MORNING,
    CustomPlaylistEntity.ICON_BEDTIME,
    CustomPlaylistEntity.ICON_SLAPSTICK,
    CustomPlaylistEntity.ICON_HERO,
    CustomPlaylistEntity.ICON_STAR
)

@Composable
fun CustomPlaylistsSection(
    playlists: List<CustomPlaylistWithItems>,
    isWideScreen: Boolean,
    title: String = stringResource(R.string.playlists_section_title),
    showEmptyState: Boolean = true,
    onOpenPlaylist: (CustomPlaylistWithItems) -> Unit,
    onPlayPlaylist: (CustomPlaylistWithItems) -> Unit,
    onCreatePlaylist: () -> Unit,
    onQuickCreatePreset: ((String, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val horizontalPad = if (isWideScreen) 28.dp else 16.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("custom_playlists_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                    contentDescription = null,
                    tint = RetroGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = if (isWideScreen) 18.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (playlists.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.playlists_count_label, playlists.size),
                        color = RetroGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            var createBtnFocused by remember { mutableStateOf(false) }
            OutlinedButton(
                onClick = onCreatePlaylist,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (createBtnFocused) RetroGold else CinemaSurfaceVariant,
                    contentColor = if (createBtnFocused) CinemaBlack else RetroGold
                ),
                border = BorderStroke(
                    width = if (createBtnFocused) 2.dp else 1.dp,
                    color = if (createBtnFocused) Color.White else RetroGold.copy(alpha = 0.65f)
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .onFocusChanged { createBtnFocused = it.isFocused }
                    .testTag("create_playlist_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.create_playlist_action),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (playlists.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = horizontalPad),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_playlists_row")
            ) {
                items(playlists, key = { it.id }) { playlist ->
                    CustomPlaylistCard(
                        playlist = playlist,
                        isWideScreen = isWideScreen,
                        onOpen = { onOpenPlaylist(playlist) },
                        onPlay = { onPlayPlaylist(playlist) }
                    )
                }
            }
        } else if (showEmptyState) {
            Surface(
                color = CinemaDark,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CinemaBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad)
                    .testTag("custom_playlists_empty_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.playlists_empty_title),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.playlists_empty_subtitle),
                        color = RetroCream.copy(alpha = 0.78f),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                    if (onQuickCreatePreset != null) {
                        val morningLabel = stringResource(R.string.playlist_preset_morning)
                        val bedtimeLabel = stringResource(R.string.playlist_preset_bedtime)
                        val slapstickLabel = stringResource(R.string.playlist_preset_slapstick)
                        val presets = listOf(
                            Triple(morningLabel, CustomPlaylistEntity.ICON_MORNING, "preset_morning"),
                            Triple(bedtimeLabel, CustomPlaylistEntity.ICON_BEDTIME, "preset_bedtime"),
                            Triple(slapstickLabel, CustomPlaylistEntity.ICON_SLAPSTICK, "preset_slapstick")
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.forEach { (presetName, iconKey, tagKey) ->
                                var focused by remember { mutableStateOf(false) }
                                Surface(
                                    color = if (focused) RetroGold else CinemaSurfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        if (focused) 2.dp else 1.dp,
                                        if (focused) Color.White else RetroGold.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .onFocusChanged { focused = it.isFocused }
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onQuickCreatePreset(presetName, iconKey) }
                                        .testTag("quick_$tagKey")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = playlistIconForKey(iconKey),
                                            contentDescription = null,
                                            tint = if (focused) CinemaBlack else RetroGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "+ $presetName",
                                            color = if (focused) CinemaBlack else Color.White,
                                            fontSize = 12.sp,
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
            }
        }
    }
}

@Composable
fun CustomPlaylistCard(
    playlist: CustomPlaylistWithItems,
    isWideScreen: Boolean,
    onOpen: () -> Unit,
    onPlay: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1.0f,
        animationSpec = spring(),
        label = "playlist_card_scale"
    )
    val cardWidth = if (isWideScreen) 232.dp else 204.dp

    Surface(
        color = CinemaSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) RetroGold else CinemaBorder
        ),
        modifier = Modifier
            .width(cardWidth)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .testTag("playlist_card_${playlist.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                RetroRuby.copy(alpha = 0.35f),
                                CinemaDark,
                                RetroGold.copy(alpha = 0.28f)
                            )
                        )
                    )
            ) {
                if (!playlist.coverThumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = playlist.coverThumbnailUrl,
                        contentDescription = playlist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.15f),
                                        Color.Black.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = playlistIconForKey(playlist.iconKey),
                            contentDescription = null,
                            tint = RetroGold.copy(alpha = 0.85f),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                // Theme Icon Badge
                Surface(
                    color = CinemaBlack.copy(alpha = 0.78f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, RetroGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = playlistIconForKey(playlist.iconKey),
                            contentDescription = null,
                            tint = RetroGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Short Count Pill
                Surface(
                    color = CinemaBlack.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.shorts_count, playlist.items.size),
                        color = RetroGold,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                // Quick Play Button when non-empty
                if (playlist.items.isNotEmpty()) {
                    var playFocused by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = onPlay,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                            .size(48.dp)
                            .onFocusChanged { playFocused = it.isFocused }
                            .testTag("playlist_card_play_${playlist.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (playFocused) Color.White else RetroGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = stringResource(R.string.playlist_play_all),
                                tint = CinemaBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = playlist.name,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SmartPlaylistsSection(
    playlists: List<CustomPlaylistWithItems>,
    isWideScreen: Boolean,
    onOpenPlaylist: (CustomPlaylistWithItems) -> Unit,
    onPlayPlaylist: (CustomPlaylistWithItems) -> Unit,
    modifier: Modifier = Modifier
) {
    if (playlists.isEmpty()) return
    val horizontalPad = if (isWideScreen) 28.dp else 16.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_playlists_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = RetroTeal,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(R.string.smart_playlists_section_title),
                color = Color.White,
                fontSize = if (isWideScreen) 18.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                color = RetroTeal.copy(alpha = 0.2f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, RetroTeal.copy(alpha = 0.6f))
            ) {
                Text(
                    text = stringResource(R.string.smart_playlist_auto_badge),
                    color = RetroTeal,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPad),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("smart_playlists_row")
        ) {
            items(playlists, key = { it.id }) { playlist ->
                SmartPlaylistCard(
                    playlist = playlist,
                    isWideScreen = isWideScreen,
                    onOpen = { onOpenPlaylist(playlist) },
                    onPlay = { onPlayPlaylist(playlist) }
                )
            }
        }
    }
}

@Composable
private fun SmartPlaylistCard(
    playlist: CustomPlaylistWithItems,
    isWideScreen: Boolean,
    onOpen: () -> Unit,
    onPlay: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1.0f,
        animationSpec = spring(),
        label = "smart_playlist_card_scale"
    )
    val cardWidth = if (isWideScreen) 232.dp else 204.dp

    Surface(
        color = CinemaSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) RetroGold else RetroTeal.copy(alpha = 0.55f)
        ),
        modifier = Modifier
            .width(cardWidth)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .testTag("smart_playlist_card_${playlist.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                RetroTeal.copy(alpha = 0.35f),
                                CinemaDark,
                                RetroGold.copy(alpha = 0.25f)
                            )
                        )
                    )
            ) {
                if (!playlist.coverThumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = playlist.coverThumbnailUrl,
                        contentDescription = playlist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.12f),
                                        Color.Black.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                }

                // AUTO pill badge
                Surface(
                    color = RetroTeal.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.smart_playlist_auto_badge),
                        color = CinemaBlack,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Short Count Pill
                Surface(
                    color = CinemaBlack.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.shorts_count, playlist.items.size),
                        color = RetroGold,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                if (playlist.items.isNotEmpty()) {
                    var playFocused by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = onPlay,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                            .size(48.dp)
                            .onFocusChanged { playFocused = it.isFocused }
                            .testTag("smart_playlist_play_${playlist.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (playFocused) Color.White else RetroTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = stringResource(R.string.playlist_play_all),
                                tint = CinemaBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = playlist.name,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CreatePlaylistDialog(
    initialCartoon: CartoonItem? = null,
    onCreate: (name: String, iconKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf(CustomPlaylistEntity.ICON_MORNING) }
    val morningPreset = stringResource(R.string.playlist_preset_morning)
    val bedtimePreset = stringResource(R.string.playlist_preset_bedtime)
    val slapstickPreset = stringResource(R.string.playlist_preset_slapstick)
    val heroesPreset = stringResource(R.string.playlist_preset_heroes)

    val presets = remember(morningPreset, bedtimePreset, slapstickPreset, heroesPreset) {
        listOf(
            morningPreset to CustomPlaylistEntity.ICON_MORNING,
            bedtimePreset to CustomPlaylistEntity.ICON_BEDTIME,
            slapstickPreset to CustomPlaylistEntity.ICON_SLAPSTICK,
            heroesPreset to CustomPlaylistEntity.ICON_HERO
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { onDismiss() }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CinemaDark,
                border = BorderStroke(1.5.dp, RetroGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = (maxHeight * 0.92f).coerceAtMost(580.dp))
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) {}
                    .testTag("create_playlist_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                contentDescription = null,
                                tint = RetroGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.create_playlist_title),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        var closeFocused by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .onFocusChanged { closeFocused = it.isFocused }
                                .background(
                                    if (closeFocused) RetroGold else CinemaSurfaceVariant,
                                    CircleShape
                                )
                                .testTag("create_playlist_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = if (closeFocused) CinemaBlack else Color.White
                            )
                        }
                    }

                    if (initialCartoon != null) {
                        Surface(
                            color = CinemaSurfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CinemaBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(
                                    model = initialCartoon.thumbnailUrl,
                                    contentDescription = initialCartoon.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 56.dp, height = 36.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Text(
                                    text = initialCartoon.title,
                                    color = RetroCream,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 40) nameInput = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.create_playlist_name_hint),
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 13.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RetroGold,
                            unfocusedBorderColor = CinemaBorder,
                            focusedContainerColor = CinemaSurfaceVariant,
                            unfocusedContainerColor = CinemaSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_playlist_name_input")
                    )

                    Text(
                        text = stringResource(R.string.create_playlist_presets_label),
                        color = RetroGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { (presetLabel, iconKey) ->
                            var chipFocused by remember { mutableStateOf(false) }
                            val selected = nameInput.equals(presetLabel, ignoreCase = true)
                            Surface(
                                color = when {
                                    chipFocused -> RetroGold
                                    selected -> RetroGold.copy(alpha = 0.24f)
                                    else -> CinemaSurfaceVariant
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    if (chipFocused || selected) 1.5.dp else 1.dp,
                                    when {
                                        chipFocused -> Color.White
                                        selected -> RetroGold
                                        else -> CinemaBorder
                                    }
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .onFocusChanged { chipFocused = it.isFocused }
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        nameInput = presetLabel
                                        selectedIconKey = iconKey
                                    }
                                    .testTag("create_playlist_preset_$iconKey")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = playlistIconForKey(iconKey),
                                        contentDescription = null,
                                        tint = if (chipFocused) CinemaBlack else RetroGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = presetLabel,
                                        color = if (chipFocused) CinemaBlack else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.playlist_icon_label),
                        color = RetroGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        playlistIconChoices.forEach { iconKey ->
                            var iconFocused by remember { mutableStateOf(false) }
                            val isSelected = selectedIconKey == iconKey
                            Surface(
                                color = when {
                                    iconFocused -> RetroGold
                                    isSelected -> RetroGold.copy(alpha = 0.25f)
                                    else -> CinemaSurfaceVariant
                                },
                                shape = CircleShape,
                                border = BorderStroke(
                                    if (iconFocused || isSelected) 2.dp else 1.dp,
                                    when {
                                        iconFocused -> Color.White
                                        isSelected -> RetroGold
                                        else -> CinemaBorder
                                    }
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .onFocusChanged { iconFocused = it.isFocused }
                                    .clip(CircleShape)
                                    .clickable { selectedIconKey = iconKey }
                                    .testTag("create_playlist_icon_$iconKey")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = playlistIconForKey(iconKey),
                                        contentDescription = iconKey,
                                        tint = when {
                                            iconFocused -> CinemaBlack
                                            isSelected -> RetroGold
                                            else -> Color.White
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    var confirmFocused by remember { mutableStateOf(false) }
                    Button(
                        onClick = { onCreate(nameInput.trim(), selectedIconKey) },
                        enabled = nameInput.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RetroGold,
                            contentColor = CinemaBlack,
                            disabledContainerColor = CinemaSurfaceVariant,
                            disabledContentColor = Color.White.copy(alpha = 0.4f)
                        ),
                        border = if (confirmFocused) BorderStroke(2.dp, Color.White) else null,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .onFocusChanged { confirmFocused = it.isFocused }
                            .testTag("create_playlist_confirm_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.playlist_create_confirm),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddToPlaylistDialog(
    cartoon: CartoonItem,
    playlists: List<CustomPlaylistWithItems>,
    onTogglePlaylist: (CustomPlaylistWithItems) -> Unit,
    onCreateNewAndAdd: (name: String, iconKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    var creatingInline by remember { mutableStateOf(playlists.isEmpty()) }

    if (creatingInline) {
        CreatePlaylistDialog(
            initialCartoon = cartoon,
            onCreate = onCreateNewAndAdd,
            onDismiss = {
                if (playlists.isNotEmpty()) {
                    creatingInline = false
                } else {
                    onDismiss()
                }
            }
        )
        return
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { onDismiss() }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CinemaDark,
                border = BorderStroke(1.5.dp, RetroGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = (maxHeight * 0.88f).coerceAtMost(560.dp))
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) {}
                    .testTag("add_to_playlist_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.add_to_playlist_title),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = cartoon.title,
                                color = RetroGold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        var closeFocused by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .onFocusChanged { closeFocused = it.isFocused }
                                .background(
                                    if (closeFocused) RetroGold else CinemaSurfaceVariant,
                                    CircleShape
                                )
                                .testTag("add_to_playlist_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = if (closeFocused) CinemaBlack else Color.White
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(playlists, key = { it.id }) { playlist ->
                            val isMember = playlist.items.any { it.id == cartoon.id }
                            var rowFocused by remember { mutableStateOf(false) }
                            Surface(
                                color = when {
                                    rowFocused -> RetroGold.copy(alpha = 0.25f)
                                    isMember -> CinemaSurfaceVariant
                                    else -> CinemaSurface
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (rowFocused || isMember) 1.5.dp else 1.dp,
                                    color = when {
                                        rowFocused -> Color.White
                                        isMember -> RetroGold
                                        else -> CinemaBorder
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .onFocusChanged { rowFocused = it.isFocused }
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onTogglePlaylist(playlist) }
                                    .testTag("add_to_playlist_row_${playlist.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = playlistIconForKey(playlist.iconKey),
                                        contentDescription = null,
                                        tint = RetroGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = playlist.name,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stringResource(R.string.shorts_count, playlist.items.size),
                                            color = RetroCream.copy(alpha = 0.7f),
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isMember) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isMember) RetroGold else Color.White.copy(alpha = 0.55f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    var newBtnFocused by remember { mutableStateOf(false) }
                    OutlinedButton(
                        onClick = { creatingInline = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (newBtnFocused) RetroGold else CinemaSurfaceVariant,
                            contentColor = if (newBtnFocused) CinemaBlack else RetroGold
                        ),
                        border = BorderStroke(
                            if (newBtnFocused) 2.dp else 1.dp,
                            if (newBtnFocused) Color.White else RetroGold
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .onFocusChanged { newBtnFocused = it.isFocused }
                            .testTag("add_to_playlist_create_new_button")
                    ) {
                        Text(
                            text = stringResource(R.string.add_to_playlist_new_quick),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistDetailDialog(
    playlist: CustomPlaylistWithItems,
    isReadOnly: Boolean = false,
    onPlayAll: () -> Unit,
    onShufflePlay: () -> Unit,
    onPlayFromIndex: (Int) -> Unit,
    onMoveItem: (cartoonId: String, moveUp: Boolean) -> Unit,
    onRemoveItem: (cartoonId: String) -> Unit,
    onDeletePlaylist: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmDeleteArmed by remember(playlist.id) { mutableStateOf(false) }
    val primaryFocusRequester = remember { FocusRequester() }

    LaunchedEffect(playlist.id) {
        delay(140)
        try {
            primaryFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { onDismiss() }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val isWide = maxWidth >= 600.dp
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CinemaDark,
                border = BorderStroke(1.5.dp, RetroGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .widthIn(max = if (isWide) 680.dp else 540.dp)
                    .fillMaxWidth(if (isWide) 0.90f else 0.96f)
                    .heightIn(max = (maxHeight * 0.92f).coerceAtMost(660.dp))
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) {}
                    .testTag("playlist_detail_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = RetroGold.copy(alpha = 0.18f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, RetroGold),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = playlistIconForKey(playlist.iconKey),
                                        contentDescription = null,
                                        tint = RetroGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playlist.name,
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(R.string.shorts_count, playlist.items.size),
                                    color = RetroGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        var closeFocused by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .onFocusChanged { closeFocused = it.isFocused }
                                .background(
                                    if (closeFocused) RetroGold else CinemaSurfaceVariant,
                                    CircleShape
                                )
                                .testTag("playlist_detail_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = if (closeFocused) CinemaBlack else Color.White
                            )
                        }
                    }

                    // Primary Actions Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        var playFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = onPlayAll,
                            enabled = playlist.items.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RetroGold,
                                contentColor = CinemaBlack
                            ),
                            border = if (playFocused) BorderStroke(2.dp, Color.White) else null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .focusRequester(primaryFocusRequester)
                                .onFocusChanged { playFocused = it.isFocused }
                                .testTag("playlist_play_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.playlist_play_all),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        var shuffleFocused by remember { mutableStateOf(false) }
                        OutlinedButton(
                            onClick = onShufflePlay,
                            enabled = playlist.items.size > 1,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (shuffleFocused) RetroGold else CinemaSurfaceVariant,
                                contentColor = if (shuffleFocused) CinemaBlack else Color.White
                            ),
                            border = BorderStroke(
                                if (shuffleFocused) 2.dp else 1.dp,
                                if (shuffleFocused) Color.White else RetroGold.copy(alpha = 0.6f)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .onFocusChanged { shuffleFocused = it.isFocused }
                                .testTag("playlist_shuffle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.playlist_shuffle_play),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        if (!isReadOnly) {
                            var deleteFocused by remember { mutableStateOf(false) }
                            OutlinedButton(
                                onClick = {
                                    if (confirmDeleteArmed) {
                                        onDeletePlaylist()
                                    } else {
                                        confirmDeleteArmed = true
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = when {
                                        confirmDeleteArmed -> RetroRuby
                                        deleteFocused -> RetroRuby.copy(alpha = 0.35f)
                                        else -> CinemaSurfaceVariant
                                    },
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(
                                    if (deleteFocused || confirmDeleteArmed) 2.dp else 1.dp,
                                    if (deleteFocused) Color.White else RetroRuby
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .onFocusChanged { deleteFocused = it.isFocused }
                                    .testTag("playlist_delete_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (confirmDeleteArmed) R.string.playlist_confirm_delete else R.string.playlist_delete_action
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Playlist Shorts List
                    if (playlist.items.isEmpty()) {
                        Surface(
                            color = CinemaSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CinemaBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("playlist_detail_empty")
                        ) {
                            Text(
                                text = stringResource(R.string.playlist_empty_items),
                                color = RetroCream.copy(alpha = 0.8f),
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(playlist.items, key = { _, item -> item.id }) { index, item ->
                                var itemFocused by remember { mutableStateOf(false) }
                                Surface(
                                    color = if (itemFocused) CinemaSurfaceVariant else CinemaSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        if (itemFocused) 1.5.dp else 1.dp,
                                        if (itemFocused) RetroGold else CinemaBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { itemFocused = it.isFocused }
                                        .testTag("playlist_item_row_${item.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onPlayFromIndex(index) }
                                            .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            color = RetroGold,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.width(24.dp)
                                        )

                                        AsyncImage(
                                            model = item.thumbnailUrl,
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(width = 64.dp, height = 40.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title,
                                                color = Color.White,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${item.year} • ${item.runtime}",
                                                color = RetroCream.copy(alpha = 0.7f),
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (!isReadOnly) {
                                            if (index > 0) {
                                                IconButton(
                                                    onClick = { onMoveItem(item.id, true) },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("playlist_move_up_${item.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ArrowUpward,
                                                        contentDescription = stringResource(R.string.playlist_move_up_desc),
                                                        tint = RetroCream,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }

                                            if (index < playlist.items.lastIndex) {
                                                IconButton(
                                                    onClick = { onMoveItem(item.id, false) },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("playlist_move_down_${item.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ArrowDownward,
                                                        contentDescription = stringResource(R.string.playlist_move_down_desc),
                                                        tint = RetroCream,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }

                                            IconButton(
                                                onClick = { onRemoveItem(item.id) },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("playlist_remove_item_${item.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = stringResource(R.string.playlist_remove_item_desc),
                                                    tint = RetroRuby,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
