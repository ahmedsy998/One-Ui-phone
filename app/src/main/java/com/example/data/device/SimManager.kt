package com.example.data.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat
import com.example.data.model.SimInfo

class SimManager(private val context: Context) {

    fun hasPhoneStatePermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun getActiveSims(): List<SimInfo> {
        if (!hasPhoneStatePermission()) return emptyList()
        return runCatching {
            val subManager = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
                ?: return emptyList()
            val list = subManager.activeSubscriptionInfoList.orEmpty()
            list.map { info ->
                SimInfo(
                    slotIndex = info.simSlotIndex,
                    displayName = info.displayName?.toString().orEmpty().ifBlank { "SIM ${info.simSlotIndex + 1}" },
                    carrierName = info.carrierName?.toString().orEmpty(),
                    subscriptionId = info.subscriptionId,
                )
            }.sortedBy { it.slotIndex }
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    fun getPhoneAccountHandleForSlot(slotIndex: Int): PhoneAccountHandle? {
        if (!hasPhoneStatePermission()) return null
        return runCatching {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager ?: return null
            val handles = tm.callCapablePhoneAccounts
            handles.getOrNull(slotIndex)
        }.getOrNull()
    }
}
