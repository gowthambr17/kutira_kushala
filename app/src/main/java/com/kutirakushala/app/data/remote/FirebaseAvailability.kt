package com.kutirakushala.app.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAvailability @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val isConfigured: Boolean
        get() = try {
            FirebaseApp.initializeApp(context) != null
        } catch (_: Exception) {
            false
        }
}
