package com.example.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.settings.SleepTimerMode
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.RetroGold
import kotlinx.coroutines.delay

/**
 * Extracted floating overlay for choosing a bedtime sleep timer mode during playback.
 */
@Composable
fun PlayerSleepTimerPanel(
    visible: Boolean,
    sleepTimerMode: SleepTimerMode,
    onSelectSleepTimer: (SleepTimerMode) -> Unit,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
            modifier = Modifier.testTag("player_sleep_timer_panel")
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = null,
                        tint = RetroGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.sleep_timer_title),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(32.dp)
                            .focusRequester(closeFocusRequester)
                            .testTag("player_sleep_timer_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SleepTimerMode.entries.forEach { mode ->
                        PlayerStyleOptionChip(
                            label = mode.formatLabel(context),
                            selected = sleepTimerMode == mode,
                            onClick = { onSelectSleepTimer(mode) },
                            tag = "player_sleep_option_${mode.name.lowercase()}"
                        )
                    }
                }
            }
        }
    }
}
