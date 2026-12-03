package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.FormAColor
import com.example.ui.theme.FormBColor
import com.example.ui.theme.FormCColor
import com.example.ui.theme.FormDColor
import com.example.ui.theme.FormEColor

enum class TeamCategory(val label: String) {
    CLUB("Clubs"),
    NATIONAL("National Teams")
}

enum class KitPattern {
    SOLID,
    VERTICAL_STRIPES,
    HORIZONTAL_HOOPS,
    CENTER_SASH,
    HALF_AND_HALF,
    SHOULDER_STRIPE,
    CHEVRON
}

enum class CrestShape {
    SHIELD,
    CIRCLE,
    CROWN_SHIELD,
    DIAMOND,
    HEXAGON
}

enum class CrestMotif {
    STRIPES,
    CROSS,
    STAR_SUN,
    EAGLE_WINGS,
    CROWN_BALL,
    DIAMOND_CHECK,
    WAVE_CREST,
    TRIDENT
}

data class KitSpec(
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val shortsHex: Long,
    val socksHex: Long,
    val pattern: KitPattern,
    val customJerseyPath: String? = null
) {
    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)
    val accentColor: Color get() = Color(accentHex)
    val shortsColor: Color get() = Color(shortsHex)
    val socksColor: Color get() = Color(socksHex)
}

data class Team(
    val id: String,
    val name: String,
    val shortName: String,
    val category: TeamCategory,
    val leagueOrRegion: String,
    val rating: Int,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val crestShape: CrestShape,
    val crestMotif: CrestMotif,
    val stars: Int = 0,
    val homeKit: KitSpec,
    val awayKit: KitSpec,
    val defaultFormation: FormationType = FormationType.F_4_3_3,
    val defaultPlaystyle: TeamPlaystyle = TeamPlaystyle.POSSESSION_GAME,
    val customLogoPath: String? = null
) {
    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)
    val accentColor: Color get() = Color(accentHex)
}

enum class Position(val code: String, val zone: PositionZone) {
    GK("GK", PositionZone.GOALKEEPER),
    CB("CB", PositionZone.DEFENSE),
    LB("LB", PositionZone.DEFENSE),
    RB("RB", PositionZone.DEFENSE),
    DMF("DMF", PositionZone.MIDFIELD),
    CMF("CMF", PositionZone.MIDFIELD),
    AMF("AMF", PositionZone.MIDFIELD),
    LMF("LMF", PositionZone.MIDFIELD),
    RMF("RMF", PositionZone.MIDFIELD),
    LWF("LWF", PositionZone.ATTACK),
    RWF("RWF", PositionZone.ATTACK),
    SS("SS", PositionZone.ATTACK),
    CF("CF", PositionZone.ATTACK)
}

enum class PositionZone(val colorHex: Long) {
    GOALKEEPER(0xFFFFB300),
    DEFENSE(0xFF29B6F6),
    MIDFIELD(0xFF2EE676),
    ATTACK(0xFFFF4D6D)
}

enum class CardTier(val label: String) {
    STANDARD("Standard"),
    HIGHLIGHT("Highlight"),
    FEATURED("Featured"),
    EPIC_BIG_TIME("EPIC • BIG TIME")
}

enum class LiveForm(val code: String, val multiplier: Float) {
    A("A", 1.07f),
    B("B", 1.03f),
    C("C", 1.00f),
    D("D", 0.96f),
    E("E", 0.92f);

    val color: Color
        get() = when (this) {
            A -> FormAColor
            B -> FormBColor
            C -> FormCColor
            D -> FormDColor
            E -> FormEColor
        }
}

data class PlayerStats(
    val ballControl: Int,
    val dribbling: Int,
    val tightPossession: Int,
    val finishing: Int,
    val curl: Int,
    val balance: Int,
    val offensiveAwareness: Int,
    val lowPass: Int,
    val loftedPass: Int,
    val speed: Int,
    val acceleration: Int,
    val kickingPower: Int,
    val stamina: Int,
    val defensiveAwareness: Int,
    val tackling: Int,
    val gkAwareness: Int
)

data class Player(
    val id: String,
    val name: String,
    val shortName: String,
    val teamId: String,
    val nationalTeamId: String? = null,
    val nationality: String,
    val position: Position,
    val altPositions: List<Position> = emptyList(),
    val ovr: Int,
    val age: Int,
    val preferredFoot: String = "Right",
    val jerseyNumber: Int,
    val cardTier: CardTier = CardTier.STANDARD,
    val liveForm: LiveForm = LiveForm.B,
    val stats: PlayerStats,
    val isOwnedInMyTeam: Boolean = false,
    val isSpecialMessi: Boolean = false,
    val editionTag: String? = null
)

data class FormationSlot(
    val index: Int,
    val role: Position,
    /** Normalized pitch X in [0f..1f] where 0 = own goal line, 1 = opponent goal line */
    val attackX: Float,
    /** Normalized pitch Y in [0f..1f] where 0 = top touchline, 1 = bottom touchline */
    val pitchY: Float
)

enum class FormationType(val displayName: String, val subtitle: String, val slots: List<FormationSlot>) {
    F_4_3_3(
        displayName = "4-3-3",
        subtitle = "Balanced Wing Attack",
        slots = listOf(
            FormationSlot(0, Position.GK, 0.06f, 0.50f),
            FormationSlot(1, Position.LB, 0.24f, 0.14f),
            FormationSlot(2, Position.CB, 0.21f, 0.37f),
            FormationSlot(3, Position.CB, 0.21f, 0.63f),
            FormationSlot(4, Position.RB, 0.24f, 0.86f),
            FormationSlot(5, Position.DMF, 0.40f, 0.50f),
            FormationSlot(6, Position.CMF, 0.52f, 0.28f),
            FormationSlot(7, Position.CMF, 0.52f, 0.72f),
            FormationSlot(8, Position.LWF, 0.77f, 0.17f),
            FormationSlot(9, Position.CF, 0.83f, 0.50f),
            FormationSlot(10, Position.RWF, 0.77f, 0.83f)
        )
    ),
    F_4_2_1_3(
        displayName = "4-2-1-3",
        subtitle = "No. 10 Playmaker",
        slots = listOf(
            FormationSlot(0, Position.GK, 0.06f, 0.50f),
            FormationSlot(1, Position.LB, 0.23f, 0.14f),
            FormationSlot(2, Position.CB, 0.20f, 0.37f),
            FormationSlot(3, Position.CB, 0.20f, 0.63f),
            FormationSlot(4, Position.RB, 0.23f, 0.86f),
            FormationSlot(5, Position.DMF, 0.38f, 0.36f),
            FormationSlot(6, Position.DMF, 0.38f, 0.64f),
            FormationSlot(7, Position.AMF, 0.60f, 0.50f),
            FormationSlot(8, Position.LWF, 0.77f, 0.16f),
            FormationSlot(9, Position.CF, 0.84f, 0.50f),
            FormationSlot(10, Position.RWF, 0.77f, 0.84f)
        )
    ),
    F_4_4_2(
        displayName = "4-4-2",
        subtitle = "Classic Twin Strikers",
        slots = listOf(
            FormationSlot(0, Position.GK, 0.06f, 0.50f),
            FormationSlot(1, Position.LB, 0.24f, 0.14f),
            FormationSlot(2, Position.CB, 0.21f, 0.37f),
            FormationSlot(3, Position.CB, 0.21f, 0.63f),
            FormationSlot(4, Position.RB, 0.24f, 0.86f),
            FormationSlot(5, Position.LMF, 0.52f, 0.14f),
            FormationSlot(6, Position.CMF, 0.47f, 0.38f),
            FormationSlot(7, Position.CMF, 0.47f, 0.62f),
            FormationSlot(8, Position.RMF, 0.52f, 0.86f),
            FormationSlot(9, Position.CF, 0.81f, 0.36f),
            FormationSlot(10, Position.SS, 0.78f, 0.64f)
        )
    ),
    F_3_5_2(
        displayName = "3-5-2",
        subtitle = "Midfield Overload",
        slots = listOf(
            FormationSlot(0, Position.GK, 0.06f, 0.50f),
            FormationSlot(1, Position.CB, 0.21f, 0.24f),
            FormationSlot(2, Position.CB, 0.19f, 0.50f),
            FormationSlot(3, Position.CB, 0.21f, 0.76f),
            FormationSlot(4, Position.LMF, 0.48f, 0.12f),
            FormationSlot(5, Position.DMF, 0.39f, 0.38f),
            FormationSlot(6, Position.DMF, 0.39f, 0.62f),
            FormationSlot(7, Position.RMF, 0.48f, 0.88f),
            FormationSlot(8, Position.AMF, 0.62f, 0.50f),
            FormationSlot(9, Position.CF, 0.82f, 0.36f),
            FormationSlot(10, Position.SS, 0.80f, 0.64f)
        )
    )
}

enum class TeamPlaystyle(
    val displayName: String,
    val description: String,
    val defensiveLineOffset: Float,
    val attackingRunAggression: Float,
    val widthSpread: Float,
    val pressIntensity: Float
) {
    POSSESSION_GAME(
        "Possession Game",
        "Short passing triangles, patient build-up, high defensive line.",
        defensiveLineOffset = 0.07f,
        attackingRunAggression = 0.62f,
        widthSpread = 0.96f,
        pressIntensity = 0.82f
    ),
    QUICK_COUNTER(
        "Quick Counter",
        "Aggressive high press and explosive forward sprints on turnover.",
        defensiveLineOffset = 0.09f,
        attackingRunAggression = 0.95f,
        widthSpread = 0.90f,
        pressIntensity = 0.96f
    ),
    LONG_BALL_COUNTER(
        "Long Ball Counter",
        "Compact deep defensive block launching rapid direct balls behind.",
        defensiveLineOffset = -0.08f,
        attackingRunAggression = 0.90f,
        widthSpread = 0.88f,
        pressIntensity = 0.62f
    ),
    OUT_WIDE(
        "Out Wide",
        "Stretches touchlines with overlapping wingers and early crosses.",
        defensiveLineOffset = 0.02f,
        attackingRunAggression = 0.78f,
        widthSpread = 1.15f,
        pressIntensity = 0.76f
    )
}

enum class ControlType(val label: String) {
    CLASSIC_BUTTONS("Classic Buttons"),
    TOUCH_AND_FLICK("Touch & Flick")
}

enum class CursorChangeMode(val label: String) {
    ASSISTED("Assisted"),
    SEMI_ASSISTED("Semi-Assisted")
}

enum class MatchDifficulty(val label: String, val aiSkill: Float) {
    BEGINNER("Beginner", 0.36f),
    AMATEUR("Amateur", 0.48f),
    REGULAR("Regular", 0.60f),
    PROFESSIONAL("Professional", 0.72f),
    TOP_PLAYER("Top Player", 0.83f),
    SUPERSTAR("Superstar", 0.92f),
    LEGEND("Legend", 1.00f)
}

enum class CameraAngle(
    val label: String,
    val camHeight: Float,
    val camBackDist: Float,
    val fovScale: Float,
    val lateralSkew: Float = 0f
) {
    BROADCAST_PES("Broadcast (PES Classic)", camHeight = 25.5f, camBackDist = 42f, fovScale = 1.18f, lateralSkew = 0.08f),
    DYNAMIC_WIDE("Dynamic Wide", camHeight = 29.0f, camBackDist = 46f, fovScale = 1.06f, lateralSkew = 0.04f),
    CLOSE_ACTION("Close Action / Set-Piece", camHeight = 18.5f, camBackDist = 31f, fovScale = 1.36f, lateralSkew = 0.12f),
    HIGH_TACTICAL("High Tactical", camHeight = 40.0f, camBackDist = 44f, fovScale = 0.90f, lateralSkew = 0.0f)
}

enum class StadiumLighting(val label: String) {
    DAY("Day"),
    AFTERNOON("Afternoon"),
    NIGHT_FLOODLIGHTS("Night Floodlights")
}

enum class CommentaryStyle(
    val label: String,
    val leadName: String,
    val analystName: String,
    val vibeDescription: String,
    val leadPitch: Float,
    val leadRate: Float
) {
    PETER_DRURY(
        label = "Peter Drury Style",
        leadName = "DRURY",
        analystName = "PITCH-SIDE ANALYST",
        vibeDescription = "Poetic, literary & goosebump-inducing calls for big moments.",
        leadPitch = 1.02f,
        leadRate = 1.06f
    ),
    MARTIN_TYLER(
        label = "Martin Tyler Style",
        leadName = "TYLER",
        analystName = "PITCH-SIDE ANALYST",
        vibeDescription = "Iconic calm-to-explosive pacing with classic big-goal build-up.",
        leadPitch = 0.96f,
        leadRate = 1.02f
    ),
    JON_CHAMPION(
        label = "Jon Champion Style",
        leadName = "CHAMPION",
        analystName = "PITCH-SIDE ANALYST",
        vibeDescription = "Energetic, crisp & punchy match calling with sharp tempo.",
        leadPitch = 1.05f,
        leadRate = 1.10f
    ),
    RAY_HUDSON(
        label = "Ray Hudson Style",
        leadName = "HUDSON",
        analystName = "PITCH-SIDE ANALYST",
        vibeDescription = "Wild, passionate & metaphorical similes for pure football magic.",
        leadPitch = 1.12f,
        leadRate = 1.15f
    )
}

enum class GraphicsQuality(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

data class GameSettings(
    val controlType: ControlType = ControlType.CLASSIC_BUTTONS,
    val cursorChange: CursorChangeMode = CursorChangeMode.ASSISTED,
    val buttonOpacity: Float = 0.82f,
    val buttonSize: Float = 1.0f,
    val showDirectionalGuide: Boolean = true,
    val matchDurationMinutes: Int = 5,
    val difficulty: MatchDifficulty = MatchDifficulty.PROFESSIONAL,
    val extraTimeAndPenalties: Boolean = true,
    val stadiumLighting: StadiumLighting = StadiumLighting.NIGHT_FLOODLIGHTS,
    val cameraAngle: CameraAngle = CameraAngle.BROADCAST_PES,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val targetFps: Int = 60,
    val masterVolume: Float = 0.90f,
    val commentaryVolume: Float = 0.90f,
    val crowdVolume: Float = 0.78f,
    val sfxVolume: Float = 0.85f,
    val musicVolume: Float = 0.55f,
    val commentaryStyle: CommentaryStyle = CommentaryStyle.PETER_DRURY,
    val commentaryEnabled: Boolean = true,
    val commentarySubtitlesEnabled: Boolean = true,
    val unlimitedFreeRefill: Boolean = true,
    val liveUpdateEndpoint: String = "https://raw.githubusercontent.com/epitch-community/rosters/main/live_update.json"
)

enum class MatchMode(val label: String, val subtitle: String) {
    EXHIBITION("Exhibition", "Dream Team vs any Club or Nation"),
    CLUB_VS_CLUB("Club vs Club", "Authentic club rivalries & kits"),
    NATIONAL_VS_NATIONAL("National Teams", "International glory & flags"),
    TOURNAMENT_CUP("Tournament Cup", "8-Team Knockout Championship"),
    TRAINING("Free Training", "Practice shooting, curl & skill moves")
}

data class MatchSetup(
    val mode: MatchMode = MatchMode.EXHIBITION,
    val homeTeamId: String = "barcelona",
    val awayTeamId: String = "real_madrid",
    val useMyDreamSquadForHome: Boolean = true,
    val homeUseAwayKit: Boolean = false,
    val awayUseAwayKit: Boolean = false,
    val tournamentMatchIndex: Int = -1
)

data class TournamentFixture(
    val round: Int, // 0 = QF, 1 = SF, 2 = Final
    val slot: Int,
    val homeTeamId: String,
    val awayTeamId: String,
    val homeGoals: Int? = null,
    val awayGoals: Int? = null,
    val winnerTeamId: String? = null
)

data class TournamentState(
    val active: Boolean = false,
    val cupName: String = "ePitch International Champions Cup",
    val userTeamId: String = "argentina",
    val currentRound: Int = 0,
    val fixtures: List<TournamentFixture> = emptyList(),
    val championTeamId: String? = null
)

data class LiveUpdateResult(
    val success: Boolean,
    val sourceLabel: String,
    val updatedPlayersCount: Int,
    val transfersAppliedCount: Int,
    val timestampMillis: Long,
    val message: String
)

enum class AppScreen {
    MAIN_MENU,
    MATCH_HUB,
    GAME_PLAN,
    MY_TEAM,
    CONTRACT_PACKS,
    SETTINGS,
    MATCH_GAMEPLAY
}
