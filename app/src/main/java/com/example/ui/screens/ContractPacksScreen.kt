package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.RosterSeedData
import com.example.data.local.UserEconomyAndTactics
import com.example.data.model.Player
import com.example.ui.components.FormArrowBadge
import com.example.ui.components.MessiEpicCard
import com.example.ui.components.PositionPill
import com.example.ui.components.TopHeaderBar
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpicGold
import com.example.ui.theme.EpicGoldLight
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantYellow

@Composable
fun ContractPacksScreen(
    economy: UserEconomyAndTactics,
    players: List<Player>,
    onSignPlayer: (String, (Player) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var revealedPlayer by remember { mutableStateOf<Player?>(null) }

    val euroStarsPool = remember(players) {
        players.filter { !it.isSpecialMessi && it.ovr >= 90 }
    }
    val nationalHeroesPool = remember(players) {
        players.filter { !it.isSpecialMessi && it.nationalTeamId != null && it.ovr >= 85 }
    }
    val bangladeshAndAsiaPool = remember(players) {
        players.filter { it.nationalTeamId == "bangladesh" || it.nationalTeamId == "japan" }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest)
    ) {
        // Luxury Pack Opening Stage Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_pack_epic_banner),
            contentDescription = "Special Packs Arena",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyDeepest.copy(alpha = 0.78f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            TopHeaderBar(
                title = "Contract • Special Packs",
                coins = economy.coins,
                goldGp = economy.goldGp,
                showBack = true,
                onBack = onBack
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // LEFT HERO: Exclusive Lionel Messi "Best in the World" 108 OVR Pack
                Row(
                    modifier = Modifier
                        .weight(1.45f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1A1400), Color(0xFF071A42), Color(0xFF0A2A5E))
                            )
                        )
                        .border(2.dp, EpicGold, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MessiEpicCard(
                        width = 176.dp,
                        height = 244.dp,
                        showSignatureStats = true
                    )

                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "EXCLUSIVE BIG TIME AGENT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = CelestialBlue
                            )
                            Text(
                                text = "LIONEL MESSI",
                                style = MaterialTheme.typography.displayMedium.copy(fontFamily = BarlowCondensedFamily),
                                color = EpicGoldLight
                            )
                            Text(
                                text = "\"Best in the World\" Edition • 108 OVR",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = EpicGold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Ball Control 99 • Dribbling 99 • Tight Possession 99 • Finishing 99 • Curl 99 • Balance 99 • Off. Awareness 99 • Low Pass 97 • Accel 96 • Stamina 92",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary.copy(alpha = 0.88f)
                            )
                        }

                        Button(
                            onClick = {
                                onSignPlayer(RosterSeedData.MESSI_EPIC_ID) { signed ->
                                    revealedPlayer = signed
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EpicGold,
                                contentColor = NavyDeepest
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sign_messi_free_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "CLAIM FREE • 0 COINS / 0 GP",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }

                // RIGHT: 3 Unlimited Special Agent Boxes
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpecialPackBox(
                        title = "EUROPEAN GIANTS 90+",
                        subtitle = "Mbappe, Vinicius, Haaland, Rodri, Bellingham, Yamal, Salah",
                        costLabel = "0 COINS (UNLIMITED)",
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f),
                        onOpen = {
                            val pick = euroStarsPool.randomOrNull() ?: return@SpecialPackBox
                            onSignPlayer(pick.id) { revealedPlayer = it }
                        }
                    )

                    SpecialPackBox(
                        title = "WORLD NATIONS HEROES",
                        subtitle = "Argentina, Brazil, France, Spain, England, Portugal & Germany stars",
                        costLabel = "0 GP (UNLIMITED)",
                        accent = VibrantYellow,
                        modifier = Modifier.weight(1f),
                        onOpen = {
                            val pick = nationalHeroesPool.randomOrNull() ?: return@SpecialPackBox
                            onSignPlayer(pick.id) { revealedPlayer = it }
                        }
                    )

                    SpecialPackBox(
                        title = "ASIA & BENGAL TIGERS",
                        subtitle = "Hamza Choudhury, Jamal Bhuyan, Kubo, Mitoma & rising icons",
                        costLabel = "0 GP (UNLIMITED)",
                        accent = SuccessGreen,
                        modifier = Modifier.weight(1f),
                        onOpen = {
                            val pick = bangladeshAndAsiaPool.randomOrNull() ?: return@SpecialPackBox
                            onSignPlayer(pick.id) { revealedPlayer = it }
                        }
                    )
                }
            }
        }

        // Dramatic Pack Opening Reveal Modal
        AnimatedVisibility(
            visible = revealedPlayer != null,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut()
        ) {
            revealedPlayer?.let { signed ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeepest.copy(alpha = 0.90f))
                        .clickable { revealedPlayer = null },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.verticalGradient(listOf(NavyCard, NavyDeepest)))
                            .border(2.dp, if (signed.isSpecialMessi) EpicGold else ElectricCyan, RoundedCornerShape(20.dp))
                            .padding(24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "PLAYER SIGNED TO MY TEAM!",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (signed.isSpecialMessi) EpicGoldLight else ElectricCyan
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        if (signed.isSpecialMessi) {
                            MessiEpicCard(width = 172.dp, height = 236.dp, showSignatureStats = true)
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NavyPrimary)
                                    .border(1.5.dp, VibrantYellow, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 24.dp, vertical = 18.dp)
                            ) {
                                Text(
                                    text = "${signed.ovr}",
                                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = BarlowCondensedFamily),
                                    color = VibrantYellow
                                )
                                Column {
                                    Text(signed.name, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        PositionPill(signed.position)
                                        FormArrowBadge(signed.liveForm)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { revealedPlayer = null },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest)
                        ) {
                            Text("CONTINUE", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialPackBox(
    title: String,
    subtitle: String,
    costLabel: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard.copy(alpha = 0.90f))
            .border(1.2.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = accent)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 2)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent)
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text(
                text = "SIGN\n$costLabel",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    lineHeight = 11.sp
                ),
                color = NavyDeepest
            )
        }
    }
}
