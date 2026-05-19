package com.kutirakushala.app.core.navigation

sealed class AppRoute(val route: String) {
    data object Splash : AppRoute("splash")
    data object Auth : AppRoute("auth")
    data object RoleSetup : AppRoute("role_setup")
    data object SellerHome : AppRoute("seller_home")
    data object BuyerHome : AppRoute("buyer_home")
    data object AdminHome : AppRoute("admin_home")
    data object BusinessProfile : AppRoute("business_profile")
    data object Catalog : AppRoute("catalog")
    data object ProductEditor : AppRoute("product_editor/{productId}") {
        fun create(productId: String = "new"): String = "product_editor/$productId"
    }
    data object Capacity : AppRoute("capacity")
    data object Search : AppRoute("search")
    data object BusinessDetail : AppRoute("business_detail/{businessId}") {
        fun create(businessId: String): String = "business_detail/$businessId"
    }
    data object Inquiry : AppRoute("inquiry/{businessId}") {
        fun create(businessId: String): String = "inquiry/$businessId"
    }
    data object Favorites : AppRoute("favorites")
    data object Settings : AppRoute("settings")
    data object Moderation : AppRoute("moderation")
}
