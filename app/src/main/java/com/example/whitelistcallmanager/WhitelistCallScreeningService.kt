package com.example.whitelistcallmanager

import android.telecom.Call
import android.telecom.CallScreeningService

class WhitelistCallScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        // Only filter incoming calls. Never interfere with outgoing calls.
        if (details.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        // If the user temporarily disables filtering, allow all calls.
        if (!PhoneRules.isEnabled(this)) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        val incomingNumber = details.handle?.schemeSpecificPart
        val allowed = PhoneRules.isAllowed(this, incomingNumber)

        if (allowed) {
            respondToCall(details, CallResponse.Builder().build())
        } else {
            // Reject the call. Android/network behavior determines what the
            // caller hears; this cannot force an "phone switched off" message.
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
