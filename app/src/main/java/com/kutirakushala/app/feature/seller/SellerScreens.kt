package com.kutirakushala.app.feature.seller

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.kutirakushala.app.R
import com.kutirakushala.app.core.model.BusinessLocation
import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.InquiryStatus
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.core.model.Product
import com.kutirakushala.app.core.model.ProductCategory
import com.kutirakushala.app.core.model.UnitType
import com.kutirakushala.app.core.ui.components.AppCard
import com.kutirakushala.app.core.ui.components.ChipRows
import com.kutirakushala.app.core.ui.components.FilterChipItem
import com.kutirakushala.app.core.ui.components.KkTextField
import com.kutirakushala.app.core.ui.components.LabelValue
import com.kutirakushala.app.core.ui.components.SectionHeader
import com.kutirakushala.app.core.ui.components.StatusChip
import com.kutirakushala.app.core.util.AppFormatters
import com.kutirakushala.app.feature.app.AppScreenScaffold

@Composable
fun SellerHomeScreen(
    onBusinessProfile: () -> Unit,
    onCatalog: () -> Unit,
    onCapacity: () -> Unit,
    onSettings: () -> Unit,
    viewModel: SellerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppScreenScaffold(title = stringResource(R.string.home_seller_title)) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppCard {
                    Text(
                        state.profile?.businessName ?: "Finish onboarding to publish your micro-factory.",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LabelValue("Profile", "${state.profile?.profileCompleteness ?: 0}%")
                        LabelValue("Products", state.products.size.toString())
                        LabelValue("Open inquiries", state.inquiries.size.toString())
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onBusinessProfile, shape = RoundedCornerShape(18.dp)) {
                            Icon(Icons.Outlined.Edit, contentDescription = null)
                            Text(" Profile")
                        }
                        OutlinedButton(onClick = onCatalog, shape = RoundedCornerShape(18.dp)) {
                            Icon(Icons.Outlined.Inventory2, contentDescription = null)
                            Text(" Catalog")
                        }
                        OutlinedButton(onClick = onCapacity, shape = RoundedCornerShape(18.dp)) {
                            Icon(Icons.Outlined.Speed, contentDescription = null)
                            Text(" Capacity")
                        }
                    }
                }
            }
            item {
                SectionHeader("Buyer inquiries", "Respond quickly to unlock trust badges and repeat demand.")
            }
            items(state.inquiries) { inquiry ->
                AppCard {
                    Text(inquiry.buyerName, style = MaterialTheme.typography.titleLarge)
                    Text(inquiry.message)
                    LabelValue("Quantity", AppFormatters.formatCapacity(inquiry.quantity))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InquiryStatus.entries.forEach { status ->
                            FilterChipItem(
                                text = status.name,
                                selected = status == inquiry.status,
                                onClick = { viewModel.updateInquiryStatus(inquiry.id, status) },
                            )
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Text(stringResource(R.string.settings_title))
                }
            }
        }
    }
}

@Composable
fun BusinessProfileScreen(
    onSaved: () -> Unit,
    viewModel: SellerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = state.profile ?: viewModel.createDraftProfile("", "", "")
    var businessName by remember(profile.id) { mutableStateOf(profile.businessName) }
    var ownerName by remember(profile.id) { mutableStateOf(profile.ownerName) }
    var story by remember(profile.id) { mutableStateOf(profile.story) }
    var city by remember(profile.id) { mutableStateOf(profile.location.city) }
    var district by remember(profile.id) { mutableStateOf(profile.location.district) }
    var stateName by remember(profile.id) { mutableStateOf(profile.location.state) }
    var pincode by remember(profile.id) { mutableStateOf(profile.location.pincode) }
    var addressLine by remember(profile.id) { mutableStateOf(profile.location.addressLine) }
    var phone by remember(profile.id) { mutableStateOf(profile.phone) }
    var email by remember(profile.id) { mutableStateOf(profile.email) }
    var weeklyCapacity by remember(profile.id) { mutableIntStateOf(profile.capacity.weeklyAvailable) }
    var dailyCapacity by remember(profile.id) { mutableIntStateOf(profile.capacity.dailyCapacity) }
    var openForOrders by remember(profile.id) { mutableStateOf(profile.capacity.openForOrders) }
    var minimumOrderNote by remember(profile.id) { mutableStateOf(profile.minimumOrderNote) }
    val selectedCategories = remember(profile.id) { mutableStateListOf<ProductCategory>().apply { addAll(profile.categories) } }
    val selectedLanguages = remember(profile.id) { mutableStateListOf<LanguageOption>().apply { addAll(profile.languages) } }
    var teamPhotoUrl by remember(profile.id) { mutableStateOf(profile.teamPhotoUrl) }
    val galleryUrls = remember(profile.id) { mutableStateListOf<String>().apply { addAll(profile.galleryImageUrls) } }
    val teamPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { teamPhotoUrl = it.toString() }
    }
    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(4)) { uris ->
        galleryUrls.clear()
        galleryUrls.addAll(uris.map { it.toString() })
    }

    AppScreenScaffold(title = stringResource(R.string.profile_title)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader("Show buyers how your home unit delivers at scale", "Profiles with images, capacity, and specifics build trust faster.")
            AppCard {
                KkTextField(businessName, { businessName = it }, "Business name")
                KkTextField(ownerName, { ownerName = it }, "Owner or team lead")
                KkTextField(story, { story = it }, "Business story", singleLine = false)
                KkTextField(phone, { phone = it }, "Phone")
                KkTextField(email, { email = it }, "Email")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = {
                        teamPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Text("Pick team photo") }
                    Button(onClick = {
                        galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Text("Pick workshop photos") }
                }
                if (teamPhotoUrl.isNotBlank()) {
                    AsyncImage(
                        model = teamPhotoUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            AppCard {
                KkTextField(addressLine, { addressLine = it }, "Address")
                KkTextField(city, { city = it }, "City")
                KkTextField(district, { district = it }, "District")
                KkTextField(stateName, { stateName = it }, "State")
                KkTextField(pincode, { pincode = it }, "Pincode")
            }
            AppCard {
                Text("Categories", style = MaterialTheme.typography.titleLarge)
                ChipRows(
                    items = ProductCategory.entries,
                    label = { it.name },
                    selected = { it in selectedCategories },
                    onClick = { category ->
                        if (category in selectedCategories) selectedCategories.remove(category) else selectedCategories.add(category)
                    },
                )
                Text("Languages", style = MaterialTheme.typography.titleLarge)
                ChipRows(
                    items = LanguageOption.entries,
                    label = { it.name },
                    selected = { it in selectedLanguages },
                    onClick = { language ->
                        if (language in selectedLanguages) selectedLanguages.remove(language) else selectedLanguages.add(language)
                    },
                )
            }
            AppCard {
                KkTextField(dailyCapacity.toString(), { dailyCapacity = it.toIntOrNull() ?: 0 }, "Daily capacity")
                KkTextField(weeklyCapacity.toString(), { weeklyCapacity = it.toIntOrNull() ?: 0 }, "Weekly available capacity")
                KkTextField(minimumOrderNote, { minimumOrderNote = it }, "Minimum order note", singleLine = false)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Open for bulk orders")
                    Switch(checked = openForOrders, onCheckedChange = { openForOrders = it })
                }
            }
            Button(
                onClick = {
                    viewModel.saveProfile(
                        profile.copy(
                            businessName = businessName,
                            ownerName = ownerName,
                            teamPhotoUrl = teamPhotoUrl,
                            galleryImageUrls = galleryUrls.toList(),
                            categories = selectedCategories.toList(),
                            story = story,
                            languages = selectedLanguages.toList(),
                            location = BusinessLocation(
                                state = stateName,
                                district = district,
                                city = city,
                                pincode = pincode,
                                addressLine = addressLine,
                            ),
                            phone = phone,
                            whatsapp = phone,
                            email = email,
                            minimumOrderNote = minimumOrderNote,
                            capacity = profile.capacity.copy(
                                dailyCapacity = dailyCapacity,
                                weeklyAvailable = weeklyCapacity,
                                openForOrders = openForOrders,
                            ),
                        ),
                        onSaved,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@Composable
fun CatalogScreen(
    onAddProduct: () -> Unit,
    onEditProduct: (String) -> Unit,
    viewModel: SellerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppScreenScaffold(
        title = stringResource(R.string.catalog_title),
        actions = {
            Button(onClick = onAddProduct, shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors()) {
                Icon(Icons.Outlined.Add, contentDescription = null)
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(state.products) { product ->
                AppCard(onClick = { onEditProduct(product.id) }) {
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
fun ProductEditorScreen(
    productId: String,
    onSaved: () -> Unit,
    viewModel: SellerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val source = state.products.firstOrNull { it.id == productId } ?: viewModel.createDraftProduct()
    var name by remember(source.id) { mutableStateOf(source.name) }
    var description by remember(source.id) { mutableStateOf(source.description) }
    var price by remember(source.id) { mutableDoubleStateOf(source.wholesalePrice) }
    var moq by remember(source.id) { mutableIntStateOf(source.minimumOrderQuantity) }
    var leadDays by remember(source.id) { mutableIntStateOf(source.leadTimeDays) }
    var category by remember(source.id) { mutableStateOf(source.category) }
    var unitType by remember(source.id) { mutableStateOf(source.unitType) }
    val imageUrls = remember(source.id) { mutableStateListOf<String>().apply { addAll(source.imageUrls) } }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(4)) { uris ->
        imageUrls.clear()
        imageUrls.addAll(uris.map { it.toString() })
    }
    AppScreenScaffold(title = "Product editor") { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppCard {
                KkTextField(name, { name = it }, "Product name")
                KkTextField(description, { description = it }, "Product description", singleLine = false)
                KkTextField(price.toInt().toString(), { price = it.toDoubleOrNull() ?: 0.0 }, "Wholesale price")
                KkTextField(moq.toString(), { moq = it.toIntOrNull() ?: 0 }, "Minimum order quantity")
                KkTextField(leadDays.toString(), { leadDays = it.toIntOrNull() ?: 0 }, "Lead time in days")
                Text("Category")
                ChipRows(
                    items = ProductCategory.entries,
                    label = { it.name },
                    selected = { it == category },
                    onClick = { category = it },
                )
                Text("Unit")
                ChipRows(
                    items = UnitType.entries,
                    label = { it.name },
                    selected = { it == unitType },
                    onClick = { unitType = it },
                )
                Button(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Pick product images") }
                if (imageUrls.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        imageUrls.take(3).forEach { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                modifier = Modifier.size(72.dp),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                }
            }
            Button(
                onClick = {
                    viewModel.saveProduct(
                        source.copy(
                            name = name,
                            description = description,
                            wholesalePrice = price,
                            minimumOrderQuantity = moq,
                            leadTimeDays = leadDays,
                            category = category,
                            unitType = unitType,
                            imageUrls = imageUrls.toList(),
                            businessId = state.profile?.id.orEmpty(),
                            ownerId = state.ownerId,
                        ),
                        onSaved,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@Composable
fun CapacityScreen(
    onSaved: () -> Unit,
    viewModel: SellerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val current = state.profile?.capacity
    var daily by remember(current) { mutableIntStateOf(current?.dailyCapacity ?: 0) }
    var weekly by remember(current) { mutableIntStateOf(current?.weeklyAvailable ?: 0) }
    var leadDays by remember(current) { mutableIntStateOf(current?.leadTimeDays ?: 5) }
    var open by remember(current) { mutableStateOf(current?.openForOrders ?: true) }
    AppScreenScaffold(title = stringResource(R.string.capacity_title)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppCard {
                KkTextField(daily.toString(), { daily = it.toIntOrNull() ?: 0 }, "Daily capacity")
                KkTextField(weekly.toString(), { weekly = it.toIntOrNull() ?: 0 }, "Ready this week")
                KkTextField(leadDays.toString(), { leadDays = it.toIntOrNull() ?: 0 }, "Lead time")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(100, 250, 500).forEach { preset ->
                        FilterChipItem(text = "+$preset", selected = false, onClick = { weekly += preset })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Open for orders")
                    Switch(checked = open, onCheckedChange = { open = it })
                }
            }
            Button(
                onClick = { viewModel.updateCapacity(daily, weekly, open, leadDays, onSaved) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(stringResource(R.string.action_update_capacity))
            }
        }
    }
}
