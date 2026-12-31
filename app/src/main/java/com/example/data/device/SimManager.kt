package com.example.data.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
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
                val carrier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    info.carrierName?.toString().orEmpty()
                } else {
                    info.carrierName?.toString().orEmpty()
                }
                SimInfo(
                    slotIndex = info.simSlotIndex,
                    displayName = info.displayName?.toString().orEmpty().ifBlank { "SIM ${info.simSlotIndex + 1}" },
                    carrierName = carrier,
                    subscriptionId = info.subscriptionId,
                )
            }.sortedBy { it.slotIndex }
        }.getOrDefault(emptyList())
    }
}
