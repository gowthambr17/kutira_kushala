package com.kutirakushala.app.feature.buyer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Message
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.kutirakushala.app.R
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.ProductCategory
import com.kutirakushala.app.core.ui.components.AppCard
import com.kutirakushala.app.core.ui.components.ChipRows
import com.kutirakushala.app.core.ui.components.FilterChipItem
import com.kutirakushala.app.core.ui.components.KkTextField
import com.kutirakushala.app.core.ui.components.LabelValue
import com.kutirakushala.app.core.ui.components.SectionHeader
import com.kutirakushala.app.core.ui.components.StatusChip
import com.kutirakushala.app.core.util.AppFormatters
import com.kutirakushala.app.core.util.openDialer
import com.kutirakushala.app.core.util.openWhatsApp
import com.kutirakushala.app.feature.app.AppScreenScaffold

@Composable
fun BuyerHomeScreen(
    onSearch: () -> Unit,
    onBusinessSelected: (String) -> Unit,
    onFavorites: () -> Unit,
    onSettings: () -> Unit,
    viewModel: BuyerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppScreenScaffold(
        title = stringResource(R.string.home_buyer_title),
        actions = {
            IconButton(onClick = onSearch) { Icon(Icons.Outlined.Search, contentDescription = null) }
            IconButton(onClick = onFavorites) { Icon(Icons.Outlined.FavoriteBorder, contentDescription = null) }
            IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, contentDescription = null) }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppCard {
                    Text("Bulk buyers can filter by category, capacity, location, and trust status.")
                    ChipRows(
                        items = ProductCategory.entries,
                        label = { it.name },
                        selected = { state.filter.category == it },
                        onClick = {
                            viewModel.updateFilter { filter -> filter.copy(category = if (filter.category == it) null else it) }
                        },
                    )
                }
            }
            items(state.businesses) { business ->
                BusinessCard(
                    business = business,
                    isFavorite = business.id in state.favorites,
                    onFavorite = { viewModel.toggleFavorite(business.id) },
                    onOpen = { onBusinessSelected(business.id) },
                )
            }
        }
    }
}

@Composable
fun SearchScreen(
    onBusinessSelected: (String) -> Unit,
    viewModel: BuyerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf(state.filter.query) }
    var city by remember { mutableStateOf(state.filter.city) }
    var minimumCapacity by remember { mutableIntStateOf(state.filter.minimumCapacity) }
    var verifiedOnly by remember { mutableStateOf(state.filter.verifiedOnly) }
    AppScreenScaffold(title = stringResource(R.string.search_filters)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppCard {
                KkTextField(query, { query = it }, "Search by business or product")
                KkTextField(city, { city = it }, "City")
                KkTextField(minimumCapacity.toString(), { minimumCapacity = it.toIntOrNull() ?: 0 }, "Minimum weekly capacity")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChipItem(text = "Verified only", selected = verifiedOnly) { verifiedOnly = !verifiedOnly }
                    FilterChipItem(text = "Available this week", selected = state.filter.availableThisWeekOnly) {
                        viewModel.updateFilter { it.copy(availableThisWeekOnly = !it.availableThisWeekOnly) }
                    }
                }
                Button(onClick = {
                    viewModel.updateFilter {
                        it.copy(
                            query = query,
                            city = city,
                            minimumCapacity = minimumCapacity,
                            verifiedOnly = verifiedOnly,
                        )
                    }
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Text(stringResource(R.string.action_search))
                }
            }
            state.businesses.forEach { business ->
                BusinessCard(
                    business = business,
                    isFavorite = business.id in state.favorites,
                    onFavorite = { viewModel.toggleFavorite(business.id) },
                    onOpen = { onBusinessSelected(business.id) },
                )
            }
        }
    }
}

@Composable
fun BusinessDetailScreen(
    businessId: String,
    onBack: () -> Unit,
    onInquiry: () -> Unit,
    viewModel: BuyerViewModel = hiltViewModel(),
) {
    val business by viewModel.businessFlow(businessId).collectAsStateWithLifecycle()
    val products by viewModel.productsFlow(businessId).collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = business ?: return
    AppScreenScaffold(title = profile.businessName) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppCard {
                    AsyncImage(
                        model = profile.teamPhotoUrl.ifBlank { profile.galleryImageUrls.firstOrNull() },
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Crop,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusChip(profile.verificationStatus.name, MaterialTheme.colorScheme.secondary)
                        StatusChip("${profile.capacity.weeklyAvailable} this week", MaterialTheme.colorScheme.primary)
                    }
                    Text(profile.story)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LabelValue("Location", "${profile.location.city}, ${profile.location.state}")
                        LabelValue("Lead time", "${profile.capacity.leadTimeDays} days")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onInquiry, shape = RoundedCornerShape(18.dp)) {
                            Icon(Icons.Outlined.Message, contentDescription = null)
                            Text(" Inquiry")
                        }
                        OutlinedButton(onClick = { context.openDialer(profile.phone) }, shape = RoundedCornerShape(18.dp)) {
                            Icon(Icons.Outlined.Call, contentDescription = null)
                            Text(" Call")
                        }
                        OutlinedButton(
                            onClick = {
                                context.openWhatsApp(profile.whatsapp, "Hello ${profile.businessName}, I want to discuss a bulk order.")
                            },
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text("WhatsApp")
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.reportBusiness(profile.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(stringResource(R.string.action_report))
                    }
                }
            }
            item { SectionHeader("Products", "Browse active wholesale products and bulk pricing.") }
            items(products) { product ->
                AppCard {
                    Text(product.name, style = MaterialTheme.typography.titleLarge)
                    Text(product.description)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LabelValue("Price", AppFormatters.formatCurrency(product.wholesalePrice))
                        LabelValue("MOQ", product.minimumOrderQuantity.toString())
                    }
                }
            }
        }
    }
}

@Composable
fun InquiryScreen(
    businessId: String,
    onSubmitted: () -> Unit,
    viewModel: BuyerViewModel = hiltViewModel(),
) {
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    var quantity by remember { mutableIntStateOf(100) }
    var deadline by remember { mutableStateOf("Within 2 weeks") }
    var message by remember { mutableStateOf("We are evaluating a bulk order and need pricing, lead time, and packaging details.") }
    AppScreenScaffold(title = stringResource(R.string.inquiry_title)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppCard {
                KkTextField(buyerName, { buyerName = it }, "Buyer name")
                KkTextField(buyerPhone, { buyerPhone = it }, "Buyer phone")
                KkTextField(quantity.toString(), { quantity = it.toIntOrNull() ?: 0 }, "Quantity")
                KkTextField(deadline, { deadline = it }, "Deadline")
                KkTextField(message, { message = it }, "Message", singleLine = false)
            }
            Button(
                onClick = { viewModel.submitInquiry(businessId, buyerName, buyerPhone, quantity, deadline, message, onSubmitted) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(stringResource(R.string.action_submit_inquiry))
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    onBusinessSelected: (String) -> Unit,
    viewModel: BuyerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val favorites = state.businesses.filter { it.id in state.favorites }
    AppScreenScaffold(title = stringResource(R.string.favorites_title)) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(favorites) { business ->
                BusinessCard(
                    business = business,
                    isFavorite = true,
                    onFavorite = { viewModel.toggleFavorite(business.id) },
                    onOpen = { onBusinessSelected(business.id) },
                )
            }
        }
    }
}

@Composable
private fun BusinessCard(
    business: BusinessProfile,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
    onOpen: () -> Unit,
) {
    AppCard(onClick = onOpen) {
        AsyncImage(
            model = business.teamPhotoUrl.ifBlank { business.galleryImageUrls.firstOrNull() },
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentScale = ContentScale.Crop,
        )
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                Text(business.businessName, style = MaterialTheme.typography.titleLarge)
                Text("${business.location.city}, ${business.location.state}")
                Text(business.minimumOrderNote, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onFavorite) {
                Icon(
                    if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            business.trustBadges.chunked(3).forEach { rowBadges ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowBadges.forEach { badge ->
                        StatusChip(badge, MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LabelValue("Capacity", "${business.capacity.weeklyAvailable}/week")
            LabelValue("Lead", "${business.capacity.leadTimeDays} days")
        }
    }
}
