package com.lightwritex.app.features.trusted_contacts

import com.lightwritex.app.security.ContactAuthorization

data class ContactValidationResult(
    val isValid: Boolean,
    val nameError: String? = null,
    val phoneError: String? = null
)

object ContactValidator {
    fun validate(name: String, phone: String): ContactValidationResult {
        val trimmedName = name.trim()
        val trimmedPhone = phone.trim()

        val nameError = when {
            trimmedName.isEmpty() -> "Contact name is required."
            trimmedName.length < 2 -> "Name must be at least 2 characters."
            else -> null
        }

        val phoneError = when {
            trimmedPhone.isEmpty() -> "Phone number is required."
            !ContactAuthorization.isSafePhoneNumber(trimmedPhone) ->
                "Enter a valid phone number (7–15 digits, optional + country code)."
            else -> null
        }

        return ContactValidationResult(
            isValid = nameError == null && phoneError == null,
            nameError = nameError,
            phoneError = phoneError
        )
    }
}
