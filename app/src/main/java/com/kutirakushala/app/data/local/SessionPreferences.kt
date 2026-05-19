package com.kutirakushala.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.core.model.LocalSession
import com.kutirakushala.app.core.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kutira_session")

class SessionPreferences(private val context: Context) {
    val session: Flow<LocalSession> = context.dataStore.data.map { prefs ->
        LocalSession(
            isLoggedIn = prefs[IS_LOGGED_IN] ?: false,
            userId = prefs[USER_ID].orEmpty(),
            role = prefs[ROLE]?.let(UserRole::valueOf),
            onboardingCompleted = prefs[ONBOARDING_COMPLETED] ?: false,
            preferredLanguage = prefs[LANGUAGE]?.let(LanguageOption::valueOf) ?: LanguageOption.ENGLISH,
            displayName = prefs[DISPLAY_NAME].orEmpty(),
            phone = prefs[PHONE].orEmpty(),
            email = prefs[EMAIL].orEmpty(),
        )
    }

    suspend fun update(transform: suspend (MutableSession) -> Unit) {
        context.dataStore.edit { prefs ->
            val mutable = MutableSession.fromPreferences(prefs)
            transform(mutable)
            mutable.persistInto(prefs)
        }
    }

    class MutableSession(
        var isLoggedIn: Boolean,
        var userId: String,
        var role: UserRole?,
        var onboardingCompleted: Boolean,
        var preferredLanguage: LanguageOption,
        var displayName: String,
        var phone: String,
        var email: String,
    ) {
        fun persistInto(prefs: MutablePreferences) {
            prefs[IS_LOGGED_IN] = isLoggedIn
            prefs[USER_ID] = userId
            prefs[ROLE] = role?.name.orEmpty()
            prefs[ONBOARDING_COMPLETED] = onboardingCompleted
            prefs[LANGUAGE] = preferredLanguage.name
            prefs[DISPLAY_NAME] = displayName
            prefs[PHONE] = phone
            prefs[EMAIL] = email
        }

        companion object {
            fun fromPreferences(prefs: Preferences): MutableSession = MutableSession(
                isLoggedIn = prefs[IS_LOGGED_IN] ?: false,
                userId = prefs[USER_ID].orEmpty(),
                role = prefs[ROLE]?.takeIf { it.isNotBlank() }?.let(UserRole::valueOf),
                onboardingCompleted = prefs[ONBOARDING_COMPLETED] ?: false,
                preferredLanguage = prefs[LANGUAGE]?.let(LanguageOption::valueOf) ?: LanguageOption.ENGLISH,
                displayName = prefs[DISPLAY_NAME].orEmpty(),
                phone = prefs[PHONE].orEmpty(),
                email = prefs[EMAIL].orEmpty(),
            )
        }
    }

    companion object {
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val USER_ID = stringPreferencesKey("user_id")
        private val ROLE = stringPreferencesKey("role")
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val LANGUAGE = stringPreferencesKey("language")
        private val DISPLAY_NAME = stringPreferencesKey("display_name")
        private val PHONE = stringPreferencesKey("phone")
        private val EMAIL = stringPreferencesKey("email")
    }
}
