package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.ContactBackgroundEntity
import com.example.data.db.FavoriteContactEntity
import com.example.data.db.GlobalSettingsEntity
import com.example.data.db.LocalCallRecordEntity
import com.example.data.device.PhoneIntentHelper
import com.example.data.model.CallFilter
import com.example.data.model.CallPreviewState
import com.example.data.model.CallSortOrder
import com.example.data.model.CallerBackgroundCatalog
import com.example.data.model.DeviceContact
import com.example.data.model.SimInfo
import com.example.data.repository.PhoneRepository
import com.example.telecom.DefaultDialerHelper
import com.example.util.LocaleHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CallPreviewPayload(
    val contactId: String? = null,
    val displayName: String,
    val phoneNumber: String,
    val photoUri: String? = null,
    val backgroundId: String = CallerBackgroundCatalog.DEFAULT_ID,
    val animate: Boolean = true,
    val initialState: CallPreviewState = CallPreviewState.INCOMING,
    val simLabel: String? = null,
)

class MainViewModel(
    application: Application,
    val repository: PhoneRepository,
) : AndroidViewModel(application) {

    val settings: StateFlow<GlobalSettingsEntity> = repository.settingsFlow
        .catch { emit(GlobalSettingsEntity()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GlobalSettingsEntity())

    val contactBackgrounds: StateFlow<List<ContactBackgroundEntity>> = repository.contactBackgroundsFlow
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteContactEntity>> = repository.favoritesFlow
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _systemCallRecords = MutableStateFlow<List<LocalCallRecordEntity>>(emptyList())

    val callRecords: StateFlow<List<LocalCallRecordEntity>> = combine(
        _systemCallRecords,
        repository.callRecordsFlow,
    ) { systemList, localList ->
        if (systemList.isNotEmpty()) {
            systemList
        } else {
            localList
        }
    }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _contacts = MutableStateFlow<List<DeviceContact>>(emptyList())
    val contacts: StateFlow<List<DeviceContact>> = _contacts.asStateFlow()

    private val _contactsLoading = MutableStateFlow(false)
    val contactsLoading: StateFlow<Boolean> = _contactsLoading.asStateFlow()

    private val _hasContactsPermission = MutableStateFlow(false)
    val hasContactsPermission: StateFlow<Boolean> = _hasContactsPermission.asStateFlow()

    private val _hasWriteContactsPermission = MutableStateFlow(false)
    val hasWriteContactsPermission: StateFlow<Boolean> = _hasWriteContactsPermission.asStateFlow()

    private val _hasCallLogPermission = MutableStateFlow(false)
    val hasCallLogPermission: StateFlow<Boolean> = _hasCallLogPermission.asStateFlow()

    private val _hasPhoneStatePermission = MutableStateFlow(false)
    val hasPhoneStatePermission: StateFlow<Boolean> = _hasPhoneStatePermission.asStateFlow()

    private val _isDefaultDialer = MutableStateFlow(false)
    val isDefaultDialer: StateFlow<Boolean> = _isDefaultDialer.asStateFlow()

    private val _activeSims = MutableStateFlow<List<SimInfo>>(emptyList())
    val activeSims: StateFlow<List<SimInfo>> = _activeSims.asStateFlow()

    private val _dialNumber = MutableStateFlow("")
    val dialNumber: StateFlow<String> = _dialNumber.asStateFlow()

    private val _selectedSimSlot = MutableStateFlow<Int?>(null)
    val selectedSimSlot: StateFlow<Int?> = _selectedSimSlot.asStateFlow()

    private val _recentsFilter = MutableStateFlow(CallFilter.ALL)
    val recentsFilter: StateFlow<CallFilter> = _recentsFilter.asStateFlow()

    private val _recentsSort = MutableStateFlow(CallSortOrder.NEWEST)
    val recentsSort: StateFlow<CallSortOrder> = _recentsSort.asStateFlow()

    private val _recentsSearch = MutableStateFlow("")
    val recentsSearch: StateFlow<String> = _recentsSearch.asStateFlow()

    private val _contactsSearch = MutableStateFlow("")
    val contactsSearch: StateFlow<String> = _contactsSearch.asStateFlow()

    private val _callPreviewPayload = MutableStateFlow<CallPreviewPayload?>(null)
    val callPreviewPayload: StateFlow<CallPreviewPayload?> = _callPreviewPayload.asStateFlow()

    private val _isAppReady = MutableStateFlow(false)
    val isAppReady: StateFlow<Boolean> = _isAppReady.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<Int?>(null)
    val snackbarMessage: StateFlow<Int?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.ensureInitialized()
                refreshPermissionsAndDeviceData()
            } catch (t: Throwable) {
                Log.e(TAG, "Initialization error handled gracefully", t)
            } finally {
                _isAppReady.value = true
            }
        }
    }

    fun refreshPermissionsAndDeviceData() {
        val context = getApplication<Application>()
        val canRead = runCatching { repository.contactsRepository.hasReadPermission() }.getOrDefault(false)
        val canWrite = runCatching { repository.contactsRepository.hasWritePermission() }.getOrDefault(false)
        val canCallLog = runCatching { repository.callLogRepository?.hasReadPermission() == true }.getOrDefault(false)
        val canPhone = runCatching { repository.simManager.hasPhoneStatePermission() }.getOrDefault(false)

        _hasContactsPermission.value = canRead
        _hasWriteContactsPermission.value = canWrite
        _hasCallLogPermission.value = canCallLog
        _hasPhoneStatePermission.value = canPhone
        _isDefaultDialer.value = runCatching { DefaultDialerHelper.isDefaultDialer(context) }.getOrDefault(false)

        if (canRead) {
            reloadContacts()
        } else {
            _contacts.value = emptyList()
        }
        if (canCallLog) {
            reloadSystemCallLog()
        } else {
            _systemCallRecords.value = emptyList()
        }
        _activeSims.value = if (canPhone) {
            runCatching { repository.loadActiveSims() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
    }

    fun reloadContacts() {
        viewModelScope.launch {
            _contactsLoading.value = true
            try {
                _contacts.value = repository.contactsRepository.loadContacts()
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to load contacts", t)
                _contacts.value = emptyList()
            } finally {
                _contactsLoading.value = false
            }
        }
    }

    fun reloadSystemCallLog() {
        viewModelScope.launch {
            try {
                _systemCallRecords.value = repository.callLogRepository?.loadSystemCallLog() ?: emptyList()
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to load system call log", t)
                _systemCallRecords.value = emptyList()
            }
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun emitSnackbar(resId: Int) {
        _snackbarMessage.value = resId
    }

    // Dial pad operations
    fun appendDigit(digit: String) {
        _dialNumber.update { it + digit }
    }

    fun deleteLastDigit() {
        _dialNumber.update { if (it.isNotEmpty()) it.dropLast(1) else it }
    }

    fun clearDialNumber() {
        _dialNumber.value = ""
    }

    fun setDialNumber(value: String) {
        _dialNumber.value = value.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
    }

    fun setSelectedSimSlot(slot: Int?) {
        _selectedSimSlot.value = slot
    }

    fun placeCall(context: Context, phoneNumber: String, contact: DeviceContact? = null): Boolean {
        val matched = contact ?: findContactByPhone(phoneNumber)
        val simPref = _selectedSimSlot.value
            ?: settings.value.defaultSimPreference.takeIf { it >= 0 }
        val accountHandle = simPref?.let { repository.simManager.getPhoneAccountHandleForSlot(it) }
        val launched = PhoneIntentHelper.placeRealCall(context, phoneNumber, accountHandle)
        if (launched) {
            viewModelScope.launch {
                repository.logCall(
                    phoneNumber = phoneNumber,
                    contact = matched,
                    callType = "OUTGOING",
                    simSlot = simPref,
                )
                if (_hasCallLogPermission.value) {
                    reloadSystemCallLog()
                }
            }
        }
        return launched
    }

    fun sendMessage(context: Context, phoneNumber: String, body: String? = null): Boolean {
        return PhoneIntentHelper.launchSystemSms(context, phoneNumber, body)
    }

    fun findContactByPhone(phoneNumber: String): DeviceContact? {
        return _contacts.value.firstOrNull { c ->
            c.phoneNumbers.any { PhoneIntentHelper.phonesMatch(it.number, phoneNumber) }
        }
    }

    fun findContactById(contactId: String?): DeviceContact? {
        if (contactId.isNullOrBlank()) return null
        return _contacts.value.firstOrNull { it.id == contactId }
    }

    // Filters & search
    fun setRecentsFilter(filter: CallFilter) { _recentsFilter.value = filter }
    fun setRecentsSort(sort: CallSortOrder) { _recentsSort.value = sort }
    fun setRecentsSearch(query: String) { _recentsSearch.value = query }
    fun setContactsSearch(query: String) { _contactsSearch.value = query }

    // History actions (supports both real CallLog entries with negative IDs and local Room entries)
    fun deleteCallRecord(id: Long) {
        viewModelScope.launch {
            if (id < 0L) {
                repository.callLogRepository?.deleteSystemCallLogEntry(-id)
                reloadSystemCallLog()
            } else {
                repository.deleteCallRecord(id)
            }
        }
    }

    fun deleteCallRecords(ids: List<Long>) {
        viewModelScope.launch {
            val sysIds = ids.filter { it < 0L }
            val localIds = ids.filter { it >= 0L }
            sysIds.forEach { repository.callLogRepository?.deleteSystemCallLogEntry(-it) }
            if (localIds.isNotEmpty()) repository.deleteCallRecords(localIds)
            if (sysIds.isNotEmpty()) reloadSystemCallLog()
        }
    }

    fun clearCallHistory() {
        viewModelScope.launch {
            if (_hasCallLogPermission.value) {
                repository.callLogRepository?.clearSystemCallLog()
                reloadSystemCallLog()
            }
            repository.clearAllCallRecords()
        }
    }

    // Contact CRUD
    fun addContact(
        name: String,
        primaryPhone: String,
        extraPhone: String?,
        email: String?,
        onResult: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.contactsRepository.insertContact(name, primaryPhone, extraPhone, email)
            if (result.isSuccess) {
                reloadContacts()
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun updateContact(
        contactId: String,
        name: String,
        primaryPhone: String,
        extraPhone: String?,
        email: String?,
        onResult: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.contactsRepository.updateContact(contactId, name, primaryPhone, extraPhone, email)
            if (result.isSuccess) {
                reloadContacts()
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun deleteContact(contactId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.contactsRepository.deleteContact(contactId)
            if (result.isSuccess) {
                repository.removeFavorite(contactId)
                repository.removeContactBackground(contactId)
                reloadContacts()
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    // Favorites
    fun toggleFavorite(contact: DeviceContact) {
        viewModelScope.launch {
            repository.toggleFavorite(contact, favorites.value)
        }
    }

    fun removeFavorite(contactId: String) {
        viewModelScope.launch { repository.removeFavorite(contactId) }
    }

    fun moveFavorite(index: Int, delta: Int) {
        val current = favorites.value.toMutableList()
        val target = index + delta
        if (index !in current.indices || target !in current.indices) return
        val item = current.removeAt(index)
        current.add(target, item)
        viewModelScope.launch { repository.reorderFavorites(current) }
    }

    // Backgrounds
    fun setGlobalBackground(backgroundId: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(globalBackgroundId = backgroundId) }
        }
    }

    fun setUnknownBackground(backgroundId: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(unknownBackgroundId = backgroundId) }
        }
    }

    fun assignContactBackground(contact: DeviceContact, backgroundId: String, animated: Boolean) {
        viewModelScope.launch {
            repository.assignContactBackground(
                contactId = contact.id,
                phoneNumber = contact.primaryPhone,
                backgroundId = backgroundId,
                backgroundType = if (animated) "ANIMATED" else "STATIC",
            )
        }
    }

    fun removeContactBackground(contactId: String) {
        viewModelScope.launch { repository.removeContactBackground(contactId) }
    }

    fun resetAllContactBackgrounds() {
        viewModelScope.launch { repository.clearAllContactBackgrounds() }
    }

    // Settings
    fun setThemeMode(mode: String) {
        viewModelScope.launch { repository.updateSettings { it.copy(themeMode = mode) } }
    }

    fun setLanguage(lang: String) {
        val normalized = LocaleHelper.normalize(lang)
        LocaleHelper.saveLanguage(getApplication(), normalized)
        viewModelScope.launch { repository.updateSettings { it.copy(language = normalized) } }
    }

    fun setAnimationEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(animationEnabled = enabled) } }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(hapticsEnabled = enabled) } }
    }

    fun setDialpadHighlightEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(dialpadHighlightEnabled = enabled) } }
    }

    fun setDefaultSimPreference(slot: Int) {
        viewModelScope.launch { repository.updateSettings { it.copy(defaultSimPreference = slot) } }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.updateSettings { it.copy(onboardingCompleted = true) } }
    }

    fun reopenOnboarding() {
        viewModelScope.launch { repository.updateSettings { it.copy(onboardingCompleted = false) } }
    }

    fun prepareCallPreview(
        contact: DeviceContact?,
        phoneNumber: String,
        fallbackName: String,
        initialState: CallPreviewState,
        explicitBgId: String? = null,
    ) {
        viewModelScope.launch {
            val resolved = if (explicitBgId != null) {
                explicitBgId to settings.value.animationEnabled
            } else {
                repository.resolveBackgroundId(contact?.id, phoneNumber)
            }
            val simSlot = _selectedSimSlot.value ?: settings.value.defaultSimPreference.takeIf { it >= 0 }
            val simLabel = simSlot?.let { slot ->
                _activeSims.value.firstOrNull { it.slotIndex == slot }?.displayName ?: "SIM ${slot + 1}"
            }
            _callPreviewPayload.value = CallPreviewPayload(
                contactId = contact?.id,
                displayName = contact?.displayName ?: fallbackName,
                phoneNumber = phoneNumber,
                photoUri = contact?.photoUri,
                backgroundId = resolved.first,
                animate = resolved.second,
                initialState = initialState,
                simLabel = simLabel,
            )
        }
    }

    class Factory(
        private val application: Application,
        private val repository: PhoneRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(application, repository) as T
        }
    }

    companion object {
        private const val TAG = "MainViewModel"
    }
}
