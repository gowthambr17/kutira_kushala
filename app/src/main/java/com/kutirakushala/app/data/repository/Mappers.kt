package com.kutirakushala.app.data.repository

import com.kutirakushala.app.core.model.BusinessHours
import com.kutirakushala.app.core.model.BusinessLocation
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.CapacitySnapshot
import com.kutirakushala.app.core.model.Favorite
import com.kutirakushala.app.core.model.Inquiry
import com.kutirakushala.app.core.model.InquiryStatus
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.core.model.ListingStatus
import com.kutirakushala.app.core.model.ModerationAction
import com.kutirakushala.app.core.model.PendingSyncOperation
import com.kutirakushala.app.core.model.Product
import com.kutirakushala.app.core.model.ProductCategory
import com.kutirakushala.app.core.model.Report
import com.kutirakushala.app.core.model.ReportTargetType
import com.kutirakushala.app.core.model.UnitType
import com.kutirakushala.app.core.model.VerificationStatus
import com.kutirakushala.app.core.util.csvToList
import com.kutirakushala.app.core.util.toCsv
import com.kutirakushala.app.data.local.entity.BusinessProfileEntity
import com.kutirakushala.app.data.local.entity.FavoriteEntity
import com.kutirakushala.app.data.local.entity.InquiryEntity
import com.kutirakushala.app.data.local.entity.ModerationActionEntity
import com.kutirakushala.app.data.local.entity.PendingSyncEntity
import com.kutirakushala.app.data.local.entity.ProductEntity
import com.kutirakushala.app.data.local.entity.ReportEntity

fun BusinessProfileEntity.toDomain(): BusinessProfile = BusinessProfile(
    id = id,
    ownerId = ownerId,
    businessName = businessName,
    ownerName = ownerName,
    teamPhotoUrl = teamPhotoUrl,
    galleryImageUrls = galleryImageUrls.csvToList(),
    categories = categories.csvToList().map(ProductCategory::valueOf),
    story = story,
    languages = languages.csvToList().map(LanguageOption::valueOf),
    yearsActive = yearsActive,
    location = BusinessLocation(state, district, city, pincode, addressLine, landmark),
    hours = BusinessHours(workingDays, openingTime, closingTime),
    verificationStatus = VerificationStatus.valueOf(verificationStatus),
    listingStatus = ListingStatus.valueOf(listingStatus),
    trustBadges = trustBadges.csvToList(),
    capacity = CapacitySnapshot(dailyCapacity, weeklyAvailable, openForOrders, leadTimeDays, updatedAtEpochMillis),
    minimumOrderNote = minimumOrderNote,
    phone = phone,
    whatsapp = whatsapp,
    email = email,
    isWomanLed = isWomanLed,
    profileCompleteness = profileCompleteness,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

fun BusinessProfile.toEntity(): BusinessProfileEntity = BusinessProfileEntity(
    id = id,
    ownerId = ownerId,
    businessName = businessName,
    ownerName = ownerName,
    teamPhotoUrl = teamPhotoUrl,
    galleryImageUrls = galleryImageUrls.toCsv(),
    categories = categories.map { it.name }.toCsv(),
    story = story,
    languages = languages.map { it.name }.toCsv(),
    yearsActive = yearsActive,
    state = location.state,
    district = location.district,
    city = location.city,
    pincode = location.pincode,
    addressLine = location.addressLine,
    landmark = location.landmark,
    workingDays = hours.workingDays,
    openingTime = hours.openingTime,
    closingTime = hours.closingTime,
    verificationStatus = verificationStatus.name,
    listingStatus = listingStatus.name,
    trustBadges = trustBadges.toCsv(),
    dailyCapacity = capacity.dailyCapacity,
    weeklyAvailable = capacity.weeklyAvailable,
    openForOrders = capacity.openForOrders,
    leadTimeDays = capacity.leadTimeDays,
    minimumOrderNote = minimumOrderNote,
    phone = phone,
    whatsapp = whatsapp,
    email = email,
    isWomanLed = isWomanLed,
    profileCompleteness = profileCompleteness,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    businessId = businessId,
    ownerId = ownerId,
    name = name,
    category = ProductCategory.valueOf(category),
    description = description,
    imageUrls = imageUrls.csvToList(),
    wholesalePrice = wholesalePrice,
    minimumOrderQuantity = minimumOrderQuantity,
    unitType = UnitType.valueOf(unitType),
    leadTimeDays = leadTimeDays,
    isActive = isActive,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    businessId = businessId,
    ownerId = ownerId,
    name = name,
    category = category.name,
    description = description,
    imageUrls = imageUrls.toCsv(),
    wholesalePrice = wholesalePrice,
    minimumOrderQuantity = minimumOrderQuantity,
    unitType = unitType.name,
    leadTimeDays = leadTimeDays,
    isActive = isActive,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

fun InquiryEntity.toDomain(): Inquiry = Inquiry(
    id = id,
    businessId = businessId,
    buyerId = buyerId,
    buyerName = buyerName,
    buyerPhone = buyerPhone,
    quantity = quantity,
    deadline = deadline,
    message = message,
    status = InquiryStatus.valueOf(status),
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

fun Inquiry.toEntity(): InquiryEntity = InquiryEntity(
    id = id,
    businessId = businessId,
    buyerId = buyerId,
    buyerName = buyerName,
    buyerPhone = buyerPhone,
    quantity = quantity,
    deadline = deadline,
    message = message,
    status = status.name,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

fun FavoriteEntity.toDomain(): Favorite = Favorite(userId, businessId, createdAtEpochMillis)

fun Favorite.toEntity(): FavoriteEntity = FavoriteEntity(userId, businessId, createdAtEpochMillis)

fun ReportEntity.toDomain(): Report = Report(
    id = id,
    reporterId = reporterId,
    targetId = targetId,
    targetType = ReportTargetType.valueOf(targetType),
    reason = reason,
    description = description,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun Report.toEntity(): ReportEntity = ReportEntity(
    id = id,
    reporterId = reporterId,
    targetId = targetId,
    targetType = targetType.name,
    reason = reason,
    description = description,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun ModerationActionEntity.toDomain(): ModerationAction = ModerationAction(
    id = id,
    targetId = targetId,
    adminId = adminId,
    listingStatus = ListingStatus.valueOf(listingStatus),
    verificationStatus = VerificationStatus.valueOf(verificationStatus),
    note = note,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun ModerationAction.toEntity(): ModerationActionEntity = ModerationActionEntity(
    id = id,
    targetId = targetId,
    adminId = adminId,
    listingStatus = listingStatus.name,
    verificationStatus = verificationStatus.name,
    note = note,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun PendingSyncOperation.toEntity(primaryId: String, secondaryId: String = ""): PendingSyncEntity = PendingSyncEntity(
    operationType = name,
    primaryId = primaryId,
    secondaryId = secondaryId,
    createdAtEpochMillis = System.currentTimeMillis(),
)
