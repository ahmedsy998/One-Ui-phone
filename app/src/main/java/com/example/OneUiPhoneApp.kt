package com.example

import android.app.Application
import com.example.data.db.PhoneDatabase
import com.example.data.device.DeviceContactsRepository
import com.example.data.device.SimManager
import com.example.data.device.SystemCallLogRepository
import com.example.data.prefs.AppPreferences
import com.example.data.repository.PhoneRepository

class AppContainer(application: Application) {
    val database: PhoneDatabase by lazy { PhoneDatabase.getInstance(application) }
    val preferences: AppPreferences by lazy { AppPreferences(application) }
    val contactsRepository: DeviceContactsRepository by lazy { DeviceContactsRepository(application) }
    val callLogRepository: SystemCallLogRepository by lazy { SystemCallLogRepository(application) }
    val simManager: SimManager by lazy { SimManager(application) }
    val repository: PhoneRepository by lazy {
        PhoneRepository(
            database = database,
            preferences = preferences,
            contactsRepository = contactsRepository,
            simManager = simManager,
            callLogRepository = callLogRepository,
        )
    }
}

class OneUiPhoneApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
