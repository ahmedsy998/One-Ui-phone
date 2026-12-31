package com.example.telecom

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telecom.TelecomManager

object DefaultDialerHelper {

    fun isDefaultDialer(context: Context): Boolean {
        return runCatching {
            val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            telecomManager?.defaultDialerPackage == context.packageName
        }.getOrDefault(false)
    }

    fun isDialerRoleAvailable(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
                roleManager?.isRoleAvailable(RoleManager.ROLE_DIALER) == true
            }.getOrDefault(false)
        } else {
            true
        }
    }

    fun createRequestDefaultDialerIntent(context: Context): Intent? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
                    ?: return null
                if (!roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) return null
                if (roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) return null
                roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
            } else {
                Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                    putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, context.packageName)
                }
            }
        }.getOrNull()
    }

    fun hasDialerIntentActivity(activity: Activity): Boolean {
        val intent = createRequestDefaultDialerIntent(activity) ?: return false
        return intent.resolveActivity(activity.packageManager) != null
    }
}
