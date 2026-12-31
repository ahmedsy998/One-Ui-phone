package com.example.data.db

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CallerBackgroundCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Database(
    entities = [
        ContactBackgroundEntity::class,
        GlobalSettingsEntity::class,
        FavoriteContactEntity::class,
        BackgroundAssetEntity::class,
        LocalCallRecordEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PhoneDatabase : RoomDatabase() {
    abstract fun contactBackgroundDao(): ContactBackgroundDao
    abstract fun globalSettingsDao(): GlobalSettingsDao
    abstract fun favoriteContactDao(): FavoriteContactDao
    abstract fun backgroundAssetDao(): BackgroundAssetDao
    abstract fun localCallRecordDao(): LocalCallRecordDao

    companion object {
        private const val TAG = "PhoneDatabase"

        @Volatile
        private var INSTANCE: PhoneDatabase? = null
        private val seedMutex = Mutex()

        fun getInstance(context: Context): PhoneDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): PhoneDatabase {
            return Room.databaseBuilder(
                context,
                PhoneDatabase::class.java,
                "oneui_phone.db",
            )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }

        suspend fun seedDefaults(database: PhoneDatabase) = withContext(Dispatchers.IO) {
            seedMutex.withLock {
                try {
                    if (database.globalSettingsDao().getSettings() == null) {
                        database.globalSettingsDao().upsert(GlobalSettingsEntity())
                    }
                    val assets = CallerBackgroundCatalog.all.map { theme ->
                        BackgroundAssetEntity(
                            backgroundId = theme.id,
                            title = theme.id,
                            previewAsset = "procedural://${theme.id}/thumb",
                            mediaAsset = "procedural://${theme.id}/loop",
                            type = "ANIMATED",
                        )
                    }
                    database.backgroundAssetDao().upsertAll(assets)
                } catch (t: Throwable) {
                    Log.e(TAG, "Failed to seed database defaults safely", t)
                }
            }
        }
    }
}
