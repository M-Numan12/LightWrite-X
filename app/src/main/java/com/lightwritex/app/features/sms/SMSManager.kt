package com.lightwritex.app.features.sms

import android.Manifest
import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import com.lightwritex.app.core.permissions.PermissionManager
import com.lightwritex.app.core.utils.DeviceUtils

class SMSManager(private val context: Context) {

    fun canSendDirectSms(): Boolean {
        return PermissionManager.isGranted(context, Manifest.permission.SEND_SMS) &&
            DeviceUtils.isSimReady(context)
    }

    fun sendEmergencySms(sosMessage: SOSMessage): SmsDispatchResult {
        if (sosMessage.recipients.isEmpty()) {
            return SmsDispatchResult(
                sentDirectCount = 0,
                failedCount = 0,
                requiresComposerFallback = false,
                summary = "No trusted contacts configured."
            )
        }

        if (!PermissionManager.isGranted(context, Manifest.permission.SEND_SMS)) {
            return SmsDispatchResult(
                sentDirectCount = 0,
                failedCount = sosMessage.recipients.size,
                requiresComposerFallback = true,
                summary = "SEND_SMS permission not granted. SMS composer fallback ready."
            )
        }

        if (!DeviceUtils.isSimReady(context)) {
            return SmsDispatchResult(
                sentDirectCount = 0,
                failedCount = sosMessage.recipients.size,
                requiresComposerFallback = true,
                summary = "Cellular/SIM service unavailable. Use Nearby Optical SOS or SMS fallback."
            )
        }

        val smsManager = getSystemSmsManager()
            ?: return SmsDispatchResult(
                sentDirectCount = 0,
                failedCount = sosMessage.recipients.size,
                requiresComposerFallback = true,
                summary = "SMS hardware service unavailable on this device."
            )

        var sent = 0
        var failed = 0

        for (contact in sosMessage.recipients) {
            val result = runCatching {
                val parts = smsManager.divideMessage(sosMessage.body)
                if (parts.size > 1) {
                    smsManager.sendMultipartTextMessage(contact.phone, null, parts, null, null)
                } else {
                    smsManager.sendTextMessage(contact.phone, null, sosMessage.body, null, null)
                }
            }
            if (result.isSuccess) sent++ else failed++
        }

        return SmsDispatchResult(
            sentDirectCount = sent,
            failedCount = failed,
            requiresComposerFallback = sent == 0,
            summary = if (sent > 0) {
                "Emergency SMS sent to $sent contact(s)."
            } else {
                "Direct SMS failed; SMS composer fallback ready."
            }
        )
    }

    private fun getSystemSmsManager(): SmsManager? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
    }
}
