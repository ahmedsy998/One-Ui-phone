package com.example.telecom

import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService

/**
 * Official Android Telecom [InCallService] making One UI Phone eligible as the device default dialer.
 */
class OneUiInCallService : InCallService() {

    override fun onCreate() {
        super.onCreate()
        OneUiCallManager.attachService(this)
        CallNotificationHelper.ensureChannels(this)
    }

    override fun onDestroy() {
        OneUiCallManager.detachService(this)
        super.onDestroy()
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        OneUiCallManager.onCallAdded(this, call)

        val state = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details.state
        } else {
            @Suppress("DEPRECATION")
            call.state
        }
        val number = call.details?.handle?.schemeSpecificPart?.trim().orEmpty()

        if (state == Call.STATE_RINGING) {
            CallNotificationHelper.showIncomingCallNotification(this, number, number)
        } else {
            CallNotificationHelper.showOngoingCallNotification(this, number, number)
        }

        // Launch full-screen CallActivity displaying the caller's custom animated background
        runCatching {
            val intent = Intent(this, CallActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        OneUiCallManager.onCallRemoved(this, call)
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        super.onCallAudioStateChanged(audioState)
        OneUiCallManager.onAudioStateChanged(audioState)
    }
}
