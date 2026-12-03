package com.example.ui.stadium

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.CameraAngle
import com.example.data.model.GraphicsQuality
import com.example.data.model.KitSpec
import com.example.data.model.Position
import com.example.data.model.StadiumLighting
import com.example.engine.MatchEngine
import com.example.engine.MatchPhase
import com.example.engine.PITCH_LENGTH
import com.example.engine.PITCH_WIDTH
import com.example.ui.stadium.AthleticPlayerRig.drawAthleticPlayer
import com.example.ui.stadium.AthleticPlayerRig.drawSoccerBall
import com.example.ui.stadium.BowlAndRoofBuilder.drawApronDugoutsAndTunnel
import com.example.ui.stadium.BowlAndRoofBuilder.drawAtmosphereOverlay
import com.example.ui.stadium.BowlAndRoofBuilder.drawCampNouBowlAndRoof
import com.example.ui.stadium.PitchBuilder.drawGoalFrame
import com.example.ui.stadium.PitchBuilder.drawMowedTurf
import com.example.ui.stadium.PitchBuilder.drawPitchMarkings
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpicGoldLight
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.VibrantYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Main Spotify Camp Nou 3D Broadcast Scene Controller.
 * Assembles the 3D pinhole broadcast camera, Camp Nou bowl & cantilevered roof, mowed grass pitch,
 * dynamic goal nets, articulated athletic player rigs, 3D ball shadow, and stadium lighting presets.
 */
@Composable
fun MatchPitchCanvas(
    engine: MatchEngine,
    frameTick: Long,
    homeKit: KitSpec,
    awayKit: KitSpec,
    cameraAngle: CameraAngle,
    stadiumLighting: StadiumLighting,
    graphicsQuality: GraphicsQuality,
    showDirectionalGuide: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick

        val w = size.width
        val h = size.height
        val palette = CampNouConfig.paletteFor(stadiumLighting)

        // 1. Sky & Stadium Horizon Backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.skyTop, palette.skyHorizon, palette.trackApron),
                startY = 0f,
                endY = h * 0.65f
            )
        )

        // 2. 3D Broadcast Pinhole Camera Rig
        val zoom = engine.cameraZoomDynamic.coerceIn(0.92f, 1.24f)
        val lookX = engine.cameraX
        val lookY = engine.cameraY * 0.70f + (PITCH_WIDTH * 0.48f) * 0.30f
        val lookZ = 0f

        val camX = lookX + (lookX - PITCH_LENGTH / 2f) * cameraAngle.lateralSkew
        val camY = (PITCH_WIDTH * 0.5f) + (lookY - PITCH_WIDTH * 0.5f) * 0.58f + (cameraAngle.camBackDist * 1.44f / zoom)
        val camZ = (cameraAngle.camHeight * 1.18f) / zoom

        val fxRaw = lookX - camX
        val fyRaw = lookY - camY
        val fzRaw = lookZ - camZ
        val fLen = sqrt(fxRaw * fxRaw + fyRaw * fyRaw + fzRaw * fzRaw).coerceAtLeast(0.001f)
        val fx = fxRaw / fLen
        val fy = fyRaw / fLen
        val fz = fzRaw / fLen

        val rLen = hypot(-fy, fx).coerceAtLeast(0.001f)
        val rx = -fy / rLen
        val ry = fx / rLen
        val rz = 0f

        val ux = fy * rz - fz * ry
        val uy = fz * rx - fx * rz
        val uz = fx * ry - fy * rx

        val focal = min(w * 0.62f, h * 1.25f) * cameraAngle.fovScale
        val centerY = h * 0.57f
        val shakeX = engine.cameraShakeOffsetX
        val shakeY = engine.cameraShakeOffsetY

        fun project3D(wx: Float, wy: Float, wz: Float = 0f): ProjectedPoint {
            val vx = wx - camX
            val vy = wy - camY
            val vz = wz - camZ
            val cz = (vx * fx + vy * fy + vz * fz).coerceAtLeast(4.5f)
            val cx = vx * rx + vy * ry + vz * rz
            val cy = vx * ux + vy * uy + vz * uz
            val pScale = focal / cz
            return ProjectedPoint(
                offset = Offset(w * 0.5f + cx * pScale + shakeX, centerY - cy * pScale + shakeY),
                scale = pScale,
                depth = cz
            )
        }

        fun worldToScreen(wx: Float, wy: Float, wz: Float = 0f): Offset = project3D(wx, wy, wz).offset

        // 3. Camp Nou Multi-Tier Bowl, Roof Canopy, Floodlights & Perimeter LED Boards
        drawCampNouBowlAndRoof(
            palette = palette,
            homeKit = homeKit,
            awayKit = awayKit,
            lighting = stadiumLighting,
            graphicsQuality = graphicsQuality,
            isGoalCelebration = engine.phase == MatchPhase.GOAL_CELEBRATION,
            frameTick = frameTick,
            project = ::worldToScreen
        )

        // 4. Touchline Apron, Team Dugouts & Center Player Tunnel
        drawApronDugoutsAndTunnel(palette, ::worldToScreen)

        // 5. Mowed Grass Stripes & Regulation White Pitch Markings
        drawMowedTurf(palette, graphicsQuality, ::worldToScreen)
        drawPitchMarkings(palette.lineColor, frameTick, ::worldToScreen)

        // 6. 3D Goals with Multi-Segment Bulging Nets
        drawGoalFrame(
            isRight = false,
            ripple = if (!engine.netRippleRightGoal) engine.netRippleTimer else 0f,
            impactY = engine.netImpactY,
            project = ::worldToScreen
        )
        drawGoalFrame(
            isRight = true,
            ripple = if (engine.netRippleRightGoal) engine.netRippleTimer else 0f,
            impactY = engine.netImpactY,
            project = ::worldToScreen
        )

        // 7. Grass-Turf Kick-Up Spray Particles
        for (pt in engine.particles) {
            val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            val sp = project3D(pt.x, pt.y, 0.12f)
            drawCircle(
                color = if (pt.isGold) EpicGoldLight.copy(alpha = alpha * 0.92f) else Color(0xFFB5E88F).copy(alpha = alpha * 0.78f),
                radius = (sp.scale * 0.11f * (0.6f + alpha)).coerceIn(1.8f, 5.2f),
                center = sp.offset
            )
        }

        // 8. Depth-Sorted Adult Athletic Player Rigs & 3D Ball (Live or Slow-Mo Goal Replay)
        val replayFrame = if (engine.phase == MatchPhase.GOAL_REPLAY) engine.currentReplayFrame else null

        if (replayFrame != null) {
            replayFrame.players
                .map { it to project3D(it.x, it.y, 0f) }
                .sortedByDescending { it.second.depth }
                .forEach { (snap, proj) ->
                    drawAthleticPlayer(
                        pos = proj.offset,
                        facing = snap.facing,
                        runPhase = snap.runPhase,
                        leanAngle = snap.leanAngle,
                        sprintLean = snap.sprintLean,
                        speedRatio = snap.speedRatio,
                        hipTwist = snap.hipTwist,
                        kit = if (snap.isHome) homeKit else awayKit,
                        isGk = snap.isGk,
                        isMessi = snap.isMessi,
                        isControlled = false,
                        isNextSwitch = false,
                        isMatchingUp = false,
                        isDribbling = snap.isDribbling,
                        isSideShuffling = snap.isSideShuffling,
                        isSliding = snap.slideTimer > 0f,
                        isRecovering = false,
                        isFeinting = false,
                        kickTimer = snap.kickTimer,
                        blockLungeTimer = 0f,
                        gkDiveTimer = snap.gkDiveTimer,
                        gkDiveDir = snap.gkDiveDir,
                        stamina = 1f,
                        shotCharge = 0f,
                        scale = proj.scale,
                        palette = palette,
                        showGuide = false,
                        joyX = 0f,
                        joyY = 0f,
                        graphicsQuality = graphicsQuality,
                        frameTick = frameTick
                    )
                }

            val bGround = project3D(replayFrame.ballX, replayFrame.ballY, 0f)
            val bAir = project3D(replayFrame.ballX, replayFrame.ballY, replayFrame.ballZ)
            drawSoccerBall(
                groundPos = bGround.offset,
                airPos = bAir.offset,
                ballZ = replayFrame.ballZ,
                rollAngle = frameTick * 0.35f,
                isStunning = replayFrame.isStunning,
                trail = emptyList(),
                scale = bAir.scale,
                palette = palette
            )
        } else {
            val sortedPlayers = engine.players
                .map { it to project3D(it.x, it.y, 0f) }
                .sortedByDescending { it.second.depth }

            val activeBallHolderId = engine.ball.ownerId
                ?: engine.players.firstOrNull { it.isDribbling }?.player?.id
            for ((pp, proj) in sortedPlayers) {
                val isControlled = pp.isHome && pp.player.id == engine.controlledPlayerId
                val isNextSwitch = pp.isHome && pp.player.id == engine.nextSwitchCandidateId
                val nameplateText = if (activeBallHolderId != null && pp.player.id == activeBallHolderId) {
                    pp.player.shortName
                } else {
                    null
                }
                drawAthleticPlayer(
                    pos = proj.offset,
                    facing = pp.facingAngle,
                    runPhase = pp.runPhase,
                    leanAngle = pp.leanAngle,
                    sprintLean = pp.sprintLean,
                    speedRatio = pp.speedRatio,
                    hipTwist = pp.hipTwist,
                    kit = if (pp.isHome) homeKit else awayKit,
                    isGk = pp.role == Position.GK,
                    isMessi = pp.player.isSpecialMessi,
                    isControlled = isControlled,
                    isNextSwitch = isNextSwitch,
                    isMatchingUp = pp.isMatchingUp,
                    isDribbling = pp.isDribbling,
                    isSideShuffling = pp.isSideShuffling,
                    isSliding = pp.slideTimer > 0f,
                    isRecovering = pp.slideTimer <= 0f && pp.slideRecoveryTimer > 0f,
                    isFeinting = pp.feintTimer > 0f,
                    kickTimer = pp.kickTimer,
                    blockLungeTimer = pp.blockLungeTimer,
                    gkDiveTimer = pp.gkDiveTimer,
                    gkDiveDir = pp.gkDiveDir,
                    stamina = pp.stamina,
                    shotCharge = if (isControlled) engine.shotCharge else 0f,
                    scale = proj.scale,
                    palette = palette,
                    showGuide = showDirectionalGuide && isControlled,
                    joyX = engine.joyX,
                    joyY = engine.joyY,
                    graphicsQuality = graphicsQuality,
                    frameTick = frameTick,
                    nameplateText = nameplateText
                )
            }

            val trailPoints = engine.ball.trail.map { worldToScreen(it.first, it.second, it.third) }
            val bGround = project3D(engine.ball.x, engine.ball.y, 0f)
            val bAir = project3D(engine.ball.x, engine.ball.y, engine.ball.z)
            drawSoccerBall(
                groundPos = bGround.offset,
                airPos = bAir.offset,
                ballZ = engine.ball.z,
                rollAngle = engine.ball.rollAngle,
                isStunning = engine.ball.isStunningShot,
                trail = trailPoints,
                scale = bAir.scale,
                palette = palette
            )
        }

        // 9. Messi Signature Goal Celebration Fireworks
        if (engine.phase == MatchPhase.GOAL_CELEBRATION && engine.ball.lastScorerIsMessi) {
            val burstCenter = Offset(w / 2f, h * 0.34f)
            val t = (frameTick % 60L) / 60f
            for (i in 0 until 22) {
                val ang = (i.toFloat() / 22f) * 2f * PI.toFloat() + t * 0.85f
                val rad = 42f + t * 200f
                val px = burstCenter.x + cos(ang) * rad
                val py = burstCenter.y + sin(ang) * rad * 0.72f
                drawCircle(
                    color = if (i % 2 == 0) EpicGoldLight.copy(alpha = 1f - t * 0.7f) else CelestialBlue.copy(alpha = 1f - t * 0.7f),
                    radius = 5.6f,
                    center = Offset(px, py)
                )
            }
        }

        // 10. Volumetric Floodlight Beams / Afternoon Sun Rays + Vignette
        drawAtmosphereOverlay(stadiumLighting, palette, graphicsQuality)
    }
}

/**
 * Clean Semi-Transparent PES Broadcast Pitch Radar Mini-Map.
 */
@Composable
fun MatchRadarMiniMap(
    engine: MatchEngine,
    frameTick: Long,
    homeColor: Color,
    awayColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(156.dp)
            .height(84.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(NavyDeepest.copy(alpha = 0.68f))
            .border(1.2.dp, NavyBorder.copy(alpha = 0.80f), RoundedCornerShape(8.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION")
            frameTick

            val pad = 6f
            val pw = size.width - pad * 2
            val ph = size.height - pad * 2

            drawRect(Color(0xFF0E4520).copy(alpha = 0.56f), Offset(pad, pad), Size(pw, ph))
            drawRect(Color.White.copy(alpha = 0.45f), Offset(pad, pad), Size(pw, ph), style = Stroke(1.2f))
            drawLine(Color.White.copy(alpha = 0.45f), Offset(pad + pw / 2f, pad), Offset(pad + pw / 2f, pad + ph), strokeWidth = 1.2f)
            drawCircle(Color.White.copy(alpha = 0.45f), ph * 0.18f, Offset(pad + pw / 2f, pad + ph / 2f), style = Stroke(1f))

            for (pp in engine.players) {
                val rx = pad + (pp.x / PITCH_LENGTH) * pw
                val ry = pad + (pp.y / PITCH_WIDTH) * ph
                val dotColor = when {
                    pp.player.isSpecialMessi -> EpicGoldLight
                    pp.isHome -> homeColor
                    else -> awayColor
                }
                val isControlled = pp.player.id == engine.controlledPlayerId
                drawCircle(dotColor, if (isControlled) 4.2f else 2.9f, Offset(rx, ry))
                if (isControlled) {
                    drawCircle(ElectricCyan, 5.8f, Offset(rx, ry), style = Stroke(1.3f))
                }
            }

            val bx = pad + (engine.ball.x / PITCH_LENGTH) * pw
            val by = pad + (engine.ball.y / PITCH_WIDTH) * ph
            drawCircle(VibrantYellow, 3.6f, Offset(bx, by))
        }
    }
}
