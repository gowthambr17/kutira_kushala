package com.kutirakushala.app.feature.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kutirakushala.app.R
import com.kutirakushala.app.core.model.UserRole
import com.kutirakushala.app.core.ui.components.AppCard
import com.kutirakushala.app.core.ui.components.FilterChipItem
import com.kutirakushala.app.core.ui.components.KkTextField
import com.kutirakushala.app.core.ui.components.SectionHeader

@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity
    var emailMode by remember { mutableStateOf(true) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SectionHeader(
                title = stringResource(R.string.auth_title),
                subtitle = stringResource(R.string.auth_subtitle),
            )
            RolePicker(selected = uiState.selectedRole, onSelected = viewModel::updateRole)
            AppCard {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChipItem(text = "Email", selected = emailMode) { emailMode = true }
                    FilterChipItem(text = "Phone OTP", selected = !emailMode) { emailMode = false }
                }
                KkTextField(value = displayName, onValueChange = { displayName = it }, label = "Your name")
                if (emailMode) {
                    KkTextField(value = email, onValueChange = { email = it }, label = "Email")
                    KkTextField(value = password, onValueChange = { password = it }, label = "Password")
                    Button(
                        onClick = { viewModel.signInWithEmail(displayName, email, password, onAuthenticated) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(if (uiState.isLoading) "Signing in..." else "Continue with email")
                    }
                } else {
                    KkTextField(value = phone, onValueChange = { phone = it }, label = "Phone number")
                    if (uiState.phoneVerificationToken.isNotBlank()) {
                        KkTextField(value = otp, onValueChange = { otp = it }, label = "OTP code")
                        Button(
                            onClick = { viewModel.verifyPhoneOtp(displayName, phone, otp, activity, onAuthenticated) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text(if (uiState.isLoading) "Verifying..." else "Verify OTP")
                        }
                    } else {
                        Button(
                            onClick = { viewModel.requestPhoneOtp(phone, activity) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text(if (uiState.isLoading) "Sending..." else "Send OTP")
                        }
                    }
                }
                if (uiState.errorMessage.isNotBlank()) {
                    Text(uiState.errorMessage, color = MaterialTheme.colorScheme.error)
                }
                Text(
                    text = stringResource(R.string.offline_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
fun RoleSetupScreen(
    onDone: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SectionHeader("Choose your launch role", "This decides the home experience and data workflow.")
            RolePicker(selected = uiState.selectedRole, onSelected = viewModel::updateRole)
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Text(stringResource(R.string.action_continue))
            }
        }
    }
}

@Composable
private fun RolePicker(
    selected: UserRole,
    onSelected: (UserRole) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        UserRole.entries.forEach { role ->
            FilterChipItem(
                text = role.name.replace("_", " "),
                selected = role == selected,
                onClick = { onSelected(role) },
            )
        }
    }
}
