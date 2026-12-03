package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Offline Stadium Sound Engine inspired by Spotify Camp Nou matchdays:
 * - Continuous streaming pink-noise crowd murmur + rhythmic supporter chant swells
 *   that rise dynamically when attacks enter the final third / penalty box.
 * - Optional local `.mp3`/`.wav` drop-in audio overrides in `<appFiles>/audio/`
 *   with zero-dependency procedural synthesis fallback.
 * - Independent Master, Crowd & Fans, and Pitch SFX volume mixing.
 */
class MatchAudioEngine(private val context: Context? = null) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile var masterVolume: Float = 0.90f
    @Volatile var sfxVolume: Float = 0.85f
    @Volatile var crowdVolume: Float = 0.78f
    @Volatile var matchTension: Float = 0.15f // 0..1 rises in final third & penalty box

    private val sampleRate = 22050
    private var crowdBedJob: Job? = null
    @Volatile private var crowdRunning = false

    private val effectiveSfx: Float get() = (masterVolume * sfxVolume).coerceIn(0f, 1f)
    private val effectiveCrowd: Float get() = (masterVolume * crowdVolume).coerceIn(0f, 1f)

    fun updateMatchTension(tension: Float) {
        matchTension = tension.coerceIn(0f, 1f)
    }

    /**
     * Starts continuous low-frequency Camp Nou stadium murmur, chatter, and rhythmic fan chants.
     */
    fun startCrowdAtmosphere() {
        if (crowdRunning) return
        crowdRunning = true
        crowdBedJob = scope.launch {
            runCatching {
                val chunkSamples = sampleRate / 10 // 100ms chunks for responsive tension swell
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, chunkSamples * 4))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val buf = ShortArray(chunkSamples)

                // Pink-noise low-pass filter state for warm stadium bowl acoustics
                var b0 = 0f
                var b1 = 0f
                var b2 = 0f
                var sampleIndex = 0L

                while (isActive && crowdRunning) {
                    val baseGain = effectiveCrowd
                    val tension = matchTension
                    val dynamicGain = baseGain * (0.14f + tension * 0.24f)

                    for (i in 0 until chunkSamples) {
                        val t = (sampleIndex + i).toFloat() / sampleRate
                        val white = Random.nextFloat() * 2f - 1f
                        b0 = 0.996f * b0 + white * 0.055f
                        b1 = 0.975f * b1 + white * 0.11f
                        b2 = 0.880f * b2 + white * 0.18f
                        val murmur = (b0 + b1 * 0.65f + b2 * 0.30f) * 0.55f

                        // Rhythmic Camp Nou supporter chant cadence (cyclic swell every ~7.5 seconds)
                        val chantCycle = sin(2.0 * PI * 0.135 * t).toFloat()
                        val chantEnv = ((chantCycle + 0.35f) / 1.35f).coerceIn(0f, 1f)
                        val chantBeat = (0.5f + 0.5f * sin(2.0 * PI * 1.95 * t).toFloat())
                        val chantHarmony = (
                            0.45f * sin(2.0 * PI * 196.0 * t).toFloat() +
                                0.35f * sin(2.0 * PI * 246.94 * t).toFloat() +
                                0.20f * sin(2.0 * PI * 293.66 * t).toFloat()
                            ) * chantEnv * chantBeat * (0.14f + tension * 0.16f)

                        // Anticipation swell when ball enters penalty box
                        val swell = sin(2.0 * PI * 320.0 * t).toFloat() * tension * tension * 0.08f

                        val sample = ((murmur + chantHarmony + swell) * dynamicGain).coerceIn(-0.92f, 0.92f)
                        buf[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                    }
                    sampleIndex += chunkSamples
                    track.write(buf, 0, chunkSamples)
                }

                track.stop()
                track.release()
            }
        }
    }

    fun stopCrowdAtmosphere() {
        crowdRunning = false
        crowdBedJob?.cancel()
        crowdBedJob = null
    }

    fun playKick(power: Float = 0.6f, stunning: Boolean = false) {
        val g = effectiveSfx
        if (g <= 0.02f) return
        if (!stunning && tryPlayLocalOverride("kick", g * (0.6f + 0.4f * power))) return

        val p = power.coerceIn(0.2f, 1.0f)
        val dur = if (stunning) 0.22f else (0.09f + p * 0.05f)
        val startFreq = if (stunning) 240f else (130f + p * 65f)
        playSynth(dur, g * (0.55f + 0.45f * p)) { t ->
            val env = exp(-t * if (stunning) 15f else 26f)
            val freq = startFreq * exp(-t * 16f) + 42f
            val leatherThump = sin(2.0 * PI * freq * t).toFloat()
            val transientPop = if (t < 0.022f) (Random.nextFloat() * 2f - 1f) * (1f - t / 0.022f) * (if (stunning) 0.65f else 0.35f) else 0f
            val stunningRing = if (stunning) 0.22f * sin(2.0 * PI * 520.0 * t).toFloat() * exp(-t * 22f) else 0f
            (leatherThump * 0.85f + transientPop + stunningRing) * env
        }
    }

    fun playBounce(intensity: Float = 0.5f) {
        val g = effectiveSfx * (0.28f * intensity.coerceIn(0f, 1f))
        if (g <= 0.02f) return
        playSynth(0.065f, g) { t ->
            val env = exp(-t * 42f)
            val freq = 115f * exp(-t * 18f) + 38f
            sin(2.0 * PI * freq * t).toFloat() * env
        }
    }

    fun playTackle() {
        val g = effectiveSfx
        if (g <= 0.02f) return
        playSynth(0.18f, g * 0.55f) { t ->
            val rise = (t / 0.03f).coerceAtMost(1f)
            val decay = exp(-t * 14f)
            val turfScrape = (Random.nextFloat() * 2f - 1f) * 0.65f
            val bodyThud = sin(2.0 * PI * (95.0 * exp(-t * 12f) + 35.0) * t).toFloat() * 0.45f
            (turfScrape + bodyThud) * rise * decay
        }
    }

    fun playNetSwish() {
        val g = effectiveSfx
        if (g <= 0.02f) return
        playSynth(0.30f, g * 0.68f) { t ->
            val env = (t / 0.025f).coerceAtMost(1f) * exp(-t * 9.0f)
            val rustle = (Random.nextFloat() * 2f - 1f) * 0.58f
            val cord = sin(2.0 * PI * 320.0 * t).toFloat() * 0.22f * exp(-t * 16f)
            (rustle + cord) * env
        }
    }

    fun playPostClang() {
        val g = effectiveSfx
        if (g <= 0.02f) return
        playSynth(0.36f, g * 0.80f) { t ->
            val env = exp(-t * 8.5f)
            val m1 = sin(2.0 * PI * 680.0 * t).toFloat()
            val m2 = 0.62f * sin(2.0 * PI * 1140.0 * t).toFloat()
            val m3 = 0.35f * sin(2.0 * PI * 1860.0 * t).toFloat()
            (m1 + m2 + m3) * 0.42f * env
        }
    }

    fun playWhistle(longBlast: Boolean = false) {
        val g = effectiveSfx
        if (g <= 0.02f) return
        if (tryPlayLocalOverride("whistle", g * 0.65f)) return

        val dur = if (longBlast) 0.56f else 0.24f
        playSynth(dur, g * 0.52f) { t ->
            val env = when {
                t < 0.018f -> t / 0.018f
                t > dur - 0.045f -> ((dur - t) / 0.045f).coerceAtLeast(0f)
                else -> 1f
            }
            val peaMod = 1f + 0.065f * sin(2.0 * PI * 44.0 * t).toFloat()
            val carrier = sin(2.0 * PI * 2880.0 * peaMod * t).toFloat()
            val harmonic = 0.25f * sin(2.0 * PI * 5760.0 * t).toFloat()
            (carrier + harmonic) * env * 0.62f
        }
    }

    fun playCrowdGasp() {
        val g = effectiveCrowd
        if (g <= 0.02f) return
        playSynth(0.65f, g * 0.58f) { t ->
            val env = (t / 0.12f).coerceAtMost(1f) * ((0.65f - t) / 0.40f).coerceIn(0f, 1f)
            val noise = (Random.nextFloat() * 2f - 1f) * 0.52f
            val collectiveOhh = 0.26f * sin(2.0 * PI * 225.0 * t).toFloat() + 0.14f * sin(2.0 * PI * 330.0 * t).toFloat()
            (noise + collectiveOhh) * env
        }
    }

    fun playGoalRoar(isMessiSpecial: Boolean = false) {
        val g = effectiveCrowd
        if (g <= 0.02f) return
        if (tryPlayLocalOverride("goal", g * 0.88f)) return

        val dur = if (isMessiSpecial) 2.15f else 1.55f
        playSynth(dur, g * 0.80f) { t ->
            val rise = (t / 0.14f).coerceAtMost(1f)
            val decay = ((dur - t) / 0.58f).coerceIn(0f, 1f)
            val noise = (Random.nextFloat() * 2f - 1f) * 0.52f
            val crowdChord = 0.28f * sin(2.0 * PI * 261.6 * t).toFloat() +
                0.24f * sin(2.0 * PI * 392.0 * t).toFloat() +
                if (isMessiSpecial) 0.26f * sin(2.0 * PI * 523.25 * t).toFloat() else 0.12f * sin(2.0 * PI * 329.6 * t).toFloat()
            (noise + crowdChord) * rise * decay
        }
    }

    fun playUiTap() {
        val g = effectiveSfx
        if (g <= 0.02f) return
        playSynth(0.045f, g * 0.28f) { t ->
            val env = exp(-t * 65f)
            sin(2.0 * PI * 920.0 * t).toFloat() * env
        }
    }

    /**
     * Checks `<appFiles>/audio/<baseName>.mp3` or `.wav` so users can drop in custom stadium audio clips.
     */
    private fun tryPlayLocalOverride(baseName: String, volume: Float): Boolean {
        val ctx = context ?: return false
        val audioDir = File(ctx.filesDir, "audio")
        if (!audioDir.exists()) return false
        val file = listOf(File(audioDir, "$baseName.mp3"), File(audioDir, "$baseName.wav"))
            .firstOrNull { it.exists() && it.length() > 128 } ?: return false
        return runCatching {
            val mp = MediaPlayer()
            mp.setDataSource(file.absolutePath)
            val v = volume.coerceIn(0f, 1f)
            mp.setVolume(v, v)
            mp.setOnCompletionListener { it.release() }
            mp.setOnErrorListener { player, _, _ -> player.release(); true }
            mp.prepare()
            mp.start()
            true
        }.getOrDefault(false)
    }

    private fun playSynth(durationSec: Float, gain: Float, generator: (Float) -> Float) {
        scope.launch {
            runCatching {
                val count = (sampleRate * durationSec).toInt().coerceAtLeast(256)
                val pcm = ShortArray(count)
                val g = gain.coerceIn(0f, 1f)
                for (i in 0 until count) {
                    val t = i.toFloat() / sampleRate
                    val sample = (generator(t) * g).coerceIn(-1f, 1f)
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                delay((durationSec * 1000).toLong() + 80L)
                track.stop()
                track.release()
            }
        }
    }
}
