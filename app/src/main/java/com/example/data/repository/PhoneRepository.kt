package com.example.data.repository

import com.example.data.db.ContactBackgroundEntity
import com.example.data.db.FavoriteContactEntity
import com.example.data.db.GlobalSettingsEntity
import com.example.data.db.LocalCallRecordEntity
import com.example.data.db.PhoneDatabase
import com.example.data.device.DeviceContactsRepository
import com.example.data.device.PhoneIntentHelper
import com.example.data.device.SimManager
import com.example.data.device.SystemCallLogRepository
import com.example.data.model.CallerBackgroundCatalog
import com.example.data.model.DeviceContact
import com.example.data.model.SimInfo
import com.example.data.prefs.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PhoneRepository(
    private val database: PhoneDatabase,
    private val preferences: AppPreferences,
    val contactsRepository: DeviceContactsRepository,
    val simManager: SimManager,
    val callLogRepository: SystemCallLogRepository? = null,
) {
    private val settingsDao = database.globalSettingsDao()
    private val bgDao = database.contactBackgroundDao()
    private val favDao = database.favoriteContactDao()
    private val callDao = database.localCallRecordDao()

    val settingsFlow: Flow<GlobalSettingsEntity> = settingsDao.observeSettings()
        .map { it ?: GlobalSettingsEntity() }

    val contactBackgroundsFlow: Flow<List<ContactBackgroundEntity>> = bgDao.observeAll()
    val favoritesFlow: Flow<List<FavoriteContactEntity>> = favDao.observeFavorites()
    val callRecordsFlow: Flow<List<LocalCallRecordEntity>> = callDao.observeAll()

    suspend fun ensureInitialized() {
        PhoneDatabase.seedDefaults(database)
    }

    suspend fun updateSettings(transform: (GlobalSettingsEntity) -> GlobalSettingsEntity) {
        val current = settingsDao.getSettings() ?: GlobalSettingsEntity()
        val updated = transform(current)
        settingsDao.upsert(updated)
        preferences.setThemeMode(updated.themeMode)
        preferences.setLanguage(updated.language)
        preferences.setOnboardingCompleted(updated.onboardingCompleted)
        preferences.setAnimationEnabled(updated.animationEnabled)
        preferences.setHapticsEnabled(updated.hapticsEnabled)
        preferences.setDefaultSim(updated.defaultSimPreference)
    }

    suspend fun assignContactBackground(
        contactId: String,
        phoneNumber: String,
        backgroundId: String,
        backgroundType: String = "ANIMATED",
    ) {
        bgDao.upsert(
            ContactBackgroundEntity(
                contactId = contactId,
                phoneNumber = PhoneIntentHelper.normalizePhoneNumber(phoneNumber),
                backgroundId = backgroundId,
                backgroundType = backgroundType,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun removeContactBackground(contactId: String) {
        bgDao.deleteByContactId(contactId)
    }

    suspend fun clearAllContactBackgrounds() {
        bgDao.clearAll()
    }

    /**
     * Deterministic caller background resolution order:
     * 1. Explicit assignment by contactId
     * 2. Explicit assignment matching normalized phone number
     * 3. Unknown caller background if no contact matched
     * 4. Global default background
     */
    suspend fun resolveBackgroundId(
        contactId: String?,
        phoneNumber: String,
    ): Pair<String, Boolean> {
        val settings = settingsDao.getSettings() ?: GlobalSettingsEntity()
        val normalized = PhoneIntentHelper.normalizePhoneNumber(phoneNumber)

        val byContact = if (!contactId.isNullOrBlank()) bgDao.findByContactId(contactId) else null
        if (byContact != null) {
            return byContact.backgroundId to (byContact.backgroundType == "ANIMATED" && settings.animationEnabled)
        }

        if (normalized.isNotEmpty()) {
            val all = bgDao.observeAll().first()
            val byPhone = all.firstOrNull { PhoneIntentHelper.phonesMatch(it.phoneNumber, normalized) }
            if (byPhone != null) {
                return byPhone.backgroundId to (byPhone.backgroundType == "ANIMATED" && settings.animationEnabled)
            }
        }

        val fallbackId = if (contactId.isNullOrBlank()) {
            settings.unknownBackgroundId
        } else {
            settings.globalBackgroundId
        }
        val validated = CallerBackgroundCatalog.findById(fallbackId).id
        return validated to settings.animationEnabled
    }

    suspend fun logCall(
        phoneNumber: String,
        contact: DeviceContact?,
        callType: String = "OUTGOING",
        simSlot: Int? = null,
        durationSeconds: Int = 0,
    ): Long {
        return callDao.insert(
            LocalCallRecordEntity(
                contactId = contact?.id,
                displayName = contact?.displayName,
                phoneNumber = phoneNumber.trim(),
                photoUri = contact?.photoUri,
                callType = callType,
                timestamp = System.currentTimeMillis(),
                durationSeconds = durationSeconds,
                simSlot = simSlot,
            ),
        )
    }

    suspend fun deleteCallRecord(id: Long) = callDao.deleteById(id)
    suspend fun deleteCallRecords(ids: List<Long>) = callDao.deleteByIds(ids)
    suspend fun clearAllCallRecords() = callDao.clearAll()

    suspend fun toggleFavorite(contact: DeviceContact, currentFavorites: List<FavoriteContactEntity>) {
        val existing = currentFavorites.firstOrNull { it.contactId == contact.id }
        if (existing != null) {
            favDao.deleteByContactId(contact.id)
        } else {
            val nextPos = (currentFavorites.maxOfOrNull { it.position } ?: -1) + 1
            favDao.upsert(
                FavoriteContactEntity(
                    contactId = contact.id,
                    displayName = contact.displayName,
                    phoneNumber = contact.primaryPhone,
                    photoUri = contact.photoUri,
                    position = nextPos,
                ),
            )
        }
    }

    suspend fun reorderFavorites(reordered: List<FavoriteContactEntity>) {
        favDao.upsertAll(reordered.mapIndexed { idx, fav -> fav.copy(position = idx) })
    }

    suspend fun removeFavorite(contactId: String) = favDao.deleteByContactId(contactId)

    fun loadActiveSims(): List<SimInfo> = simManager.getActiveSims()
}
