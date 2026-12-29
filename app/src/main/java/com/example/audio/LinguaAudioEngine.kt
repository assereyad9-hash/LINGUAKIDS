package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class MusicTrack {
    HOME,
    LESSONS,
    GAMES;

    companion object {
        fun fromNameSafe(name: String?): MusicTrack =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: HOME
    }
}

enum class SoundEffect {
    BUTTON_TAP,
    CORRECT,
    INCORRECT,
    XP_REWARD,
    LESSON_COMPLETE,
    LEVEL_COMPLETE,
    ACHIEVEMENT_UNLOCKED,
}

/**
 * Original synthesized PCM audio engine for LinguaKids.
 * Produces gentle soft-piano, bell, and marimba educational melodies (zero copyrighted files)
 * plus crisp sound effects with lifecycle pause/resume and independent volume controls.
 */
class LinguaAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile private var musicEnabled = true
    @Volatile private var musicVolume = 0.35f
    @Volatile private var sfxEnabled = true
    @Volatile private var sfxVolume = 0.7f
    @Volatile private var currentTrack: MusicTrack = MusicTrack.HOME
    @Volatile private var inForeground = true

    private var musicJob: Job? = null
    private var musicTrackPlayer: AudioTrack? = null

    private val trackCache = mutableMapOf<MusicTrack, ShortArray>()
    private val sfxCache = mutableMapOf<SoundEffect, ShortArray>()

    fun updateSettings(
        musicEnabled: Boolean,
        musicVolume: Float,
        sfxEnabled: Boolean,
        sfxVolume: Float,
        preferredTrack: MusicTrack? = null,
    ) {
        val trackChanged = preferredTrack != null && preferredTrack != currentTrack
        this.musicEnabled = musicEnabled
        this.musicVolume = musicVolume.coerceIn(0f, 1f)
        this.sfxEnabled = sfxEnabled
        this.sfxVolume = sfxVolume.coerceIn(0f, 1f)
        if (preferredTrack != null) {
            currentTrack = preferredTrack
        }
        if (!musicEnabled || !inForeground) {
            stopMusicPlayback()
        } else if (trackChanged || musicJob?.isActive != true) {
            startMusicPlayback()
        }
    }

    fun setTrack(track: MusicTrack) {
        if (currentTrack == track && musicJob?.isActive == true) return
        currentTrack = track
        if (musicEnabled && inForeground) {
            startMusicPlayback()
        }
    }

    fun onForeground() {
        inForeground = true
        if (musicEnabled) startMusicPlayback()
    }

    fun onBackground() {
        inForeground = false
        stopMusicPlayback()
    }

    fun playSfx(effect: SoundEffect) {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        val vol = sfxVolume
        scope.launch {
            try {
                val pcm = sfxCache.getOrPut(effect) { synthesizeSfx(effect) }
                val scaled = scalePcm(pcm, vol * 0.65f)
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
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
                    .setBufferSizeInBytes(maxOf(minBuf, scaled.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(scaled, 0, scaled.size)
                track.play()
                val durationMs = (scaled.size * 1000L) / sampleRate + 80L
                kotlinx.coroutines.delay(durationMs)
                track.release()
            } catch (_: Exception) {
                // Gracefully ignore audio errors on headless/muted devices
            }
        }
    }

    private fun startMusicPlayback() {
        stopMusicPlayback()
        val trackToPlay = currentTrack
        musicJob = scope.launch {
            try {
                val rawLoop = trackCache.getOrPut(trackToPlay) { synthesizeMusicLoop(trackToPlay) }
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(maxOf(minBuf, 4096))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                musicTrackPlayer = track
                track.play()

                val chunkSize = 1024
                var offset = 0
                val buffer = ShortArray(chunkSize)
                while (isActive && musicEnabled && inForeground) {
                    val vol = (musicVolume * 0.28f).coerceIn(0f, 0.35f)
                    for (i in 0 until chunkSize) {
                        val s = rawLoop[offset]
                        buffer[i] = (s * vol).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        offset++
                        if (offset >= rawLoop.size) offset = 0
                    }
                    val written = track.write(buffer, 0, chunkSize)
                    if (written < 0) break
                }
                track.stop()
                track.release()
                if (musicTrackPlayer === track) musicTrackPlayer = null
            } catch (_: Exception) {
                // Safe fallback if audio device unavailable
            }
        }
    }

    private fun stopMusicPlayback() {
        musicJob?.cancel()
        musicJob = null
        try {
            musicTrackPlayer?.pause()
            musicTrackPlayer?.flush()
            musicTrackPlayer?.release()
        } catch (_: Exception) {
        } finally {
            musicTrackPlayer = null
        }
    }

    fun release() {
        stopMusicPlayback()
        scope.cancel()
    }

    private fun scalePcm(src: ShortArray, gain: Float): ShortArray {
        val out = ShortArray(src.size)
        for (i in src.indices) {
            out[i] = (src[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeMusicLoop(track: MusicTrack): ShortArray {
        // Note frequencies (Hz)
        val notes = when (track) {
            // Sunny Home: gentle music-box C major lullaby
            MusicTrack.HOME -> doubleArrayOf(
                523.25, 659.25, 783.99, 659.25,
                587.33, 698.46, 880.00, 698.46,
                523.25, 659.25, 1046.50, 783.99,
                659.25, 587.33, 523.25, 0.0,
            )
            // Calm Lessons: serene G major marimba arpeggio
            MusicTrack.LESSONS -> doubleArrayOf(
                392.00, 493.88, 587.33, 783.99,
                440.00, 523.25, 659.25, 523.25,
                392.00, 493.88, 659.25, 587.33,
                440.00, 493.88, 392.00, 0.0,
            )
            // Playful Games: cheerful F major glockenspiel bounce
            MusicTrack.GAMES -> doubleArrayOf(
                523.25, 698.46, 880.00, 698.46,
                783.99, 880.00, 1046.50, 880.00,
                698.46, 783.99, 880.00, 698.46,
                587.33, 698.46, 523.25, 0.0,
            )
        }
        val bass = when (track) {
            MusicTrack.HOME -> doubleArrayOf(130.81, 146.83, 130.81, 196.00)
            MusicTrack.LESSONS -> doubleArrayOf(196.00, 164.81, 146.83, 196.00)
            MusicTrack.GAMES -> doubleArrayOf(174.61, 196.00, 220.00, 174.61)
        }
        val beatSec = when (track) {
            MusicTrack.HOME -> 0.44
            MusicTrack.LESSONS -> 0.50
            MusicTrack.GAMES -> 0.30
        }
        val beatSamples = (sampleRate * beatSec).toInt()
        val totalSamples = beatSamples * notes.size
        val out = ShortArray(totalSamples)

        for (step in notes.indices) {
            val freq = notes[step]
            val bassFreq = bass[(step / 4) % bass.size]
            val start = step * beatSamples
            for (i in 0 until beatSamples) {
                val t = i.toDouble() / sampleRate
                var sample = 0.0
                if (freq > 0.0) {
                    val env = (1.0 - exp(-t * 55.0)) * exp(-t * (if (track == MusicTrack.GAMES) 6.5 else 3.8))
                    // Soft bell + warm piano harmonic blend
                    sample += env * (
                        0.72 * sin(2.0 * PI * freq * t) +
                            0.20 * sin(2.0 * PI * freq * 2.0 * t) +
                            0.08 * sin(2.0 * PI * freq * 3.0 * t)
                        )
                }
                // Warm gentle bass pad
                val bassPhase = (step % 4) * beatSec + t
                val bassEnv = (1.0 - exp(-bassPhase * 12.0)) * exp(-bassPhase * 1.4)
                sample += 0.32 * bassEnv * sin(2.0 * PI * bassFreq * t)

                val value = (sample * 16000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                out[start + i] = value.toShort()
            }
        }
        return out
    }

    private fun synthesizeSfx(effect: SoundEffect): ShortArray {
        val sequence: List<Pair<Double, Double>> = when (effect) {
            SoundEffect.BUTTON_TAP -> listOf(660.0 to 0.055)
            SoundEffect.CORRECT -> listOf(523.25 to 0.09, 659.25 to 0.09, 783.99 to 0.22)
            SoundEffect.INCORRECT -> listOf(310.0 to 0.12, 246.94 to 0.18)
            SoundEffect.XP_REWARD -> listOf(659.25 to 0.07, 783.99 to 0.07, 987.77 to 0.07, 1318.51 to 0.22)
            SoundEffect.LESSON_COMPLETE -> listOf(523.25 to 0.10, 659.25 to 0.10, 783.99 to 0.10, 1046.50 to 0.32)
            SoundEffect.LEVEL_COMPLETE -> listOf(440.0 to 0.10, 554.37 to 0.10, 659.25 to 0.10, 880.0 to 0.36)
            SoundEffect.ACHIEVEMENT_UNLOCKED -> listOf(587.33 to 0.09, 783.99 to 0.09, 987.77 to 0.09, 1174.66 to 0.12, 1567.98 to 0.35)
        }
        val totalSamples = sequence.sumOf { (sampleRate * it.second).toInt() }
        val out = ShortArray(totalSamples)
        var cursor = 0
        for ((freq, dur) in sequence) {
            val count = (sampleRate * dur).toInt()
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = (1.0 - exp(-t * 140.0)) * exp(-t * (if (effect == SoundEffect.BUTTON_TAP) 24.0 else 7.0))
                val wave = 0.78 * sin(2.0 * PI * freq * t) + 0.22 * sin(2.0 * PI * freq * 2.0 * t)
                val v = (env * wave * 24000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                if (cursor < out.size) out[cursor++] = v.toShort()
            }
        }
        return out
    }
}
