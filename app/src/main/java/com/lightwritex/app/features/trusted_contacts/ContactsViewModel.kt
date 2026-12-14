package com.lightwritex.app.features.trusted_contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.core.constants.AppConstants
import com.lightwritex.app.data.models.Contact
import com.lightwritex.app.domain.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactFormState(
    val editingId: Long? = null,
    val name: String = "",
    val phone: String = "",
    val isVerified: Boolean = true,
    val nameError: String? = null,
    val phoneError: String? = null,
    val formMessage: String? = null
)

class ContactsViewModel(
    private val contactRepository: ContactRepository
) : ViewModel() {

    val contacts: StateFlow<List<Contact>> = contactRepository.observeContacts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _formState = MutableStateFlow(ContactFormState())
    val formState: StateFlow<ContactFormState> = _formState.asStateFlow()

    fun loadContactForEdit(contactId: Long?) {
        if (contactId == null || contactId <= 0L) {
            _formState.value = ContactFormState()
            return
        }
        viewModelScope.launch {
            val contact = contactRepository.getContactById(contactId)
            if (contact != null) {
                _formState.value = ContactFormState(
                    editingId = contact.id,
                    name = contact.name,
                    phone = contact.phone,
                    isVerified = contact.isVerified
                )
            } else {
                _formState.value = ContactFormState()
            }
        }
    }

    fun onNameChanged(name: String) {
        _formState.update { it.copy(name = name, nameError = null, formMessage = null) }
    }

    fun onPhoneChanged(phone: String) {
        _formState.update { it.copy(phone = phone, phoneError = null, formMessage = null) }
    }

    fun onVerifiedChanged(verified: Boolean) {
        _formState.update { it.copy(isVerified = verified) }
    }

    fun saveContact(onSaved: () -> Unit) {
        val state = _formState.value
        val validation = ContactValidator.validate(state.name, state.phone)
        if (!validation.isValid) {
            _formState.update {
                it.copy(nameError = validation.nameError, phoneError = validation.phoneError)
            }
            return
        }

        viewModelScope.launch {
            if (state.editingId == null && contacts.value.size >= AppConstants.MAX_TRUSTED_CONTACTS) {
                _formState.update {
                    it.copy(formMessage = "Maximum ${AppConstants.MAX_TRUSTED_CONTACTS} trusted contacts allowed.")
                }
                return@launch
            }

            if (state.editingId != null) {
                contactRepository.updateContact(
                    Contact(
                        id = state.editingId,
                        name = state.name.trim(),
                        phone = state.phone.trim(),
                        isVerified = state.isVerified
                    )
                )
            } else {
                contactRepository.addContact(
                    Contact(
                        name = state.name.trim(),
                        phone = state.phone.trim(),
                        isVerified = state.isVerified
                    )
                )
            }
            _formState.value = ContactFormState()
            onSaved()
        }
    }

    fun toggleVerified(contact: Contact) {
        viewModelScope.launch {
            contactRepository.updateContact(contact.copy(isVerified = !contact.isVerified))
        }
    }

    fun deleteContact(id: Long) {
        viewModelScope.launch {
            contactRepository.deleteContact(id)
        }
    }
}
