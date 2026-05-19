package com.kutirakushala.app.feature.buyer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.DirectoryFilter
import com.kutirakushala.app.core.model.Favorite
import com.kutirakushala.app.core.model.Inquiry
import com.kutirakushala.app.core.model.InquiryStatus
import com.kutirakushala.app.core.model.ProductCategory
import com.kutirakushala.app.core.model.Report
import com.kutirakushala.app.core.model.ReportTargetType
import com.kutirakushala.app.core.util.AppFormatters
import com.kutirakushala.app.domain.repository.MarketplaceRepository
import com.kutirakushala.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BuyerUiState(
    val userId: String = "",
    val businesses: List<BusinessProfile> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val filter: DirectoryFilter = DirectoryFilter(),
)

@HiltViewModel
class BuyerViewModel @Inject constructor(
    private val marketplaceRepository: MarketplaceRepository,
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val filterState = MutableStateFlow(DirectoryFilter())

    val uiState = combine(
        sessionRepository.session,
        marketplaceRepository.observeBusinesses(),
        filterState,
    ) { session, businesses, filter ->
        val favoriteIds = if (session.userId.isBlank()) emptySet() else {
            marketplaceRepository.observeFavorites(session.userId).first().map(Favorite::businessId).toSet()
        }
        val filtered = businesses.filter { business ->
            val matchesQuery = filter.query.isBlank() || business.businessName.contains(filter.query, ignoreCase = true) ||
                business.categories.any { it.name.contains(filter.query, ignoreCase = true) }
            val matchesCategory = filter.category == null || filter.category in business.categories
            val matchesCity = filter.city.isBlank() || business.location.city.contains(filter.city, ignoreCase = true)
            val matchesVerified = !filter.verifiedOnly || business.verificationStatus.name == "VERIFIED"
            val matchesAvailability = !filter.availableThisWeekOnly || business.capacity.openForOrders
            val matchesCapacity = business.capacity.weeklyAvailable >= filter.minimumCapacity
            matchesQuery && matchesCategory && matchesCity && matchesVerified && matchesAvailability && matchesCapacity
        }
        BuyerUiState(
            userId = session.userId,
            businesses = filtered,
            favorites = favoriteIds,
            filter = filter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BuyerUiState(),
    )

    fun updateFilter(transform: (DirectoryFilter) -> DirectoryFilter) {
        filterState.value = transform(filterState.value)
    }

    fun businessFlow(businessId: String): StateFlow<BusinessProfile?> = marketplaceRepository.observeBusiness(businessId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    fun productsFlow(businessId: String) = marketplaceRepository.observeProducts(businessId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun toggleFavorite(businessId: String) {
        val userId = uiState.value.userId
        if (userId.isBlank()) return
        viewModelScope.launch {
            marketplaceRepository.toggleFavorite(userId, businessId)
        }
    }

    fun submitInquiry(
        businessId: String,
        buyerName: String,
        buyerPhone: String,
        quantity: Int,
        deadline: String,
        message: String,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            marketplaceRepository.submitInquiry(
                Inquiry(
                    id = AppFormatters.newId(),
                    businessId = businessId,
                    buyerId = uiState.value.userId,
                    buyerName = buyerName,
                    buyerPhone = buyerPhone,
                    quantity = quantity,
                    deadline = deadline,
                    message = message,
                    status = InquiryStatus.NEW,
                    createdAtEpochMillis = System.currentTimeMillis(),
                    updatedAtEpochMillis = System.currentTimeMillis(),
                )
            )
            onSuccess()
        }
    }

    fun reportBusiness(businessId: String) {
        viewModelScope.launch {
            marketplaceRepository.submitReport(
                Report(
                    id = AppFormatters.newId(),
                    reporterId = uiState.value.userId,
                    targetId = businessId,
                    targetType = ReportTargetType.BUSINESS,
                    reason = "Listing review requested",
                    description = "Buyer requested moderation review for catalog or business details.",
                    createdAtEpochMillis = System.currentTimeMillis(),
                )
            )
        }
    }
}
