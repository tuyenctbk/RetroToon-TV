package com.example.ui.splash

import android.view.KeyEvent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.RetroCream
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroRuby
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RetroSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var countdown by remember { mutableIntStateOf(3) }
    var crestVisible by remember { mutableStateOf(false) }

    val crestScale by animateFloatAsState(
        targetValue = if (crestVisible) 1f else 0.78f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splash_crest_scale"
    )
    val crestAlpha by animateFloatAsState(
        targetValue = if (crestVisible) 1f else 0f,
        animationSpec = tween(420),
        label = "splash_crest_alpha"
    )

    // Film leader clock sweep animation (360 degrees per beat)
    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(780, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    // Projector flicker & bulb chase transition
    val flickerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(90, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flickerAlpha"
    )

    // Scrolling 35mm film sprocket offset
    val sprocketPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sprocketPhase"
    )

    // Marquee light pulse
    val marqueePulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "marqueePulse"
    )

    val enterFocusRequester = remember { FocusRequester() }
    var hasFinished by remember { mutableStateOf(false) }
    val finishOnce: () -> Unit = {
        if (!hasFinished) {
            hasFinished = true
            onFinished()
        }
    }

    // Countdown sequence: 3 -> 2 -> 1 -> ★ -> Finish
    LaunchedEffect(Unit) {
        crestVisible = true
        try {
            enterFocusRequester.requestFocus()
        } catch (_: Exception) {}
        delay(560)
        countdown = 2
        delay(560)
        countdown = 1
        delay(560)
        countdown = 0
        delay(360)
        finishOnce()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER,
                        KeyEvent.KEYCODE_NUMPAD_ENTER,
                        KeyEvent.KEYCODE_MEDIA_PLAY,
                        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                        KeyEvent.KEYCODE_SPACE -> {
                            finishOnce()
                            true
                        }
                        else -> false
                    }
                } else false
            }
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                // Tap anywhere to skip straight to catalog
                finishOnce()
            }
            .testTag("retro_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        val isUltraShort = maxHeight < 430.dp
        val isCompactHeight = maxHeight < 580.dp
        val dialSize = when {
            isUltraShort -> 96.dp
            isCompactHeight -> 144.dp
            else -> 196.dp
        }
        val spacingMedium = when {
            isUltraShort -> 6.dp
            isCompactHeight -> 12.dp
            else -> 22.dp
        }
        // Overhead theater projector light cone + warm radial spotlight + vintage vertical film scratches
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.42f)
            val beamPath = Path().apply {
                moveTo(size.width * 0.5f, 0f)
                lineTo(size.width * 0.14f, size.height)
                lineTo(size.width * 0.86f, size.height)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        RetroGold.copy(alpha = 0.11f * flickerAlpha),
                        RetroGold.copy(alpha = 0.04f * flickerAlpha),
                        Color.Transparent
                    )
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        RetroGold.copy(alpha = 0.16f * flickerAlpha),
                        RetroRuby.copy(alpha = 0.06f * flickerAlpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.72f
                )
            )

            // Subtle vintage film scratches
            val scratchX1 = size.width * (0.28f + 0.02f * sin(sweepAngle * 0.05f))
            val scratchX2 = size.width * (0.73f + 0.015f * cos(sweepAngle * 0.04f))
            drawLine(
                color = RetroCream.copy(alpha = 0.06f * flickerAlpha),
                start = Offset(scratchX1, 0f),
                end = Offset(scratchX1, size.height),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = RetroGold.copy(alpha = 0.05f * flickerAlpha),
                start = Offset(scratchX2, 0f),
                end = Offset(scratchX2, size.height),
                strokeWidth = 1.5.dp.toPx()
            )
        }

        // Left & Right 35mm Film Strip Sprocket Rails
        FilmSprocketRail(
            phase = sprocketPhase,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(28.dp)
        )
        FilmSprocketRail(
            phase = sprocketPhase,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(28.dp)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 40.dp, vertical = if (isUltraShort) 8.dp else 20.dp)
        ) {
            // Top Theater Presenting Pill
            Surface(
                color = CinemaDark.copy(alpha = 0.9f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RetroGold.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(
                                color = RetroRuby.copy(alpha = 0.6f + 0.4f * marqueePulse),
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = stringResource(R.string.splash_projection_badge),
                        color = RetroCream.copy(alpha = 0.85f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacingMedium))

            // Vintage SMPTE Film Reel Countdown Target
            Box(
                modifier = Modifier.size(dialSize),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 8.dp.toPx()

                    // Soft sepia frame backing inside leader circle
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF2B2218).copy(alpha = 0.7f * flickerAlpha),
                                CinemaDark.copy(alpha = 0.9f)
                            ),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )

                    // Sweeping radar/clock sector
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                RetroRuby.copy(alpha = 0.22f),
                                RetroGold.copy(alpha = 0.48f * flickerAlpha)
                            ),
                            center = center
                        ),
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f)
                    )

                    // Degree tick marks around outer circumference
                    for (deg in 0 until 360 step 15) {
                        val rad = Math.toRadians(deg.toDouble())
                        val isMajor = deg % 45 == 0
                        val innerTickRadius = radius * (if (isMajor) 0.86f else 0.92f)
                        val start = Offset(
                            x = center.x + (innerTickRadius * cos(rad)).toFloat(),
                            y = center.y + (innerTickRadius * sin(rad)).toFloat()
                        )
                        val end = Offset(
                            x = center.x + (radius * cos(rad)).toFloat(),
                            y = center.y + (radius * sin(rad)).toFloat()
                        )
                        drawLine(
                            color = RetroGold.copy(alpha = (if (isMajor) 0.7f else 0.35f) * flickerAlpha),
                            start = start,
                            end = end,
                            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Outer & Inner SMPTE Target Rings
                    drawCircle(
                        color = RetroGold.copy(alpha = 0.75f * flickerAlpha),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 3.5.dp.toPx())
                    )
                    drawCircle(
                        color = RetroCream.copy(alpha = 0.55f * flickerAlpha),
                        radius = radius * 0.72f,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = RetroRuby.copy(alpha = 0.45f * flickerAlpha),
                        radius = radius * 0.42f,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Crosshairs
                    drawLine(
                        color = RetroGold.copy(alpha = 0.45f * flickerAlpha),
                        start = Offset(center.x, center.y - radius),
                        end = Offset(center.x, center.y + radius),
                        strokeWidth = 1.8.dp.toPx()
                    )
                    drawLine(
                        color = RetroGold.copy(alpha = 0.45f * flickerAlpha),
                        start = Offset(center.x - radius, center.y),
                        end = Offset(center.x + radius, center.y),
                        strokeWidth = 1.8.dp.toPx()
                    )

                    // Leading sweep arm needle
                    val needleRad = Math.toRadians((sweepAngle - 90f).toDouble())
                    drawLine(
                        color = RetroGold,
                        start = center,
                        end = Offset(
                            x = center.x + (radius * cos(needleRad)).toFloat(),
                            y = center.y + (radius * sin(needleRad)).toFloat()
                        ),
                        strokeWidth = 2.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Animated Center Countdown Number
                AnimatedContent(
                    targetState = countdown,
                    transitionSpec = {
                        (scaleIn(
                            initialScale = 0.5f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeIn(tween(180))) togetherWith
                            (scaleOut(targetScale = 1.35f, animationSpec = tween(180)) + fadeOut(tween(150)))
                    },
                    label = "countdown_digit"
                ) { currentCount ->
                    Text(
                        text = if (currentCount > 0) currentCount.toString() else "★",
                        color = if (currentCount > 0) RetroCream else RetroGold,
                        fontSize = when {
                            isUltraShort -> 34.sp
                            isCompactHeight -> 50.sp
                            else -> 68.sp
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacingMedium))

            // Golden Age Marquee Brand Frame with Animated Chase Bulbs & Custom Brand Crest
            val chaseStep = ((sprocketPhase * 3f).toInt()) % 3
            Surface(
                color = CinemaDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, RetroGold.copy(alpha = 0.8f)),
                tonalElevation = 8.dp,
                modifier = Modifier.graphicsLayer {
                    scaleX = crestScale
                    scaleY = crestScale
                    alpha = crestAlpha
                }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    // Top Marquee Bulb Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        repeat(13) { idx ->
                            val isLit = (idx % 3) == chaseStep
                            Box(
                                modifier = Modifier
                                    .size(if (isLit) 5.dp else 4.dp)
                                    .background(
                                        color = if (isLit) RetroCream else RetroGold.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Color(0xFF100E26),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, RetroGold.copy(alpha = 0.9f)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_launcher_art),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.brand_wordmark_main),
                            color = RetroGold,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = RetroRuby,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, RetroGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = stringResource(R.string.brand_wordmark_badge),
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.splash_theater_subtitle),
                        color = RetroGold.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )

                    // Bottom Marquee Bulb Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        repeat(13) { idx ->
                            val isLit = ((12 - idx) % 3) == chaseStep
                            Box(
                                modifier = Modifier
                                    .size(if (isLit) 5.dp else 4.dp)
                                    .background(
                                        color = if (isLit) RetroCream else RetroGold.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.splash_characters_line),
                color = RetroCream.copy(alpha = 0.65f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(spacingMedium))

            // Skip / Enter Button with TV D-Pad spring scale & 48dp minimum touch target
            var enterFocused by remember { mutableStateOf(false) }
            val enterScale by animateFloatAsState(
                targetValue = if (enterFocused) 1.07f else 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "splash_enter_scale"
            )
            Button(
                onClick = finishOnce,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RetroGold,
                    contentColor = CinemaBlack
                ),
                border = if (enterFocused) BorderStroke(2.5.dp, Color.White) else null,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .graphicsLayer {
                        scaleX = enterScale
                        scaleY = enterScale
                    }
                    .focusRequester(enterFocusRequester)
                    .onFocusChanged { enterFocused = it.isFocused }
                    .testTag("splash_enter_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.enter_theater),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}

@Composable
private fun FilmSprocketRail(
    phase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .background(CinemaDark.copy(alpha = 0.85f))
    ) {
        val holeSpacing = 34.dp.toPx()
        val holeWidth = 12.dp.toPx()
        val holeHeight = 16.dp.toPx()
        val offsetPx = phase * holeSpacing

        // Rail inner border line
        drawLine(
            color = CinemaBorder,
            start = Offset(0f, 0f),
            end = Offset(0f, size.height),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = CinemaBorder,
            start = Offset(size.width, 0f),
            end = Offset(size.width, size.height),
            strokeWidth = 1.dp.toPx()
        )

        var y = -holeSpacing + offsetPx
        while (y < size.height + holeSpacing) {
            drawRoundRect(
                color = CinemaBlack,
                topLeft = Offset((size.width - holeWidth) / 2f, y),
                size = Size(holeWidth, holeHeight),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawRoundRect(
                color = RetroGold.copy(alpha = 0.25f),
                topLeft = Offset((size.width - holeWidth) / 2f, y),
                size = Size(holeWidth, holeHeight),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
            y += holeSpacing
        }
    }
}
