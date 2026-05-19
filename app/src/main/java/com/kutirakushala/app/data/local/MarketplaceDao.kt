package com.kutirakushala.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kutirakushala.app.data.local.entity.BusinessProfileEntity
import com.kutirakushala.app.data.local.entity.FavoriteEntity
import com.kutirakushala.app.data.local.entity.InquiryEntity
import com.kutirakushala.app.data.local.entity.ModerationActionEntity
import com.kutirakushala.app.data.local.entity.PendingSyncEntity
import com.kutirakushala.app.data.local.entity.ProductEntity
import com.kutirakushala.app.data.local.entity.ReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM business_profiles ORDER BY updatedAtEpochMillis DESC")
    fun observeBusinesses(): Flow<List<BusinessProfileEntity>>

    @Query("SELECT * FROM business_profiles WHERE id = :businessId LIMIT 1")
    fun observeBusiness(businessId: String): Flow<BusinessProfileEntity?>

    @Query("SELECT * FROM business_profiles WHERE ownerId = :ownerId LIMIT 1")
    fun observeSellerProfile(ownerId: String): Flow<BusinessProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusinesses(items: List<BusinessProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusiness(item: BusinessProfileEntity)

    @Query("SELECT COUNT(*) FROM business_profiles")
    suspend fun getBusinessCount(): Int

    @Query("SELECT * FROM products WHERE businessId = :businessId ORDER BY updatedAtEpochMillis DESC")
    fun observeProducts(businessId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE ownerId = :ownerId ORDER BY updatedAtEpochMillis DESC")
    fun observeSellerProducts(ownerId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProduct(productId: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(items: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(item: ProductEntity)

    @Query("SELECT * FROM inquiries WHERE businessId = :businessId ORDER BY createdAtEpochMillis DESC")
    fun observeInquiries(businessId: String): Flow<List<InquiryEntity>>

    @Query("SELECT * FROM inquiries WHERE id = :inquiryId LIMIT 1")
    suspend fun getInquiry(inquiryId: String): InquiryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInquiry(item: InquiryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInquiries(items: List<InquiryEntity>)

    @Query("SELECT * FROM favorites WHERE userId = :userId")
    fun observeFavorites(userId: String): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND businessId = :businessId")
    suspend fun deleteFavorite(userId: String, businessId: String): Int

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND businessId = :businessId)")
    suspend fun isFavorite(userId: String, businessId: String): Boolean

    @Query("SELECT * FROM reports ORDER BY createdAtEpochMillis DESC")
    fun observeReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReport(item: ReportEntity)

    @Query("SELECT * FROM moderation_actions ORDER BY createdAtEpochMillis DESC")
    fun observeModerationActions(): Flow<List<ModerationActionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModerationAction(item: ModerationActionEntity)

    @Query("SELECT * FROM pending_sync ORDER BY createdAtEpochMillis ASC")
    suspend fun getPendingSyncItems(): List<PendingSyncEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueSync(item: PendingSyncEntity)

    @Query("DELETE FROM pending_sync WHERE id = :id")
    suspend fun deleteSync(id: Long): Int
}
