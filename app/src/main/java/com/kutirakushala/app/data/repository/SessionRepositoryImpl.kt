package com.kutirakushala.app.data.repository

import android.app.Activity
import com.kutirakushala.app.core.analytics.AnalyticsLogger
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.core.model.LocalSession
import com.kutirakushala.app.core.model.UserRole
import com.kutirakushala.app.core.util.AppFormatters
import com.kutirakushala.app.data.local.SessionPreferences
import com.kutirakushala.app.data.remote.FirebaseAuthDataSource
import com.kutirakushala.app.data.remote.FirebaseAvailability
import com.kutirakushala.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val preferences: SessionPreferences,
    private val firebaseAvailability: FirebaseAvailability,
    private val firebaseAuthDataSource: FirebaseAuthDataSource,
    private val analyticsLogger: AnalyticsLogger,
) : SessionRepository {
    override val session: Flow<LocalSession> = preferences.session

    override suspend fun signInWithEmail(
        displayName: String,
        email: String,
        password: String,
        role: UserRole,
    ): Result<LocalSession> = runCatching {
        if (firebaseAvailability.isConfigured) {
            firebaseAuthDataSource.signInOrCreateWithEmail(email, password)
        }
        val session = LocalSession(
            isLoggedIn = true,
            userId = email.ifBlank { AppFormatters.newId() },
            role = role,
            onboardingCompleted = role == UserRole.BUYER || role == UserRole.ADMIN,
            displayName = displayName,
            phone = "",
            email = email,
        )
        persistSession(session)
        analyticsLogger.logEvent("auth_email_success", mapOf("role" to role.name))
        session
    }

    override suspend fun requestPhoneOtp(phone: String, role: UserRole, activity: Activity?): Result<String> {
        return if (firebaseAvailability.isConfigured) {
            firebaseAuthDataSource.requestPhoneOtp(phone, activity)
        } else {
            Result.success("local_bootstrap_$role")
        }
    }

    override suspend fun verifyPhoneOtp(
        displayName: String,
        phone: String,
        verificationToken: String,
        otp: String,
        role: UserRole,
        activity: Activity?,
    ): Result<LocalSession> = runCatching {
        if (firebaseAvailability.isConfigured && verificationToken != "instant_verification") {
            firebaseAuthDataSource.verifyPhoneOtp(verificationToken, otp)
        }
        val session = LocalSession(
            isLoggedIn = true,
            userId = phone.ifBlank { AppFormatters.newId() },
            role = role,
            onboardingCompleted = role == UserRole.BUYER || role == UserRole.ADMIN,
            displayName = displayName,
            phone = phone,
            email = "",
        )
        persistSession(session)
        analyticsLogger.logEvent("auth_phone_success", mapOf("role" to role.name))
        session
    }

    override suspend fun updateRole(role: UserRole) {
        preferences.update { it.role = role }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        preferences.update { it.onboardingCompleted = completed }
    }

    override suspend fun updateLanguage(language: LanguageOption) {
        preferences.update { it.preferredLanguage = language }
    }

    override suspend fun signOut() {
        if (firebaseAvailability.isConfigured) {
            firebaseAuthDataSource.signOut()
        }
        preferences.update {
            it.isLoggedIn = false
            it.userId = ""
            it.role = null
            it.onboardingCompleted = false
            it.displayName = ""
            it.phone = ""
            it.email = ""
        }
        analyticsLogger.logEvent("sign_out")
    }

    private suspend fun persistSession(session: LocalSession) {
        preferences.update {
            it.isLoggedIn = session.isLoggedIn
            it.userId = session.userId
            it.role = session.role
            it.onboardingCompleted = session.onboardingCompleted
            it.preferredLanguage = session.preferredLanguage
            it.displayName = session.displayName
            it.phone = session.phone
            it.email = session.email
        }
    }
}
