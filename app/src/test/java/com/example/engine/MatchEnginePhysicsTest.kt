package com.example.engine

import com.example.audio.MatchAudioEngine
import com.example.data.local.RosterSeedData
import com.example.data.model.FormationType
import com.example.data.model.GameSettings
import com.example.data.model.MatchMode
import com.example.data.model.TeamPlaystyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs

class MatchEnginePhysicsTest {

    private fun buildEngine(): MatchEngine {
        val homeTeam = RosterSeedData.teams.first { it.id == "argentina" }
        val awayTeam = RosterSeedData.teams.first { it.id == "real_madrid" }
        val allPlayers = RosterSeedData.initialPlayers
        val homeXI = allPlayers.take(11)
        val awayXI = allPlayers.drop(11).take(11)
        val audio = MatchAudioEngine().apply {
            sfxVolume = 0f
            crowdVolume = 0f
        }
        return MatchEngine(
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            homeStartingXI = homeXI,
            homeBench = mutableListOf(),
            awayStartingXI = awayXI,
            homeFormation = FormationType.F_4_2_1_3,
            awayFormation = FormationType.F_4_3_3,
            homePlaystyle = TeamPlaystyle.POSSESSION_GAME,
            awayPlaystyle = TeamPlaystyle.QUICK_COUNTER,
            settings = GameSettings(sfxVolume = 0f, crowdVolume = 0f),
            mode = MatchMode.EXHIBITION,
            audio = audio
        )
    }

    private fun advancePastKickOff(engine: MatchEngine) {
        repeat(60) { engine.step(1f / 60f) }
        assertEquals(MatchPhase.PLAYING, engine.phase)
    }

    @Test
    fun `ball obeys 3D gravity bounce restitution and Magnus curl`() {
        val engine = buildEngine()
        advancePastKickOff(engine)

        // Move players away from the test corridor so the ball flies uninterrupted to bounce
        engine.players.forEach { it.x = 5f; it.y = 5f }
        engine.ball.ownerId = null
        engine.ball.x = 40f
        engine.ball.y = 34f
        engine.ball.z = 0.2f
        engine.ball.vx = 24f
        engine.ball.vy = 0f
        engine.ball.vz = 7.5f
        engine.ball.spin = 1.6f

        var maxZ = 0f
        var bounced = false
        var prevVz = engine.ball.vz
        repeat(90) {
            engine.step(1f / 60f)
            if (engine.ball.z > maxZ) maxZ = engine.ball.z
            if (prevVz < 0f && engine.ball.vz > 0.5f) bounced = true
            prevVz = engine.ball.vz
        }

        assertTrue("Ball should arc upward under gravity", maxZ > 1.2f)
        assertTrue("Ball should bounce off turf with restitution", bounced)
        assertTrue("Ball should never sink below pitch z >= 0", engine.ball.z >= 0f)
        assertTrue("Magnus spin should curve ball laterally", abs(engine.ball.y - 34f) > 0.4f)
    }

    @Test
    fun `player turn rate has inertia and does not snap 180 degrees in one frame`() {
        val engine = buildEngine()
        advancePastKickOff(engine)

        val controlled = engine.players.first { it.player.id == engine.controlledPlayerId }
        controlled.facingAngle = 0f
        controlled.vx = 9.5f
        controlled.vy = 0f

        // Reverse stick 180 degrees while sprinting
        engine.joyX = -1f
        engine.joyY = 0.05f
        engine.isSprinting = true
        engine.step(1f / 60f)

        assertTrue(
            "Player facing angle should turn smoothly rather than snapping 180 deg in 1 frame (was ${controlled.facingAngle})",
            abs(controlled.facingAngle) < (PI.toFloat() * 0.6f)
        )
    }

    @Test
    fun `ball crossing touchline cleanly triggers throw-in set piece`() {
        val engine = buildEngine()
        advancePastKickOff(engine)

        engine.ball.ownerId = null
        engine.ball.x = 50f
        engine.ball.y = -0.5f
        engine.ball.vx = 0f
        engine.ball.vy = -5f
        engine.step(1f / 60f)

        assertEquals(MatchPhase.SET_PIECE, engine.phase)
        assertEquals(SetPieceType.THROW_IN, engine.setPiece?.type)
        assertTrue("Ball must be placed cleanly back inside pitch bounds", engine.ball.y >= 0f)
    }

    @Test
    fun `fixed timestep keeps match clock identical at 60Hz and 120Hz`() {
        val e60 = buildEngine()
        val e120 = buildEngine()

        repeat(120) { e60.step(1f / 60f) }
        repeat(240) { e120.step(1f / 120f) }

        assertEquals(e60.elapsedMatchSeconds, e120.elapsedMatchSeconds, 0.02f)
    }
}
