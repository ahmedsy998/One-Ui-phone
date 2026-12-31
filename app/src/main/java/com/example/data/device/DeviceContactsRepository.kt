package com.example.data.device

import android.Manifest
import android.content.ContentProviderOperation
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.example.data.model.DeviceContact
import com.example.data.model.PhoneNumberEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeviceContactsRepository(private val context: Context) {

    fun hasReadPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasWritePermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun loadContacts(): List<DeviceContact> = withContext(Dispatchers.IO) {
        if (!hasReadPermission()) return@withContext emptyList()
        val resolver = context.contentResolver
        val contactsMap = linkedMapOf<String, MutableContactBuilder>()

        // 1. Base contacts
        runCatching {
            val projection = arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
                ContactsContract.Contacts.PHOTO_URI,
                ContactsContract.Contacts.STARRED,
                ContactsContract.Contacts.HAS_PHONE_NUMBER,
            )
            resolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} COLLATE LOCALIZED ASC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
                val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                val photoIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.PHOTO_URI)
                val starIdx = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.STARRED)
                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx) ?: continue
                    val name = cursor.getString(nameIdx)?.trim().orEmpty()
                    val photo = cursor.getString(photoIdx)
                    val starred = cursor.getInt(starIdx) == 1
                    contactsMap[id] = MutableContactBuilder(
                        id = id,
                        displayName = name,
                        photoUri = photo,
                        isStarred = starred,
                    )
                }
            }
        }

        if (contactsMap.isEmpty()) return@withContext emptyList()

        // 2. Phone numbers
        runCatching {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.TYPE,
            )
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                null,
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val numIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val typeIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.TYPE)
                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx) ?: continue
                    val number = cursor.getString(numIdx)?.trim().orEmpty()
                    if (number.isEmpty()) continue
                    val builder = contactsMap[id] ?: continue
                    val labelType = when (cursor.getInt(typeIdx)) {
                        ContactsContract.CommonDataKinds.Phone.TYPE_HOME -> "HOME"
                        ContactsContract.CommonDataKinds.Phone.TYPE_WORK -> "WORK"
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE -> "MOBILE"
                        else -> "OTHER"
                    }
                    val norm = PhoneIntentHelper.normalizePhoneNumber(number)
                    if (builder.phones.none { PhoneIntentHelper.normalizePhoneNumber(it.number) == norm }) {
                        builder.phones.add(PhoneNumberEntry(number = number, labelType = labelType))
                    }
                }
            }
        }

        // 3. Emails
        runCatching {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Email.CONTACT_ID,
                ContactsContract.CommonDataKinds.Email.ADDRESS,
            )
            resolver.query(
                ContactsContract.CommonDataKinds.Email.CONTENT_URI,
                projection,
                null,
                null,
                null,
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.CONTACT_ID)
                val emailIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.ADDRESS)
                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx) ?: continue
                    val email = cursor.getString(emailIdx)?.trim().orEmpty()
                    if (email.isEmpty()) continue
                    val builder = contactsMap[id] ?: continue
                    if (!builder.emails.contains(email)) builder.emails.add(email)
                }
            }
        }

        contactsMap.values
            .filter { it.displayName.isNotBlank() || it.phones.isNotEmpty() }
            .map { b ->
                DeviceContact(
                    id = b.id,
                    displayName = b.displayName.ifBlank { b.phones.firstOrNull()?.number.orEmpty() },
                    phoneNumbers = b.phones,
                    emails = b.emails,
                    photoUri = b.photoUri,
                    isStarred = b.isStarred,
                )
            }
            .sortedBy { it.displayName.lowercase() }
    }

    suspend fun insertContact(
        name: String,
        primaryPhone: String,
        extraPhone: String?,
        email: String?,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        if (!hasWritePermission()) return@withContext Result.failure(SecurityException("WRITE_CONTACTS denied"))
        runCatching {
            val ops = ArrayList<ContentProviderOperation>()
            val rawIndex = ops.size
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                    .build(),
            )
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, rawIndex)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
                    )
                    .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, name.trim())
                    .build(),
            )
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, rawIndex)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                    )
                    .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, primaryPhone.trim())
                    .withValue(
                        ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE,
                    )
                    .build(),
            )
            if (!extraPhone.isNullOrBlank()) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, rawIndex)
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                        )
                        .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, extraPhone.trim())
                        .withValue(
                            ContactsContract.CommonDataKinds.Phone.TYPE,
                            ContactsContract.CommonDataKinds.Phone.TYPE_WORK,
                        )
                        .build(),
                )
            }
            if (!email.isNullOrBlank()) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, rawIndex)
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
                        )
                        .withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email.trim())
                        .withValue(
                            ContactsContract.CommonDataKinds.Email.TYPE,
                            ContactsContract.CommonDataKinds.Email.TYPE_HOME,
                        )
                        .build(),
                )
            }
            context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
            true
        }
    }

    suspend fun updateContact(
        contactId: String,
        name: String,
        primaryPhone: String,
        extraPhone: String?,
        email: String?,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        if (!hasWritePermission()) return@withContext Result.failure(SecurityException("WRITE_CONTACTS denied"))
        runCatching {
            val resolver = context.contentResolver
            val ops = ArrayList<ContentProviderOperation>()

            // Find first raw contact id for this contact
            var rawContactId: Long? = null
            resolver.query(
                ContactsContract.RawContacts.CONTENT_URI,
                arrayOf(ContactsContract.RawContacts._ID),
                "${ContactsContract.RawContacts.CONTACT_ID} = ?",
                arrayOf(contactId),
                null,
            )?.use { c ->
                if (c.moveToFirst()) rawContactId = c.getLong(0)
            }
            val rawId = rawContactId ?: return@runCatching false

            // Update structured name
            ops.add(
                ContentProviderOperation.newUpdate(ContactsContract.Data.CONTENT_URI)
                    .withSelection(
                        "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                        arrayOf(contactId, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE),
                    )
                    .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, name.trim())
                    .build(),
            )
            // Replace phones cleanly
            ops.add(
                ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI)
                    .withSelection(
                        "${ContactsContract.Data.RAW_CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                        arrayOf(rawId.toString(), ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE),
                    )
                    .build(),
            )
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, rawId)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                    )
                    .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, primaryPhone.trim())
                    .withValue(
                        ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE,
                    )
                    .build(),
            )
            if (!extraPhone.isNullOrBlank()) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValue(ContactsContract.Data.RAW_CONTACT_ID, rawId)
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                        )
                        .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, extraPhone.trim())
                        .withValue(
                            ContactsContract.CommonDataKinds.Phone.TYPE,
                            ContactsContract.CommonDataKinds.Phone.TYPE_WORK,
                        )
                        .build(),
                )
            }
            // Replace email cleanly
            ops.add(
                ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI)
                    .withSelection(
                        "${ContactsContract.Data.RAW_CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                        arrayOf(rawId.toString(), ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE),
                    )
                    .build(),
            )
            if (!email.isNullOrBlank()) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValue(ContactsContract.Data.RAW_CONTACT_ID, rawId)
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
                        )
                        .withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email.trim())
                        .withValue(
                            ContactsContract.CommonDataKinds.Email.TYPE,
                            ContactsContract.CommonDataKinds.Email.TYPE_HOME,
                        )
                        .build(),
                )
            }
            resolver.applyBatch(ContactsContract.AUTHORITY, ops)
            true
        }
    }

    suspend fun deleteContact(contactId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        if (!hasWritePermission()) return@withContext Result.failure(SecurityException("WRITE_CONTACTS denied"))
        runCatching {
            val idLong = contactId.toLongOrNull() ?: return@runCatching false
            val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, idLong)
            val deleted = context.contentResolver.delete(uri, null, null)
            deleted > 0
        }
    }

    private class MutableContactBuilder(
        val id: String,
        val displayName: String,
        val photoUri: String?,
        val isStarred: Boolean,
        val phones: MutableList<PhoneNumberEntry> = mutableListOf(),
        val emails: MutableList<String> = mutableListOf(),
    )
}
