package com.kutirakushala.app.domain.repository

import android.app.Activity
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.DirectoryFilter
import com.kutirakushala.app.core.model.Favorite
import com.kutirakushala.app.core.model.Inquiry
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.core.model.LocalSession
import com.kutirakushala.app.core.model.ModerationAction
import com.kutirakushala.app.core.model.Product
import com.kutirakushala.app.core.model.Report
import com.kutirakushala.app.core.model.UserRole
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    val session: Flow<LocalSession>

    suspend fun signInWithEmail(
        displayName: String,
        email: String,
        password: String,
        role: UserRole,
    ): Result<LocalSession>

    suspend fun requestPhoneOtp(phone: String, role: UserRole, activity: Activity?): Result<String>

    suspend fun verifyPhoneOtp(
        displayName: String,
        phone: String,
        verificationToken: String,
        otp: String,
        role: UserRole,
        activity: Activity?,
    ): Result<LocalSession>

    suspend fun updateRole(role: UserRole)

    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun updateLanguage(language: LanguageOption)

    suspend fun signOut()
}

interface MarketplaceRepository {
    fun observeBusinesses(): Flow<List<BusinessProfile>>

    fun observeBusiness(businessId: String): Flow<BusinessProfile?>

    fun observeProducts(businessId: String): Flow<List<Product>>

    fun observeSellerProfile(ownerId: String): Flow<BusinessProfile?>

    fun observeSellerProducts(ownerId: String): Flow<List<Product>>

    fun observeInquiriesForBusiness(businessId: String): Flow<List<Inquiry>>

    fun observeFavorites(userId: String): Flow<List<Favorite>>

    fun observeReports(): Flow<List<Report>>

    fun observeModerationActions(): Flow<List<ModerationAction>>

    suspend fun refreshMarketplace()

    suspend fun saveBusinessProfile(profile: BusinessProfile): Result<Unit>

    suspend fun saveProduct(product: Product): Result<Unit>

    suspend fun submitInquiry(inquiry: Inquiry): Result<Unit>

    suspend fun updateInquiryStatus(inquiryId: String, status: com.kutirakushala.app.core.model.InquiryStatus): Result<Unit>

    suspend fun toggleFavorite(userId: String, businessId: String): Result<Unit>

    suspend fun submitReport(report: Report): Result<Unit>

    suspend fun moderateBusiness(action: ModerationAction): Result<Unit>

    suspend fun syncPendingOperations(): Result<Unit>

    suspend fun seedIfNeeded()

    suspend fun filterBusinesses(filter: DirectoryFilter): List<BusinessProfile>
}
