package com.sobuj.familyguardian.core.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Bangladesh national emergency service. */
const val EMERGENCY_NUMBER_BD = "999"

/**
 * Opens the system dialer pre-filled with [number]. The user presses call themselves.
 * ACTION_DIAL needs no permission, so emergency help works even before any setup.
 *
 * @return false if no dialer app is available.
 */
fun Context.openEmergencyDialer(number: String = EMERGENCY_NUMBER_BD): Boolean {
    val intent = Intent(Intent.ACTION_DIAL, "tel:$number".toUri())
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
