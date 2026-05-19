package com.kutirakushala.app.feature.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kutirakushala.app.R
import com.kutirakushala.app.core.navigation.AppRoute
import com.kutirakushala.app.feature.admin.AdminHomeScreen
import com.kutirakushala.app.feature.admin.ModerationScreen
import com.kutirakushala.app.feature.auth.AuthScreen
import com.kutirakushala.app.feature.auth.RoleSetupScreen
import com.kutirakushala.app.feature.buyer.BusinessDetailScreen
import com.kutirakushala.app.feature.buyer.BuyerHomeScreen
import com.kutirakushala.app.feature.buyer.FavoritesScreen
import com.kutirakushala.app.feature.buyer.InquiryScreen
import com.kutirakushala.app.feature.buyer.SearchScreen
import com.kutirakushala.app.feature.seller.BusinessProfileScreen
import com.kutirakushala.app.feature.seller.CapacityScreen
import com.kutirakushala.app.feature.seller.CatalogScreen
import com.kutirakushala.app.feature.seller.ProductEditorScreen
import com.kutirakushala.app.feature.seller.SellerHomeScreen
import com.kutirakushala.app.feature.settings.SettingsScreen

@Composable
fun KutiraApp(appViewModel: AppViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val startRoute by appViewModel.startRoute.collectAsStateWithLifecycle()
    val session by appViewModel.session.collectAsStateWithLifecycle()

    LaunchedEffect(startRoute) {
        if (startRoute != AppRoute.Splash.route) {
            navController.navigate(startRoute) {
                popUpTo(AppRoute.Splash.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(session.preferredLanguage) {
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(session.preferredLanguage.code)
        )
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash.route,
    ) {
        composable(AppRoute.Splash.route) { SplashRoute() }
        composable(AppRoute.Auth.route) {
            AuthScreen(
                onAuthenticated = {
                    navController.navigate(AppRoute.Splash.route) {
                        popUpTo(AppRoute.Auth.route) { inclusive = true }
                    }
                }
            )
        }
        composable(AppRoute.RoleSetup.route) {
            RoleSetupScreen(
                onDone = { navController.navigate(AppRoute.Splash.route) }
            )
        }
        composable(AppRoute.SellerHome.route) {
            SellerHomeScreen(
                onBusinessProfile = { navController.navigate(AppRoute.BusinessProfile.route) },
                onCatalog = { navController.navigate(AppRoute.Catalog.route) },
                onCapacity = { navController.navigate(AppRoute.Capacity.route) },
                onSettings = { navController.navigate(AppRoute.Settings.route) },
            )
        }
        composable(AppRoute.BuyerHome.route) {
            BuyerHomeScreen(
                onSearch = { navController.navigate(AppRoute.Search.route) },
                onBusinessSelected = { navController.navigate(AppRoute.BusinessDetail.create(it)) },
                onFavorites = { navController.navigate(AppRoute.Favorites.route) },
                onSettings = { navController.navigate(AppRoute.Settings.route) },
            )
        }
        composable(AppRoute.AdminHome.route) {
            AdminHomeScreen(
                onModeration = { navController.navigate(AppRoute.Moderation.route) },
                onSettings = { navController.navigate(AppRoute.Settings.route) },
            )
        }
        composable(AppRoute.BusinessProfile.route) {
            BusinessProfileScreen(
                onSaved = { navController.navigate(AppRoute.SellerHome.route) },
            )
        }
        composable(AppRoute.Catalog.route) {
            CatalogScreen(
                onAddProduct = { navController.navigate(AppRoute.ProductEditor.create()) },
                onEditProduct = { navController.navigate(AppRoute.ProductEditor.create(it)) },
            )
        }
        composable(
            route = AppRoute.ProductEditor.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
        ) { backStackEntry ->
            ProductEditorScreen(
                productId = backStackEntry.arguments?.getString("productId").orEmpty(),
                onSaved = { navController.popBackStack() },
            )
        }
        composable(AppRoute.Capacity.route) {
            CapacityScreen(onSaved = { navController.popBackStack() })
        }
        composable(AppRoute.Search.route) {
            SearchScreen(
                onBusinessSelected = { navController.navigate(AppRoute.BusinessDetail.create(it)) },
            )
        }
        composable(
            route = AppRoute.BusinessDetail.route,
            arguments = listOf(navArgument("businessId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val businessId = backStackEntry.arguments?.getString("businessId").orEmpty()
            BusinessDetailScreen(
                businessId = businessId,
                onBack = { navController.popBackStack() },
                onInquiry = { navController.navigate(AppRoute.Inquiry.create(businessId)) },
            )
        }
        composable(
            route = AppRoute.Inquiry.route,
            arguments = listOf(navArgument("businessId") { type = NavType.StringType }),
        ) { backStackEntry ->
            InquiryScreen(
                businessId = backStackEntry.arguments?.getString("businessId").orEmpty(),
                onSubmitted = { navController.popBackStack() },
            )
        }
        composable(AppRoute.Favorites.route) {
            FavoritesScreen(onBusinessSelected = { navController.navigate(AppRoute.BusinessDetail.create(it)) })
        }
        composable(AppRoute.Settings.route) {
            SettingsScreen(onSignedOut = {
                navController.navigate(AppRoute.Auth.route) {
                    popUpTo(0)
                }
            })
        }
        composable(AppRoute.Moderation.route) {
            ModerationScreen(onBusinessSelected = { navController.navigate(AppRoute.BusinessDetail.create(it)) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreenScaffold(
    title: String,
    paddingValues: PaddingValues = PaddingValues(20.dp),
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title) },
                actions = actions,
            )
        },
    ) { innerPadding ->
        content(
            PaddingValues(
                start = paddingValues.calculateStartPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + innerPadding.calculateStartPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                top = paddingValues.calculateTopPadding() + innerPadding.calculateTopPadding(),
                end = paddingValues.calculateEndPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + innerPadding.calculateEndPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                bottom = paddingValues.calculateBottomPadding() + innerPadding.calculateBottomPadding(),
            )
        )
    }
}

@Composable
private fun SplashRoute() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.app_tagline),
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}
