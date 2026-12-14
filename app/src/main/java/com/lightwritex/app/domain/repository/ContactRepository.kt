package com.lightwritex.app.domain.repository

import com.lightwritex.app.data.models.Contact
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    fun observeContacts(): Flow<List<Contact>>
    suspend fun getContacts(): List<Contact>
    suspend fun getContactById(id: Long): Contact?
    suspend fun addContact(contact: Contact): Long
    suspend fun updateContact(contact: Contact)
    suspend fun deleteContact(id: Long)
    suspend fun clearAllContacts()
}
