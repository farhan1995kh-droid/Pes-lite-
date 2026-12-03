package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.CommentaryEngine
import com.example.audio.MatchAudioEngine
import com.example.data.model.CameraAngle
import com.example.data.model.ControlType
import com.example.data.model.FormationType
import com.example.data.model.GameSettings
import com.example.data.model.MatchSetup
import com.example.data.model.Player
import com.example.data.model.StadiumLighting
import com.example.data.model.Team
import com.example.data.model.TeamPlaystyle
import com.example.engine.MatchEngine
import com.example.engine.MatchHudSnapshot
import com.example.engine.MatchPhase
import com.example.ui.components.TeamCrest
import com.example.ui.stadium.MatchPitchCanvas
import com.example.ui.stadium.MatchRadarMiniMap
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpicGold
import com.example.ui.theme.EpicGoldLight
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.StunningPurple
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantYellow
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun MatchGameplayScreen(
    homeTeam: Team,
    awayTeam: Team,
    homeStartingXI: List<Player>,
    homeBench: List<Player>,
    awayStartingXI: List<Player>,
    initialFormation: FormationType,
    initialPlaystyle: TeamPlaystyle,
    settings: GameSettings,
    setup: MatchSetup,
    audioEngine: MatchAudioEngine,
    onMatchFinished: (homeGoals: Int, awayGoals: Int, homeWonPenalties: Boolean?) -> Unit,
    onExitToMenu: () -> Unit
) {
    val context = LocalContext.current
    val commentaryEngine = remember(homeTeam.id, awayTeam.id, setup) {
        CommentaryEngine(context).apply {
            style = settings.commentaryStyle
            enabled = settings.commentaryEnabled
            volume = settings.masterVolume * settings.commentaryVolume
        }
    }

    LaunchedEffect(settings.commentaryStyle, settings.commentaryEnabled, settings.masterVolume, settings.commentaryVolume) {
        commentaryEngine.style = settings.commentaryStyle
        commentaryEngine.enabled = settings.commentaryEnabled
        commentaryEngine.volume = settings.masterVolume * settings.commentaryVolume
    }

    val engine = remember(homeTeam.id, awayTeam.id, setup) {
        MatchEngine(
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            homeStartingXI = homeStartingXI,
            homeBench = homeBench.toMutableList(),
            awayStartingXI = awayStartingXI,
            homeFormation = initialFormation,
            awayFormation = awayTeam.defaultFormation,
            homePlaystyle = initialPlaystyle,
            awayPlaystyle = awayTeam.defaultPlaystyle,
            settings = settings,
            mode = setup.mode,
            audio = audioEngine,
            onCommentaryEvent = commentaryEngine::onMatchEvent
        )
    }

    DisposableEffect(engine, commentaryEngine) {
        audioEngine.startCrowdAtmosphere()
        onDispose {
            audioEngine.stopCrowdAtmosphere()
            commentaryEngine.release()
        }
    }

    var isPaused by remember { mutableStateOf(false) }
    var activeCamera by remember { mutableStateOf(settings.cameraAngle) }
    var activeLighting by remember { mutableStateOf(settings.stadiumLighting) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var reportedFinish by remember { mutableStateOf(false) }

    // Floating Joystick visual state
    var joyOrigin by remember { mutableStateOf<Offset?>(null) }
    var joyKnob by remember { mutableStateOf<Offset?>(null) }
    var lastDashTapMs by remember { mutableLongStateOf(0L) }

    BackHandler {
        isPaused = !isPaused
    }

    // Frame-rate independent VSync loop (supports 30Hz, 60Hz, and 120Hz phones identically via fixed-timestep physics inside MatchEngine)
    LaunchedEffect(engine, isPaused, settings.targetFps) {
        var lastNanos = 0L
        val renderIntervalSec = if (settings.targetFps <= 30) 1f / 30f else 0f
        var renderAccum = 0f
        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now
                if (!isPaused) {
                    engine.step(dt)
                    renderAccum += dt
                    if (renderAccum >= renderIntervalSec) {
                        renderAccum = 0f
                        frameTick++
                    }
                }
            }
        }
    }

    val hud = remember(frameTick) { engine.getHudSnapshot() }
    val homeKit = if (setup.homeUseAwayKit) homeTeam.awayKit else homeTeam.homeKit
    val awayKit = if (setup.awayUseAwayKit) awayTeam.awayKit else awayTeam.homeKit

    LaunchedEffect(hud.phase) {
        if (hud.phase == MatchPhase.FULL_TIME && !reportedFinish) {
            reportedFinish = true
            onMatchFinished(hud.homeGoals, hud.awayGoals, hud.penaltyState?.homeWon)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest)
    ) {
        // 1. Full-Screen 3D PES Broadcast Pitch & Spotify Camp Nou Stadium Renderer
        MatchPitchCanvas(
            engine = engine,
            frameTick = frameTick,
            homeKit = homeKit,
            awayKit = awayKit,
            cameraAngle = activeCamera,
            stadiumLighting = activeLighting,
            graphicsQuality = settings.graphicsQuality,
            showDirectionalGuide = settings.showDirectionalGuide
        )

        // 2. PES Broadcast Scoreboard Pill (MM:SS) + Controlled Player & Quick Camera/Lighting Controls
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Classic PES Broadcast Clock & Score Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavyDeepest.copy(alpha = 0.88f))
                    .border(1.2.dp, ElectricCyan.copy(alpha = 0.72f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("match_scoreboard_hud"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(VibrantYellow)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${hud.periodLabel} ${hud.matchClockFormatted}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = BarlowCondensedFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = NavyDeepest
                    )
                }

                TeamCrest(homeTeam, size = 24.dp)
                Text(homeTeam.shortName, style = MaterialTheme.typography.titleMedium, color = Color.White)

                Text(
                    text = "${hud.homeGoals} - ${hud.awayGoals}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = ElectricCyan
                )

                Text(awayTeam.shortName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                TeamCrest(awayTeam, size = 24.dp)
            }

            // Right: Controlled Player Nameplate + Stamina Bar + Camera & Pause Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(NavyDeepest.copy(alpha = 0.86f))
                        .border(
                            1.dp,
                            if (hud.controlledIsMessi) EpicGold else NavyBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = hud.controlledPlayerName,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (hud.controlledIsMessi) EpicGoldLight else Color.White
                        )
                        Text(
                            text = "${hud.controlledPlayerOvr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = VibrantYellow
                        )
                    }
                    LinearProgressIndicator(
                        progress = { hud.controlledPlayerStamina.coerceIn(0f, 1f) },
                        color = if (hud.controlledPlayerStamina > 0.35f) SuccessGreen else DangerRed,
                        trackColor = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.width(112.dp).height(5.dp).clip(RoundedCornerShape(3.dp))
                    )
                }

                IconButton(
                    onClick = {
                        val list = StadiumLighting.entries
                        activeLighting = list[(list.indexOf(activeLighting) + 1) % list.size]
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NavyDeepest.copy(alpha = 0.84f))
                        .border(1.dp, NavyBorder, RoundedCornerShape(10.dp))
                        .testTag("match_lighting_cycle_button")
                ) {
                    Icon(Icons.Filled.WbSunny, contentDescription = "Switch Stadium Lighting", tint = EpicGoldLight, modifier = Modifier.size(18.dp))
                }

                IconButton(
                    onClick = {
                        val list = CameraAngle.entries
                        activeCamera = list[(list.indexOf(activeCamera) + 1) % list.size]
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NavyDeepest.copy(alpha = 0.84f))
                        .border(1.dp, NavyBorder, RoundedCornerShape(10.dp))
                        .testTag("match_camera_cycle_button")
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "Switch Camera", tint = ElectricCyan, modifier = Modifier.size(19.dp))
                }

                IconButton(
                    onClick = { isPaused = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NavyDeepest.copy(alpha = 0.84f))
                        .border(1.dp, VibrantYellow, RoundedCornerShape(10.dp))
                        .testTag("match_pause_button")
                ) {
                    Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = VibrantYellow, modifier = Modifier.size(20.dp))
                }
            }
        }

        // 3. Shot Power / Stunning Shot Gauge Bar OR Set-Piece Prompt Pill
        if (hud.shotCharge > 0.05f) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(NavyDeepest.copy(alpha = 0.86f))
                    .border(1.dp, if (hud.isStunningCharge) StunningPurple else VibrantYellow, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (hud.isStunningCharge) "STUNNING SHOT!" else "SHOT POWER",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (hud.isStunningCharge) StunningPurple else VibrantYellow
                )
                LinearProgressIndicator(
                    progress = { hud.shotCharge.coerceIn(0f, 1f) },
                    color = if (hud.isStunningCharge) StunningPurple else VibrantYellow,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.width(156.dp).height(7.dp).clip(RoundedCornerShape(4.dp))
                )
            }
        } else if (hud.setPiecePrompt != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(NavyDeepest.copy(alpha = 0.86f))
                    .border(1.dp, ElectricCyan, RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = hud.setPiecePrompt,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = VibrantYellow
                )
            }
        }

        // 4. Clean Bottom-Center Semi-Transparent Pitch Radar (NO commentary subtitles on screen)
        MatchRadarMiniMap(
            engine = engine,
            frameTick = frameTick,
            homeColor = homeKit.primaryColor,
            awayColor = awayKit.primaryColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 10.dp)
        )

        // 5. TRUE MULTI-TOUCH CONTROLS LAYER (Active during Play, Kick-Off, and User Set Pieces)
        val controlsActive = hud.phase == MatchPhase.PLAYING || hud.phase == MatchPhase.KICK_OFF || hud.isUserSetPiece
        if (controlsActive) {
            // LEFT HALF: Floating Dynamic Virtual Directional Joystick + Quick Flick Skill-Move Detection
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.46f)
                    .fillMaxHeight(0.75f)
                    .alpha(settings.buttonOpacity)
                    .pointerInput(Unit) {
                        val maxRadius = 115f
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val origin = down.position
                            val downTime = System.currentTimeMillis()
                            joyOrigin = origin
                            joyKnob = origin
                            engine.joyX = 0f
                            engine.joyY = 0f

                            var lastPos = origin
                            var peakDist = 0f
                            val pointerId = down.id
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                if (!change.pressed) break
                                lastPos = change.position
                                val dx = change.position.x - origin.x
                                val dy = change.position.y - origin.y
                                val dist = hypot(dx, dy)
                                if (dist > peakDist) peakDist = dist
                                val clamped = dist.coerceAtMost(maxRadius)
                                val nx = if (dist > 1f) dx / dist else 0f
                                val ny = if (dist > 1f) dy / dist else 0f
                                joyKnob = Offset(origin.x + nx * clamped, origin.y + ny * clamped)
                                engine.joyX = nx * (clamped / maxRadius)
                                engine.joyY = ny * (clamped / maxRadius)
                                change.consume()
                            }
                            // Quick sharp directional flick while holding Dash triggers Step-Over / Ball Roll!
                            val elapsedMs = System.currentTimeMillis() - downTime
                            if (engine.isSprinting && elapsedMs in 40L..210L && peakDist > 75f) {
                                val dy = lastPos.y - origin.y
                                engine.triggerSkillFeint(if (abs(dy) > 20f) dy else 1f)
                            }
                            joyOrigin = null
                            joyKnob = null
                            engine.joyX = 0f
                            engine.joyY = 0f
                        }
                    }
                    .testTag("virtual_joystick_zone")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val base = joyOrigin ?: Offset(135f, size.height - 135f)
                    val knob = joyKnob ?: base
                    val ringR = 74f * settings.buttonSize
                    drawCircle(NavyDeepest.copy(alpha = 0.42f), ringR, base)
                    drawCircle(ElectricCyan.copy(alpha = 0.65f), ringR, base, style = Stroke(3f))
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(ElectricCyan, Color(0xFF005B8F)),
                            center = knob,
                            radius = 32f * settings.buttonSize
                        ),
                        radius = 30f * settings.buttonSize,
                        center = knob
                    )
                }
            }

            // RIGHT HALF: Context-Aware eFootball Classic Buttons OR Touch & Flick Pad
            val btnSize = (58f * settings.buttonSize).dp
            if (settings.controlType == ControlType.CLASSIC_BUTTONS) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 18.dp, bottom = 14.dp)
                        .alpha(settings.buttonOpacity)
                        .size(width = 236.dp, height = 182.dp)
                ) {
                    if (hud.isUserAttacking || hud.isUserSetPiece) {
                        TacticalActionButton(
                            label = "THROUGH",
                            accent = CelestialBlue,
                            size = btnSize,
                            modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 8.dp).testTag("btn_through"),
                            onPressDown = { engine.triggerThroughBall(0.85f) }
                        )
                        TacticalActionButton(
                            label = "SHOOT",
                            accent = VibrantYellow,
                            size = btnSize + 6.dp,
                            modifier = Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = 2.dp).testTag("btn_shoot"),
                            onPressDown = { engine.startShotCharge() },
                            onPressUp = { engine.releaseShot() }
                        )
                        TacticalActionButton(
                            label = "PASS",
                            accent = ElectricCyan,
                            size = btnSize + 4.dp,
                            modifier = Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 14.dp).testTag("btn_pass"),
                            onPressDown = { engine.triggerPass(0.72f) }
                        )
                        TacticalActionButton(
                            label = if (hud.controlledFeintReady) "DASH\n2x SKILL" else "DASH",
                            accent = if (hud.controlledFeintReady) SuccessGreen else TextSecondary,
                            size = btnSize + 4.dp,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 4.dp).testTag("btn_dash"),
                            onPressDown = {
                                val now = System.currentTimeMillis()
                                if (now - lastDashTapMs < 320L) {
                                    engine.triggerSkillFeint()
                                }
                                lastDashTapMs = now
                                engine.isSprinting = true
                            },
                            onPressUp = { engine.isSprinting = false }
                        )
                    } else {
                        TacticalActionButton(
                            label = "SWITCH",
                            accent = CelestialBlue,
                            size = btnSize,
                            modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 8.dp).testTag("btn_switch"),
                            onPressDown = { engine.triggerSwitchPlayer() }
                        )
                        TacticalActionButton(
                            label = "SLIDE",
                            accent = DangerRed,
                            size = btnSize + 4.dp,
                            modifier = Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = 2.dp).testTag("btn_slide"),
                            onPressDown = { engine.triggerSlideTackle() }
                        )
                        TacticalActionButton(
                            label = "MATCH-UP",
                            accent = ElectricCyan,
                            size = btnSize + 4.dp,
                            modifier = Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 14.dp).testTag("btn_matchup"),
                            onPressDown = { engine.isMatchingUp = true },
                            onPressUp = { engine.isMatchingUp = false }
                        )
                        TacticalActionButton(
                            label = "PRESS",
                            accent = VibrantYellow,
                            size = btnSize + 6.dp,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 4.dp).testTag("btn_press"),
                            onPressDown = { engine.isPressing = true },
                            onPressUp = { engine.isPressing = false }
                        )
                    }
                }
            } else {
                // TOUCH & FLICK RIGHT GESTURE ZONE
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxWidth(0.46f)
                        .fillMaxHeight(0.70f)
                        .padding(20.dp)
                        .pointerInput(hud.isUserAttacking, hud.isUserSetPiece) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val start = down.position
                                var end = start
                                val t0 = System.currentTimeMillis()
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                    end = ch.position
                                    if (!ch.pressed) break
                                    ch.consume()
                                }
                                val dist = hypot(end.x - start.x, end.y - start.y)
                                val heldMs = System.currentTimeMillis() - t0
                                if (hud.isUserAttacking || hud.isUserSetPiece) {
                                    when {
                                        dist > 95f -> {
                                            engine.startShotCharge()
                                            engine.shotCharge = (dist / 220f).coerceIn(0.42f, 0.94f)
                                            engine.releaseShot()
                                        }
                                        heldMs > 260L -> engine.triggerThroughBall(0.82f)
                                        else -> engine.triggerPass(0.72f)
                                    }
                                } else {
                                    if (dist > 85f) engine.triggerSlideTackle() else engine.triggerSwitchPlayer()
                                }
                            }
                        },
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Text(
                        text = if (hud.isUserAttacking || hud.isUserSetPiece) "TAP: PASS • HOLD: THROUGH • FLICK: SHOOT" else "TAP: SWITCH • FLICK: SLIDE TACKLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan.copy(alpha = 0.85f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NavyDeepest.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 6. Goal Celebration / Messi GOAT Banner / Kick-Off / Instant Replay Skip Banner
        if (hud.bannerTitle != null && (hud.phase == MatchPhase.KICK_OFF || hud.phase == MatchPhase.GOAL_CELEBRATION || hud.phase == MatchPhase.GOAL_REPLAY)) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (hud.isMessiCelebration) {
                            Brush.horizontalGradient(listOf(Color(0xEE5C4000), Color(0xEE071E4A), Color(0xEE5C4000)))
                        } else {
                            Brush.horizontalGradient(listOf(NavyDeepest.copy(alpha = 0.90f), NavyCard.copy(alpha = 0.92f)))
                        }
                    )
                    .border(
                        2.dp,
                        if (hud.isMessiCelebration) EpicGoldLight else ElectricCyan,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = hud.bannerTitle,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = BarlowCondensedFamily,
                        letterSpacing = 1.6.sp
                    ),
                    color = if (hud.isMessiCelebration) EpicGoldLight else VibrantYellow
                )
                hud.bannerSubtitle?.let {
                    Text(it, style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                if (hud.phase == MatchPhase.GOAL_REPLAY) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { engine.skipReplay() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NavyDeepest)
                    ) {
                        Icon(Icons.Filled.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("SKIP REPLAY", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // 7. Half-Time / Extra-Time Break Modal
        if (hud.phase == MatchPhase.HALF_TIME || hud.phase == MatchPhase.EXTRA_TIME_BREAK) {
            MatchBreakOverlay(
                title = if (hud.phase == MatchPhase.HALF_TIME) "HALF TIME" else "EXTRA TIME",
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                hud = hud,
                buttonText = if (hud.phase == MatchPhase.HALF_TIME) "START 2ND HALF" else "START EXTRA TIME",
                onContinue = { engine.continueFromBreak() }
            )
        }

        // 8. Interactive Penalty Shootout Overlay
        if (hud.phase == MatchPhase.PENALTY_SHOOTOUT && hud.penaltyState != null) {
            val ps = hud.penaltyState
            Box(
                modifier = Modifier.fillMaxSize().background(NavyDeepest.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(NavyCard)
                        .border(2.dp, VibrantYellow, RoundedCornerShape(18.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("PENALTY SHOOTOUT • ROUND ${ps.round}", style = MaterialTheme.typography.headlineMedium, color = VibrantYellow)
                    Text("${homeTeam.shortName} ${ps.homeScore}  -  ${ps.awayScore} ${awayTeam.shortName}", style = MaterialTheme.typography.displayMedium.copy(fontFamily = BarlowCondensedFamily), color = ElectricCyan)
                    Text(ps.statusText, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("TOP LEFT", "CENTER", "TOP RIGHT").forEachIndexed { lane, lbl ->
                            Button(
                                onClick = { engine.takePenaltyKick(lane) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NavyDeepest)
                            ) {
                                Text(lbl, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // 9. Full-Time Summary Modal
        if (hud.phase == MatchPhase.FULL_TIME) {
            Box(
                modifier = Modifier.fillMaxSize().background(NavyDeepest.copy(alpha = 0.90f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(440.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(NavyCard)
                        .border(2.dp, ElectricCyan, RoundedCornerShape(18.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("FULL TIME", style = MaterialTheme.typography.headlineLarge, color = VibrantYellow)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TeamCrest(homeTeam, 42.dp)
                        Text(
                            text = "${hud.homeGoals} - ${hud.awayGoals}",
                            style = MaterialTheme.typography.displayLarge.copy(fontFamily = BarlowCondensedFamily),
                            color = Color.White
                        )
                        TeamCrest(awayTeam, 42.dp)
                    }
                    hud.penaltyState?.let {
                        Text(it.statusText, style = MaterialTheme.typography.titleMedium, color = EpicGold)
                    }
                    hud.manOfTheMatch?.let { motm ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0E2244))
                                .border(1.5.dp, EpicGold, RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "★ MAN OF THE MATCH ★",
                                style = MaterialTheme.typography.labelSmall,
                                color = EpicGold
                            )
                            Text(
                                text = "${motm.playerName}  •  ${"%.1f".format(motm.rating)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "${motm.teamName} · ${motm.positionCode} · OVR ${motm.ovr}  |  ${motm.goals}G ${motm.assists}A ${motm.saves}S",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                        }
                    }
                    StatCompareRow("Possession", "${hud.stats.homePossessionPct}%", "${100 - hud.stats.homePossessionPct}%")
                    StatCompareRow("Shots (On Target)", "${hud.stats.homeShots} (${hud.stats.homeOnTarget})", "${hud.stats.awayShots} (${hud.stats.awayOnTarget})")
                    StatCompareRow("Passes", "${hud.stats.homePasses}", "${hud.stats.awayPasses}")

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onExitToMenu,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NavyDeepest),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CONTINUE TO MENU", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 10. Pause & Live In-Match Substitutions + Tactics Modal
        if (isPaused) {
            MatchPauseAndSubsModal(
                engine = engine,
                onResume = { isPaused = false },
                onQuit = onExitToMenu
            )
        }
    }
}

@Composable
private fun TacticalActionButton(
    label: String,
    accent: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    onPressDown: () -> Unit,
    onPressUp: () -> Unit = {}
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (pressed) accent else NavyDeepest.copy(alpha = 0.72f))
            .border(2.2.dp, accent, CircleShape)
            .pointerInput(onPressDown, onPressUp) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressDown()
                    waitForUpOrCancellation()
                    pressed = false
                    onPressUp()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                lineHeight = 11.sp
            ),
            color = if (pressed) NavyDeepest else Color.White
        )
    }
}

@Composable
private fun MatchBreakOverlay(
    title: String,
    homeTeam: Team,
    awayTeam: Team,
    hud: MatchHudSnapshot,
    buttonText: String,
    onContinue: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(NavyDeepest.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(380.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(NavyCard)
                .border(2.dp, ElectricCyan, RoundedCornerShape(18.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineLarge, color = VibrantYellow)
            Text(
                text = "${homeTeam.shortName} ${hud.homeGoals} - ${hud.awayGoals} ${awayTeam.shortName}",
                style = MaterialTheme.typography.displayMedium.copy(fontFamily = BarlowCondensedFamily),
                color = Color.White
            )
            StatCompareRow("Possession", "${hud.stats.homePossessionPct}%", "${100 - hud.stats.homePossessionPct}%")
            StatCompareRow("Shots", "${hud.stats.homeShots}", "${hud.stats.awayShots}")
            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(buttonText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun StatCompareRow(label: String, left: String, right: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(NavyDeepest.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(left, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(right, style = MaterialTheme.typography.titleMedium, color = VibrantYellow)
    }
}

@Composable
private fun MatchPauseAndSubsModal(
    engine: MatchEngine,
    onResume: () -> Unit,
    onQuit: () -> Unit
) {
    var selectedOutSlot by remember { mutableStateOf<Int?>(null) }
    var subMessage by remember { mutableStateOf("Tap a starter, then tap a bench player to make a live substitution (${engine.subsUsed}/5 used).") }
    var currentFormation by remember { mutableStateOf(engine.homeFormation) }
    var currentPlaystyle by remember { mutableStateOf(engine.homePlaystyle) }

    val homeStarters = engine.players.filter { it.isHome }
    val bench = engine.homeBench.toList()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeepest.copy(alpha = 0.92f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(NavyCard)
                .border(1.5.dp, ElectricCyan, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("MATCH PAUSED • LIVE SUBSTITUTIONS & TACTICS", style = MaterialTheme.typography.titleLarge, color = VibrantYellow)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onResume,
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantYellow, contentColor = NavyDeepest)
                    ) {
                        Text("RESUME MATCH", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onQuit,
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White)
                    ) {
                        Text("QUIT MATCH", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Text(subMessage, style = MaterialTheme.typography.labelSmall, color = ElectricCyan)

            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Text("ON PITCH (SELECT TO SUB OFF)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(homeStarters, key = { it.slotIndex }) { pp ->
                            val selected = selectedOutSlot == pp.slotIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) ElectricCyan.copy(alpha = 0.25f) else NavyDeepest)
                                    .border(1.dp, if (selected) ElectricCyan else NavyBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedOutSlot = pp.slotIndex }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${pp.role.code} • ${pp.player.shortName} (${pp.player.ovr})", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                Text("STA ${(pp.stamina * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = if (pp.stamina > 0.4f) SuccessGreen else DangerRed)
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("BENCH (TAP TO SUB ON)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(bench, key = { it.id }) { sub ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NavyDeepest)
                                    .border(1.dp, NavyBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        val out = selectedOutSlot
                                        if (out != null && engine.makeSubstitution(out, sub)) {
                                            subMessage = "Substituted ${sub.shortName} ON! (${engine.subsUsed}/5 used)"
                                            selectedOutSlot = null
                                        } else {
                                            subMessage = "First select a player on the left to substitute off."
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${sub.position.code} • ${sub.shortName} (${sub.ovr})", style = MaterialTheme.typography.labelMedium, color = EpicGoldLight)
                                Icon(Icons.Filled.SwapHoriz, contentDescription = "Sub On", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FormationType.entries.forEach { f ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (currentFormation == f) ElectricCyan else NavyDeepest)
                                    .clickable {
                                        currentFormation = f
                                        engine.applyTactics(f, currentPlaystyle)
                                    }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(f.displayName, style = MaterialTheme.typography.labelSmall, color = if (currentFormation == f) NavyDeepest else TextPrimary)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TeamPlaystyle.entries.forEach { ps ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (currentPlaystyle == ps) VibrantYellow else NavyDeepest)
                                    .clickable {
                                        currentPlaystyle = ps
                                        engine.applyTactics(currentFormation, ps)
                                    }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ps.displayName.substringBefore(" "), style = MaterialTheme.typography.labelSmall, color = if (currentPlaystyle == ps) NavyDeepest else TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
