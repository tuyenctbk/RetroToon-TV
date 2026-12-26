package com.example.ui.donation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.focusable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.delay
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.donation.DonationManager
import com.example.data.donation.DonationTier
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroRuby

@Composable
fun DonationDialog(
    donationManager: DonationManager,
    isSupporter: Boolean,
    onSupporterStatusUpdated: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedPresetAmount by remember { mutableIntStateOf(5) }
    var thankYouMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        keyboardController?.hide()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CinemaDark,
            tonalElevation = 12.dp,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.92f)
                .heightIn(max = 600.dp)
                .border(1.5.dp, RetroGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .testTag("donation_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header with close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = RetroRuby.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.VolunteerActivism,
                                    contentDescription = null,
                                    tint = RetroRuby,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.support_indie_preservation),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.donation_header_subtitle),
                                color = RetroGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                                if (closeFocused) RetroGold else Color.Transparent,
                                CircleShape
                            )
                            .testTag("donation_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = if (closeFocused) CinemaBlack else Color.White.copy(alpha = 0.6f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Active Supporter Banner if already supported
                if (isSupporter) {
                    Surface(
                        color = RetroGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = RetroGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.active_supporter_status),
                                    color = RetroGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = stringResource(R.string.thank_you_support),
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Thank you toast inside dialog
                AnimatedVisibility(visible = thankYouMessage != null) {
                    thankYouMessage?.let { msg ->
                        Surface(
                            color = Color(0xFF2E7D32),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(msg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Method Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CinemaSurface,
                    contentColor = RetroGold,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = RetroGold,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    var tab0Focused by remember { mutableStateOf(false) }
                    var tab1Focused by remember { mutableStateOf(false) }
                    var tab2Focused by remember { mutableStateOf(false) }
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .onFocusChanged { tab0Focused = it.isFocused }
                            .then(if (tab0Focused) Modifier.border(1.5.dp, Color.White, RoundedCornerShape(8.dp)) else Modifier),
                        text = {
                            Text(
                                stringResource(R.string.method_google_play),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .onFocusChanged { tab1Focused = it.isFocused }
                            .then(if (tab1Focused) Modifier.border(1.5.dp, Color.White, RoundedCornerShape(8.dp)) else Modifier),
                        text = {
                            Text(
                                stringResource(R.string.method_paypal),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier
                            .onFocusChanged { tab2Focused = it.isFocused }
                            .then(if (tab2Focused) Modifier.border(1.5.dp, Color.White, RoundedCornerShape(8.dp)) else Modifier),
                        text = {
                            Text(
                                stringResource(R.string.method_kofi),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> GooglePlayTiersView(
                        tiers = donationManager.playTiers,
                        onSelectTier = { tier ->
                            onSupporterStatusUpdated(tier.title)
                            thankYouMessage = context.getString(R.string.supporter_thank_you_tier, tier.title)
                            Toast.makeText(context, context.getString(R.string.supporter_activated_toast), Toast.LENGTH_SHORT).show()
                        }
                    )
                    1 -> PayPalView(
                        selectedAmount = selectedPresetAmount,
                        onSelectAmount = { selectedPresetAmount = it },
                        onOpenPayPal = {
                            donationManager.openPayPal(selectedPresetAmount)
                        },
                        onCopyLink = {
                            try {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                if (cm != null) {
                                    val clip = ClipData.newPlainText(
                                        context.getString(R.string.clipboard_paypal_link),
                                        "https://paypal.me/retrotoontv/${selectedPresetAmount}USD"
                                    )
                                    cm.setPrimaryClip(clip)
                                    Toast.makeText(context, context.getString(R.string.paypal_copied_toast), Toast.LENGTH_SHORT).show()
                                }
                            } catch (_: Exception) {}
                        }
                    )
                    2 -> KofiView(
                        onOpenKofi = { donationManager.openKofi() },
                        onCopyKofi = {
                            try {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                if (cm != null) {
                                    val clip = ClipData.newPlainText(
                                        context.getString(R.string.clipboard_kofi_link),
                                        "https://ko-fi.com/retrotoontv"
                                    )
                                    cm.setPrimaryClip(clip)
                                    Toast.makeText(context, context.getString(R.string.kofi_copied_toast), Toast.LENGTH_SHORT).show()
                                }
                            } catch (_: Exception) {}
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Non-intrusive guarantee note
                Text(
                    text = stringResource(R.string.donation_body_text),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun GooglePlayTiersView(
    tiers: List<DonationTier>,
    onSelectTier: (DonationTier) -> Unit
) {
    val firstTierFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(120)
        try {
            firstTierFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiers.forEachIndexed { index, tier ->
            var tierFocused by remember { mutableStateOf(false) }
            Card(
                colors = CardDefaults.cardColors(containerColor = CinemaSurface),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (tierFocused) 2.dp else 1.dp,
                    color = if (tierFocused) RetroGold else CinemaBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (index == 0) Modifier.focusRequester(firstTierFocusRequester) else Modifier)
                    .onFocusChanged { tierFocused = it.isFocused }
                    .clickable { onSelectTier(tier) }
                    .testTag("tier_${tier.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = tier.iconEmoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tier.title,
                                color = if (tierFocused) RetroGold else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tier.description,
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = { onSelectTier(tier) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RetroGold,
                            contentColor = CinemaBlack
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .focusProperties { canFocus = false }
                    ) {
                        Text(tier.price, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PayPalView(
    selectedAmount: Int,
    onSelectAmount: (Int) -> Unit,
    onOpenPayPal: () -> Unit,
    onCopyLink: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.choose_tip_amount),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Preset chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(3, 5, 10, 20).forEach { amount ->
                val isSelected = selectedAmount == amount
                var chipFocused by remember { mutableStateOf(false) }
                Surface(
                    color = if (isSelected) RetroGold else CinemaSurface,
                    contentColor = if (isSelected) CinemaBlack else Color.White,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (chipFocused) 2.dp else 1.dp,
                        when {
                            chipFocused -> Color.White
                            isSelected -> RetroGold
                            else -> CinemaBorder
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { chipFocused = it.isFocused }
                        .clickable { onSelectAmount(amount) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "$$amount",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Honest PayPal support summary card (no decorative/unscannable QR code)
        Surface(
            color = Color(0xFF0070BA).copy(alpha = 0.14f),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0070BA).copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = RetroGold,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$$selectedAmount USD",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "paypal.me/retrotoontv/${selectedAmount}USD",
                    color = RetroGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            var openPayPalFocused by remember { mutableStateOf(false) }
            var copyPayPalFocused by remember { mutableStateOf(false) }
            Button(
                onClick = onOpenPayPal,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0070BA),
                    contentColor = Color.White
                ),
                border = if (openPayPalFocused) androidx.compose.foundation.BorderStroke(2.dp, RetroGold) else null,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 48.dp)
                    .onFocusChanged { openPayPalFocused = it.isFocused }
            ) {
                Icon(imageVector = Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.open_paypal), fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
            }

            OutlinedButton(
                onClick = onCopyLink,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(
                    if (copyPayPalFocused) 2.dp else 1.dp,
                    if (copyPayPalFocused) RetroGold else Color.White.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .onFocusChanged { copyPayPalFocused = it.isFocused }
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.copy), fontSize = 12.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun KofiView(
    onOpenKofi: () -> Unit,
    onCopyKofi: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Color(0xFFFF5E5B).copy(alpha = 0.15f),
            shape = CircleShape,
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFFF5E5B),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.buy_coffee_kofi),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.kofi_description),
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            var openKofiFocused by remember { mutableStateOf(false) }
            var copyKofiFocused by remember { mutableStateOf(false) }
            Button(
                onClick = onOpenKofi,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF5E5B),
                    contentColor = Color.White
                ),
                border = if (openKofiFocused) androidx.compose.foundation.BorderStroke(2.dp, RetroGold) else null,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 48.dp)
                    .onFocusChanged { openKofiFocused = it.isFocused }
            ) {
                Icon(imageVector = Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.tip_on_kofi), fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
            }

            OutlinedButton(
                onClick = onCopyKofi,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(
                    if (copyKofiFocused) 2.dp else 1.dp,
                    if (copyKofiFocused) RetroGold else Color.White.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .onFocusChanged { copyKofiFocused = it.isFocused }
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.copy_link), fontSize = 12.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}
