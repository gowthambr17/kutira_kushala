package com.kutirakushala.app.data.repository

import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.DirectoryFilter
import com.kutirakushala.app.core.model.Favorite
import com.kutirakushala.app.core.model.Inquiry
import com.kutirakushala.app.core.model.InquiryStatus
import com.kutirakushala.app.core.model.ModerationAction
import com.kutirakushala.app.core.model.PendingSyncOperation
import com.kutirakushala.app.core.model.Product
import com.kutirakushala.app.core.model.Report
import com.kutirakushala.app.core.analytics.AnalyticsLogger
import com.kutirakushala.app.data.local.MarketplaceDao
import com.kutirakushala.app.data.remote.FirebaseAvailability
import com.kutirakushala.app.data.remote.FirebaseMarketplaceDataSource
import com.kutirakushala.app.data.remote.MediaUploadManager
import com.kutirakushala.app.domain.repository.MarketplaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketplaceRepositoryImpl @Inject constructor(
    private val dao: MarketplaceDao,
    private val firebaseAvailability: FirebaseAvailability,
    private val remote: FirebaseMarketplaceDataSource,
    private val mediaUploadManager: MediaUploadManager,
    private val analyticsLogger: AnalyticsLogger,
) : MarketplaceRepository {
    override fun observeBusinesses(): Flow<List<BusinessProfile>> = dao.observeBusinesses().map { items ->
        items.map { it.toDomain() }
    }

    override fun observeBusiness(businessId: String): Flow<BusinessProfile?> = dao.observeBusiness(businessId).map { it?.toDomain() }

    override fun observeProducts(businessId: String): Flow<List<Product>> = dao.observeProducts(businessId).map { items ->
        items.map { it.toDomain() }
    }

    override fun observeSellerProfile(ownerId: String): Flow<BusinessProfile?> = dao.observeSellerProfile(ownerId).map { it?.toDomain() }

    override fun observeSellerProducts(ownerId: String): Flow<List<Product>> = dao.observeSellerProducts(ownerId).map { items ->
        items.map { it.toDomain() }
    }

    override fun observeInquiriesForBusiness(businessId: String): Flow<List<Inquiry>> = dao.observeInquiries(businessId).map { items ->
        items.map { it.toDomain() }
    }

    override fun observeFavorites(userId: String): Flow<List<Favorite>> = dao.observeFavorites(userId).map { items ->
        items.map { it.toDomain() }
    }

    override fun observeReports(): Flow<List<Report>> = dao.observeReports().map { items -> items.map { it.toDomain() } }

    override fun observeModerationActions(): Flow<List<ModerationAction>> =
        dao.observeModerationActions().map { items -> items.map { it.toDomain() } }

    override suspend fun refreshMarketplace() {
        seedIfNeeded()
        if (!firebaseAvailability.isConfigured) return
        runCatching {
            val businesses = remote.fetchBusinesses()
            if (businesses.isNotEmpty()) {
                dao.upsertBusinesses(businesses.map { it.toEntity() })
            }
            val products = remote.fetchProducts()
            if (products.isNotEmpty()) {
                dao.upsertProducts(products.map { it.toEntity() })
            }
            remote.fetchReports().forEach { dao.upsertReport(it.toEntity()) }
            remote.fetchModerationActions().forEach { dao.upsertModerationAction(it.toEntity()) }
        }
    }

    override suspend fun saveBusinessProfile(profile: BusinessProfile): Result<Unit> = runCatching {
        dao.upsertBusiness(profile.toEntity())
        dao.enqueueSync(PendingSyncOperation.UPSERT_PROFILE.toEntity(profile.id))
        syncPendingOperations()
        analyticsLogger.logEvent("business_profile_saved", mapOf("businessId" to profile.id))
    }

    override suspend fun saveProduct(product: Product): Result<Unit> = runCatching {
        dao.upsertProduct(product.toEntity())
        dao.enqueueSync(PendingSyncOperation.UPSERT_PRODUCT.toEntity(product.id, product.businessId))
        syncPendingOperations()
        analyticsLogger.logEvent("product_saved", mapOf("productId" to product.id))
    }

    override suspend fun submitInquiry(inquiry: Inquiry): Result<Unit> = runCatching {
        dao.upsertInquiry(inquiry.toEntity())
        dao.enqueueSync(PendingSyncOperation.UPSERT_INQUIRY.toEntity(inquiry.id, inquiry.businessId))
        syncPendingOperations()
        analyticsLogger.logEvent("inquiry_submitted", mapOf("businessId" to inquiry.businessId))
    }

    override suspend fun updateInquiryStatus(inquiryId: String, status: InquiryStatus): Result<Unit> = runCatching {
        val current = dao.getInquiry(inquiryId) ?: return@runCatching
        dao.upsertInquiry(current.copy(status = status.name, updatedAtEpochMillis = System.currentTimeMillis()))
        dao.enqueueSync(PendingSyncOperation.UPSERT_INQUIRY.toEntity(inquiryId, current.businessId))
        syncPendingOperations()
    }

    override suspend fun toggleFavorite(userId: String, businessId: String): Result<Unit> = runCatching {
        val favorite = dao.isFavorite(userId, businessId)
        if (favorite) {
            dao.deleteFavorite(userId, businessId)
        } else {
            dao.upsertFavorite(Favorite(userId, businessId, System.currentTimeMillis()).toEntity())
        }
        dao.enqueueSync(PendingSyncOperation.TOGGLE_FAVORITE.toEntity(userId, businessId))
        syncPendingOperations()
        analyticsLogger.logEvent("favorite_toggled", mapOf("businessId" to businessId))
    }

    override suspend fun submitReport(report: Report): Result<Unit> = runCatching {
        dao.upsertReport(report.toEntity())
        dao.enqueueSync(PendingSyncOperation.SUBMIT_REPORT.toEntity(report.id, report.targetId))
        syncPendingOperations()
        analyticsLogger.logEvent("report_submitted", mapOf("targetId" to report.targetId))
    }

    override suspend fun moderateBusiness(action: ModerationAction): Result<Unit> = runCatching {
        dao.upsertModerationAction(action.toEntity())
        val profile = dao.observeBusiness(action.targetId).first()?.toDomain()
        if (profile != null) {
            dao.upsertBusiness(
                profile.copy(
                    listingStatus = action.listingStatus,
                    verificationStatus = action.verificationStatus,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ).toEntity()
            )
        }
        dao.enqueueSync(PendingSyncOperation.MODERATE_PROFILE.toEntity(action.id, action.targetId))
        syncPendingOperations()
        analyticsLogger.logEvent("moderation_action", mapOf("targetId" to action.targetId, "status" to action.listingStatus.name))
    }

    override suspend fun syncPendingOperations(): Result<Unit> = runCatching {
        if (!firebaseAvailability.isConfigured) return@runCatching
        dao.getPendingSyncItems().forEach { pending ->
            when (PendingSyncOperation.valueOf(pending.operationType)) {
                PendingSyncOperation.UPSERT_PROFILE -> {
                    val profile = dao.observeBusiness(pending.primaryId).first()?.toDomain() ?: return@forEach
                    val uploadedProfile = profile.copy(
                        teamPhotoUrl = mediaUploadManager.prepareImageUrls(listOf(profile.teamPhotoUrl).filter { it.isNotBlank() }, "profiles").firstOrNull().orEmpty()
                            .ifBlank { profile.teamPhotoUrl },
                        galleryImageUrls = mediaUploadManager.prepareImageUrls(profile.galleryImageUrls, "profiles"),
                    )
                    dao.upsertBusiness(uploadedProfile.toEntity())
                    remote.pushBusinessProfile(uploadedProfile)
                }
                PendingSyncOperation.UPSERT_PRODUCT -> {
                    val product = dao.getProduct(pending.primaryId)?.toDomain() ?: return@forEach
                    val uploadedProduct = product.copy(
                        imageUrls = mediaUploadManager.prepareImageUrls(product.imageUrls, "products"),
                    )
                    dao.upsertProduct(uploadedProduct.toEntity())
                    remote.pushProduct(uploadedProduct)
                }
                PendingSyncOperation.UPSERT_INQUIRY -> {
                    val inquiry = dao.getInquiry(pending.primaryId)?.toDomain() ?: return@forEach
                    remote.pushInquiry(inquiry)
                }
                PendingSyncOperation.TOGGLE_FAVORITE -> {
                    if (dao.isFavorite(pending.primaryId, pending.secondaryId)) {
                        remote.setFavorite(Favorite(pending.primaryId, pending.secondaryId, System.currentTimeMillis()))
                    } else {
                        remote.removeFavorite(pending.primaryId, pending.secondaryId)
                    }
                }
                PendingSyncOperation.MODERATE_PROFILE -> {
                    val action = dao.observeModerationActions().first().firstOrNull { it.id == pending.primaryId }?.toDomain() ?: return@forEach
                    remote.moderateBusiness(action)
                }
                PendingSyncOperation.SUBMIT_REPORT -> {
                    val report = dao.observeReports().first().firstOrNull { it.id == pending.primaryId }?.toDomain() ?: return@forEach
                    remote.submitReport(report)
                }
            }
            dao.deleteSync(pending.id)
        }
    }

    override suspend fun seedIfNeeded() {
        if (dao.getBusinessCount() == 0) {
            dao.upsertBusinesses(SampleSeed.businesses.map { it.toEntity() })
            dao.upsertProducts(SampleSeed.products.map { it.toEntity() })
            dao.upsertInquiries(SampleSeed.inquiries.map { it.toEntity() })
        }
    }

    override suspend fun filterBusinesses(filter: DirectoryFilter): List<BusinessProfile> {
        return observeBusinesses().first().filter { business ->
            val matchesQuery = filter.query.isBlank() || business.businessName.contains(filter.query, ignoreCase = true)
            val matchesCategory = filter.category == null || filter.category in business.categories
            val matchesCity = filter.city.isBlank() || business.location.city.contains(filter.city, ignoreCase = true)
            val matchesDistrict = filter.district.isBlank() || business.location.district.contains(filter.district, ignoreCase = true)
            val matchesState = filter.state.isBlank() || business.location.state.contains(filter.state, ignoreCase = true)
            val matchesVerified = !filter.verifiedOnly || business.verificationStatus == com.kutirakushala.app.core.model.VerificationStatus.VERIFIED
            val matchesAvailability = !filter.availableThisWeekOnly || business.capacity.openForOrders
            val matchesCapacity = business.capacity.weeklyAvailable >= filter.minimumCapacity
            matchesQuery && matchesCategory && matchesCity && matchesDistrict && matchesState && matchesVerified && matchesAvailability && matchesCapacity
        }
    }
}
