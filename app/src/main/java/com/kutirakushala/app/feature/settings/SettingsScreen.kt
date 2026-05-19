package com.kutirakushala.app.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kutirakushala.app.BuildConfig
import com.kutirakushala.app.R
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.core.ui.components.AppCard
import com.kutirakushala.app.core.ui.components.FilterChipItem
import com.kutirakushala.app.core.ui.components.SectionHeader
import com.kutirakushala.app.core.util.openWhatsApp
import com.kutirakushala.app.feature.app.AppScreenScaffold

@Composable
fun SettingsScreen(
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val context = LocalContext.current
    AppScreenScaffold(title = stringResource(R.string.settings_title)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader("Language, support, and account", "Keep the app comfortable for your team and easy to support in the field.")
            AppCard {
                Text("Language", style = MaterialTheme.typography.titleLarge)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LanguageOption.entries.forEach { language ->
                        FilterChipItem(
                            text = language.name,
                            selected = session.preferredLanguage == language,
                            onClick = { viewModel.updateLanguage(language) },
                        )
                    }
                }
            }
            AppCard {
                Text(stringResource(R.string.support_label), style = MaterialTheme.typography.titleLarge)
                Text("WhatsApp ${BuildConfig.SUPPORT_WHATSAPP_NUMBER}")
                Text(BuildConfig.SUPPORT_EMAIL)
                Button(
                    onClick = {
                        context.openWhatsApp(
                            BuildConfig.SUPPORT_WHATSAPP_NUMBER,
                            "Hello Kutira-Kushala support, I need help with the app."
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text("Open WhatsApp support")
                }
            }
            Button(
                onClick = { viewModel.signOut(onSignedOut) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(stringResource(R.string.action_sign_out))
            }
        }
    }
}
