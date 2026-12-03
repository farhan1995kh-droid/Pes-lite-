package com.example.ui.stadium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.model.GraphicsQuality
import com.example.data.model.KitSpec
import com.example.data.model.StadiumLighting
import com.example.engine.PITCH_LENGTH
import com.example.engine.PITCH_WIDTH
import com.example.ui.theme.ElectricCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Modular Spotify Camp Nou Curved Elliptical 3-Tier Bowl & Roof Builder:
 * Renders true curved elliptical stands matching CAMP_NOU_CONFIG (3 tiers, tierHeight=9.5,
 * tierStepOut=6.5), animated Blaugrana/Away/Neutral crowd mosaic, cantilevered oval roof canopy
 * with structural ribs, perimeter LED boards, dugouts, tunnel, and 4 stadium floodlights.
 */
object BowlAndRoofBuilder {

    fun DrawScope.drawCampNouBowlAndRoof(
        palette: CampNouLightingPalette,
        homeKit: KitSpec,
        awayKit: KitSpec,
        lighting: StadiumLighting,
        graphicsQuality: GraphicsQuality,
        isGoalCelebration: Boolean,
        frameTick: Long,
        project: (Float, Float, Float) -> Offset
    ) {
        val cx = PITCH_LENGTH * 0.5f
        val cy = PITCH_WIDTH * 0.5f
        val blaugranaBlue = CampNouConfig.BlaugranaBlue
        val blaugranaClaret = CampNouConfig.BlaugranaClaret
        val campNouGold = CampNouConfig.CampNouGold
        val neutralSeats = CampNouConfig.NeutralSeats

        fun ellipsePt(theta: Float, rx: Float, ry: Float, wz: Float): Offset {
            val wx = cx + cos(theta) * rx
            val wy = cy + sin(theta) * ry
            return project(wx, wy, wz)
        }

        // Draw curved visible back arc of the elliptical bowl (west end -> north main stand -> east end)
        // Angles from PI * 0.90 (west-south) through 1.5*PI (north main stand) to 2.10*PI (east-south)
        val arcStart = PI.toFloat() * 0.88f
        val arcEnd = PI.toFloat() * 2.12f
        val segs = 28

        val tierSeatColors = listOf(neutralSeats, Color(0xFF162238), Color(0xFF0E192E))
        val fasciaColors = listOf(blaugranaBlue, blaugranaClaret, campNouGold)

        var curRx = CampNouConfig.BASE_RADIUS_X
        var curRy = CampNouConfig.BASE_RADIUS_Y
        var curZ = 1.0f

        for (t in 0 until CampNouConfig.BOWL_TIERS) {
            val nextRx = curRx + CampNouConfig.TIER_STEP_OUT
            val nextRy = curRy + CampNouConfig.TIER_STEP_OUT * 0.82f
            val nextZ = curZ + CampNouConfig.TIER_HEIGHT

            // Curved seating tier shell
            val tierPath = Path()
            for (i in 0..segs) {
                val th = arcStart + (i.toFloat() / segs) * (arcEnd - arcStart)
                val p = ellipsePt(th, curRx, curRy, curZ)
                if (i == 0) tierPath.moveTo(p.x, p.y) else tierPath.lineTo(p.x, p.y)
            }
            for (i in segs downTo 0) {
                val th = arcStart + (i.toFloat() / segs) * (arcEnd - arcStart)
                val p = ellipsePt(th, nextRx, nextRy, nextZ)
                tierPath.lineTo(p.x, p.y)
            }
            tierPath.close()
            drawPath(tierPath, tierSeatColors[t % tierSeatColors.size])

            // Curved Blaugrana / Claret / Gold Fascia Ribbon along tier lip
            val fasciaPath = Path()
            for (i in 0..segs) {
                val th = arcStart + (i.toFloat() / segs) * (arcEnd - arcStart)
                val p = ellipsePt(th, curRx, curRy, (curZ - 1.2f).coerceAtLeast(0.4f))
                if (i == 0) fasciaPath.moveTo(p.x, p.y) else fasciaPath.lineTo(p.x, p.y)
            }
            for (i in segs downTo 0) {
                val th = arcStart + (i.toFloat() / segs) * (arcEnd - arcStart)
                val p = ellipsePt(th, curRx, curRy, curZ + 0.25f)
                fasciaPath.lineTo(p.x, p.y)
            }
            fasciaPath.close()
            drawPath(fasciaPath, fasciaColors[t % fasciaColors.size].copy(alpha = 0.90f))

            // Animated curved supporter crowd rows inside this tier
            val crowdCols = when (graphicsQuality) {
                GraphicsQuality.LOW -> 20
                GraphicsQuality.MEDIUM -> 34
                GraphicsQuality.HIGH -> 48
            }
            val crowdWavePhase = (frameTick % 140L) / 140f * 2f * PI.toFloat()
            val rowFracs = if (graphicsQuality == GraphicsQuality.LOW) listOf(0.5f) else listOf(0.32f, 0.72f)
            for ((rIdx, rf) in rowFracs.withIndex()) {
                val rRx = curRx + (nextRx - curRx) * rf
                val rRy = curRy + (nextRy - curRy) * rf
                val rZ = curZ + (nextZ - curZ) * rf
                val dotR = (3.4f - t * 0.45f).coerceAtLeast(2.0f)

                for (c in 0..crowdCols) {
                    val frac = c.toFloat() / crowdCols
                    val th = arcStart + frac * (arcEnd - arcStart)
                    val pt = ellipsePt(th, rRx, rRy, rZ)
                    val bounceAmp = if (isGoalCelebration) 4.4f else 0.85f
                    val bounce = sin(crowdWavePhase + c * 0.44f + t * 1.1f + rIdx) * bounceAmp
                    val fanColor = when {
                        frac > 0.76f && t >= 1 -> if (c % 2 == 0) awayKit.primaryColor else awayKit.secondaryColor
                        (c + t + rIdx) % 8 == 0 -> campNouGold
                        (c + t) % 3 == 0 -> blaugranaClaret
                        (c + t) % 3 == 1 -> blaugranaBlue
                        else -> homeKit.primaryColor
                    }
                    drawCircle(
                        color = fanColor.copy(alpha = if (lighting == StadiumLighting.NIGHT_FLOODLIGHTS) 0.80f else 0.88f),
                        radius = dotR,
                        center = Offset(pt.x, pt.y + bounce)
                    )
                }
            }

            curRx = nextRx + 0.6f
            curRy = nextRy + 0.5f
            curZ = nextZ + 0.8f
        }

        // Iconic Cantilevered Curved Camp Nou Oval Roof Canopy & Structural Ribs
        val roofInnerRx = CampNouConfig.BASE_RADIUS_X * 0.92f
        val roofInnerRy = CampNouConfig.BASE_RADIUS_Y * 0.90f
        val roofOuterRx = curRx * 1.16f
        val roofOuterRy = curRy * 1.14f
        val roofInnerZ = curZ + 3.2f
        val roofOuterZ = curZ + 0.8f

        val roofPath = Path()
        for (i in 0..segs) {
            val th = arcStart + (i.toFloat() / segs) * (arcEnd - arcStart)
            val p = ellipsePt(th, roofOuterRx, roofOuterRy, roofOuterZ)
            if (i == 0) roofPath.moveTo(p.x, p.y) else roofPath.lineTo(p.x, p.y)
        }
        for (i in segs downTo 0) {
            val th = arcStart + (i.toFloat() / segs) * (arcEnd - arcStart)
            val p = ellipsePt(th, roofInnerRx, roofInnerRy, roofInnerZ)
            roofPath.lineTo(p.x, p.y)
        }
        roofPath.close()
        drawPath(roofPath, palette.roofTint)

        val ribCount = 14
        for (i in 0..ribCount) {
            val th = arcStart + (i.toFloat() / ribCount) * (arcEnd - arcStart)
            drawLine(
                color = Color.White.copy(alpha = 0.16f),
                start = ellipsePt(th, roofOuterRx, roofOuterRy, roofOuterZ),
                end = ellipsePt(th, roofInnerRx, roofInnerRy, roofInnerZ),
                strokeWidth = 2.0f
            )
        }

        // 4 Floodlight Roof Banks along Cantilevered Lip
        val floodThetas = listOf(1.18f * PI.toFloat(), 1.40f * PI.toFloat(), 1.60f * PI.toFloat(), 1.82f * PI.toFloat())
        for (th in floodThetas) {
            val bankCenter = ellipsePt(th, roofInnerRx, roofInnerRy, roofInnerZ - 0.5f)
            if (palette.floodlightGlowAlpha > 0.05f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(CampNouConfig.FloodlightCore.copy(alpha = palette.floodlightGlowAlpha), Color.Transparent),
                        center = bankCenter,
                        radius = 60f
                    ),
                    radius = 60f,
                    center = bankCenter
                )
            }
            drawCircle(Color.White.copy(alpha = 0.88f), 5.6f, bankCenter)
        }

        // Animated Digital LED Perimeter Ad Boards
        fun drawQuad(p1: Offset, p2: Offset, p3: Offset, p4: Offset, color: Color) {
            val path = Path().apply {
                moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); lineTo(p4.x, p4.y); close()
            }
            drawPath(path, color)
        }

        val ledShift = ((frameTick / 24L) % 6L).toInt()
        val boardSegs = 12
        val boardW = (PITCH_LENGTH + 6f) / boardSegs
        for (s in 0 until boardSegs) {
            val bx0 = -3f + s * boardW
            val bx1 = bx0 + boardW
            val ledColor = when ((s + ledShift) % 4) {
                0 -> Color(0xFF0057B8)
                1 -> blaugranaClaret
                2 -> ElectricCyan
                else -> Color(0xFFFFD600)
            }
            drawQuad(
                project(bx0, -3.2f, 0f),
                project(bx1, -3.2f, 0f),
                project(bx1, -3.2f, 1.35f),
                project(bx0, -3.2f, 1.35f),
                ledColor.copy(alpha = 0.90f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.55f),
                start = project(bx0 + 0.5f, -3.1f, 0.72f),
                end = project(bx1 - 0.5f, -3.1f, 0.72f),
                strokeWidth = 1.6f
            )
        }
        drawQuad(
            project(-4.5f, 0f, 0f),
            project(-4.5f, PITCH_WIDTH, 0f),
            project(-4.5f, PITCH_WIDTH, 1.25f),
            project(-4.5f, 0f, 1.25f),
            blaugranaBlue.copy(alpha = 0.88f)
        )
        drawQuad(
            project(PITCH_LENGTH + 4.5f, 0f, 0f),
            project(PITCH_LENGTH + 4.5f, PITCH_WIDTH, 0f),
            project(PITCH_LENGTH + 4.5f, PITCH_WIDTH, 1.25f),
            project(PITCH_LENGTH + 4.5f, 0f, 1.25f),
            blaugranaClaret.copy(alpha = 0.88f)
        )
    }

    fun DrawScope.drawApronDugoutsAndTunnel(
        palette: CampNouLightingPalette,
        project: (Float, Float, Float) -> Offset
    ) {
        val apron = Path().apply {
            val a = project(-5.2f, -3.2f, 0f)
            val b = project(PITCH_LENGTH + 5.2f, -3.2f, 0f)
            val c = project(PITCH_LENGTH + 5.2f, PITCH_WIDTH + 6.5f, 0f)
            val d = project(-5.2f, PITCH_WIDTH + 6.5f, 0f)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
        }
        drawPath(apron, palette.trackApron)

        val tunnel = Path().apply {
            val a = project(PITCH_LENGTH / 2f - 2.6f, -3.2f, 0f)
            val b = project(PITCH_LENGTH / 2f + 2.6f, -3.2f, 0f)
            val c = project(PITCH_LENGTH / 2f + 2.6f, -3.2f, 2.5f)
            val d = project(PITCH_LENGTH / 2f - 2.6f, -3.2f, 2.5f)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
        }
        drawPath(tunnel, Color(0xFF040812))

        listOf(
            PITCH_LENGTH / 2f - 14f to PITCH_LENGTH / 2f - 5f,
            PITCH_LENGTH / 2f + 5f to PITCH_LENGTH / 2f + 14f
        ).forEach { (dx0, dx1) ->
            val dugout = Path().apply {
                val a = project(dx0, -2.5f, 0f)
                val b = project(dx1, -2.5f, 0f)
                val c = project(dx1, -2.9f, 1.55f)
                val d = project(dx0, -2.9f, 1.55f)
                moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
            }
            drawPath(dugout, Color(0xAA162A4D))
            drawLine(
                Color.White.copy(alpha = 0.45f),
                project(dx0, -2.9f, 1.55f),
                project(dx1, -2.9f, 1.55f),
                strokeWidth = 1.8f
            )
        }
    }

    fun DrawScope.drawAtmosphereOverlay(
        lighting: StadiumLighting,
        palette: CampNouLightingPalette,
        graphicsQuality: GraphicsQuality
    ) {
        if (graphicsQuality == GraphicsQuality.LOW) return
        val w = size.width
        val h = size.height
        if (lighting == StadiumLighting.NIGHT_FLOODLIGHTS) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(Color(0x2ECBE6FF), Color.Transparent),
                    center = Offset(w * 0.16f, h * 0.04f),
                    radius = w * 0.42f
                )
            )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(Color(0x2ECBE6FF), Color.Transparent),
                    center = Offset(w * 0.84f, h * 0.04f),
                    radius = w * 0.42f
                )
            )
        } else if (lighting == StadiumLighting.AFTERNOON) {
            drawRect(
                Brush.linearGradient(
                    colors = listOf(Color(0x28FFB55E), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.75f, h * 0.75f)
                )
            )
        }
        if (graphicsQuality == GraphicsQuality.HIGH) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(Color.Transparent, palette.vignetteColor),
                    center = Offset(w / 2f, h * 0.54f),
                    radius = maxOf(w, h) * 0.74f
                )
            )
        }
    }
}
