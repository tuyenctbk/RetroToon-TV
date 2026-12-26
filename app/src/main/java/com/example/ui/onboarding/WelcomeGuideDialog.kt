package com.example.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.CinemaTextPrimary
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroTeal

private data class WelcomeStep(
    val icon: ImageVector,
    val accent: Color,
    val badgeRes: Int,
    val titleRes: Int,
    val bodyRes: Int,
    val tipRes: Int
)

/**
 * Brief 3-step first-run TV D-Pad & mobile touch welcome carousel.
 * Shown once on first launch and replayable anytime from Settings -> About.
 */
@Composable
fun WelcomeGuideDialog(
    onDismiss: () -> Unit
) {
    val steps = remember {
        listOf(
            WelcomeStep(
                icon = Icons.Default.LiveTv,
                accent = RetroGold,
                badgeRes = R.string.welcome_guide_step_1_badge,
                titleRes = R.string.welcome_guide_step_1_title,
                bodyRes = R.string.welcome_guide_step_1_body,
                tipRes = R.string.welcome_guide_step_1_tip
            ),
            WelcomeStep(
                icon = Icons.Default.Tune,
                accent = RetroTeal,
                badgeRes = R.string.welcome_guide_step_2_badge,
                titleRes = R.string.welcome_guide_step_2_title,
                bodyRes = R.string.welcome_guide_step_2_body,
                tipRes = R.string.welcome_guide_step_2_tip
            ),
            WelcomeStep(
                icon = Icons.Default.Security,
                accent = Color(0xFF66BB6A),
                badgeRes = R.string.welcome_guide_step_3_badge,
                titleRes = R.string.welcome_guide_step_3_title,
                bodyRes = R.string.welcome_guide_step_3_body,
                tipRes = R.string.welcome_guide_step_3_tip
            )
        )
    }

    var currentStep by remember { mutableIntStateOf(0) }
    val primaryFocusRequester = remember { FocusRequester() }
    var isPrimaryFocused by remember { mutableStateOf(false) }
    var isBackFocused by remember { mutableStateOf(false) }
    var isSkipFocused by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(120)
            try {
                primaryFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }

        BackHandler {
            if (currentStep > 0) {
                currentStep--
            } else {
                onDismiss()
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 580.dp)
                .testTag("welcome_guide_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = CinemaSurface,
            border = BorderStroke(1.dp, CinemaBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header row with title and close/skip button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.welcome_guide_progress,
                            currentStep + 1,
                            steps.size
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = RetroGold,
                        fontWeight = FontWeight.Bold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentStep < steps.lastIndex) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .onFocusChanged { isSkipFocused = it.isFocused }
                                    .border(
                                        width = if (isSkipFocused) 2.dp else 0.dp,
                                        color = if (isSkipFocused) RetroGold else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .testTag("welcome_guide_skip_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.welcome_guide_skip),
                                    color = if (isSkipFocused) RetroGold else CinemaTextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("welcome_guide_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = CinemaTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(
                    targetState = steps[currentStep],
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "welcome_step_transition"
                ) { step ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            step.accent.copy(alpha = 0.28f),
                                            CinemaDark
                                        )
                                    )
                                )
                                .border(
                                    width = 2.dp,
                                    color = step.accent.copy(alpha = 0.7f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = null,
                                tint = step.accent,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = step.accent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, step.accent.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = stringResource(step.badgeRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = step.accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(step.titleRes),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            ),
                            color = CinemaTextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(step.bodyRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinemaTextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = CinemaSurfaceVariant,
                            border = BorderStroke(1.dp, CinemaBorder)
                        ) {
                            Text(
                                text = stringResource(step.tipRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextPrimary.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Step indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { index ->
                        val active = index == currentStep
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (active) RetroGold else CinemaBorder
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isBackFocused) 2.dp else 1.dp,
                                color = if (isBackFocused) RetroGold else CinemaBorder
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .onFocusChanged { isBackFocused = it.isFocused }
                                .testTag("welcome_guide_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = CinemaTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.welcome_guide_back),
                                color = CinemaTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    val isLast = currentStep == steps.lastIndex
                    Button(
                        onClick = {
                            if (isLast) onDismiss() else currentStep++
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RetroGold,
                            contentColor = CinemaDark
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .focusRequester(primaryFocusRequester)
                            .onFocusChanged { isPrimaryFocused = it.isFocused }
                            .border(
                                width = if (isPrimaryFocused) 2.dp else 0.dp,
                                color = if (isPrimaryFocused) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .testTag(if (isLast) "welcome_guide_done_button" else "welcome_guide_next_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (isLast) R.string.welcome_guide_get_started else R.string.welcome_guide_next
                            ),
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLast) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
