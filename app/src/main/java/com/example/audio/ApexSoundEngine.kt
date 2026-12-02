package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure-Kotlin real-time PCM polyphonic synthesizer for ApexOS system sounds
 * (Windows-11-inspired startup chime, login swell, clicks, window transitions, shutdown chord).
 */
class ApexSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    fun playStartupChime(volume: Float, enabled: Boolean) {
        if (!enabled || volume <= 0.02f) return
        scope.launch {
            // Shimmering 4-step futuristic ascending neon chord (Fmaj9 -> Cmaj9)
            val durationSec = 1.65
            val totalSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(totalSamples)

            data class Note(val freq: Double, val startSec: Double, val durSec: Double, val gain: Double)
            val notes = listOf(
                Note(261.63, 0.00, 1.35, 0.24), // C4
                Note(329.63, 0.10, 1.30, 0.22), // E4
                Note(392.00, 0.20, 1.25, 0.24), // G4
                Note(493.88, 0.34, 1.20, 0.20), // B4
                Note(587.33, 0.46, 1.15, 0.22), // D5
                Note(783.99, 0.58, 1.05, 0.16)  // G5 shimmer
            )

            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                var mix = 0.0
                for (n in notes) {
                    val localT = t - n.startSec
                    if (localT >= 0.0 && localT <= n.durSec) {
                        val attack = (localT / 0.06).coerceIn(0.0, 1.0)
                        val decay = exp(-localT * 2.4)
                        val fundamental = sin(2.0 * PI * n.freq * localT)
                        val harmonic = 0.28 * sin(2.0 * PI * (n.freq * 2.0) * localT)
                        mix += (fundamental + harmonic) * attack * decay * n.gain
                    }
                }
                val scaled = (mix * volume.coerceIn(0f, 1f) * 0.85).coerceIn(-0.98, 0.98)
                pcm[i] = (scaled * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(pcm)
        }
    }

    fun playLoginChime(volume: Float, enabled: Boolean) {
        if (!enabled || volume <= 0.02f) return
        scope.launch {
            val pcm = synthesizeChord(
                freqs = listOf(392.00, 523.25, 659.25, 783.99),
                staggerSec = 0.055,
                durationSec = 0.72,
                volume = volume * 0.75f
            )
            playPcmBuffer(pcm)
        }
    }

    fun playShutdownChime(volume: Float, enabled: Boolean) {
        if (!enabled || volume <= 0.02f) return
        scope.launch {
            val pcm = synthesizeChord(
                freqs = listOf(659.25, 523.25, 392.00, 261.63),
                staggerSec = 0.09,
                durationSec = 0.95,
                volume = volume * 0.7f
            )
            playPcmBuffer(pcm)
        }
    }

    fun playWindowOpen(volume: Float, enabled: Boolean) {
        if (!enabled || volume <= 0.02f) return
        scope.launch {
            val pcm = synthesizeSweep(startHz = 420.0, endHz = 680.0, durationSec = 0.11, volume = volume * 0.35f)
            playPcmBuffer(pcm)
        }
    }

    fun playWindowClose(volume: Float, enabled: Boolean) {
        if (!enabled || volume <= 0.02f) return
        scope.launch {
            val pcm = synthesizeSweep(startHz = 520.0, endHz = 280.0, durationSec = 0.10, volume = volume * 0.32f)
            playPcmBuffer(pcm)
        }
    }

    fun playClick(volume: Float, enabled: Boolean) {
        if (!enabled || volume <= 0.02f) return
        scope.launch {
            val pcm = synthesizeSweep(startHz = 950.0, endHz = 620.0, durationSec = 0.032, volume = volume * 0.22f)
            playPcmBuffer(pcm)
        }
    }

    fun playNotification(volume: Float, enabled: Boolean) {
        if (!enabled || volume <= 0.02f) return
        scope.launch {
            val pcm = synthesizeChord(
                freqs = listOf(587.33, 880.0),
                staggerSec = 0.07,
                durationSec = 0.35,
                volume = volume * 0.55f
            )
            playPcmBuffer(pcm)
        }
    }

    private fun synthesizeChord(
        freqs: List<Double>,
        staggerSec: Double,
        durationSec: Double,
        volume: Float
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var mix = 0.0
            freqs.forEachIndexed { idx, f ->
                val lt = t - idx * staggerSec
                if (lt >= 0.0) {
                    val attack = (lt / 0.025).coerceIn(0.0, 1.0)
                    val env = exp(-lt * 4.2) * attack
                    mix += (sin(2.0 * PI * f * lt) + 0.2 * sin(4.0 * PI * f * lt)) * env / freqs.size
                }
            }
            val s = (mix * volume.coerceIn(0f, 1f)).coerceIn(-0.95, 0.95)
            pcm[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private fun synthesizeSweep(
        startHz: Double,
        endHz: Double,
        durationSec: Double,
        volume: Float
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * progress
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * progress)
            val s = (sin(phase) * env * volume.coerceIn(0f, 1f)).coerceIn(-0.95, 0.95)
            pcm[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private suspend fun playPcmBuffer(pcm: ShortArray) {
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val waitMs = ((pcm.size.toDouble() / sampleRate) * 1000).toLong() + 60L
            delay(waitMs)
            track.stop()
            track.release()
        }
    }
}
