package com.example.ui.family

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.settings.KidsSafeSettings
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroRuby
import com.example.ui.theme.RetroTeal

private val GoldAccent = RetroGold
private val RetroBg = CinemaBlack
private val RetroCardBorder = CinemaBorder
private val RetroCardSurface = CinemaSurface
private val RetroGreen = Color(0xFF66BB6A)
private val RetroRed = RetroRuby
private val RetroTextMuted = CinemaTextMuted
private val RetroTextPrimary = CinemaTextPrimary
private val RetroTextSecondary = CinemaTextSecondary

enum class PinDialogPurpose {
    SETUP_PIN,
    CHANGE_PIN_OLD,
    CHANGE_PIN_NEW,
    ENABLE_KIDS_MODE,
    DISABLE_KIDS_MODE,
    OPEN_SETTINGS,
    UNLOCK_BEDTIME,
    RESET_WATCH_TIME
}

@Composable
fun ParentalPinDialog(
    purpose: PinDialogPurpose,
    onPinSubmitted: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var enteredPin by remember(purpose) { mutableStateOf("") }
    var isError by remember(purpose) { mutableStateOf(false) }

    val titleRes = when (purpose) {
        PinDialogPurpose.SETUP_PIN -> R.string.kids_pin_setup_title
        PinDialogPurpose.CHANGE_PIN_OLD -> R.string.kids_pin_current_title
        PinDialogPurpose.CHANGE_PIN_NEW -> R.string.kids_pin_new_title
        PinDialogPurpose.ENABLE_KIDS_MODE -> R.string.kids_pin_enable_title
        PinDialogPurpose.DISABLE_KIDS_MODE -> R.string.kids_pin_disable_title
        PinDialogPurpose.OPEN_SETTINGS -> R.string.kids_pin_settings_title
        PinDialogPurpose.UNLOCK_BEDTIME -> R.string.kids_pin_bedtime_unlock_title
        PinDialogPurpose.RESET_WATCH_TIME -> R.string.kids_pin_reset_time_title
    }

    val subtitleRes = when (purpose) {
        PinDialogPurpose.SETUP_PIN, PinDialogPurpose.CHANGE_PIN_NEW -> R.string.kids_pin_setup_desc
        PinDialogPurpose.UNLOCK_BEDTIME -> R.string.kids_pin_bedtime_unlock_desc
        else -> R.string.kids_pin_enter_desc
    }

    fun submitIfComplete(pin: String) {
        if (pin.length == 4) {
            val accepted = onPinSubmitted(pin)
            if (!accepted) {
                isError = true
                enteredPin = ""
            }
        }
    }

    fun appendDigit(digit: String) {
        if (enteredPin.length < 4) {
            isError = false
            val next = enteredPin + digit
            enteredPin = next
            submitIfComplete(next)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val firstDigitFocusRequester = remember { FocusRequester() }
        LaunchedEffect(purpose) {
            delay(100)
            try {
                firstDigitFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .testTag("parental_pin_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = RetroCardSurface,
            border = BorderStroke(1.5.dp, if (isError) RetroRed else GoldAccent.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = RetroTextPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("pin_dialog_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = RetroTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(subtitleRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = RetroTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 4 PIN dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("pin_dots_row")
                ) {
                    repeat(4) { index ->
                        val filled = index < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isError -> RetroRed.copy(alpha = 0.35f)
                                        filled -> GoldAccent
                                        else -> RetroBg
                                    }
                                )
                                .border(
                                    width = 2.dp,
                                    color = when {
                                        isError -> RetroRed
                                        filled -> GoldAccent
                                        else -> RetroCardBorder
                                    },
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isError) stringResource(R.string.kids_pin_wrong) else " ",
                    style = MaterialTheme.typography.labelMedium,
                    color = RetroRed,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("pin_error_text")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3x4 keypad grid (48.dp+ touch targets, D-pad focusable)
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("CLEAR", "0", "BACK")
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "CLEAR" -> KeypadActionButton(
                                        label = stringResource(R.string.kids_pin_clear),
                                        onClick = {
                                            isError = false
                                            enteredPin = ""
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("pin_key_clear")
                                    )
                                    "BACK" -> KeypadIconButton(
                                        onClick = {
                                            isError = false
                                            if (enteredPin.isNotEmpty()) {
                                                enteredPin = enteredPin.dropLast(1)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("pin_key_backspace")
                                    )
                                    else -> KeypadDigitButton(
                                        digit = key,
                                        onClick = { appendDigit(key) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(
                                                if (key == "1") Modifier.focusRequester(firstDigitFocusRequester)
                                                else Modifier
                                            )
                                            .testTag("pin_key_$key")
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

@Composable
private fun KeypadDigitButton(
    digit: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (focused) GoldAccent.copy(alpha = 0.25f) else RetroBg,
        border = BorderStroke(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) GoldAccent else RetroCardBorder
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (focused) GoldAccent else RetroTextPrimary
            )
        }
    }
}

@Composable
private fun KeypadActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (focused) RetroTeal.copy(alpha = 0.25f) else RetroBg.copy(alpha = 0.7f),
        border = BorderStroke(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) GoldAccent else RetroCardBorder
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (focused) GoldAccent else RetroTextSecondary
            )
        }
    }
}

@Composable
private fun KeypadIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (focused) RetroRed.copy(alpha = 0.22f) else RetroBg.copy(alpha = 0.7f),
        border = BorderStroke(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) GoldAccent else RetroCardBorder
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = stringResource(R.string.kids_pin_backspace_desc),
                tint = if (focused) GoldAccent else RetroTextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun BedtimeLockDialog(
    settings: KidsSafeSettings,
    onRequestBonusMinutes: () -> Unit,
    onRequestDisableKidsMode: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .testTag("bedtime_lock_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = RetroCardSurface,
            border = BorderStroke(1.5.dp, RetroTeal.copy(alpha = 0.8f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = RetroTeal.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, RetroTeal.copy(alpha = 0.5f)),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Bedtime,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.bedtime_lock_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = RetroTextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.bedtime_lock_message,
                        settings.watchedMinutesToday,
                        settings.dailyLimitMinutes + settings.bonusMinutesGranted
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RetroTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onRequestBonusMinutes,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("bedtime_bonus_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreTime,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.bedtime_lock_bonus_15),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onRequestDisableKidsMode,
                    border = BorderStroke(1.dp, RetroCardBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("bedtime_turn_off_kids_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = RetroTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.bedtime_lock_turn_off_kids),
                        color = RetroTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("bedtime_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.close),
                        color = RetroTextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun KidsModeHeaderBadge(
    settings: KidsSafeSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val remainingMinutes = if (settings.dailyLimitMinutes > 0) {
        ((settings.remainingMs + 59_999L) / 60_000L).toInt().coerceAtLeast(0)
    } else null

    val badgeColor = if (settings.isDailyLimitReached) RetroRed else RetroGreen
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .testTag("kids_mode_header_badge"),
        shape = RoundedCornerShape(24.dp),
        color = badgeColor.copy(alpha = if (focused) 0.30f else 0.16f),
        border = BorderStroke(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) GoldAccent else badgeColor.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (settings.isDailyLimitReached) Icons.Default.Bedtime else Icons.Default.ChildCare,
                contentDescription = stringResource(R.string.kids_mode_badge_desc),
                tint = if (focused) GoldAccent else badgeColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (remainingMinutes != null) {
                    stringResource(R.string.kids_mode_badge_with_time, remainingMinutes)
                } else {
                    stringResource(R.string.kids_mode_badge)
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (focused) GoldAccent else RetroTextPrimary
            )
        }
    }
}
