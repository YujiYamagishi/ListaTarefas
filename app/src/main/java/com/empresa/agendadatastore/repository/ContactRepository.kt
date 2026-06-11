package com.empresa.listatarefas.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.empresa.listatarefas.model.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "phonebook_prefs"
)

class ContactRepository(private val context: Context) {

    companion object {
        private val CONTACTS_KEY = stringPreferencesKey("contacts")
    }

    suspend fun addContact(name: String, phone: String) {
        val currentContacts = getContactsOnce().toMutableList()

        // Adiciona o novo contato (usando a classe Contact do modelo)
        currentContacts.add(
            Contact(name = name, phone = phone)
        )

        // Salva novamente a lista completa
        saveContacts(currentContacts)
    }

    fun getContacts(): Flow<List<Contact>> {
        return context.dataStore.data.map { preferences ->
            val contactsString = preferences[CONTACTS_KEY] ?: ""
            stringToContacts(contactsString)
        }
    }

    private suspend fun getContactsOnce(): List<Contact> {
        val preferences = context.dataStore.data.first()
        val contactString = preferences[CONTACTS_KEY] ?: ""

        return stringToContacts(contactString)
    }

    private suspend fun saveContacts(contacts: List<Contact>) {
        val contactString = contactsToString(contacts)
        context.dataStore.edit { preferences ->
            preferences[CONTACTS_KEY] = contactString
        }
    }

    private fun contactsToString(contacts: List<Contact>): String {
        return contacts.joinToString("|") { contact ->
            "${contact.name};${contact.phone}"
        }
    }

    private fun stringToContacts(data: String): List<Contact> {
        if (data.isBlank()) {
            return emptyList()
        }
        return data.split("|").mapNotNull { item ->
            val parts = item.split(";")
            if (parts.size == 2) {
                Contact(
                    name = parts[0],
                    phone = parts[1]
                )
            } else {
                null
            }
        }
    }
}
