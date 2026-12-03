package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEconomyAndTactics
import com.example.data.model.CameraAngle
import com.example.data.model.CommentaryStyle
import com.example.data.model.ControlType
import com.example.data.model.CursorChangeMode
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsQuality
import com.example.data.model.MatchDifficulty
import com.example.data.model.StadiumLighting
import com.example.data.model.Team
import com.example.ui.components.TeamCrest
import com.example.ui.components.TopHeaderBar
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
fun SettingsScreen(
    economy: UserEconomyAndTactics,
    settings: GameSettings,
    teams: List<Team>,
    isSyncingLiveUpdate: Boolean,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onRefillNow: () -> Unit,
    onTriggerLiveUpdate: (String) -> Unit,
    onImportLogo: (String, Uri) -> Unit,
    onImportJersey: (String, Boolean, Uri) -> Unit,
    onImportJsonPack: (Uri) -> Unit,
    onClearCustomPacks: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableIntStateOf(0) }
    var selectedPackTeamId by remember { mutableStateOf(teams.firstOrNull()?.id ?: "barcelona") }
    var endpointDraft by remember(settings.liveUpdateEndpoint) { mutableStateOf(settings.liveUpdateEndpoint) }

    // Zero-permission Android Photo Picker & SAF launchers (Play Policy Compliant!)
    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportLogo(selectedPackTeamId, uri)
    }
    val homeKitPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportJersey(selectedPackTeamId, false, uri)
    }
    val awayKitPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportJersey(selectedPackTeamId, true, uri)
    }
    val jsonPackPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportJsonPack(uri)
    }

    val tabs = listOf("CONTROLS", "MATCH", "CAMERA", "GRAPHICS & AUDIO", "KIT PACKS & SYNC")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyPrimary, NavyDeepest)))
            .navigationBarsPadding()
    ) {
        TopHeaderBar(
            title = "Settings & Customization",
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
            // Left Vertical Tab Rail
            Column(
                modifier = Modifier
                    .width(185.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyCard.copy(alpha = 0.85f))
                    .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) ElectricCyan else NavyDeepest)
                            .clickable { activeTab = idx }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("settings_tab_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (selected) NavyDeepest else TextPrimary
                        )
                    }
                }
            }

            // Right Settings Content Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyCard.copy(alpha = 0.85f))
                    .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        // CONTROL SETTINGS
                        SettingOptionRow(
                            title = "Control Type",
                            options = ControlType.entries.map { it.label },
                            selectedIndex = ControlType.entries.indexOf(settings.controlType),
                            onSelect = { idx -> onUpdateSettings { it.copy(controlType = ControlType.entries[idx]) } }
                        )
                        SettingOptionRow(
                            title = "Cursor Change",
                            options = CursorChangeMode.entries.map { it.label },
                            selectedIndex = CursorChangeMode.entries.indexOf(settings.cursorChange),
                            onSelect = { idx -> onUpdateSettings { it.copy(cursorChange = CursorChangeMode.entries[idx]) } }
                        )
                        SettingSliderRow(
                            title = "Button Opacity",
                            valueLabel = "${(settings.buttonOpacity * 100).toInt()}%",
                            value = settings.buttonOpacity,
                            range = 0.35f..1.0f,
                            onChange = { v -> onUpdateSettings { it.copy(buttonOpacity = v) } }
                        )
                        SettingSliderRow(
                            title = "Button Size",
                            valueLabel = "${(settings.buttonSize * 100).toInt()}%",
                            value = settings.buttonSize,
                            range = 0.80f..1.25f,
                            onChange = { v -> onUpdateSettings { it.copy(buttonSize = v) } }
                        )
                        SettingToggleRow(
                            title = "Directional Guide",
                            subtitle = "Show aiming arrow & joystick vector ring under controlled player",
                            checked = settings.showDirectionalGuide,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(showDirectionalGuide = c) } }
                        )
                    }

                    1 -> {
                        // MATCH SETTINGS
                        val durations = listOf(5, 7, 10, 15)
                        SettingOptionRow(
                            title = "Match Duration",
                            options = durations.map { "$it MIN" },
                            selectedIndex = durations.indexOf(settings.matchDurationMinutes).coerceAtLeast(0),
                            onSelect = { idx -> onUpdateSettings { it.copy(matchDurationMinutes = durations[idx]) } }
                        )
                        SettingOptionRow(
                            title = "Difficulty Level",
                            options = MatchDifficulty.entries.map { it.label },
                            selectedIndex = MatchDifficulty.entries.indexOf(settings.difficulty),
                            onSelect = { idx -> onUpdateSettings { it.copy(difficulty = MatchDifficulty.entries[idx]) } }
                        )
                        SettingOptionRow(
                            title = "Stadium Lighting (Spotify Camp Nou)",
                            options = StadiumLighting.entries.map { it.label },
                            selectedIndex = StadiumLighting.entries.indexOf(settings.stadiumLighting),
                            onSelect = { idx -> onUpdateSettings { it.copy(stadiumLighting = StadiumLighting.entries[idx]) } }
                        )
                        SettingToggleRow(
                            title = "Extra Time & Penalties",
                            subtitle = "Play 30-min Extra Time and Penalty Shootout if tied at 90'",
                            checked = settings.extraTimeAndPenalties,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(extraTimeAndPenalties = c) } }
                        )
                    }

                    2 -> {
                        // CAMERA SETTINGS
                        SettingOptionRow(
                            title = "3D Broadcast Camera Angle",
                            options = CameraAngle.entries.map { it.label },
                            selectedIndex = CameraAngle.entries.indexOf(settings.cameraAngle),
                            onSelect = { idx -> onUpdateSettings { it.copy(cameraAngle = CameraAngle.entries[idx]) } }
                        )
                        Text(
                            text = "Broadcast (PES Classic) delivers the iconic angled TV perspective showcasing Camp Nou's towering stands and grass stripes. Switch between Dynamic Wide, Close Action / Set-Piece, or High Tactical anytime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    3 -> {
                        // GRAPHICS, DUAL COMMENTARY, STADIUM AUDIO & UNLIMITED CURRENCY
                        SettingOptionRow(
                            title = "Graphics Quality",
                            options = GraphicsQuality.entries.map { it.label },
                            selectedIndex = GraphicsQuality.entries.indexOf(settings.graphicsQuality),
                            onSelect = { idx -> onUpdateSettings { it.copy(graphicsQuality = GraphicsQuality.entries[idx]) } }
                        )
                        val fpsList = listOf(30, 60)
                        SettingOptionRow(
                            title = "Target Frame Rate",
                            options = listOf("30 FPS", "60 FPS"),
                            selectedIndex = fpsList.indexOf(settings.targetFps).coerceAtLeast(0),
                            onSelect = { idx -> onUpdateSettings { it.copy(targetFps = fpsList[idx]) } }
                        )
                        SettingOptionRow(
                            title = "Dual Commentary Style (Lead + Pitch-Side Analyst)",
                            options = CommentaryStyle.entries.map { it.label },
                            selectedIndex = CommentaryStyle.entries.indexOf(settings.commentaryStyle),
                            onSelect = { idx -> onUpdateSettings { it.copy(commentaryStyle = CommentaryStyle.entries[idx]) } }
                        )
                        Text(
                            text = "${settings.commentaryStyle.leadName} & ${settings.commentaryStyle.analystName}: ${settings.commentaryStyle.vibeDescription}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EpicGold
                        )
                        SettingToggleRow(
                            title = "Dual Voice Commentary (Audio Only)",
                            subtitle = "Enable or mute live Lead + Pitch-Side Analyst voice commentary (no on-screen captions)",
                            checked = settings.commentaryEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(commentaryEnabled = c) } }
                        )
                        SettingSliderRow("Master Volume", "${(settings.masterVolume * 100).toInt()}%", settings.masterVolume, 0f..1f) { v ->
                            onUpdateSettings { it.copy(masterVolume = v) }
                        }
                        SettingSliderRow("Commentary Volume", "${(settings.commentaryVolume * 100).toInt()}%", settings.commentaryVolume, 0f..1f) { v ->
                            onUpdateSettings { it.copy(commentaryVolume = v) }
                        }
                        SettingSliderRow("Crowd & Fans Atmosphere", "${(settings.crowdVolume * 100).toInt()}%", settings.crowdVolume, 0f..1f) { v ->
                            onUpdateSettings { it.copy(crowdVolume = v) }
                        }
                        SettingSliderRow("Pitch SFX (Kicks, Post, Whistle)", "${(settings.sfxVolume * 100).toInt()}%", settings.sfxVolume, 0f..1f) { v ->
                            onUpdateSettings { it.copy(sfxVolume = v) }
                        }
                        SettingSliderRow("Menu Music Volume", "${(settings.musicVolume * 100).toInt()}%", settings.musicVolume, 0f..1f) { v ->
                            onUpdateSettings { it.copy(musicVolume = v) }
                        }
                        SettingToggleRow(
                            title = "Free Unlimited Currency Refill",
                            subtitle = "Keeps Coins & Gold (GP) permanently locked at 999,999,999",
                            checked = settings.unlimitedFreeRefill,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(unlimitedFreeRefill = c) } }
                        )
                        Button(
                            onClick = onRefillNow,
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest),
                            modifier = Modifier.testTag("free_refill_button")
                        ) {
                            Text("INSTANT REFILL TO 999,999,999", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    4 -> {
                        // CUSTOM KIT & LOGO PACK IMPORTER + LIVE UPDATE ENDPOINT
                        Text("REAL-TIME SQUAD LIVE UPDATE ENDPOINT", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = endpointDraft,
                                onValueChange = {
                                    endpointDraft = it
                                    onUpdateSettings { s -> s.copy(liveUpdateEndpoint = it) }
                                },
                                label = { Text("JSON Roster URL") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = NavyBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onTriggerLiveUpdate(endpointDraft) },
                                enabled = !isSyncingLiveUpdate,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NavyDeepest),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Icon(Icons.Filled.CloudSync, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (isSyncingLiveUpdate) "SYNCING..." else "SYNC NOW")
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text("IMPORT CUSTOM KIT & LOGO PACK (PNG / JSON)", style = MaterialTheme.typography.titleMedium, color = EpicGold)
                        Text(
                            text = "Select any club or national team below to import custom PNG crests, Home/Away kit images, or a batch JSON color pack stored locally offline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(teams, key = { it.id }) { team ->
                                val selected = team.id == selectedPackTeamId
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) ElectricCyan.copy(alpha = 0.22f) else NavyDeepest)
                                        .border(1.dp, if (selected) ElectricCyan else NavyBorder, RoundedCornerShape(8.dp))
                                        .clickable { selectedPackTeamId = team.id }
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TeamCrest(team, size = 24.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(team.shortName, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NavyDeepest)
                            ) {
                                Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("IMPORT LOGO PNG", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                            }
                            Button(
                                onClick = {
                                    homeKitPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest)
                            ) {
                                Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("HOME KIT PNG", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                            }
                            Button(
                                onClick = {
                                    awayKitPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EpicGold, contentColor = NavyDeepest)
                            ) {
                                Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("AWAY KIT PNG", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { jsonPackPicker.launch(arrayOf("application/json", "text/plain")) },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyDeepest, contentColor = ElectricCyan)
                            ) {
                                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("IMPORT JSON PACK", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                            }
                            Button(
                                onClick = onClearCustomPacks,
                                colors = ButtonDefaults.buttonColors(containerColor = NavyDeepest, contentColor = TextSecondary)
                            ) {
                                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("RESET DEFAULTS", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingOptionRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options.indices.toList()) { idx ->
                val active = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) VibrantYellow else NavyDeepest)
                        .border(1.dp, if (active) VibrantYellow else NavyBorder, RoundedCornerShape(8.dp))
                        .clickable { onSelect(idx) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = options[idx],
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (active) NavyDeepest else TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(valueLabel, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = VibrantYellow, activeTrackColor = ElectricCyan)
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(NavyDeepest.copy(alpha = 0.72f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = NavyDeepest, checkedTrackColor = ElectricCyan)
        )
    }
}
