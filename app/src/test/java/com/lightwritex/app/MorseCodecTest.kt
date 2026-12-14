package com.lightwritex.app

import com.lightwritex.app.features.morse.MorseDecoder
import com.lightwritex.app.features.morse.MorseEncoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MorseCodecTest {

    private val encoder = MorseEncoder()
    private val decoder = MorseDecoder()

    @Test
    fun encodeAndDecodeSos() {
        val morse = encoder.encode("SOS")
        assertEquals("... --- ...", morse)
        assertEquals("SOS", decoder.decode(morse))
    }

    @Test
    fun encodeAndDecodeMultiWordMessage() {
        val original = "HELLO LIGHTWRITE 2026"
        val morse = encoder.encode(original)
        assertTrue(morse.contains("/"))
        assertEquals(original, decoder.decode(morse))
    }

    @Test
    fun generateOpticalPulsesPreservesTimingRatios() {
        val unitMs = 200L
        val pulses = encoder.toPulses(".-", unitMs)
        assertEquals(3, pulses.size)
        assertEquals(true, pulses[0].isLightOn)
        assertEquals(200L, pulses[0].durationMs)
        assertEquals(false, pulses[1].isLightOn)
        assertEquals(200L, pulses[1].durationMs)
        assertEquals(true, pulses[2].isLightOn)
        assertEquals(600L, pulses[2].durationMs)
    }
}
