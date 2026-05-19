package com.kutirakushala.app.feature.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakushala.app.core.model.UserRole
import com.kutirakushala.app.core.navigation.AppRoute
import com.kutirakushala.app.domain.repository.MarketplaceRepository
import com.kutirakushala.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AppViewModel @Inject constructor(
    sessionRepository: SessionRepository,
    private val marketplaceRepository: MarketplaceRepository,
) : ViewModel() {
    val session = sessionRepository.session.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = com.kutirakushala.app.core.model.LocalSession(),
    )

    val startRoute = session.map { session ->
        when {
            !session.isLoggedIn -> AppRoute.Auth.route
            session.role == null -> AppRoute.RoleSetup.route
            session.role == UserRole.ENTREPRENEUR && !session.onboardingCompleted -> AppRoute.BusinessProfile.route
            session.role == UserRole.ENTREPRENEUR -> AppRoute.SellerHome.route
            session.role == UserRole.ADMIN -> AppRoute.AdminHome.route
            else -> AppRoute.BuyerHome.route
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppRoute.Splash.route,
    )

    init {
        viewModelScope.launch {
            marketplaceRepository.seedIfNeeded()
            marketplaceRepository.refreshMarketplace()
            marketplaceRepository.syncPendingOperations()
        }
    }
}
