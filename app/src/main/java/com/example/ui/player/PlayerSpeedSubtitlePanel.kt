package com.example.ui.player

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.settings.PlaybackSpeedOption
import com.example.data.settings.SubtitleSizeOption
import com.example.data.settings.SubtitleStyleOption
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.RetroGold

/**
 * Extracted floating overlay for playback speed and subtitle appearance styling.
 */
@Composable
fun PlayerSpeedSubtitlePanel(
    visible: Boolean,
    isLiveTvMode: Boolean,
    playbackSpeed: PlaybackSpeedOption,
    subtitleSize: SubtitleSizeOption,
    subtitleStyle: SubtitleStyleOption,
    onSelectPlaybackSpeed: (PlaybackSpeedOption) -> Unit,
    onSelectSubtitleSize: (SubtitleSizeOption) -> Unit,
    onSelectSubtitleStyle: (SubtitleStyleOption) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val closeFocusRequester = remember { FocusRequester() }
    LaunchedEffect(visible) {
        if (visible) {
            delay(80)
            try {
                closeFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(180)),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CinemaSurface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, RetroGold.copy(alpha = 0.55f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .testTag("player_speed_subtitle_panel")
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = RetroGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.speed_subtitle_title),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .focusRequester(closeFocusRequester)
                            .testTag("player_speed_subtitle_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.speed_subtitle_speed_label),
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (isLiveTvMode) {
                    Text(
                        text = stringResource(R.string.speed_live_disabled_note),
                        color = RetroGold.copy(alpha = 0.85f),
                        fontSize = 11.5.sp
                    )
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlaybackSpeedOption.entries.forEach { option ->
                            PlayerStyleOptionChip(
                                label = stringResource(option.labelRes),
                                selected = playbackSpeed == option,
                                onClick = { onSelectPlaybackSpeed(option) },
                                tag = "player_speed_option_${option.name.lowercase()}"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Subtitles,
                        contentDescription = null,
                        tint = RetroGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.speed_subtitle_size_label),
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubtitleSizeOption.entries.forEach { sizeOption ->
                        PlayerStyleOptionChip(
                            label = stringResource(sizeOption.labelRes),
                            selected = subtitleSize == sizeOption,
                            onClick = { onSelectSubtitleSize(sizeOption) },
                            tag = "player_subtitle_size_${sizeOption.name.lowercase()}"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.speed_subtitle_style_label),
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubtitleStyleOption.entries.forEach { styleOption ->
                        PlayerStyleOptionChip(
                            label = stringResource(styleOption.labelRes),
                            selected = subtitleStyle == styleOption,
                            onClick = { onSelectSubtitleStyle(styleOption) },
                            tag = "player_subtitle_style_${styleOption.name.lowercase()}"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
internal fun applySubtitleAppearance(
    playerView: PlayerView,
    size: SubtitleSizeOption,
    style: SubtitleStyleOption
) {
    val subView = playerView.subtitleView ?: return
    val captionStyle = when (style) {
        SubtitleStyleOption.CLASSIC_YELLOW -> CaptionStyleCompat(
            android.graphics.Color.parseColor("#FFFFD54F"),
            android.graphics.Color.TRANSPARENT,
            android.graphics.Color.TRANSPARENT,
            CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
            android.graphics.Color.BLACK,
            android.graphics.Typeface.DEFAULT_BOLD
        )
        SubtitleStyleOption.CRISP_WHITE -> CaptionStyleCompat(
            android.graphics.Color.WHITE,
            android.graphics.Color.TRANSPARENT,
            android.graphics.Color.TRANSPARENT,
            CaptionStyleCompat.EDGE_TYPE_OUTLINE,
            android.graphics.Color.BLACK,
            android.graphics.Typeface.DEFAULT_BOLD
        )
        SubtitleStyleOption.HIGH_CONTRAST -> CaptionStyleCompat(
            android.graphics.Color.WHITE,
            android.graphics.Color.argb(220, 0, 0, 0),
            android.graphics.Color.TRANSPARENT,
            CaptionStyleCompat.EDGE_TYPE_NONE,
            android.graphics.Color.TRANSPARENT,
            android.graphics.Typeface.DEFAULT_BOLD
        )
    }
    subView.setApplyEmbeddedStyles(false)
    subView.setApplyEmbeddedFontSizes(false)
    subView.setStyle(captionStyle)
    subView.setFractionalTextSize(size.fractionalSize)
}

@Composable
internal fun PlayerStyleOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
            focused -> RetroGold
            selected -> RetroGold.copy(alpha = 0.24f)
            else -> CinemaSurfaceVariant
        },
        border = BorderStroke(
            if (focused || selected) 1.5.dp else 1.dp,
            when {
                focused -> Color.White
                selected -> RetroGold
                else -> CinemaBorder
            }
        ),
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = when {
                    focused -> Color.Black
                    selected -> RetroGold
                    else -> Color.White
                },
                fontSize = 12.5.sp,
                fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
