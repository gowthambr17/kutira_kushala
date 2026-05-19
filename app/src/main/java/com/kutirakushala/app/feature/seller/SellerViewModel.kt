package com.kutirakushala.app.feature.seller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakushala.app.core.model.BusinessHours
import com.kutirakushala.app.core.model.BusinessLocation
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.CapacitySnapshot
import com.kutirakushala.app.core.model.Inquiry
import com.kutirakushala.app.core.model.InquiryStatus
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.core.model.ListingStatus
import com.kutirakushala.app.core.model.Product
import com.kutirakushala.app.core.model.ProductCategory
import com.kutirakushala.app.core.model.UnitType
import com.kutirakushala.app.core.model.UserRole
import com.kutirakushala.app.core.model.VerificationStatus
import com.kutirakushala.app.core.util.AppFormatters
import com.kutirakushala.app.domain.repository.MarketplaceRepository
import com.kutirakushala.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SellerUiState(
    val ownerId: String = "",
    val profile: BusinessProfile? = null,
    val products: List<Product> = emptyList(),
    val inquiries: List<Inquiry> = emptyList(),
    val isSaving: Boolean = false,
    val errorMessage: String = "",
)

@HiltViewModel
class SellerViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val marketplaceRepository: MarketplaceRepository,
) : ViewModel() {
    val uiState = combine(
        sessionRepository.session,
        sessionRepository.session,
    ) { session, _ ->
        if (session.userId.isBlank()) {
            SellerUiState()
        } else {
            val profile = marketplaceRepository.observeSellerProfile(session.userId).first()
            val inquiries = profile?.let { marketplaceRepository.observeInquiriesForBusiness(it.id).first() }.orEmpty()
            SellerUiState(
                ownerId = session.userId,
                profile = profile,
                products = marketplaceRepository.observeSellerProducts(session.userId).first(),
                inquiries = inquiries,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SellerUiState(),
    )

    fun createDraftProfile(displayName: String, phone: String, email: String): BusinessProfile {
        val ownerId = uiState.value.ownerId.ifBlank { AppFormatters.newId() }
        return BusinessProfile(
            id = uiState.value.profile?.id ?: "biz-${ownerId.takeLast(6)}",
            ownerId = ownerId,
            businessName = "",
            ownerName = displayName,
            teamPhotoUrl = "",
            galleryImageUrls = emptyList(),
            categories = listOf(ProductCategory.CRAFT),
            story = "",
            languages = listOf(LanguageOption.ENGLISH),
            yearsActive = 1,
            location = BusinessLocation(),
            hours = BusinessHours("Mon-Sat", "09:00", "18:00"),
            verificationStatus = VerificationStatus.UNVERIFIED,
            listingStatus = ListingStatus.DRAFT,
            trustBadges = emptyList(),
            capacity = CapacitySnapshot(),
            minimumOrderNote = "",
            phone = phone,
            whatsapp = phone,
            email = email,
            isWomanLed = true,
            profileCompleteness = 0,
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
    }

    fun createDraftProduct(): Product {
        val profile = uiState.value.profile
        return Product(
            id = AppFormatters.newId(),
            businessId = profile?.id.orEmpty(),
            ownerId = uiState.value.ownerId,
            name = "",
            category = ProductCategory.CRAFT,
            description = "",
            imageUrls = emptyList(),
            wholesalePrice = 0.0,
            minimumOrderQuantity = 10,
            unitType = UnitType.PIECE,
            leadTimeDays = 5,
            isActive = true,
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
    }

    fun saveProfile(profile: BusinessProfile, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val enriched = profile.copy(
                listingStatus = ListingStatus.UNDER_REVIEW,
                trustBadges = buildTrustBadges(profile),
                profileCompleteness = computeCompleteness(profile),
                updatedAtEpochMillis = System.currentTimeMillis(),
            )
            marketplaceRepository.saveBusinessProfile(enriched)
            sessionRepository.setOnboardingCompleted(true)
            onSaved()
        }
    }

    fun saveProduct(product: Product, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            marketplaceRepository.saveProduct(product.copy(updatedAtEpochMillis = System.currentTimeMillis()))
            onSaved()
        }
    }

    fun updateCapacity(daily: Int, weekly: Int, openForOrders: Boolean, leadDays: Int, onSaved: () -> Unit = {}) {
        val current = uiState.value.profile ?: return
        saveProfile(
            current.copy(
                capacity = current.capacity.copy(
                    dailyCapacity = daily,
                    weeklyAvailable = weekly,
                    openForOrders = openForOrders,
                    leadTimeDays = leadDays,
                    lastUpdatedEpochMillis = System.currentTimeMillis(),
                ),
            ),
            onSaved,
        )
    }

    fun updateInquiryStatus(inquiryId: String, status: InquiryStatus) {
        viewModelScope.launch {
            marketplaceRepository.updateInquiryStatus(inquiryId, status)
        }
    }

    private fun computeCompleteness(profile: BusinessProfile): Int {
        var points = 0
        if (profile.businessName.isNotBlank()) points += 12
        if (profile.story.length >= 30) points += 12
        if (profile.teamPhotoUrl.isNotBlank()) points += 10
        if (profile.galleryImageUrls.isNotEmpty()) points += 10
        if (profile.categories.isNotEmpty()) points += 10
        if (profile.phone.length >= 10) points += 10
        if (profile.location.city.isNotBlank()) points += 8
        if (profile.location.state.isNotBlank()) points += 8
        if (profile.hours.workingDays.isNotBlank()) points += 6
        if (profile.capacity.weeklyAvailable > 0) points += 8
        if (profile.minimumOrderNote.isNotBlank()) points += 6
        return points.coerceAtMost(100)
    }

    private fun buildTrustBadges(profile: BusinessProfile): List<String> = buildList {
        if (profile.isWomanLed) add("Women Led")
        if (profile.capacity.weeklyAvailable >= 500) add("High Capacity")
        if (profile.profileCompleteness >= 80) add("Detailed Profile")
        if (profile.verificationStatus == VerificationStatus.VERIFIED) add("Verified")
    }
}
