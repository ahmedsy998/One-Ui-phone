package com.example.telecom

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import com.example.R

object CallNotificationHelper {
    const val CHANNEL_ID_INCOMING = "oneui_incoming_calls"
    const val CHANNEL_ID_ONGOING = "oneui_ongoing_calls"
    const val NOTIFICATION_ID_CALL = 41001

    const val ACTION_ANSWER = "com.example.telecom.ACTION_ANSWER"
    const val ACTION_DECLINE = "com.example.telecom.ACTION_DECLINE"
    const val ACTION_END = "com.example.telecom.ACTION_END"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val incomingChannel = NotificationChannel(
            CHANNEL_ID_INCOMING,
            context.getString(R.string.notification_channel_incoming),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notification_channel_incoming_desc)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            setBypassDnd(true)
            enableVibration(true)
            val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            setSound(
                ringtoneUri,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
        }

        val ongoingChannel = NotificationChannel(
            CHANNEL_ID_ONGOING,
            context.getString(R.string.notification_channel_ongoing),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_ongoing_desc)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }

        nm.createNotificationChannel(incomingChannel)
        nm.createNotificationChannel(ongoingChannel)
    }

    fun showIncomingCallNotification(
        context: Context,
        callerName: String,
        phoneNumber: String,
    ) {
        ensureChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val fullScreenIntent = Intent(context, CallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val fullScreenPi = PendingIntent.getActivity(
            context,
            100,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val answerPi = PendingIntent.getBroadcast(
            context,
            101,
            Intent(context, CallActionReceiver::class.java).setAction(ACTION_ANSWER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val declinePi = PendingIntent.getBroadcast(
            context,
            102,
            Intent(context, CallActionReceiver::class.java).setAction(ACTION_DECLINE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val person = Person.Builder()
            .setName(callerName.ifBlank { context.getString(R.string.recents_unknown_caller) })
            .setImportant(true)
            .build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_INCOMING)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(callerName.ifBlank { context.getString(R.string.recents_unknown_caller) })
            .setContentText(phoneNumber.ifBlank { context.getString(R.string.call_state_incoming) })
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPi, true)
            .setContentIntent(fullScreenPi)
            .setStyle(
                NotificationCompat.CallStyle.forIncomingCall(person, declinePi, answerPi),
            )
            .build()

        runCatching {
            nm.notify(NOTIFICATION_ID_CALL, notification)
        }
    }

    fun showOngoingCallNotification(
        context: Context,
        callerName: String,
        phoneNumber: String,
    ) {
        ensureChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val contentIntent = Intent(context, CallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            200,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val endPi = PendingIntent.getBroadcast(
            context,
            201,
            Intent(context, CallActionReceiver::class.java).setAction(ACTION_END),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val person = Person.Builder()
            .setName(callerName.ifBlank { context.getString(R.string.recents_unknown_caller) })
            .build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ONGOING)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(callerName.ifBlank { context.getString(R.string.recents_unknown_caller) })
            .setContentText(phoneNumber.ifBlank { context.getString(R.string.call_state_connected) })
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(contentPi)
            .setStyle(
                NotificationCompat.CallStyle.forOngoingCall(person, endPi),
            )
            .build()

        runCatching {
            nm.notify(NOTIFICATION_ID_CALL, notification)
        }
    }

    fun cancelIncomingNotification(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        nm.cancel(NOTIFICATION_ID_CALL)
    }
}
