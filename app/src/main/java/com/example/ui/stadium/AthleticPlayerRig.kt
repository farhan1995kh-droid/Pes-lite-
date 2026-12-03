package com.example.ui.stadium

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.model.GraphicsQuality
import com.example.data.model.KitPattern
import com.example.data.model.KitSpec
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EpicGold
import com.example.ui.theme.EpicGoldLight
import com.example.ui.theme.StunningPurple
import com.example.ui.theme.VibrantYellow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Realistic Adult Pro Footballer Articulated Rig & 3D Ball Renderer.
 * Built with true ~7.4-head athletic proportions (tapered V-torso, shoulder breadth, articulated
 * thigh-knee-calf-boot legs, upper-arm/forearm swing, neck & stabilized head) driven by
 * velocity-coupled, ground-locked locomotion — eliminating cartoon proportions and ice-skating glides.
 */
object AthleticPlayerRig {

    private val SkinTone = Color(0xFFE4B48C)
    private val SkinShadow = Color(0xFFC8936C)
    private val HairTone = Color(0xFF1E1713)
    private val BootDark = Color(0xFF141824)
    private val BootAccent = Color(0xFF00E5FF)

    private val NameplatePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(254, 240, 138)
        textSize = 24f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    fun DrawScope.drawAthleticPlayer(
        pos: Offset,
        facing: Float,
        runPhase: Float,
        leanAngle: Float,
        sprintLean: Float,
        speedRatio: Float,
        hipTwist: Float,
        kit: KitSpec,
        isGk: Boolean,
        isMessi: Boolean,
        isControlled: Boolean,
        isNextSwitch: Boolean,
        isMatchingUp: Boolean,
        isDribbling: Boolean,
        isSideShuffling: Boolean,
        isSliding: Boolean,
        isRecovering: Boolean,
        isFeinting: Boolean,
        kickTimer: Float,
        blockLungeTimer: Float,
        gkDiveTimer: Float,
        gkDiveDir: Float,
        stamina: Float,
        shotCharge: Float,
        scale: Float,
        palette: CampNouLightingPalette,
        showGuide: Boolean,
        joyX: Float,
        joyY: Float,
        graphicsQuality: GraphicsQuality,
        frameTick: Long,
        nameplateText: String? = null
    ) {
        // Slightly larger, crisp adult pro footballer scale (~1.2x readability on mobile)
        val hUnit = (scale * 2.14f).coerceIn(28f, 62f)
        val ringR = hUnit * 0.34f
        val spd = speedRatio.coerceIn(0f, 1.20f)
        val faceCos = cos(facing)
        val faceSign = if (faceCos >= 0f) 1f else -1f

        // 1. Subtle Messi Golden Aura & Ground Selection Indicators
        if (isMessi) {
            val pulse = 0.88f + 0.12f * sin(frameTick * 0.13f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(EpicGold.copy(alpha = 0.42f), CelestialBlue.copy(alpha = 0.18f), Color.Transparent),
                    center = pos,
                    radius = ringR * 2.1f * pulse
                ),
                radius = ringR * 2.1f * pulse,
                center = pos
            )
        }

        if (isNextSwitch && !isControlled) {
            drawOval(
                color = ElectricCyan.copy(alpha = 0.44f),
                topLeft = Offset(pos.x - ringR * 1.25f, pos.y - ringR * 0.52f),
                size = Size(ringR * 2.50f, ringR * 1.04f),
                style = Stroke(width = 1.6f)
            )
        }

        if (isControlled) {
            val ringColor = when {
                isMatchingUp -> VibrantYellow
                isMessi -> EpicGoldLight
                else -> ElectricCyan
            }
            drawOval(
                color = ringColor,
                topLeft = Offset(pos.x - ringR * 1.32f, pos.y - ringR * 0.56f),
                size = Size(ringR * 2.64f, ringR * 1.12f),
                style = Stroke(width = 2.2f)
            )
            // Curved Stamina Arc hugging the perspective ring
            drawArc(
                color = if (stamina > 0.35f) VibrantYellow else Color(0xFFFF3B5C),
                startAngle = 150f,
                sweepAngle = 240f * stamina.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(pos.x - ringR * 1.60f, pos.y - ringR * 0.70f),
                size = Size(ringR * 3.20f, ringR * 1.40f),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round)
            )
            if (shotCharge > 0.05f) {
                val chargeColor = if (shotCharge >= 0.72f) StunningPurple else VibrantYellow
                drawArc(
                    color = chargeColor,
                    startAngle = 90f - 110f * shotCharge,
                    sweepAngle = 220f * shotCharge,
                    useCenter = false,
                    topLeft = Offset(pos.x - ringR * 1.88f, pos.y - ringR * 0.84f),
                    size = Size(ringR * 3.76f, ringR * 1.68f),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            }
            if (showGuide && (abs(joyX) > 0.12f || abs(joyY) > 0.12f)) {
                val gAngle = atan2(joyY, joyX)
                val tip = Offset(pos.x + cos(gAngle) * ringR * 2.35f, pos.y + sin(gAngle) * ringR * 1.30f)
                drawLine(ElectricCyan.copy(alpha = 0.82f), pos, tip, strokeWidth = 2.6f, cap = StrokeCap.Round)
                drawCircle(VibrantYellow, 3.2f, tip)
            }
        }

        if (isFeinting) {
            drawOval(
                color = if (isMessi) EpicGoldLight.copy(alpha = 0.65f) else ElectricCyan.copy(alpha = 0.55f),
                topLeft = Offset(pos.x - ringR * 1.70f, pos.y - ringR * 0.75f),
                size = Size(ringR * 3.40f, ringR * 1.50f),
                style = Stroke(2.6f)
            )
        }

        if (isMatchingUp) {
            val deg = (facing * 180f / PI.toFloat()) - 38f
            drawArc(
                color = VibrantYellow.copy(alpha = 0.82f),
                startAngle = deg,
                sweepAngle = 76f,
                useCenter = false,
                topLeft = Offset(pos.x - ringR * 1.65f, pos.y - ringR * 0.76f),
                size = Size(ringR * 3.30f, ringR * 1.52f),
                style = Stroke(width = 2.6f, cap = StrokeCap.Round)
            )
        }

        // 2. Soft Directional Ground Shadow locked at Turf Level (z = 0)
        if (graphicsQuality != GraphicsQuality.LOW) {
            val shadowW = when {
                isSliding || gkDiveTimer > 0f -> hUnit * 0.96f
                else -> hUnit * (0.46f + spd * 0.14f)
            }
            val shadowH = hUnit * 0.19f
            drawOval(
                color = palette.shadowColor,
                topLeft = Offset(
                    pos.x - shadowW * 0.5f + hUnit * 0.14f * palette.shadowDirX,
                    pos.y - shadowH * 0.5f + hUnit * 0.08f * palette.shadowDirY
                ),
                size = Size(shadowW, shadowH)
            )
        }

        // 3. Kit Colors
        val jerseyPrimary = if (isGk) Color(0xFF00D26A) else kit.primaryColor
        val jerseySecondary = if (isGk) Color(0xFF004524) else kit.secondaryColor
        val shortsCol = if (isGk) Color(0xFF141B26) else kit.shortsColor
        val socksCol = if (isGk) Color(0xFF00A854) else kit.socksColor

        // 4. Branch Specialized Footballer Mechanics vs Velocity-Coupled Grounded Locomotion
        when {
            gkDiveTimer > 0f -> drawGoalkeeperDivePose(
                pos = pos,
                h = hUnit,
                diveDir = if (gkDiveDir == 0f) faceSign else gkDiveDir,
                diveFrac = (gkDiveTimer / 0.46f).coerceIn(0f, 1f),
                jerseyPrimary = jerseyPrimary,
                shortsCol = shortsCol,
                socksCol = socksCol
            )
            isSliding -> drawGroundedSlideTacklePose(
                pos = pos,
                h = hUnit,
                dirSign = faceSign,
                jerseyPrimary = jerseyPrimary,
                jerseySecondary = jerseySecondary,
                kit = kit,
                shortsCol = shortsCol,
                socksCol = socksCol,
                frameTick = frameTick
            )
            else -> drawAthleticUprightRig(
                pos = pos,
                h = hUnit,
                faceSign = faceSign,
                faceCos = faceCos,
                runPhase = runPhase,
                leanAngle = leanAngle,
                sprintLean = sprintLean,
                spd = spd,
                hipTwist = hipTwist,
                kit = kit,
                jerseyPrimary = jerseyPrimary,
                jerseySecondary = jerseySecondary,
                shortsCol = shortsCol,
                socksCol = socksCol,
                isGk = isGk,
                isMessi = isMessi,
                isDribbling = isDribbling,
                isMatchingUp = isMatchingUp,
                isSideShuffling = isSideShuffling,
                isRecovering = isRecovering,
                kickTimer = kickTimer,
                blockLungeTimer = blockLungeTimer
            )
        }

        // 5. Crisp Overhead Active Player Cursor Triangle + Ball Holder Nameplate Pill
        if (isControlled) {
            val triY = pos.y - hUnit * 1.18f
            val tw = hUnit * 0.13f
            val tri = Path().apply {
                moveTo(pos.x, triY + tw * 1.25f)
                lineTo(pos.x - tw, triY)
                lineTo(pos.x + tw, triY)
                close()
            }
            drawPath(tri, color = if (isMessi) EpicGoldLight else ElectricCyan)
        }

        if (!nameplateText.isNullOrBlank()) {
            NameplatePaint.textSize = (hUnit * 0.34f).coerceIn(18f, 26f)
            val textW = NameplatePaint.measureText(nameplateText)
            val padH = 12f
            val pillW = textW + padH * 2f
            val pillH = NameplatePaint.textSize + 10f
            val pillBottomY = pos.y - hUnit * (if (isControlled) 1.26f else 1.14f)
            val pillTopLeft = Offset(pos.x - pillW * 0.5f, pillBottomY - pillH)
            drawRoundRect(
                color = Color(0xDC0A1222),
                topLeft = pillTopLeft,
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = Color(0xD9FACC15),
                topLeft = pillTopLeft,
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 1.6f)
            )
            drawContext.canvas.nativeCanvas.drawText(
                nameplateText,
                pos.x,
                pillBottomY - 6f,
                NameplatePaint
            )
        }
    }

    /**
     * Adult pro footballer upright rig with 2-segment legs (thigh/knee/calf/boot),
     * contact-foot turf locking, tapered athletic V-torso, shoulder/hip twist,
     * opposite arm-leg swing, and stabilized neck/head.
     */
    private fun DrawScope.drawAthleticUprightRig(
        pos: Offset,
        h: Float,
        faceSign: Float,
        faceCos: Float,
        runPhase: Float,
        leanAngle: Float,
        sprintLean: Float,
        spd: Float,
        hipTwist: Float,
        kit: KitSpec,
        jerseyPrimary: Color,
        jerseySecondary: Color,
        shortsCol: Color,
        socksCol: Color,
        isGk: Boolean,
        isMessi: Boolean,
        isDribbling: Boolean,
        isMatchingUp: Boolean,
        isSideShuffling: Boolean,
        isRecovering: Boolean,
        kickTimer: Float,
        blockLungeTimer: Float
    ) {
        val kicking = kickTimer > 0f
        val kickProgress = if (kicking) (1f - (kickTimer / 0.34f)).coerceIn(0f, 1f) else 0f

        // Realistic Center-of-Gravity height (NO pogo-stick cartoon bouncing!)
        val stanceCrouch = when {
            isGk -> h * 0.085f
            isMatchingUp || isSideShuffling -> h * 0.075f
            isDribbling -> h * 0.048f
            blockLungeTimer > 0f || isRecovering -> h * 0.065f
            else -> h * 0.025f * spd
        }
        // Subtle grounded pelvic oscillation: dips slightly at weight-acceptance, rises minimally at push-off
        val gaitPelvisBob = -abs(cos(runPhase)) * h * 0.022f * spd
        val hipSwayX = sin(runPhase) * h * 0.018f * spd

        val pelvisX = pos.x + hipSwayX + (if (blockLungeTimer > 0f) faceSign * h * 0.06f else 0f)
        val pelvisY = pos.y - h * 0.47f + stanceCrouch + gaitPelvisBob

        // Athletic Forward Torso Lean (strictly coupled to speed/dribble/kick follow-through)
        val forwardLeanX = when {
            kicking -> faceSign * h * (0.04f + sin(kickProgress * PI.toFloat()) * 0.08f)
            isGk || isMatchingUp -> faceSign * h * 0.055f
            isDribbling -> faceSign * h * (0.065f + sprintLean * 0.075f)
            else -> faceSign * h * (0.03f + sprintLean * 0.135f)
        }
        val lateralBankX = leanAngle * h * 0.075f
        val shoulderCenterX = pelvisX + forwardLeanX + lateralBankX
        val shoulderCenterY = pelvisY - h * 0.30f + abs(forwardLeanX) * 0.18f

        // Anatomical width foreshortening (profile vs front-facing + hip rotation on kicks)
        val profileFactor = (0.58f + (1f - abs(faceCos)) * 0.42f).coerceIn(0.58f, 1f)
        val twistFactor = (1f - abs(hipTwist) * 0.25f).coerceIn(0.72f, 1f)
        val shoulderHalfW = h * 0.135f * profileFactor * twistFactor
        val hipHalfW = h * 0.088f * profileFactor

        val leftHip = Offset(pelvisX - hipHalfW, pelvisY)
        val rightHip = Offset(pelvisX + hipHalfW, pelvisY)
        val leftShoulder = Offset(shoulderCenterX - shoulderHalfW, shoulderCenterY)
        val rightShoulder = Offset(shoulderCenterX + shoulderHalfW, shoulderCenterY)

        // Compute Ground-Locked Left & Right Foot Targets + Knee Articulation
        val strideAmp = when {
            isSideShuffling || isMatchingUp -> h * 0.13f * (0.4f + spd * 0.6f)
            isDribbling -> h * 0.17f * spd
            else -> h * (0.24f * spd + 0.02f)
        }

        val (backFoot, backKnee, frontFoot, frontKnee) = if (kicking) {
            computeKickingLegKinematics(
                pelvisX = pelvisX,
                pelvisY = pelvisY,
                groundY = pos.y,
                h = h,
                faceSign = faceSign,
                hipHalfW = hipHalfW,
                progress = kickProgress
            )
        } else {
            computeLocomotionLegKinematics(
                leftHip = leftHip,
                rightHip = rightHip,
                groundY = pos.y,
                h = h,
                faceSign = faceSign,
                runPhase = runPhase,
                spd = spd,
                strideAmp = strideAmp,
                stanceSpread = if (isGk || isMatchingUp || isSideShuffling) h * 0.11f else h * 0.055f
            )
        }

        // 1) Draw Back Arm (opposite phase to front leg for natural counterbalance)
        val armSwingAmp = if (isGk) h * 0.05f else h * (0.04f + spd * 0.18f)
        val kickArmCounter = if (kicking) -faceSign * sin(kickProgress * PI.toFloat()) * h * 0.16f else 0f
        drawArticulatedArm(
            shoulder = leftShoulder,
            h = h,
            swingX = -cos(runPhase) * armSwingAmp * faceSign + kickArmCounter * 0.6f,
            bendUp = (if (isGk || isMatchingUp) 0.55f else 0.25f + spd * 0.45f),
            faceSign = faceSign,
            sleeveColor = jerseyPrimary,
            isGk = isGk,
            isBackLimb = true
        )

        // 2) Draw Back Leg (Thigh -> Knee -> Calf/Sock -> Boot)
        drawArticulatedLeg(
            hip = leftHip,
            knee = backKnee,
            foot = backFoot,
            h = h,
            faceSign = faceSign,
            shortsCol = shortsCol,
            socksCol = socksCol,
            isBackLimb = true
        )

        // 3) Draw Front Leg (Thigh -> Knee -> Calf/Sock -> Boot)
        drawArticulatedLeg(
            hip = rightHip,
            knee = frontKnee,
            foot = frontFoot,
            h = h,
            faceSign = faceSign,
            shortsCol = shortsCol,
            socksCol = socksCol,
            isBackLimb = false
        )

        // 4) Athletic Shorts Pelvis Block
        val shortsPath = Path().apply {
            moveTo(pelvisX - hipHalfW * 1.18f, pelvisY - h * 0.03f)
            lineTo(pelvisX + hipHalfW * 1.18f, pelvisY - h * 0.03f)
            lineTo(pelvisX + hipHalfW * 1.28f, pelvisY + h * 0.11f)
            lineTo(pelvisX - hipHalfW * 1.28f, pelvisY + h * 0.11f)
            close()
        }
        drawPath(shortsPath, shortsCol)

        // 5) Tapered Pro Footballer V-Torso Jersey + Authentic Kit Pattern
        val torsoPath = Path().apply {
            moveTo(leftShoulder.x - h * 0.015f, leftShoulder.y)
            lineTo(rightShoulder.x + h * 0.015f, rightShoulder.y)
            lineTo(pelvisX + hipHalfW * 1.08f, pelvisY + h * 0.01f)
            lineTo(pelvisX - hipHalfW * 1.08f, pelvisY + h * 0.01f)
            close()
        }
        drawPath(torsoPath, jerseyPrimary)
        drawJerseyPatternOverlay(
            leftShoulder = leftShoulder,
            rightShoulder = rightShoulder,
            pelvisX = pelvisX,
            pelvisY = pelvisY,
            hipHalfW = hipHalfW,
            h = h,
            kit = kit,
            jerseySecondary = jerseySecondary
        )
        // Collar trim
        drawLine(
            color = kit.accentColor,
            start = Offset(shoulderCenterX - shoulderHalfW * 0.44f, shoulderCenterY + h * 0.01f),
            end = Offset(shoulderCenterX + shoulderHalfW * 0.44f, shoulderCenterY + h * 0.01f),
            strokeWidth = (h * 0.032f).coerceAtLeast(1.4f),
            cap = StrokeCap.Round
        )

        // 6) Subtle Neck & Stabilized Pro-Scale Head (counter-stabilizes against torso lean!)
        val neckBase = Offset(shoulderCenterX, shoulderCenterY - h * 0.01f)
        val headCenter = Offset(
            shoulderCenterX - lateralBankX * 0.28f + faceSign * h * 0.015f,
            shoulderCenterY - h * 0.105f
        )
        drawLine(SkinShadow, neckBase, headCenter, strokeWidth = (h * 0.068f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
        val headR = h * 0.072f // True adult ~7.4 head-heights scale (NOT cartoon chibi!)
        drawCircle(SkinTone, headR, headCenter)
        drawArc(
            color = HairTone,
            startAngle = 192f,
            sweepAngle = 156f,
            useCenter = true,
            topLeft = Offset(headCenter.x - headR * 1.03f, headCenter.y - headR * 1.08f),
            size = Size(headR * 2.06f, headR * 1.80f)
        )
        if (isMessi) {
            drawCircle(EpicGoldLight, headR * 0.34f, Offset(headCenter.x, headCenter.y - headR * 1.48f))
        }

        // 7) Draw Front Arm (opposite to back leg, natural elbow bend & balance)
        drawArticulatedArm(
            shoulder = rightShoulder,
            h = h,
            swingX = cos(runPhase) * armSwingAmp * faceSign - kickArmCounter,
            bendUp = (if (isGk || isMatchingUp) 0.58f else 0.28f + spd * 0.48f),
            faceSign = faceSign,
            sleeveColor = jerseyPrimary,
            isGk = isGk,
            isBackLimb = false
        )
    }

    private data class LegPairKinematics(
        val backFoot: Offset,
        val backKnee: Offset,
        val frontFoot: Offset,
        val frontKnee: Offset
    )

    /**
     * Contact-foot locked locomotion: when a leg is in its stance half-cycle (sin <= 0),
     * its boot stays planted right on the grass line (`groundY`) sweeping smoothly beneath the body;
     * during swing (sin > 0), the knee drives forward with realistic calf tuck.
     */
    private fun computeLocomotionLegKinematics(
        leftHip: Offset,
        rightHip: Offset,
        groundY: Float,
        h: Float,
        faceSign: Float,
        runPhase: Float,
        spd: Float,
        strideAmp: Float,
        stanceSpread: Float
    ): LegPairKinematics {
        fun solveLeg(hip: Offset, phase: Float, sideSign: Float): Pair<Offset, Offset> {
            val swingCos = cos(phase)
            val swingSin = sin(phase)
            // Foot stays grounded during stance (swingSin <= 0); lifts cleanly during swing phase
            val lift = if (swingSin > 0f) swingSin * h * 0.088f * spd else 0f
            val footX = hip.x + sideSign * stanceSpread * (1f - spd * 0.45f) + swingCos * strideAmp * faceSign
            val footY = groundY - lift

            // Natural forward knee drive & slight athletic flexion even during stance
            val kneeForwardBias = faceSign * h * (0.045f + spd * 0.065f + (if (swingSin > 0f) swingSin * 0.075f * spd else 0f))
            val kneeX = (hip.x + footX) * 0.5f + kneeForwardBias
            val kneeY = (hip.y + footY) * 0.5f - lift * 0.35f
            return Offset(footX, footY) to Offset(kneeX, kneeY)
        }

        val (bFoot, bKnee) = solveLeg(leftHip, runPhase + PI.toFloat(), -1f)
        val (fFoot, fKnee) = solveLeg(rightHip, runPhase, 1f)
        return LegPairKinematics(bFoot, bKnee, fFoot, fKnee)
    }

    /**
     * Football-specific Passing & Shooting mechanics:
     * Plant foot anchors firmly on the turf while the kicking leg pulls into backswing,
     * whips through contact, and extends smoothly into natural follow-through recovery.
     */
    private fun computeKickingLegKinematics(
        pelvisX: Float,
        pelvisY: Float,
        groundY: Float,
        h: Float,
        faceSign: Float,
        hipHalfW: Float,
        progress: Float
    ): LegPairKinematics {
        // Plant leg firmly anchored on turf beside/ahead of ball
        val plantFoot = Offset(pelvisX + faceSign * h * 0.06f - hipHalfW * 0.6f, groundY)
        val plantKnee = Offset((pelvisX + plantFoot.x) * 0.5f + faceSign * h * 0.05f, (pelvisY + groundY) * 0.5f)

        // Kicking leg arc: 0..0.28 backswing -> 0.28..0.62 explosive strike -> 0.62..1.0 follow-through
        val swingAngle = when {
            progress < 0.28f -> -(progress / 0.28f) * 0.85f
            progress < 0.62f -> -0.85f + ((progress - 0.28f) / 0.34f) * 1.95f
            else -> 1.10f * (1f - (progress - 0.62f) / 0.38f)
        }
        val legLen = h * 0.45f
        val kickFootX = pelvisX + faceSign * sin(swingAngle) * legLen
        val kickFootY = (pelvisY + cos(swingAngle) * legLen).coerceAtMost(groundY)
        val kneeBend = if (progress < 0.35f) -faceSign * h * 0.05f else faceSign * h * 0.06f
        val kickKnee = Offset((pelvisX + kickFootX) * 0.5f + kneeBend, (pelvisY + kickFootY) * 0.5f)

        return LegPairKinematics(plantFoot, plantKnee, Offset(kickFootX, kickFootY), kickKnee)
    }

    private fun DrawScope.drawArticulatedLeg(
        hip: Offset,
        knee: Offset,
        foot: Offset,
        h: Float,
        faceSign: Float,
        shortsCol: Color,
        socksCol: Color,
        isBackLimb: Boolean
    ) {
        val alpha = if (isBackLimb) 0.86f else 1f
        val thighStroke = (h * 0.095f).coerceAtLeast(2.4f)
        val calfStroke = (h * 0.072f).coerceAtLeast(2.0f)

        // Upper shorts hem / quad
        val midThigh = Offset((hip.x + knee.x) * 0.52f, (hip.y + knee.y) * 0.52f)
        drawLine(shortsCol.copy(alpha = alpha), hip, midThigh, strokeWidth = thighStroke * 1.08f, cap = StrokeCap.Round)
        drawLine(SkinTone.copy(alpha = alpha), midThigh, knee, strokeWidth = thighStroke * 0.88f, cap = StrokeCap.Round)

        // Calf & Pro Football Sock
        drawLine(socksCol.copy(alpha = alpha), knee, foot, strokeWidth = calfStroke, cap = StrokeCap.Round)

        // Sculpted Football Boot oriented along facing direction
        val bootTip = Offset(foot.x + faceSign * h * 0.078f, foot.y + h * 0.008f)
        drawLine(BootDark, foot, bootTip, strokeWidth = (h * 0.062f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
        drawCircle(BootAccent.copy(alpha = 0.72f), (h * 0.018f).coerceAtLeast(0.9f), Offset(foot.x + faceSign * h * 0.04f, foot.y))
    }

    private fun DrawScope.drawArticulatedArm(
        shoulder: Offset,
        h: Float,
        swingX: Float,
        bendUp: Float,
        faceSign: Float,
        sleeveColor: Color,
        isGk: Boolean,
        isBackLimb: Boolean
    ) {
        val alpha = if (isBackLimb) 0.84f else 1f
        val upperLen = h * 0.155f
        val elbow = Offset(
            shoulder.x + swingX * 0.58f,
            shoulder.y + upperLen * (1f - bendUp * 0.22f)
        )
        val hand = Offset(
            elbow.x + swingX * 0.65f + faceSign * h * (0.055f + bendUp * 0.05f),
            elbow.y + h * (0.11f - bendUp * 0.11f)
        )

        val armW = (h * 0.064f).coerceAtLeast(1.8f)
        drawLine(sleeveColor.copy(alpha = alpha), shoulder, elbow, strokeWidth = armW, cap = StrokeCap.Round)
        drawLine(SkinTone.copy(alpha = alpha), elbow, hand, strokeWidth = armW * 0.82f, cap = StrokeCap.Round)
        if (isGk) {
            drawCircle(VibrantYellow, (h * 0.044f).coerceAtLeast(2.0f), hand)
        }
    }

    private fun DrawScope.drawJerseyPatternOverlay(
        leftShoulder: Offset,
        rightShoulder: Offset,
        pelvisX: Float,
        pelvisY: Float,
        hipHalfW: Float,
        h: Float,
        kit: KitSpec,
        jerseySecondary: Color
    ) {
        val topL = leftShoulder.x
        val topR = rightShoulder.x
        val topY = leftShoulder.y
        val botY = pelvisY
        val wTop = (topR - topL).coerceAtLeast(2f)

        when (kit.pattern) {
            KitPattern.VERTICAL_STRIPES -> {
                for (frac in listOf(0.26f, 0.50f, 0.74f)) {
                    val sx = topL + wTop * frac
                    val bx = (pelvisX - hipHalfW) + (hipHalfW * 2f) * frac
                    drawLine(jerseySecondary, Offset(sx, topY), Offset(bx, botY), strokeWidth = (wTop * 0.16f).coerceAtLeast(1.3f))
                }
            }
            KitPattern.CENTER_SASH -> {
                drawLine(jerseySecondary, Offset(topL + wTop * 0.18f, topY), Offset(pelvisX + hipHalfW * 0.65f, botY), strokeWidth = (wTop * 0.24f).coerceAtLeast(1.6f))
            }
            KitPattern.HALF_AND_HALF -> {
                val midTop = (topL + topR) * 0.5f
                val half = Path().apply {
                    moveTo(midTop, topY)
                    lineTo(topR, topY)
                    lineTo(pelvisX + hipHalfW, botY)
                    lineTo(pelvisX, botY)
                    close()
                }
                drawPath(half, jerseySecondary)
            }
            KitPattern.HORIZONTAL_HOOPS -> {
                val midY = (topY + botY) * 0.52f
                drawLine(jerseySecondary, Offset(topL + wTop * 0.08f, midY), Offset(topR - wTop * 0.08f, midY), strokeWidth = (h * 0.075f).coerceAtLeast(1.8f))
            }
            KitPattern.SHOULDER_STRIPE, KitPattern.CHEVRON -> {
                drawLine(jerseySecondary, leftShoulder, rightShoulder, strokeWidth = (h * 0.07f).coerceAtLeast(1.6f))
            }
            KitPattern.SOLID -> Unit
        }
    }

    /**
     * Grounded Sliding Tackle Mechanics: extended leading leg lunging along turf,
     * tucked trailing leg beneath hip, reclined torso, and trailing bracing arm.
     */
    private fun DrawScope.drawGroundedSlideTacklePose(
        pos: Offset,
        h: Float,
        dirSign: Float,
        jerseyPrimary: Color,
        jerseySecondary: Color,
        kit: KitSpec,
        shortsCol: Color,
        socksCol: Color,
        frameTick: Long
    ) {
        // Grass turf spray particles kicked up behind the sliding boots & hip
        val sprayBase = Color(0xFF4CAF50)
        val sprayLight = Color(0xFF81C784)
        for (i in 0 until 8) {
            val phase = ((frameTick * 0.14f + i * 0.19f) % 1f)
            val px = pos.x - dirSign * h * (0.12f + phase * 0.58f) + sin(i * 2.1f) * h * 0.08f
            val py = pos.y - (phase * h * 0.24f - phase * phase * h * 0.22f)
            val pr = (h * 0.036f * (1f - phase * 0.65f)).coerceAtLeast(1.2f)
            drawCircle(
                color = (if (i % 2 == 0) sprayBase else sprayLight).copy(alpha = (1f - phase) * 0.85f),
                radius = pr,
                center = Offset(px, py)
            )
        }

        val hip = Offset(pos.x - dirSign * h * 0.08f, pos.y - h * 0.10f)
        val shoulder = Offset(hip.x - dirSign * h * 0.25f, hip.y - h * 0.18f)
        val head = Offset(shoulder.x - dirSign * h * 0.06f, shoulder.y - h * 0.08f)

        // Extended Leading Tackle Leg straight along turf
        val leadKnee = Offset(hip.x + dirSign * h * 0.22f, pos.y - h * 0.06f)
        val leadFoot = Offset(hip.x + dirSign * h * 0.44f, pos.y - h * 0.02f)
        drawArticulatedLeg(hip, leadKnee, leadFoot, h, dirSign, shortsCol, socksCol, isBackLimb = false)

        // Tucked Trailing Leg folded neatly under pelvis
        val trailKnee = Offset(hip.x + dirSign * h * 0.05f, pos.y - h * 0.01f)
        val trailFoot = Offset(hip.x - dirSign * h * 0.16f, pos.y)
        drawArticulatedLeg(hip, trailKnee, trailFoot, h, dirSign, shortsCol, socksCol, isBackLimb = true)

        // Reclined Athletic Torso
        drawLine(jerseyPrimary, hip, shoulder, strokeWidth = (h * 0.20f).coerceAtLeast(4f), cap = StrokeCap.Round)
        if (kit.pattern != KitPattern.SOLID) {
            drawLine(jerseySecondary, hip, shoulder, strokeWidth = (h * 0.07f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        }
        // Bracing Arm touching grass
        drawLine(SkinTone, shoulder, Offset(shoulder.x - dirSign * h * 0.10f, pos.y), strokeWidth = (h * 0.055f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
        // Head
        val headR = h * 0.070f
        drawCircle(SkinTone, headR, head)
        drawArc(HairTone, 190f, 160f, true, Offset(head.x - headR, head.y - headR), Size(headR * 2f, headR * 1.7f))
    }

    /**
     * Goalkeeper Full-Extension Airborne Dive with outstretched gloved hands & parry follow-through.
     */
    private fun DrawScope.drawGoalkeeperDivePose(
        pos: Offset,
        h: Float,
        diveDir: Float,
        diveFrac: Float,
        jerseyPrimary: Color,
        shortsCol: Color,
        socksCol: Color
    ) {
        val airLift = sin(diveFrac * PI.toFloat()) * h * 0.18f
        val hip = Offset(pos.x, pos.y - h * 0.20f - airLift)
        val shoulder = Offset(hip.x + diveDir * h * 0.27f, hip.y - h * 0.09f)
        val head = Offset(shoulder.x + diveDir * h * 0.08f, shoulder.y - h * 0.05f)

        // Trailing Legs stretched dynamically behind dive
        val foot1 = Offset(hip.x - diveDir * h * 0.40f, hip.y + h * 0.07f)
        val knee1 = Offset((hip.x + foot1.x) * 0.5f, hip.y + h * 0.01f)
        val foot2 = Offset(hip.x - diveDir * h * 0.30f, hip.y + h * 0.14f)
        val knee2 = Offset((hip.x + foot2.x) * 0.5f, hip.y + h * 0.09f)
        drawArticulatedLeg(hip, knee2, foot2, h, diveDir, shortsCol, socksCol, isBackLimb = true)
        drawArticulatedLeg(hip, knee1, foot1, h, diveDir, shortsCol, socksCol, isBackLimb = false)

        // Stretched Keeper Torso
        drawLine(jerseyPrimary, hip, shoulder, strokeWidth = (h * 0.19f).coerceAtLeast(4f), cap = StrokeCap.Round)

        // Full-Reach Outstretched Arms & Parrying Gloves
        val gloveTop = Offset(shoulder.x + diveDir * h * 0.33f, shoulder.y - h * 0.12f)
        val gloveBot = Offset(shoulder.x + diveDir * h * 0.30f, shoulder.y - h * 0.02f)
        drawLine(jerseyPrimary, shoulder, gloveTop, strokeWidth = (h * 0.064f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        drawLine(jerseyPrimary, shoulder, gloveBot, strokeWidth = (h * 0.064f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        drawCircle(VibrantYellow, (h * 0.050f).coerceAtLeast(2.2f), gloveTop)
        drawCircle(VibrantYellow, (h * 0.050f).coerceAtLeast(2.2f), gloveBot)

        // Head
        val headR = h * 0.070f
        drawCircle(SkinTone, headR, head)
        drawArc(HairTone, 190f, 160f, true, Offset(head.x - headR, head.y - headR), Size(headR * 2f, headR * 1.7f))
    }

    /**
     * 3D Soccer Ball with altitude-scaled ground shadow at z = 0, aerial landing target ring,
     * rolling pentagon seam, and Stunning Shot energy trail.
     */
    fun DrawScope.drawSoccerBall(
        groundPos: Offset,
        airPos: Offset,
        ballZ: Float,
        rollAngle: Float,
        isStunning: Boolean,
        trail: List<Offset>,
        scale: Float,
        palette: CampNouLightingPalette
    ) {
        val ballR = (scale * 0.25f * (1f + ballZ * 0.052f)).coerceIn(4.4f, 11.8f)

        if (trail.size >= 2) {
            val trailColor = if (isStunning) StunningPurple else ElectricCyan
            for (i in 1 until trail.size) {
                val alpha = i.toFloat() / trail.size
                drawLine(
                    color = trailColor.copy(alpha = alpha * 0.62f),
                    start = trail[i - 1],
                    end = trail[i],
                    strokeWidth = ballR * 1.35f * alpha,
                    cap = StrokeCap.Round
                )
            }
        }

        // Ground shadow directly below ball at (x, y, z = 0)
        val shadowScale = (1f - ballZ * 0.065f).coerceIn(0.40f, 1f)
        drawOval(
            color = palette.shadowColor.copy(alpha = (0.48f - ballZ * 0.04f).coerceIn(0.18f, 0.48f)),
            topLeft = Offset(groundPos.x - ballR * 1.12f * shadowScale, groundPos.y - ballR * 0.50f * shadowScale),
            size = Size(ballR * 2.24f * shadowScale, ballR * 1.0f * shadowScale)
        )

        if (ballZ > 0.85f) {
            drawOval(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(groundPos.x - ballR * 1.40f, groundPos.y - ballR * 0.65f),
                size = Size(ballR * 2.80f, ballR * 1.30f),
                style = Stroke(width = 1.4f)
            )
        }

        if (isStunning) {
            drawCircle(StunningPurple.copy(alpha = 0.52f), ballR * 1.78f, airPos)
        }

        drawCircle(Color.White, ballR, airPos)
        val seamX = airPos.x + cos(rollAngle) * ballR * 0.34f
        val seamY = airPos.y + sin(rollAngle) * ballR * 0.34f
        drawCircle(Color(0xFF1A2238), ballR * 0.35f, Offset(seamX, seamY))
        drawCircle(Color(0xFF1A2238), ballR, airPos, style = Stroke(width = 1.2f))
    }
}
