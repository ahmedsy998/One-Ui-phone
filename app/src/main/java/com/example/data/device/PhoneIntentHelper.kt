package com.example.data.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat

object PhoneIntentHelper {

    fun normalizePhoneNumber(raw: String): String {
        val cleaned = raw.trim()
        val hasPlus = cleaned.startsWith("+")
        val digits = cleaned.filter { it.isDigit() }
        return if (hasPlus) "+$digits" else digits
    }

    fun phonesMatch(a: String, b: String): Boolean {
        val na = normalizePhoneNumber(a).filter { it.isDigit() }
        val nb = normalizePhoneNumber(b).filter { it.isDigit() }
        if (na.isEmpty() || nb.isEmpty()) return false
        if (na == nb) return true
        val minLen = minOf(na.length, nb.length, 9)
        return minLen >= 7 && (na.endsWith(nb.takeLast(minLen)) || nb.endsWith(na.takeLast(minLen)))
    }

    fun formatDisplayNumber(raw: String): String {
        val clean = raw.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (clean.contains('*') || clean.contains('#') || clean.length <= 4) return clean
        val prefix = if (clean.startsWith("+")) "+" else ""
        val digits = clean.removePrefix("+")
        return when {
            digits.length <= 7 -> "$prefix${digits.chunked(3).joinToString(" ")}"
            digits.length == 10 -> "$prefix${digits.substring(0, 3)} ${digits.substring(3, 6)} ${digits.substring(6)}"
            digits.length == 11 -> "$prefix${digits.substring(0, 3)} ${digits.substring(3, 7)} ${digits.substring(7)}"
            digits.length == 12 -> "$prefix${digits.substring(0, 3)} ${digits.substring(3, 6)} ${digits.substring(6, 9)} ${digits.substring(9)}"
            else -> "$prefix${digits.chunked(3).joinToString(" ")}"
        }
    }

    fun isValidDialableNumber(raw: String): Boolean {
        val stripped = raw.trim().filter { it.isDigit() || it == '*' || it == '#' || it == '+' }
        return stripped.any { it.isDigit() }
    }

    /**
     * Places a real call directly via [TelecomManager.placeCall] when CALL_PHONE permission is granted
     * (supporting Dual-SIM [PhoneAccountHandle]), otherwise falls back cleanly to [Intent.ACTION_DIAL].
     */
    @SuppressLint("MissingPermission")
    fun placeRealCall(
        context: Context,
        phoneNumber: String,
        phoneAccountHandle: PhoneAccountHandle? = null,
    ): Boolean {
        val sanitized = phoneNumber.trim()
        if (!isValidDialableNumber(sanitized)) return false
        val uri = Uri.fromParts("tel", sanitized, null)
        val hasCallPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE,
        ) == PackageManager.PERMISSION_GRANTED

        if (hasCallPermission) {
            val placed = runCatching {
                val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                if (tm != null) {
                    val extras = Bundle().apply {
                        if (phoneAccountHandle != null) {
                            putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, phoneAccountHandle)
                        }
                    }
                    tm.placeCall(uri, extras)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
            if (placed) return true
        }
        return launchSystemDialer(context, sanitized)
    }

    fun launchSystemDialer(context: Context, phoneNumber: String): Boolean {
        val sanitized = phoneNumber.trim()
        if (!isValidDialableNumber(sanitized)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(sanitized)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    /**
     * Zero-permission compliant SMS intent (`ACTION_SENDTO` with `smsto:`).
     */
    fun launchSystemSms(context: Context, phoneNumber: String, body: String? = null): Boolean {
        val sanitized = phoneNumber.trim()
        if (!isValidDialableNumber(sanitized)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(sanitized)}")).apply {
                if (!body.isNullOrBlank()) {
                    putExtra("sms_body", body)
                }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun copyToClipboard(context: Context, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText("phone_number", text))
    }

    fun readFromClipboard(context: Context): String? {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val item = cm.primaryClip?.getItemAt(0) ?: return null
        return item.coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    }

    fun performLightHaptic(context: Context, enabled: Boolean) {
        if (!enabled) return
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(18L)
                }
            }
        }
    }
}
