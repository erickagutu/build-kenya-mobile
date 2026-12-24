package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BrandId
import com.example.data.CatalogData
import com.example.data.CategoryId
import com.example.data.Product
import com.example.data.ShopFilters
import com.example.data.SortOption
import com.example.data.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.NoInternetView
import com.example.ui.components.ProductCard
import com.example.ui.components.SamplePriceBanner
import com.example.ui.theme.BuildKenyaColors
import com.example.ui.util.formatKsh

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    catalogState: UiState<CatalogData>,
    filteredProducts: List<Product>,
    filters: ShopFilters,
    autoFocusSearch: Boolean,
    onConsumeAutoFocus: () -> Unit,
    onRetry: (offlineBypass: Boolean) -> Unit,
    onSearchChange: (String) -> Unit,
    onCategoryChipClick: (CategoryId?) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onApplyFilters: (Set<CategoryId>, Set<BrandId>, Double?, Boolean) -> Unit,
    onToggleBrandChip: (BrandId) -> Unit,
    onResetFilters: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    when (catalogState) {
        is UiState.Loading -> LoadingStateView(modifier = modifier)
        is UiState.Error -> ErrorStateView(
            message = catalogState.message,
            onRetry = { onRetry(false) },
            modifier = modifier
        )
        is UiState.NoInternet -> NoInternetView(
            onRetry = { onRetry(false) },
            onViewSampleOffline = { onRetry(true) },
            modifier = modifier
        )
        is UiState.Success -> {
            var showFilterSheet by remember { mutableStateOf(false) }
            var showSortMenu by remember { mutableStateOf(false) }
            val searchFocusRequester = remember { FocusRequester() }

            LaunchedEffect(autoFocusSearch) {
                if (autoFocusSearch) {
                    searchFocusRequester.requestFocus()
                    onConsumeAutoFocus()
                }
            }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(BuildKenyaColors.LightGrey)
            ) {
                // Search + Sort & Filter controls header
                Surface(
                    color = BuildKenyaColors.White,
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        OutlinedTextField(
                            value = filters.query,
                            onValueChange = onSearchChange,
                            placeholder = {
                                Text(
                                    "Search cement, steel, paint, mabati...",
                                    color = BuildKenyaColors.TextSubtle,
                                    fontSize = 14.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = BuildKenyaColors.Green
                                )
                            },
                            trailingIcon = {
                                if (filters.query.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Clear search",
                                            tint = BuildKenyaColors.TextMuted
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BuildKenyaColors.Green,
                                unfocusedBorderColor = BuildKenyaColors.Border,
                                focusedContainerColor = BuildKenyaColors.LightGrey,
                                unfocusedContainerColor = BuildKenyaColors.LightGrey
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(searchFocusRequester)
                                .testTag("shop_search_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Sort & Filter Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showFilterSheet = true },
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(
                                    1.dp,
                                    if (filters.activeFilterCount > 0) BuildKenyaColors.Green else BuildKenyaColors.Border
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("shop_filter_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (filters.activeFilterCount > 0) {
                                            Badge(
                                                containerColor = BuildKenyaColors.Red,
                                                contentColor = BuildKenyaColors.White
                                            ) {
                                                Text(filters.activeFilterCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FilterList,
                                        contentDescription = null,
                                        tint = BuildKenyaColors.Green,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Filters",
                                    color = BuildKenyaColors.Black,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { showSortMenu = true },
                                    shape = MaterialTheme.shapes.small,
                                    border = BorderStroke(1.dp, BuildKenyaColors.Border),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("shop_sort_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Sort,
                                        contentDescription = null,
                                        tint = BuildKenyaColors.Green,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = filters.sortOption.label.substringBefore(":"),
                                        color = BuildKenyaColors.Black,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                                DropdownMenu(
                                    expanded = showSortMenu,
                                    onDismissRequest = { showSortMenu = false },
                                    containerColor = BuildKenyaColors.White
                                ) {
                                    SortOption.entries.forEach { option ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = option.label,
                                                    fontWeight = if (option == filters.sortOption) FontWeight.ExtraBold else FontWeight.Normal,
                                                    color = if (option == filters.sortOption) BuildKenyaColors.Green else BuildKenyaColors.Black
                                                )
                                            },
                                            onClick = {
                                                onSortChange(option)
                                                showSortMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Horizontal category quick chips
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                val isAllSelected = filters.selectedCategories.isEmpty()
                                FilterChip(
                                    selected = isAllSelected,
                                    onClick = { onCategoryChipClick(null) },
                                    label = { Text("All", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BuildKenyaColors.Green,
                                        selectedLabelColor = BuildKenyaColors.White,
                                        containerColor = BuildKenyaColors.LightGrey,
                                        labelColor = BuildKenyaColors.Black
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                            items(catalogState.data.categories, key = { it.id }) { category ->
                                val selected = category.id in filters.selectedCategories
                                FilterChip(
                                    selected = selected,
                                    onClick = { onCategoryChipClick(category.id) },
                                    label = { Text(category.id.shortName, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BuildKenyaColors.Green,
                                        selectedLabelColor = BuildKenyaColors.White,
                                        containerColor = BuildKenyaColors.LightGrey,
                                        labelColor = BuildKenyaColors.Black
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("shop_chip_${category.id.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // Active Brand / Price / Stock removable indicators
                if (filters.selectedBrands.isNotEmpty() || filters.maxPriceKsh != null || filters.inStockOnly) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BuildKenyaColors.White)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filters.selectedBrands.toList()) { brand ->
                            FilterChip(
                                selected = true,
                                onClick = { onToggleBrandChip(brand) },
                                label = { Text(brand.displayName) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove brand filter",
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BuildKenyaColors.GreenSoft,
                                    selectedLabelColor = BuildKenyaColors.GreenDark
                                )
                            )
                        }
                        if (filters.maxPriceKsh != null) {
                            item {
                                Surface(
                                    color = BuildKenyaColors.RedSoft,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Under ${formatKsh(filters.maxPriceKsh)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BuildKenyaColors.Red,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        if (filters.inStockOnly) {
                            item {
                                Surface(
                                    color = BuildKenyaColors.InStockBg,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "In Stock Only",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BuildKenyaColors.GreenDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Product Grid or Empty State
                if (filteredProducts.isEmpty()) {
                    EmptyStateView(
                        title = "No Materials Match",
                        subtitle = "Try clearing a filter or searching for cement, steel, timber, mabati, or paint.",
                        actionLabel = "Clear All Filters",
                        onActionClick = onResetFilters,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = 12.dp,
                            top = 12.dp,
                            bottom = 92.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("shop_product_grid")
                    ) {
                        item(span = { GridItemSpan(2) }) {
                            Column {
                                SamplePriceBanner()
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${filteredProducts.size} ${if (filteredProducts.size == 1) "item" else "items"} found",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BuildKenyaColors.TextMuted
                                    )
                                    if (filters.activeFilterCount > 0 || filters.query.isNotBlank()) {
                                        Text(
                                            text = "Reset",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BuildKenyaColors.Red,
                                            modifier = Modifier
                                                .clickable(onClick = onResetFilters)
                                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        items(filteredProducts, key = { it.id }) { product ->
                            ProductCard(
                                product = product,
                                onClick = { onProductClick(product) },
                                onAddToCart = { onAddToCart(product) }
                            )
                        }
                    }
                }
            }

            if (showFilterSheet) {
                ShopFilterSheet(
                    currentFilters = filters,
                    onDismiss = { showFilterSheet = false },
                    onReset = {
                        onResetFilters()
                        showFilterSheet = false
                    },
                    onApply = { cats, brands, maxPrice, stockOnly ->
                        onApplyFilters(cats, brands, maxPrice, stockOnly)
                        showFilterSheet = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ShopFilterSheet(
    currentFilters: ShopFilters,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onApply: (Set<CategoryId>, Set<BrandId>, Double?, Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCats by remember { mutableStateOf(currentFilters.selectedCategories) }
    var selectedBrands by remember { mutableStateOf(currentFilters.selectedBrands) }
    var maxPriceSlider by remember { mutableStateOf((currentFilters.maxPriceKsh ?: 15000.0).toFloat()) }
    var usePriceLimit by remember { mutableStateOf(currentFilters.maxPriceKsh != null) }
    var inStockOnly by remember { mutableStateOf(currentFilters.inStockOnly) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BuildKenyaColors.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter Materials",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BuildKenyaColors.Black
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close filters")
                }
            }
            HorizontalDivider(color = BuildKenyaColors.Border)
            Spacer(modifier = Modifier.height(14.dp))

            // Availability Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Available Stock Only", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Hide out-of-stock items",
                        style = MaterialTheme.typography.bodySmall,
                        color = BuildKenyaColors.TextMuted
                    )
                }
                Switch(
                    checked = inStockOnly,
                    onCheckedChange = { inStockOnly = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BuildKenyaColors.White,
                        checkedTrackColor = BuildKenyaColors.Green
                    )
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Categories
            Text("Categories", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryId.entries.forEach { cat ->
                    val selected = cat in selectedCats
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedCats = if (selected) selectedCats - cat else selectedCats + cat
                        },
                        label = { Text(cat.displayName, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BuildKenyaColors.Green,
                            selectedLabelColor = BuildKenyaColors.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Brands
            Text("Brands", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BrandId.entries.forEach { brand ->
                    val selected = brand in selectedBrands
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedBrands = if (selected) selectedBrands - brand else selectedBrands + brand
                        },
                        label = { Text(brand.displayName, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BuildKenyaColors.Green,
                            selectedLabelColor = BuildKenyaColors.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Max Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Maximum Unit Price", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (usePriceLimit) formatKsh(maxPriceSlider.toDouble()) else "Any price",
                    style = MaterialTheme.typography.titleSmall,
                    color = BuildKenyaColors.Red
                )
            }
            Slider(
                value = maxPriceSlider,
                onValueChange = {
                    maxPriceSlider = it
                    usePriceLimit = true
                },
                valueRange = 100f..15000f,
                steps = 29,
                colors = SliderDefaults.colors(
                    thumbColor = BuildKenyaColors.Green,
                    activeTrackColor = BuildKenyaColors.Green,
                    inactiveTrackColor = BuildKenyaColors.GreenSoft
                )
            )
            if (usePriceLimit) {
                Text(
                    text = "Tap to clear price cap",
                    style = MaterialTheme.typography.labelSmall,
                    color = BuildKenyaColors.Green,
                    modifier = Modifier
                        .clickable { usePriceLimit = false }
                        .padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Reset", color = BuildKenyaColors.Black)
                }
                Button(
                    onClick = {
                        onApply(
                            selectedCats,
                            selectedBrands,
                            if (usePriceLimit) maxPriceSlider.toDouble() else null,
                            inStockOnly
                        )
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = BuildKenyaColors.Green),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("apply_filters_button")
                ) {
                    Text("Apply Filters", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
