package com.lightwritex.app

import com.lightwritex.app.features.communication.ErrorDetection
import com.lightwritex.app.features.communication.OpticalProtocol
import com.lightwritex.app.features.trusted_contacts.ContactValidator
import com.lightwritex.app.security.MessageValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpticalProtocolAndValidatorTest {

    @Test
    fun crc8ChecksumRoundTripValidatesCorrectly() {
        val framed = OpticalProtocol.buildFramedPayload("HELP ME", includeChecksum = true)
        val parsed = OpticalProtocol.parsePayload(framed)

        assertEquals("HELP ME", parsed.payload)
        assertTrue(parsed.hasChecksum)
        assertTrue(parsed.isChecksumValid)
    }

    @Test
    fun corruptedChecksumIsDetected() {
        val crc = ErrorDetection.computeCrc8Hex("HELLO")
        val wrong = if (crc == "00") "FF" else "00"
        val parsed = OpticalProtocol.parsePayload("HELLO #$wrong")
        assertTrue(parsed.hasChecksum)
        assertFalse(parsed.isChecksumValid)
    }

    @Test
    fun contactValidatorRejectsInvalidPhoneAndAcceptsValid() {
        assertFalse(ContactValidator.validate("A", "123").isValid)
        assertTrue(ContactValidator.validate("Ali Khan", "+923001234567").isValid)
    }

    @Test
    fun messageValidatorValidatesMorseAndPlainText() {
        assertTrue(MessageValidator.validatePlainText("SOS HELP").isValid)
        assertFalse(MessageValidator.validatePlainText("   ").isValid)
        assertTrue(MessageValidator.validateMorseCode("... --- ... / .... ..").isValid)
        assertFalse(MessageValidator.validateMorseCode("... ABC").isValid)
    }
}
