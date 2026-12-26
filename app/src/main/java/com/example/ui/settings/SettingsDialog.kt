package com.example.ui.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.ai.ArchivalHistorianHelper
import com.example.data.download.DownloadHelper
import com.example.data.settings.DailyWatchLimitOption
import com.example.data.settings.DownloadStorageCapOption
import com.example.data.settings.KidsSafeSettings
import com.example.data.settings.PlaybackSpeedOption
import com.example.data.settings.SleepTimerMode
import com.example.data.settings.SubtitleSizeOption
import com.example.data.settings.SubtitleStyleOption
import com.example.ui.AspectMode
import com.example.ui.FilmEffect
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroRuby
import com.example.ui.theme.RetroTeal
import kotlinx.coroutines.delay

@Composable
fun SettingsDialog(
    filmEffect: FilmEffect,
    aspectMode: AspectMode,
    autoPlayMarathon: Boolean,
    defaultCaptionsEnabled: Boolean,
    sleepTimerMode: SleepTimerMode,
    sleepTimerRemainingMs: Long,
    completedDownloadsCount: Int,
    completedDownloadsBytes: Long,
    wifiOnlyDownloads: Boolean = false,
    downloadStorageCapMb: Int = 0,
    recentlyWatchedCount: Int,
    isSupporter: Boolean,
    kidsSafeSettings: KidsSafeSettings = KidsSafeSettings(),
    playbackSpeed: PlaybackSpeedOption = PlaybackSpeedOption.SPEED_100,
    subtitleSize: SubtitleSizeOption = SubtitleSizeOption.NORMAL,
    subtitleStyle: SubtitleStyleOption = SubtitleStyleOption.CLASSIC_YELLOW,
    onSelectFilmEffect: (FilmEffect) -> Unit,
    onSelectAspectMode: (AspectMode) -> Unit,
    onSelectPlaybackSpeed: (PlaybackSpeedOption) -> Unit = {},
    onSelectSubtitleSize: (SubtitleSizeOption) -> Unit = {},
    onSelectSubtitleStyle: (SubtitleStyleOption) -> Unit = {},
    onToggleAutoPlayMarathon: (Boolean) -> Unit,
    onToggleDefaultCaptions: (Boolean) -> Unit,
    onToggleWifiOnlyDownloads: (Boolean) -> Unit = {},
    onSelectDownloadStorageCap: (Int) -> Unit = {},
    onSelectSleepTimer: (SleepTimerMode) -> Unit,
    onRequestToggleKidsMode: () -> Unit = {},
    onRequestSetOrChangePin: () -> Unit = {},
    onSelectDailyWatchLimit: (Int) -> Unit = {},
    onRequestResetDailyWatchTime: () -> Unit = {},
    onClearAllDownloads: () -> Unit,
    onRefreshCatalog: () -> Unit,
    onClearWatchHistory: () -> Unit,
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    onShowWelcomeGuide: () -> Unit = {},
    onOpenDonation: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var byokInput by remember { mutableStateOf(ArchivalHistorianHelper.getUserApiKey(context)) }
    var hasSavedByok by remember { mutableStateOf(ArchivalHistorianHelper.hasUserApiKey(context)) }
    var confirmClearDownloads by remember { mutableStateOf(false) }

    LaunchedEffect(confirmClearDownloads) {
        if (confirmClearDownloads) {
            delay(4000L)
            confirmClearDownloads = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { onDismiss() }
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .heightIn(max = 720.dp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) {}
                    .testTag("settings_dialog"),
                shape = RoundedCornerShape(22.dp),
                color = CinemaSurface,
                border = BorderStroke(1.dp, RetroGold.copy(alpha = 0.32f)),
                shadowElevation = 24.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        RetroGold.copy(alpha = 0.14f),
                                        CinemaDark,
                                        RetroTeal.copy(alpha = 0.10f)
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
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
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(RetroGold.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = RetroGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.settings_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CinemaTextPrimary
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CinemaTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            var closeFocused by remember { mutableStateOf(false) }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .onFocusChanged { closeFocused = it.isFocused }
                                    .clip(CircleShape)
                                    .background(
                                        if (closeFocused) RetroGold else CinemaSurfaceVariant
                                    )
                                    .testTag("settings_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.close),
                                    tint = if (closeFocused) Color.Black else CinemaTextPrimary
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = CinemaBorder.copy(alpha = 0.7f))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // 1. Playback Defaults
                        SettingsSectionCard(
                            icon = Icons.Default.Tv,
                            title = stringResource(R.string.settings_section_playback)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_default_filter),
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilmEffect.entries.forEach { effect ->
                                    SettingsChoiceChip(
                                        label = stringResource(effect.titleRes),
                                        selected = filmEffect == effect,
                                        onClick = { onSelectFilmEffect(effect) },
                                        testTag = "settings_filter_${effect.name.lowercase()}"
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.settings_default_aspect),
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AspectMode.entries.forEach { mode ->
                                    SettingsChoiceChip(
                                        label = stringResource(mode.titleRes),
                                        selected = aspectMode == mode,
                                        onClick = { onSelectAspectMode(mode) },
                                        testTag = "settings_aspect_${mode.name.lowercase()}"
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_autoplay_marathon),
                                subtitle = stringResource(R.string.settings_autoplay_marathon_desc),
                                checked = autoPlayMarathon,
                                onCheckedChange = onToggleAutoPlayMarathon,
                                testTag = "settings_autoplay_toggle"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_captions_default),
                                subtitle = stringResource(R.string.settings_captions_default_desc),
                                checked = defaultCaptionsEnabled,
                                onCheckedChange = onToggleDefaultCaptions,
                                testTag = "settings_captions_toggle"
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.speed_subtitle_speed_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlaybackSpeedOption.entries.forEach { option ->
                                    SettingsChoiceChip(
                                        label = stringResource(option.labelRes),
                                        selected = playbackSpeed == option,
                                        onClick = { onSelectPlaybackSpeed(option) },
                                        testTag = "settings_speed_${option.name.lowercase()}"
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.speed_subtitle_size_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SubtitleSizeOption.entries.forEach { sizeOption ->
                                    SettingsChoiceChip(
                                        label = stringResource(sizeOption.labelRes),
                                        selected = subtitleSize == sizeOption,
                                        onClick = { onSelectSubtitleSize(sizeOption) },
                                        testTag = "settings_subtitle_size_${sizeOption.name.lowercase()}"
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.speed_subtitle_style_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SubtitleStyleOption.entries.forEach { styleOption ->
                                    SettingsChoiceChip(
                                        label = stringResource(styleOption.labelRes),
                                        selected = subtitleStyle == styleOption,
                                        onClick = { onSelectSubtitleStyle(styleOption) },
                                        testTag = "settings_subtitle_style_${styleOption.name.lowercase()}"
                                    )
                                }
                            }
                        }

                        // 2. Bedtime Sleep Timer
                        SettingsSectionCard(
                            icon = Icons.Default.Bedtime,
                            title = stringResource(R.string.settings_section_sleep_timer),
                            trailingBadge = if (sleepTimerMode != SleepTimerMode.OFF) {
                                formatSleepTimerBadge(context, sleepTimerMode, sleepTimerRemainingMs)
                            } else {
                                null
                            }
                        ) {
                            Text(
                                text = stringResource(R.string.settings_sleep_timer_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SleepTimerMode.entries.forEach { mode ->
                                    SettingsChoiceChip(
                                        label = mode.formatLabel(context),
                                        selected = sleepTimerMode == mode,
                                        onClick = { onSelectSleepTimer(mode) },
                                        testTag = "settings_sleep_${mode.name.lowercase()}"
                                    )
                                }
                            }
                        }

                        // 2b. Kids Safe Mode & Family Controls
                        SettingsSectionCard(
                            icon = Icons.Default.ChildCare,
                            title = stringResource(R.string.kids_settings_section_title),
                            trailingBadge = if (kidsSafeSettings.isEnabled) {
                                stringResource(R.string.kids_mode_badge)
                            } else {
                                null
                            }
                        ) {
                            SettingsSwitchRow(
                                title = stringResource(R.string.kids_mode_toggle_title),
                                subtitle = stringResource(R.string.kids_mode_toggle_desc),
                                checked = kidsSafeSettings.isEnabled,
                                onCheckedChange = { onRequestToggleKidsMode() },
                                testTag = "settings_kids_mode_toggle"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            SettingsActionButton(
                                icon = Icons.Default.Lock,
                                label = stringResource(
                                    if (kidsSafeSettings.hasPinSet) R.string.kids_change_pin_action
                                    else R.string.kids_set_pin_action
                                ),
                                accentColor = RetroGold,
                                onClick = onRequestSetOrChangePin,
                                testTag = "settings_kids_pin_button"
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.kids_daily_limit_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DailyWatchLimitOption.entries.forEach { opt ->
                                    SettingsChoiceChip(
                                        label = opt.formatLabel(context),
                                        selected = kidsSafeSettings.dailyLimitMinutes == opt.minutes,
                                        onClick = { onSelectDailyWatchLimit(opt.minutes) },
                                        testTag = "settings_kids_limit_${opt.minutes}"
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            val effectiveLimitMinutes = if (kidsSafeSettings.dailyLimitMinutes > 0) {
                                kidsSafeSettings.dailyLimitMinutes + kidsSafeSettings.bonusMinutesGranted
                            } else 0
                            val summaryText = if (effectiveLimitMinutes > 0) {
                                stringResource(
                                    R.string.kids_watched_today_with_limit,
                                    kidsSafeSettings.watchedMinutesToday,
                                    effectiveLimitMinutes
                                )
                            } else {
                                stringResource(
                                    R.string.kids_watched_today_unlimited,
                                    kidsSafeSettings.watchedMinutesToday
                                )
                            }
                            Text(
                                text = summaryText,
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextPrimary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.testTag("settings_kids_watch_summary")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            SettingsActionButton(
                                icon = Icons.Default.RestartAlt,
                                label = stringResource(R.string.kids_reset_watch_time_action),
                                accentColor = RetroTeal,
                                enabled = kidsSafeSettings.dailyWatchedMs > 0L || kidsSafeSettings.bonusMinutesGranted > 0,
                                onClick = onRequestResetDailyWatchTime,
                                testTag = "settings_kids_reset_time_button"
                            )
                        }

                        // 3. Storage & Live Catalog
                        SettingsSectionCard(
                            icon = Icons.Default.Storage,
                            title = stringResource(R.string.settings_section_storage)
                        ) {
                            val storageFormatted = DownloadHelper.formatStorageSize(context, completedDownloadsBytes)
                            Text(
                                text = stringResource(
                                    R.string.settings_offline_storage_summary,
                                    completedDownloadsCount,
                                    storageFormatted
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinemaTextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_wifi_only_downloads),
                                subtitle = stringResource(R.string.settings_wifi_only_downloads_desc),
                                checked = wifiOnlyDownloads,
                                onCheckedChange = onToggleWifiOnlyDownloads,
                                testTag = "settings_wifi_only_toggle"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.settings_storage_cap_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DownloadStorageCapOption.entries.forEach { option ->
                                    SettingsChoiceChip(
                                        label = option.formatLabel(context),
                                        selected = downloadStorageCapMb == option.megabytes,
                                        onClick = { onSelectDownloadStorageCap(option.megabytes) },
                                        testTag = "settings_storage_cap_${option.megabytes}"
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SettingsActionButton(
                                    icon = Icons.Default.Refresh,
                                    label = stringResource(R.string.settings_refresh_catalog),
                                    accentColor = RetroGold,
                                    onClick = {
                                        onRefreshCatalog()
                                        onDismiss()
                                    },
                                    testTag = "settings_refresh_catalog_button"
                                )
                                SettingsActionButton(
                                    icon = Icons.Default.DeleteOutline,
                                    label = if (confirmClearDownloads) {
                                        stringResource(R.string.settings_confirm_clear_downloads)
                                    } else {
                                        stringResource(R.string.settings_clear_downloads)
                                    },
                                    accentColor = RetroRuby,
                                    enabled = completedDownloadsCount > 0,
                                    onClick = {
                                        if (confirmClearDownloads) {
                                            confirmClearDownloads = false
                                            onClearAllDownloads()
                                        } else {
                                            confirmClearDownloads = true
                                        }
                                    },
                                    testTag = "settings_clear_downloads_button"
                                )
                                SettingsActionButton(
                                    icon = Icons.Default.History,
                                    label = stringResource(R.string.clear_history),
                                    accentColor = RetroTeal,
                                    enabled = recentlyWatchedCount > 0,
                                    onClick = onClearWatchHistory,
                                    testTag = "settings_clear_history_button"
                                )
                                HorizontalDivider(color = CinemaBorder.copy(alpha = 0.5f))
                                Text(
                                    text = stringResource(R.string.backup_section_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CinemaTextSecondary
                                )
                                SettingsActionButton(
                                    icon = Icons.Default.FileUpload,
                                    label = stringResource(R.string.backup_export_button),
                                    accentColor = RetroGold,
                                    onClick = onExportBackup,
                                    testTag = "settings_export_backup_button"
                                )
                                SettingsActionButton(
                                    icon = Icons.Default.FileDownload,
                                    label = stringResource(R.string.backup_import_button),
                                    accentColor = RetroTeal,
                                    onClick = onImportBackup,
                                    testTag = "settings_import_backup_button"
                                )
                            }
                        }

                        // 4. Archival Film Historian (BYOK) - hidden when Kids Safe Mode is enabled
                        if (!kidsSafeSettings.isEnabled) {
                            SettingsSectionCard(
                                icon = Icons.Default.AutoAwesome,
                                title = stringResource(R.string.settings_section_historian),
                                trailingBadge = if (hasSavedByok) {
                                    stringResource(R.string.mode_byok)
                                } else {
                                    stringResource(R.string.mode_free_historian)
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.byok_disclaimer),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CinemaTextSecondary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = byokInput,
                                    onValueChange = { byokInput = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_byok_input"),
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.byok_hint),
                                            color = CinemaTextMuted,
                                            fontSize = 13.sp
                                        )
                                    },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RetroGold,
                                        unfocusedBorderColor = CinemaBorder,
                                        focusedTextColor = CinemaTextPrimary,
                                        unfocusedTextColor = CinemaTextPrimary,
                                        cursorColor = RetroGold
                                    )
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SettingsChoiceChip(
                                        label = stringResource(R.string.save),
                                        selected = true,
                                        onClick = {
                                            ArchivalHistorianHelper.setUserApiKey(context, byokInput)
                                            hasSavedByok = ArchivalHistorianHelper.hasUserApiKey(context)
                                            val msgRes = if (hasSavedByok) {
                                                R.string.settings_byok_saved_toast
                                            } else {
                                                R.string.settings_byok_cleared_toast
                                            }
                                            Toast.makeText(context, context.getString(msgRes), Toast.LENGTH_SHORT).show()
                                        },
                                        testTag = "settings_byok_save_button"
                                    )
                                    if (hasSavedByok || byokInput.isNotBlank()) {
                                        SettingsChoiceChip(
                                            label = stringResource(R.string.settings_byok_clear),
                                            selected = false,
                                            onClick = {
                                                byokInput = ""
                                                ArchivalHistorianHelper.setUserApiKey(context, "")
                                                hasSavedByok = false
                                                Toast.makeText(
                                                    context,
                                                    context.getString(R.string.settings_byok_cleared_toast),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            testTag = "settings_byok_clear_button"
                                        )
                                    }
                                }
                            }
                        }

                        // 5. About RetroToon TV
                        SettingsSectionCard(
                            icon = Icons.Default.Info,
                            title = stringResource(R.string.settings_section_about)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_version_label, BuildConfig.VERSION_NAME),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinemaTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            SettingsActionButton(
                                icon = Icons.Default.PlayCircleOutline,
                                label = stringResource(R.string.welcome_guide_replay_button),
                                accentColor = RetroTeal,
                                onClick = {
                                    onDismiss()
                                    onShowWelcomeGuide()
                                },
                                testTag = "settings_show_welcome_guide_button"
                            )
                            if (!kidsSafeSettings.isEnabled) {
                                Spacer(modifier = Modifier.height(10.dp))
                                SettingsActionButton(
                                    icon = Icons.Default.Favorite,
                                    label = if (isSupporter) {
                                        stringResource(R.string.supporter_badge)
                                    } else {
                                        stringResource(R.string.support_title)
                                    },
                                    accentColor = RetroGold,
                                    onClick = {
                                        onDismiss()
                                        onOpenDonation()
                                    },
                                    testTag = "settings_support_button"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    trailingBadge: String? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CinemaDark.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, CinemaBorder.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                        imageVector = icon,
                        contentDescription = null,
                        tint = RetroGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CinemaTextPrimary
                    )
                }
                if (!trailingBadge.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RetroGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, RetroGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = trailingBadge,
                            color = RetroGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    var focused by remember { mutableStateOf(false) }
    val bgColor = when {
        focused -> RetroGold
        selected -> RetroGold.copy(alpha = 0.22f)
        else -> CinemaSurfaceVariant
    }
    val textColor = when {
        focused -> Color.Black
        selected -> RetroGold
        else -> CinemaTextPrimary
    }
    val borderColor = when {
        focused -> Color.White
        selected -> RetroGold
        else -> CinemaBorder
    }

    Surface(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (focused || selected) 1.5.dp else 1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = textColor,
                fontSize = 13.sp,
                fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (focused) RetroGold.copy(alpha = 0.14f) else CinemaSurfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(if (focused) 1.5.dp else 1.dp, if (focused) RetroGold else CinemaBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CinemaTextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CinemaTextSecondary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = RetroGold,
                    uncheckedThumbColor = CinemaTextSecondary,
                    uncheckedTrackColor = CinemaDark
                )
            )
        }
    }
}

@Composable
private fun SettingsActionButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String
) {
    var focused by remember { mutableStateOf(false) }
    val bgColor = when {
        !enabled -> CinemaSurfaceVariant.copy(alpha = 0.35f)
        focused -> accentColor
        else -> accentColor.copy(alpha = 0.14f)
    }
    val contentColor = when {
        !enabled -> CinemaTextMuted
        focused -> Color.Black
        else -> accentColor
    }
    val borderColor = when {
        !enabled -> CinemaBorder.copy(alpha = 0.35f)
        focused -> Color.White
        else -> accentColor.copy(alpha = 0.45f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (focused) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatSleepTimerCountdown(remainingMs: Long): String {
    val totalSec = (remainingMs / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(java.util.Locale.US, "%d:%02d", mins, secs)
}

fun formatSleepTimerBadge(
    context: android.content.Context,
    mode: SleepTimerMode,
    remainingMs: Long
): String {
    return when {
        mode == SleepTimerMode.OFF -> ""
        mode == SleepTimerMode.END_OF_SHORT ->
            context.getString(R.string.sleep_timer_active_badge, context.getString(R.string.sleep_timer_end_short_badge))
        else ->
            context.getString(R.string.sleep_timer_active_badge, formatSleepTimerCountdown(remainingMs))
    }
}
