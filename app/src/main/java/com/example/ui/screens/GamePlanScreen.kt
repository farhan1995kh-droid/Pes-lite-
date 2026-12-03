package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.local.UserEconomyAndTactics
import com.example.data.model.FormationType
import com.example.data.model.Player
import com.example.data.model.TeamPlaystyle
import com.example.ui.components.FormArrowBadge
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
import com.example.ui.theme.PitchDark
import com.example.ui.theme.PitchLight
import com.example.ui.theme.PitchLine
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantYellow
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GamePlanScreen(
    economy: UserEconomyAndTactics,
    dreamSquad: List<Player>,
    onFormationChange: (FormationType) -> Unit,
    onPlaystyleChange: (TeamPlaystyle) -> Unit,
    onSwapSlots: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedSlot by remember { mutableIntStateOf(-1) }
    var draggingSlot by remember { mutableIntStateOf(-1) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }

    val starters = dreamSquad.take(11)
    val bench = dreamSquad.drop(11)
    val teamStrength = if (starters.isNotEmpty()) (starters.sumOf { it.ovr } * 3.12).toInt() else 3180

    val pulseAnim = rememberInfiniteTransition(label = "messi_pitch_aura")
    val messiAuraPulse by pulseAnim.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "aura"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyPrimary, NavyDeepest)))
            .navigationBarsPadding()
    ) {
        TopHeaderBar(
            title = "Game Plan • Tactics",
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
            // LEFT: Interactive Drag-and-Drop Tactical Pitch + Bench Strip
            Column(
                modifier = Modifier
                    .weight(1.45f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .testTag("game_plan_pitch")
                ) {
                    val density = LocalDensity.current
                    val widthPx = with(density) { maxWidth.toPx() }
                    val heightPx = with(density) { maxHeight.toPx() }

                    // Draw Lush Tactical Pitch
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stripeCount = 10
                        val sw = size.width / stripeCount
                        for (i in 0 until stripeCount) {
                            drawRect(
                                color = if (i % 2 == 0) PitchDark else PitchLight,
                                topLeft = Offset(i * sw, 0f),
                                size = Size(sw + 1f, size.height)
                            )
                        }
                        val pad = 16f
                        drawRect(PitchLine, Offset(pad, pad), Size(size.width - pad * 2, size.height - pad * 2), style = Stroke(2.5f))
                        drawLine(PitchLine, Offset(size.width / 2f, pad), Offset(size.width / 2f, size.height - pad), strokeWidth = 2.5f)
                        drawCircle(PitchLine, radius = size.height * 0.17f, center = Offset(size.width / 2f, size.height / 2f), style = Stroke(2.5f))
                        // Left & Right penalty boxes
                        val boxW = size.width * 0.14f
                        val boxH = size.height * 0.52f
                        drawRect(PitchLine, Offset(pad, (size.height - boxH) / 2f), Size(boxW, boxH), style = Stroke(2.2f))
                        drawRect(PitchLine, Offset(size.width - pad - boxW, (size.height - boxH) / 2f), Size(boxW, boxH), style = Stroke(2.2f))
                    }

                    // Render 11 Interactive Draggable Starter Tokens
                    val slots = economy.formation.slots
                    val tokenW = 72.dp
                    val tokenH = 54.dp
                    val tokenWPx = with(density) { tokenW.toPx() }
                    val tokenHPx = with(density) { tokenH.toPx() }

                    slots.forEachIndexed { idx, slot ->
                        val player = starters.getOrNull(idx) ?: return@forEachIndexed
                        val baseCx = (0.07f + slot.attackX * 0.86f) * widthPx
                        val baseCy = (0.09f + slot.pitchY * 0.82f) * heightPx
                        val isDragging = draggingSlot == idx
                        val isSelected = selectedSlot == idx
                        val offsetX = (baseCx - tokenWPx / 2f + if (isDragging) dragDelta.x else 0f).roundToInt()
                        val offsetY = (baseCy - tokenHPx / 2f + if (isDragging) dragDelta.y else 0f).roundToInt()

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(offsetX, offsetY) }
                                .zIndex(if (isDragging) 10f else if (player.isSpecialMessi) 4f else 1f)
                                .size(tokenW, tokenH)
                                .then(
                                    if (player.isSpecialMessi) {
                                        Modifier.shadow(
                                            elevation = (12 * messiAuraPulse).dp,
                                            shape = RoundedCornerShape(10.dp),
                                            ambientColor = EpicGold,
                                            spotColor = CelestialBlue
                                        )
                                    } else Modifier
                                )
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        player.isSpecialMessi -> Brush.linearGradient(listOf(Color(0xFF4A3300), Color(0xFF0A2A5E)))
                                        isSelected || isDragging -> Brush.linearGradient(listOf(ElectricCyan.copy(alpha = 0.42f), NavyCard))
                                        else -> Brush.linearGradient(listOf(NavyDeepest.copy(alpha = 0.88f), NavyCard.copy(alpha = 0.88f)))
                                    }
                                )
                                .border(
                                    width = if (player.isSpecialMessi || isSelected || isDragging) 2.dp else 1.dp,
                                    color = when {
                                        isDragging -> VibrantYellow
                                        isSelected -> ElectricCyan
                                        player.isSpecialMessi -> EpicGoldLight
                                        else -> NavyBorder
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (selectedSlot == -1) {
                                        selectedSlot = idx
                                    } else if (selectedSlot == idx) {
                                        selectedSlot = -1
                                    } else {
                                        onSwapSlots(selectedSlot, idx)
                                        selectedSlot = -1
                                    }
                                }
                                .pointerInput(idx, slots, widthPx, heightPx) {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggingSlot = idx
                                            dragDelta = Offset.Zero
                                        },
                                        onDragCancel = {
                                            draggingSlot = -1
                                            dragDelta = Offset.Zero
                                        },
                                        onDragEnd = {
                                            val dropX = baseCx + dragDelta.x
                                            val dropY = baseCy + dragDelta.y
                                            var nearest = idx
                                            var bestDist = 110f
                                            slots.forEachIndexed { targetIdx, targetSlot ->
                                                val tCx = (0.07f + targetSlot.attackX * 0.86f) * widthPx
                                                val tCy = (0.09f + targetSlot.pitchY * 0.82f) * heightPx
                                                val d = hypot(dropX - tCx, dropY - tCy)
                                                if (d < bestDist) {
                                                    bestDist = d
                                                    nearest = targetIdx
                                                }
                                            }
                                            if (nearest != idx) {
                                                onSwapSlots(idx, nearest)
                                            }
                                            draggingSlot = -1
                                            dragDelta = Offset.Zero
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            dragDelta += amount
                                        }
                                    )
                                }
                                .padding(horizontal = 4.dp, vertical = 3.dp)
                                .testTag("pitch_slot_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${player.ovr}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = BarlowCondensedFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = if (player.isSpecialMessi) EpicGoldLight else VibrantYellow
                                    )
                                    Text(
                                        text = slot.role.code,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                        color = if (player.isSpecialMessi) CelestialBlue else ElectricCyan
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(player.liveForm.color)
                                    )
                                }
                                Text(
                                    text = player.shortName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Helper hint overlay
                    Text(
                        text = if (selectedSlot >= 0) "Tap another starter or bench player to swap" else "Drag players on pitch or tap two players to swap",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(NavyDeepest.copy(alpha = 0.7f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                // Substitutes Bench Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavyCard.copy(alpha = 0.85f))
                        .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BENCH",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ElectricCyan,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        itemsIndexed(bench) { bIdx, sub ->
                            val actualSlot = 11 + bIdx
                            val isSelected = selectedSlot == actualSlot
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ElectricCyan.copy(alpha = 0.25f) else NavyDeepest)
                                    .border(
                                        1.dp,
                                        if (isSelected) ElectricCyan else if (sub.isSpecialMessi) EpicGold else NavyBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (selectedSlot == -1) {
                                            selectedSlot = actualSlot
                                        } else if (selectedSlot == actualSlot) {
                                            selectedSlot = -1
                                        } else {
                                            onSwapSlots(selectedSlot, actualSlot)
                                            selectedSlot = -1
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                PositionPill(sub.position)
                                Column {
                                    Text(
                                        text = sub.shortName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "OVR ${sub.ovr}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = VibrantYellow
                                    )
                                }
                                FormArrowBadge(sub.liveForm)
                            }
                        }
                    }
                }
            }

            // RIGHT: Formation, Team Playstyle & Team Strength Control Panel
            Column(
                modifier = Modifier
                    .width(235.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyCard.copy(alpha = 0.88f))
                    .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Strength Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(NavyDeepest)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TEAM STRENGTH", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "$teamStrength",
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = BarlowCondensedFamily),
                            color = VibrantYellow
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("GOAT BOOST", style = MaterialTheme.typography.labelSmall, color = EpicGold)
                        Text("ACTIVE", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                    }
                }

                // Formation Selector
                Column {
                    Text(
                        text = "FORMATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ElectricCyan
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FormationType.entries.forEach { f ->
                            val active = economy.formation == f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) ElectricCyan else NavyDeepest)
                                    .border(1.dp, if (active) ElectricCyan else NavyBorder, RoundedCornerShape(8.dp))
                                    .clickable { onFormationChange(f) }
                                    .padding(vertical = 8.dp)
                                    .testTag("formation_${f.displayName}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = f.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (active) NavyDeepest else TextPrimary
                                )
                            }
                        }
                    }
                }

                // Team Playstyle Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "TEAM PLAYSTYLE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ElectricCyan
                    )
                    TeamPlaystyle.entries.forEach { style ->
                        val active = economy.playstyle == style
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ElectricCyan.copy(alpha = 0.18f) else NavyDeepest)
                                .border(1.dp, if (active) ElectricCyan else NavyBorder, RoundedCornerShape(8.dp))
                                .clickable { onPlaystyleChange(style) }
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                                .testTag("playstyle_${style.name.lowercase()}")
                        ) {
                            Text(
                                text = style.displayName,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = if (active) ElectricCyan else TextPrimary
                            )
                            Text(
                                text = style.description,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
