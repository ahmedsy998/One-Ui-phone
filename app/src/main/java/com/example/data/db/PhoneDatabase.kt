package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CallerBackgroundCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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
        @Volatile
        private var INSTANCE: PhoneDatabase? = null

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
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.let { instance ->
                                seedDefaults(instance)
                            }
                        }
                    }
                })
                .build()
        }

        suspend fun seedDefaults(database: PhoneDatabase) {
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
        }
    }
}
