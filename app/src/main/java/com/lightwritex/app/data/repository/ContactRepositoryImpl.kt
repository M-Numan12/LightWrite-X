package com.lightwritex.app.data.repository

import com.lightwritex.app.data.local.database.ContactDao
import com.lightwritex.app.data.local.entities.ContactEntity
import com.lightwritex.app.data.models.Contact
import com.lightwritex.app.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ContactRepositoryImpl(
    private val contactDao: ContactDao
) : ContactRepository {

    override fun observeContacts(): Flow<List<Contact>> {
        return contactDao.observeAllContacts().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getContacts(): List<Contact> {
        return contactDao.getAllContacts().map { it.toDomain() }
    }

    override suspend fun getContactById(id: Long): Contact? {
        return contactDao.getContactById(id)?.toDomain()
    }

    override suspend fun addContact(contact: Contact): Long {
        return contactDao.insertContact(contact.toEntity())
    }

    override suspend fun updateContact(contact: Contact) {
        contactDao.updateContact(contact.toEntity())
    }

    override suspend fun deleteContact(id: Long) {
        contactDao.deleteById(id)
    }

    override suspend fun clearAllContacts() {
        contactDao.clearAll()
    }

    private fun ContactEntity.toDomain() = Contact(
        id = id,
        name = name,
        phone = phone,
        isVerified = isVerified,
        createdAt = createdAt
    )

    private fun Contact.toEntity() = ContactEntity(
        id = id,
        name = name,
        phone = phone,
        isVerified = isVerified,
        createdAt = createdAt
    )
}
