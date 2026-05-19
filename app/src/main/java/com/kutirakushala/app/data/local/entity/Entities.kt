package com.kutirakushala.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_profiles")
data class BusinessProfileEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val businessName: String,
    val ownerName: String,
    val teamPhotoUrl: String,
    val galleryImageUrls: String,
    val categories: String,
    val story: String,
    val languages: String,
    val yearsActive: Int,
    val state: String,
    val district: String,
    val city: String,
    val pincode: String,
    val addressLine: String,
    val landmark: String,
    val workingDays: String,
    val openingTime: String,
    val closingTime: String,
    val verificationStatus: String,
    val listingStatus: String,
    val trustBadges: String,
    val dailyCapacity: Int,
    val weeklyAvailable: Int,
    val openForOrders: Boolean,
    val leadTimeDays: Int,
    val minimumOrderNote: String,
    val phone: String,
    val whatsapp: String,
    val email: String,
    val isWomanLed: Boolean,
    val profileCompleteness: Int,
    val updatedAtEpochMillis: Long,
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val ownerId: String,
    val name: String,
    val category: String,
    val description: String,
    val imageUrls: String,
    val wholesalePrice: Double,
    val minimumOrderQuantity: Int,
    val unitType: String,
    val leadTimeDays: Int,
    val isActive: Boolean,
    val updatedAtEpochMillis: Long,
)

@Entity(tableName = "inquiries")
data class InquiryEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val buyerId: String,
    val buyerName: String,
    val buyerPhone: String,
    val quantity: Int,
    val deadline: String,
    val message: String,
    val status: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

@Entity(tableName = "favorites", primaryKeys = ["userId", "businessId"])
data class FavoriteEntity(
    val userId: String,
    val businessId: String,
    val createdAtEpochMillis: Long,
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val reporterId: String,
    val targetId: String,
    val targetType: String,
    val reason: String,
    val description: String,
    val createdAtEpochMillis: Long,
)

@Entity(tableName = "moderation_actions")
data class ModerationActionEntity(
    @PrimaryKey val id: String,
    val targetId: String,
    val adminId: String,
    val listingStatus: String,
    val verificationStatus: String,
    val note: String,
    val createdAtEpochMillis: Long,
)

@Entity(tableName = "pending_sync")
data class PendingSyncEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val operationType: String,
    val primaryId: String,
    val secondaryId: String = "",
    val createdAtEpochMillis: Long,
)
