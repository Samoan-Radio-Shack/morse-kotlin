package org.tauasa.apps.morse

import org.junit.jupiter.api.Test
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MorsePlayerTest {

    // 44.1 kHz, 16-bit mono: 2 bytes a sample.
    private fun bytes(ms: Int) = (44_100 * ms / 1000.0).toInt() * 2

    private fun samples(pcm: ByteArray) =
        (0 until pcm.size / 2).map { (pcm[2 * it].toInt() and 0xFF) or (pcm[2 * it + 1].toInt() shl 8) }

    @Test fun aDotIs60Ms() = assertEquals(bytes(60), MorsePlayer.pcm(".").size)
    @Test fun aDashIs180Ms() = assertEquals(bytes(180), MorsePlayer.pcm("-").size)
    @Test fun symbolsInALetterAre60MsApart() = assertEquals(3 * bytes(60), MorsePlayer.pcm("..").size)
    @Test fun lettersAre180MsApart() = assertEquals(2 * bytes(60) + bytes(180), MorsePlayer.pcm(". .").size)
    @Test fun wordsAre420MsApart() = assertEquals(2 * bytes(60) + bytes(420), MorsePlayer.pcm(". / .").size)

    @Test fun aToneFadesInAndPeaksAtHalfOfFullScale() {
        val samples = samples(MorsePlayer.pcm("."))
        assertEquals(0, samples.first())
        val peak = samples.maxOf { abs(it.toShort().toInt()) }
        assertTrue(peak in 16_001..16_384, "peak $peak")
    }

    @Test fun aGapIsSilent() {
        val gap = MorsePlayer.pcm(". .").copyOfRange(bytes(60), bytes(60) + bytes(180))
        assertTrue(gap.all { it == 0.toByte() })
    }
}
