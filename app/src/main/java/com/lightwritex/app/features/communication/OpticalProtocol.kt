package com.lightwritex.app.features.communication

/**
 * Lightweight optical framing protocol supporting raw Morse and checksummed frames.
 * Checksum format: "<PAYLOAD> #<HEX2>" (2 hex chars CRC-8 appended when framed mode is enabled).
 */
object OpticalProtocol {
    const val CHECKSUM_DELIMITER = "#"
    const val SOS_KEYWORD = "SOS"

    fun buildFramedPayload(plainText: String, includeChecksum: Boolean = false): String {
        val normalized = plainText.trim().uppercase()
        if (!includeChecksum) return normalized
        val crc = ErrorDetection.computeCrc8Hex(normalized)
        return "$normalized $CHECKSUM_DELIMITER$crc"
    }

    fun parsePayload(decodedText: String): ParsedOpticalFrame {
        val normalized = decodedText.trim().uppercase()
        val idx = normalized.lastIndexOf(CHECKSUM_DELIMITER)
        if (idx > 0 && idx < normalized.length - 1) {
            val body = normalized.substring(0, idx).trim()
            val receivedCrc = normalized.substring(idx + 1).trim()
            val expectedCrc = ErrorDetection.computeCrc8Hex(body)
            val valid = receivedCrc.equals(expectedCrc, ignoreCase = true)
            return ParsedOpticalFrame(
                payload = body,
                hasChecksum = true,
                isChecksumValid = valid,
                isSos = body.contains(SOS_KEYWORD)
            )
        }
        return ParsedOpticalFrame(
            payload = normalized,
            hasChecksum = false,
            isChecksumValid = !normalized.contains("?"),
            isSos = normalized.contains(SOS_KEYWORD)
        )
    }
}

data class ParsedOpticalFrame(
    val payload: String,
    val hasChecksum: Boolean,
    val isChecksumValid: Boolean,
    val isSos: Boolean
)
