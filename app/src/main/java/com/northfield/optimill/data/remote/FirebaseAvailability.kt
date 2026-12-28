package com.northfield.optimill.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp

object FirebaseAvailability {
    fun isConfigured(context: Context): Boolean = runCatching {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            true
        } else {
            FirebaseApp.initializeApp(context) != null
        }
    }.getOrDefault(false)
}
