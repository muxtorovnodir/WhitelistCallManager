package com.example.whitelistcallmanager

import android.telecom.Call
import android.telecom.CallScreeningService

/**
 * Whitelist-only incoming call screening.
 * Android passes saved-contact calls to this service only when READ_CONTACTS
 * permission has been granted to this app.
 */
class WhitelistCallScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        if (details.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        if (!PhoneRules.isEnabled(this)) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        val incomingNumber = details.handle?.schemeSpecificPart
        val allowed = PhoneRules.isAllowed(this, incomingNumber)

        if (allowed) {
            respondToCall(details, CallResponse.Builder().build())
        } else {
            // Caller audio/ringback is controlled by Android and the carrier.
            val response = CallResponse.Builder()
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSkipCallLog(false)
                .setSkipNotification(false)
                .build()
            respondToCall(details, response)
        }
    }
}
