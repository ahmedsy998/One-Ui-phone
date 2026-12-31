package com.example.data.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import androidx.core.content.ContextCompat
import com.example.data.db.LocalCallRecordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads and manages real device Call Log entries via [CallLog.Calls] when READ_CALL_LOG / WRITE_CALL_LOG are granted.
 */
class SystemCallLogRepository(private val context: Context) {

    fun hasReadPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) ==
            PackageManager.PERMISSION_GRANTED

    fun hasWritePermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALL_LOG) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun loadSystemCallLog(limit: Int = 200): List<LocalCallRecordEntity> = withContext(Dispatchers.IO) {
        if (!hasReadPermission()) return@withContext emptyList()
        val result = mutableListOf<LocalCallRecordEntity>()
        runCatching {
            val projection = arrayOf(
                CallLog.Calls._ID,
                CallLog.Calls.NUMBER,
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.CACHED_PHOTO_URI,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION,
            )
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(CallLog.Calls._ID)
                val numIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
                val nameIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
                val photoIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_PHOTO_URI)
                val typeIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE)
                val dateIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.DATE)
                val durIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION)
                var count = 0
                while (cursor.moveToNext() && count < limit) {
                    val sysId = cursor.getLong(idIdx)
                    val number = cursor.getString(numIdx)?.trim().orEmpty()
                    val name = cursor.getString(nameIdx)?.trim()?.takeIf { it.isNotEmpty() }
                    val photo = cursor.getString(photoIdx)?.takeIf { it.isNotEmpty() }
                    val rawType = cursor.getInt(typeIdx)
                    val date = cursor.getLong(dateIdx)
                    val duration = cursor.getInt(durIdx)

                    val mappedType = when (rawType) {
                        CallLog.Calls.INCOMING_TYPE -> "INCOMING"
                        CallLog.Calls.OUTGOING_TYPE -> "OUTGOING"
                        CallLog.Calls.MISSED_TYPE -> "MISSED"
                        CallLog.Calls.REJECTED_TYPE, CallLog.Calls.BLOCKED_TYPE -> "REJECTED"
                        else -> "OUTGOING"
                    }

                    // Negate ID so system call log rows never collide with local Room auto-generated IDs
                    result.add(
                        LocalCallRecordEntity(
                            id = -sysId,
                            contactId = null,
                            displayName = name,
                            phoneNumber = number,
                            photoUri = photo,
                            callType = mappedType,
                            timestamp = date,
                            durationSeconds = duration,
                            simSlot = null,
                        ),
                    )
                    count++
                }
            }
        }
        result
    }

    @SuppressLint("MissingPermission")
    suspend fun deleteSystemCallLogEntry(systemId: Long): Boolean = withContext(Dispatchers.IO) {
        if (!hasWritePermission()) return@withContext false
        runCatching {
            val count = context.contentResolver.delete(
                CallLog.Calls.CONTENT_URI,
                "${CallLog.Calls._ID} = ?",
                arrayOf(systemId.toString()),
            )
            count > 0
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    suspend fun clearSystemCallLog(): Boolean = withContext(Dispatchers.IO) {
        if (!hasWritePermission()) return@withContext false
        runCatching {
            context.contentResolver.delete(CallLog.Calls.CONTENT_URI, null, null) >= 0
        }.getOrDefault(false)
    }
}
