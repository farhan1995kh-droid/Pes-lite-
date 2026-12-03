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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEconomyAndTactics
import com.example.data.model.LiveForm
import com.example.data.model.Player
import com.example.data.model.Team
import com.example.data.model.TeamCategory
import com.example.ui.components.FormArrowBadge
import com.example.ui.components.MessiEpicCard
import com.example.ui.components.PositionPill
import com.example.ui.components.TeamCrest
import com.example.ui.components.TopHeaderBar
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpicGold
import com.example.ui.theme.EpicGoldLight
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
fun MyTeamScreen(
    economy: UserEconomyAndTactics,
    players: List<Player>,
    teams: List<Team>,
    onSavePlayerEdit: (Player) -> Unit,
    onSignPlayer: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var filterTab by remember { mutableIntStateOf(0) } // 0 = My Team, 1 = All Players, 2 = Transfer & Editor
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlayerId by remember { mutableStateOf(players.firstOrNull { it.isSpecialMessi }?.id ?: players.firstOrNull()?.id) }
    var editingMode by remember { mutableStateOf(false) }

    val teamMap = remember(teams) { teams.associateBy { it.id } }

    val filteredPlayers = remember(players, filterTab, searchQuery) {
        val base = when (filterTab) {
            0 -> players.filter { it.isOwnedInMyTeam }
            else -> players
        }
        if (searchQuery.isBlank()) base
        else base.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.nationality.contains(searchQuery, ignoreCase = true) ||
                (teamMap[it.teamId]?.name?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    val selectedPlayer = players.firstOrNull { it.id == selectedPlayerId } ?: filteredPlayers.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyPrimary, NavyDeepest)))
            .navigationBarsPadding()
    ) {
        TopHeaderBar(
            title = "My Team • Squad & Transfer Editor",
            coins = economy.coins,
            goldGp = economy.goldGp,
            showBack = true,
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // LEFT: Filter, Search & Squad List
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyCard.copy(alpha = 0.80f))
                    .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("MY SQUAD", "ALL ROSTERS", "TRANSFER EDITOR").forEachIndexed { idx, label ->
                        val active = filterTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ElectricCyan else NavyDeepest)
                                .clickable {
                                    filterTab = idx
                                    editingMode = (idx == 2)
                                }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (active) NavyDeepest else TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search player, club, or nation...", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = NavyBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(filteredPlayers, key = { it.id }) { player ->
                        val isSelected = selectedPlayer?.id == player.id
                        val club = teamMap[player.teamId]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        player.isSpecialMessi -> Color(0xFF332605)
                                        isSelected -> NavyCardElevated
                                        else -> NavyDeepest.copy(alpha = 0.7f)
                                    }
                                )
                                .border(
                                    width = if (isSelected || player.isSpecialMessi) 1.5.dp else 1.dp,
                                    color = when {
                                        isSelected -> ElectricCyan
                                        player.isSpecialMessi -> EpicGold
                                        else -> NavyBorder.copy(alpha = 0.5f)
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedPlayerId = player.id }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PositionPill(player.position)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = player.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (player.isSpecialMessi) EpicGoldLight else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${club?.name ?: player.teamId} • ${player.nationality}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            FormArrowBadge(player.liveForm)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${player.ovr}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = BarlowCondensedFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (player.isSpecialMessi) EpicGoldLight else VibrantYellow
                            )
                        }
                    }
                }
            }

            // RIGHT: Detailed Player Stats OR Offline Transfer & Rating Editor
            Box(
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyCard.copy(alpha = 0.88f))
                    .border(1.2.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                if (selectedPlayer == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Select a player to inspect stats or transfer", color = TextSecondary)
                    }
                } else if (editingMode) {
                    PlayerTransferEditorPanel(
                        player = selectedPlayer,
                        teams = teams,
                        onSave = { edited ->
                            onSavePlayerEdit(edited)
                            editingMode = false
                        },
                        onCancel = { editingMode = false }
                    )
                } else {
                    PlayerStatsDetailPanel(
                        player = selectedPlayer,
                        team = teamMap[selectedPlayer.teamId],
                        onEditClick = { editingMode = true },
                        onSignClick = { onSignPlayer(selectedPlayer.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerStatsDetailPanel(
    player: Player,
    team: Team?,
    onEditClick: () -> Unit,
    onSignClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (player.isSpecialMessi) {
                    MessiEpicCard(width = 112.dp, height = 152.dp, showSignatureStats = false)
                    Spacer(Modifier.width(12.dp))
                } else if (team != null) {
                    TeamCrest(team = team, size = 50.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Column {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (player.isSpecialMessi) EpicGoldLight else TextPrimary
                    )
                    Text(
                        text = "${team?.name ?: player.teamId} • #${player.jerseyNumber} • ${player.preferredFoot} Foot",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        PositionPill(player.position)
                        player.altPositions.forEach { PositionPill(it) }
                        FormArrowBadge(player.liveForm)
                    }
                    if (player.editionTag != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${player.editionTag} Edition • ${player.ovr} OVR",
                            style = MaterialTheme.typography.labelMedium,
                            color = EpicGold
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${player.ovr}",
                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = BarlowCondensedFamily),
                    color = if (player.isSpecialMessi) EpicGoldLight else VibrantYellow
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!player.isOwnedInMyTeam) {
                        Button(
                            onClick = onSignClick,
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("FREE SIGN", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                        }
                    }
                    Button(
                        onClick = onEditClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NavyDeepest),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("open_transfer_editor_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("TRANSFER / EDIT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                    }
                }
            }
        }

        // Two-Column Stat Bars
        val statsList = listOf(
            "Ball Control" to player.stats.ballControl,
            "Dribbling" to player.stats.dribbling,
            "Tight Possession" to player.stats.tightPossession,
            "Finishing" to player.stats.finishing,
            "Curl" to player.stats.curl,
            "Balance" to player.stats.balance,
            "Offensive Awareness" to player.stats.offensiveAwareness,
            "Low Pass" to player.stats.lowPass,
            "Lofted Pass" to player.stats.loftedPass,
            "Acceleration" to player.stats.acceleration,
            "Speed" to player.stats.speed,
            "Kicking Power" to player.stats.kickingPower,
            "Stamina" to player.stats.stamina,
            "Tackling" to player.stats.tackling
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                statsList.take(7).forEach { (label, value) -> StatProgressRow(label, value) }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                statsList.drop(7).forEach { (label, value) -> StatProgressRow(label, value) }
            }
        }
    }
}

@Composable
private fun StatProgressRow(label: String, value: Int) {
    val barColor = when {
        value >= 95 -> ElectricCyan
        value >= 88 -> SuccessGreen
        value >= 78 -> VibrantYellow
        else -> TextSecondary
    }
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(
                text = "$value",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = barColor
            )
        }
        Spacer(Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { (value / 99f).coerceIn(0f, 1f) },
            color = barColor,
            trackColor = NavyDeepest,
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun PlayerTransferEditorPanel(
    player: Player,
    teams: List<Team>,
    onSave: (Player) -> Unit,
    onCancel: () -> Unit
) {
    var targetTeamId by remember(player.id) { mutableStateOf(player.teamId) }
    var editedOvr by remember(player.id) { mutableIntStateOf(player.ovr) }
    var editedForm by remember(player.id) { mutableStateOf(player.liveForm) }
    var editedFinishing by remember(player.id) { mutableIntStateOf(player.stats.finishing) }
    var editedDribbling by remember(player.id) { mutableIntStateOf(player.stats.dribbling) }
    var editedSpeed by remember(player.id) { mutableIntStateOf(player.stats.speed) }

    val clubs = remember(teams) { teams.filter { it.category == TeamCategory.CLUB } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = VibrantYellow)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "OFFLINE TRANSFER & EDITOR: ${player.shortName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = VibrantYellow
                )
            }
            Text(
                text = "CANCEL",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                modifier = Modifier.clickable(onClick = onCancel).padding(6.dp)
            )
        }

        // Club Transfer Picker
        Text("TRANSFER TO CLUB", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(clubs, key = { it.id }) { club ->
                val selected = club.id == targetTeamId
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) ElectricCyan.copy(alpha = 0.22f) else NavyDeepest)
                        .border(1.dp, if (selected) ElectricCyan else NavyBorder, RoundedCornerShape(8.dp))
                        .clickable { targetTeamId = club.id }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamCrest(club, size = 24.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(club.shortName, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                }
            }
        }

        // Live Form Override
        Text("LIVE FORM ARROW (A–E)", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LiveForm.entries.forEach { form ->
                val selected = editedForm == form
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) form.color.copy(alpha = 0.28f) else NavyDeepest)
                        .border(1.2.dp, if (selected) form.color else NavyBorder, RoundedCornerShape(8.dp))
                        .clickable { editedForm = form }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    FormArrowBadge(form)
                }
            }
        }

        // OVR & Core Attribute Sliders
        EditorSliderRow("Overall Rating (OVR)", editedOvr, 55..108) { editedOvr = it }
        EditorSliderRow("Dribbling", editedDribbling, 45..99) { editedDribbling = it }
        EditorSliderRow("Finishing", editedFinishing, 45..99) { editedFinishing = it }
        EditorSliderRow("Speed", editedSpeed, 45..99) { editedSpeed = it }

        Button(
            onClick = {
                onSave(
                    player.copy(
                        teamId = targetTeamId,
                        ovr = editedOvr,
                        liveForm = editedForm,
                        stats = player.stats.copy(
                            dribbling = editedDribbling,
                            finishing = editedFinishing,
                            speed = editedSpeed
                        )
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("save_player_edit_button")
        ) {
            Icon(Icons.Filled.Save, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("SAVE TRANSFER & RATINGS OFFLINE", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
        }
    }
}

@Composable
private fun EditorSliderRow(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            Text("$value", style = MaterialTheme.typography.titleMedium, color = CelestialBlue)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            colors = SliderDefaults.colors(thumbColor = VibrantYellow, activeTrackColor = ElectricCyan)
        )
    }
}
