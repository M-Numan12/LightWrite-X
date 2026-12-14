package com.lightwritex.app.security

import com.lightwritex.app.data.models.Contact

object ContactAuthorization {
    fun filterAuthorizedContacts(contacts: List<Contact>): List<Contact> {
        val verified = contacts.filter { it.isVerified && isSafePhoneNumber(it.phone) }
        return verified.ifEmpty { contacts.filter { isSafePhoneNumber(it.phone) } }
    }

    fun isSafePhoneNumber(phone: String): Boolean {
        val cleaned = phone.replace(Regex("[\\s\\-()]"), "")
        return cleaned.matches(Regex("^\\+?[0-9]{7,15}$"))
    }
}
