package com.example.player

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.models.SfxType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

object SoundEffectsPlayer {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playSfx(type: SfxType, volume: Float = 0.8f) {
        scope.launch {
            try {
                when (type) {
                    SfxType.IMPACT_BASS -> playImpactBass(volume)
                    SfxType.WHOOSH -> playWhoosh(volume)
                    SfxType.RISER -> playRiser(volume)
                    SfxType.CAMERA_CLICK -> playClick(volume)
                    SfxType.SWOOSH_SUBTLE -> playSwoosh(volume)
                    SfxType.ATMOSPHERE_DRONE -> playDrone(volume)
                    SfxType.GLITCH_HIT -> playGlitchHit(volume)
                    SfxType.CASH_REGISTER -> playCashRegister(volume)
                    SfxType.POP_BUBBLE -> playPopBubble(volume)
                    SfxType.DING_BELL -> playDingBell(volume)
                }
            } catch (e: Exception) {
                // Ignore audio hardware errors
            }
        }
    }

    private fun playImpactBass(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.6f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val freq = 120.0 * (1.0 - (t / durationSeconds) * 0.7)
            val envelope = (1.0 - (t / durationSeconds))
            val sample = sin(2.0 * Math.PI * freq * t) * envelope * volume * 0.9
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playWhoosh(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.35f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / durationSeconds
            val freq = 200.0 + 600.0 * sin(Math.PI * t)
            val envelope = sin(Math.PI * t)
            val sample = (sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate)) * 0.6 + (Math.random() * 2 - 1) * 0.4) * envelope * volume * 0.7
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playRiser(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.8f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / durationSeconds
            val freq = 150.0 + 750.0 * (t * t)
            val envelope = t
            val sample = sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate)) * envelope * volume * 0.6
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playClick(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.08f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / durationSeconds
            val freq = 1800.0 * (1.0 - t)
            val envelope = (1.0 - t)
            val sample = sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate)) * envelope * volume * 0.8
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playSwoosh(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.25f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / durationSeconds
            val freq = 400.0 + 300.0 * sin(Math.PI * t)
            val envelope = sin(Math.PI * t)
            val sample = sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate)) * envelope * volume * 0.5
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playDrone(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 1.0f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val sample = (sin(2.0 * Math.PI * 65.4 * t) * 0.6 + sin(2.0 * Math.PI * 130.8 * t) * 0.4) * volume * 0.5
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playGlitchHit(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.18f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / durationSeconds
            val freq = if (i % 40 < 20) 800.0 else 240.0
            val noise = (Math.random() * 2 - 1) * 0.6
            val sample = (sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate)) * 0.4 + noise) * (1.0 - t) * volume * 0.8
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playCashRegister(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.3f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val freq = 2400.0
            val envelope = Math.exp(-15.0 * t)
            val sample = sin(2.0 * Math.PI * freq * t) * envelope * volume * 0.8
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playPopBubble(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.12f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / durationSeconds
            val freq = 400.0 + 800.0 * (t * t)
            val envelope = sin(Math.PI * t)
            val sample = sin(2.0 * Math.PI * freq * (i.toDouble() / sampleRate)) * envelope * volume * 0.8
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun playDingBell(volume: Float) {
        val sampleRate = 44100
        val durationSeconds = 0.6f
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val freq = 1760.0 // High A
            val envelope = Math.exp(-6.0 * t)
            val sample = sin(2.0 * Math.PI * freq * t) * envelope * volume * 0.8
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeToTrack(buffer, sampleRate)
    }

    private fun writeToTrack(buffer: ShortArray, sampleRate: Int) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
        } catch (e: Exception) {
            // AudioTrack failed
        }
    }
}
