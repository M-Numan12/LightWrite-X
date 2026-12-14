package com.lightwritex.app.features.communication

object ErrorDetection {
    /** Standard CRC-8 (polynomial 0x07) for lightweight optical message validation. */
    fun computeCrc8(data: String): Int {
        var crc = 0x00
        for (byte in data.toByteArray(Charsets.UTF_8)) {
            crc = crc xor (byte.toInt() and 0xFF)
            repeat(8) {
                crc = if ((crc and 0x80) != 0) {
                    ((crc shl 1) xor 0x07) and 0xFF
                } else {
                    (crc shl 1) and 0xFF
                }
            }
        }
        return crc and 0xFF
    }

    fun computeCrc8Hex(data: String): String {
        return computeCrc8(data).toString(16).uppercase().padStart(2, '0')
    }

    fun verify(data: String, expectedHex: String): Boolean {
        return computeCrc8Hex(data).equals(expectedHex.trim(), ignoreCase = true)
    }
}
