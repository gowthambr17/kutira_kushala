package com.kutirakushala.app.feature.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kutirakushala.app.R
import com.kutirakushala.app.core.ui.components.AppCard
import com.kutirakushala.app.core.ui.components.LabelValue
import com.kutirakushala.app.core.ui.components.SectionHeader
import com.kutirakushala.app.core.ui.components.StatusChip
import com.kutirakushala.app.feature.app.AppScreenScaffold

@Composable
fun AdminHomeScreen(
    onModeration: () -> Unit,
    onSettings: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val underReview = state.businesses.count { it.verificationStatus.name == "UNDER_REVIEW" || it.listingStatus.name == "UNDER_REVIEW" }
    AppScreenScaffold(title = stringResource(R.string.home_admin_title)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppCard {
                Text("Marketplace health snapshot", style = MaterialTheme.typography.titleLarge)
                LabelValue("Businesses", state.businesses.size.toString())
                LabelValue("Open reports", state.reports.size.toString())
                LabelValue("Under review", underReview.toString())
            }
            Button(onClick = onModeration, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Text(stringResource(R.string.moderation_title))
            }
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Text(stringResource(R.string.settings_title))
            }
        }
    }
}

@Composable
fun ModerationScreen(
    onBusinessSelected: (String) -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppScreenScaffold(title = stringResource(R.string.moderation_title)) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SectionHeader("Reported and review-pending businesses", "Approve credible units, suspend suspicious listings, and keep marketplace trust high.")
            }
            items(state.businesses) { business ->
                AppCard(onClick = { onBusinessSelected(business.id) }) {
                    Text(business.businessName, style = MaterialTheme.typography.titleLarge)
                    Text("${business.location.city}, ${business.location.state}")
                    StatusChip(business.verificationStatus.name, MaterialTheme.colorScheme.secondary)
                    LabelValue("Listing", business.listingStatus.name)
                    RowActions(
                        onVerify = { viewModel.verifyBusiness(business.id) },
                        onSuspend = { viewModel.suspendBusiness(business.id) },
                        onActivate = { viewModel.reactivateBusiness(business.id) },
                    )
                }
            }
            item {
                if (state.reports.isNotEmpty()) {
                    SectionHeader("Reports", "Recent moderation requests from buyers and admins.")
                }
            }
            items(state.reports) { report ->
                AppCard {
                    Text(report.reason, style = MaterialTheme.typography.titleLarge)
                    Text(report.description)
                    LabelValue("Target", report.targetId)
                }
            }
        }
    }
}

@Composable
private fun RowActions(
    onVerify: () -> Unit,
    onSuspend: () -> Unit,
    onActivate: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = onVerify, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Text(stringResource(R.string.action_verify))
        }
        OutlinedButton(onClick = onSuspend, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Text(stringResource(R.string.action_suspend))
        }
        OutlinedButton(onClick = onActivate, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Text(stringResource(R.string.action_activate))
        }
    }
}
