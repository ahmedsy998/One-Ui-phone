package com.example.telecom

import android.content.Context
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.DisconnectCause
import android.telecom.InCallService
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import com.example.OneUiPhoneApp
import com.example.data.device.PhoneIntentHelper
import com.example.data.model.CallerBackgroundCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LiveCallUiState(
    val phoneNumber: String = "",
    val displayName: String = "",
    val contactId: String? = null,
    val photoUri: String? = null,
    val backgroundId: String = CallerBackgroundCatalog.DEFAULT_ID,
    val animateBackground: Boolean = true,
    val callState: Int = Call.STATE_NEW,
    val connectTimeMillis: Long = 0L,
    val simLabel: String? = null,
    val isMuted: Boolean = false,
    val audioRoute: Int = CallAudioState.ROUTE_EARPIECE,
    val supportedRouteMask: Int = CallAudioState.ROUTE_EARPIECE or CallAudioState.ROUTE_SPEAKER,
    val hasSecondCall: Boolean = false,
    val disconnectReason: String? = null,
)

/**
 * Central state bridge connecting the real Android [InCallService] callbacks to [CallActivity].
 * Holds zero simulated state — every field reflects real [android.telecom.Call] telemetry.
 */
object OneUiCallManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var inCallService: InCallService? = null
    private var primaryCall: Call? = null
    private var secondaryCall: Call? = null

    private val _uiState = MutableStateFlow<LiveCallUiState?>(null)
    val uiState: StateFlow<LiveCallUiState?> = _uiState.asStateFlow()

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            if (call == primaryCall) {
                updateFromPrimaryCall(call, state)
                if (state == Call.STATE_DISCONNECTED) {
                    inCallService?.let { CallNotificationHelper.cancelIncomingNotification(it) }
                }
            } else {
                refreshSecondaryFlag()
            }
        }

        override fun onDetailsChanged(call: Call, details: Call.Details) {
            if (call == primaryCall) {
                val number = extractNumber(details)
                if (number.isNotBlank() && number != _uiState.value?.phoneNumber) {
                    _uiState.value = _uiState.value?.copy(phoneNumber = number)
                    inCallService?.let { resolveCallerIdentity(it, number) }
                }
            }
        }
    }

    fun attachService(service: InCallService) {
        inCallService = service
    }

    fun detachService(service: InCallService) {
        if (inCallService == service) {
            inCallService = null
        }
    }

    fun onCallAdded(service: InCallService, call: Call) {
        inCallService = service
        call.registerCallback(callCallback)

        if (primaryCall == null || currentStateOf(primaryCall) == Call.STATE_DISCONNECTED) {
            primaryCall = call
        } else if (secondaryCall == null && secondaryCall != call) {
            secondaryCall = call
        }

        val current = primaryCall ?: call
        val number = extractNumber(current.details)
        val simLabel = resolveSimLabel(service, current.details)
        val state = currentStateOf(current)

        _uiState.value = LiveCallUiState(
            phoneNumber = number,
            displayName = number,
            callState = state,
            connectTimeMillis = current.details?.connectTimeMillis ?: 0L,
            simLabel = simLabel,
            isMuted = service.callAudioState?.isMuted ?: false,
            audioRoute = service.callAudioState?.route ?: CallAudioState.ROUTE_EARPIECE,
            supportedRouteMask = service.callAudioState?.supportedRouteMask
                ?: (CallAudioState.ROUTE_EARPIECE or CallAudioState.ROUTE_SPEAKER),
            hasSecondCall = secondaryCall != null,
        )

        resolveCallerIdentity(service, number)
    }

    fun onCallRemoved(service: InCallService, call: Call) {
        call.unregisterCallback(callCallback)
        if (call == primaryCall) {
            val next = secondaryCall
            primaryCall = next
            secondaryCall = null
            if (next != null) {
                val number = extractNumber(next.details)
                updateFromPrimaryCall(next, currentStateOf(next))
                resolveCallerIdentity(service, number)
            } else {
                CallNotificationHelper.cancelIncomingNotification(service)
                _uiState.value = null
            }
        } else if (call == secondaryCall) {
            secondaryCall = null
            refreshSecondaryFlag()
        }
    }

    fun onAudioStateChanged(audioState: CallAudioState) {
        val current = _uiState.value ?: return
        _uiState.value = current.copy(
            isMuted = audioState.isMuted,
            audioRoute = audioState.route,
            supportedRouteMask = audioState.supportedRouteMask,
        )
    }

    fun answer() {
        val call = primaryCall ?: return
        runCatching {
            call.answer(VideoProfile.STATE_AUDIO_ONLY)
        }
        inCallService?.let { CallNotificationHelper.cancelIncomingNotification(it) }
    }

    fun reject(withMessage: Boolean = false, message: String? = null) {
        val call = primaryCall ?: return
        runCatching {
            if (withMessage && !message.isNullOrBlank()) {
                call.reject(true, message)
            } else {
                call.reject(false, null)
            }
        }
        inCallService?.let { CallNotificationHelper.cancelIncomingNotification(it) }
    }

    fun disconnect() {
        val call = primaryCall ?: return
        runCatching {
            if (currentStateOf(call) == Call.STATE_RINGING) {
                call.reject(false, null)
            } else {
                call.disconnect()
            }
        }
        inCallService?.let { CallNotificationHelper.cancelIncomingNotification(it) }
    }

    fun toggleHold() {
        val call = primaryCall ?: return
        runCatching {
            if (currentStateOf(call) == Call.STATE_HOLDING) {
                call.unhold()
            } else {
                call.hold()
            }
        }
    }

    fun swapCalls() {
        val first = primaryCall ?: return
        val second = secondaryCall ?: return
        runCatching {
            if (currentStateOf(first) == Call.STATE_ACTIVE) first.hold()
            if (currentStateOf(second) == Call.STATE_HOLDING) second.unhold()
            primaryCall = second
            secondaryCall = first
            updateFromPrimaryCall(second, currentStateOf(second))
            inCallService?.let { resolveCallerIdentity(it, extractNumber(second.details)) }
        }
    }

    fun toggleMute() {
        val service = inCallService ?: return
        val muted = service.callAudioState?.isMuted ?: false
        runCatching { service.setMuted(!muted) }
    }

    fun setAudioRoute(route: Int) {
        val service = inCallService ?: return
        runCatching { service.setAudioRoute(route) }
    }

    fun playDtmf(digit: Char) {
        runCatching { primaryCall?.playDtmfTone(digit) }
    }

    fun stopDtmf() {
        runCatching { primaryCall?.stopDtmfTone() }
    }

    fun hasActiveCall(): Boolean = primaryCall != null && currentStateOf(primaryCall) != Call.STATE_DISCONNECTED

    private fun refreshSecondaryFlag() {
        _uiState.value = _uiState.value?.copy(hasSecondCall = secondaryCall != null)
    }

    private fun updateFromPrimaryCall(call: Call, state: Int) {
        val current = _uiState.value ?: LiveCallUiState()
        val cause = if (state == Call.STATE_DISCONNECTED) {
            disconnectReasonText(call.details?.disconnectCause)
        } else null
        val connectMillis = call.details?.connectTimeMillis ?: current.connectTimeMillis
        _uiState.value = current.copy(
            phoneNumber = extractNumber(call.details).ifBlank { current.phoneNumber },
            callState = state,
            connectTimeMillis = connectMillis,
            hasSecondCall = secondaryCall != null,
            disconnectReason = cause,
        )
    }

    private fun resolveCallerIdentity(context: Context, phoneNumber: String) {
        scope.launch {
            val app = context.applicationContext as? OneUiPhoneApp ?: return@launch
            val repo = app.container.repository
            val contacts = runCatching { repo.contactsRepository.loadContacts() }.getOrDefault(emptyList())
            val matched = contacts.firstOrNull { c ->
                c.phoneNumbers.any { PhoneIntentHelper.phonesMatch(it.number, phoneNumber) }
            }
            val (bgId, animate) = repo.resolveBackgroundId(matched?.id, phoneNumber)
            val current = _uiState.value ?: return@launch
            _uiState.value = current.copy(
                contactId = matched?.id,
                displayName = matched?.displayName ?: phoneNumber,
                photoUri = matched?.photoUri,
                backgroundId = bgId,
                animateBackground = animate,
            )
            // Refresh incoming notification title with resolved contact name
            if (current.callState == Call.STATE_RINGING) {
                CallNotificationHelper.showIncomingCallNotification(
                    context = context,
                    callerName = matched?.displayName ?: phoneNumber,
                    phoneNumber = phoneNumber,
                )
            }
        }
    }

    private fun resolveSimLabel(context: Context, details: Call.Details?): String? {
        val handle = details?.accountHandle ?: return null
        return runCatching {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            tm?.getPhoneAccount(handle)?.label?.toString()
        }.getOrNull()
    }

    private fun extractNumber(details: Call.Details?): String {
        return details?.handle?.schemeSpecificPart?.trim().orEmpty()
    }

    private fun currentStateOf(call: Call?): Int {
        if (call == null) return Call.STATE_DISCONNECTED
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            call.details.state
        } else {
            @Suppress("DEPRECATION")
            call.state
        }
    }

    private fun disconnectReasonText(cause: DisconnectCause?): String? {
        return cause?.label?.toString()?.takeIf { it.isNotBlank() }
    }
}
