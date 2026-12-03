package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEconomyAndTactics
import com.example.data.model.GameSettings
import com.example.data.model.MatchMode
import com.example.data.model.MatchSetup
import com.example.data.model.Team
import com.example.data.model.TeamCategory
import com.example.data.model.TournamentState
import com.example.ui.components.KitPreviewCard
import com.example.ui.components.TeamCrest
import com.example.ui.components.TopHeaderBar
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpicGold
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantYellow

@Composable
fun MatchHubScreen(
    economy: UserEconomyAndTactics,
    settings: GameSettings,
    teams: List<Team>,
    setup: MatchSetup,
    tournament: TournamentState,
    onUpdateSetup: ((MatchSetup) -> MatchSetup) -> Unit,
    onStartTournament: (String, TeamCategory) -> Unit,
    onKickOff: (MatchSetup) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var pickingHomeSide by remember { mutableStateOf(true) }

    val filteredTeams = remember(teams, setup.mode) {
        when (setup.mode) {
            MatchMode.CLUB_VS_CLUB -> teams.filter { it.category == TeamCategory.CLUB }
            MatchMode.NATIONAL_VS_NATIONAL -> teams.filter { it.category == TeamCategory.NATIONAL }
            else -> teams
        }
    }

    val homeTeam = teams.firstOrNull { it.id == setup.homeTeamId } ?: filteredTeams.first()
    val awayTeam = teams.firstOrNull { it.id == setup.awayTeamId } ?: filteredTeams.last()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyPrimary, NavyDeepest)))
            .navigationBarsPadding()
    ) {
        TopHeaderBar(
            title = "Match Hub",
            coins = economy.coins,
            goldGp = economy.goldGp,
            showBack = true,
            onBack = onBack
        )

        // Mode Tabs Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MatchMode.entries.forEach { mode ->
                val selected = setup.mode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) ElectricCyan else NavyCard)
                        .border(1.dp, if (selected) ElectricCyan else NavyBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            val pool = when (mode) {
                                MatchMode.CLUB_VS_CLUB -> teams.filter { it.category == TeamCategory.CLUB }
                                MatchMode.NATIONAL_VS_NATIONAL -> teams.filter { it.category == TeamCategory.NATIONAL }
                                else -> teams
                            }
                            onUpdateSetup {
                                it.copy(
                                    mode = mode,
                                    homeTeamId = pool.firstOrNull()?.id ?: it.homeTeamId,
                                    awayTeamId = pool.getOrNull(1)?.id ?: it.awayTeamId,
                                    useMyDreamSquadForHome = mode == MatchMode.EXHIBITION || mode == MatchMode.TRAINING
                                )
                            }
                        }
                        .padding(vertical = 8.dp, horizontal = 6.dp)
                        .testTag("mode_tab_${mode.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (selected) NavyDeepest else TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        if (setup.mode == MatchMode.TOURNAMENT_CUP) {
            TournamentBracketPane(
                teams = teams,
                tournament = tournament,
                selectedTeam = homeTeam,
                onStartTournament = onStartTournament,
                onPlayNextCupMatch = { userHome, opponent ->
                    onKickOff(
                        setup.copy(
                            mode = MatchMode.TOURNAMENT_CUP,
                            homeTeamId = userHome.id,
                            awayTeamId = opponent.id,
                            useMyDreamSquadForHome = false
                        )
                    )
                },
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            )
        } else {
            // Standard Matchup + Team Picker Landscape Split
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left: Team Roster Selector (Club / National)
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavyCard.copy(alpha = 0.72f))
                        .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SideSelectTab(
                            label = "SELECT HOME",
                            active = pickingHomeSide,
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f),
                            onClick = { pickingHomeSide = true }
                        )
                        SideSelectTab(
                            label = "SELECT AWAY",
                            active = !pickingHomeSide,
                            accent = VibrantYellow,
                            modifier = Modifier.weight(1f),
                            onClick = { pickingHomeSide = false }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(filteredTeams, key = { it.id }) { team ->
                            val isSelected = if (pickingHomeSide) team.id == homeTeam.id else team.id == awayTeam.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) NavyCardElevated else NavyDeepest.copy(alpha = 0.65f))
                                    .border(
                                        1.2.dp,
                                        if (isSelected) (if (pickingHomeSide) ElectricCyan else VibrantYellow) else NavyBorder.copy(alpha = 0.5f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        onUpdateSetup {
                                            if (pickingHomeSide) it.copy(homeTeamId = team.id)
                                            else it.copy(awayTeamId = team.id)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TeamCrest(team = team, size = 34.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = team.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = team.leagueOrRegion,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = "${team.rating}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = BarlowCondensedFamily),
                                    color = VibrantYellow
                                )
                            }
                        }
                    }
                }

                // Right: Live Matchup & Kit Preview + Kick-Off Button
                Column(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavyCard.copy(alpha = 0.85f))
                        .border(1.2.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Versus Header + Kits
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MatchSidePreview(
                            team = homeTeam,
                            useAwayKit = setup.homeUseAwayKit,
                            sideTag = "HOME (YOU)",
                            accent = ElectricCyan,
                            onToggleKit = { onUpdateSetup { it.copy(homeUseAwayKit = !it.homeUseAwayKit) } }
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "VS",
                                style = MaterialTheme.typography.displayMedium.copy(fontFamily = BarlowCondensedFamily),
                                color = VibrantYellow
                            )
                            Text(
                                text = "${settings.matchDurationMinutes} MIN • ${settings.difficulty.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        MatchSidePreview(
                            team = awayTeam,
                            useAwayKit = setup.awayUseAwayKit,
                            sideTag = if (setup.mode == MatchMode.TRAINING) "PRACTICE GK" else "AWAY (CPU)",
                            accent = VibrantYellow,
                            onToggleKit = { onUpdateSetup { it.copy(awayUseAwayKit = !it.awayUseAwayKit) } }
                        )
                    }

                    // Use My Dream Team (with 108 OVR Messi!) Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NavyDeepest.copy(alpha = 0.72f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Use My Dream Team XI (Includes 108 Messi)",
                                style = MaterialTheme.typography.titleMedium,
                                color = EpicGold
                            )
                            Text(
                                text = "Turn off to play with ${homeTeam.name}'s authentic real-world roster",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = setup.useMyDreamSquadForHome,
                            onCheckedChange = { checked ->
                                onUpdateSetup { it.copy(useMyDreamSquadForHome = checked) }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = NavyDeepest, checkedTrackColor = EpicGold)
                        )
                    }

                    // Kick Off CTA
                    Button(
                        onClick = { onKickOff(setup) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VibrantYellow,
                            contentColor = NavyDeepest
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("kick_off_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "KICK OFF • ${setup.mode.label.uppercase()}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SideSelectTab(
    label: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) accent.copy(alpha = 0.22f) else NavyDeepest)
            .border(1.dp, if (active) accent else NavyBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = if (active) accent else TextSecondary
        )
    }
}

@Composable
private fun MatchSidePreview(
    team: Team,
    useAwayKit: Boolean,
    sideTag: String,
    accent: Color,
    onToggleKit: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = sideTag,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TeamCrest(team = team, size = 48.dp)
            Spacer(Modifier.width(8.dp))
            KitPreviewCard(
                kit = if (useAwayKit) team.awayKit else team.homeKit,
                label = if (useAwayKit) "AWAY KIT" else "HOME KIT",
                size = 56.dp,
                modifier = Modifier.clickable(onClick = onToggleKit)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = team.name,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(NavyDeepest)
                .clickable(onClick = onToggleKit)
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch Kit", tint = ElectricCyan, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text("Switch Kit", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
        }
    }
}

@Composable
private fun TournamentBracketPane(
    teams: List<Team>,
    tournament: TournamentState,
    selectedTeam: Team,
    onStartTournament: (String, TeamCategory) -> Unit,
    onPlayNextCupMatch: (Team, Team) -> Unit,
    modifier: Modifier = Modifier
) {
    val teamMap = remember(teams) { teams.associateBy { it.id } }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left controls for starting / resetting Cup
        Column(
            modifier = Modifier
                .width(210.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(NavyCard)
                .border(1.dp, EpicGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = EpicGold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("TOURNAMENT CUP", style = MaterialTheme.typography.titleLarge, color = EpicGold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (tournament.active) tournament.cupName else "Start an 8-team knockout tournament saved offline!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                tournament.championTeamId?.let { champId ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "CHAMPION: ${teamMap[champId]?.name ?: champId}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = SuccessGreen
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onStartTournament("barcelona", TeamCategory.CLUB) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NavyDeepest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("NEW CLUB CUP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                }
                Button(
                    onClick = { onStartTournament("argentina", TeamCategory.NATIONAL) },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("NEW NATIONS CUP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                }
            }
        }

        // Right Bracket View (Quarterfinals -> Semifinals -> Final)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(NavyCard.copy(alpha = 0.78f))
                .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (tournament.fixtures.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Select New Club Cup or New Nations Cup on the left to draw the 8-team knockout bracket.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            } else {
                val roundNames = listOf("QUARTER-FINALS", "SEMI-FINALS", "GRAND FINAL")
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (r in 0..2) {
                        val rFixtures = tournament.fixtures.filter { it.round == r }
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = roundNames[r],
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (tournament.currentRound == r && tournament.active) VibrantYellow else ElectricCyan
                            )
                            rFixtures.forEach { fx ->
                                val h = teamMap[fx.homeTeamId]
                                val a = teamMap[fx.awayTeamId]
                                val isUserMatch = fx.homeTeamId == tournament.userTeamId || fx.awayTeamId == tournament.userTeamId
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isUserMatch) NavyCardElevated else NavyDeepest.copy(alpha = 0.7f))
                                        .border(1.dp, if (isUserMatch) VibrantYellow else NavyBorder, RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "${h?.shortName ?: fx.homeTeamId}  ${fx.homeGoals ?: "-"} : ${fx.awayGoals ?: "-"}  ${a?.shortName ?: fx.awayTeamId}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isUserMatch) VibrantYellow else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Play Next Cup Match Button
                val activeFx = tournament.fixtures.firstOrNull {
                    it.round == tournament.currentRound &&
                        (it.homeTeamId == tournament.userTeamId || it.awayTeamId == tournament.userTeamId) &&
                        it.winnerTeamId == null
                }
                if (activeFx != null && tournament.active) {
                    val userTeam = teamMap[tournament.userTeamId] ?: selectedTeam
                    val oppId = if (activeFx.homeTeamId == tournament.userTeamId) activeFx.awayTeamId else activeFx.homeTeamId
                    val oppTeam = teamMap[oppId] ?: teams.last()
                    Button(
                        onClick = { onPlayNextCupMatch(userTeam, oppTeam) },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "PLAY ${roundNames[tournament.currentRound]}: ${userTeam.name} vs ${oppTeam.name}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
        }
    }
}
