package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "contact_backgrounds",
    indices = [Index(value = ["phoneNumber"])],
)
data class ContactBackgroundEntity(
    @PrimaryKey val contactId: String,
    val phoneNumber: String,
    val backgroundId: String,
    val backgroundType: String = "ANIMATED", // ANIMATED | STATIC
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "global_settings")
data class GlobalSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = "SYSTEM", // SYSTEM | LIGHT | DARK
    val language: String = "ar", // ar | en
    val globalBackgroundId: String = "aurora_borealis",
    val unknownBackgroundId: String = "deep_galaxy",
    val animationEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val dialpadHighlightEnabled: Boolean = true,
    val defaultSimPreference: Int = -1, // -1 ask/system, 0 SIM1, 1 SIM2
    val onboardingCompleted: Boolean = false,
)

@Entity(tableName = "favorite_contacts")
data class FavoriteContactEntity(
    @PrimaryKey val contactId: String,
    val displayName: String,
    val phoneNumber: String,
    val photoUri: String? = null,
    val position: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "background_assets")
data class BackgroundAssetEntity(
    @PrimaryKey val backgroundId: String,
    val title: String,
    val previewAsset: String,
    val mediaAsset: String,
    val type: String = "ANIMATED",
)

@Entity(tableName = "local_call_records")
data class LocalCallRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: String? = null,
    val displayName: String? = null,
    val phoneNumber: String,
    val photoUri: String? = null,
    val callType: String = "OUTGOING", // OUTGOING | INCOMING | MISSED | REJECTED
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val simSlot: Int? = null,
)
