package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactBackgroundDao {
    @Query("SELECT * FROM contact_backgrounds ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ContactBackgroundEntity>>

    @Query("SELECT * FROM contact_backgrounds WHERE contactId = :contactId LIMIT 1")
    suspend fun findByContactId(contactId: String): ContactBackgroundEntity?

    @Query("SELECT * FROM contact_backgrounds WHERE phoneNumber = :normalizedPhone LIMIT 1")
    suspend fun findByNormalizedPhone(normalizedPhone: String): ContactBackgroundEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ContactBackgroundEntity)

    @Query("DELETE FROM contact_backgrounds WHERE contactId = :contactId")
    suspend fun deleteByContactId(contactId: String)

    @Query("DELETE FROM contact_backgrounds")
    suspend fun clearAll()
}

@Dao
interface GlobalSettingsDao {
    @Query("SELECT * FROM global_settings WHERE id = 1")
    fun observeSettings(): Flow<GlobalSettingsEntity?>

    @Query("SELECT * FROM global_settings WHERE id = 1")
    suspend fun getSettings(): GlobalSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: GlobalSettingsEntity)
}

@Dao
interface FavoriteContactDao {
    @Query("SELECT * FROM favorite_contacts ORDER BY position ASC, createdAt ASC")
    fun observeFavorites(): Flow<List<FavoriteContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(favorite: FavoriteContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(favorites: List<FavoriteContactEntity>)

    @Query("DELETE FROM favorite_contacts WHERE contactId = :contactId")
    suspend fun deleteByContactId(contactId: String)

    @Query("SELECT COUNT(*) FROM favorite_contacts")
    suspend fun count(): Int
}

@Dao
interface BackgroundAssetDao {
    @Query("SELECT * FROM background_assets")
    fun observeAll(): Flow<List<BackgroundAssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(assets: List<BackgroundAssetEntity>)
}

@Dao
interface LocalCallRecordDao {
    @Query("SELECT * FROM local_call_records ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<LocalCallRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: LocalCallRecordEntity): Long

    @Query("DELETE FROM local_call_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM local_call_records WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM local_call_records")
    suspend fun clearAll()
}
