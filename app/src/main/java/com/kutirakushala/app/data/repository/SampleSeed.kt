package com.kutirakushala.app.data.repository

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
import com.kutirakushala.app.core.model.VerificationStatus

object SampleSeed {
    val businesses = listOf(
        BusinessProfile(
            id = "biz-channapatna-crafts",
            ownerId = "owner-lakshmi",
            businessName = "Lakshmi Cane Works",
            ownerName = "Lakshmi Devi",
            teamPhotoUrl = "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f",
            galleryImageUrls = listOf(
                "https://images.unsplash.com/photo-1518459031867-a89b944bffe4",
                "https://images.unsplash.com/photo-1509099836639-18ba1795216d",
            ),
            categories = listOf(ProductCategory.CRAFT, ProductCategory.HOUSEHOLD),
            story = "Women-led cane weaving unit producing baskets, hampers, trays, and custom festive gifting orders for retailers and export consolidators.",
            languages = listOf(LanguageOption.ENGLISH, LanguageOption.HINDI, LanguageOption.KANNADA),
            yearsActive = 11,
            location = BusinessLocation("Karnataka", "Ramanagara", "Channapatna", "562160", "Ward 4, Main Road", "Near bus stand"),
            hours = BusinessHours("Mon-Sat", "08:00", "18:30"),
            verificationStatus = VerificationStatus.VERIFIED,
            listingStatus = ListingStatus.ACTIVE,
            trustBadges = listOf("Verified", "Fast Responder", "Women Led"),
            capacity = CapacitySnapshot(150, 600, true, 5),
            minimumOrderNote = "MOQ varies by weave size; custom branding available.",
            phone = "9845012345",
            whatsapp = "9845012345",
            email = "lakshmi@kutira.example",
            isWomanLed = true,
            profileCompleteness = 94,
            updatedAtEpochMillis = System.currentTimeMillis(),
        ),
        BusinessProfile(
            id = "biz-belagavi-foods",
            ownerId = "owner-shanta",
            businessName = "Shanta Papad Collective",
            ownerName = "Shanta Patil",
            teamPhotoUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330",
            galleryImageUrls = listOf(
                "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4",
                "https://images.unsplash.com/photo-1551024601-bec78aea704b",
            ),
            categories = listOf(ProductCategory.FOOD, ProductCategory.WELLNESS),
            story = "A household network producing sun-dried papad and spice blends with weekly batch planning for bulk grocery chains and hostel suppliers.",
            languages = listOf(LanguageOption.ENGLISH, LanguageOption.HINDI, LanguageOption.KANNADA),
            yearsActive = 8,
            location = BusinessLocation("Karnataka", "Belagavi", "Belagavi", "590001", "Tilakwadi", "Near market road"),
            hours = BusinessHours("Mon-Sun", "06:30", "17:00"),
            verificationStatus = VerificationStatus.UNDER_REVIEW,
            listingStatus = ListingStatus.ACTIVE,
            trustBadges = listOf("High Capacity", "Seasonal Batching"),
            capacity = CapacitySnapshot(220, 950, true, 4),
            minimumOrderNote = "Food safety checklist shared after inquiry.",
            phone = "9980011122",
            whatsapp = "9980011122",
            email = "shanta@kutira.example",
            isWomanLed = true,
            profileCompleteness = 88,
            updatedAtEpochMillis = System.currentTimeMillis(),
        ),
    )

    val products = listOf(
        Product(
            id = "prod-basket-premium",
            businessId = "biz-channapatna-crafts",
            ownerId = "owner-lakshmi",
            name = "Premium cane storage basket",
            category = ProductCategory.CRAFT,
            description = "Handwoven cane basket with reinforced rim for boutique stores, home decor brands, and festive hamper fulfillment.",
            imageUrls = listOf("https://images.unsplash.com/photo-1523413651479-597eb2da0ad6"),
            wholesalePrice = 180.0,
            minimumOrderQuantity = 50,
            unitType = UnitType.PIECE,
            leadTimeDays = 5,
            isActive = true,
            updatedAtEpochMillis = System.currentTimeMillis(),
        ),
        Product(
            id = "prod-papad-classic",
            businessId = "biz-belagavi-foods",
            ownerId = "owner-shanta",
            name = "Classic urad papad",
            category = ProductCategory.FOOD,
            description = "Hand-rolled urad papad prepared in standardized batch sizes for kirana chains, caterers, and hostel kitchens.",
            imageUrls = listOf("https://images.unsplash.com/photo-1512621776951-a57141f2eefd"),
            wholesalePrice = 240.0,
            minimumOrderQuantity = 25,
            unitType = UnitType.KG,
            leadTimeDays = 4,
            isActive = true,
            updatedAtEpochMillis = System.currentTimeMillis(),
        ),
    )

    val inquiries = listOf(
        Inquiry(
            id = "inq-001",
            businessId = "biz-channapatna-crafts",
            buyerId = "buyer-demo",
            buyerName = "Nila Retail",
            buyerPhone = "9000001234",
            quantity = 200,
            deadline = "Within 2 weeks",
            message = "Need sample batch and packaging options for a retail hamper program.",
            status = InquiryStatus.NEW,
            createdAtEpochMillis = System.currentTimeMillis(),
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
    )
}
