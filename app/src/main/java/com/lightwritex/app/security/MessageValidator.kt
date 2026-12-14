package com.lightwritex.app.security

import com.lightwritex.app.core.constants.AppConstants

data class MessageValidationResult(
    val isValid: Boolean,
    val sanitizedText: String,
    val errorMessage: String? = null
)

object MessageValidator {
    private val allowedMorseRegex = Regex("^[.\\- /]+$")

    fun validatePlainText(input: String): MessageValidationResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return MessageValidationResult(false, "", "Message cannot be empty.")
        }
        if (trimmed.length > AppConstants.MAX_MESSAGE_LENGTH) {
            return MessageValidationResult(
                false,
                trimmed.take(AppConstants.MAX_MESSAGE_LENGTH),
                "Message exceeds ${AppConstants.MAX_MESSAGE_LENGTH} characters."
            )
        }
        val sanitized = trimmed.replace(Regex("[\\r\\n\\t]+"), " ").replace(Regex(" {2,}"), " ")
        return MessageValidationResult(true, sanitized)
    }

    fun validateMorseCode(morse: String): MessageValidationResult {
        val trimmed = morse.trim()
        if (trimmed.isEmpty()) {
            return MessageValidationResult(false, "", "Morse input cannot be empty.")
        }
        if (!allowedMorseRegex.matches(trimmed)) {
            return MessageValidationResult(false, trimmed, "Only '.', '-', spaces, and '/' are valid Morse symbols.")
        }
        return MessageValidationResult(true, trimmed)
    }
}
