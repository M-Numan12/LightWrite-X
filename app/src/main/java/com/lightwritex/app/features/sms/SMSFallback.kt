package com.lightwritex.app.features.sms

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Safe SMS composer fallback when SEND_SMS permission is denied, restricted by policy,
 * or direct background sending fails.
 */
object SMSFallback {
    fun createSmsComposerIntent(phoneNumbers: List<String>, messageBody: String): Intent {
        val recipients = phoneNumbers.joinToString(";")
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$recipients")
            putExtra("sms_body", messageBody)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun launchSmsComposer(context: Context, phoneNumbers: List<String>, messageBody: String): Boolean {
        val intent = createSmsComposerIntent(phoneNumbers, messageBody)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
