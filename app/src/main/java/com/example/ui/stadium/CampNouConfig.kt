package com.example.ui.stadium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.data.model.StadiumLighting

/**
 * Projected 3D world coordinate on screen along with perspective pixels-per-meter scale and camera depth.
 */
data class ProjectedPoint(
    val offset: Offset,
    val scale: Float,
    val depth: Float
)

/**
 * Spotify Camp Nou lighting & atmospheric color palette for Day, Afternoon, and Night Floodlights presets.
 */
data class CampNouLightingPalette(
    val skyTop: Color,
    val skyHorizon: Color,
    val grassDark: Color,
    val grassLight: Color,
    val trackApron: Color,
    val lineColor: Color,
    val shadowColor: Color,
    val shadowDirX: Float,
    val shadowDirY: Float,
    val roofTint: Color,
    val floodlightGlowAlpha: Float,
    val vignetteColor: Color
)

/**
 * Centralized Spotify Camp Nou geometry, Blaugrana supporter colors, floodlight layout,
 * and lighting preset configuration — synced 1:1 with src/stadium/campNouConfig.js.
 */
object CampNouConfig {
    const val GRASS_STRIPE_COUNT = 18
    const val BOWL_TIERS = 3
    const val BASE_RADIUS_X = 66f
    const val BASE_RADIUS_Y = 44f
    const val TIER_HEIGHT = 9.5f
    const val TIER_STEP_OUT = 6.5f

    val BlaugranaBlue = Color(0xFF004D98)
    val BlaugranaClaret = Color(0xFFA50044)
    val CampNouGold = Color(0xFFFBBF24)
    val NeutralSeats = Color(0xFF1E293B)
    val FloodlightCore = Color(0xFFFEF9C3)

    val FloodlightTowerXs = listOf(8f, 38f, 67f, 97f)

    fun paletteFor(lighting: StadiumLighting): CampNouLightingPalette = when (lighting) {
        StadiumLighting.DAY -> CampNouLightingPalette(
            skyTop = Color(0xFF38BDF8),
            skyHorizon = Color(0xFF7DD3FC),
            grassDark = Color(0xFF2E7D32),
            grassLight = Color(0xFF388E3C),
            trackApron = Color(0xFF1B5E20),
            lineColor = Color(0xF8F8FAFC),
            shadowColor = Color(0x5205080F),
            shadowDirX = 0.55f,
            shadowDirY = 0.42f,
            roofTint = Color(0xFFE2E8F0),
            floodlightGlowAlpha = 0.14f,
            vignetteColor = Color(0x16071A2F)
        )
        StadiumLighting.AFTERNOON -> CampNouLightingPalette(
            skyTop = Color(0xFF1A3A6E),
            skyHorizon = Color(0xFFC27848),
            grassDark = Color(0xFF27702B),
            grassLight = Color(0xFF338337),
            trackApron = Color(0xFF164F1B),
            lineColor = Color(0xF5FFF9EA),
            shadowColor = Color(0x660B1206),
            shadowDirX = 1.05f,
            shadowDirY = 0.58f,
            roofTint = Color(0xFFCBD5E1),
            floodlightGlowAlpha = 0.28f,
            vignetteColor = Color(0x2A1A1006)
        )
        StadiumLighting.NIGHT_FLOODLIGHTS -> CampNouLightingPalette(
            skyTop = Color(0xFF070D19),
            skyHorizon = Color(0xFF0E234A),
            grassDark = Color(0xFF216225),
            grassLight = Color(0xFF2B762F),
            trackApron = Color(0xFF134417),
            lineColor = Color(0xFAF8FAFC),
            shadowColor = Color(0x5A05080F),
            shadowDirX = 0.32f,
            shadowDirY = 0.35f,
            roofTint = Color(0xFF334155),
            floodlightGlowAlpha = 0.56f,
            vignetteColor = Color(0x42020816)
        )
    }
}
