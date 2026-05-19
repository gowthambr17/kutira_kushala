package com.kutirakushala.app.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.kutirakushala.app.core.model.BusinessHours
import com.kutirakushala.app.core.model.BusinessLocation
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.CapacitySnapshot
import com.kutirakushala.app.core.model.Inquiry
import com.kutirakushala.app.core.model.InquiryStatus
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.core.model.ListingStatus
import com.kutirakushala.app.core.model.ModerationAction
import com.kutirakushala.app.core.model.Product
import com.kutirakushala.app.core.model.ProductCategory
import com.kutirakushala.app.core.model.Report
import com.kutirakushala.app.core.model.ReportTargetType
import com.kutirakushala.app.core.model.UnitType
import com.kutirakushala.app.core.model.VerificationStatus

fun BusinessProfile.toFirestoreMap(): Map<String, Any> = mapOf(
    "id" to id,
    "ownerId" to ownerId,
    "businessName" to businessName,
    "ownerName" to ownerName,
    "teamPhotoUrl" to teamPhotoUrl,
    "galleryImageUrls" to galleryImageUrls,
    "categories" to categories.map { it.name },
    "story" to story,
    "languages" to languages.map { it.name },
    "yearsActive" to yearsActive,
    "location" to mapOf(
        "state" to location.state,
        "district" to location.district,
        "city" to location.city,
        "pincode" to location.pincode,
        "addressLine" to location.addressLine,
        "landmark" to location.landmark,
    ),
    "hours" to mapOf(
        "workingDays" to hours.workingDays,
        "openingTime" to hours.openingTime,
        "closingTime" to hours.closingTime,
    ),
    "verificationStatus" to verificationStatus.name,
    "listingStatus" to listingStatus.name,
    "trustBadges" to trustBadges,
    "capacity" to mapOf(
        "dailyCapacity" to capacity.dailyCapacity,
        "weeklyAvailable" to capacity.weeklyAvailable,
        "openForOrders" to capacity.openForOrders,
        "leadTimeDays" to capacity.leadTimeDays,
        "lastUpdatedEpochMillis" to capacity.lastUpdatedEpochMillis,
    ),
    "minimumOrderNote" to minimumOrderNote,
    "phone" to phone,
    "whatsapp" to whatsapp,
    "email" to email,
    "isWomanLed" to isWomanLed,
    "profileCompleteness" to profileCompleteness,
    "updatedAtEpochMillis" to updatedAtEpochMillis,
)

fun Product.toFirestoreMap(): Map<String, Any> = mapOf(
    "id" to id,
    "businessId" to businessId,
    "ownerId" to ownerId,
    "name" to name,
    "category" to category.name,
    "description" to description,
    "imageUrls" to imageUrls,
    "wholesalePrice" to wholesalePrice,
    "minimumOrderQuantity" to minimumOrderQuantity,
    "unitType" to unitType.name,
    "leadTimeDays" to leadTimeDays,
    "isActive" to isActive,
    "updatedAtEpochMillis" to updatedAtEpochMillis,
)

fun Inquiry.toFirestoreMap(): Map<String, Any> = mapOf(
    "id" to id,
    "businessId" to businessId,
    "buyerId" to buyerId,
    "buyerName" to buyerName,
    "buyerPhone" to buyerPhone,
    "quantity" to quantity,
    "deadline" to deadline,
    "message" to message,
    "status" to status.name,
    "createdAtEpochMillis" to createdAtEpochMillis,
    "updatedAtEpochMillis" to updatedAtEpochMillis,
)

fun Report.toFirestoreMap(): Map<String, Any> = mapOf(
    "id" to id,
    "reporterId" to reporterId,
    "targetId" to targetId,
    "targetType" to targetType.name,
    "reason" to reason,
    "description" to description,
    "createdAtEpochMillis" to createdAtEpochMillis,
)

fun ModerationAction.toFirestoreMap(): Map<String, Any> = mapOf(
    "id" to id,
    "targetId" to targetId,
    "adminId" to adminId,
    "listingStatus" to listingStatus.name,
    "verificationStatus" to verificationStatus.name,
    "note" to note,
    "createdAtEpochMillis" to createdAtEpochMillis,
)

fun DocumentSnapshot.toBusinessProfile(): BusinessProfile? = runCatching {
    val locationMap = get("location") as? Map<*, *> ?: emptyMap<String, Any>()
    val hoursMap = get("hours") as? Map<*, *> ?: emptyMap<String, Any>()
    val capacityMap = get("capacity") as? Map<*, *> ?: emptyMap<String, Any>()
    BusinessProfile(
        id = getString("id").orEmpty(),
        ownerId = getString("ownerId").orEmpty(),
        businessName = getString("businessName").orEmpty(),
        ownerName = getString("ownerName").orEmpty(),
        teamPhotoUrl = getString("teamPhotoUrl").orEmpty(),
        galleryImageUrls = get("galleryImageUrls") as? List<String> ?: emptyList(),
        categories = (get("categories") as? List<String>).orEmpty().map(ProductCategory::valueOf),
        story = getString("story").orEmpty(),
        languages = (get("languages") as? List<String>).orEmpty().map(LanguageOption::valueOf),
        yearsActive = getLong("yearsActive")?.toInt() ?: 0,
        location = BusinessLocation(
            state = locationMap["state"]?.toString().orEmpty(),
            district = locationMap["district"]?.toString().orEmpty(),
            city = locationMap["city"]?.toString().orEmpty(),
            pincode = locationMap["pincode"]?.toString().orEmpty(),
            addressLine = locationMap["addressLine"]?.toString().orEmpty(),
            landmark = locationMap["landmark"]?.toString().orEmpty(),
        ),
        hours = BusinessHours(
            workingDays = hoursMap["workingDays"]?.toString().orEmpty(),
            openingTime = hoursMap["openingTime"]?.toString().orEmpty(),
            closingTime = hoursMap["closingTime"]?.toString().orEmpty(),
        ),
        verificationStatus = VerificationStatus.valueOf(getString("verificationStatus").orEmpty().ifBlank { VerificationStatus.UNVERIFIED.name }),
        listingStatus = ListingStatus.valueOf(getString("listingStatus").orEmpty().ifBlank { ListingStatus.ACTIVE.name }),
        trustBadges = get("trustBadges") as? List<String> ?: emptyList(),
        capacity = CapacitySnapshot(
            dailyCapacity = (capacityMap["dailyCapacity"] as? Long)?.toInt() ?: 0,
            weeklyAvailable = (capacityMap["weeklyAvailable"] as? Long)?.toInt() ?: 0,
            openForOrders = capacityMap["openForOrders"] as? Boolean ?: true,
            leadTimeDays = (capacityMap["leadTimeDays"] as? Long)?.toInt() ?: 7,
            lastUpdatedEpochMillis = capacityMap["lastUpdatedEpochMillis"] as? Long ?: System.currentTimeMillis(),
        ),
        minimumOrderNote = getString("minimumOrderNote").orEmpty(),
        phone = getString("phone").orEmpty(),
        whatsapp = getString("whatsapp").orEmpty(),
        email = getString("email").orEmpty(),
        isWomanLed = getBoolean("isWomanLed") ?: false,
        profileCompleteness = getLong("profileCompleteness")?.toInt() ?: 0,
        updatedAtEpochMillis = getLong("updatedAtEpochMillis") ?: System.currentTimeMillis(),
    )
}.getOrNull()

fun DocumentSnapshot.toProduct(): Product? = runCatching {
    Product(
        id = getString("id").orEmpty(),
        businessId = getString("businessId").orEmpty(),
        ownerId = getString("ownerId").orEmpty(),
        name = getString("name").orEmpty(),
        category = ProductCategory.valueOf(getString("category").orEmpty().ifBlank { ProductCategory.CRAFT.name }),
        description = getString("description").orEmpty(),
        imageUrls = get("imageUrls") as? List<String> ?: emptyList(),
        wholesalePrice = getDouble("wholesalePrice") ?: 0.0,
        minimumOrderQuantity = getLong("minimumOrderQuantity")?.toInt() ?: 0,
        unitType = UnitType.valueOf(getString("unitType").orEmpty().ifBlank { UnitType.PIECE.name }),
        leadTimeDays = getLong("leadTimeDays")?.toInt() ?: 0,
        isActive = getBoolean("isActive") ?: true,
        updatedAtEpochMillis = getLong("updatedAtEpochMillis") ?: System.currentTimeMillis(),
    )
}.getOrNull()

fun DocumentSnapshot.toReport(): Report? = runCatching {
    Report(
        id = getString("id").orEmpty(),
        reporterId = getString("reporterId").orEmpty(),
        targetId = getString("targetId").orEmpty(),
        targetType = ReportTargetType.valueOf(getString("targetType").orEmpty().ifBlank { ReportTargetType.BUSINESS.name }),
        reason = getString("reason").orEmpty(),
        description = getString("description").orEmpty(),
        createdAtEpochMillis = getLong("createdAtEpochMillis") ?: System.currentTimeMillis(),
    )
}.getOrNull()

fun DocumentSnapshot.toModerationAction(): ModerationAction? = runCatching {
    ModerationAction(
        id = getString("id").orEmpty(),
        targetId = getString("targetId").orEmpty(),
        adminId = getString("adminId").orEmpty(),
        listingStatus = ListingStatus.valueOf(getString("listingStatus").orEmpty().ifBlank { ListingStatus.ACTIVE.name }),
        verificationStatus = VerificationStatus.valueOf(getString("verificationStatus").orEmpty().ifBlank { VerificationStatus.UNDER_REVIEW.name }),
        note = getString("note").orEmpty(),
        createdAtEpochMillis = getLong("createdAtEpochMillis") ?: System.currentTimeMillis(),
    )
}.getOrNull()
