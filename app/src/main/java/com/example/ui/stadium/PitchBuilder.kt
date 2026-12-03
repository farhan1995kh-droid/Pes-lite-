package com.example.ui.stadium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.model.GraphicsQuality
import com.example.engine.GOAL_DEPTH
import com.example.engine.GOAL_HEIGHT
import com.example.engine.GOAL_Y_MAX
import com.example.engine.GOAL_Y_MIN
import com.example.engine.PITCH_LENGTH
import com.example.engine.PITCH_WIDTH
import com.example.ui.theme.VibrantYellow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Modular 3D Pitch Builder: mowed grass stripes, cross-mow sheen, crisp regulation white lines,
 * center circle, penalty/6-yard boxes, penalty D-arcs, corner arcs & flags, and 3D rippling goal meshes.
 */
object PitchBuilder {

    fun DrawScope.drawMowedTurf(
        palette: CampNouLightingPalette,
        graphicsQuality: GraphicsQuality,
        project: (Float, Float, Float) -> Offset
    ) {
        val stripeCount = CampNouConfig.GRASS_STRIPE_COUNT
        val stripeLen = PITCH_LENGTH / stripeCount
        for (i in 0 until stripeCount) {
            val sx0 = i * stripeLen
            val sx1 = (i + 1) * stripeLen
            val p1 = project(sx0, 0f, 0f)
            val p2 = project(sx1, 0f, 0f)
            val p3 = project(sx1, PITCH_WIDTH, 0f)
            val p4 = project(sx0, PITCH_WIDTH, 0f)
            val quad = Path().apply {
                moveTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
                lineTo(p4.x, p4.y)
                close()
            }
            drawPath(quad, color = if (i % 2 == 0) palette.grassDark else palette.grassLight)
        }

        // Subtle horizontal cross-mow turf sheen on High graphics quality
        if (graphicsQuality == GraphicsQuality.HIGH) {
            for (band in 0 until 6) {
                if (band % 2 == 1) continue
                val y0 = (band / 6f) * PITCH_WIDTH
                val y1 = ((band + 1) / 6f) * PITCH_WIDTH
                val q = Path().apply {
                    val a = project(0f, y0, 0f)
                    val b = project(PITCH_LENGTH, y0, 0f)
                    val c = project(PITCH_LENGTH, y1, 0f)
                    val d = project(0f, y1, 0f)
                    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
                }
                drawPath(q, Color.White.copy(alpha = 0.025f))
            }
        }
    }

    fun DrawScope.drawPitchMarkings(
        lineColor: Color,
        frameTick: Long,
        project: (Float, Float, Float) -> Offset
    ) {
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float = 2.6f) {
            drawLine(lineColor, project(x1, y1, 0f), project(x2, y2, 0f), strokeWidth = stroke)
        }

        // Outer Touchlines, Goal Lines & Halfway Line
        line(0f, 0f, PITCH_LENGTH, 0f, 2.4f)
        line(PITCH_LENGTH, 0f, PITCH_LENGTH, PITCH_WIDTH, 2.8f)
        line(PITCH_LENGTH, PITCH_WIDTH, 0f, PITCH_WIDTH, 3.0f)
        line(0f, PITCH_WIDTH, 0f, 0f, 2.8f)
        line(PITCH_LENGTH / 2f, 0f, PITCH_LENGTH / 2f, PITCH_WIDTH, 2.5f)

        // Center Circle & Spot
        val cx = PITCH_LENGTH / 2f
        val cy = PITCH_WIDTH / 2f
        val r = 9.15f
        val circlePath = Path()
        for (i in 0..36) {
            val a = (i.toFloat() / 36f) * 2f * PI.toFloat()
            val pt = project(cx + cos(a) * r, cy + sin(a) * r, 0f)
            if (i == 0) circlePath.moveTo(pt.x, pt.y) else circlePath.lineTo(pt.x, pt.y)
        }
        drawPath(circlePath, lineColor, style = Stroke(2.4f))
        drawCircle(lineColor, 3.8f, project(cx, cy, 0f))

        // Left Penalty Box, 6-Yard Box & Penalty D-Arc
        line(0f, 13.84f, 16.5f, 13.84f)
        line(16.5f, 13.84f, 16.5f, 54.16f)
        line(16.5f, 54.16f, 0f, 54.16f)
        line(0f, 24.84f, 5.5f, 24.84f)
        line(5.5f, 24.84f, 5.5f, 43.16f)
        line(5.5f, 43.16f, 0f, 43.16f)
        drawCircle(lineColor, 3.2f, project(11f, cy, 0f))
        drawArcPath(11f, cy, 9.15f, -0.92f, 0.92f, lineColor, project)

        // Right Penalty Box, 6-Yard Box & Penalty D-Arc
        line(PITCH_LENGTH, 13.84f, PITCH_LENGTH - 16.5f, 13.84f)
        line(PITCH_LENGTH - 16.5f, 13.84f, PITCH_LENGTH - 16.5f, 54.16f)
        line(PITCH_LENGTH - 16.5f, 54.16f, PITCH_LENGTH, 54.16f)
        line(PITCH_LENGTH, 24.84f, PITCH_LENGTH - 5.5f, 24.84f)
        line(PITCH_LENGTH - 5.5f, 24.84f, PITCH_LENGTH - 5.5f, 43.16f)
        line(PITCH_LENGTH - 5.5f, 43.16f, PITCH_LENGTH, 43.16f)
        drawCircle(lineColor, 3.2f, project(PITCH_LENGTH - 11f, cy, 0f))
        drawArcPath(PITCH_LENGTH - 11f, cy, 9.15f, PI.toFloat() - 0.92f, PI.toFloat() + 0.92f, lineColor, project)

        // Corner Quadrant Arcs
        val cornerR = 1.4f
        drawArcPath(0f, 0f, cornerR, 0f, (PI / 2).toFloat(), lineColor, project)
        drawArcPath(PITCH_LENGTH, 0f, cornerR, (PI / 2).toFloat(), PI.toFloat(), lineColor, project)
        drawArcPath(0f, PITCH_WIDTH, cornerR, -(PI / 2).toFloat(), 0f, lineColor, project)
        drawArcPath(PITCH_LENGTH, PITCH_WIDTH, cornerR, PI.toFloat(), (1.5 * PI).toFloat(), lineColor, project)

        // Animated 3D Corner Flags
        val flutter = sin(frameTick * 0.14f) * 0.35f
        listOf(0f to 0f, PITCH_LENGTH to 0f, 0f to PITCH_WIDTH, PITCH_LENGTH to PITCH_WIDTH).forEach { (fx, fy) ->
            val base = project(fx, fy, 0f)
            val top = project(fx, fy, 1.5f)
            val tip = project(fx + 0.65f, fy + flutter, 1.25f)
            drawLine(Color.White, base, top, strokeWidth = 2.0f)
            val flag = Path().apply {
                moveTo(top.x, top.y)
                lineTo(tip.x, tip.y)
                val lower = project(fx, fy, 1.0f)
                lineTo(lower.x, lower.y)
                close()
            }
            drawPath(flag, VibrantYellow)
        }
    }

    private fun DrawScope.drawArcPath(
        cx: Float,
        cy: Float,
        radius: Float,
        startRad: Float,
        endRad: Float,
        color: Color,
        project: (Float, Float, Float) -> Offset
    ) {
        val path = Path()
        val steps = 12
        for (i in 0..steps) {
            val a = startRad + (i.toFloat() / steps) * (endRad - startRad)
            val pt = project(cx + cos(a) * radius, cy + sin(a) * radius, 0f)
            if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(path, color, style = Stroke(2.2f))
    }

    fun DrawScope.drawGoalFrame(
        isRight: Boolean,
        ripple: Float,
        impactY: Float,
        project: (Float, Float, Float) -> Offset
    ) {
        val gx = if (isRight) PITCH_LENGTH else 0f
        val sign = if (isRight) 1f else -1f
        val segments = 6
        val stepY = (GOAL_Y_MAX - GOAL_Y_MIN) / segments

        val backHighPts = ArrayList<Offset>(segments + 1)
        val backBasePts = ArrayList<Offset>(segments + 1)
        for (i in 0..segments) {
            val wy = GOAL_Y_MIN + i * stepY
            val distFromImpact = abs(wy - impactY)
            val localBulge = if (ripple > 0f) {
                val spatial = exp(-(distFromImpact * distFromImpact) / 6.5f)
                val wave = (0.75f + 0.35f * sin(ripple * 22f - distFromImpact)) * (ripple / 1.65f)
                spatial * wave * 1.45f
            } else 0f
            val bx = gx + sign * (GOAL_DEPTH + localBulge)
            backHighPts.add(project(bx, wy, GOAL_HEIGHT * 0.92f))
            backBasePts.add(project(bx, wy, 0f))
        }

        val postTopBase = project(gx, GOAL_Y_MIN, 0f)
        val postBotBase = project(gx, GOAL_Y_MAX, 0f)
        val postTopHigh = project(gx, GOAL_Y_MIN, GOAL_HEIGHT)
        val postBotHigh = project(gx, GOAL_Y_MAX, GOAL_HEIGHT)

        // Back Net Polygon
        val backNetPoly = Path().apply {
            moveTo(backHighPts.first().x, backHighPts.first().y)
            for (i in 1..segments) lineTo(backHighPts[i].x, backHighPts[i].y)
            for (i in segments downTo 0) lineTo(backBasePts[i].x, backBasePts[i].y)
            close()
        }
        drawPath(backNetPoly, Color.White.copy(alpha = 0.25f))

        // Top Roof Net Polygon
        val topNetPoly = Path().apply {
            moveTo(postTopHigh.x, postTopHigh.y)
            for (i in 0..segments) lineTo(backHighPts[i].x, backHighPts[i].y)
            lineTo(postBotHigh.x, postBotHigh.y)
            close()
        }
        drawPath(topNetPoly, Color.White.copy(alpha = 0.18f))

        // Side Nets
        val topSideNet = Path().apply {
            moveTo(postTopBase.x, postTopBase.y)
            lineTo(postTopHigh.x, postTopHigh.y)
            lineTo(backHighPts.first().x, backHighPts.first().y)
            lineTo(backBasePts.first().x, backBasePts.first().y)
            close()
        }
        drawPath(topSideNet, Color.White.copy(alpha = 0.16f))

        val botSideNet = Path().apply {
            moveTo(postBotBase.x, postBotBase.y)
            lineTo(postBotHigh.x, postBotHigh.y)
            lineTo(backHighPts.last().x, backHighPts.last().y)
            lineTo(backBasePts.last().x, backBasePts.last().y)
            close()
        }
        drawPath(botSideNet, Color.White.copy(alpha = 0.16f))

        // Mesh Ribbing
        for (i in 0..segments) {
            drawLine(Color.White.copy(alpha = 0.44f), backHighPts[i], backBasePts[i], strokeWidth = 1.25f)
            val frontHigh = project(gx, GOAL_Y_MIN + i * stepY, GOAL_HEIGHT)
            drawLine(Color.White.copy(alpha = 0.36f), frontHigh, backHighPts[i], strokeWidth = 1.1f)
        }

        // Goalposts & Crossbar
        drawLine(Color.White, postTopBase, postTopHigh, strokeWidth = 4.5f, cap = StrokeCap.Round)
        drawLine(Color.White, postBotBase, postBotHigh, strokeWidth = 4.5f, cap = StrokeCap.Round)
        drawLine(Color.White, postTopHigh, postBotHigh, strokeWidth = 5.0f, cap = StrokeCap.Round)
    }
}
