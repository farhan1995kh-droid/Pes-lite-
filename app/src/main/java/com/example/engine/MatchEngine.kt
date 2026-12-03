package com.example.engine

import com.example.audio.MatchAudioEngine
import com.example.audio.MatchCommentaryEvent
import com.example.data.model.CursorChangeMode
import com.example.data.model.FormationType
import com.example.data.model.GameSettings
import com.example.data.model.MatchMode
import com.example.data.model.Player
import com.example.data.model.Position
import com.example.data.model.PositionZone
import com.example.data.model.Team
import com.example.data.model.TeamPlaystyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

const val PITCH_LENGTH = 105f
const val PITCH_WIDTH = 68f
const val GOAL_Y_MIN = 29.5f
const val GOAL_Y_MAX = 38.5f
const val GOAL_HEIGHT = 2.65f
const val GOAL_DEPTH = 2.5f

private const val FIXED_PHYSICS_DT = 1f / 120f
private const val GRAVITY_Z = 16.8f
private const val BALL_BOUNCE_RESTITUTION = 0.62f
private const val POST_RESTITUTION = 0.68f
private const val TURF_ROLL_FRICTION = 2.15f
private const val AIR_DRAG = 0.36f
private const val PLAYER_BODY_RADIUS = 0.62f

enum class MatchPhase {
    KICK_OFF,
    PLAYING,
    SET_PIECE,
    GOAL_CELEBRATION,
    GOAL_REPLAY,
    HALF_TIME,
    EXTRA_TIME_BREAK,
    PENALTY_SHOOTOUT,
    FULL_TIME
}

enum class SetPieceType(val label: String) {
    THROW_IN("THROW-IN"),
    CORNER_KICK("CORNER KICK"),
    GOAL_KICK("GOAL KICK")
}

data class SetPieceState(
    val type: SetPieceType,
    val isHomeTeam: Boolean,
    val spotX: Float,
    val spotY: Float,
    val takerId: String,
    var aiWaitTimer: Float = 0.85f
)

data class PitchPlayer(
    val slotIndex: Int,
    val player: Player,
    val isHome: Boolean,
    val role: Position,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingAngle: Float = if (isHome) 0f else PI.toFloat(),
    var leanAngle: Float = 0f,        // Lateral body bank angle (-1..+1) during cuts/turns
    var sprintLean: Float = 0f,       // Forward athletic torso lean (0..1) coupled to speed/accel
    var speedRatio: Float = 0f,       // Normalized speed / maxSpeed (0..1.25)
    var hipTwist: Float = 0f,         // Rotational hip/shoulder twist (-1..+1) on kicks & cuts
    var mass: Float = 75f,            // Physical weight derived from role & balance
    var balance: Float = 0.82f,       // Normalized 0.45..0.99
    var stamina: Float = 1f,
    var runPhase: Float = 0f,         // Ground-locked stride cycle phase (radians)
    var feintTimer: Float = 0f,
    var feintDir: Float = 1f,
    var feintCooldown: Float = 0f,
    var slideTimer: Float = 0f,
    var slideRecoveryTimer: Float = 0f,
    var tackleCooldown: Float = 0f,
    var kickTimer: Float = 0f,
    var kickPowerVisual: Float = 0f,
    var blockLungeTimer: Float = 0f,
    var trapTimer: Float = 0f,
    var gkDiveTimer: Float = 0f,
    var gkDiveDir: Float = 0f,        // -1 up/left, +1 down/right
    var isMatchingUp: Boolean = false,
    var isDribbling: Boolean = false,
    var isSideShuffling: Boolean = false,
    var isBackpedaling: Boolean = false,
    var dribbleTouchCooldown: Float = 0f,
    var matchGoals: Int = 0,
    var matchAssists: Int = 0,
    var matchSaves: Int = 0,
    var matchKeyPasses: Int = 0,
    var matchRating: Float = if (player.isSpecialMessi) 7.5f else 7.0f
)

data class BallState(
    var x: Float = PITCH_LENGTH / 2f,
    var y: Float = PITCH_WIDTH / 2f,
    var z: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var spin: Float = 0f,            // Magnus lateral curve
    var topSpin: Float = 0f,         // Dipping / knuckleball spin
    var rollAngle: Float = 0f,       // Visual ball rotation
    var ownerId: String? = null,
    var passTargetId: String? = null,
    var passTargetTimer: Float = 0f,
    var lastTouchTeamHome: Boolean = true,
    var lastScorerId: String = "",
    var lastAssisterId: String = "",
    var lastScorerName: String = "",
    var lastScorerIsMessi: Boolean = false,
    var isStunningShot: Boolean = false,
    var isPassInFlight: Boolean = false,
    var trail: ArrayDeque<Triple<Float, Float, Float>> = ArrayDeque()
)

data class TurfParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val isGold: Boolean = false
)

data class ReplayFrame(
    val ballX: Float,
    val ballY: Float,
    val ballZ: Float,
    val isStunning: Boolean,
    val players: List<PlayerFrameSnap>
)

data class PlayerFrameSnap(
    val id: String,
    val isHome: Boolean,
    val number: Int,
    val x: Float,
    val y: Float,
    val facing: Float,
    val leanAngle: Float,
    val sprintLean: Float,
    val speedRatio: Float,
    val hipTwist: Float,
    val isMessi: Boolean,
    val isGk: Boolean,
    val isDribbling: Boolean,
    val isSideShuffling: Boolean,
    val runPhase: Float,
    val kickTimer: Float,
    val slideTimer: Float,
    val gkDiveTimer: Float,
    val gkDiveDir: Float
)

data class PenaltyShootoutState(
    val homeScore: Int = 0,
    val awayScore: Int = 0,
    val round: Int = 1,
    val isUserTurn: Boolean = true,
    val statusText: String = "Choose left, center, or right to strike!",
    val finished: Boolean = false,
    val homeWon: Boolean = false,
    val homeHistory: List<Boolean> = emptyList(),
    val awayHistory: List<Boolean> = emptyList()
)

data class MatchStats(
    val homeShots: Int = 0,
    val awayShots: Int = 0,
    val homeOnTarget: Int = 0,
    val awayOnTarget: Int = 0,
    val homePasses: Int = 0,
    val awayPasses: Int = 0,
    val homePossessionTicks: Int = 1,
    val awayPossessionTicks: Int = 1
) {
    val homePossessionPct: Int
        get() = ((homePossessionTicks.toFloat() / (homePossessionTicks + awayPossessionTicks)) * 100f).toInt().coerceIn(10, 90)
}

data class ManOfTheMatchInfo(
    val playerName: String,
    val teamName: String,
    val positionCode: String,
    val ovr: Int,
    val rating: Float,
    val goals: Int,
    val assists: Int,
    val saves: Int
)

data class MatchHudSnapshot(
    val phase: MatchPhase,
    val matchMinute: Int,
    val matchClockFormatted: String,
    val periodLabel: String,
    val homeGoals: Int,
    val awayGoals: Int,
    val controlledPlayerName: String,
    val controlledPlayerOvr: Int,
    val controlledPlayerStamina: Float,
    val controlledIsMessi: Boolean,
    val controlledFeintReady: Boolean,
    val isUserAttacking: Boolean,
    val isUserSetPiece: Boolean,
    val setPiecePrompt: String?,
    val shotCharge: Float,
    val isStunningCharge: Boolean,
    val bannerTitle: String?,
    val bannerSubtitle: String?,
    val isMessiCelebration: Boolean,
    val subsUsed: Int,
    val stats: MatchStats,
    val penaltyState: PenaltyShootoutState?,
    val manOfTheMatch: ManOfTheMatchInfo? = null
)

/**
 * PES / eFootball-inspired Fixed-Timestep 120Hz Physics & Match Simulation Engine.
 * Features momentum/inertia turn-radius physics, first-touch trapping, 3D ball trajectory
 * with Magnus curl & bounce restitution, hitstop + camera punch, set-pieces (throw-ins,
 * corners, goal kicks), and active off-ball AI runs & defensive shape.
 */
class MatchEngine(
    val homeTeam: Team,
    val awayTeam: Team,
    homeStartingXI: List<Player>,
    val homeBench: MutableList<Player>,
    awayStartingXI: List<Player>,
    var homeFormation: FormationType,
    val awayFormation: FormationType,
    var homePlaystyle: TeamPlaystyle,
    val awayPlaystyle: TeamPlaystyle,
    var settings: GameSettings,
    val mode: MatchMode,
    private val audio: MatchAudioEngine,
    private val onCommentaryEvent: ((MatchCommentaryEvent) -> Unit)? = null
) {
    val players: MutableList<PitchPlayer> = mutableListOf()
    val ball = BallState()
    val particles: MutableList<TurfParticle> = mutableListOf()

    var phase: MatchPhase = MatchPhase.KICK_OFF
        private set
    var setPiece: SetPieceState? = null
        private set

    var homeGoals: Int = 0
        private set
    var awayGoals: Int = 0
        private set

    var elapsedMatchSeconds: Float = 0f
        private set
    private val halfRealSeconds: Float
        get() = (settings.matchDurationMinutes * 60f) / 2f
    private var currentHalf: Int = 1 // 1, 2, 3 (ET1), 4 (ET2)

    var controlledPlayerId: String = ""
        private set
    var nextSwitchCandidateId: String? = null
        private set

    // Damped Camera Focus, Dynamic Penalty-Box Zoom & Impact Punch
    var cameraX: Float = PITCH_LENGTH / 2f
        private set
    var cameraY: Float = PITCH_WIDTH / 2f
        private set
    var cameraZoomDynamic: Float = 1.0f
        private set
    var cameraShakeAmount: Float = 0f
        private set
    var cameraShakeOffsetX: Float = 0f
        private set
    var cameraShakeOffsetY: Float = 0f
        private set

    // Tactile Impact Hitstop (30–50ms freeze frame on heavy / stunning strikes)
    private var hitstopTimer: Float = 0f

    // Fixed-timestep accumulator for identical physics on 60Hz and 120Hz phones
    private var physicsAccumulator: Float = 0f
    private var replaySampleAccum: Float = 0f

    // User live multi-touch input state
    @Volatile var joyX: Float = 0f
    @Volatile var joyY: Float = 0f
    @Volatile var isSprinting: Boolean = false
    @Volatile var isPressing: Boolean = false
    @Volatile var isMatchingUp: Boolean = false
    @Volatile var shotCharge: Float = 0f
    @Volatile var isChargingShot: Boolean = false

    private var phaseTimer: Float = 1.0f
    private var goalBannerTitle: String? = null
    private var goalBannerSubtitle: String? = null
    private var isMessiCelebration: Boolean = false

    // Net Bulge / Ripple State
    var netRippleTimer: Float = 0f
        private set
    var netRippleRightGoal: Boolean = true
        private set
    var netImpactY: Float = PITCH_WIDTH / 2f
        private set

    var subsUsed: Int = 0
        private set
    var stats = MatchStats()
        private set
    var penaltyState: PenaltyShootoutState? = null
        private set

    // Goal Replay Ring Buffer (sampled at 60Hz)
    private val replayBuffer = ArrayDeque<ReplayFrame>(190)
    private var activeReplayFrames: List<ReplayFrame> = emptyList()
    private var replayCursor: Float = 0f
    var currentReplayFrame: ReplayFrame? = null
        private set

    // AI timers & ball protection
    private var aiDecisionTimer: Float = 0f
    private var autoPassPickupLock: Float = 0f
    private var lastKickerId: String? = null
    private var lastKickerLockTimer: Float = 0f
    private var kickOffAnnounced: Boolean = false
    private var staminaWarnCooldown: Float = 0f

    init {
        audio.masterVolume = settings.masterVolume
        audio.sfxVolume = settings.sfxVolume
        audio.crowdVolume = settings.crowdVolume
        spawnTeams(homeStartingXI, awayStartingXI)
        resetForKickOff(homeKickOff = true)
    }

    private fun spawnTeams(homeXI: List<Player>, awayXI: List<Player>) {
        players.clear()
        homeFormation.slots.forEachIndexed { idx, slot ->
            val p = homeXI.getOrElse(idx) { homeXI.first() }
            players.add(createPitchPlayer(idx, p, isHome = true, role = slot.role, slot.attackX, slot.pitchY))
        }
        awayFormation.slots.forEachIndexed { idx, slot ->
            val p = awayXI.getOrElse(idx) { awayXI.first() }
            players.add(createPitchPlayer(idx, p, isHome = false, role = slot.role, slot.attackX, slot.pitchY))
        }
        controlledPlayerId = players.lastOrNull { it.isHome }?.player?.id ?: players.first().player.id
    }

    private fun createPitchPlayer(
        idx: Int,
        p: Player,
        isHome: Boolean,
        role: Position,
        attackX: Float,
        pitchY: Float
    ): PitchPlayer {
        val roleMass = when (role) {
            Position.CB, Position.GK -> 84f
            Position.CF, Position.DMF -> 79f
            Position.LWF, Position.RWF, Position.SS -> if (p.isSpecialMessi) 68f else 71f
            else -> 75f
        }
        return PitchPlayer(
            slotIndex = idx,
            player = p,
            isHome = isHome,
            role = role,
            x = if (isHome) attackX * (PITCH_LENGTH * 0.48f) else PITCH_LENGTH - attackX * (PITCH_LENGTH * 0.48f),
            y = if (isHome) pitchY * PITCH_WIDTH else (1f - pitchY) * PITCH_WIDTH,
            facingAngle = if (isHome) 0f else PI.toFloat(),
            mass = roleMass,
            balance = (p.stats.balance / 100f).coerceIn(0.45f, 0.99f)
        )
    }

    fun resetForKickOff(homeKickOff: Boolean) {
        setPiece = null
        ball.x = PITCH_LENGTH / 2f
        ball.y = PITCH_WIDTH / 2f
        ball.z = 0f
        ball.vx = 0f
        ball.vy = 0f
        ball.vz = 0f
        ball.spin = 0f
        ball.topSpin = 0f
        ball.ownerId = null
        ball.passTargetId = null
        ball.isStunningShot = false
        ball.isPassInFlight = false
        ball.trail.clear()
        particles.clear()

        for (pp in players) {
            val formation = if (pp.isHome) homeFormation else awayFormation
            val slot = formation.slots.getOrElse(pp.slotIndex) { formation.slots.last() }
            if (pp.isHome) {
                pp.x = (slot.attackX * PITCH_LENGTH * 0.56f).coerceAtMost(PITCH_LENGTH / 2f - 2.4f)
                pp.y = slot.pitchY * PITCH_WIDTH
                pp.facingAngle = 0f
            } else {
                pp.x = (PITCH_LENGTH - slot.attackX * PITCH_LENGTH * 0.56f).coerceAtLeast(PITCH_LENGTH / 2f + 2.4f)
                pp.y = (1f - slot.pitchY) * PITCH_WIDTH
                pp.facingAngle = PI.toFloat()
            }
            resetPlayerTransientStates(pp)
        }

        val kicker = players.filter { it.isHome == homeKickOff && it.role != Position.GK }
            .maxByOrNull { if (it.isHome) it.x else -it.x }
        if (kicker != null) {
            kicker.x = if (homeKickOff) PITCH_LENGTH / 2f - 0.65f else PITCH_LENGTH / 2f + 0.65f
            kicker.y = PITCH_WIDTH / 2f
            ball.ownerId = kicker.player.id
            ball.lastTouchTeamHome = homeKickOff
            if (homeKickOff) {
                controlledPlayerId = kicker.player.id
            } else {
                controlledPlayerId = players.filter { it.isHome && it.role != Position.GK }
                    .maxByOrNull { it.x }?.player?.id ?: controlledPlayerId
            }
        }
        phase = MatchPhase.KICK_OFF
        phaseTimer = 0.85f
        goalBannerTitle = if (mode == MatchMode.TRAINING) "FREE TRAINING" else "KICK OFF"
        goalBannerSubtitle = "${homeTeam.shortName} vs ${awayTeam.shortName}"
        isMessiCelebration = false
    }

    private fun resetPlayerTransientStates(pp: PitchPlayer) {
        pp.vx = 0f
        pp.vy = 0f
        pp.leanAngle = 0f
        pp.sprintLean = 0f
        pp.feintTimer = 0f
        pp.slideTimer = 0f
        pp.slideRecoveryTimer = 0f
        pp.kickTimer = 0f
        pp.blockLungeTimer = 0f
        pp.trapTimer = 0f
        pp.gkDiveTimer = 0f
        pp.isMatchingUp = false
    }

    fun applyTactics(formation: FormationType, playstyle: TeamPlaystyle) {
        val changed = homeFormation != formation || homePlaystyle != playstyle
        homeFormation = formation
        homePlaystyle = playstyle
        if (changed) {
            onCommentaryEvent?.invoke(
                MatchCommentaryEvent.TacticalShift(playstyle.displayName, formation.displayName)
            )
        }
    }

    fun makeSubstitution(outSlotIndex: Int, incoming: Player): Boolean {
        if (subsUsed >= 5) return false
        val idx = players.indexOfFirst { it.isHome && it.slotIndex == outSlotIndex }
        if (idx < 0) return false
        val old = players[idx]
        homeBench.removeAll { it.id == incoming.id }
        players[idx] = old.copy(
            player = incoming,
            balance = (incoming.stats.balance / 100f).coerceIn(0.45f, 0.99f),
            stamina = 1f,
            feintTimer = 0f,
            slideTimer = 0f,
            slideRecoveryTimer = 0f
        )
        if (controlledPlayerId == old.player.id) controlledPlayerId = incoming.id
        if (ball.ownerId == old.player.id) ball.ownerId = incoming.id
        subsUsed++
        return true
    }

    fun skipReplay() {
        if (phase == MatchPhase.GOAL_REPLAY || phase == MatchPhase.GOAL_CELEBRATION) {
            currentReplayFrame = null
            resetForKickOff(homeKickOff = !ball.lastTouchTeamHome)
            audio.playWhistle(false)
        }
    }

    fun continueFromBreak() {
        when (phase) {
            MatchPhase.HALF_TIME -> {
                currentHalf = 2
                resetForKickOff(homeKickOff = false)
                audio.playWhistle(false)
            }
            MatchPhase.EXTRA_TIME_BREAK -> {
                currentHalf = 3
                resetForKickOff(homeKickOff = true)
                audio.playWhistle(false)
            }
            else -> Unit
        }
    }

    fun takePenaltyKick(aimLane: Int) {
        val ps = penaltyState ?: return
        if (ps.finished) return
        if (ps.isUserTurn) {
            val gkDive = Random.nextInt(3)
            val scored = (aimLane != gkDive) || Random.nextFloat() < 0.28f
            val newHome = ps.homeScore + if (scored) 1 else 0
            val newHist = ps.homeHistory + scored
            audio.playKick(0.95f, stunning = true)
            if (scored) {
                audio.playNetSwish()
                audio.playGoalRoar(false)
            }
            val aiAim = Random.nextInt(3)
            val userGkDive = Random.nextInt(3)
            val aiScored = (aiAim != userGkDive) && Random.nextFloat() < (0.55f + settings.difficulty.aiSkill * 0.35f)
            val newAway = ps.awayScore + if (aiScored) 1 else 0
            val newAwayHist = ps.awayHistory + aiScored

            val nextRound = ps.round + 1
            val remaining = (5 - ps.round).coerceAtLeast(0)
            val mathematicallyOver = (ps.round >= 5 && newHome != newAway) ||
                (ps.round < 5 && (newHome > newAway + remaining || newAway > newHome + remaining))

            if (mathematicallyOver) {
                penaltyState = ps.copy(
                    homeScore = newHome,
                    awayScore = newAway,
                    homeHistory = newHist,
                    awayHistory = newAwayHist,
                    finished = true,
                    homeWon = newHome > newAway,
                    statusText = if (newHome > newAway) "${homeTeam.shortName} WIN ON PENALTIES ($newHome-$newAway)!" else "${awayTeam.shortName} WIN ON PENALTIES ($newHome-$newAway)"
                )
                phase = MatchPhase.FULL_TIME
                audio.playWhistle(true)
            } else {
                penaltyState = ps.copy(
                    homeScore = newHome,
                    awayScore = newAway,
                    round = nextRound,
                    homeHistory = newHist,
                    awayHistory = newAwayHist,
                    statusText = "${if (scored) "GOAL! " else "SAVED! "}CPU: ${if (aiScored) "Scored" else "Missed!"}"
                )
            }
        }
    }

    // ==================== RESPONSIVE PES / eFOOTBALL CONTROLS ====================

    fun isUserInPossession(): Boolean {
        if (phase == MatchPhase.SET_PIECE) return setPiece?.isHomeTeam == true
        val owner = players.firstOrNull { it.player.id == ball.ownerId }
        return owner?.isHome == true
    }

    fun triggerPass(power: Float = 0.68f) {
        if (phase == MatchPhase.SET_PIECE && setPiece?.isHomeTeam == true) {
            executeSetPiece(lofted = false, power = power)
            return
        }
        if (phase != MatchPhase.PLAYING) return
        val carrier = players.firstOrNull { it.player.id == ball.ownerId && it.isHome } ?: return
        val (nx, ny) = resolveAimVector(carrier)

        val target = findBestPassTarget(carrier, nx, ny, throughBall = false)
        if (target != null) {
            val dx = target.x - carrier.x
            val dy = target.y - carrier.y
            val dist = hypot(dx, dy).coerceAtLeast(0.8f)
            // Realistic distance-scaled ground pass speed so short passes feel crisp & long passes zip
            val passSkill = carrier.player.stats.lowPass / 100f
            val speed = (15.5f + dist * 0.48f + power * 6.5f).coerceIn(17f, 34f) * (0.90f + passSkill * 0.16f)
            val aimAngle = atan2(dy, dx)
            carrier.facingAngle = aimAngle
            kickBall(
                carrier = carrier,
                vx = cos(aimAngle) * speed,
                vy = sin(aimAngle) * speed,
                vz = if (dist > 28f) 2.2f else 0.45f,
                spin = 0f,
                topSpin = 0f,
                stunning = false,
                passTargetId = target.player.id
            )
            controlledPlayerId = target.player.id
        } else {
            val speed = 21f + power * 9f
            kickBall(carrier, nx * speed, ny * speed, vz = 0.5f, spin = 0f, topSpin = 0f, stunning = false, passTargetId = null)
        }
        stats = stats.copy(homePasses = stats.homePasses + 1)
        audio.playKick(0.55f + power * 0.25f, false)
    }

    fun triggerThroughBall(power: Float = 0.82f) {
        if (phase == MatchPhase.SET_PIECE && setPiece?.isHomeTeam == true) {
            executeSetPiece(lofted = true, power = power)
            return
        }
        if (phase != MatchPhase.PLAYING) return
        val carrier = players.firstOrNull { it.player.id == ball.ownerId && it.isHome } ?: return
        val (nx, ny) = resolveAimVector(carrier)

        val target = findBestPassTarget(carrier, nx, ny, throughBall = true)
        val passSkill = carrier.player.stats.loftedPass / 100f
        if (target != null) {
            // Lead runner into open space ahead based on runner velocity & forward lane
            val runnerSpeed = max(6.5f, hypot(target.vx, target.vy))
            val leadTime = (0.72f + power * 0.35f).coerceIn(0.6f, 1.15f)
            val leadX = (target.x + max(6.5f, runnerSpeed * leadTime * 0.92f)).coerceAtMost(PITCH_LENGTH - 5.5f)
            val leadY = (target.y + target.vy * leadTime * 0.55f + ny * 3.5f).coerceIn(4.5f, PITCH_WIDTH - 4.5f)
            val dx = leadX - carrier.x
            val dy = leadY - carrier.y
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            val speed = (18.5f + dist * 0.44f + power * 5f).coerceIn(21f, 36f) * (0.92f + passSkill * 0.14f)
            val loft = if (dist > 22f) 4.6f else 1.25f
            val curve = ((carrier.y - leadY) / 40f).coerceIn(-0.8f, 0.8f) * (carrier.player.stats.curl / 100f)
            carrier.facingAngle = atan2(dy, dx)
            kickBall(
                carrier = carrier,
                vx = (dx / dist) * speed,
                vy = (dy / dist) * speed,
                vz = loft,
                spin = curve,
                topSpin = 0.25f,
                stunning = false,
                passTargetId = target.player.id
            )
            controlledPlayerId = target.player.id
            onCommentaryEvent?.invoke(
                MatchCommentaryEvent.ThroughBall(carrier.player.shortName, target.player.shortName)
            )
        } else {
            val speed = 26f + power * 8f
            kickBall(carrier, nx * speed, ny * speed, vz = 3.2f, spin = 0.2f, topSpin = 0.2f, stunning = false, passTargetId = null)
        }
        stats = stats.copy(homePasses = stats.homePasses + 1)
        audio.playKick(0.80f, false)
    }

    fun startShotCharge() {
        if (phase == MatchPhase.SET_PIECE && setPiece?.isHomeTeam == true) {
            isChargingShot = true
            shotCharge = 0.22f
            return
        }
        if (phase != MatchPhase.PLAYING) return
        if (!isUserInPossession()) return
        isChargingShot = true
        shotCharge = 0.18f
    }

    fun releaseShot() {
        if (!isChargingShot) return
        isChargingShot = false
        val charge = shotCharge.coerceIn(0.18f, 1.0f)
        shotCharge = 0f

        if (phase == MatchPhase.SET_PIECE && setPiece?.isHomeTeam == true) {
            executeSetPiece(lofted = charge > 0.45f, power = charge)
            return
        }
        if (phase != MatchPhase.PLAYING) return
        val carrier = players.firstOrNull { it.player.id == ball.ownerId && it.isHome } ?: return

        val stunning = charge >= 0.72f
        val goalX = PITCH_LENGTH + 1.0f
        // Stick Y places the shot cleanly into top/bottom corner
        val aimOffsetY = (joyY * 4.35f).coerceIn(-4.2f, 4.2f)
        val targetY = (PITCH_WIDTH / 2f + aimOffsetY).coerceIn(GOAL_Y_MIN + 0.35f, GOAL_Y_MAX - 0.35f)

        val dx = goalX - carrier.x
        val dy = targetY - carrier.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)

        val finishFactor = carrier.player.stats.finishing / 100f
        val powerFactor = carrier.player.stats.kickingPower / 100f
        val curlFactor = carrier.player.stats.curl / 100f

        val baseSpeed = (28f + charge * 18.5f) * (0.86f + powerFactor * 0.24f) * if (stunning) 1.16f else 1.0f
        val overchargeErr = if (charge > 0.94f) 0.055f else 0f
        val inaccuracy = ((1f - finishFactor) * 0.14f + overchargeErr) * (Random.nextFloat() * 2f - 1f)
        val baseAngle = atan2(dy, dx) + inaccuracy

        // Realistic Magnus finesse curl (curls inside far post; extra lethal for 99 Curl Messi!)
        val naturalCurlSign = if (carrier.y < PITCH_WIDTH / 2f) 1f else -1f
        val stickCurlBias = if (abs(joyY) > 0.25f) -kotlin.math.sign(joyY) * 0.35f else 0f
        val spin = (naturalCurlSign + stickCurlBias) * curlFactor * (if (stunning) 1.75f else 1.25f) * if (carrier.player.isSpecialMessi) 1.35f else 1f
        // Loft proportional to charge; dipping top-spin keeps stunning rockets under the crossbar!
        val vz = (1.6f + charge * 4.3f + (dist / 45f) * 1.4f).coerceIn(1.4f, 6.8f)
        val topSpin = if (stunning) 2.2f else 0.75f

        carrier.facingAngle = baseAngle
        kickBall(
            carrier = carrier,
            vx = cos(baseAngle) * baseSpeed,
            vy = sin(baseAngle) * baseSpeed,
            vz = vz,
            spin = spin,
            topSpin = topSpin,
            stunning = stunning,
            passTargetId = null
        )

        // Tactile Hitstop (35–48ms) & Camera Punch on strong / Stunning shots!
        if (stunning || charge > 0.58f) {
            hitstopTimer = if (stunning) 0.046f else 0.030f
            triggerCameraPunch(if (stunning) 0.95f else 0.45f)
            spawnTurfSpray(carrier.x, carrier.y, -cos(baseAngle), -sin(baseAngle), count = if (stunning) 9 else 5, isGold = carrier.player.isSpecialMessi)
        }

        stats = stats.copy(homeShots = stats.homeShots + 1)
        if (abs(targetY - PITCH_WIDTH / 2f) < 4.4f) {
            stats = stats.copy(homeOnTarget = stats.homeOnTarget + 1)
        }
        audio.playKick(charge, stunning)
        onCommentaryEvent?.invoke(
            MatchCommentaryEvent.Shot(carrier.player.shortName, stunning, carrier.player.isSpecialMessi)
        )
    }

    fun triggerSkillFeint(directionSign: Float = 0f) {
        if (phase != MatchPhase.PLAYING) return
        val active = players.firstOrNull { it.player.id == controlledPlayerId } ?: return
        if (active.feintTimer > 0f || active.feintCooldown > 0f || active.stamina < 0.06f) return

        val dir = when {
            directionSign != 0f -> kotlin.math.sign(directionSign)
            abs(joyY) > 0.15f -> kotlin.math.sign(joyY)
            else -> if (Random.nextBoolean()) 1f else -1f
        }
        active.feintTimer = 0.36f
        active.feintDir = dir
        active.feintCooldown = if (active.player.isSpecialMessi) 0.70f else 1.05f
        active.stamina = (active.stamina - 0.055f).coerceAtLeast(0.02f)

        // Sharp Double-Touch / Ball Roll lateral cut + acceleration burst
        val cutAngle = active.facingAngle + dir * 0.52f
        val agilityBoost = 0.90f + (active.player.stats.dribbling / 100f) * 0.26f
        val burstSpeed = (if (active.player.isSpecialMessi) 13.8f else 11.4f) * agilityBoost
        active.vx = cos(cutAngle) * burstSpeed
        active.vy = sin(cutAngle) * burstSpeed
        active.facingAngle = cutAngle
        active.leanAngle = dir * 0.95f

        spawnTurfSpray(active.x, active.y, -cos(cutAngle), -sin(cutAngle), count = 5, isGold = active.player.isSpecialMessi)
        audio.playUiTap()
        onCommentaryEvent?.invoke(
            MatchCommentaryEvent.SkillMove(active.player.shortName, active.player.isSpecialMessi)
        )
    }

    fun triggerSwitchPlayer() {
        if (phase != MatchPhase.PLAYING) return
        if (isUserInPossession()) return
        val best = findBestDefensiveSwitchTarget(excludeId = controlledPlayerId)
        if (best != null) {
            controlledPlayerId = best.player.id
            audio.playUiTap()
        }
    }

    fun triggerSlideTackle() {
        if (phase != MatchPhase.PLAYING) return
        if (isUserInPossession()) return
        val active = players.firstOrNull { it.player.id == controlledPlayerId } ?: return
        if (active.slideTimer > 0f || active.slideRecoveryTimer > 0f || active.tackleCooldown > 0f) return

        val aimAngle = if (hypot(joyX, joyY) > 0.25f) {
            atan2(joyY, joyX)
        } else {
            // Lead slightly toward ball's movement vector
            val predX = ball.x + ball.vx * 0.14f
            val predY = ball.y + ball.vy * 0.14f
            atan2(predY - active.y, predX - active.x)
        }
        active.facingAngle = aimAngle
        active.slideTimer = 0.38f
        active.slideRecoveryTimer = 0.42f // Risk/reward recovery frames after slide finishes!
        active.tackleCooldown = 1.05f
        val lungeSpd = 13.6f + (active.player.stats.tackling / 100f) * 2.2f
        active.vx = cos(aimAngle) * lungeSpd
        active.vy = sin(aimAngle) * lungeSpd
        active.stamina = (active.stamina - 0.065f).coerceAtLeast(0.02f)

        spawnTurfSpray(active.x, active.y, -cos(aimAngle), -sin(aimAngle), count = 7)
        audio.playTackle()
    }

    private fun resolveAimVector(carrier: PitchPlayer): Pair<Float, Float> {
        val jMag = hypot(joyX, joyY)
        return if (jMag > 0.16f) {
            (joyX / jMag) to (joyY / jMag)
        } else {
            cos(carrier.facingAngle) to sin(carrier.facingAngle)
        }
    }

    // ==================== FIXED-TIMESTEP 120HZ GAME LOOP ====================

    fun step(rawDt: Float) {
        val clampedDt = rawDt.coerceIn(0.001f, 0.05f)

        // Impact hitstop pauses simulation briefly (30-50ms) while letting camera shake decay for maximum punch
        if (hitstopTimer > 0f) {
            hitstopTimer = (hitstopTimer - clampedDt).coerceAtLeast(0f)
            updateCameraShake(clampedDt)
            return
        }

        physicsAccumulator += clampedDt
        var substeps = 0
        while (physicsAccumulator >= FIXED_PHYSICS_DT && substeps < 8) {
            stepFixed(FIXED_PHYSICS_DT)
            physicsAccumulator -= FIXED_PHYSICS_DT
            substeps++
        }
    }

    private fun stepFixed(dt: Float) {
        if (netRippleTimer > 0f) {
            netRippleTimer = (netRippleTimer - dt).coerceAtLeast(0f)
        }
        updateParticles(dt)
        updateCameraShake(dt)

        when (phase) {
            MatchPhase.KICK_OFF -> {
                phaseTimer -= dt
                updateCamera(dt)
                if (phaseTimer <= 0f) {
                    phase = MatchPhase.PLAYING
                    goalBannerTitle = null
                    goalBannerSubtitle = null
                    audio.playWhistle(false)
                    if (!kickOffAnnounced) {
                        kickOffAnnounced = true
                        onCommentaryEvent?.invoke(MatchCommentaryEvent.KickOff(homeTeam.name, awayTeam.name))
                    }
                }
            }
            MatchPhase.SET_PIECE -> {
                stepSetPiece(dt)
            }
            MatchPhase.PLAYING -> {
                stepPlaying(dt)
            }
            MatchPhase.GOAL_CELEBRATION -> {
                phaseTimer -= dt
                val scorer = players.firstOrNull { it.player.shortName == ball.lastScorerName }
                if (scorer != null) {
                    scorer.x = (scorer.x + cos(scorer.facingAngle) * 4.8f * dt).coerceIn(5f, PITCH_LENGTH - 5f)
                    scorer.y = (scorer.y + sin(scorer.facingAngle) * 4.8f * dt).coerceIn(5f, PITCH_WIDTH - 5f)
                    scorer.runPhase += dt * 15f
                    scorer.sprintLean = 0.65f
                    cameraX += (scorer.x - cameraX) * (dt * 4.2f)
                    cameraY += (scorer.y - cameraY) * (dt * 4.2f)
                    cameraZoomDynamic += (1.16f - cameraZoomDynamic) * (dt * 3f)
                }
                if (phaseTimer <= 0f) {
                    if (activeReplayFrames.size > 20) {
                        phase = MatchPhase.GOAL_REPLAY
                        replayCursor = 0f
                        goalBannerTitle = "INSTANT REPLAY"
                        goalBannerSubtitle = ball.lastScorerName
                    } else {
                        resetForKickOff(homeKickOff = !ball.lastTouchTeamHome)
                    }
                }
            }
            MatchPhase.GOAL_REPLAY -> {
                replayCursor += dt * 32f // 0.53x cinematic slow motion
                val idx = replayCursor.toInt()
                if (idx >= activeReplayFrames.size) {
                    currentReplayFrame = null
                    resetForKickOff(homeKickOff = !ball.lastTouchTeamHome)
                    audio.playWhistle(false)
                } else {
                    val frame = activeReplayFrames[idx]
                    currentReplayFrame = frame
                    cameraX += (frame.ballX - cameraX) * (dt * 6f)
                    cameraY += (frame.ballY - cameraY) * (dt * 6f)
                    cameraZoomDynamic += (1.14f - cameraZoomDynamic) * (dt * 4f)
                }
            }
            MatchPhase.HALF_TIME, MatchPhase.EXTRA_TIME_BREAK, MatchPhase.PENALTY_SHOOTOUT, MatchPhase.FULL_TIME -> {
                updateCamera(dt)
            }
        }
    }

    private fun stepSetPiece(dt: Float) {
        val sp = setPiece ?: run {
            phase = MatchPhase.PLAYING
            return
        }
        val taker = players.firstOrNull { it.player.id == sp.takerId }
        if (taker != null) {
            taker.x = sp.spotX
            taker.y = sp.spotY
            if (sp.isHomeTeam && hypot(joyX, joyY) > 0.15f) {
                taker.facingAngle = atan2(joyY, joyX)
            }
            ball.x = taker.x + cos(taker.facingAngle) * 0.7f
            ball.y = taker.y + sin(taker.facingAngle) * 0.7f
            ball.z = if (sp.type == SetPieceType.THROW_IN) 1.5f else 0f
            ball.vx = 0f
            ball.vy = 0f
            ball.vz = 0f
        }

        if (isChargingShot && sp.isHomeTeam) {
            shotCharge = (shotCharge + dt * 1.15f).coerceAtMost(1f)
            if (shotCharge >= 1f) releaseShot()
        }

        if (!sp.isHomeTeam) {
            sp.aiWaitTimer -= dt
            if (sp.aiWaitTimer <= 0f) {
                executeSetPiece(lofted = sp.type != SetPieceType.THROW_IN, power = 0.78f)
            }
        }
        updateCamera(dt)
    }

    private fun startSetPiece(type: SetPieceType, isHomeTeam: Boolean, spotX: Float, spotY: Float) {
        val clampedX = spotX.coerceIn(1.2f, PITCH_LENGTH - 1.2f)
        val clampedY = spotY.coerceIn(1.2f, PITCH_WIDTH - 1.2f)

        val taker = if (type == SetPieceType.GOAL_KICK) {
            players.firstOrNull { it.isHome == isHomeTeam && it.role == Position.GK }
        } else {
            players.filter { it.isHome == isHomeTeam && it.role != Position.GK }
                .minByOrNull { hypot(it.x - clampedX, it.y - clampedY) }
        } ?: players.first { it.isHome == isHomeTeam }

        for (pp in players) {
            resetPlayerTransientStates(pp)
            if (pp.player.id == taker.player.id) {
                pp.x = clampedX
                pp.y = clampedY
                pp.facingAngle = atan2(PITCH_WIDTH / 2f - clampedY, (if (isHomeTeam) PITCH_LENGTH * 0.68f else PITCH_LENGTH * 0.32f) - clampedX)
            } else {
                // Position supporting teammates & defending markers cleanly around set-piece
                val formation = if (pp.isHome) homeFormation else awayFormation
                val slot = formation.slots.getOrElse(pp.slotIndex) { formation.slots.last() }
                when (type) {
                    SetPieceType.CORNER_KICK -> {
                        val boxX = if (isHomeTeam) PITCH_LENGTH - 11.5f else 11.5f
                        if (pp.role == Position.GK) {
                            pp.x = if (pp.isHome) 3.0f else PITCH_LENGTH - 3.0f
                            pp.y = PITCH_WIDTH / 2f
                        } else if (pp.role.zone == PositionZone.ATTACK || pp.role == Position.CB) {
                            pp.x = (boxX + (Random.nextFloat() - 0.5f) * 8f).coerceIn(6f, PITCH_LENGTH - 6f)
                            pp.y = (PITCH_WIDTH / 2f + (Random.nextFloat() - 0.5f) * 18f).coerceIn(16f, PITCH_WIDTH - 16f)
                        } else {
                            pp.x = if (pp.isHome) slot.attackX * PITCH_LENGTH * 0.72f else PITCH_LENGTH - slot.attackX * PITCH_LENGTH * 0.72f
                            pp.y = slot.pitchY * PITCH_WIDTH
                        }
                    }
                    SetPieceType.GOAL_KICK -> {
                        pp.x = if (pp.isHome) (slot.attackX * PITCH_LENGTH * 0.65f).coerceAtLeast(16f) else (PITCH_LENGTH - slot.attackX * PITCH_LENGTH * 0.65f).coerceAtMost(PITCH_LENGTH - 16f)
                        pp.y = slot.pitchY * PITCH_WIDTH
                        if (pp.role == Position.GK) {
                            pp.x = if (pp.isHome) 4.5f else PITCH_LENGTH - 4.5f
                            pp.y = PITCH_WIDTH / 2f
                        }
                    }
                    SetPieceType.THROW_IN -> {
                        val distToSpot = hypot(pp.x - clampedX, pp.y - clampedY)
                        if (pp.isHome != isHomeTeam && distToSpot < 5.5f) {
                            // Keep opponents respectful distance from throw-in
                            pp.y = if (clampedY < PITCH_WIDTH / 2f) clampedY + 6.5f else clampedY - 6.5f
                        } else if (pp.isHome == isHomeTeam && pp.role != Position.GK && distToSpot > 16f && distToSpot < 32f) {
                            // Offer a short throw option
                            pp.x = (clampedX + (if (isHomeTeam) 7f else -7f)).coerceIn(6f, PITCH_LENGTH - 6f)
                            pp.y = (clampedY + if (clampedY < PITCH_WIDTH / 2f) 8f else -8f).coerceIn(6f, PITCH_WIDTH - 6f)
                        }
                    }
                }
            }
        }

        ball.ownerId = taker.player.id
        ball.passTargetId = null
        ball.isStunningShot = false
        ball.trail.clear()
        ball.x = clampedX
        ball.y = clampedY
        ball.z = if (type == SetPieceType.THROW_IN) 1.5f else 0f

        if (isHomeTeam) {
            controlledPlayerId = taker.player.id
        } else {
            controlledPlayerId = players.filter { it.isHome && it.role != Position.GK }
                .minByOrNull { hypot(it.x - clampedX, it.y - clampedY) }?.player?.id ?: controlledPlayerId
        }

        setPiece = SetPieceState(type, isHomeTeam, clampedX, clampedY, taker.player.id)
        phase = MatchPhase.SET_PIECE
        goalBannerTitle = type.label
        goalBannerSubtitle = if (isHomeTeam) homeTeam.name else awayTeam.name
        audio.playWhistle(false)
        onCommentaryEvent?.invoke(
            MatchCommentaryEvent.SetPiece(type.label, if (isHomeTeam) homeTeam.name else awayTeam.name)
        )
    }

    private fun executeSetPiece(lofted: Boolean, power: Float) {
        val sp = setPiece ?: return
        val taker = players.firstOrNull { it.player.id == sp.takerId } ?: return
        val isHome = sp.isHomeTeam

        val target = players.filter { it.isHome == isHome && it.player.id != taker.player.id && it.role != Position.GK }
            .minByOrNull { mate ->
                when (sp.type) {
                    SetPieceType.CORNER_KICK -> hypot(mate.x - (if (isHome) PITCH_LENGTH - 10f else 10f), mate.y - PITCH_WIDTH / 2f)
                    SetPieceType.GOAL_KICK -> abs(mate.x - PITCH_LENGTH / 2f)
                    SetPieceType.THROW_IN -> hypot(mate.x - taker.x, mate.y - taker.y)
                }
            }

        val tx = target?.x ?: (if (isHome) PITCH_LENGTH * 0.65f else PITCH_LENGTH * 0.35f)
        val ty = target?.y ?: (PITCH_WIDTH / 2f)
        val dx = tx - taker.x
        val dy = ty - taker.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        val angle = atan2(dy, dx)

        val speed = when (sp.type) {
            SetPieceType.THROW_IN -> (13.5f + dist * 0.42f).coerceIn(14f, 22f)
            SetPieceType.CORNER_KICK -> (20f + power * 9f)
            SetPieceType.GOAL_KICK -> (24f + power * 11f)
        }
        val vz = when (sp.type) {
            SetPieceType.THROW_IN -> 2.4f
            SetPieceType.CORNER_KICK -> if (lofted) 6.4f else 2.2f
            SetPieceType.GOAL_KICK -> if (lofted) 6.8f else 1.2f
        }
        val spin = if (sp.type == SetPieceType.CORNER_KICK) {
            (if (sp.spotY < PITCH_WIDTH / 2f) -1.2f else 1.2f) * (taker.player.stats.curl / 100f)
        } else 0f

        taker.facingAngle = angle
        kickBall(taker, cos(angle) * speed, sin(angle) * speed, vz, spin, topSpin = 0.2f, stunning = false, passTargetId = target?.player?.id)
        if (isHome && target != null) controlledPlayerId = target.player.id
        setPiece = null
        phase = MatchPhase.PLAYING
        goalBannerTitle = null
        goalBannerSubtitle = null
        audio.playKick(0.72f, false)
    }

    private fun stepPlaying(dt: Float) {
        if (autoPassPickupLock > 0f) autoPassPickupLock = (autoPassPickupLock - dt).coerceAtLeast(0f)
        if (lastKickerLockTimer > 0f) {
            lastKickerLockTimer = (lastKickerLockTimer - dt).coerceAtLeast(0f)
            if (lastKickerLockTimer <= 0f) lastKickerId = null
        }
        if (ball.passTargetTimer > 0f) {
            ball.passTargetTimer = (ball.passTargetTimer - dt).coerceAtLeast(0f)
            if (ball.passTargetTimer <= 0f) ball.passTargetId = null
        }

        if (staminaWarnCooldown > 0f) {
            staminaWarnCooldown = (staminaWarnCooldown - dt).coerceAtLeast(0f)
        }

        // Dynamic Camp Nou crowd excitement swells in the final third, penalty boxes, and during shot charge
        val boxProximity = when {
            ball.x > PITCH_LENGTH - 24f -> ((ball.x - (PITCH_LENGTH - 24f)) / 24f).coerceIn(0f, 1f)
            ball.x < 24f -> ((24f - ball.x) / 24f).coerceIn(0f, 1f)
            else -> 0.14f
        }
        val lateDramaBonus = if (getDisplayMinute() >= 78 && abs(homeGoals - awayGoals) <= 1) 0.22f else 0f
        val tension = (0.16f + boxProximity * 0.62f + shotCharge * 0.28f + lateDramaBonus).coerceIn(0f, 1f)
        audio.updateMatchTension(tension)

        // Match clock (skip in Training)
        if (mode != MatchMode.TRAINING) {
            elapsedMatchSeconds += dt
            checkPeriodTransition()
            if (phase != MatchPhase.PLAYING) return
        }

        // Shot charge gauge accumulation
        if (isChargingShot) {
            shotCharge = (shotCharge + dt * 1.18f).coerceAtMost(1f)
            if (shotCharge >= 1f) {
                releaseShot()
            }
        }

        // Possession tracking
        val owner = players.firstOrNull { it.player.id == ball.ownerId }
        if (owner != null) {
            stats = if (owner.isHome) {
                stats.copy(homePossessionTicks = stats.homePossessionTicks + 1)
            } else {
                stats.copy(awayPossessionTicks = stats.awayPossessionTicks + 1)
            }
        }

        // Compute best defensive next-switch candidate & auto-switch if Assisted
        if (!isUserInPossession()) {
            val bestDef = findBestDefensiveSwitchTarget(excludeId = controlledPlayerId)
            nextSwitchCandidateId = bestDef?.player?.id
            if (settings.cursorChange == CursorChangeMode.ASSISTED && bestDef != null) {
                val cur = players.firstOrNull { it.player.id == controlledPlayerId }
                if (cur != null) {
                    val dCur = hypot(cur.x - ball.x, cur.y - ball.y)
                    val dBest = hypot(bestDef.x - ball.x, bestDef.y - ball.y)
                    if (dBest + 3.8f < dCur && cur.slideTimer <= 0f) {
                        controlledPlayerId = bestDef.player.id
                    }
                }
            }
        } else {
            nextSwitchCandidateId = null
        }

        // AI decision cadence
        aiDecisionTimer -= dt
        val shouldAiAct = aiDecisionTimer <= 0f
        if (shouldAiAct) {
            aiDecisionTimer = (0.30f - settings.difficulty.aiSkill * 0.14f).coerceAtLeast(0.13f)
        }

        // Update all 22 player physics bodies
        for (pp in players) {
            tickPlayerTimers(pp, dt)
            if (pp.isHome && pp.player.id == controlledPlayerId) {
                updateUserControlledPlayer(pp, dt)
            } else {
                updateAiPlayer(pp, dt, shouldAiAct)
            }

            // Integrate velocity -> position
            pp.x = (pp.x + pp.vx * dt).coerceIn(0.8f, PITCH_LENGTH - 0.8f)
            pp.y = (pp.y + pp.vy * dt).coerceIn(0.8f, PITCH_WIDTH - 0.8f)

            // Velocity-coupled athletic locomotion telemetry (zero skating / zero cartoon bounce)
            val speed = hypot(pp.vx, pp.vy)
            val refMaxSpeed = (6.6f + (pp.player.stats.speed / 100f) * 3.7f) * 1.15f
            val ratio = (speed / refMaxSpeed).coerceIn(0f, 1.25f)
            pp.speedRatio += (ratio - pp.speedRatio) * (dt * 12f).coerceAtMost(1f)
            pp.isDribbling = ball.ownerId == pp.player.id
            pp.sprintLean += (ratio.coerceIn(0f, 1f) - pp.sprintLean) * (dt * 9.5f).coerceAtMost(1f)

            // Detect side-shuffle / backpedal footwork when squaring up to ball (Match-Up or GK)
            if (speed > 0.45f) {
                val moveAngle = atan2(pp.vy, pp.vx)
                val relMove = abs(normalizeAngle(moveAngle - pp.facingAngle))
                pp.isBackpedaling = relMove > 2.20f
                pp.isSideShuffling = (pp.isMatchingUp || pp.role == Position.GK) && relMove in 0.70f..2.20f

                // Ground-locked stride advancement: phase increments strictly by distance / realistic stride length
                val strideMeters = when {
                    pp.isSideShuffling || pp.isBackpedaling -> 1.05f
                    pp.isDribbling -> 1.28f + ratio * 0.34f
                    else -> 1.48f + ratio * 0.76f
                }
                val dirSign = if (pp.isBackpedaling) -1f else 1f
                pp.runPhase += dirSign * (speed * dt / strideMeters) * (2f * PI.toFloat())
            } else {
                pp.isBackpedaling = false
                pp.isSideShuffling = false
                // Smoothly settle feet into a planted athletic stance when stationary
                val twoPi = (2.0 * PI).toFloat()
                val mod = ((pp.runPhase % twoPi) + twoPi) % twoPi
                val nearestRest = if (mod < PI) 0f else twoPi
                pp.runPhase += (nearestRest - mod) * (dt * 8f).coerceAtMost(1f)
            }
            // Decay hip twist smoothly after kicks/cuts
            pp.hipTwist *= (1f - dt * 6.5f).coerceAtLeast(0f)
        }

        // Body-to-body physical separation using player mass & balance
        resolvePlayerCollisions()

        // 3D Ball physics, first-touch trapping, tackles & out-of-bounds set pieces
        updateBallAndCollisions(dt)

        // Sample Replay Ring Buffer at ~60Hz
        replaySampleAccum += dt
        if (replaySampleAccum >= 1f / 60f) {
            replaySampleAccum -= 1f / 60f
            recordReplayFrame()
        }

        // Pitch-side analyst notices heavy legs when controlled player stamina drops low
        if (staminaWarnCooldown <= 0f) {
            val ctrl = players.firstOrNull { it.player.id == controlledPlayerId }
            if (ctrl != null && ctrl.stamina < 0.24f) {
                staminaWarnCooldown = 32f
                onCommentaryEvent?.invoke(MatchCommentaryEvent.StaminaDrop(ctrl.player.shortName))
            }
        }

        // Smooth damped camera + penalty-box zoom
        updateCamera(dt)
    }

    private fun tickPlayerTimers(pp: PitchPlayer, dt: Float) {
        if (pp.feintTimer > 0f) pp.feintTimer = (pp.feintTimer - dt).coerceAtLeast(0f)
        if (pp.feintCooldown > 0f) pp.feintCooldown = (pp.feintCooldown - dt).coerceAtLeast(0f)
        if (pp.tackleCooldown > 0f) pp.tackleCooldown = (pp.tackleCooldown - dt).coerceAtLeast(0f)
        if (pp.kickTimer > 0f) pp.kickTimer = (pp.kickTimer - dt).coerceAtLeast(0f)
        if (pp.blockLungeTimer > 0f) pp.blockLungeTimer = (pp.blockLungeTimer - dt).coerceAtLeast(0f)
        if (pp.trapTimer > 0f) pp.trapTimer = (pp.trapTimer - dt).coerceAtLeast(0f)
        if (pp.gkDiveTimer > 0f) pp.gkDiveTimer = (pp.gkDiveTimer - dt).coerceAtLeast(0f)
        if (pp.dribbleTouchCooldown > 0f) pp.dribbleTouchCooldown = (pp.dribbleTouchCooldown - dt).coerceAtLeast(0f)

        if (pp.slideTimer > 0f) {
            pp.slideTimer = (pp.slideTimer - dt).coerceAtLeast(0f)
        } else if (pp.slideRecoveryTimer > 0f) {
            pp.slideRecoveryTimer = (pp.slideRecoveryTimer - dt).coerceAtLeast(0f)
        }
        pp.isMatchingUp = false
    }

    /**
     * Real PES/eFootball player physics: acceleration, velocity inertia, and speed-dependent turn rate.
     */
    private fun steerPlayerPhysics(
        pp: PitchPlayer,
        desiredDirX: Float,
        desiredDirY: Float,
        inputMag: Float,
        maxSpeed: Float,
        sprinting: Boolean,
        dt: Float
    ) {
        val currentSpeed = hypot(pp.vx, pp.vy)
        val accelStat = pp.player.stats.acceleration / 100f
        val balanceStat = pp.balance

        if (inputMag > 0.08f) {
            val targetAngle = atan2(desiredDirY, desiredDirX)
            val angleDiff = normalizeAngle(targetAngle - pp.facingAngle)

            // Speed-dependent turn radius: sprinting at top speed widens turning arc & requires braking before sharp cuts
            val speedRatio = (currentSpeed / 11.5f).coerceIn(0f, 1.15f)
            val baseTurnRate = (6.4f + balanceStat * 4.8f) * if (pp.player.isSpecialMessi) 1.24f else 1f
            val turnPenalty = if (sprinting) (1f - speedRatio * 0.60f) else (1f - speedRatio * 0.28f)
            val effectiveTurnRate = (baseTurnRate * turnPenalty.coerceIn(0.28f, 1f))
            val maxDelta = effectiveTurnRate * dt
            val appliedDelta = angleDiff.coerceIn(-maxDelta, maxDelta)
            pp.facingAngle = normalizeAngle(pp.facingAngle + appliedDelta)

            // Body lean & hip counter-twist bank organically into the turn
            val desiredLean = (angleDiff / 1.4f).coerceIn(-1f, 1f) * (0.35f + speedRatio * 0.65f)
            pp.leanAngle += (desiredLean - pp.leanAngle) * (dt * 9.5f).coerceAtMost(1f)
            if (abs(angleDiff) > 0.35f) {
                pp.hipTwist = (pp.hipTwist + (angleDiff.coerceIn(-1f, 1f) * dt * 4f)).coerceIn(-0.6f, 0.6f)
            }

            // Sharp direction changes (>70 deg) plant the outside foot and brake momentum naturally (no 180-deg skating!)
            val absDiff = abs(angleDiff)
            val sharpTurnBrake = when {
                absDiff > 1.35f -> (1f - (absDiff / PI.toFloat()) * if (sprinting) 0.58f else 0.36f).coerceIn(0.22f, 1f)
                else -> 1f - (absDiff / PI.toFloat()).coerceIn(0f, 1f) * if (sprinting) 0.34f else 0.16f
            }
            val targetSpeed = maxSpeed * inputMag * sharpTurnBrake
            val targetVx = cos(pp.facingAngle) * targetSpeed
            val targetVy = sin(pp.facingAngle) * targetSpeed

            val accelRate = (13.0f + accelStat * 14.0f) * if (sprinting) 1.04f else 1.16f
            val dvx = targetVx - pp.vx
            val dvy = targetVy - pp.vy
            val dvMag = hypot(dvx, dvy)
            val maxDv = accelRate * dt
            if (dvMag > maxDv && dvMag > 0.001f) {
                pp.vx += (dvx / dvMag) * maxDv
                pp.vy += (dvy / dvMag) * maxDv
            } else {
                pp.vx = targetVx
                pp.vy = targetVy
            }
        } else {
            // Natural turf braking inertia (not instant stop!)
            val decel = (18f + balanceStat * 7f) * dt
            if (currentSpeed > decel && currentSpeed > 0.01f) {
                val ratio = (currentSpeed - decel) / currentSpeed
                pp.vx *= ratio
                pp.vy *= ratio
            } else {
                pp.vx = 0f
                pp.vy = 0f
            }
            pp.leanAngle *= (1f - dt * 10f).coerceAtLeast(0f)
        }
    }

    private fun updateUserControlledPlayer(pp: PitchPlayer, dt: Float) {
        if (pp.slideTimer > 0f) {
            // Turf friction slows the slide naturally
            pp.vx *= (1f - dt * 2.4f).coerceAtLeast(0f)
            pp.vy *= (1f - dt * 2.4f).coerceAtLeast(0f)
            return
        }
        if (pp.slideRecoveryTimer > 0f) {
            // Brief getting-up recovery frames if slide missed
            pp.vx *= (1f - dt * 6f).coerceAtLeast(0f)
            pp.vy *= (1f - dt * 6f).coerceAtLeast(0f)
            return
        }
        if (pp.feintTimer > 0f) {
            pp.vx *= (1f - dt * 1.4f).coerceAtLeast(0f)
            pp.vy *= (1f - dt * 1.4f).coerceAtLeast(0f)
            return
        }

        val hasBall = ball.ownerId == pp.player.id
        val formMult = pp.player.liveForm.multiplier
        val basePace = (6.6f + (pp.player.stats.speed / 100f) * 3.7f) * formMult * if (pp.player.isSpecialMessi) 1.08f else 1f
        val dribblePenalty = if (hasBall) 0.89f + (pp.player.stats.dribbling / 1000f) else 1.0f
        val staminaMult = 0.72f + 0.28f * pp.stamina

        val joyMag = hypot(joyX, joyY).coerceAtMost(1f)

        // Come-to-ball assist when this player is the active pass receiver and user isn't pulling away!
        if (!hasBall && ball.ownerId == null && ball.passTargetId == pp.player.id && joyMag < 0.25f) {
            val dx = ball.x - pp.x
            val dy = ball.y - pp.y
            val dist = hypot(dx, dy)
            if (dist > 0.7f && dist < 18f) {
                steerPlayerPhysics(pp, dx / dist, dy / dist, 0.85f, basePace * 1.05f * staminaMult, sprinting = false, dt = dt)
                return
            }
        }

        if (!hasBall && isPressing) {
            // Smart pursuit angle toward ball's short-term predicted position
            val predX = (ball.x + ball.vx * 0.20f).coerceIn(1f, PITCH_LENGTH - 1f)
            val predY = (ball.y + ball.vy * 0.20f).coerceIn(1f, PITCH_WIDTH - 1f)
            val dx = predX - pp.x
            val dy = predY - pp.y
            val dist = hypot(dx, dy).coerceAtLeast(0.1f)
            val pressSpeed = basePace * 1.18f * staminaMult
            steerPlayerPhysics(pp, dx / dist, dy / dist, 1.0f, pressSpeed, sprinting = true, dt = dt)
            pp.stamina = (pp.stamina - dt * 0.030f).coerceAtLeast(0.05f)
        } else if (!hasBall && isMatchingUp) {
            // Match-Up: square body toward the ball/passing lane while jockeying smoothly with stick!
            pp.isMatchingUp = true
            val jockeySpeed = basePace * 0.82f * staminaMult
            if (joyMag > 0.08f) {
                val desiredVx = (joyX / joyMag) * jockeySpeed * joyMag
                val desiredVy = (joyY / joyMag) * jockeySpeed * joyMag
                pp.vx += (desiredVx - pp.vx) * (dt * 11f).coerceAtMost(1f)
                pp.vy += (desiredVy - pp.vy) * (dt * 11f).coerceAtMost(1f)
            } else {
                // Auto-position slightly goal-side of ball carrier
                val goalSideX = (ball.x - 2.6f).coerceAtLeast(6f)
                val goalSideY = ball.y + (PITCH_WIDTH / 2f - ball.y) * 0.12f
                val dx = goalSideX - pp.x
                val dy = goalSideY - pp.y
                val d = hypot(dx, dy)
                if (d > 0.7f) {
                    pp.vx += ((dx / d) * jockeySpeed * 0.85f - pp.vx) * (dt * 8f).coerceAtMost(1f)
                    pp.vy += ((dy / d) * jockeySpeed * 0.85f - pp.vy) * (dt * 8f).coerceAtMost(1f)
                } else {
                    pp.vx *= (1f - dt * 10f).coerceAtLeast(0f)
                    pp.vy *= (1f - dt * 10f).coerceAtLeast(0f)
                }
            }
            pp.facingAngle = atan2(ball.y - pp.y, ball.x - pp.x)
            pp.stamina = (pp.stamina - dt * 0.010f).coerceAtLeast(0.05f)
        } else if (joyMag > 0.08f) {
            val sprintActive = isSprinting && pp.stamina > 0.07f
            val sprintMult = if (sprintActive) 1.29f else 1.0f
            val maxSpeed = basePace * dribblePenalty * sprintMult * staminaMult
            steerPlayerPhysics(pp, joyX / joyMag, joyY / joyMag, joyMag, maxSpeed, sprinting = sprintActive, dt = dt)
            if (sprintActive) {
                val drain = 0.034f * (1.28f - pp.player.stats.stamina / 145f)
                pp.stamina = (pp.stamina - dt * drain).coerceAtLeast(0.04f)
            } else {
                pp.stamina = (pp.stamina + dt * 0.016f).coerceAtMost(1f)
            }
        } else {
            steerPlayerPhysics(pp, 0f, 0f, 0f, basePace, sprinting = false, dt = dt)
            pp.stamina = (pp.stamina + dt * 0.028f).coerceAtMost(1f)
        }
    }

    private fun updateAiPlayer(pp: PitchPlayer, dt: Float, shouldAiAct: Boolean) {
        if (pp.slideTimer > 0f) {
            pp.vx *= (1f - dt * 2.5f).coerceAtLeast(0f)
            pp.vy *= (1f - dt * 2.5f).coerceAtLeast(0f)
            return
        }
        if (pp.slideRecoveryTimer > 0f || pp.gkDiveTimer > 0f) {
            pp.vx *= (1f - dt * 3.5f).coerceAtLeast(0f)
            pp.vy *= (1f - dt * 3.5f).coerceAtLeast(0f)
            return
        }

        val isOwner = ball.ownerId == pp.player.id
        val formation = if (pp.isHome) homeFormation else awayFormation
        val playstyle = if (pp.isHome) homePlaystyle else awayPlaystyle
        val slot = formation.slots.getOrElse(pp.slotIndex) { formation.slots.last() }

        if (mode == MatchMode.TRAINING && !pp.isHome && pp.role != Position.GK) {
            pp.vx *= (1f - dt * 6f).coerceAtLeast(0f)
            pp.vy *= (1f - dt * 6f).coerceAtLeast(0f)
            return
        }

        if (pp.role == Position.GK) {
            updateGoalkeeperAi(pp, dt, isOwner, shouldAiAct)
            return
        }

        val ownerPlayer = players.firstOrNull { it.player.id == ball.ownerId }
        val teamHasBall = ownerPlayer?.isHome == pp.isHome
        val formMult = pp.player.liveForm.multiplier
        val skillScale = if (pp.isHome) 0.96f else (0.64f + settings.difficulty.aiSkill * 0.42f)
        val maxSpeed = (6.3f + (pp.player.stats.speed / 100f) * 3.5f) * formMult * skillScale * (0.76f + 0.24f * pp.stamina)

        // 1. Incoming pass receiver actively runs onto the ball!
        if (ball.ownerId == null && ball.passTargetId == pp.player.id) {
            val predX = (ball.x + ball.vx * 0.18f).coerceIn(2f, PITCH_LENGTH - 2f)
            val predY = (ball.y + ball.vy * 0.18f).coerceIn(2f, PITCH_WIDTH - 2f)
            moveAiToward(pp, predX, predY, maxSpeed * 1.12f, sprinting = true, dt = dt)
            return
        }

        // 2. Away AI Ball Carrier decision-making (Shoot, Pass, Through Ball, Dribble)
        if (isOwner && !pp.isHome) {
            val goalX = 0f
            val goalY = PITCH_WIDTH / 2f
            val distToGoal = hypot(pp.x - goalX, pp.y - goalY)

            if (shouldAiAct && distToGoal < 25f && Random.nextFloat() < (0.36f + settings.difficulty.aiSkill * 0.48f)) {
                val targetY = PITCH_WIDTH / 2f + (Random.nextFloat() * 7.8f - 3.9f)
                val angle = atan2(targetY - pp.y, -1f - pp.x)
                val shotSpd = 28f + settings.difficulty.aiSkill * 15f
                val stunning = settings.difficulty.aiSkill > 0.84f && distToGoal > 16f
                pp.facingAngle = angle
                kickBall(
                    carrier = pp,
                    vx = cos(angle) * shotSpd,
                    vy = sin(angle) * shotSpd,
                    vz = 2.6f + Random.nextFloat() * 2.2f,
                    spin = (Random.nextFloat() * 2f - 1f) * 1.1f,
                    topSpin = 0.8f,
                    stunning = stunning,
                    passTargetId = null
                )
                stats = stats.copy(awayShots = stats.awayShots + 1)
                if (abs(targetY - PITCH_WIDTH / 2f) < 4.3f) {
                    stats = stats.copy(awayOnTarget = stats.awayOnTarget + 1)
                }
                audio.playKick(0.85f, stunning)
                onCommentaryEvent?.invoke(
                    MatchCommentaryEvent.Shot(pp.player.shortName, stunning, pp.player.isSpecialMessi)
                )
                return
            }

            val nearestPress = players.filter { it.isHome }
                .minOfOrNull { hypot(it.x - pp.x, it.y - pp.y) } ?: 99f
            if (shouldAiAct && (nearestPress < 6.8f || Random.nextFloat() < 0.28f)) {
                val mate = players.filter { !it.isHome && it.player.id != pp.player.id && it.role != Position.GK }
                    .filter { it.x < pp.x + 12f }
                    .minByOrNull { it.x * 0.7f + abs(it.y - pp.y) * 0.35f }
                if (mate != null) {
                    val isThrough = mate.x < pp.x - 4f && Random.nextFloat() < 0.35f
                    val tx = if (isThrough) (mate.x - 6.5f).coerceAtLeast(6f) else mate.x
                    val ty = mate.y
                    val dx = tx - pp.x
                    val dy = ty - pp.y
                    val d = hypot(dx, dy).coerceAtLeast(1f)
                    val passSpd = (18f + d * 0.42f + settings.difficulty.aiSkill * 4f).coerceIn(19f, 33f)
                    pp.facingAngle = atan2(dy, dx)
                    kickBall(pp, (dx / d) * passSpd, (dy / d) * passSpd, vz = if (isThrough) 2.2f else 0.5f, spin = 0f, topSpin = 0f, stunning = false, passTargetId = mate.player.id)
                    stats = stats.copy(awayPasses = stats.awayPasses + 1)
                    audio.playKick(0.62f, false)
                    return
                }
            }

            // Intelligent evasive dribble toward goal
            val goalTargetX = 7.5f
            val evadeY = PITCH_WIDTH / 2f + sin(elapsedMatchSeconds * 1.4f + pp.slotIndex) * 12f
            moveAiToward(pp, goalTargetX, evadeY, maxSpeed * 0.94f, sprinting = distToGoal > 18f, dt = dt)
            return
        }

        // 3. Smart Off-Ball Positioning (Zero Statues!)
        val ballProgress = if (pp.isHome) ball.x / PITCH_LENGTH else (PITCH_LENGTH - ball.x) / PITCH_LENGTH
        val baseXNorm = slot.attackX
        val shift = when {
            teamHasBall -> (ballProgress - 0.34f) * 0.42f + playstyle.attackingRunAggression * 0.13f
            else -> (ballProgress - 0.54f) * 0.38f + playstyle.defensiveLineOffset
        }

        // Alive breathing micro-weave so off-ball players constantly adjust angles & check shoulders
        val weaveX = cos(elapsedMatchSeconds * 1.3f + pp.slotIndex * 1.7f) * 1.4f
        val weaveY = sin(elapsedMatchSeconds * 1.5f + pp.slotIndex * 2.1f) * 1.8f

        val widthFactor = playstyle.widthSpread
        val centeredY = (slot.pitchY - 0.5f) * widthFactor + 0.5f
        val ballPullY = ((ball.y / PITCH_WIDTH) - 0.5f) * 0.28f

        var targetX = if (pp.isHome) {
            (baseXNorm + shift).coerceIn(0.10f, 0.93f) * PITCH_LENGTH + weaveX
        } else {
            (1f - (baseXNorm + shift).coerceIn(0.10f, 0.93f)) * PITCH_LENGTH + weaveX
        }
        var targetY = ((if (pp.isHome) centeredY else (1f - centeredY)) + ballPullY).coerceIn(0.06f, 0.94f) * PITCH_WIDTH + weaveY

        if (teamHasBall && ownerPlayer != null) {
            val distToCarrier = hypot(pp.x - ownerPlayer.x, pp.y - ownerPlayer.y)
            when (pp.role.zone) {
                PositionZone.ATTACK -> {
                    // Attackers surge into channels ahead of the backline OR check back to offer a triangle!
                    val oppBacklineX = players.filter { it.isHome != pp.isHome && it.role.zone == PositionZone.DEFENSE }
                        .map { it.x }
                        .let { list -> if (pp.isHome) list.maxOrNull() ?: 80f else list.minOrNull() ?: 25f }
                    val inSupportRange = distToCarrier in 10f..26f
                    if (inSupportRange && (pp.slotIndex % 2 == 0)) {
                        // Burst in behind defensive line!
                        targetX = if (pp.isHome) {
                            (oppBacklineX + 4.5f).coerceAtMost(PITCH_LENGTH - 6f)
                        } else {
                            (oppBacklineX - 4.5f).coerceAtLeast(6f)
                        }
                    } else if (distToCarrier > 26f) {
                        // Check back toward ball carrier to create passing lane
                        targetX = ownerPlayer.x + if (pp.isHome) 13f else -13f
                    }
                }
                PositionZone.MIDFIELD -> {
                    // Midfielders create dynamic passing triangles around the carrier & join late attacks
                    if (distToCarrier < 24f && distToCarrier > 7f) {
                        val lateralSign = if (pp.y >= ownerPlayer.y) 1f else -1f
                        targetX = (ownerPlayer.x + if (pp.isHome) 7.5f else -7.5f).coerceIn(10f, PITCH_LENGTH - 10f)
                        targetY = (ownerPlayer.y + lateralSign * 11f).coerceIn(7f, PITCH_WIDTH - 7f)
                    }
                }
                PositionZone.DEFENSE -> {
                    // Fullbacks overlap on Out Wide playstyle!
                    if (playstyle == TeamPlaystyle.OUT_WIDE && (pp.role == Position.LB || pp.role == Position.RB)) {
                        targetX = if (pp.isHome) (targetX + 12f).coerceAtMost(PITCH_LENGTH - 16f) else (targetX - 12f).coerceAtLeast(16f)
                    }
                }
                PositionZone.GOALKEEPER -> Unit
            }
        } else {
            // Defending: compact backline, track dangerous runners, and press ball with closest defender
            val closestOnTeam = players.filter { it.isHome == pp.isHome && it.role != Position.GK }
                .minByOrNull { hypot(it.x - ball.x, it.y - ball.y) }
            if (closestOnTeam?.player?.id == pp.player.id) {
                val pressRange = 19f + playstyle.pressIntensity * 16f
                if (hypot(pp.x - ball.x, pp.y - ball.y) < pressRange) {
                    targetX = ball.x + ball.vx * 0.14f
                    targetY = ball.y + ball.vy * 0.14f
                    pp.isMatchingUp = hypot(pp.x - ball.x, pp.y - ball.y) < 5.5f
                }
            } else if (pp.role.zone == PositionZone.DEFENSE) {
                // Defenders stay goal-side & track nearest opposing forward
                val threat = players.filter { it.isHome != pp.isHome && it.role.zone == PositionZone.ATTACK }
                    .minByOrNull { hypot(it.x - pp.x, it.y - pp.y) }
                if (threat != null && hypot(threat.x - pp.x, threat.y - pp.y) < 13f) {
                    targetX = threat.x + if (pp.isHome) -3.2f else 3.2f
                    targetY = threat.y * 0.65f + (PITCH_WIDTH / 2f) * 0.35f
                }
            }
        }

        val distToTarget = hypot(targetX - pp.x, targetY - pp.y)
        moveAiToward(pp, targetX.coerceIn(3f, PITCH_LENGTH - 3f), targetY.coerceIn(3f, PITCH_WIDTH - 3f), maxSpeed, sprinting = distToTarget > 9f, dt = dt)
    }

    private fun updateGoalkeeperAi(gk: PitchPlayer, dt: Float, isOwner: Boolean, shouldAiAct: Boolean) {
        if (isOwner) {
            if (shouldAiAct) {
                val target = players.filter { it.isHome == gk.isHome && it.role != Position.GK }
                    .sortedBy { hypot(it.x - gk.x, it.y - gk.y) }
                    .drop(1)
                    .firstOrNull() ?: players.firstOrNull { it.isHome == gk.isHome && it.role != Position.GK }
                if (target != null) {
                    val dx = target.x - gk.x
                    val dy = target.y - gk.y
                    val d = hypot(dx, dy).coerceAtLeast(1f)
                    gk.facingAngle = atan2(dy, dx)
                    kickBall(gk, (dx / d) * 24f, (dy / d) * 24f, vz = 3.0f, spin = 0f, topSpin = 0f, stunning = false, passTargetId = target.player.id)
                    if (gk.isHome) controlledPlayerId = target.player.id
                    audio.playKick(0.72f, false)
                }
            }
            return
        }

        val goalLineX = if (gk.isHome) 2.8f else PITCH_LENGTH - 2.8f
        val ballHeadingTowardGoal = (gk.isHome && ball.vx < -9f) || (!gk.isHome && ball.vx > 9f)
        val distBallToGoal = abs(ball.x - goalLineX)

        // Predict crossing point on goal line if shot is incoming!
        val predictedY = if (ballHeadingTowardGoal && abs(ball.vx) > 2f) {
            val tCross = ((goalLineX - ball.x) / ball.vx).coerceIn(0f, 1.2f)
            (ball.y + ball.vy * tCross).coerceIn(GOAL_Y_MIN + 0.4f, GOAL_Y_MAX - 0.4f)
        } else {
            ball.y.coerceIn(GOAL_Y_MIN + 0.7f, GOAL_Y_MAX - 0.7f)
        }

        // Narrow angle on 1v1s!
        val narrowStep = if (distBallToGoal < 19f) {
            ((19f - distBallToGoal) * 0.28f).coerceIn(0f, 5.2f)
        } else 0f
        val targetX = if (gk.isHome) goalLineX + narrowStep else goalLineX - narrowStep

        // Trigger full-stretch animated GK Dive when a fast shot is close!
        if (ballHeadingTowardGoal && distBallToGoal < 14f && abs(predictedY - gk.y) > 1.4f && gk.gkDiveTimer <= 0f) {
            val diveDir = if (predictedY > gk.y) 1f else -1f
            gk.gkDiveDir = diveDir
            gk.gkDiveTimer = 0.46f
            val diveSpd = 8.5f + (gk.player.stats.gkAwareness / 100f) * 4.5f
            gk.vx = 0f
            gk.vy = diveDir * diveSpd
            return
        }

        val gkSpeed = 6.2f + (gk.player.stats.gkAwareness / 100f) * 4.2f
        moveAiToward(gk, targetX, predictedY, gkSpeed, sprinting = distBallToGoal < 16f, dt = dt)
        gk.facingAngle = atan2(ball.y - gk.y, ball.x - gk.x)
    }

    private fun moveAiToward(pp: PitchPlayer, tx: Float, ty: Float, speed: Float, sprinting: Boolean, dt: Float) {
        val dx = tx - pp.x
        val dy = ty - pp.y
        val dist = hypot(dx, dy)
        if (dist > 0.55f) {
            val mag = (dist / 3.0f).coerceIn(0.35f, 1f)
            steerPlayerPhysics(pp, dx / dist, dy / dist, mag, speed, sprinting = sprinting, dt = dt)
            pp.stamina = (pp.stamina - dt * (if (sprinting) 0.012f else 0.004f)).coerceAtLeast(0.14f)
        } else {
            steerPlayerPhysics(pp, 0f, 0f, 0f, speed, sprinting = false, dt = dt)
            pp.stamina = (pp.stamina + dt * 0.018f).coerceAtMost(1f)
            // Face the ball while waiting
            val toBall = atan2(ball.y - pp.y, ball.x - pp.x)
            val diff = normalizeAngle(toBall - pp.facingAngle)
            pp.facingAngle = normalizeAngle(pp.facingAngle + diff * (dt * 7f).coerceAtMost(1f))
        }
    }

    /**
     * Soft mass-weighted physical body separation so players jostle realistically without overlapping.
     */
    private fun resolvePlayerCollisions() {
        val minSep = PLAYER_BODY_RADIUS * 2f
        for (i in 0 until players.size) {
            val a = players[i]
            for (j in i + 1 until players.size) {
                val b = players[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val distSq = dx * dx + dy * dy
                if (distSq < minSep * minSep && distSq > 0.0001f) {
                    val dist = hypot(dx, dy)
                    val overlap = minSep - dist
                    val nx = dx / dist
                    val ny = dy / dist
                    val totalMass = a.mass + b.mass
                    val ratioA = b.mass / totalMass
                    val ratioB = a.mass / totalMass
                    a.x = (a.x - nx * overlap * ratioA).coerceIn(0.8f, PITCH_LENGTH - 0.8f)
                    a.y = (a.y - ny * overlap * ratioA).coerceIn(0.8f, PITCH_WIDTH - 0.8f)
                    b.x = (b.x + nx * overlap * ratioB).coerceIn(0.8f, PITCH_LENGTH - 0.8f)
                    b.y = (b.y + ny * overlap * ratioB).coerceIn(0.8f, PITCH_WIDTH - 0.8f)
                }
            }
        }
    }

    private fun kickBall(
        carrier: PitchPlayer,
        vx: Float,
        vy: Float,
        vz: Float,
        spin: Float,
        topSpin: Float,
        stunning: Boolean,
        passTargetId: String?
    ) {
        ball.ownerId = null
        ball.vx = vx
        ball.vy = vy
        ball.vz = vz
        ball.spin = spin
        ball.topSpin = topSpin
        ball.isStunningShot = stunning
        ball.isPassInFlight = passTargetId != null
        ball.passTargetId = passTargetId
        ball.passTargetTimer = if (passTargetId != null) 2.2f else 0f
        ball.lastTouchTeamHome = carrier.isHome
        ball.lastScorerName = carrier.player.shortName
        ball.lastScorerIsMessi = carrier.player.isSpecialMessi

        // Athletic kicking hip rotation, wind-up & follow-through recovery
        carrier.kickTimer = 0.34f
        carrier.kickPowerVisual = (hypot(vx, vy) / 40f).coerceIn(0.35f, 1.0f)
        carrier.hipTwist = (if (cos(carrier.facingAngle) >= 0f) 1f else -1f) * carrier.kickPowerVisual

        autoPassPickupLock = 0.11f
        lastKickerId = carrier.player.id
        lastKickerLockTimer = 0.26f
        carrier.tackleCooldown = 0.22f
    }

    private fun findBestPassTarget(carrier: PitchPlayer, dirX: Float, dirY: Float, throughBall: Boolean): PitchPlayer? {
        val mates = players.filter { it.isHome == carrier.isHome && it.player.id != carrier.player.id }
        return mates.maxByOrNull { mate ->
            val dx = mate.x - carrier.x
            val dy = mate.y - carrier.y
            val dist = hypot(dx, dy).coerceAtLeast(0.5f)
            val alignment = (dx * dirX + dy * dirY) / dist
            val distScore = when {
                dist < 3.5f -> -1.1f
                dist > 52f -> -1.4f
                else -> -dist * 0.011f
            }
            val forwardBonus = if (throughBall && mate.x > carrier.x + 2f) 0.55f else 0f
            val messiBias = if (mate.player.isSpecialMessi && alignment > 0.35f) 0.08f else 0f
            alignment * 2.5f + distScore + forwardBonus + messiBias
        }
    }

    private fun findBestDefensiveSwitchTarget(excludeId: String?): PitchPlayer? {
        val candidates = players.filter { it.isHome && it.role != Position.GK && it.player.id != excludeId }
        val predX = ball.x + ball.vx * 0.22f
        val predY = ball.y + ball.vy * 0.22f
        return candidates.minByOrNull { pp ->
            val d = hypot(pp.x - predX, pp.y - predY)
            // Prefer defenders positioned goal-side of the ball (between ball and home goal x=0)
            val goalSideBonus = if (pp.x <= ball.x + 2f) -2.4f else 2.0f
            d + goalSideBonus
        }
    }

    // ==================== 3D BALL PHYSICS, FIRST TOUCH & SET PIECES ====================

    private fun updateBallAndCollisions(dt: Float) {
        val owner = players.firstOrNull { it.player.id == ball.ownerId }
        if (owner != null) {
            // Physical dribble lead: sprinting knocks ball slightly further ahead of feet than tight close control!
            val spd = hypot(owner.vx, owner.vy)
            val tightControl = owner.player.stats.tightPossession / 100f
            val dribbleLead = when {
                owner.feintTimer > 0f -> 1.25f
                owner.trapTimer > 0f -> 0.78f
                else -> (0.84f + (spd / 12f) * (0.48f - tightControl * 0.22f)).coerceIn(0.75f, 1.32f)
            }
            val targetBallX = (owner.x + cos(owner.facingAngle) * dribbleLead).coerceIn(0.4f, PITCH_LENGTH - 0.4f)
            val targetBallY = (owner.y + sin(owner.facingAngle) * dribbleLead).coerceIn(0.4f, PITCH_WIDTH - 0.4f)
            // Smooth spring-follow so the ball feels physically tapped at the feet instead of glued rigidly
            val followRate = (dt * 24f).coerceAtMost(1f)
            ball.x += (targetBallX - ball.x) * followRate
            ball.y += (targetBallY - ball.y) * followRate
            ball.z = 0f
            ball.vx = owner.vx
            ball.vy = owner.vy
            ball.vz = 0f
            ball.spin = 0f
            ball.topSpin = 0f
            ball.rollAngle += spd * dt * 2.2f
            ball.isStunningShot = false

            // Check opponent tackles & physical challenges
            for (opp in players) {
                if (opp.isHome == owner.isHome || opp.tackleCooldown > 0f || opp.slideRecoveryTimer > 0f && opp.slideTimer <= 0f) continue
                val d = hypot(opp.x - owner.x, opp.y - owner.y)
                val tackleReach = when {
                    opp.slideTimer > 0f -> 2.35f
                    opp.isMatchingUp -> 1.95f
                    else -> 1.48f
                }
                if (d < tackleReach) {
                    if (owner.feintTimer > 0f && opp.slideTimer <= 0f) {
                        // Skill move cleanly beats standing tackle!
                        opp.tackleCooldown = 0.65f
                        continue
                    }
                    val tackleSkill = (opp.player.stats.tackling + if (opp.slideTimer > 0f) 18 else if (opp.isMatchingUp) 8 else 0) / 100f
                    val dribbleResist = (owner.player.stats.tightPossession + owner.player.stats.balance) / 200f
                    val winProb = (0.44f + (tackleSkill - dribbleResist) * 0.65f).coerceIn(0.18f, 0.88f)
                    opp.tackleCooldown = 0.72f
                    opp.blockLungeTimer = 0.24f
                    if (Random.nextFloat() < winProb) {
                        ball.ownerId = opp.player.id
                        ball.lastTouchTeamHome = opp.isHome
                        ball.lastScorerName = opp.player.shortName
                        ball.lastScorerIsMessi = opp.player.isSpecialMessi
                        owner.tackleCooldown = 0.65f
                        if (opp.slideTimer > 0f) {
                            // Clean slide pops the ball slightly forward & skips harsh recovery penalty
                            opp.slideRecoveryTimer = 0.14f
                            hitstopTimer = 0.028f
                        }
                        if (opp.isHome) controlledPlayerId = opp.player.id
                        spawnTurfSpray(ball.x, ball.y, cos(opp.facingAngle), sin(opp.facingAngle), count = 5)
                        audio.playTackle()
                        break
                    }
                }
            }
            return
        }

        // ==================== FREE-FLIGHT 3D BALL PHYSICS ====================
        val prevX = ball.x
        val prevY = ball.y
        val horizSpeed = hypot(ball.vx, ball.vy)

        // Magnus Curve (lateral spin)
        if (abs(ball.spin) > 0.03f && horizSpeed > 2.5f) {
            val perpX = -ball.vy / horizSpeed
            val perpY = ball.vx / horizSpeed
            val magnusForce = ball.spin * (5.8f + horizSpeed * 0.14f)
            ball.vx += perpX * magnusForce * dt
            ball.vy += perpY * magnusForce * dt
            ball.spin *= (1f - dt * 0.55f).coerceAtLeast(0f)
        }

        // Integrate horizontal position
        ball.x += ball.vx * dt
        ball.y += ball.vy * dt
        ball.rollAngle += horizSpeed * dt * 2.4f

        // Gravity, Topspin Dip & Turf Bounce Restitution
        if (ball.z > 0f || ball.vz != 0f) {
            val dipAccel = GRAVITY_Z + ball.topSpin * 2.4f
            ball.vz -= dipAccel * dt
            ball.z += ball.vz * dt
            // Air drag
            val airKeep = (1f - AIR_DRAG * dt).coerceAtLeast(0f)
            ball.vx *= airKeep
            ball.vy *= airKeep

            if (ball.z <= 0f) {
                ball.z = 0f
                if (abs(ball.vz) > 1.6f) {
                    val impactIntensity = (abs(ball.vz) / 10f).coerceIn(0f, 1f)
                    ball.vz = -ball.vz * BALL_BOUNCE_RESTITUTION
                    // Friction bite on bounce
                    ball.vx *= 0.92f
                    ball.vy *= 0.92f
                    audio.playBounce(impactIntensity)
                } else {
                    ball.vz = 0f
                }
            }
        } else {
            // Turf rolling friction when z == 0
            ball.z = 0f
            val rollKeep = (1f - TURF_ROLL_FRICTION * dt).coerceAtLeast(0f)
            ball.vx *= rollKeep
            ball.vy *= rollKeep
            ball.topSpin *= (1f - dt * 2f).coerceAtLeast(0f)
            if (horizSpeed < 0.25f) {
                ball.vx = 0f
                ball.vy = 0f
            }
        }

        // Dynamic ball trail for fast & stunning strikes
        if (horizSpeed > 15f) {
            ball.trail.addLast(Triple(ball.x, ball.y, ball.z))
            if (ball.trail.size > 16) ball.trail.removeFirst()
        } else if (ball.trail.isNotEmpty()) {
            ball.trail.removeFirst()
        }

        // ==================== GOAL, POST & CROSSBAR 3D COLLISIONS ====================
        if (checkGoalOrWoodwork(prevX, prevY)) return

        // ==================== OUT OF BOUNDS -> SET PIECES ====================
        if (checkOutOfBoundsSetPieces()) return

        // ==================== FIRST TOUCH, TRAPPING, INTERCEPTIONS & GK SAVES ====================
        if (autoPassPickupLock <= 0f && ball.z < 2.25f) {
            for (pp in players) {
                if (pp.tackleCooldown > 0f) continue
                if (pp.player.id == lastKickerId && lastKickerLockTimer > 0f) continue
                if (pp.slideRecoveryTimer > 0f && pp.slideTimer <= 0f) continue

                val reach = when {
                    pp.role == Position.GK && pp.gkDiveTimer > 0f -> 3.05f
                    pp.role == Position.GK -> 2.45f
                    pp.isMatchingUp -> 2.25f // Match-Up blocks passing lanes & shots!
                    pp.slideTimer > 0f -> 2.15f
                    else -> 1.50f
                }
                val d = hypot(pp.x - ball.x, pp.y - ball.y)
                if (d < reach) {
                    val ballSpd = hypot(ball.vx, ball.vy)

                    // Goalkeeper diving parry vs clean catch
                    if (pp.role == Position.GK && ballSpd > 21f) {
                        val gkSkill = pp.player.stats.gkAwareness / 112f
                        val saveChance = (gkSkill * if (ball.isStunningShot) 0.54f else 0.76f).coerceIn(0.20f, 0.86f)
                        if (Random.nextFloat() > saveChance) {
                            pp.tackleCooldown = 0.35f
                            continue
                        }
                        pp.matchSaves += 1
                        pp.matchRating = (pp.matchRating + 0.4f).coerceAtMost(10.0f)
                        // Hard shot gets parried away rather than magnetized into hands!
                        if (ballSpd > 29f || ball.isStunningShot) {
                            val deflectAngle = atan2(ball.y - pp.y, (if (pp.isHome) 1f else -1f) * 8f) + (Random.nextFloat() - 0.5f) * 0.9f
                            ball.vx = cos(deflectAngle) * (ballSpd * 0.42f)
                            ball.vy = sin(deflectAngle) * (ballSpd * 0.42f)
                            ball.vz = 3.2f
                            ball.isStunningShot = false
                            ball.lastTouchTeamHome = pp.isHome
                            pp.tackleCooldown = 0.45f
                            hitstopTimer = 0.032f
                            triggerCameraPunch(0.55f)
                            audio.playKick(0.75f, false)
                            audio.playCrowdGasp()
                            onCommentaryEvent?.invoke(
                                MatchCommentaryEvent.KeeperSave(pp.player.shortName, ball.lastScorerName, parried = true)
                            )
                            return
                        } else {
                            onCommentaryEvent?.invoke(
                                MatchCommentaryEvent.KeeperSave(pp.player.shortName, ball.lastScorerName, parried = false)
                            )
                        }
                    }

                    // Match-Up block on a rocket shot!
                    if (pp.isMatchingUp && pp.role != Position.GK && ballSpd > 26f && pp.isHome != ball.lastTouchTeamHome) {
                        pp.blockLungeTimer = 0.30f
                        pp.tackleCooldown = 0.40f
                        ball.vx = -ball.vx * 0.38f + (Random.nextFloat() - 0.5f) * 6f
                        ball.vy = -ball.vy * 0.38f + (Random.nextFloat() - 0.5f) * 6f
                        ball.vz = 2.8f
                        ball.isStunningShot = false
                        ball.lastTouchTeamHome = pp.isHome
                        audio.playKick(0.65f, false)
                        return
                    }

                    // PES/eFootball FIRST TOUCH & BALL CONTROL:
                    // Sprinting into a fast pass causes a heavier knock-on touch; calm control cushions cleanly!
                    val isUserControlledReceiver = pp.isHome && (pp.player.id == controlledPlayerId || pp.player.id == ball.passTargetId)
                    val sprintingIntoHardPass = isUserControlledReceiver && isSprinting && ballSpd > 19f
                    val controlSkill = (pp.player.stats.ballControl + pp.player.stats.tightPossession) / 200f

                    if (sprintingIntoHardPass && Random.nextFloat() > controlSkill * 0.72f) {
                        // Heavy first touch pushes ball slightly forward along run direction!
                        val touchAngle = if (hypot(joyX, joyY) > 0.2f) atan2(joyY, joyX) else pp.facingAngle
                        val knockSpd = (10.5f + (1f - controlSkill) * 5.5f)
                        ball.vx = cos(touchAngle) * knockSpd
                        ball.vy = sin(touchAngle) * knockSpd
                        ball.vz = 0.8f
                        ball.isStunningShot = false
                        ball.lastTouchTeamHome = pp.isHome
                        lastKickerId = pp.player.id
                        lastKickerLockTimer = 0.22f
                        pp.trapTimer = 0.20f
                        if (pp.isHome && pp.role != Position.GK) controlledPlayerId = pp.player.id
                        audio.playKick(0.35f, false)
                        return
                    }

                    // Smooth cushioned trap!
                    if (ball.lastTouchTeamHome == pp.isHome && ball.lastScorerId.isNotEmpty() && ball.lastScorerId != pp.player.id) {
                        ball.lastAssisterId = ball.lastScorerId
                        players.firstOrNull { it.player.id == ball.lastAssisterId }?.let { passer ->
                            passer.matchKeyPasses += 1
                            passer.matchRating = (passer.matchRating + 0.15f).coerceAtMost(10.0f)
                        }
                    } else if (ball.lastTouchTeamHome != pp.isHome) {
                        ball.lastAssisterId = ""
                    }
                    ball.ownerId = pp.player.id
                    ball.passTargetId = null
                    ball.isPassInFlight = false
                    ball.lastTouchTeamHome = pp.isHome
                    ball.lastScorerId = pp.player.id
                    ball.lastScorerName = pp.player.shortName
                    ball.lastScorerIsMessi = pp.player.isSpecialMessi
                    ball.isStunningShot = false
                    ball.z = 0f
                    ball.vz = 0f
                    pp.trapTimer = 0.22f
                    if (pp.isHome && pp.role != Position.GK) {
                        controlledPlayerId = pp.player.id
                    }
                    break
                }
            }
        }
    }

    private fun checkGoalOrWoodwork(prevX: Float, prevY: Float): Boolean {
        // Right Goal (Home scores)
        if (ball.x >= PITCH_LENGTH && prevX <= PITCH_LENGTH + 0.5f) {
            if (ball.y in GOAL_Y_MIN..GOAL_Y_MAX) {
                // Hit Crossbar!
                if (ball.z in (GOAL_HEIGHT - 0.18f)..(GOAL_HEIGHT + 0.32f)) {
                    ball.x = PITCH_LENGTH - 0.35f
                    ball.vx = -abs(ball.vx) * POST_RESTITUTION
                    ball.vz = abs(ball.vz) * 0.55f + 2.5f
                    ball.isStunningShot = false
                    hitstopTimer = 0.040f
                    triggerCameraPunch(0.75f)
                    audio.playPostClang()
                    audio.playCrowdGasp()
                    onCommentaryEvent?.invoke(MatchCommentaryEvent.WoodworkHit(ball.lastScorerName))
                    return true
                }
                // Hit Left/Right Goalpost!
                if (abs(ball.y - GOAL_Y_MIN) < 0.42f || abs(ball.y - GOAL_Y_MAX) < 0.42f) {
                    ball.x = PITCH_LENGTH - 0.35f
                    ball.vx = -abs(ball.vx) * POST_RESTITUTION
                    ball.vy = (ball.vy + (Random.nextFloat() - 0.5f) * 9f)
                    ball.isStunningShot = false
                    hitstopTimer = 0.038f
                    triggerCameraPunch(0.70f)
                    audio.playPostClang()
                    audio.playCrowdGasp()
                    onCommentaryEvent?.invoke(MatchCommentaryEvent.WoodworkHit(ball.lastScorerName))
                    return true
                }
                if (ball.z < GOAL_HEIGHT) {
                    netImpactY = ball.y.coerceIn(GOAL_Y_MIN, GOAL_Y_MAX)
                    onGoalScored(homeScored = true)
                    return true
                }
            }
        }

        // Left Goal (Away scores)
        if (ball.x <= 0f && prevX >= -0.5f) {
            if (ball.y in GOAL_Y_MIN..GOAL_Y_MAX) {
                if (ball.z in (GOAL_HEIGHT - 0.18f)..(GOAL_HEIGHT + 0.32f)) {
                    ball.x = 0.35f
                    ball.vx = abs(ball.vx) * POST_RESTITUTION
                    ball.vz = abs(ball.vz) * 0.55f + 2.5f
                    ball.isStunningShot = false
                    hitstopTimer = 0.040f
                    triggerCameraPunch(0.75f)
                    audio.playPostClang()
                    audio.playCrowdGasp()
                    onCommentaryEvent?.invoke(MatchCommentaryEvent.WoodworkHit(ball.lastScorerName))
                    return true
                }
                if (abs(ball.y - GOAL_Y_MIN) < 0.42f || abs(ball.y - GOAL_Y_MAX) < 0.42f) {
                    ball.x = 0.35f
                    ball.vx = abs(ball.vx) * POST_RESTITUTION
                    ball.vy = (ball.vy + (Random.nextFloat() - 0.5f) * 9f)
                    ball.isStunningShot = false
                    hitstopTimer = 0.038f
                    triggerCameraPunch(0.70f)
                    audio.playPostClang()
                    audio.playCrowdGasp()
                    onCommentaryEvent?.invoke(MatchCommentaryEvent.WoodworkHit(ball.lastScorerName))
                    return true
                }
                if (ball.z < GOAL_HEIGHT) {
                    netImpactY = ball.y.coerceIn(GOAL_Y_MIN, GOAL_Y_MAX)
                    onGoalScored(homeScored = false)
                    return true
                }
            }
        }
        return false
    }

    private fun checkOutOfBoundsSetPieces(): Boolean {
        // In Training mode, keep ball in play cleanly for continuous practice
        if (mode == MatchMode.TRAINING) {
            if (ball.y < 0.8f) { ball.y = 1.0f; ball.vy = abs(ball.vy) * 0.6f }
            if (ball.y > PITCH_WIDTH - 0.8f) { ball.y = PITCH_WIDTH - 1.0f; ball.vy = -abs(ball.vy) * 0.6f }
            if (ball.x < 0.6f) { ball.x = 1.2f; ball.vx = abs(ball.vx) * 0.5f }
            if (ball.x > PITCH_LENGTH - 0.6f) { ball.x = PITCH_LENGTH - 1.2f; ball.vx = -abs(ball.vx) * 0.5f }
            return false
        }

        // Sidelines -> Throw-In
        if (ball.y < -0.25f || ball.y > PITCH_WIDTH + 0.25f) {
            val spotY = if (ball.y < 0f) 0.6f else PITCH_WIDTH - 0.6f
            val spotX = ball.x.coerceIn(4f, PITCH_LENGTH - 4f)
            startSetPiece(SetPieceType.THROW_IN, isHomeTeam = !ball.lastTouchTeamHome, spotX = spotX, spotY = spotY)
            return true
        }

        // Right Goal Line -> Corner (if away touched last) or Away Goal Kick (if home touched last)
        if (ball.x > PITCH_LENGTH + 0.35f) {
            if (!ball.lastTouchTeamHome) {
                val cornerY = if (ball.y < PITCH_WIDTH / 2f) 1.0f else PITCH_WIDTH - 1.0f
                startSetPiece(SetPieceType.CORNER_KICK, isHomeTeam = true, spotX = PITCH_LENGTH - 1.0f, spotY = cornerY)
            } else {
                startSetPiece(SetPieceType.GOAL_KICK, isHomeTeam = false, spotX = PITCH_LENGTH - 5.5f, spotY = PITCH_WIDTH / 2f)
            }
            return true
        }

        // Left Goal Line -> Corner (if home touched last) or Home Goal Kick (if away touched last)
        if (ball.x < -0.35f) {
            if (ball.lastTouchTeamHome) {
                val cornerY = if (ball.y < PITCH_WIDTH / 2f) 1.0f else PITCH_WIDTH - 1.0f
                startSetPiece(SetPieceType.CORNER_KICK, isHomeTeam = false, spotX = 1.0f, spotY = cornerY)
            } else {
                startSetPiece(SetPieceType.GOAL_KICK, isHomeTeam = true, spotX = 5.5f, spotY = PITCH_WIDTH / 2f)
            }
            return true
        }
        return false
    }

    private fun onGoalScored(homeScored: Boolean) {
        val wasStunning = ball.isStunningShot
        if (homeScored) homeGoals++ else awayGoals++
        players.firstOrNull { it.player.id == ball.lastScorerId && it.isHome == homeScored }?.let { scorer ->
            scorer.matchGoals += 1
            scorer.matchRating = (scorer.matchRating + 1.1f).coerceAtMost(10.0f)
        }
        players.firstOrNull { it.player.id == ball.lastAssisterId && it.isHome == homeScored && it.player.id != ball.lastScorerId }?.let { assister ->
            assister.matchAssists += 1
            assister.matchRating = (assister.matchRating + 0.7f).coerceAtMost(10.0f)
        }
        netRippleTimer = 1.65f
        netRippleRightGoal = homeScored
        activeReplayFrames = replayBuffer.toList()
        val isMessiGoal = homeScored && ball.lastScorerIsMessi
        isMessiCelebration = isMessiGoal
        goalBannerTitle = if (isMessiGoal) "GOAT GOAL! • BEST IN THE WORLD" else "GOAL!"
        goalBannerSubtitle = "${ball.lastScorerName} (${getDisplayMinute()}')"
        phase = MatchPhase.GOAL_CELEBRATION
        phaseTimer = if (isMessiGoal) 2.8f else 2.0f
        ball.ownerId = null
        ball.x = if (homeScored) PITCH_LENGTH + 1.4f else -1.4f
        ball.vx *= 0.10f
        ball.vy *= 0.10f
        ball.vz = 0f
        hitstopTimer = 0.045f
        triggerCameraPunch(1.1f)
        audio.playNetSwish()
        audio.playGoalRoar(isMessiGoal)
        onCommentaryEvent?.invoke(
            MatchCommentaryEvent.GoalScored(
                scorer = ball.lastScorerName,
                teamName = if (homeScored) homeTeam.name else awayTeam.name,
                homeGoals = homeGoals,
                awayGoals = awayGoals,
                minute = getDisplayMinute(),
                isMessi = isMessiGoal,
                isStunning = wasStunning
            )
        )
    }

    private fun checkPeriodTransition() {
        val halfDur = halfRealSeconds
        when (currentHalf) {
            1 -> if (elapsedMatchSeconds >= halfDur) {
                phase = MatchPhase.HALF_TIME
                audio.playWhistle(true)
                onCommentaryEvent?.invoke(MatchCommentaryEvent.HalfTime(homeTeam.name, awayTeam.name, homeGoals, awayGoals))
            }
            2 -> if (elapsedMatchSeconds >= halfDur * 2f) {
                if (homeGoals == awayGoals && (settings.extraTimeAndPenalties || mode == MatchMode.TOURNAMENT_CUP)) {
                    phase = MatchPhase.EXTRA_TIME_BREAK
                    audio.playWhistle(true)
                } else {
                    phase = MatchPhase.FULL_TIME
                    audio.playWhistle(true)
                    onCommentaryEvent?.invoke(MatchCommentaryEvent.FullTime(homeTeam.name, awayTeam.name, homeGoals, awayGoals))
                }
            }
            3 -> if (elapsedMatchSeconds >= halfDur * 2.35f) {
                currentHalf = 4
                resetForKickOff(homeKickOff = false)
            }
            4 -> if (elapsedMatchSeconds >= halfDur * 2.70f) {
                if (homeGoals == awayGoals) {
                    phase = MatchPhase.PENALTY_SHOOTOUT
                    penaltyState = PenaltyShootoutState()
                    audio.playWhistle(true)
                } else {
                    phase = MatchPhase.FULL_TIME
                    audio.playWhistle(true)
                    onCommentaryEvent?.invoke(MatchCommentaryEvent.FullTime(homeTeam.name, awayTeam.name, homeGoals, awayGoals))
                }
            }
        }
    }

    private fun spawnTurfSpray(x: Float, y: Float, dirX: Float, dirY: Float, count: Int, isGold: Boolean = false) {
        if (particles.size > 40) return
        repeat(count) {
            val spread = (Random.nextFloat() - 0.5f) * 1.4f
            val baseAng = atan2(dirY, dirX) + spread
            val spd = 2.5f + Random.nextFloat() * 5.0f
            val life = 0.25f + Random.nextFloat() * 0.25f
            particles.add(TurfParticle(x, y, cos(baseAng) * spd, sin(baseAng) * spd, life, life, isGold))
        }
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vx *= (1f - dt * 4.5f).coerceAtLeast(0f)
            p.vy *= (1f - dt * 4.5f).coerceAtLeast(0f)
            p.life -= dt
            if (p.life <= 0f) iter.remove()
        }
    }

    private fun triggerCameraPunch(strength: Float) {
        cameraShakeAmount = max(cameraShakeAmount, strength)
    }

    private fun updateCameraShake(dt: Float) {
        if (cameraShakeAmount > 0.01f) {
            cameraShakeOffsetX = (Random.nextFloat() * 2f - 1f) * cameraShakeAmount * 9f
            cameraShakeOffsetY = (Random.nextFloat() * 2f - 1f) * cameraShakeAmount * 7f
            cameraShakeAmount = (cameraShakeAmount - dt * 4.2f).coerceAtLeast(0f)
        } else {
            cameraShakeOffsetX = 0f
            cameraShakeOffsetY = 0f
        }
    }

    /**
     * Smooth damped camera tracking ball + active player focus, zooming slightly near either penalty box!
     */
    private fun updateCamera(dt: Float) {
        val controlled = players.firstOrNull { it.player.id == controlledPlayerId }
        val focusX = if (controlled != null) ball.x * 0.72f + controlled.x * 0.28f else ball.x
        val focusY = if (controlled != null) ball.y * 0.72f + controlled.y * 0.28f else ball.y
        val leadX = (ball.vx * 0.18f).coerceIn(-6f, 6f)
        val targetX = (focusX + leadX).coerceIn(17f, PITCH_LENGTH - 17f)
        val targetY = focusY.coerceIn(13f, PITCH_WIDTH - 13f)

        val damp = (dt * 4.8f).coerceAtMost(1f)
        cameraX += (targetX - cameraX) * damp
        cameraY += (targetY - cameraY) * damp

        // Subtle dynamic zoom when play enters the final third / penalty box!
        val nearBox = ball.x > PITCH_LENGTH - 22f || ball.x < 22f
        val desiredZoom = when {
            phase == MatchPhase.SET_PIECE -> 1.06f
            nearBox -> 1.09f
            else -> 1.0f
        }
        cameraZoomDynamic += (desiredZoom - cameraZoomDynamic) * (dt * 2.4f).coerceAtMost(1f)
    }

    private fun recordReplayFrame() {
        if (replayBuffer.size >= 185) {
            replayBuffer.removeFirst()
        }
        replayBuffer.addLast(
            ReplayFrame(
                ballX = ball.x,
                ballY = ball.y,
                ballZ = ball.z,
                isStunning = ball.isStunningShot,
                players = players.map {
                    PlayerFrameSnap(
                        id = it.player.id,
                        isHome = it.isHome,
                        number = it.player.jerseyNumber,
                        x = it.x,
                        y = it.y,
                        facing = it.facingAngle,
                        leanAngle = it.leanAngle,
                        sprintLean = it.sprintLean,
                        speedRatio = it.speedRatio,
                        hipTwist = it.hipTwist,
                        isMessi = it.player.isSpecialMessi,
                        isGk = it.role == Position.GK,
                        isDribbling = it.isDribbling,
                        isSideShuffling = it.isSideShuffling,
                        runPhase = it.runPhase,
                        kickTimer = it.kickTimer,
                        slideTimer = it.slideTimer,
                        gkDiveTimer = it.gkDiveTimer,
                        gkDiveDir = it.gkDiveDir
                    )
                }
            )
        )
    }

    private fun normalizeAngle(a: Float): Float {
        var r = a
        val twoPi = (2.0 * PI).toFloat()
        while (r > PI) r -= twoPi
        while (r < -PI) r += twoPi
        return r
    }

    fun getDisplayMinute(): Int {
        if (mode == MatchMode.TRAINING) return 0
        val halfDur = halfRealSeconds.coerceAtLeast(1f)
        return when (currentHalf) {
            1 -> ((elapsedMatchSeconds / halfDur) * 45f).toInt().coerceIn(0, 45)
            2 -> (45 + ((elapsedMatchSeconds - halfDur) / halfDur) * 45f).toInt().coerceIn(45, 90)
            3 -> (90 + ((elapsedMatchSeconds - halfDur * 2f) / (halfDur * 0.35f)) * 15f).toInt().coerceIn(90, 105)
            else -> (105 + ((elapsedMatchSeconds - halfDur * 2.35f) / (halfDur * 0.35f)) * 15f).toInt().coerceIn(105, 120)
        }
    }

    fun getFormattedMatchClock(): String {
        if (mode == MatchMode.TRAINING) return "FREE"
        val halfDur = halfRealSeconds.coerceAtLeast(1f)
        val virtualTotalSeconds = when (currentHalf) {
            1 -> ((elapsedMatchSeconds / halfDur) * 45f * 60f).toInt().coerceIn(0, 45 * 60)
            2 -> (45 * 60 + ((elapsedMatchSeconds - halfDur) / halfDur) * 45f * 60f).toInt().coerceIn(45 * 60, 90 * 60)
            3 -> (90 * 60 + ((elapsedMatchSeconds - halfDur * 2f) / (halfDur * 0.35f)) * 15f * 60f).toInt().coerceIn(90 * 60, 105 * 60)
            else -> (105 * 60 + ((elapsedMatchSeconds - halfDur * 2.35f) / (halfDur * 0.35f)) * 15f * 60f).toInt().coerceIn(105 * 60, 120 * 60)
        }
        val mm = virtualTotalSeconds / 60
        val ss = virtualTotalSeconds % 60
        return "%02d:%02d".format(mm, ss)
    }

    fun getHudSnapshot(): MatchHudSnapshot {
        val controlled = players.firstOrNull { it.player.id == controlledPlayerId } ?: players.first()
        val periodLabel = when {
            mode == MatchMode.TRAINING -> "TRN"
            phase == MatchPhase.PENALTY_SHOOTOUT -> "PEN"
            currentHalf == 1 -> "1ST"
            currentHalf == 2 -> "2ND"
            currentHalf == 3 -> "ET1"
            else -> "ET2"
        }
        val sp = setPiece
        val spPrompt = if (phase == MatchPhase.SET_PIECE && sp?.isHomeTeam == true) {
            "${sp.type.label} • Aim & tap PASS, THROUGH, or SHOOT"
        } else null

        return MatchHudSnapshot(
            phase = phase,
            matchMinute = getDisplayMinute(),
            matchClockFormatted = getFormattedMatchClock(),
            periodLabel = periodLabel,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            controlledPlayerName = controlled.player.shortName,
            controlledPlayerOvr = controlled.player.ovr,
            controlledPlayerStamina = controlled.stamina,
            controlledIsMessi = controlled.player.isSpecialMessi,
            controlledFeintReady = controlled.feintCooldown <= 0f,
            isUserAttacking = isUserInPossession(),
            isUserSetPiece = phase == MatchPhase.SET_PIECE && sp?.isHomeTeam == true,
            setPiecePrompt = spPrompt,
            shotCharge = shotCharge,
            isStunningCharge = shotCharge >= 0.72f,
            bannerTitle = goalBannerTitle,
            bannerSubtitle = goalBannerSubtitle,
            isMessiCelebration = isMessiCelebration,
            subsUsed = subsUsed,
            stats = stats,
            penaltyState = penaltyState,
            manOfTheMatch = if (phase == MatchPhase.FULL_TIME) computeManOfTheMatch() else null
        )
    }

    private fun computeManOfTheMatch(): ManOfTheMatchInfo? {
        val winner = players.maxByOrNull { p ->
            val ovrBonus = ((p.player.ovr - 80) / 100f) * 0.6f
            p.matchRating + ovrBonus + p.matchGoals * 1.2f + p.matchAssists * 0.8f + p.matchSaves * 0.35f
        } ?: return null
        val displayRating = (winner.matchRating + ((winner.player.ovr - 80) / 100f) * 0.5f).coerceIn(7.0f, 10.0f)
        return ManOfTheMatchInfo(
            playerName = winner.player.shortName,
            teamName = if (winner.isHome) homeTeam.name else awayTeam.name,
            positionCode = winner.role.code,
            ovr = winner.player.ovr,
            rating = displayRating,
            goals = winner.matchGoals,
            assists = winner.matchAssists,
            saves = winner.matchSaves
        )
    }
}
