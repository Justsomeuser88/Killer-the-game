package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class MusicMood {
    MENU_NOIR,
    CITY_AMBIENT,
    PURSUIT_SIREN,
    HUNDRED_ESCALATION,
    COURTROOM_SOLEMN,
    PRISON_INDUSTRIAL,
    SURAT_DUSK
}

enum class SfxType {
    FOOTSTEP_SOFT,
    FOOTSTEP_RUN,
    TAKEDOWN_IMPACT,
    ALERT_STING,
    POLICE_SIREN_PING,
    DIALOGUE_BEEP,
    MISSION_COMPLETE,
    GAVEL_STRIKE,
    HANDCUFF_CLICK,
    UI_CLICK
}

/**
 * Self-contained procedural PCM audio synthesizer for noir soundtrack,
 * city rain ambience, police sirens, footsteps, and cutscene music cues.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var musicVolume: Float = 0.65f

    @Volatile
    var sfxVolume: Float = 0.80f

    @Volatile
    private var currentMood: MusicMood = MusicMood.MENU_NOIR

    @Volatile
    private var rainAmbienceLevel: Float = 0.35f

    private val sampleRate = 22050

    fun setMood(mood: MusicMood, rainIntensity: Float = 0.25f) {
        currentMood = mood
        rainAmbienceLevel = rainIntensity.coerceIn(0f, 1f)
        if (musicJob == null || musicJob?.isActive != true) {
            startMusicLoop()
        }
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            runCatching { track.play() }

            val chunkSize = 2048
            val buffer = ShortArray(chunkSize)
            var sampleIndex = 0L
            var lpNoise = 0.0

            try {
                while (isActive) {
                    val vol = musicVolume
                    val mood = currentMood
                    val rain = rainAmbienceLevel
                    for (i in 0 until chunkSize) {
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        sampleIndex++

                        if (vol <= 0.01f) {
                            buffer[i] = 0
                            continue
                        }

                        // Filtered rain/city noise floor
                        val white = Random.nextDouble(-1.0, 1.0)
                        lpNoise = lpNoise * 0.92 + white * 0.08
                        var signal = lpNoise * rain * 0.18

                        signal += when (mood) {
                            MusicMood.MENU_NOIR -> {
                                val bass = sin(2.0 * PI * 55.0 * t) * 0.28
                                val fifth = sin(2.0 * PI * 82.41 * t) * 0.16
                                val minor3 = sin(2.0 * PI * 130.81 * t) * (0.08 + 0.06 * sin(t * 0.5))
                                (bass + fifth + minor3) * (0.75 + 0.25 * sin(t * 0.7))
                            }
                            MusicMood.CITY_AMBIENT -> {
                                val hum = sin(2.0 * PI * 65.41 * t) * 0.18
                                val pulse = sin(2.0 * PI * 98.0 * t) * (0.07 + 0.05 * sin(t * 1.1))
                                hum + pulse
                            }
                            MusicMood.PURSUIT_SIREN -> {
                                val sirenFreq = 580.0 + 210.0 * sin(2.0 * PI * 1.45 * t)
                                val siren = sin(2.0 * PI * sirenFreq * t) * 0.14
                                val bassPulse = sin(2.0 * PI * 73.42 * t) * (0.25 * (0.5 + 0.5 * sin(2.0 * PI * 3.0 * t)))
                                siren + bassPulse
                            }
                            MusicMood.HUNDRED_ESCALATION -> {
                                val drone = sin(2.0 * PI * 49.0 * t) * 0.30
                                val tritone = sin(2.0 * PI * 69.30 * t) * 0.16
                                val heartbeat = if ((t % 0.85) < 0.12) sin(2.0 * PI * 42.0 * t) * 0.32 else 0.0
                                drone + tritone + heartbeat
                            }
                            MusicMood.COURTROOM_SOLEMN -> {
                                val organLow = sin(2.0 * PI * 73.42 * t) * 0.24
                                val organMid = sin(2.0 * PI * 110.0 * t) * 0.14
                                val organHigh = sin(2.0 * PI * 174.61 * t) * 0.09
                                (organLow + organMid + organHigh) * (0.8 + 0.2 * sin(t * 0.4))
                            }
                            MusicMood.PRISON_INDUSTRIAL -> {
                                val metalHum = sin(2.0 * PI * 60.0 * t) * 0.20 + sin(2.0 * PI * 120.5 * t) * 0.10
                                val clank = if ((t % 3.2) < 0.06) sin(2.0 * PI * 310.0 * t) * 0.16 else 0.0
                                metalHum + clank
                            }
                            MusicMood.SURAT_DUSK -> {
                                // Warm Indian pentatonic tanpura-like drone (Sa-Pa-Sa) with emotional melody swell
                                val sa = sin(2.0 * PI * 110.0 * t) * 0.20
                                val pa = sin(2.0 * PI * 165.0 * t) * 0.14
                                val melodyFreq = when (((t / 1.8).toInt()) % 5) {
                                    0 -> 220.0
                                    1 -> 246.94
                                    2 -> 277.18
                                    3 -> 329.63
                                    else -> 220.0
                                }
                                val melody = sin(2.0 * PI * melodyFreq * t) * (0.11 * (0.6 + 0.4 * sin(t * 1.4)))
                                sa + pa + melody
                            }
                        }

                        val clamped = (signal * vol * 0.55).coerceIn(-0.95, 0.95)
                        buffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                    }
                    runCatching { track.write(buffer, 0, chunkSize) }
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun playSfx(type: SfxType) {
        val vol = sfxVolume
        if (vol <= 0.01f) return
        scope.launch {
            val durationMs = when (type) {
                SfxType.FOOTSTEP_SOFT -> 55
                SfxType.FOOTSTEP_RUN -> 75
                SfxType.TAKEDOWN_IMPACT -> 260
                SfxType.ALERT_STING -> 240
                SfxType.POLICE_SIREN_PING -> 320
                SfxType.DIALOGUE_BEEP -> 45
                SfxType.MISSION_COMPLETE -> 380
                SfxType.GAVEL_STRIKE -> 220
                SfxType.HANDCUFF_CLICK -> 160
                SfxType.UI_CLICK -> 40
            }
            val numSamples = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples.toDouble()
                val t = i.toDouble() / sampleRate.toDouble()
                val env = (1.0 - progress) * (1.0 - progress)
                val raw = when (type) {
                    SfxType.FOOTSTEP_SOFT -> Random.nextDouble(-0.35, 0.35) * env * 0.5
                    SfxType.FOOTSTEP_RUN -> (sin(2.0 * PI * 110.0 * t) * 0.4 + Random.nextDouble(-0.4, 0.4)) * env
                    SfxType.TAKEDOWN_IMPACT -> {
                        val drop = 190.0 * (1.0 - progress * 0.75)
                        (sin(2.0 * PI * drop * t) * 0.8 + Random.nextDouble(-0.35, 0.35)) * env
                    }
                    SfxType.ALERT_STING -> {
                        val f = 440.0 + 360.0 * progress
                        sin(2.0 * PI * f * t) * env * 0.7
                    }
                    SfxType.POLICE_SIREN_PING -> {
                        val f = if (progress < 0.5) 660.0 else 880.0
                        sin(2.0 * PI * f * t) * 0.55 * (1.0 - progress * 0.3)
                    }
                    SfxType.DIALOGUE_BEEP -> sin(2.0 * PI * 520.0 * t) * env * 0.25
                    SfxType.MISSION_COMPLETE -> {
                        val f = when {
                            progress < 0.33 -> 330.0
                            progress < 0.66 -> 440.0
                            else -> 554.37
                        }
                        sin(2.0 * PI * f * t) * 0.6 * (1.0 - progress * 0.25)
                    }
                    SfxType.GAVEL_STRIKE -> {
                        val knock = sin(2.0 * PI * 145.0 * t) + sin(2.0 * PI * 290.0 * t) * 0.5
                        knock * env * 0.85
                    }
                    SfxType.HANDCUFF_CLICK -> {
                        val click = sin(2.0 * PI * 1400.0 * t) * (if (progress < 0.3 || (progress > 0.5 && progress < 0.8)) 1.0 else 0.1)
                        click * env * 0.6
                    }
                    SfxType.UI_CLICK -> sin(2.0 * PI * 760.0 * t) * env * 0.35
                }
                pcm[i] = ((raw * vol * 0.7).coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
            }

            runCatching {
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
                    .setBufferSizeInBytes((numSamples * 2).coerceAtLeast(1024))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, numSamples)
                track.play()
                Thread.sleep(durationMs.toLong() + 40L)
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        musicJob?.cancel()
        musicJob = null
    }
}
