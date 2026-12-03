package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.SouthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CrestMotif
import com.example.data.model.CrestShape
import com.example.data.model.KitPattern
import com.example.data.model.KitSpec
import com.example.data.model.LiveForm
import com.example.data.model.Position
import com.example.data.model.Team
import com.example.ui.theme.NavyDeepest
import java.io.File

@Composable
fun TeamCrest(
    team: Team,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    if (!team.customLogoPath.isNullOrBlank() && File(team.customLogoPath).exists()) {
        AsyncImage(
            model = File(team.customLogoPath),
            contentDescription = "${team.name} custom crest",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
        )
        return
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            val shieldPath = Path().apply {
                when (team.crestShape) {
                    CrestShape.CIRCLE -> {
                        addOval(androidx.compose.ui.geometry.Rect(w * 0.08f, h * 0.08f, w * 0.92f, h * 0.92f))
                    }
                    CrestShape.DIAMOND -> {
                        moveTo(cx, h * 0.05f)
                        lineTo(w * 0.94f, cy)
                        lineTo(cx, h * 0.95f)
                        lineTo(w * 0.06f, cy)
                        close()
                    }
                    CrestShape.HEXAGON -> {
                        moveTo(cx, h * 0.05f)
                        lineTo(w * 0.90f, h * 0.28f)
                        lineTo(w * 0.90f, h * 0.72f)
                        lineTo(cx, h * 0.95f)
                        lineTo(w * 0.10f, h * 0.72f)
                        lineTo(w * 0.10f, h * 0.28f)
                        close()
                    }
                    CrestShape.SHIELD, CrestShape.CROWN_SHIELD -> {
                        val topY = if (team.crestShape == CrestShape.CROWN_SHIELD) h * 0.22f else h * 0.08f
                        moveTo(w * 0.12f, topY)
                        lineTo(w * 0.88f, topY)
                        lineTo(w * 0.86f, h * 0.56f)
                        quadraticTo(w * 0.84f, h * 0.82f, cx, h * 0.95f)
                        quadraticTo(w * 0.16f, h * 0.82f, w * 0.14f, h * 0.56f)
                        close()
                    }
                }
            }

            // Optional crown on top for royal / crown clubs
            if (team.crestShape == CrestShape.CROWN_SHIELD) {
                val crown = Path().apply {
                    moveTo(w * 0.26f, h * 0.21f)
                    lineTo(w * 0.30f, h * 0.07f)
                    lineTo(w * 0.42f, h * 0.15f)
                    lineTo(cx, h * 0.04f)
                    lineTo(w * 0.58f, h * 0.15f)
                    lineTo(w * 0.70f, h * 0.07f)
                    lineTo(w * 0.74f, h * 0.21f)
                    close()
                }
                drawPath(crown, color = team.accentColor)
            }

            // Fill base shield & clip internal motif
            drawPath(shieldPath, color = team.primaryColor)
            clipPath(shieldPath) {
                when (team.crestMotif) {
                    CrestMotif.STRIPES -> {
                        val stripeW = w / 5f
                        for (i in 0..4 step 2) {
                            drawRect(
                                color = team.secondaryColor,
                                topLeft = Offset(i * stripeW, 0f),
                                size = Size(stripeW, h)
                            )
                        }
                    }
                    CrestMotif.CROSS -> {
                        drawRect(team.secondaryColor, Offset(cx - w * 0.10f, 0f), Size(w * 0.20f, h))
                        drawRect(team.secondaryColor, Offset(0f, cy - h * 0.10f), Size(w, h * 0.20f))
                    }
                    CrestMotif.STAR_SUN -> {
                        drawCircle(team.secondaryColor, radius = w * 0.24f, center = Offset(cx, cy))
                        drawCircle(team.accentColor, radius = w * 0.11f, center = Offset(cx, cy))
                    }
                    CrestMotif.EAGLE_WINGS -> {
                        val wings = Path().apply {
                            moveTo(cx, h * 0.30f)
                            lineTo(w * 0.85f, h * 0.44f)
                            lineTo(w * 0.68f, h * 0.66f)
                            lineTo(cx, h * 0.54f)
                            lineTo(w * 0.32f, h * 0.66f)
                            lineTo(w * 0.15f, h * 0.44f)
                            close()
                        }
                        drawPath(wings, color = team.secondaryColor)
                    }
                    CrestMotif.CROWN_BALL -> {
                        val sash = Path().apply {
                            moveTo(0f, h * 0.78f)
                            lineTo(w, h * 0.22f)
                            lineTo(w, h * 0.40f)
                            lineTo(0f, h * 0.96f)
                            close()
                        }
                        drawPath(sash, color = team.secondaryColor)
                        drawCircle(team.accentColor, radius = w * 0.14f, center = Offset(cx, cy))
                    }
                    CrestMotif.DIAMOND_CHECK -> {
                        val step = w * 0.22f
                        for (r in 0..5) {
                            for (c in 0..5) {
                                if ((r + c) % 2 == 0) {
                                    drawRect(
                                        team.secondaryColor,
                                        Offset(c * step, r * step),
                                        Size(step, step)
                                    )
                                }
                            }
                        }
                    }
                    CrestMotif.WAVE_CREST -> {
                        drawRect(team.secondaryColor, Offset(0f, cy), Size(w, h / 2f))
                        drawCircle(team.accentColor, radius = w * 0.18f, center = Offset(cx, cy * 0.82f))
                    }
                    CrestMotif.TRIDENT -> {
                        drawRect(team.secondaryColor, Offset(cx - w * 0.12f, 0f), Size(w * 0.24f, h))
                        drawCircle(team.accentColor, radius = w * 0.14f, center = Offset(cx, cy))
                    }
                }
            }

            // Crisp metallic outer border
            drawPath(
                shieldPath,
                color = team.accentColor,
                style = Stroke(width = w * 0.065f)
            )
        }
        // Subtle crisp monogram in center pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(NavyDeepest.copy(alpha = 0.78f))
                .padding(horizontal = 3.dp, vertical = 1.dp)
        ) {
            Text(
                text = team.shortName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = (size.value * 0.21f).coerceAtLeast(7f).sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color.White
            )
        }
    }
}

@Composable
fun KitPreviewCard(
    kit: KitSpec,
    label: String,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!kit.customJerseyPath.isNullOrBlank() && File(kit.customJerseyPath).exists()) {
            AsyncImage(
                model = File(kit.customJerseyPath),
                contentDescription = "$label custom kit",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size)
            )
        } else {
            Canvas(modifier = Modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height

                // Jersey silhouette path
                val shirt = Path().apply {
                    moveTo(w * 0.28f, h * 0.08f)
                    lineTo(w * 0.72f, h * 0.08f)
                    lineTo(w * 0.94f, h * 0.26f)
                    lineTo(w * 0.82f, h * 0.42f)
                    lineTo(w * 0.72f, h * 0.34f)
                    lineTo(w * 0.72f, h * 0.68f)
                    lineTo(w * 0.28f, h * 0.68f)
                    lineTo(w * 0.28f, h * 0.34f)
                    lineTo(w * 0.18f, h * 0.42f)
                    lineTo(w * 0.06f, h * 0.26f)
                    close()
                }
                drawPath(shirt, color = kit.primaryColor)
                clipPath(shirt) {
                    when (kit.pattern) {
                        KitPattern.VERTICAL_STRIPES -> {
                            val sw = w * 0.11f
                            for (i in 0..8 step 2) {
                                drawRect(kit.secondaryColor, Offset(i * sw, 0f), Size(sw, h))
                            }
                        }
                        KitPattern.HORIZONTAL_HOOPS -> {
                            val sh = h * 0.11f
                            for (i in 0..6 step 2) {
                                drawRect(kit.secondaryColor, Offset(0f, i * sh), Size(w, sh))
                            }
                        }
                        KitPattern.CENTER_SASH -> {
                            drawRect(kit.secondaryColor, Offset(w * 0.42f, 0f), Size(w * 0.16f, h))
                        }
                        KitPattern.HALF_AND_HALF -> {
                            drawRect(kit.secondaryColor, Offset(w * 0.50f, 0f), Size(w * 0.50f, h))
                        }
                        KitPattern.SHOULDER_STRIPE -> {
                            drawRect(kit.secondaryColor, Offset(0f, h * 0.08f), Size(w, h * 0.16f))
                        }
                        KitPattern.CHEVRON -> {
                            val chev = Path().apply {
                                moveTo(w * 0.20f, h * 0.22f)
                                lineTo(w * 0.50f, h * 0.42f)
                                lineTo(w * 0.80f, h * 0.22f)
                                lineTo(w * 0.80f, h * 0.34f)
                                lineTo(w * 0.50f, h * 0.54f)
                                lineTo(w * 0.20f, h * 0.34f)
                                close()
                            }
                            drawPath(chev, color = kit.secondaryColor)
                        }
                        KitPattern.SOLID -> Unit
                    }
                    // Collar accent
                    drawRect(kit.accentColor, Offset(w * 0.36f, h * 0.06f), Size(w * 0.28f, h * 0.07f))
                }
                drawPath(shirt, color = Color.White.copy(alpha = 0.35f), style = Stroke(width = 1.6f))

                // Shorts
                drawRect(kit.shortsColor, Offset(w * 0.30f, h * 0.71f), Size(w * 0.40f, h * 0.16f))
                // Socks
                drawRect(kit.socksColor, Offset(w * 0.34f, h * 0.89f), Size(w * 0.11f, h * 0.09f))
                drawRect(kit.socksColor, Offset(w * 0.55f, h * 0.89f), Size(w * 0.11f, h * 0.09f))
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
fun FormArrowBadge(form: LiveForm, modifier: Modifier = Modifier) {
    val icon = when (form) {
        LiveForm.A -> Icons.Filled.ArrowUpward
        LiveForm.B -> Icons.Filled.NorthEast
        LiveForm.C -> Icons.AutoMirrored.Filled.ArrowForward
        LiveForm.D -> Icons.Filled.SouthEast
        LiveForm.E -> Icons.Filled.ArrowDownward
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(form.color.copy(alpha = 0.20f))
            .border(1.dp, form.color.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Live Form ${form.code}",
            tint = form.color,
            modifier = Modifier.size(12.dp)
        )
        Spacer(Modifier.width(2.dp))
        Text(
            text = form.code,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = form.color
        )
    }
}

@Composable
fun PositionPill(position: Position, modifier: Modifier = Modifier) {
    val bg = Color(position.zone.colorHex)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg.copy(alpha = 0.22f))
            .border(1.dp, bg, RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = position.code,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = bg
        )
    }
}
