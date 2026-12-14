package com.lightwritex.app.features.communication

import com.lightwritex.app.core.constants.MorseConstants
import com.lightwritex.app.data.models.CommunicationLog
import com.lightwritex.app.data.models.Message
import com.lightwritex.app.data.models.MessageType
import com.lightwritex.app.domain.repository.MessageRepository

class CommunicationManager(
    private val messageEncoder: MessageEncoder,
    private val messageDecoder: MessageDecoder,
    private val messageRepository: MessageRepository
) {
    fun prepareOutgoing(
        text: String,
        unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS,
        includeChecksum: Boolean = false
    ): EncodedOpticalMessage {
        return messageEncoder.encodeForTransmission(text, unitDurationMs, includeChecksum)
    }

    fun decodeIncoming(morseCode: String): DecodedOpticalMessage {
        return messageDecoder.decodeFromMorse(morseCode)
    }

    suspend fun recordSentMessage(
        text: String,
        morse: String,
        durationMs: Long,
        isSos: Boolean = false
    ) {
        messageRepository.saveMessage(
            Message(
                messageText = text,
                morseCode = morse,
                type = if (isSos) MessageType.OPTICAL_SOS else MessageType.SENT
            )
        )
        messageRepository.saveCommunicationLog(
            CommunicationLog(
                signalType = if (isSos) "OPTICAL_SOS_TX" else "OPTICAL_TX",
                accuracy = 100f,
                duration = durationMs
            )
        )
    }

    suspend fun recordReceivedMessage(
        text: String,
        morse: String,
        accuracyPercent: Float,
        durationMs: Long,
        signalMode: String
    ) {
        messageRepository.saveMessage(
            Message(
                messageText = text,
                morseCode = morse,
                type = MessageType.RECEIVED
            )
        )
        messageRepository.saveCommunicationLog(
            CommunicationLog(
                signalType = signalMode,
                accuracy = accuracyPercent.coerceIn(0f, 100f),
                duration = durationMs
            )
        )
    }
}
