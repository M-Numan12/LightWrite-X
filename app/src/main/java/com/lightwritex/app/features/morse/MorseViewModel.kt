package com.lightwritex.app.features.morse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.data.models.Message
import com.lightwritex.app.data.models.MessageType
import com.lightwritex.app.domain.repository.MessageRepository
import com.lightwritex.app.domain.usecases.DecodeMorseUseCase
import com.lightwritex.app.domain.usecases.EncodeMorseUseCase
import com.lightwritex.app.security.MessageValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MorseUiState(
    val plainText: String = "",
    val morseText: String = "",
    val isEncodeMode: Boolean = true,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class MorseViewModel(
    private val encodeMorseUseCase: EncodeMorseUseCase,
    private val decodeMorseUseCase: DecodeMorseUseCase,
    private val messageRepository: MessageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MorseUiState())
    val uiState: StateFlow<MorseUiState> = _uiState.asStateFlow()

    val morseHistory: StateFlow<List<Message>> = messageRepository
        .observeMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onModeChanged(isEncodeMode: Boolean) {
        _uiState.update { it.copy(isEncodeMode = isEncodeMode, errorMessage = null, infoMessage = null) }
    }

    fun onPlainTextChanged(input: String) {
        val encoded = encodeMorseUseCase(input)
        _uiState.update {
            it.copy(
                plainText = input,
                morseText = encoded,
                errorMessage = null,
                infoMessage = null
            )
        }
    }

    fun onMorseTextChanged(input: String) {
        val decoded = decodeMorseUseCase(input)
        _uiState.update {
            it.copy(
                morseText = input,
                plainText = decoded,
                errorMessage = null,
                infoMessage = null
            )
        }
    }

    fun saveConversionToHistory() {
        val state = _uiState.value
        val valid = if (state.isEncodeMode) {
            MessageValidator.validatePlainText(state.plainText)
        } else {
            MessageValidator.validateMorseCode(state.morseText)
        }
        if (!valid.isValid) {
            _uiState.update { it.copy(errorMessage = valid.errorMessage) }
            return
        }
        viewModelScope.launch {
            messageRepository.saveMessage(
                Message(
                    messageText = state.plainText.trim(),
                    morseCode = state.morseText.trim(),
                    type = MessageType.MORSE_CONVERTED
                )
            )
            _uiState.update { it.copy(infoMessage = "Saved to Morse history.") }
        }
    }

    fun clearFields() {
        _uiState.update { it.copy(plainText = "", morseText = "", errorMessage = null, infoMessage = null) }
    }
}
