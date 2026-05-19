package com.kutirakushala.app.core.model

import androidx.annotation.StringRes
import com.kutirakushala.app.R

enum class UserRole(@StringRes val labelRes: Int) {
    ENTREPRENEUR(R.string.role_entrepreneur),
    BUYER(R.string.role_buyer),
    ADMIN(R.string.role_admin),
}

enum class VerificationStatus(@StringRes val labelRes: Int) {
    UNVERIFIED(R.string.verification_unverified),
    UNDER_REVIEW(R.string.verification_under_review),
    VERIFIED(R.string.verification_verified),
}

enum class ListingStatus(@StringRes val labelRes: Int) {
    DRAFT(R.string.listing_draft),
    ACTIVE(R.string.listing_active),
    UNDER_REVIEW(R.string.listing_under_review),
    SUSPENDED(R.string.listing_suspended),
}

enum class InquiryStatus(@StringRes val labelRes: Int) {
    NEW(R.string.inquiry_new),
    RESPONDED(R.string.inquiry_responded),
    ACCEPTED(R.string.inquiry_accepted),
    DECLINED(R.string.inquiry_declined),
    CLOSED(R.string.inquiry_closed),
}

enum class ProductCategory(@StringRes val labelRes: Int) {
    CRAFT(R.string.category_craft),
    FOOD(R.string.category_food),
    TEXTILES(R.string.category_textiles),
    HOUSEHOLD(R.string.category_household),
    WELLNESS(R.string.category_wellness),
    AGRI(R.string.category_agri),
}

enum class UnitType(@StringRes val labelRes: Int) {
    PIECE(R.string.unit_piece),
    PACK(R.string.unit_pack),
    KG(R.string.unit_kg),
    LITRE(R.string.unit_litre),
    DOZEN(R.string.unit_dozen),
}

enum class LanguageOption(val code: String, @StringRes val labelRes: Int) {
    ENGLISH("en", R.string.language_english),
    HINDI("hi", R.string.language_hindi),
    KANNADA("kn", R.string.language_kannada),
}

enum class ReportTargetType {
    BUSINESS,
    PRODUCT,
}

enum class PendingSyncOperation {
    UPSERT_PROFILE,
    UPSERT_PRODUCT,
    UPSERT_INQUIRY,
    TOGGLE_FAVORITE,
    MODERATE_PROFILE,
    SUBMIT_REPORT,
}

data class UserAccount(
    val id: String,
    val displayName: String,
    val phone: String,
    val email: String,
    val role: UserRole,
    val onboardingCompleted: Boolean,
    val preferredLanguage: LanguageOption,
    val businessProfileId: String? = null,
)

data class BusinessLocation(
    val state: String = "",
    val district: String = "",
    val city: String = "",
    val pincode: String = "",
    val addressLine: String = "",
    val landmark: String = "",
)

data class BusinessHours(
    val workingDays: String = "",
    val openingTime: String = "",
    val closingTime: String = "",
)

data class CapacitySnapshot(
    val dailyCapacity: Int = 0,
    val weeklyAvailable: Int = 0,
    val openForOrders: Boolean = true,
    val leadTimeDays: Int = 7,
    val lastUpdatedEpochMillis: Long = System.currentTimeMillis(),
)

data class BusinessProfile(
    val id: String,
    val ownerId: String,
    val businessName: String,
    val ownerName: String,
    val teamPhotoUrl: String,
    val galleryImageUrls: List<String>,
    val categories: List<ProductCategory>,
    val story: String,
    val languages: List<LanguageOption>,
    val yearsActive: Int,
    val location: BusinessLocation,
    val hours: BusinessHours,
    val verificationStatus: VerificationStatus,
    val listingStatus: ListingStatus,
    val trustBadges: List<String>,
    val capacity: CapacitySnapshot,
    val minimumOrderNote: String,
    val phone: String,
    val whatsapp: String,
    val email: String,
    val isWomanLed: Boolean,
    val profileCompleteness: Int,
    val updatedAtEpochMillis: Long,
)

data class Product(
    val id: String,
    val businessId: String,
    val ownerId: String,
    val name: String,
    val category: ProductCategory,
    val description: String,
    val imageUrls: List<String>,
    val wholesalePrice: Double,
    val minimumOrderQuantity: Int,
    val unitType: UnitType,
    val leadTimeDays: Int,
    val isActive: Boolean,
    val updatedAtEpochMillis: Long,
)

data class Inquiry(
    val id: String,
    val businessId: String,
    val buyerId: String,
    val buyerName: String,
    val buyerPhone: String,
    val quantity: Int,
    val deadline: String,
    val message: String,
    val status: InquiryStatus,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

data class Favorite(
    val userId: String,
    val businessId: String,
    val createdAtEpochMillis: Long,
)

data class Report(
    val id: String,
    val reporterId: String,
    val targetId: String,
    val targetType: ReportTargetType,
    val reason: String,
    val description: String,
    val createdAtEpochMillis: Long,
)

data class ModerationAction(
    val id: String,
    val targetId: String,
    val adminId: String,
    val listingStatus: ListingStatus,
    val verificationStatus: VerificationStatus,
    val note: String,
    val createdAtEpochMillis: Long,
)

data class DirectoryFilter(
    val query: String = "",
    val category: ProductCategory? = null,
    val city: String = "",
    val district: String = "",
    val state: String = "",
    val verifiedOnly: Boolean = false,
    val availableThisWeekOnly: Boolean = false,
    val minimumCapacity: Int = 0,
    val minimumPrice: Double = 0.0,
    val maximumPrice: Double = 0.0,
)

data class LocalSession(
    val isLoggedIn: Boolean = false,
    val userId: String = "",
    val role: UserRole? = null,
    val onboardingCompleted: Boolean = false,
    val preferredLanguage: LanguageOption = LanguageOption.ENGLISH,
    val displayName: String = "",
    val phone: String = "",
    val email: String = "",
)
