package com.lightwritex.app.core.constants

object MorseConstants {
    /** Base unit (1 dot) duration in milliseconds. 200ms gives reliable 30fps camera detection. */
    const val DEFAULT_UNIT_MS = 200L
    const val MIN_UNIT_MS = 100L
    const val MAX_UNIT_MS = 500L

    /** Standard Morse timing ratios */
    const val DOT_UNITS = 1
    const val DASH_UNITS = 3
    const val INTRA_CHAR_GAP_UNITS = 1
    const val INTER_CHAR_GAP_UNITS = 3
    const val WORD_GAP_UNITS = 7

    const val DOT_CHAR = '.'
    const val DASH_CHAR = '-'
    const val WORD_SEPARATOR = "/"
    const val CHAR_SEPARATOR = " "
    const val SOS_TEXT = "SOS"
    const val SOS_MORSE = "... --- ..."
}
