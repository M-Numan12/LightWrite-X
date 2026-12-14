package com.lightwritex.app.features.sms

import com.lightwritex.app.data.models.Contact

data class SOSMessage(
    val recipients: List<Contact>,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class SmsDispatchResult(
    val sentDirectCount: Int,
    val failedCount: Int,
    val requiresComposerFallback: Boolean,
    val summary: String
)
