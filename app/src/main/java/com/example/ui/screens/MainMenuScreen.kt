package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserEconomyAndTactics
import com.example.data.model.AppScreen
import com.example.data.model.Player
import com.example.ui.components.MessiEpicCard
import com.example.ui.components.TopHeaderBar
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpicGold
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantYellow

@Composable
fun MainMenuScreen(
    economy: UserEconomyAndTactics,
    dreamSquad: List<Player>,
    isSyncingLiveUpdate: Boolean,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onLiveUpdateClick: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onQuickPlay: () -> Unit
) {
    val teamStrength = if (dreamSquad.isNotEmpty()) {
        (dreamSquad.take(11).sumOf { it.ovr } * 3.12).toInt()
    } else 3180

    Box(modifier = Modifier.fillMaxSize().background(NavyDeepest)) {
        // Dramatic Stadium Hero Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_stadium_hero),
            contentDescription = "Stadium Night Backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Deep eFootball Navy Atmospheric Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to NavyDeepest.copy(alpha = 0.92f),
                        0.55f to NavyPrimary.copy(alpha = 0.78f),
                        1.0f to NavyDeepest.copy(alpha = 0.90f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            TopHeaderBar(
                title = "ePitch 26",
                coins = economy.coins,
                goldGp = economy.goldGp,
                showBack = false,
                onLiveUpdateClick = onLiveUpdateClick,
                isSyncingLiveUpdate = isSyncingLiveUpdate
            )

            // Main Landscape Bento Grid
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left/Center Navigation Tiles (72% width)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Row: Hero MATCH tile + GAME PLAN tile
                    Row(
                        modifier = Modifier
                            .weight(1.18f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Primary MATCH Tile (Vibrant Yellow + Electric Cyan accent)
                        Box(
                            modifier = Modifier
                                .weight(1.35f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0E296B), Color(0xFF07163B))
                                    )
                                )
                                .border(2.dp, VibrantYellow, RoundedCornerShape(16.dp))
                                .clickable { onNavigate(AppScreen.MATCH_HUB) }
                                .padding(16.dp)
                                .testTag("menu_match_card")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(VibrantYellow)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SportsSoccer,
                                            contentDescription = null,
                                            tint = NavyDeepest,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "60 FPS OFFLINE ENGINE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = NavyDeepest
                                        )
                                    }

                                    // Instant Kick-Off Quick Chip
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(ElectricCyan)
                                            .clickable(onClick = onQuickPlay)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .testTag("quick_kickoff_button"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Quick Match",
                                            tint = NavyDeepest,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "QUICK PLAY",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = NavyDeepest
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = "MATCH",
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = BarlowCondensedFamily,
                                            fontSize = 40.sp,
                                            letterSpacing = 1.5.sp
                                        ),
                                        color = VibrantYellow
                                    )
                                    Text(
                                        text = "Exhibition • Clubs • National Teams • Tournament Cup • Training",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }

                        // GAME PLAN Tile
                        MenuActionCard(
                            title = "GAME PLAN",
                            subtitle = "${economy.formation.displayName} • ${economy.playstyle.displayName}",
                            badge = "STR $teamStrength",
                            icon = Icons.Filled.Tune,
                            accent = ElectricCyan,
                            testTag = "menu_game_plan_card",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { onNavigate(AppScreen.GAME_PLAN) }
                        )
                    }

                    // Bottom Row: MY TEAM, CONTRACT / SPECIAL PACKS, SETTINGS
                    Row(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MenuActionCard(
                            title = "MY TEAM",
                            subtitle = "Squad Stats & Transfer Editor",
                            badge = "${dreamSquad.size} SQUAD",
                            icon = Icons.Filled.Groups,
                            accent = CelestialBlue,
                            testTag = "menu_my_team_card",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { onNavigate(AppScreen.MY_TEAM) }
                        )

                        MenuActionCard(
                            title = "CONTRACT",
                            subtitle = "Special Packs • 0 Coins Free",
                            badge = "108 MESSI",
                            icon = Icons.Filled.CardGiftcard,
                            accent = EpicGold,
                            testTag = "menu_contract_card",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { onNavigate(AppScreen.CONTRACT_PACKS) }
                        )

                        MenuActionCard(
                            title = "SETTINGS",
                            subtitle = "Controls, Camera, Audio & Kits",
                            badge = "60 FPS",
                            icon = Icons.Filled.Settings,
                            accent = TextSecondary,
                            testTag = "menu_settings_card",
                            modifier = Modifier.weight(0.88f).fillMaxHeight(),
                            onClick = { onNavigate(AppScreen.SETTINGS) }
                        )
                    }

                    // Compact Offline Status Footer Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NavyDeepest.copy(alpha = 0.72f))
                            .border(1.dp, NavyBorder.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = VibrantYellow,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "100% OFFLINE READY • ${economy.lastLiveUpdateLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "UNLIMITED COINS & GP ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                    }
                }

                // Right Showcase Column: Flagship 108 OVR Lionel Messi "Best in the World" Card
                Column(
                    modifier = Modifier
                        .width(196.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    MessiEpicCard(
                        width = 192.dp,
                        height = 266.dp,
                        showSignatureStats = true,
                        onClick = { onNavigate(AppScreen.CONTRACT_PACKS) }
                    )
                }
            }
        }

        // Toast / Sync Status Notification Pill
        AnimatedVisibility(
            visible = statusBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp)
        ) {
            statusBanner?.let { msg ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(NavyCard)
                        .border(1.5.dp, ElectricCyan, RoundedCornerShape(24.dp))
                        .clickable(onClick = onDismissBanner)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuActionCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(NavyCard.copy(alpha = 0.92f), NavyDeepest.copy(alpha = 0.95f))
                )
            )
            .border(1.4.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = accent
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 2
                )
            }
        }
    }
}
