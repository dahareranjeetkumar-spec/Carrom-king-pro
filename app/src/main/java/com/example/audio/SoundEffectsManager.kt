package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var isMuted: Boolean = false

    private val sampleRate = 22050

    fun playStrikerHit(intensity: Float = 0.8f) {
        if (isMuted) return
        val clamped = intensity.coerceIn(0.2f, 1.0f)
        playTone(
            durationMs = 55,
            baseFreq = 260.0 + clamped * 140.0,
            overtoneFreq = 780.0,
            decayRate = 52.0,
            amplitude = 0.55 * clamped
        )
    }

    fun playCoinCollision(intensity: Float = 0.6f) {
        if (isMuted) return
        val clamped = intensity.coerceIn(0.15f, 1.0f)
        playTone(
            durationMs = 42,
            baseFreq = 580.0 + clamped * 220.0,
            overtoneFreq = 1350.0,
            decayRate = 75.0,
            amplitude = 0.45 * clamped
        )
    }

    fun playWallBounce(intensity: Float = 0.5f) {
        if (isMuted) return
        val clamped = intensity.coerceIn(0.15f, 1.0f)
        playTone(
            durationMs = 48,
            baseFreq = 165.0 + clamped * 45.0,
            overtoneFreq = 340.0,
            decayRate = 60.0,
            amplitude = 0.40 * clamped
        )
    }

    fun playPocketDrop() {
        if (isMuted) return
        playSequence(
            listOf(
                ToneNote(320.0, 55, 0.45, 36.0),
                ToneNote(195.0, 85, 0.50, 28.0)
            )
        )
    }

    fun playFoul() {
        if (isMuted) return
        playSequence(
            listOf(
                ToneNote(240.0, 110, 0.45, 14.0),
                ToneNote(175.0, 160, 0.45, 12.0)
            )
        )
    }

    fun playQueenCover() {
        if (isMuted) return
        playSequence(
            listOf(
                ToneNote(523.25, 80, 0.40, 18.0),
                ToneNote(659.25, 80, 0.42, 18.0),
                ToneNote(783.99, 140, 0.48, 12.0)
            )
        )
    }

    fun playCoinReward() {
        if (isMuted) return
        playSequence(
            listOf(
                ToneNote(880.0, 70, 0.36, 22.0),
                ToneNote(1174.66, 120, 0.42, 15.0)
            )
        )
    }

    fun playVictory() {
        if (isMuted) return
        playSequence(
            listOf(
                ToneNote(523.25, 95, 0.40, 14.0),
                ToneNote(659.25, 95, 0.42, 14.0),
                ToneNote(783.99, 95, 0.44, 14.0),
                ToneNote(1046.50, 220, 0.50, 8.0)
            )
        )
    }

    private data class ToneNote(
        val freq: Double,
        val durationMs: Int,
        val amplitude: Double,
        val decay: Double
    )

    private fun playTone(
        durationMs: Int,
        baseFreq: Double,
        overtoneFreq: Double,
        decayRate: Double,
        amplitude: Double
    ) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-decayRate * t)
                val wave = 0.72 * sin(2.0 * PI * baseFreq * t) +
                    0.28 * sin(2.0 * PI * overtoneFreq * t)
                samples[i] = (wave * env * amplitude * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writePcm(samples)
        }
    }

    private fun playSequence(notes: List<ToneNote>) {
        scope.launch {
            val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
            val samples = ShortArray(totalSamples)
            var offset = 0
            for (note in notes) {
                val count = (sampleRate * note.durationMs) / 1000
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-note.decay * t)
                    val wave = 0.8 * sin(2.0 * PI * note.freq * t) +
                        0.2 * sin(2.0 * PI * note.freq * 2.0 * t)
                    samples[offset + i] = (wave * env * note.amplitude * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += count
            }
            writePcm(samples)
        }
    }

    private fun writePcm(samples: ShortArray) {
        try {
            val bufferBytes = samples.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioContentTypeCompat)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes.coerceAtLeast(AudioTrack.getMinBufferSize(
                    sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
                )))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate + 60L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio device unavailable in headless/test environments
        }
    }

    private companion object {
        const val AudioContentTypeCompat = AudioAttributes.CONTENT_TYPE_SONIFICATION
    }
}
