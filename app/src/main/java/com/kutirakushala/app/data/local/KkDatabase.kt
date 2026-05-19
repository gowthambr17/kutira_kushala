package com.kutirakushala.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kutirakushala.app.data.local.entity.BusinessProfileEntity
import com.kutirakushala.app.data.local.entity.FavoriteEntity
import com.kutirakushala.app.data.local.entity.InquiryEntity
import com.kutirakushala.app.data.local.entity.ModerationActionEntity
import com.kutirakushala.app.data.local.entity.PendingSyncEntity
import com.kutirakushala.app.data.local.entity.ProductEntity
import com.kutirakushala.app.data.local.entity.ReportEntity

@Database(
    entities = [
        BusinessProfileEntity::class,
        ProductEntity::class,
        InquiryEntity::class,
        FavoriteEntity::class,
        ReportEntity::class,
        ModerationActionEntity::class,
        PendingSyncEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class KkDatabase : RoomDatabase() {
    abstract fun marketplaceDao(): MarketplaceDao
}
