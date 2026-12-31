package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.ContactBackgroundEntity
import com.example.data.db.FavoriteContactEntity
import com.example.data.db.GlobalSettingsEntity
import com.example.data.db.LocalCallRecordEntity
import com.example.data.db.PhoneDatabase
import com.example.data.device.DeviceContactsRepository
import com.example.data.device.SimManager
import com.example.data.prefs.AppPreferences
import com.example.data.repository.PhoneRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: PhoneDatabase
    private lateinit var repository: PhoneRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, PhoneDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = PhoneRepository(
            database = db,
            preferences = AppPreferences(context),
            contactsRepository = DeviceContactsRepository(context),
            simManager = SimManager(context),
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `default app name is Arabic الهاتف and English One UI Phone`() {
        val arConfig = android.content.res.Configuration(context.resources.configuration).apply {
            setLocale(java.util.Locale.forLanguageTag("ar"))
        }
        val arContext = context.createConfigurationContext(arConfig)
        assertEquals("الهاتف", arContext.getString(R.string.app_name))

        val enConfig = android.content.res.Configuration(context.resources.configuration).apply {
            setLocale(java.util.Locale.forLanguageTag("en"))
        }
        val enContext = context.createConfigurationContext(enConfig)
        assertEquals("One UI Phone", enContext.getString(R.string.app_name))
    }

    @Test
    fun `background resolution prioritizes contact then phone then unknown then global`() = runBlocking {
        db.globalSettingsDao().upsert(
            GlobalSettingsEntity(
                globalBackgroundId = "blue_ocean",
                unknownBackgroundId = "dark_luxury",
                animationEnabled = true,
            ),
        )
        db.contactBackgroundDao().upsert(
            ContactBackgroundEntity(
                contactId = "c1",
                phoneNumber = "+966501234567",
                backgroundId = "deep_galaxy",
                backgroundType = "ANIMATED",
            ),
        )

        // Exact contactId match
        val byContact = repository.resolveBackgroundId("c1", "000")
        assertEquals("deep_galaxy", byContact.first)
        assertTrue(byContact.second)

        // Phone suffix match
        val byPhone = repository.resolveBackgroundId("other", "0501234567")
        assertEquals("deep_galaxy", byPhone.first)

        // Unknown caller fallback
        val unknown = repository.resolveBackgroundId(null, "0599999999")
        assertEquals("dark_luxury", unknown.first)

        // Known contact without assignment -> global default
        val global = repository.resolveBackgroundId("c2", "0551112222")
        assertEquals("blue_ocean", global.first)
    }

    @Test
    fun `local call history and favorites persist in Room`() = runBlocking {
        val recordId = db.localCallRecordDao().insert(
            LocalCallRecordEntity(
                phoneNumber = "0501112222",
                displayName = "أحمد",
                callType = "OUTGOING",
            ),
        )
        assertTrue(recordId > 0)
        assertEquals(1, db.localCallRecordDao().observeAll().first().size)

        db.favoriteContactDao().upsert(
            FavoriteContactEntity(
                contactId = "fav1",
                displayName = "أحمد",
                phoneNumber = "0501112222",
                position = 0,
            ),
        )
        assertEquals(1, db.favoriteContactDao().count())
    }
}
