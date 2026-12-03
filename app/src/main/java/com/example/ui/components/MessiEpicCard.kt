package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LiveForm
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpicGold
import com.example.ui.theme.EpicGoldDeep
import com.example.ui.theme.EpicGoldLight
import com.example.ui.theme.NavyDeepest

/**
 * Flagship animated Epic/Big Time Special Card:
 * Lionel Messi – "Best in the World" Edition – 108 OVR (RWF / AMF / SS)
 */
@Composable
fun MessiEpicCard(
    modifier: Modifier = Modifier,
    width: Dp = 188.dp,
    height: Dp = 256.dp,
    showSignatureStats: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val infinite = rememberInfiniteTransition(label = "messi_holo")
    val shimmerProgress by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val cardShape = RoundedCornerShape(16.dp)
    val foilBorder = Brush.linearGradient(
        colors = listOf(EpicGoldLight, CelestialBlue, EpicGold, ElectricCyan, EpicGoldLight),
        start = Offset(0f, 0f),
        end = Offset(400f * shimmerProgress, 520f)
    )

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(
                elevation = (14 * glowPulse).dp,
                shape = cardShape,
                ambientColor = EpicGold,
                spotColor = CelestialBlue
            )
            .clip(cardShape)
            .background(NavyDeepest)
            .border(2.5.dp, foilBorder, cardShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag("messi_epic_card")
    ) {
        // Generated Epic Portrait Artwork
        Image(
            painter = painterResource(id = R.drawable.img_goat_epic_card),
            contentDescription = "Lionel Messi Best in the World Edition 108 OVR",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Celestial + Gold gradient depth overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NavyDeepest.copy(alpha = 0.52f),
                        0.38f to Color.Transparent,
                        0.68f to NavyDeepest.copy(alpha = 0.72f),
                        1.0f to NavyDeepest.copy(alpha = 0.96f)
                    )
                )
        )

        // Holographic Foil Shimmer Beam
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sweepX = size.width * shimmerProgress
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        EpicGoldLight.copy(alpha = 0.24f),
                        CelestialBlue.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    start = Offset(sweepX - size.width * 0.35f, 0f),
                    end = Offset(sweepX + size.width * 0.25f, size.height)
                )
            )
        }

        // Top Left OVR + Position + Form + Crown GOAT Emblem
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(listOf(EpicGold, EpicGoldDeep))
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "GOAT Crown Emblem",
                    tint = NavyDeepest,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "GOAT • BIG TIME",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.sp
                    ),
                    color = NavyDeepest
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "108",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = BarlowCondensedFamily,
                    fontSize = 38.sp,
                    lineHeight = 38.sp
                ),
                color = EpicGoldLight
            )
            Text(
                text = "RWF / AMF / SS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                ),
                color = CelestialBlue
            )
        }

        // Top Right Live Form A + Sparkle
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            FormArrowBadge(form = LiveForm.A)
            Spacer(Modifier.height(4.dp))
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Epic Foil Sparkle",
                tint = EpicGoldLight.copy(alpha = glowPulse),
                modifier = Modifier.size(16.dp)
            )
        }

        // Bottom Nameplate & Boosted Signature Stats
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "LIONEL MESSI",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                ),
                color = Color.White
            )
            Text(
                text = "BEST IN THE WORLD EDITION",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    letterSpacing = 0.8.sp
                ),
                color = EpicGold
            )
            if (showSignatureStats) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MiniStatChip("DRI", 99)
                    MiniStatChip("FIN", 99)
                    MiniStatChip("CRL", 99)
                    MiniStatChip("BAL", 99)
                }
            }
        }
    }
}

@Composable
private fun MiniStatChip(label: String, value: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(NavyDeepest.copy(alpha = 0.78f))
            .border(0.8.dp, EpicGold.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
            color = CelestialBlue
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = EpicGoldLight
        )
    }
}
