package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import com.example.data.model.CommentaryStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

enum class CommentarySpeaker {
    LEAD,
    ANALYST
}

sealed interface MatchCommentaryEvent {
    data class KickOff(val homeName: String, val awayName: String) : MatchCommentaryEvent
    data class ThroughBall(val passer: String, val receiver: String) : MatchCommentaryEvent
    data class SkillMove(val player: String, val isMessi: Boolean) : MatchCommentaryEvent
    data class Shot(val shooter: String, val isStunning: Boolean, val isMessi: Boolean) : MatchCommentaryEvent
    data class KeeperSave(val keeper: String, val shooter: String, val parried: Boolean) : MatchCommentaryEvent
    data class WoodworkHit(val shooter: String) : MatchCommentaryEvent
    data class GoalScored(
        val scorer: String,
        val teamName: String,
        val homeGoals: Int,
        val awayGoals: Int,
        val minute: Int,
        val isMessi: Boolean,
        val isStunning: Boolean
    ) : MatchCommentaryEvent
    data class SetPiece(val typeLabel: String, val teamName: String) : MatchCommentaryEvent
    data class HalfTime(val homeName: String, val awayName: String, val homeGoals: Int, val awayGoals: Int) : MatchCommentaryEvent
    data class FullTime(val homeName: String, val awayName: String, val homeGoals: Int, val awayGoals: Int) : MatchCommentaryEvent
    data class TacticalShift(val playstyleName: String, val formationName: String) : MatchCommentaryEvent
    data class StaminaDrop(val player: String) : MatchCommentaryEvent
}

/**
 * Audio-Only Dual Legendary Commentary Engine (Lead Play-by-Play + Pitch-Side Analyst).
 * Strictly voice-only via dual-pitch/rate Android TextToSpeech with ZERO on-screen subtitles,
 * captions, or tickers. Supports Peter Drury, Martin Tyler, Jon Champion, and Ray Hudson styles.
 */
class CommentaryEngine(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var tts: TextToSpeech? = null
    @Volatile private var ttsReady = false

    @Volatile var style: CommentaryStyle = CommentaryStyle.PETER_DRURY
    @Volatile var enabled: Boolean = true
    @Volatile var volume: Float = 0.85f

    private var utteranceCounter = 0L
    private var lastMinorCallMs = 0L
    private var followUpJob: Job? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.UK
                    ttsReady = true
                }
            }
        }
    }

    fun onMatchEvent(event: MatchCommentaryEvent) {
        if (!enabled || volume <= 0.02f) return
        val now = System.currentTimeMillis()
        val isMajor = event is MatchCommentaryEvent.GoalScored ||
            event is MatchCommentaryEvent.KickOff ||
            event is MatchCommentaryEvent.HalfTime ||
            event is MatchCommentaryEvent.FullTime ||
            event is MatchCommentaryEvent.WoodworkHit ||
            event is MatchCommentaryEvent.KeeperSave

        if (!isMajor && now - lastMinorCallMs < 4000L) return
        if (!isMajor) lastMinorCallMs = now

        val (leadText, analystText, highExcitement) = generateDialogue(event, style)

        if (leadText != null) {
            speakLine(
                speaker = CommentarySpeaker.LEAD,
                text = leadText,
                highExcitement = highExcitement,
                flushQueue = isMajor
            )
        }

        if (analystText != null) {
            followUpJob?.cancel()
            val delayMs = if (leadText != null) {
                (leadText.length * 48L).coerceIn(2200L, 4600L)
            } else 120L
            followUpJob = scope.launch {
                delay(delayMs)
                speakLine(
                    speaker = CommentarySpeaker.ANALYST,
                    text = analystText,
                    highExcitement = false,
                    flushQueue = false
                )
            }
        }
    }

    private fun speakLine(
        speaker: CommentarySpeaker,
        text: String,
        highExcitement: Boolean,
        flushQueue: Boolean
    ) {
        if (!enabled || !ttsReady || volume <= 0.02f) return
        runCatching {
            val engine = tts ?: return@runCatching
            val pitch = when (speaker) {
                CommentarySpeaker.LEAD -> style.leadPitch + if (highExcitement) 0.11f else 0f
                CommentarySpeaker.ANALYST -> 0.84f
            }
            val rate = when (speaker) {
                CommentarySpeaker.LEAD -> style.leadRate + if (highExcitement) 0.09f else 0f
                CommentarySpeaker.ANALYST -> 0.96f
            }
            engine.setPitch(pitch.coerceIn(0.75f, 1.35f))
            engine.setSpeechRate(rate.coerceIn(0.85f, 1.30f))
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
            }
            val mode = if (flushQueue) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(text, mode, params, "epitch_audio_${++utteranceCounter}")
        }
    }

    fun release() {
        followUpJob?.cancel()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ttsReady = false
    }

    private fun pick(vararg lines: String): String = lines[Random.nextInt(lines.size)]

    private fun generateDialogue(
        event: MatchCommentaryEvent,
        s: CommentaryStyle
    ): Triple<String?, String?, Boolean> = when (event) {

        is MatchCommentaryEvent.KickOff -> when (s) {
            CommentaryStyle.PETER_DRURY -> Triple(
                "Under the towering tiers of Spotify Camp Nou, the stage is set — every touch carries weight, every pass carries promise. We are underway!",
                "Notice how high the front line is holding its shape early on — they want to compress the midfield before the opposition can settle.",
                false
            )
            CommentaryStyle.MARTIN_TYLER -> Triple(
                "And we kick off. A measured start in front of a massive crowd here.",
                "Early signs show a compact mid-block — they're happy to cede possession outside dangerous zones and protect the box.",
                false
            )
            CommentaryStyle.JON_CHAMPION -> Triple(
                "The whistle blows and we're off — high tempo right from the first ten seconds!",
                "They're pressing in pairs whenever the ball goes wide — trying to force a hurried clearance.",
                false
            )
            CommentaryStyle.RAY_HUDSON -> Triple(
                "We are rolling, magisterial! The atmosphere is electric and the ball is alive!",
                "They're looking to switch play quickly from flank to flank to stretch the defensive block.",
                false
            )
        }

        is MatchCommentaryEvent.ThroughBall -> when (s) {
            CommentaryStyle.PETER_DRURY -> Triple(
                pick(
                    "Threaded through a needle's eye into space by ${event.passer} for ${event.receiver}!",
                    "A poetic ball carved straight through the defense to release ${event.receiver}!"
                ),
                "That was a smart blind-side run; the full-back got caught ball-watching and left the channel wide open.",
                false
            )
            CommentaryStyle.MARTIN_TYLER -> Triple(
                pick(
                    "Clever disguised pass from ${event.passer} into the path of ${event.receiver}.",
                    "Into the box — ${event.receiver} times the run perfectly onto ${event.passer}'s pass."
                ),
                null,
                false
            )
            CommentaryStyle.JON_CHAMPION -> Triple(
                pick(
                    "Quick one-two on the edge of the area, ${event.passer} slides it into space for ${event.receiver}!",
                    "Split right open by ${event.passer} — ${event.receiver} is away!"
                ),
                null,
                false
            )
            CommentaryStyle.RAY_HUDSON -> Triple(
                pick(
                    "Oh, velvet pass from ${event.passer}! Carving open the turf for ${event.receiver}!",
                    "Precision like a Swiss watch from ${event.passer} to unlock ${event.receiver}!"
                ),
                null,
                false
            )
        }

        is MatchCommentaryEvent.SkillMove -> when (s) {
            CommentaryStyle.PETER_DRURY -> Triple(
                if (event.isMessi) "Messi dances through shadows — pure artistry on the Spotify Camp Nou grass!"
                else "Silk and audacity from ${event.player} to glide past the challenge!",
                null,
                false
            )
            CommentaryStyle.MARTIN_TYLER -> Triple(
                if (event.isMessi) "Superb close control from Lionel Messi — effortless balance."
                else "Neat drop of the shoulder by ${event.player} to open up a yard of space.",
                null,
                false
            )
            CommentaryStyle.JON_CHAMPION -> Triple(
                "Sharp footwork from ${event.player} — leaves his marker flat-footed!",
                null,
                false
            )
            CommentaryStyle.RAY_HUDSON -> Triple(
                if (event.isMessi) "Oh, velvet touch from Lionel Messi! Dancing past a challenge like it's pure magic!"
                else "Oh, velvet touch! ${event.player} dancing past a challenge with liquid silk!",
                "Brilliant close control under pressure there — he kept his balance just enough to open the lane.",
                false
            )
        }

        is MatchCommentaryEvent.Shot -> when (s) {
            CommentaryStyle.PETER_DRURY -> Triple(
                pick(
                    "Threaded into space... ${event.shooter} strikes cleanly across the goal — oh, inches from the upright!",
                    "${event.shooter} unleashes a venomous drive toward the far corner!"
                ),
                if (event.isStunning) "That was a smart blind-side run; the full-back got caught ball-watching and left the channel wide open." else null,
                event.isStunning
            )
            CommentaryStyle.MARTIN_TYLER -> Triple(
                pick(
                    "Into the box... low strike from ${event.shooter}!",
                    "${event.shooter} takes aim from the edge of the area!"
                ),
                null,
                event.isStunning
            )
            CommentaryStyle.JON_CHAMPION -> Triple(
                pick(
                    "Quick one-two on the edge of the area, curling effort by ${event.shooter} toward the far post!",
                    "${event.shooter} lets fly with real venom!"
                ),
                if (event.isStunning) "Great tempo in tight spaces, though leaning back slightly can lift the finish." else null,
                event.isStunning
            )
            CommentaryStyle.RAY_HUDSON -> Triple(
                pick(
                    "Dancing past a challenge and ${event.shooter} unleashes a rocket!",
                    "${event.shooter} whips a scorching curler toward the corner!"
                ),
                "Brilliant close control under pressure there — he kept his balance just enough to get the shot off.",
                event.isStunning
            )
        }

        is MatchCommentaryEvent.KeeperSave -> when (s) {
            CommentaryStyle.PETER_DRURY -> Triple(
                "Magnificent intervention from ${event.keeper}! Fingertips of iron deny ${event.shooter}!",
                "Good body position from the goalkeeper there — stayed big and didn't go down early.",
                true
            )
            CommentaryStyle.MARTIN_TYLER -> Triple(
                "Into the box... low strike — and a strong stop by ${event.keeper}! Parry away from danger.",
                "Good body position from the goalkeeper there — stayed big and didn't go down early.",
                true
            )
            CommentaryStyle.JON_CHAMPION -> Triple(
                "Strong reflexes from ${event.keeper} to ${if (event.parried) "parry" else "hold"} ${event.shooter}'s drive!",
                "Notice how the keeper set his feet before the strike and pushed it safely away from the danger zone.",
                true
            )
            CommentaryStyle.RAY_HUDSON -> Triple(
                "Defying gravity! ${event.keeper} throws himself across the frame to rob ${event.shooter}!",
                "Superb goalkeeping agility — read the hips of the striker and closed down the angle.",
                true
            )
        }

        is MatchCommentaryEvent.WoodworkHit -> when (s) {
            CommentaryStyle.PETER_DRURY -> Triple(
                "Struck cleanly across the goal — oh, off the upright! The woodwork shudders!",
                "That was a smart blind-side run; the full-back got caught ball-watching and left the channel wide open.",
                true
            )
            CommentaryStyle.MARTIN_TYLER -> Triple(
                "Off the frame of the goal! ${event.shooter} is agonizingly close!",
                "Inches lower and the keeper had no chance at all — terrific technique on the strike.",
                true
            )
            CommentaryStyle.JON_CHAMPION -> Triple(
                "Curling effort toward the far post — clatters the woodwork!",
                "Great tempo in tight spaces, though leaning back slightly took a fraction off the dip.",
                true
            )
            CommentaryStyle.RAY_HUDSON -> Triple(
                "Oh, velvet touch! Dancing past a challenge and unleashing a rocket — oooh, off the post!",
                "Brilliant close control under pressure there — he kept his balance just enough to get the shot off.",
                true
            )
        }

        is MatchCommentaryEvent.GoalScored -> when (s) {
            CommentaryStyle.PETER_DRURY -> Triple(
                if (event.isMessi) "GOALLLL! Lionel Messi! Pure poetry in motion! A moment frozen in time in front of a roaring stadium!"
                else "GOALLLL! ${event.scorer}! Pure poetry in motion! A moment frozen in time in front of a roaring stadium!",
                "Look at the timing of the third-man run — the defender committed to the ball carrier a split second too early.",
                true
            )
            CommentaryStyle.MARTIN_TYLER -> Triple(
                if (event.isMessi) "It's in! Lionel Messi with a clinical finish right into the corner — and that changes the complexion of the match!"
                else "It's in! Clinical finish by ${event.scorer} right into the corner — and that changes the complexion of the match!",
                "Once they won the second ball in midfield, the transition was immediate and ruthless.",
                true
            )
            CommentaryStyle.JON_CHAMPION -> Triple(
                if (event.isMessi) "WHAT A STRIKE by Lionel Messi! Hammered home and the crowd erupts!"
                else "WHAT A STRIKE from ${event.scorer}! Hammered home and the crowd erupts!",
                "That came from winning the duel on the touchline and attacking the space before the back four could reset.",
                true
            )
            CommentaryStyle.RAY_HUDSON -> Triple(
                if (event.isMessi) "SCORCHING GOAL from Lionel Messi! Sensational, outrageous finish — pure magic on the grass!"
                else "SCORCHING GOAL by ${event.scorer}! Sensational, outrageous finish — pure magic on the grass!",
                "He spotted the goalkeeper's weight shifting to the near post and picked the far corner cleanly.",
                true
            )
        }

        is MatchCommentaryEvent.SetPiece -> if (event.typeLabel.contains("FREE", ignoreCase = true) || event.typeLabel.contains("FOUL", ignoreCase = true)) {
            when (s) {
                CommentaryStyle.PETER_DRURY -> Triple(
                    "The referee blows the whistle — a firm challenge stops the play right there.",
                    "Late arrival in the challenge — good decision to halt momentum before tempers flare.",
                    false
                )
                CommentaryStyle.MARTIN_TYLER -> Triple(
                    "Free kick given right there — a mistimed tackle breaks up the rhythm.",
                    "A necessary stop to reset their defensive shape after losing possession.",
                    false
                )
                CommentaryStyle.JON_CHAMPION -> Triple(
                    "Whistle goes — heavy contact in the challenge.",
                    "They tried to snuff out the counter early — a clear foul to halt the break.",
                    false
                )
                CommentaryStyle.RAY_HUDSON -> Triple(
                    "Oof, crunching contact — the referee steps in immediately!",
                    "Over-committed into the tackle — gives the attacking side a chance to relieve pressure.",
                    false
                )
            }
        } else {
            Triple(
                "${event.typeLabel} for ${event.teamName}.",
                if (event.typeLabel.contains("CORNER", ignoreCase = true)) {
                    "Watch the movement at the near post — they love pulling the center-backs out to open the far side."
                } else null,
                false
            )
        }

        is MatchCommentaryEvent.HalfTime -> Triple(
            "Half-time at Spotify Camp Nou: ${event.homeName} ${event.homeGoals}, ${event.awayName} ${event.awayGoals}.",
            "An absorbing first half — expect tactical adjustments and fresh legs after the interval as the tempo tells.",
            false
        )

        is MatchCommentaryEvent.FullTime -> Triple(
            "Full time! ${event.homeName} ${event.homeGoals}, ${event.awayName} ${event.awayGoals} under the lights of Camp Nou!",
            "Clinical transitions, disciplined spacing, and genuine match-winning quality right to the final whistle.",
            true
        )

        is MatchCommentaryEvent.TacticalShift -> Triple(
            null,
            "Tactical shift on the touchline — moving into ${event.formationName} with ${event.playstyleName} to alter the pressing triggers.",
            false
        )

        is MatchCommentaryEvent.StaminaDrop -> Triple(
            null,
            "Pitch-side observation: ${event.player} is showing signs of fatigue — fresh legs from the bench could swing the momentum.",
            false
        )
    }
}
