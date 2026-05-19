package com.kutirakushala.app.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.Favorite
import com.kutirakushala.app.core.model.Inquiry
import com.kutirakushala.app.core.model.InquiryStatus
import com.kutirakushala.app.core.model.ModerationAction
import com.kutirakushala.app.core.model.Product
import com.kutirakushala.app.core.model.Report
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseMarketplaceDataSource @Inject constructor(
    private val firestore: FirebaseFirestore?,
    private val storage: FirebaseStorage?,
) {
    suspend fun fetchBusinesses(): List<BusinessProfile> =
        firestore?.collection("business_profiles")?.get()?.await()?.documents?.mapNotNull { it.toBusinessProfile() }.orEmpty()

    suspend fun fetchProducts(): List<Product> =
        firestore?.collection("products")?.get()?.await()?.documents?.mapNotNull { it.toProduct() }.orEmpty()

    suspend fun pushBusinessProfile(profile: BusinessProfile) {
        firestore?.collection("business_profiles")?.document(profile.id)?.set(profile.toFirestoreMap())?.await()
    }

    suspend fun pushProduct(product: Product) {
        firestore?.collection("products")?.document(product.id)?.set(product.toFirestoreMap())?.await()
    }

    suspend fun pushInquiry(inquiry: Inquiry) {
        firestore?.collection("inquiries")?.document(inquiry.id)?.set(inquiry.toFirestoreMap())?.await()
    }

    suspend fun updateInquiryStatus(inquiryId: String, status: InquiryStatus) {
        firestore?.collection("inquiries")?.document(inquiryId)?.update("status", status.name)?.await()
    }

    suspend fun setFavorite(favorite: Favorite) {
        firestore?.collection("favorites")
            ?.document("${favorite.userId}_${favorite.businessId}")
            ?.set(
                mapOf(
                    "userId" to favorite.userId,
                    "businessId" to favorite.businessId,
                    "createdAtEpochMillis" to favorite.createdAtEpochMillis,
                )
            )
            ?.await()
    }

    suspend fun removeFavorite(userId: String, businessId: String) {
        firestore?.collection("favorites")?.document("${userId}_$businessId")?.delete()?.await()
    }

    suspend fun submitReport(report: Report) {
        firestore?.collection("reports")?.document(report.id)?.set(report.toFirestoreMap())?.await()
    }

    suspend fun moderateBusiness(action: ModerationAction) {
        firestore?.collection("moderation_actions")?.document(action.id)?.set(action.toFirestoreMap())?.await()
        firestore?.collection("business_profiles")?.document(action.targetId)?.update(
            mapOf(
                "listingStatus" to action.listingStatus.name,
                "verificationStatus" to action.verificationStatus.name,
            )
        )?.await()
    }

    suspend fun fetchReports(): List<Report> =
        firestore?.collection("reports")?.get()?.await()?.documents?.mapNotNull { it.toReport() }.orEmpty()

    suspend fun fetchModerationActions(): List<ModerationAction> =
        firestore?.collection("moderation_actions")?.get()?.await()?.documents?.mapNotNull { it.toModerationAction() }.orEmpty()
}
