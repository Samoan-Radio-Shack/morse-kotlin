package org.tauasa.apps.morse

import java.io.ByteArrayOutputStream
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.DataLine
import javax.sound.sampled.LineUnavailableException
import javax.sound.sampled.SourceDataLine
import kotlin.math.PI
import kotlin.math.sin

/**
 * Plays Morse code as a 700 Hz tone at about 20 words a minute, through the Java Sound API, which the
 * JVM has on macOS, Windows and Linux. A port of org.tauasa.apps.morse.MorsePlayer.
 */
object MorsePlayer {

    private const val SAMPLE_RATE = 44_100
    private const val FREQUENCY = 700.0
    private const val AMPLITUDE = 0.5
    private const val DOT_MS = 60
    private const val DASH_MS = DOT_MS * 3
    private const val SYMBOL_GAP_MS = DOT_MS
    private const val LETTER_GAP_MS = DOT_MS * 3
    private const val WORD_GAP_MS = DOT_MS * 7
    private const val RAMP_MS = 10

    private val format = AudioFormat(SAMPLE_RATE.toFloat(), 16, 1, true, false)

    private fun samples(ms: Int) = (SAMPLE_RATE * ms / 1000.0).toInt()

    /** The 16-bit mono little-endian samples at 44.1 kHz for a Morse string, with no header. */
    fun pcm(morse: String): ByteArray {
        val out = ByteArrayOutputStream()
        morse.split(" / ").forEachIndexed { w, word ->
            if (w > 0) silence(out, WORD_GAP_MS)
            word.trim().split(" ").forEachIndexed { l, letter ->
                if (l > 0) silence(out, LETTER_GAP_MS)
                letter.forEachIndexed { s, symbol ->
                    if (s > 0) silence(out, SYMBOL_GAP_MS)
                    when (symbol) {
                        '.' -> tone(out, DOT_MS)
                        '-' -> tone(out, DASH_MS)
                    }
                }
            }
        }
        return out.toByteArray()
    }

    private fun tone(out: ByteArrayOutputStream, ms: Int) {
        val total = samples(ms)
        val ramp = samples(RAMP_MS)
        for (i in 0 until total) {
            val envelope = when {
                i < ramp -> i.toDouble() / ramp
                i > total - ramp -> (total - i).toDouble() / ramp
                else -> 1.0
            }
            val sample = (AMPLITUDE * envelope * sin(2 * PI * FREQUENCY * i / SAMPLE_RATE) * Short.MAX_VALUE).toInt()
            out.write(sample and 0xFF)
            out.write((sample shr 8) and 0xFF)
        }
    }

    private fun silence(out: ByteArrayOutputStream, ms: Int) = out.write(ByteArray(samples(ms) * 2))

    /**
     * Plays a Morse string and waits until it ends. Returns false, with a warning on [warn], when the
     * system has no audio output.
     */
    fun play(morse: String, warn: (String) -> Unit): Boolean {
        val info = DataLine.Info(SourceDataLine::class.java, format)
        if (!AudioSystem.isLineSupported(info)) {
            warn("Warning: Audio output line not supported on this system. --play will be skipped.")
            return false
        }
        val line = try {
            (AudioSystem.getLine(info) as SourceDataLine).apply {
                open(format, SAMPLE_RATE / 10)
                start()
            }
        } catch (e: LineUnavailableException) {
            warn("Warning: Audio unavailable (${e.message}). --play will be skipped.")
            return false
        } catch (e: IllegalArgumentException) {
            warn("Warning: Audio unavailable (${e.message}). --play will be skipped.")
            return false
        }
        line.use {
            val data = pcm(morse)
            it.write(data, 0, data.size)
            it.drain()
            it.stop()
        }
        return true
    }
}
