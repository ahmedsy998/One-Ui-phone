package com.example.telecom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            CallNotificationHelper.ACTION_ANSWER -> {
                OneUiCallManager.answer()
                val uiIntent = Intent(context, CallActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                context.startActivity(uiIntent)
            }
            CallNotificationHelper.ACTION_DECLINE -> OneUiCallManager.reject()
            CallNotificationHelper.ACTION_END -> OneUiCallManager.disconnect()
        }
    }
}
