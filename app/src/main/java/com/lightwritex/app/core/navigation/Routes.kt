package com.lightwritex.app.core.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
    const val MORSE = "morse"
    const val MORSE_HISTORY = "morse_history"
    const val SENDER = "sender"
    const val RECEIVER = "receiver"
    const val EMERGENCY = "emergency"
    const val SOS_STATUS = "sos_status"
    const val CONTACTS = "contacts"
    const val ADD_CONTACT = "add_contact"
    const val EDIT_CONTACT = "edit_contact/{contactId}"
    const val HISTORY = "history"
    const val PERFORMANCE = "performance"
    const val SETTINGS = "settings"

    fun editContact(contactId: Long): String = "edit_contact/$contactId"
}
