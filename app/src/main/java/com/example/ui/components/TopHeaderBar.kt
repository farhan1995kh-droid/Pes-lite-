package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VibrantYellow
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TopHeaderBar(
    title: String,
    coins: Long,
    goldGp: Long,
    showBack: Boolean,
    onBack: () -> Unit = {},
    onLiveUpdateClick: (() -> Unit)? = null,
    isSyncingLiveUpdate: Boolean = false
) {
    val formatter = NumberFormat.getIntegerInstance(Locale.US)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(NavyDeepest.copy(alpha = 0.96f), NavyPrimary.copy(alpha = 0.90f), NavyDeepest.copy(alpha = 0.96f))
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NavyCard)
                        .border(1.dp, NavyBorder, RoundedCornerShape(10.dp))
                        .testTag("header_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ElectricCyan
                    )
                }
                Spacer(Modifier.width(12.dp))
            } else {
                // Brand Pill Emblem
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(ElectricCyan, VibrantYellow)))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "eP26",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = NavyDeepest
                    )
                }
                Spacer(Modifier.width(10.dp))
            }

            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp
                ),
                color = TextPrimary
            )
        }

        // Persistent Currency Counters + Live Update Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onLiveUpdateClick != null) {
                Row(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElectricCyan.copy(alpha = 0.14f))
                        .border(1.dp, ElectricCyan, RoundedCornerShape(8.dp))
                        .clickable(enabled = !isSyncingLiveUpdate, onClick = onLiveUpdateClick)
                        .padding(horizontal = 10.dp)
                        .testTag("live_update_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudSync,
                        contentDescription = "Live Update Sync",
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isSyncingLiveUpdate) "SYNCING..." else "LIVE UPDATE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ElectricCyan
                    )
                }
            }

            CurrencyPill(
                label = "COINS",
                value = formatter.format(coins),
                accent = VibrantYellow,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = "ePitch Coins",
                        tint = NavyDeepest,
                        modifier = Modifier.size(15.dp)
                    )
                },
                testTag = "coins_counter"
            )

            CurrencyPill(
                label = "GP",
                value = formatter.format(goldGp),
                accent = ElectricCyan,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Paid,
                        contentDescription = "Gold GP",
                        tint = NavyDeepest,
                        modifier = Modifier.size(15.dp)
                    )
                },
                testTag = "gp_counter"
            )
        }
    }
}

@Composable
private fun CurrencyPill(
    label: String,
    value: String,
    accent: Color,
    icon: @Composable () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(NavyCard)
            .border(1.2.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
            .padding(start = 5.dp, end = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = accent
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = BarlowCondensedFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = Color.White
        )
    }
}
