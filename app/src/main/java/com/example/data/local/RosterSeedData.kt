package com.example.data.local

import com.example.data.model.CardTier
import com.example.data.model.CrestMotif
import com.example.data.model.CrestShape
import com.example.data.model.FormationType
import com.example.data.model.KitPattern
import com.example.data.model.KitSpec
import com.example.data.model.LiveForm
import com.example.data.model.Player
import com.example.data.model.PlayerStats
import com.example.data.model.Position
import com.example.data.model.Team
import com.example.data.model.TeamCategory
import com.example.data.model.TeamPlaystyle

object RosterSeedData {

    const val MESSI_EPIC_ID = "epic_messi_goat_108"

    val teams: List<Team> = listOf(
        // ==================== CLUBS (12) ====================
        Team(
            id = "barcelona",
            name = "FC Barcelona",
            shortName = "BAR",
            category = TeamCategory.CLUB,
            leagueOrRegion = "Spanish League",
            rating = 91,
            primaryHex = 0xFF004D98,
            secondaryHex = 0xFFA50044,
            accentHex = 0xFFEDBB00,
            crestShape = CrestShape.CROWN_SHIELD,
            crestMotif = CrestMotif.STRIPES,
            stars = 5,
            homeKit = KitSpec(0xFF004D98, 0xFFA50044, 0xFFEDBB00, 0xFF003B73, 0xFFA50044, KitPattern.VERTICAL_STRIPES),
            awayKit = KitSpec(0xFF141821, 0xFF004D98, 0xFFA50044, 0xFF141821, 0xFF141821, KitPattern.SHOULDER_STRIPE),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),
        Team(
            id = "real_madrid",
            name = "Real Madrid",
            shortName = "RMA",
            category = TeamCategory.CLUB,
            leagueOrRegion = "Spanish League",
            rating = 93,
            primaryHex = 0xFFFFFFFF,
            secondaryHex = 0xFF1E3A8A,
            accentHex = 0xFFD4AF37,
            crestShape = CrestShape.CROWN_SHIELD,
            crestMotif = CrestMotif.CROWN_BALL,
            stars = 5,
            homeKit = KitSpec(0xFFF7F8FC, 0xFFD4AF37, 0xFF1A2238, 0xFFF7F8FC, 0xFFF7F8FC, KitPattern.SHOULDER_STRIPE),
            awayKit = KitSpec(0xFFFF7A1A, 0xFF141B2D, 0xFFFFFFFF, 0xFFFF7A1A, 0xFF141B2D, KitPattern.SOLID),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.QUICK_COUNTER
        ),
        Team(
            id = "man_city",
            name = "Manchester City",
            shortName = "MCI",
            category = TeamCategory.CLUB,
            leagueOrRegion = "English League",
            rating = 92,
            primaryHex = 0xFF6CABDD,
            secondaryHex = 0xFF1C2C5B,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.CIRCLE,
            crestMotif = CrestMotif.WAVE_CREST,
            stars = 5,
            homeKit = KitSpec(0xFF6CABDD, 0xFF1C2C5B, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF6CABDD, KitPattern.SOLID),
            awayKit = KitSpec(0xFF1C2C5B, 0xFFFFE600, 0xFF6CABDD, 0xFF1C2C5B, 0xFF1C2C5B, KitPattern.VERTICAL_STRIPES),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),
        Team(
            id = "arsenal",
            name = "Arsenal",
            shortName = "ARS",
            category = TeamCategory.CLUB,
            leagueOrRegion = "English League",
            rating = 90,
            primaryHex = 0xFFEF0107,
            secondaryHex = 0xFFFFFFFF,
            accentHex = 0xFF063672,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.CROWN_BALL,
            stars = 5,
            homeKit = KitSpec(0xFFDB0007, 0xFFFFFFFF, 0xFF063672, 0xFFFFFFFF, 0xFFDB0007, KitPattern.SHOULDER_STRIPE),
            awayKit = KitSpec(0xFF16161B, 0xFF00B86B, 0xFFE53935, 0xFF16161B, 0xFF16161B, KitPattern.CHEVRON),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),
        Team(
            id = "liverpool",
            name = "Liverpool",
            shortName = "LIV",
            category = TeamCategory.CLUB,
            leagueOrRegion = "English League",
            rating = 91,
            primaryHex = 0xFFC8102E,
            secondaryHex = 0xFFF6EB61,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.EAGLE_WINGS,
            stars = 5,
            homeKit = KitSpec(0xFFC8102E, 0xFFF6EB61, 0xFFFFFFFF, 0xFFC8102E, 0xFFC8102E, KitPattern.SOLID),
            awayKit = KitSpec(0xFF1F2B2E, 0xFF56D8C2, 0xFFFFFFFF, 0xFF1F2B2E, 0xFF1F2B2E, KitPattern.SHOULDER_STRIPE),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.QUICK_COUNTER
        ),
        Team(
            id = "bayern",
            name = "Bayern Munich",
            shortName = "BAY",
            category = TeamCategory.CLUB,
            leagueOrRegion = "German League",
            rating = 91,
            primaryHex = 0xFFDC052D,
            secondaryHex = 0xFF0066B2,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.CIRCLE,
            crestMotif = CrestMotif.DIAMOND_CHECK,
            stars = 5,
            homeKit = KitSpec(0xFFDC052D, 0xFF8E001A, 0xFFFFFFFF, 0xFFDC052D, 0xFFDC052D, KitPattern.VERTICAL_STRIPES),
            awayKit = KitSpec(0xFF14181F, 0xFF42C5D2, 0xFFD9C382, 0xFF14181F, 0xFF14181F, KitPattern.CHEVRON),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.QUICK_COUNTER
        ),
        Team(
            id = "psg",
            name = "Paris Saint-Germain",
            shortName = "PSG",
            category = TeamCategory.CLUB,
            leagueOrRegion = "French League",
            rating = 90,
            primaryHex = 0xFF004170,
            secondaryHex = 0xFFDA291C,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.CIRCLE,
            crestMotif = CrestMotif.TRIDENT,
            stars = 5,
            homeKit = KitSpec(0xFF003A66, 0xFFDA291C, 0xFFFFFFFF, 0xFF003A66, 0xFF003A66, KitPattern.CENTER_SASH),
            awayKit = KitSpec(0xFFF6F7FB, 0xFF003A66, 0xFFDA291C, 0xFFF6F7FB, 0xFFF6F7FB, KitPattern.CENTER_SASH),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),
        Team(
            id = "inter_milan",
            name = "Inter Milan",
            shortName = "INT",
            category = TeamCategory.CLUB,
            leagueOrRegion = "Italian League",
            rating = 90,
            primaryHex = 0xFF010E80,
            secondaryHex = 0xFF111319,
            accentHex = 0xFFD4AF37,
            crestShape = CrestShape.CIRCLE,
            crestMotif = CrestMotif.STRIPES,
            stars = 5,
            homeKit = KitSpec(0xFF0045AD, 0xFF101218, 0xFFD4AF37, 0xFF101218, 0xFF101218, KitPattern.VERTICAL_STRIPES),
            awayKit = KitSpec(0xFFF5F7FC, 0xFF0045AD, 0xFF101218, 0xFFF5F7FC, 0xFFF5F7FC, KitPattern.SHOULDER_STRIPE),
            defaultFormation = FormationType.F_3_5_2,
            defaultPlaystyle = TeamPlaystyle.LONG_BALL_COUNTER
        ),
        Team(
            id = "ac_milan",
            name = "AC Milan",
            shortName = "ACM",
            category = TeamCategory.CLUB,
            leagueOrRegion = "Italian League",
            rating = 88,
            primaryHex = 0xFFFB090B,
            secondaryHex = 0xFF121212,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.CROSS,
            stars = 4,
            homeKit = KitSpec(0xFFD90B17, 0xFF121212, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF121212, KitPattern.VERTICAL_STRIPES),
            awayKit = KitSpec(0xFFF4F5F8, 0xFFD90B17, 0xFF121212, 0xFFF4F5F8, 0xFFF4F5F8, KitPattern.HORIZONTAL_HOOPS),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.OUT_WIDE
        ),
        Team(
            id = "inter_miami",
            name = "Inter Miami CF",
            shortName = "MIA",
            category = TeamCategory.CLUB,
            leagueOrRegion = "American League",
            rating = 87,
            primaryHex = 0xFFF7B5CD,
            secondaryHex = 0xFF17181C,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.CIRCLE,
            crestMotif = CrestMotif.EAGLE_WINGS,
            stars = 4,
            homeKit = KitSpec(0xFFF59FC0, 0xFF18181C, 0xFFFFFFFF, 0xFFF59FC0, 0xFFF59FC0, KitPattern.SOLID),
            awayKit = KitSpec(0xFF16181F, 0xFFF59FC0, 0xFFFFFFFF, 0xFF16181F, 0xFF16181F, KitPattern.SHOULDER_STRIPE),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),
        Team(
            id = "al_nassr",
            name = "Al-Nassr",
            shortName = "NAS",
            category = TeamCategory.CLUB,
            leagueOrRegion = "Saudi Pro League",
            rating = 87,
            primaryHex = 0xFFFFD100,
            secondaryHex = 0xFF0033A0,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.CROWN_SHIELD,
            crestMotif = CrestMotif.CROWN_BALL,
            stars = 4,
            homeKit = KitSpec(0xFFFFD100, 0xFF0033A0, 0xFFFFFFFF, 0xFF0033A0, 0xFFFFD100, KitPattern.SHOULDER_STRIPE),
            awayKit = KitSpec(0xFF0B2559, 0xFFFFD100, 0xFF36C2FF, 0xFF0B2559, 0xFF0B2559, KitPattern.SOLID),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.QUICK_COUNTER
        ),
        Team(
            id = "al_hilal",
            name = "Al-Hilal",
            shortName = "HIL",
            category = TeamCategory.CLUB,
            leagueOrRegion = "Saudi Pro League",
            rating = 87,
            primaryHex = 0xFF0047AB,
            secondaryHex = 0xFFFFFFFF,
            accentHex = 0xFF4CC9FF,
            crestShape = CrestShape.HEXAGON,
            crestMotif = CrestMotif.WAVE_CREST,
            stars = 4,
            homeKit = KitSpec(0xFF0047AB, 0xFF002D70, 0xFFFFFFFF, 0xFF0047AB, 0xFF0047AB, KitPattern.CHEVRON),
            awayKit = KitSpec(0xFFF6F8FC, 0xFF0047AB, 0xFF4CC9FF, 0xFFF6F8FC, 0xFFF6F8FC, KitPattern.SHOULDER_STRIPE),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),

        // ==================== NATIONAL TEAMS (11) ====================
        Team(
            id = "argentina",
            name = "Argentina",
            shortName = "ARG",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "South America",
            rating = 94,
            primaryHex = 0xFF75AADB,
            secondaryHex = 0xFFFFFFFF,
            accentHex = 0xFFF7C948,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.STRIPES,
            stars = 3,
            homeKit = KitSpec(0xFF6BC2F5, 0xFFFFFFFF, 0xFFF7C948, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.VERTICAL_STRIPES),
            awayKit = KitSpec(0xFF1740A0, 0xFF6BC2F5, 0xFFFFFFFF, 0xFF1740A0, 0xFF1740A0, KitPattern.SOLID),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),
        Team(
            id = "brazil",
            name = "Brazil",
            shortName = "BRA",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "South America",
            rating = 91,
            primaryHex = 0xFFFFDF00,
            secondaryHex = 0xFF009C3B,
            accentHex = 0xFF002776,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.CROSS,
            stars = 5,
            homeKit = KitSpec(0xFFFFDF00, 0xFF009C3B, 0xFF002776, 0xFF0039A6, 0xFFFFFFFF, KitPattern.SOLID),
            awayKit = KitSpec(0xFF0039A6, 0xFF009C3B, 0xFFFFDF00, 0xFFFFFFFF, 0xFF0039A6, KitPattern.CHEVRON),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.OUT_WIDE
        ),
        Team(
            id = "france",
            name = "France",
            shortName = "FRA",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "Europe",
            rating = 93,
            primaryHex = 0xFF002395,
            secondaryHex = 0xFFFFFFFF,
            accentHex = 0xFFED2939,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.EAGLE_WINGS,
            stars = 2,
            homeKit = KitSpec(0xFF003594, 0xFFED2939, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFED2939, KitPattern.SOLID),
            awayKit = KitSpec(0xFFF6F8FC, 0xFF003594, 0xFFED2939, 0xFF003594, 0xFFF6F8FC, KitPattern.VERTICAL_STRIPES),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.QUICK_COUNTER
        ),
        Team(
            id = "spain",
            name = "Spain",
            shortName = "ESP",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "Europe",
            rating = 92,
            primaryHex = 0xFFAA151B,
            secondaryHex = 0xFFF1BF00,
            accentHex = 0xFF00338D,
            crestShape = CrestShape.CROWN_SHIELD,
            crestMotif = CrestMotif.CROWN_BALL,
            stars = 1,
            homeKit = KitSpec(0xFFC8102E, 0xFFF1BF00, 0xFF00338D, 0xFF00338D, 0xFFC8102E, KitPattern.SHOULDER_STRIPE),
            awayKit = KitSpec(0xFFFFEE75, 0xFF42B5E8, 0xFFC8102E, 0xFFFFEE75, 0xFFFFEE75, KitPattern.SOLID),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),
        Team(
            id = "england",
            name = "England",
            shortName = "ENG",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "Europe",
            rating = 91,
            primaryHex = 0xFFFFFFFF,
            secondaryHex = 0xFF00205B,
            accentHex = 0xFFCF081F,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.CROSS,
            stars = 1,
            homeKit = KitSpec(0xFFF7F8FC, 0xFF00205B, 0xFFCF081F, 0xFF00205B, 0xFFF7F8FC, KitPattern.SHOULDER_STRIPE),
            awayKit = KitSpec(0xFF332645, 0xFFD4AF37, 0xFFCF081F, 0xFF332645, 0xFF332645, KitPattern.SOLID),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.OUT_WIDE
        ),
        Team(
            id = "portugal",
            name = "Portugal",
            shortName = "POR",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "Europe",
            rating = 90,
            primaryHex = 0xFFDA291C,
            secondaryHex = 0xFF006600,
            accentHex = 0xFFFFCC00,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.CROSS,
            stars = 1,
            homeKit = KitSpec(0xFFC8102E, 0xFF006633, 0xFFFFCC00, 0xFF006633, 0xFFC8102E, KitPattern.HALF_AND_HALF),
            awayKit = KitSpec(0xFFF2F6FC, 0xFF1F5BB8, 0xFFC8102E, 0xFF1F5BB8, 0xFFF2F6FC, KitPattern.CHEVRON),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.POSSESSION_GAME
        ),
        Team(
            id = "germany",
            name = "Germany",
            shortName = "GER",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "Europe",
            rating = 90,
            primaryHex = 0xFFFFFFFF,
            secondaryHex = 0xFF111111,
            accentHex = 0xFFDD0000,
            crestShape = CrestShape.CIRCLE,
            crestMotif = CrestMotif.EAGLE_WINGS,
            stars = 4,
            homeKit = KitSpec(0xFFF6F7FA, 0xFF111111, 0xFFFFCE00, 0xFF111111, 0xFFF6F7FA, KitPattern.SHOULDER_STRIPE),
            awayKit = KitSpec(0xFFD92B8A, 0xFF3D1D8A, 0xFFFFFFFF, 0xFF3D1D8A, 0xFF3D1D8A, KitPattern.HALF_AND_HALF),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.QUICK_COUNTER
        ),
        Team(
            id = "netherlands",
            name = "Netherlands",
            shortName = "NED",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "Europe",
            rating = 89,
            primaryHex = 0xFFFF6A00,
            secondaryHex = 0xFF002E6D,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.CROWN_BALL,
            stars = 0,
            homeKit = KitSpec(0xFFFF6600, 0xFF002E6D, 0xFFFFFFFF, 0xFFFF6600, 0xFFFF6600, KitPattern.SOLID),
            awayKit = KitSpec(0xFF002E6D, 0xFFFF6600, 0xFF28B5F5, 0xFF002E6D, 0xFF002E6D, KitPattern.CHEVRON),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.OUT_WIDE
        ),
        Team(
            id = "uruguay",
            name = "Uruguay",
            shortName = "URU",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "South America",
            rating = 88,
            primaryHex = 0xFF5CBFEB,
            secondaryHex = 0xFF121826,
            accentHex = 0xFFF7C948,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.STAR_SUN,
            stars = 4,
            homeKit = KitSpec(0xFF5CBFEB, 0xFF121826, 0xFFF7C948, 0xFF121826, 0xFF121826, KitPattern.SOLID),
            awayKit = KitSpec(0xFFF6F8FC, 0xFF5CBFEB, 0xFF121826, 0xFFF6F8FC, 0xFFF6F8FC, KitPattern.CENTER_SASH),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.QUICK_COUNTER
        ),
        Team(
            id = "japan",
            name = "Japan",
            shortName = "JPN",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "Asia",
            rating = 85,
            primaryHex = 0xFF002D72,
            secondaryHex = 0xFFDC143C,
            accentHex = 0xFFFFFFFF,
            crestShape = CrestShape.SHIELD,
            crestMotif = CrestMotif.EAGLE_WINGS,
            stars = 0,
            homeKit = KitSpec(0xFF002D72, 0xFF1E6BFF, 0xFFDC143C, 0xFF002D72, 0xFF002D72, KitPattern.CHEVRON),
            awayKit = KitSpec(0xFFF6F8FC, 0xFFDC143C, 0xFF002D72, 0xFF002D72, 0xFFF6F8FC, KitPattern.SHOULDER_STRIPE),
            defaultFormation = FormationType.F_4_2_1_3,
            defaultPlaystyle = TeamPlaystyle.QUICK_COUNTER
        ),
        Team(
            id = "bangladesh",
            name = "Bangladesh",
            shortName = "BAN",
            category = TeamCategory.NATIONAL,
            leagueOrRegion = "Asia",
            rating = 80,
            primaryHex = 0xFF15803D,
            secondaryHex = 0xFFDC2626,
            accentHex = 0xFFFACC15,
            crestShape = CrestShape.CIRCLE,
            crestMotif = CrestMotif.STAR_SUN,
            stars = 0,
            homeKit = KitSpec(0xFF15803D, 0xFFDC2626, 0xFF0F172A, 0xFF15803D, 0xFFFACC15, KitPattern.CENTER_SASH),
            awayKit = KitSpec(0xFFF8FAFC, 0xFFB91C1C, 0xFF991B1B, 0xFFF8FAFC, 0xFFDC2626, KitPattern.SHOULDER_STRIPE),
            defaultFormation = FormationType.F_4_3_3,
            defaultPlaystyle = TeamPlaystyle.LONG_BALL_COUNTER
        )
    )

    private fun buildStatsFor(ovr: Int, pos: Position): PlayerStats {
        fun clamp(v: Int) = v.coerceIn(45, 99)
        return when (pos) {
            Position.GK -> PlayerStats(
                ballControl = clamp(ovr - 24),
                dribbling = clamp(ovr - 30),
                tightPossession = clamp(ovr - 25),
                finishing = 46,
                curl = 52,
                balance = clamp(ovr - 12),
                offensiveAwareness = 50,
                lowPass = clamp(ovr - 14),
                loftedPass = clamp(ovr - 8),
                speed = clamp(ovr - 22),
                acceleration = clamp(ovr - 18),
                kickingPower = clamp(ovr - 4),
                stamina = clamp(ovr - 14),
                defensiveAwareness = clamp(ovr - 18),
                tackling = clamp(ovr - 22),
                gkAwareness = clamp(ovr + 3)
            )
            Position.CB -> PlayerStats(
                ballControl = clamp(ovr - 12),
                dribbling = clamp(ovr - 18),
                tightPossession = clamp(ovr - 15),
                finishing = clamp(ovr - 26),
                curl = clamp(ovr - 24),
                balance = clamp(ovr - 10),
                offensiveAwareness = clamp(ovr - 22),
                lowPass = clamp(ovr - 8),
                loftedPass = clamp(ovr - 10),
                speed = clamp(ovr - 6),
                acceleration = clamp(ovr - 8),
                kickingPower = clamp(ovr - 6),
                stamina = clamp(ovr - 4),
                defensiveAwareness = clamp(ovr + 3),
                tackling = clamp(ovr + 4),
                gkAwareness = 45
            )
            Position.LB, Position.RB -> PlayerStats(
                ballControl = clamp(ovr - 6),
                dribbling = clamp(ovr - 5),
                tightPossession = clamp(ovr - 7),
                finishing = clamp(ovr - 18),
                curl = clamp(ovr - 6),
                balance = clamp(ovr - 4),
                offensiveAwareness = clamp(ovr - 8),
                lowPass = clamp(ovr - 4),
                loftedPass = clamp(ovr - 2),
                speed = clamp(ovr + 3),
                acceleration = clamp(ovr + 2),
                kickingPower = clamp(ovr - 6),
                stamina = clamp(ovr + 3),
                defensiveAwareness = clamp(ovr - 2),
                tackling = clamp(ovr - 1),
                gkAwareness = 45
            )
            Position.DMF -> PlayerStats(
                ballControl = clamp(ovr - 3),
                dribbling = clamp(ovr - 6),
                tightPossession = clamp(ovr - 2),
                finishing = clamp(ovr - 14),
                curl = clamp(ovr - 8),
                balance = clamp(ovr - 5),
                offensiveAwareness = clamp(ovr - 9),
                lowPass = clamp(ovr + 2),
                loftedPass = clamp(ovr + 2),
                speed = clamp(ovr - 7),
                acceleration = clamp(ovr - 6),
                kickingPower = clamp(ovr - 2),
                stamina = clamp(ovr + 3),
                defensiveAwareness = clamp(ovr + 2),
                tackling = clamp(ovr + 2),
                gkAwareness = 45
            )
            Position.CMF, Position.AMF, Position.LMF, Position.RMF -> PlayerStats(
                ballControl = clamp(ovr + 2),
                dribbling = clamp(ovr + 1),
                tightPossession = clamp(ovr + 2),
                finishing = clamp(ovr - 6),
                curl = clamp(ovr - 1),
                balance = clamp(ovr - 1),
                offensiveAwareness = clamp(ovr - 2),
                lowPass = clamp(ovr + 3),
                loftedPass = clamp(ovr + 1),
                speed = clamp(ovr - 3),
                acceleration = clamp(ovr - 1),
                kickingPower = clamp(ovr - 3),
                stamina = clamp(ovr + 1),
                defensiveAwareness = clamp(ovr - 11),
                tackling = clamp(ovr - 12),
                gkAwareness = 45
            )
            Position.LWF, Position.RWF, Position.SS -> PlayerStats(
                ballControl = clamp(ovr + 2),
                dribbling = clamp(ovr + 4),
                tightPossession = clamp(ovr + 2),
                finishing = clamp(ovr - 1),
                curl = clamp(ovr + 1),
                balance = clamp(ovr + 2),
                offensiveAwareness = clamp(ovr + 1),
                lowPass = clamp(ovr - 3),
                loftedPass = clamp(ovr - 5),
                speed = clamp(ovr + 4),
                acceleration = clamp(ovr + 5),
                kickingPower = clamp(ovr - 2),
                stamina = clamp(ovr - 4),
                defensiveAwareness = clamp(ovr - 26),
                tackling = clamp(ovr - 28),
                gkAwareness = 45
            )
            Position.CF -> PlayerStats(
                ballControl = clamp(ovr - 1),
                dribbling = clamp(ovr - 3),
                tightPossession = clamp(ovr - 3),
                finishing = clamp(ovr + 4),
                curl = clamp(ovr - 4),
                balance = clamp(ovr - 4),
                offensiveAwareness = clamp(ovr + 4),
                lowPass = clamp(ovr - 9),
                loftedPass = clamp(ovr - 14),
                speed = clamp(ovr + 1),
                acceleration = clamp(ovr + 1),
                kickingPower = clamp(ovr + 3),
                stamina = clamp(ovr - 5),
                defensiveAwareness = clamp(ovr - 30),
                tackling = clamp(ovr - 32),
                gkAwareness = 45
            )
        }
    }

    private fun p(
        id: String,
        name: String,
        short: String,
        teamId: String,
        natTeamId: String?,
        nat: String,
        pos: Position,
        ovr: Int,
        num: Int,
        age: Int = 25,
        foot: String = "Right",
        tier: CardTier = CardTier.STANDARD,
        form: LiveForm = LiveForm.B,
        owned: Boolean = false,
        alts: List<Position> = emptyList()
    ): Player = Player(
        id = id,
        name = name,
        shortName = short,
        teamId = teamId,
        nationalTeamId = natTeamId,
        nationality = nat,
        position = pos,
        altPositions = alts,
        ovr = ovr,
        age = age,
        preferredFoot = foot,
        jerseyNumber = num,
        cardTier = tier,
        liveForm = form,
        stats = buildStatsFor(ovr, pos),
        isOwnedInMyTeam = owned
    )

    val specialMessiCard: Player = Player(
        id = MESSI_EPIC_ID,
        name = "Lionel Messi",
        shortName = "MESSI",
        teamId = "inter_miami",
        nationalTeamId = "argentina",
        nationality = "Argentina",
        position = Position.RWF,
        altPositions = listOf(Position.AMF, Position.SS),
        ovr = 108,
        age = 37,
        preferredFoot = "Left",
        jerseyNumber = 10,
        cardTier = CardTier.EPIC_BIG_TIME,
        liveForm = LiveForm.A,
        stats = PlayerStats(
            ballControl = 99,
            dribbling = 99,
            tightPossession = 99,
            finishing = 99,
            curl = 99,
            balance = 99,
            offensiveAwareness = 99,
            lowPass = 97,
            loftedPass = 96,
            speed = 92,
            acceleration = 96,
            kickingPower = 95,
            stamina = 92,
            defensiveAwareness = 62,
            tackling = 58,
            gkAwareness = 45
        ),
        isOwnedInMyTeam = true,
        isSpecialMessi = true,
        editionTag = "Best in the World"
    )

    val initialPlayers: List<Player> by lazy {
        buildList {
            // Flagship 108 OVR Epic Messi
            add(specialMessiCard)

            // ========== FC BARCELONA (Full 27-player squad) ==========
            add(p("bar_joangarcia", "Joan Garcia", "JOAN GARCIA", "barcelona", "spain", "Spain", Position.GK, 86, 1, 24, form = LiveForm.A))
            add(p("bar_szczesny", "Wojciech Szczęsny", "SZCZĘSNY", "barcelona", null, "Poland", Position.GK, 84, 13, 35))
            add(p("bar_livakovic", "Dominik Livaković", "LIVAKOVIĆ", "barcelona", null, "Croatia", Position.GK, 83, 25, 30))
            add(p("bar_cancelo", "João Cancelo", "CANCELO", "barcelona", null, "Portugal", Position.RB, 86, 2, 31, alts = listOf(Position.LB)))
            add(p("bar_balde", "Alejandro Balde", "BALDE", "barcelona", "spain", "Spain", Position.LB, 85, 3, 21, "Left"))
            add(p("bar_cubarsi", "Pau Cubarsí", "CUBARSÍ", "barcelona", "spain", "Spain", Position.CB, 86, 5, 18, form = LiveForm.A, owned = true, tier = CardTier.FEATURED))
            add(p("bar_espart", "Xavi Espart", "X. ESPART", "barcelona", "spain", "Spain", Position.RB, 79, 12, 19))
            add(p("bar_christensen", "Andreas Christensen", "CHRISTENSEN", "barcelona", null, "Denmark", Position.CB, 84, 15, 29))
            add(p("bar_gmartin", "Gerard Martín", "G. MARTÍN", "barcelona", "spain", "Spain", Position.LB, 80, 18, 23, "Left"))
            add(p("bar_kounde", "Jules Koundé", "KOUNDÉ", "barcelona", "france", "France", Position.RB, 87, 23, 26, alts = listOf(Position.CB)))
            add(p("bar_ericgarcia", "Eric García", "ERIC GARCÍA", "barcelona", "spain", "Spain", Position.CB, 83, 24, 24))
            add(p("bar_farinas", "Brian Fariñas", "B. FARIÑAS", "barcelona", "spain", "Spain", Position.CMF, 79, 4, 19))
            add(p("bar_gavi", "Gavi", "GAVI", "barcelona", "spain", "Spain", Position.CMF, 86, 6, 20))
            add(p("bar_fermin", "Fermín López", "FERMÍN", "barcelona", "spain", "Spain", Position.AMF, 85, 7, 22, form = LiveForm.A))
            add(p("bar_pedri", "Pedri", "PEDRI", "barcelona", "spain", "Spain", Position.CMF, 90, 8, 22, form = LiveForm.A, owned = true, tier = CardTier.HIGHLIGHT, alts = listOf(Position.AMF)))
            add(p("bar_rodri", "Rodri", "RODRI", "barcelona", null, "Spain", Position.DMF, 91, 16, 29, form = LiveForm.A, tier = CardTier.FEATURED))
            add(p("bar_olmo", "Dani Olmo", "DANI OLMO", "barcelona", "spain", "Spain", Position.AMF, 87, 20, 27))
            add(p("bar_dejong", "Frenkie de Jong", "DE JONG", "barcelona", "netherlands", "Netherlands", Position.CMF, 87, 21, 28, alts = listOf(Position.DMF)))
            add(p("bar_bernal", "Marc Bernal", "MARC BERNAL", "barcelona", "spain", "Spain", Position.DMF, 83, 22, 18, "Left"))
            add(p("bar_gjesus", "Gabriel Jesus", "G. JESUS", "barcelona", "brazil", "Brazil", Position.CF, 85, 9, 28))
            add(p("bar_yamal", "Lamine Yamal", "LAMINE YAMAL", "barcelona", "spain", "Spain", Position.RWF, 90, 10, 18, "Left", form = LiveForm.A, owned = true, tier = CardTier.HIGHLIGHT))
            add(p("bar_raphinha", "Raphinha", "RAPHINHA", "barcelona", "brazil", "Brazil", Position.LWF, 89, 11, 28, "Left", form = LiveForm.A, tier = CardTier.HIGHLIGHT, alts = listOf(Position.RWF)))
            add(p("bar_adeyemi", "Karim Adeyemi", "ADEYEMI", "barcelona", "germany", "Germany", Position.LWF, 84, 14, 23, "Left"))
            add(p("bar_gordon", "Anthony Gordon", "A. GORDON", "barcelona", null, "England", Position.LWF, 85, 17, 24))
            add(p("bar_bardghji", "Roony Bardghji", "BARDGHJI", "barcelona", null, "Sweden", Position.RWF, 81, 19, 19, "Left"))
            add(p("bar_bisiwu", "Jesse Bisiwu", "J. BISIWU", "barcelona", null, "Belgium", Position.CF, 78, 27, 19))
            add(p("bar_abdelkarim", "H. Abdelkarim", "ABDELKARIM", "barcelona", null, "Morocco", Position.CF, 78, 29, 19))

            // ========== REAL MADRID ==========
            add(p("rma_courtois", "Thibaut Courtois", "COURTOIS", "real_madrid", null, "Belgium", Position.GK, 92, 1, 32, "Left", owned = true, tier = CardTier.FEATURED))
            add(p("rma_mendy", "Ferland Mendy", "MENDY", "real_madrid", "france", "France", Position.LB, 86, 23, 29, "Left"))
            add(p("rma_rudiger", "Antonio Rudiger", "RUDIGER", "real_madrid", "germany", "Germany", Position.CB, 90, 22, 32, owned = true))
            add(p("rma_militao", "Eder Militao", "MILITAO", "real_madrid", "brazil", "Brazil", Position.CB, 88, 3, 27))
            add(p("rma_carvajal", "Dani Carvajal", "CARVAJAL", "real_madrid", "spain", "Spain", Position.RB, 89, 2, 33))
            add(p("rma_tchouameni", "Aurelien Tchouameni", "TCHOUAMENI", "real_madrid", "france", "France", Position.DMF, 88, 14, 25))
            add(p("rma_valverde", "Federico Valverde", "VALVERDE", "real_madrid", "uruguay", "Uruguay", Position.CMF, 91, 8, 26, form = LiveForm.A, owned = true, tier = CardTier.HIGHLIGHT))
            add(p("rma_bellingham", "Jude Bellingham", "BELLINGHAM", "real_madrid", "england", "England", Position.AMF, 93, 5, 21, form = LiveForm.A, owned = true, tier = CardTier.HIGHLIGHT, alts = listOf(Position.CMF)))
            add(p("rma_vinicius", "Vinicius Jr.", "VINICIUS JR", "real_madrid", "brazil", "Brazil", Position.LWF, 94, 7, 24, form = LiveForm.A, owned = true, tier = CardTier.FEATURED))
            add(p("rma_mbappe", "Kylian Mbappe", "MBAPPE", "real_madrid", "france", "France", Position.CF, 95, 9, 26, form = LiveForm.A, owned = true, tier = CardTier.FEATURED, alts = listOf(Position.LWF)))
            add(p("rma_rodrygo", "Rodrygo", "RODRYGO", "real_madrid", "brazil", "Brazil", Position.RWF, 89, 11, 24))
            add(p("rma_camavinga", "Eduardo Camavinga", "CAMAVINGA", "real_madrid", "france", "France", Position.CMF, 87, 6, 22, "Left"))

            // ========== MANCHESTER CITY ==========
            add(p("mci_ederson", "Ederson", "EDERSON", "man_city", "brazil", "Brazil", Position.GK, 90, 31, 31, "Left"))
            add(p("mci_gvardiol", "Josko Gvardiol", "GVARDIOL", "man_city", null, "Croatia", Position.LB, 88, 24, 23, "Left", alts = listOf(Position.CB)))
            add(p("mci_dias", "Ruben Dias", "RUBEN DIAS", "man_city", "portugal", "Portugal", Position.CB, 91, 3, 27, owned = true))
            add(p("mci_stones", "John Stones", "STONES", "man_city", "england", "England", Position.CB, 88, 5, 30))
            add(p("mci_walker", "Kyle Walker", "WALKER", "man_city", "england", "England", Position.RB, 86, 2, 34))
            add(p("mci_rodri", "Rodri", "RODRI", "man_city", "spain", "Spain", Position.DMF, 94, 16, 28, form = LiveForm.A, owned = true, tier = CardTier.FEATURED))
            add(p("mci_debruyne", "Kevin De Bruyne", "DE BRUYNE", "man_city", null, "Belgium", Position.AMF, 92, 17, 33, tier = CardTier.HIGHLIGHT))
            add(p("mci_bernardo", "Bernardo Silva", "BERNARDO", "man_city", "portugal", "Portugal", Position.CMF, 90, 20, 30, "Left"))
            add(p("mci_doku", "Jeremy Doku", "DOKU", "man_city", null, "Belgium", Position.LWF, 86, 11, 22))
            add(p("mci_haaland", "Erling Haaland", "HAALAND", "man_city", null, "Norway", Position.CF, 94, 9, 24, "Left", form = LiveForm.A, owned = true, tier = CardTier.FEATURED))
            add(p("mci_foden", "Phil Foden", "FODEN", "man_city", "england", "England", Position.RWF, 91, 47, 24, "Left", alts = listOf(Position.AMF)))

            // ========== ARSENAL ==========
            add(p("ars_raya", "David Raya", "RAYA", "arsenal", "spain", "Spain", Position.GK, 88, 22, 29))
            add(p("ars_timber", "Jurrien Timber", "TIMBER", "arsenal", "netherlands", "Netherlands", Position.LB, 86, 12, 23))
            add(p("ars_saliba", "William Saliba", "SALIBA", "arsenal", "france", "France", Position.CB, 91, 2, 24, form = LiveForm.A, owned = true))
            add(p("ars_gabriel", "Gabriel Magalhaes", "GABRIEL", "arsenal", "brazil", "Brazil", Position.CB, 89, 6, 27, "Left"))
            add(p("ars_white", "Ben White", "B. WHITE", "arsenal", "england", "England", Position.RB, 87, 4, 27))
            add(p("ars_rice", "Declan Rice", "RICE", "arsenal", "england", "England", Position.DMF, 90, 41, 26, form = LiveForm.A))
            add(p("ars_odegaard", "Martin Odegaard", "ODEGAARD", "arsenal", null, "Norway", Position.AMF, 91, 8, 26, "Left", tier = CardTier.HIGHLIGHT))
            add(p("ars_merino", "Mikel Merino", "MERINO", "arsenal", "spain", "Spain", Position.CMF, 86, 23, 28, "Left"))
            add(p("ars_martinelli", "Gabriel Martinelli", "MARTINELLI", "arsenal", "brazil", "Brazil", Position.LWF, 87, 11, 23))
            add(p("ars_havertz", "Kai Havertz", "HAVERTZ", "arsenal", "germany", "Germany", Position.CF, 87, 29, 25, "Left"))
            add(p("ars_saka", "Bukayo Saka", "SAKA", "arsenal", "england", "England", Position.RWF, 91, 7, 23, "Left", form = LiveForm.A, tier = CardTier.HIGHLIGHT))

            // ========== LIVERPOOL ==========
            add(p("liv_alisson", "Alisson Becker", "ALISSON", "liverpool", "brazil", "Brazil", Position.GK, 91, 1, 32, form = LiveForm.A))
            add(p("liv_robertson", "Andy Robertson", "ROBERTSON", "liverpool", null, "Scotland", Position.LB, 87, 26, 31, "Left"))
            add(p("liv_vandijk", "Virgil van Dijk", "VAN DIJK", "liverpool", "netherlands", "Netherlands", Position.CB, 92, 4, 33, form = LiveForm.A, owned = true, tier = CardTier.FEATURED))
            add(p("liv_konate", "Ibrahima Konate", "KONATE", "liverpool", "france", "France", Position.CB, 87, 5, 25))
            add(p("liv_trent", "Trent Alexander-Arnold", "TRENT", "liverpool", "england", "England", Position.RB, 89, 66, 26, owned = true))
            add(p("liv_gravenberch", "Ryan Gravenberch", "GRAVENBERCH", "liverpool", "netherlands", "Netherlands", Position.DMF, 87, 38, 22, form = LiveForm.A))
            add(p("liv_macallister", "Alexis Mac Allister", "MAC ALLISTER", "liverpool", "argentina", "Argentina", Position.CMF, 89, 10, 26, form = LiveForm.A))
            add(p("liv_szoboszlai", "Dominik Szoboszlai", "SZOBOSZLAI", "liverpool", null, "Hungary", Position.AMF, 86, 8, 24))
            add(p("liv_diaz", "Luis Diaz", "LUIS DIAZ", "liverpool", null, "Colombia", Position.LWF, 88, 7, 28))
            add(p("liv_gakpo", "Cody Gakpo", "GAKPO", "liverpool", "netherlands", "Netherlands", Position.CF, 87, 18, 25))
            add(p("liv_salah", "Mohamed Salah", "M. SALAH", "liverpool", null, "Egypt", Position.RWF, 93, 11, 32, "Left", form = LiveForm.A, tier = CardTier.FEATURED))

            // ========== BAYERN MUNICH ==========
            add(p("bay_neuer", "Manuel Neuer", "NEUER", "bayern", "germany", "Germany", Position.GK, 88, 1, 38))
            add(p("bay_davies", "Alphonso Davies", "DAVIES", "bayern", null, "Canada", Position.LB, 88, 19, 24, "Left", owned = true))
            add(p("bay_upamecano", "Dayot Upamecano", "UPAMECANO", "bayern", "france", "France", Position.CB, 87, 2, 26))
            add(p("bay_kim", "Kim Min-Jae", "KIM MIN-JAE", "bayern", null, "South Korea", Position.CB, 87, 3, 28))
            add(p("bay_kimmich", "Joshua Kimmich", "KIMMICH", "bayern", "germany", "Germany", Position.RB, 90, 6, 30, alts = listOf(Position.DMF)))
            add(p("bay_pavlovic", "Aleksandar Pavlovic", "PAVLOVIC", "bayern", "germany", "Germany", Position.DMF, 85, 45, 20))
            add(p("bay_palhinha", "Joao Palhinha", "PALHINHA", "bayern", "portugal", "Portugal", Position.DMF, 87, 16, 29))
            add(p("bay_musiala", "Jamal Musiala", "MUSIALA", "bayern", "germany", "Germany", Position.AMF, 92, 42, 22, form = LiveForm.A, tier = CardTier.HIGHLIGHT))
            add(p("bay_sane", "Leroy Sane", "SANE", "bayern", "germany", "Germany", Position.LWF, 87, 10, 29, "Left"))
            add(p("bay_kane", "Harry Kane", "H. KANE", "bayern", "england", "England", Position.CF, 93, 9, 31, form = LiveForm.A, tier = CardTier.FEATURED))
            add(p("bay_olise", "Michael Olise", "OLISE", "bayern", "france", "France", Position.RWF, 88, 17, 23, "Left", form = LiveForm.A))

            // ========== PARIS SAINT-GERMAIN ==========
            add(p("psg_donnarumma", "Gianluigi Donnarumma", "DONNARUMMA", "psg", null, "Italy", Position.GK, 90, 1, 26))
            add(p("psg_mendes", "Nuno Mendes", "NUNO MENDES", "psg", "portugal", "Portugal", Position.LB, 88, 25, 22, "Left"))
            add(p("psg_marquinhos", "Marquinhos", "MARQUINHOS", "psg", "brazil", "Brazil", Position.CB, 89, 5, 30))
            add(p("psg_pacho", "Willian Pacho", "PACHO", "psg", null, "Ecuador", Position.CB, 85, 51, 23, "Left"))
            add(p("psg_hakimi", "Achraf Hakimi", "HAKIMI", "psg", null, "Morocco", Position.RB, 90, 2, 26, form = LiveForm.A))
            add(p("psg_vitinha", "Vitinha", "VITINHA", "psg", "portugal", "Portugal", Position.DMF, 89, 17, 25, form = LiveForm.A))
            add(p("psg_neves", "Joao Neves", "JOAO NEVES", "psg", "portugal", "Portugal", Position.CMF, 87, 87, 20))
            add(p("psg_ruiz", "Fabian Ruiz", "FABIAN RUIZ", "psg", "spain", "Spain", Position.CMF, 87, 8, 28, "Left"))
            add(p("psg_kvara", "Khvicha Kvaratskhelia", "KVARATSKHELIA", "psg", null, "Georgia", Position.LWF, 90, 7, 24))
            add(p("psg_dembele", "Ousmane Dembele", "DEMBELE", "psg", "france", "France", Position.CF, 91, 10, 27, form = LiveForm.A, tier = CardTier.HIGHLIGHT, alts = listOf(Position.RWF)))
            add(p("psg_barcola", "Bradley Barcola", "BARCOLA", "psg", "france", "France", Position.RWF, 87, 29, 22))

            // ========== INTER MILAN ==========
            add(p("int_sommer", "Yann Sommer", "SOMMER", "inter_milan", null, "Switzerland", Position.GK, 88, 1, 36))
            add(p("int_bastoni", "Alessandro Bastoni", "BASTONI", "inter_milan", null, "Italy", Position.CB, 90, 95, 25, "Left"))
            add(p("int_acerbi", "Francesco Acerbi", "ACERBI", "inter_milan", null, "Italy", Position.CB, 86, 15, 37, "Left"))
            add(p("int_pavard", "Benjamin Pavard", "PAVARD", "inter_milan", "france", "France", Position.CB, 87, 28, 28))
            add(p("int_dimarco", "Federico Dimarco", "DIMARCO", "inter_milan", null, "Italy", Position.LMF, 89, 32, 27, "Left", form = LiveForm.A))
            add(p("int_calhanoglu", "Hakan Calhanoglu", "CALHANOGLU", "inter_milan", null, "Turkey", Position.DMF, 90, 20, 31))
            add(p("int_barella", "Nicolo Barella", "BARELLA", "inter_milan", null, "Italy", Position.CMF, 90, 23, 28, form = LiveForm.A))
            add(p("int_dumfries", "Denzel Dumfries", "DUMFRIES", "inter_milan", "netherlands", "Netherlands", Position.RMF, 86, 2, 28))
            add(p("int_mkhitaryan", "Henrikh Mkhitaryan", "MKHITARYAN", "inter_milan", null, "Armenia", Position.AMF, 85, 22, 36))
            add(p("int_lautaro", "Lautaro Martinez", "LAUTARO", "inter_milan", "argentina", "Argentina", Position.CF, 92, 10, 27, form = LiveForm.A, owned = true, tier = CardTier.FEATURED))
            add(p("int_thuram", "Marcus Thuram", "THURAM", "inter_milan", "france", "France", Position.SS, 89, 9, 27))

            // ========== AC MILAN ==========
            add(p("acm_maignan", "Mike Maignan", "MAIGNAN", "ac_milan", "france", "France", Position.GK, 90, 16, 29))
            add(p("acm_theo", "Theo Hernandez", "THEO H.", "ac_milan", "france", "France", Position.LB, 90, 19, 27, "Left", owned = true))
            add(p("acm_tomori", "Fikayo Tomori", "TOMORI", "ac_milan", "england", "England", Position.CB, 86, 23, 27))
            add(p("acm_pavlovic", "Strahinja Pavlovic", "S. PAVLOVIC", "ac_milan", null, "Serbia", Position.CB, 84, 31, 23, "Left"))
            add(p("acm_emerson", "Emerson Royal", "EMERSON", "ac_milan", "brazil", "Brazil", Position.RB, 83, 22, 26))
            add(p("acm_fofana", "Youssouf Fofana", "FOFANA", "ac_milan", "france", "France", Position.DMF, 85, 29, 26))
            add(p("acm_reijnders", "Tijjani Reijnders", "REIJNDERS", "ac_milan", "netherlands", "Netherlands", Position.CMF, 88, 14, 26, form = LiveForm.A))
            add(p("acm_pulisic", "Christian Pulisic", "PULISIC", "ac_milan", null, "USA", Position.AMF, 88, 11, 26, form = LiveForm.A))
            add(p("acm_leao", "Rafael Leao", "RAFAEL LEAO", "ac_milan", "portugal", "Portugal", Position.LWF, 90, 10, 25, tier = CardTier.HIGHLIGHT))
            add(p("acm_gimenez", "Santiago Gimenez", "GIMENEZ", "ac_milan", null, "Mexico", Position.CF, 85, 7, 23, "Left"))
            add(p("acm_chukwueze", "Samuel Chukwueze", "CHUKWUEZE", "ac_milan", null, "Nigeria", Position.RWF, 84, 21, 25, "Left"))

            // ========== INTER MIAMI CF ==========
            add(p("mia_ustari", "Oscar Ustari", "USTARI", "inter_miami", null, "Argentina", Position.GK, 79, 19, 38))
            add(p("mia_alba", "Jordi Alba", "JORDI ALBA", "inter_miami", "spain", "Spain", Position.LB, 86, 18, 36, "Left"))
            add(p("mia_aviles", "Tomas Aviles", "AVILES", "inter_miami", null, "Argentina", Position.CB, 78, 6, 21))
            add(p("mia_falcon", "Maximiliano Falcon", "FALCON", "inter_miami", "uruguay", "Uruguay", Position.CB, 80, 37, 27))
            add(p("mia_weigandt", "Marcelo Weigandt", "WEIGANDT", "inter_miami", null, "Argentina", Position.RB, 79, 57, 25))
            add(p("mia_busquets", "Sergio Busquets", "BUSQUETS", "inter_miami", "spain", "Spain", Position.DMF, 87, 5, 36))
            add(p("mia_redondo", "Federico Redondo", "REDONDO", "inter_miami", null, "Argentina", Position.CMF, 81, 55, 22))
            add(p("mia_cremaschi", "Benjamin Cremaschi", "CREMASCHI", "inter_miami", null, "USA", Position.CMF, 79, 30, 20))
            add(p("mia_segovia", "Telasco Segovia", "SEGOVIA", "inter_miami", null, "Venezuela", Position.LWF, 80, 8, 21))
            add(p("mia_suarez", "Luis Suarez", "L. SUAREZ", "inter_miami", "uruguay", "Uruguay", Position.CF, 88, 9, 38, tier = CardTier.HIGHLIGHT))
            // Messi is already in Inter Miami as specialMessiCard (108 OVR)

            // ========== AL-NASSR ==========
            add(p("nas_bento", "Bento", "BENTO", "al_nassr", "brazil", "Brazil", Position.GK, 84, 24, 25))
            add(p("nas_boushal", "Nawaf Boushal", "BOUSHAL", "al_nassr", null, "Saudi Arabia", Position.LB, 78, 12, 25))
            add(p("nas_laporte", "Aymeric Laporte", "LAPORTE", "al_nassr", "spain", "Spain", Position.CB, 87, 27, 30, "Left"))
            add(p("nas_simakan", "Mohamed Simakan", "SIMAKAN", "al_nassr", "france", "France", Position.CB, 84, 3, 24))
            add(p("nas_alghannam", "Sultan Al-Ghannam", "AL-GHANNAM", "al_nassr", null, "Saudi Arabia", Position.RB, 80, 2, 30))
            add(p("nas_brozovic", "Marcelo Brozovic", "BROZOVIC", "al_nassr", null, "Croatia", Position.DMF, 86, 11, 32))
            add(p("nas_otavio", "Otavio", "OTAVIO", "al_nassr", "portugal", "Portugal", Position.AMF, 85, 25, 30))
            add(p("nas_alkhaibari", "Abdullah Al-Khaibari", "AL-KHAIBARI", "al_nassr", null, "Saudi Arabia", Position.DMF, 79, 17, 28))
            add(p("nas_mane", "Sadio Mane", "S. MANE", "al_nassr", null, "Senegal", Position.LWF, 87, 10, 32))
            add(p("nas_ronaldo", "Cristiano Ronaldo", "C. RONALDO", "al_nassr", "portugal", "Portugal", Position.CF, 93, 7, 40, form = LiveForm.A, owned = true, tier = CardTier.FEATURED))
            add(p("nas_angelo", "Angelo Gabriel", "ANGELO", "al_nassr", "brazil", "Brazil", Position.RWF, 81, 20, 20, "Left"))

            // ========== AL-HILAL ==========
            add(p("hil_bono", "Yassine Bounou", "BONO", "al_hilal", null, "Morocco", Position.GK, 88, 37, 33, "Left"))
            add(p("hil_lodi", "Renan Lodi", "RENAN LODI", "al_hilal", "brazil", "Brazil", Position.LB, 83, 6, 26, "Left"))
            add(p("hil_koulibaly", "Kalidou Koulibaly", "KOULIBALY", "al_hilal", null, "Senegal", Position.CB, 87, 3, 33))
            add(p("hil_albulayhi", "Ali Al-Bulayhi", "AL-BULAYHI", "al_hilal", null, "Saudi Arabia", Position.CB, 80, 5, 35, "Left"))
            add(p("hil_cancelo", "Joao Cancelo", "CANCELO", "al_hilal", "portugal", "Portugal", Position.RB, 89, 20, 30))
            add(p("hil_neves", "Ruben Neves", "RUBEN NEVES", "al_hilal", "portugal", "Portugal", Position.DMF, 87, 8, 28))
            add(p("hil_savic", "Sergej Milinkovic-Savic", "MILINKOVIC", "al_hilal", null, "Serbia", Position.CMF, 88, 22, 30))
            add(p("hil_malcom", "Malcom", "MALCOM", "al_hilal", "brazil", "Brazil", Position.AMF, 86, 77, 28, "Left"))
            add(p("hil_aldawsari", "Salem Al-Dawsari", "AL-DAWSARI", "al_hilal", null, "Saudi Arabia", Position.LWF, 85, 29, 33))
            add(p("hil_mitrovic", "Aleksandar Mitrovic", "MITROVIC", "al_hilal", null, "Serbia", Position.CF, 88, 9, 30))
            add(p("hil_leonardo", "Marcos Leonardo", "M. LEONARDO", "al_hilal", "brazil", "Brazil", Position.RWF, 83, 11, 21))

            // ========== EXTRA NATIONAL TEAM STARS (to complete every National XI authentically) ==========
            // Argentina (Full 26-player national squad; paired with specialMessiCard, liv_macallister, int_lautaro)
            add(p("arg_emartinez", "E. Martínez", "E. MARTÍNEZ", "argentina", "argentina", "Argentina", Position.GK, 89, 23, 32, form = LiveForm.A, owned = true, tier = CardTier.FEATURED))
            add(p("arg_rulli", "G. Rulli", "G. RULLI", "argentina", "argentina", "Argentina", Position.GK, 83, 12, 33))
            add(p("arg_musso", "J. Musso", "J. MUSSO", "argentina", "argentina", "Argentina", Position.GK, 82, 1, 31))
            add(p("arg_romero", "C. Romero", "C. ROMERO", "argentina", "argentina", "Argentina", Position.CB, 88, 13, 27, form = LiveForm.A))
            add(p("arg_lisandro", "Li. Martínez", "LI. MARTÍNEZ", "argentina", "argentina", "Argentina", Position.CB, 86, 6, 27, "Left"))
            add(p("arg_otamendi", "N. Otamendi", "OTAMENDI", "argentina", "argentina", "Argentina", Position.CB, 82, 19, 37))
            add(p("arg_balerdi", "L. Balerdi", "BALERDI", "argentina", "argentina", "Argentina", Position.CB, 81, 2, 26))
            add(p("arg_medina", "F. Medina", "F. MEDINA", "argentina", "argentina", "Argentina", Position.CB, 81, 25, 26, "Left"))
            add(p("arg_molina", "N. Molina", "MOLINA", "argentina", "argentina", "Argentina", Position.RB, 84, 26, 27))
            add(p("arg_montiel", "G. Montiel", "MONTIEL", "argentina", "argentina", "Argentina", Position.RB, 81, 4, 28))
            add(p("arg_tagliafico", "N. Tagliafico", "TAGLIAFICO", "argentina", "argentina", "Argentina", Position.LB, 82, 3, 32, "Left"))
            add(p("arg_depaul", "R. De Paul", "DE PAUL", "argentina", "argentina", "Argentina", Position.CMF, 86, 7, 31))
            add(p("arg_enzo", "E. Fernández", "E. FERNÁNDEZ", "argentina", "argentina", "Argentina", Position.CMF, 86, 24, 24, alts = listOf(Position.DMF)))
            add(p("arg_paredes", "L. Paredes", "PAREDES", "argentina", "argentina", "Argentina", Position.DMF, 83, 5, 31))
            add(p("arg_locelso", "G. Lo Celso", "LO CELSO", "argentina", "argentina", "Argentina", Position.AMF, 83, 11, 29, "Left"))
            add(p("arg_palacios", "E. Palacios", "PALACIOS", "argentina", "argentina", "Argentina", Position.CMF, 84, 14, 26))
            add(p("arg_barco", "V. Barco", "V. BARCO", "argentina", "argentina", "Argentina", Position.LB, 81, 8, 21, "Left"))
            add(p("arg_alvarez", "J. Álvarez", "J. ÁLVAREZ", "argentina", "argentina", "Argentina", Position.CF, 88, 9, 25, form = LiveForm.A, alts = listOf(Position.LWF)))
            add(p("arg_ngonzalez", "N. González", "N. GONZÁLEZ", "argentina", "argentina", "Argentina", Position.LWF, 84, 15, 27, "Left"))
            add(p("arg_almada", "T. Almada", "T. ALMADA", "argentina", "argentina", "Argentina", Position.AMF, 83, 16, 24))
            add(p("arg_simeone", "G. Simeone", "G. SIMEONE", "argentina", "argentina", "Argentina", Position.RWF, 82, 17, 22))
            add(p("arg_nicopaz", "Nico Paz", "NICO PAZ", "argentina", "argentina", "Argentina", Position.AMF, 83, 18, 20, "Left", form = LiveForm.A))
            add(p("arg_jmlopez", "J. M. López", "J. M. LÓPEZ", "argentina", "argentina", "Argentina", Position.CF, 81, 21, 24))

            // Brazil
            add(p("bra_danilo", "Danilo", "DANILO", "brazil", "brazil", "Brazil", Position.RB, 84, 2, 33))
            add(p("bra_guimaraes", "Bruno Guimaraes", "BRUNO G.", "brazil", "brazil", "Brazil", Position.DMF, 89, 5, 27))
            add(p("bra_paqueta", "Lucas Paqueta", "PAQUETA", "brazil", "brazil", "Brazil", Position.AMF, 87, 8, 27, "Left"))
            add(p("bra_neymar", "Neymar Jr.", "NEYMAR JR", "brazil", "brazil", "Brazil", Position.SS, 91, 10, 33, tier = CardTier.HIGHLIGHT, alts = listOf(Position.LWF, Position.AMF)))
            add(p("bra_endrick", "Endrick", "ENDRICK", "brazil", "brazil", "Brazil", Position.CF, 85, 9, 18, "Left"))

            // Spain
            add(p("esp_simon", "Unai Simon", "UNAI SIMON", "spain", "spain", "Spain", Position.GK, 88, 23, 27))
            add(p("esp_cucurella", "Marc Cucurella", "CUCURELLA", "spain", "spain", "Spain", Position.LB, 86, 24, 26, "Left"))
            add(p("esp_williams", "Nico Williams", "NICO WILLIAMS", "spain", "spain", "Spain", Position.LWF, 89, 17, 22, form = LiveForm.A))
            add(p("esp_morata", "Alvaro Morata", "MORATA", "spain", "spain", "Spain", Position.CF, 86, 7, 32))

            // England
            add(p("eng_pickford", "Jordan Pickford", "PICKFORD", "england", "england", "England", Position.GK, 87, 1, 31, "Left"))
            add(p("eng_shaw", "Luke Shaw", "L. SHAW", "england", "england", "England", Position.LB, 85, 3, 29, "Left"))
            add(p("eng_guehi", "Marc Guehi", "GUEHI", "england", "england", "England", Position.CB, 86, 6, 24))
            add(p("eng_palmer", "Cole Palmer", "PALMER", "england", "england", "England", Position.AMF, 90, 20, 22, "Left", form = LiveForm.A))
            add(p("eng_gordon", "Anthony Gordon", "GORDON", "england", "england", "England", Position.LWF, 86, 11, 24))

            // Portugal
            add(p("por_costa", "Diogo Costa", "DIOGO COSTA", "portugal", "portugal", "Portugal", Position.GK, 89, 22, 25))
            add(p("por_inacio", "Goncalo Inacio", "INACIO", "portugal", "portugal", "Portugal", Position.CB, 85, 14, 23, "Left"))
            add(p("por_bruno", "Bruno Fernandes", "B. FERNANDES", "portugal", "portugal", "Portugal", Position.AMF, 91, 8, 30, form = LiveForm.A))
            add(p("por_neto", "Pedro Neto", "PEDRO NETO", "portugal", "portugal", "Portugal", Position.RWF, 86, 7, 25, "Left"))

            // Germany
            add(p("ger_mittelstadt", "Maximilian Mittelstadt", "MITTELSTADT", "germany", "germany", "Germany", Position.LB, 84, 18, 28, "Left"))
            add(p("ger_tah", "Jonathan Tah", "J. TAH", "germany", "germany", "Germany", Position.CB, 88, 4, 29))
            add(p("ger_wirtz", "Florian Wirtz", "WIRTZ", "germany", "germany", "Germany", Position.AMF, 92, 17, 21, form = LiveForm.A, tier = CardTier.HIGHLIGHT))
            add(p("ger_andrich", "Robert Andrich", "ANDRICH", "germany", "germany", "Germany", Position.DMF, 85, 8, 30))

            // Netherlands
            add(p("ned_verbruggen", "Bart Verbruggen", "VERBRUGGEN", "netherlands", "netherlands", "Netherlands", Position.GK, 85, 1, 22))
            add(p("ned_ake", "Nathan Ake", "AKE", "netherlands", "netherlands", "Netherlands", Position.LB, 87, 5, 30, "Left"))
            add(p("ned_simons", "Xavi Simons", "XAVI SIMONS", "netherlands", "netherlands", "Netherlands", Position.AMF, 88, 7, 21))
            add(p("ned_frimpong", "Jeremie Frimpong", "FRIMPONG", "netherlands", "netherlands", "Netherlands", Position.RWF, 88, 12, 24))
            add(p("ned_depay", "Memphis Depay", "MEMPHIS", "netherlands", "netherlands", "Netherlands", Position.LWF, 85, 10, 31))

            // Uruguay
            add(p("bar_araujo", "Ronald Araujo", "ARAUJO", "uruguay", "uruguay", "Uruguay", Position.CB, 89, 4, 26, owned = true, tier = CardTier.FEATURED))
            add(p("uru_rochet", "Sergio Rochet", "ROCHET", "uruguay", "uruguay", "Uruguay", Position.GK, 84, 1, 31))
            add(p("uru_olivera", "Mathias Olivera", "OLIVERA", "uruguay", "uruguay", "Uruguay", Position.LB, 84, 16, 27, "Left"))
            add(p("uru_gimenez", "Jose Maria Gimenez", "J.M. GIMENEZ", "uruguay", "uruguay", "Uruguay", Position.CB, 87, 2, 30))
            add(p("uru_nandez", "Nahitan Nandez", "NANDEZ", "uruguay", "uruguay", "Uruguay", Position.RB, 83, 8, 29))
            add(p("uru_ugarte", "Manuel Ugarte", "UGARTE", "uruguay", "uruguay", "Uruguay", Position.DMF, 85, 5, 23))
            add(p("uru_bentancur", "Rodrigo Bentancur", "BENTANCUR", "uruguay", "uruguay", "Uruguay", Position.CMF, 85, 6, 27))
            add(p("uru_pellistri", "Facundo Pellistri", "PELLISTRI", "uruguay", "uruguay", "Uruguay", Position.RWF, 82, 11, 23))
            add(p("uru_nunez", "Darwin Nunez", "DARWIN NUNEZ", "uruguay", "uruguay", "Uruguay", Position.CF, 87, 9, 25))
            add(p("uru_araujo_m", "Maximiliano Araujo", "M. ARAUJO", "uruguay", "uruguay", "Uruguay", Position.LWF, 82, 20, 25, "Left"))

            // Japan
            add(p("jpn_suzuki", "Zion Suzuki", "Z. SUZUKI", "japan", "japan", "Japan", Position.GK, 82, 1, 22))
            add(p("jpn_ito", "Hiroki Ito", "H. ITO", "japan", "japan", "Japan", Position.LB, 83, 21, 25, "Left"))
            add(p("jpn_tomiyasu", "Takehiro Tomiyasu", "TOMIYASU", "japan", "japan", "Japan", Position.CB, 85, 16, 26))
            add(p("jpn_itakura", "Ko Itakura", "ITAKURA", "japan", "japan", "Japan", Position.CB, 83, 4, 28))
            add(p("jpn_sugawara", "Yukinari Sugawara", "SUGAWARA", "japan", "japan", "Japan", Position.RB, 82, 2, 24))
            add(p("jpn_endo", "Wataru Endo", "W. ENDO", "japan", "japan", "Japan", Position.DMF, 85, 6, 32))
            add(p("jpn_morita", "Hidemasa Morita", "MORITA", "japan", "japan", "Japan", Position.CMF, 83, 5, 29))
            add(p("jpn_kamada", "Daichi Kamada", "KAMADA", "japan", "japan", "Japan", Position.AMF, 83, 15, 28))
            add(p("jpn_mitoma", "Kaoru Mitoma", "MITOMA", "japan", "japan", "Japan", Position.LWF, 87, 7, 27, form = LiveForm.A))
            add(p("jpn_ueda", "Ayase Ueda", "UEDA", "japan", "japan", "Japan", Position.CF, 82, 9, 26))
            add(p("jpn_kubo", "Takefusa Kubo", "KUBO", "japan", "japan", "Japan", Position.RWF, 87, 20, 23, "Left", form = LiveForm.A))

            // Bangladesh (Full 28-player authentic national squad!)
            add(p("ban_1",  "Mehedi Hasan Srabon",   "SRABON",     "bangladesh", "bangladesh", "Bangladesh", Position.GK,  79, 1,  24, form = LiveForm.A))
            add(p("ban_2",  "Zidane Yousuf",         "ZIDANE Y.",  "bangladesh", "bangladesh", "Bangladesh", Position.LB,  76, 2,  22))
            add(p("ban_3",  "Rahmat Mia",            "RAHMAT",     "bangladesh", "bangladesh", "Bangladesh", Position.RB,  78, 3,  25))
            add(p("ban_4",  "Topu Barman",           "TOPU",       "bangladesh", "bangladesh", "Bangladesh", Position.CB,  81, 4,  30, form = LiveForm.A))
            add(p("ban_5",  "Md Ridoy",              "RIDOY",      "bangladesh", "bangladesh", "Bangladesh", Position.CMF, 78, 5,  23))
            add(p("ban_6",  "Jamal Bhuyan",          "JAMAL",      "bangladesh", "bangladesh", "Bangladesh", Position.CMF, 80, 6,  34, form = LiveForm.A))
            add(p("ban_7",  "Shekh Morsalin",        "MORSALIN",   "bangladesh", "bangladesh", "Bangladesh", Position.RWF, 81, 7,  19, form = LiveForm.A))
            add(p("ban_8",  "Hamza Choudhury",       "HAMZA C.",   "bangladesh", "bangladesh", "Bangladesh", Position.DMF, 85, 8,  27, form = LiveForm.A, owned = true, tier = CardTier.HIGHLIGHT))
            add(p("ban_9",  "Shuki Itofusa",         "ITOFUSA",    "bangladesh", "bangladesh", "Bangladesh", Position.CF,  77, 9,  24))
            add(p("ban_10", "Rakib Hossain",         "RAKIB",      "bangladesh", "bangladesh", "Bangladesh", Position.CF,  81, 10, 26, form = LiveForm.A))
            add(p("ban_11", "Foysal Ahmed Fahim",    "FAHIM",      "bangladesh", "bangladesh", "Bangladesh", Position.LWF, 79, 11, 22))
            add(p("ban_12", "Bishwanath Ghosh",      "BISHWANATH", "bangladesh", "bangladesh", "Bangladesh", Position.RB,  78, 12, 25))
            add(p("ban_13", "Mitul Marma",           "MITUL",      "bangladesh", "bangladesh", "Bangladesh", Position.GK,  78, 13, 21))
            add(p("ban_14", "Tariq Kazi",            "TARIQ KAZI", "bangladesh", "bangladesh", "Bangladesh", Position.CB,  80, 14, 24, form = LiveForm.A))
            add(p("ban_15", "Fahamedul Islam",       "FAHAMEDUL",  "bangladesh", "bangladesh", "Bangladesh", Position.LWF, 80, 15, 20, form = LiveForm.A))
            add(p("ban_16", "Md Sohel Rana",         "MD SOHEL",   "bangladesh", "bangladesh", "Bangladesh", Position.CMF, 77, 16, 27))
            add(p("ban_17", "Sohel Rana",            "SOHEL RANA", "bangladesh", "bangladesh", "Bangladesh", Position.CMF, 79, 17, 29))
            add(p("ban_18", "Sujon Hossain",         "SUJON",      "bangladesh", "bangladesh", "Bangladesh", Position.GK,  75, 18, 28))
            add(p("ban_19", "Zayyan Ahmed",          "ZAYYAN",     "bangladesh", "bangladesh", "Bangladesh", Position.LB,  78, 19, 21))
            add(p("ban_20", "Farhaan Ali Wahid",     "FARHAAN",    "bangladesh", "bangladesh", "Bangladesh", Position.CF,  78, 20, 21))
            add(p("ban_21", "Quazem Shah",           "QUAZEM",     "bangladesh", "bangladesh", "Bangladesh", Position.AMF, 77, 21, 26))
            add(p("ban_22", "Md Saad Uddin",         "SAAD UDDIN", "bangladesh", "bangladesh", "Bangladesh", Position.RB,  79, 22, 26))
            add(p("ban_23", "Shamit Shome",          "SHAMIT",     "bangladesh", "bangladesh", "Bangladesh", Position.CMF, 82, 23, 27, form = LiveForm.A, tier = CardTier.HIGHLIGHT))
            add(p("ban_24", "Abdullah Omar Sajib",   "SAJIB",      "bangladesh", "bangladesh", "Bangladesh", Position.CB,  76, 24, 24))
            add(p("ban_25", "Md Taj Uddin",          "TAJ UDDIN",  "bangladesh", "bangladesh", "Bangladesh", Position.LB,  77, 25, 23))
            add(p("ban_26", "Mahe Khan",             "MAHE KHAN",  "bangladesh", "bangladesh", "Bangladesh", Position.RWF, 76, 26, 22))
            add(p("ban_27", "Mohammad Ibrahim",      "IBRAHIM",    "bangladesh", "bangladesh", "Bangladesh", Position.LWF, 78, 27, 27))
            add(p("ban_28", "Minhazul Karim Shadin", "SHADIN",     "bangladesh", "bangladesh", "Bangladesh", Position.CF,  77, 28, 23))
        }
    }

    /** Default 18-man My Team Dream Squad (11 starters + 7 subs), headlined by 108 OVR Messi! */
    val defaultDreamSquadIds: List<String> = listOf(
        // Starting XI for 4-2-1-3
        "rma_courtois",    // 0 GK
        "acm_theo",        // 1 LB
        "liv_vandijk",     // 2 CB
        "ars_saliba",      // 3 CB
        "liv_trent",       // 4 RB
        "mci_rodri",       // 5 DMF
        "rma_valverde",    // 6 DMF
        "rma_bellingham",  // 7 AMF
        "rma_vinicius",    // 8 LWF
        "rma_mbappe",      // 9 CF
        MESSI_EPIC_ID,     // 10 RWF (108 OVR Epic Messi!)
        // Bench (7)
        "arg_emartinez",
        "bar_araujo",
        "bay_davies",
        "bar_pedri",
        "bar_yamal",
        "mci_haaland",
        "nas_ronaldo"
    )
}
