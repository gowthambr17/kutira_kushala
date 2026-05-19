package com.kutirakushala.app.feature.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.ListingStatus
import com.kutirakushala.app.core.model.ModerationAction
import com.kutirakushala.app.core.model.Report
import com.kutirakushala.app.core.model.VerificationStatus
import com.kutirakushala.app.core.util.AppFormatters
import com.kutirakushala.app.domain.repository.MarketplaceRepository
import com.kutirakushala.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminUiState(
    val adminId: String = "",
    val businesses: List<BusinessProfile> = emptyList(),
    val reports: List<Report> = emptyList(),
    val actions: List<ModerationAction> = emptyList(),
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    sessionRepository: SessionRepository,
    private val marketplaceRepository: MarketplaceRepository,
) : ViewModel() {
    val uiState = combine(
        sessionRepository.session,
        marketplaceRepository.observeBusinesses(),
        marketplaceRepository.observeReports(),
        marketplaceRepository.observeModerationActions(),
    ) { session, businesses, reports, actions ->
        AdminUiState(
            adminId = session.userId,
            businesses = businesses,
            reports = reports,
            actions = actions,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminUiState(),
    )

    fun verifyBusiness(businessId: String) = moderate(businessId, ListingStatus.ACTIVE, VerificationStatus.VERIFIED, "Verified after review")

    fun suspendBusiness(businessId: String) = moderate(businessId, ListingStatus.SUSPENDED, VerificationStatus.UNDER_REVIEW, "Suspended pending clarification")

    fun reactivateBusiness(businessId: String) = moderate(businessId, ListingStatus.ACTIVE, VerificationStatus.UNDER_REVIEW, "Reactivated after follow-up")

    private fun moderate(
        businessId: String,
        listingStatus: ListingStatus,
        verificationStatus: VerificationStatus,
        note: String,
    ) {
        viewModelScope.launch {
            marketplaceRepository.moderateBusiness(
                ModerationAction(
                    id = AppFormatters.newId(),
                    targetId = businessId,
                    adminId = uiState.value.adminId,
                    listingStatus = listingStatus,
                    verificationStatus = verificationStatus,
                    note = note,
                    createdAtEpochMillis = System.currentTimeMillis(),
                )
            )
        }
    }
}
