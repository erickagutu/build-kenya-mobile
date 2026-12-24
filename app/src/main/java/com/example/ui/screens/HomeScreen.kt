package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Foundation
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppConstants
import com.example.data.Brand
import com.example.data.BrandId
import com.example.data.CatalogData
import com.example.data.Category
import com.example.data.CategoryId
import com.example.data.Product
import com.example.data.PromoSlide
import com.example.data.UiState
import com.example.ui.components.BuildKenyaLogo
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.NoInternetView
import com.example.ui.components.ProductCard
import com.example.ui.components.SamplePriceBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.categoryIcon
import com.example.ui.theme.BuildKenyaColors
import com.example.ui.theme.TitanOneFontFamily
import com.example.ui.util.openDialer
import com.example.ui.util.openEmail
import com.example.ui.util.openWhatsApp
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    catalogState: UiState<CatalogData>,
    onRetry: (offlineBypass: Boolean) -> Unit,
    onCategoryClick: (CategoryId) -> Unit,
    onViewAllCategories: () -> Unit,
    onBrandClick: (BrandId) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onShopAllClick: () -> Unit,
    onSearchClick: () -> Unit,
    onQuoteClick: () -> Unit,
    onContactClick: () -> Unit,
    onCartClick: () -> Unit,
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
            HomeContent(
                data = catalogState.data,
                onCategoryClick = onCategoryClick,
                onViewAllCategories = onViewAllCategories,
                onBrandClick = onBrandClick,
                onProductClick = onProductClick,
                onAddToCart = onAddToCart,
                onShopAllClick = onShopAllClick,
                onSearchClick = onSearchClick,
                onQuoteClick = onQuoteClick,
                onContactClick = onContactClick,
                onCartClick = onCartClick,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun HomeContent(
    data: CatalogData,
    onCategoryClick: (CategoryId) -> Unit,
    onViewAllCategories: () -> Unit,
    onBrandClick: (BrandId) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onShopAllClick: () -> Unit,
    onSearchClick: () -> Unit,
    onQuoteClick: () -> Unit,
    onContactClick: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val featuredProducts = data.products.filter { it.isFeatured }
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        // 1. Clean white greeting, delivery strip & inline search bar (inspired by attached screenshot)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.White)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onContactClick)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = BuildKenyaColors.Green,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Deliver to",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = BuildKenyaColors.TextSubtle
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Nairobi & Countrywide",
                                style = MaterialTheme.typography.titleSmall,
                                color = BuildKenyaColors.Black
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = BuildKenyaColors.TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = greeting,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BuildKenyaColors.TextSubtle,
                    letterSpacing = 0.3.sp
                )
                Text(
                    text = "What are you building today?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BuildKenyaColors.Black
                )

                Spacer(modifier = Modifier.height(12.dp))
                // Inline rounded search trigger bar
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BuildKenyaColors.White,
                    border = BorderStroke(1.dp, BuildKenyaColors.Border),
                    shadowElevation = 0.5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable(onClick = onSearchClick)
                        .testTag("home_search_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search materials",
                            tint = BuildKenyaColors.Green,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Search cement, steel, paint...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = BuildKenyaColors.TextSubtle
                        )
                    }
                }
            }
        }

        // 2. Simple, clean, mobile-friendly promo slider on a light grey background band
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.LightGrey)
                    .padding(vertical = 14.dp)
            ) {
                SimplePromoSlider(
                    slides = data.promoSlides,
                    onSlideCta = { slide ->
                        when {
                            slide.opensQuote -> onQuoteClick()
                            slide.targetCategory != null -> onCategoryClick(slide.targetCategory)
                            else -> onShopAllClick()
                        }
                    }
                )
            }
        }

        // 3. Shop by Category — Prominent 2x4 icon grid showing all 8 categories clearly
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.White)
                    .padding(horizontal = 16.dp, vertical = 18.dp)
                    .testTag("home_categories_icon_row")
            ) {
                SectionHeader(
                    title = "Shop by Category",
                    actionLabel = "View All",
                    onActionClick = onViewAllCategories
                )
                Spacer(modifier = Modifier.height(12.dp))
                val categoryRows = data.categories.chunked(4)
                categoryRows.forEachIndexed { rowIdx, rowItems ->
                    if (rowIdx > 0) Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { category ->
                            CategoryIconTile(
                                category = category,
                                onClick = { onCategoryClick(category.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(4 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        // 4. Featured Products
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.White)
                    .padding(vertical = 16.dp)
            ) {
                SectionHeader(
                    title = "Featured Products",
                    actionLabel = "View All",
                    onActionClick = onShopAllClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                SamplePriceBanner(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredProducts, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onProductClick(product) },
                            onAddToCart = { onAddToCart(product) },
                            modifier = Modifier.width(184.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        // 5. Compact Bulk Quote Banner
        item {
            BulkQuoteCalloutCard(
                onQuoteClick = onQuoteClick,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        // 6. Our Brands Strip (all 8 exact requested brands)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.White)
                    .padding(vertical = 16.dp)
            ) {
                SectionHeader(
                    title = "Our Brands",
                    actionLabel = "Browse",
                    onActionClick = onShopAllClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Trusted manufacturers — tap any brand to filter products.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BuildKenyaColors.TextMuted,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(data.brands, key = { it.id }) { brand ->
                        BrandTile(
                            brand = brand,
                            onClick = { onBrandClick(brand.id) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        // 7. Why Choose Us
        item { WhyChooseUsSection() }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        // 8. Delivery Info & M-Pesa Till
        item {
            DeliveryInfoSection(
                onViewCart = onCartClick,
                onQuoteClick = onQuoteClick
            )
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        // 9. Footer with unaltered attached logo & contacts
        item {
            HomeFooterSection(
                onCallClick = { openDialer(context) },
                onWhatsAppClick = { openWhatsApp(context) },
                onEmailClick = { openEmail(context) },
                onShopClick = onShopAllClick,
                onQuoteClick = onQuoteClick,
                onContactClick = onContactClick
            )
        }
    }
}

/**
 * Simple, bright, mobile-screen-friendly promo carousel inspired by the attached screenshot.
 * Uses light brand-tinted rounded cards, crisp left-aligned copy, compact CTA button,
 * right icon emblem, and clean indicator dots below the card.
 */
@Composable
private fun SimplePromoSlider(
    slides: List<PromoSlide>,
    onSlideCta: (PromoSlide) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(pagerState.currentPage, slides.size) {
        if (slides.size > 1) {
            delay(5000)
            val next = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(next)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("promo_slider"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val slide = slides[page]
            val (bgColor, borderColor, badgeColor, ctaColor, iconVec) = when (page % 3) {
                0 -> PromoStyle(
                    bg = BuildKenyaColors.YellowSoft,
                    border = BuildKenyaColors.Yellow.copy(alpha = 0.65f),
                    accentText = BuildKenyaColors.Red,
                    ctaBg = BuildKenyaColors.Green,
                    icon = Icons.Filled.Foundation
                )
                1 -> PromoStyle(
                    bg = BuildKenyaColors.GreenSoft,
                    border = BuildKenyaColors.Green.copy(alpha = 0.28f),
                    accentText = BuildKenyaColors.GreenDark,
                    ctaBg = BuildKenyaColors.Green,
                    icon = Icons.Filled.Layers
                )
                else -> PromoStyle(
                    bg = BuildKenyaColors.RedSoft,
                    border = BuildKenyaColors.Red.copy(alpha = 0.25f),
                    accentText = BuildKenyaColors.Red,
                    ctaBg = BuildKenyaColors.Red,
                    icon = Icons.Filled.RequestQuote
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = slide.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = slide.title,
                            fontFamily = TitanOneFontFamily,
                            fontSize = 19.sp,
                            lineHeight = 22.sp,
                            color = BuildKenyaColors.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = slide.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = BuildKenyaColors.TextMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onSlideCta(slide) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ctaColor,
                                contentColor = BuildKenyaColors.White
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("promo_cta_${slide.id}")
                        ) {
                            Text(
                                text = slide.ctaText,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Clean minimal graphic badge on the right (keeps mobile slider airy & clutter-free)
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BuildKenyaColors.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = iconVec,
                            contentDescription = null,
                            tint = ctaColor,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Clean dot indicator row beneath the slider
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) BuildKenyaColors.Green else BuildKenyaColors.Border
                        )
                )
            }
        }
    }
}

private data class PromoStyle(
    val bg: Color,
    val border: Color,
    val accentText: Color,
    val ctaBg: Color,
    val icon: ImageVector
)

/**
 * Prominent icon-based category tile for the 2x4 Home grid.
 */
@Composable
private fun CategoryIconTile(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("featured_cat_${category.id.name.lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        color = BuildKenyaColors.White,
        border = BorderStroke(1.2.dp, BuildKenyaColors.Green.copy(alpha = 0.25f)),
        shadowElevation = 1.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(BuildKenyaColors.GreenSoft, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(category.id),
                    contentDescription = category.name,
                    tint = BuildKenyaColors.Green,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = category.id.shortName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = BuildKenyaColors.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BulkQuoteCalloutCard(
    onQuoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BuildKenyaColors.Green
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Surface(
                color = BuildKenyaColors.Yellow,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "CONTRACTORS & BULK",
                    style = MaterialTheme.typography.labelSmall,
                    color = BuildKenyaColors.Black,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Need a Full Site Quote?",
                style = MaterialTheme.typography.headlineSmall,
                color = BuildKenyaColors.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Upload your BOQ or list items for tiered wholesale pricing.",
                style = MaterialTheme.typography.bodySmall,
                color = BuildKenyaColors.GreenSoft
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onQuoteClick,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BuildKenyaColors.White,
                    contentColor = BuildKenyaColors.Green
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Request Bulk Quote", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun BrandTile(
    brand: Brand,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(124.dp)
            .height(90.dp)
            .clickable(onClick = onClick)
            .testTag("brand_tile_${brand.id.name.lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        color = BuildKenyaColors.White,
        border = BorderStroke(1.dp, BuildKenyaColors.Border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .background(BuildKenyaColors.GreenSoft, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = brand.initials,
                    fontFamily = TitanOneFontFamily,
                    fontSize = 14.sp,
                    color = BuildKenyaColors.Green
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = brand.name,
                style = MaterialTheme.typography.labelMedium,
                color = BuildKenyaColors.Black,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WhyChooseUsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BuildKenyaColors.White)
            .padding(16.dp)
    ) {
        SectionHeader(title = "Why Choose Build Kenya")
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FeatureReasonCard(
                icon = Icons.Filled.Verified,
                title = "Genuine Brands",
                body = "KEBS-certified stock from trusted local mills.",
                modifier = Modifier.weight(1f)
            )
            FeatureReasonCard(
                icon = Icons.Filled.Percent,
                title = "Bulk Discounts",
                body = "Automatic tiered savings on volume orders.",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FeatureReasonCard(
                icon = Icons.Filled.LocalShipping,
                title = "Site Delivery",
                body = "Fast flatbed & tipper dispatch across Kenya.",
                modifier = Modifier.weight(1f)
            )
            FeatureReasonCard(
                icon = Icons.Filled.SupportAgent,
                title = "Expert Support",
                body = "Call or WhatsApp our sales desk anytime.",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FeatureReasonCard(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = BuildKenyaColors.LightGrey,
        border = BorderStroke(1.dp, BuildKenyaColors.Border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(BuildKenyaColors.GreenSoft, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BuildKenyaColors.Green,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = BuildKenyaColors.Black
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = BuildKenyaColors.TextMuted,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun DeliveryInfoSection(
    onViewCart: () -> Unit,
    onQuoteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BuildKenyaColors.White)
            .padding(16.dp)
    ) {
        SectionHeader(title = "Delivery Information")
        Spacer(modifier = Modifier.height(10.dp))
        DeliveryRow(
            title = "Nairobi & Environs",
            detail = "Same-day or next-day dispatch for Kiambu, Ruiru, Syokimau, Kitengela & Rongai."
        )
        Spacer(modifier = Modifier.height(8.dp))
        DeliveryRow(
            title = "Upcountry & Regional Sites",
            detail = "Scheduled 7T, 14T & 20T trucks to Nakuru, Kisumu, Mombasa, Eldoret, Nanyuki & more."
        )
        Spacer(modifier = Modifier.height(8.dp))
        DeliveryRow(
            title = "M-Pesa Buy Goods Checkout",
            detail = "Pay directly via Till Number ${AppConstants.MPESA_TILL} after confirming stock & transport."
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onViewCart,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, BuildKenyaColors.Green),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Payments,
                    contentDescription = null,
                    tint = BuildKenyaColors.Green,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("M-Pesa Till", color = BuildKenyaColors.Green, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onQuoteClick,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BuildKenyaColors.Green),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Schedule Load", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DeliveryRow(title: String, detail: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(10.dp)
                .background(BuildKenyaColors.Yellow, CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = BuildKenyaColors.Black
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = BuildKenyaColors.TextMuted
            )
        }
    }
}

@Composable
private fun HomeFooterSection(
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onEmailClick: () -> Unit,
    onShopClick: () -> Unit,
    onQuoteClick: () -> Unit,
    onContactClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF151916))
            .padding(20.dp)
    ) {
        Surface(
            color = BuildKenyaColors.White,
            shape = RoundedCornerShape(8.dp)
        ) {
            BuildKenyaLogo(
                height = 42.dp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Quality construction materials for homes, apartments, warehouses & civil works across Kenya.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD5DBD6)
        )
        Spacer(modifier = Modifier.height(14.dp))
        FooterContactRow(Icons.Filled.Call, AppConstants.PHONE_DISPLAY, onCallClick)
        FooterContactRow(Icons.Filled.Chat, "WhatsApp: ${AppConstants.PHONE_DISPLAY}", onWhatsAppClick)
        FooterContactRow(Icons.Filled.Email, AppConstants.EMAIL, onEmailClick)
        FooterContactRow(Icons.Filled.LocationOn, AppConstants.ADDRESS, onContactClick)

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFF2D352F))
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Shop",
                style = MaterialTheme.typography.labelLarge,
                color = BuildKenyaColors.Yellow,
                modifier = Modifier
                    .clickable(onClick = onShopClick)
                    .padding(vertical = 8.dp)
            )
            Text(
                text = "Bulk Quote",
                style = MaterialTheme.typography.labelLarge,
                color = BuildKenyaColors.Yellow,
                modifier = Modifier
                    .clickable(onClick = onQuoteClick)
                    .padding(vertical = 8.dp)
            )
            Text(
                text = "About / Contact",
                style = MaterialTheme.typography.labelLarge,
                color = BuildKenyaColors.Yellow,
                modifier = Modifier
                    .clickable(onClick = onContactClick)
                    .padding(vertical = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "M-Pesa Till: ${AppConstants.MPESA_TILL} • ${AppConstants.DOMAIN}\nNote: All displayed prices in this app are sample mock data.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF9EA8A0),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun FooterContactRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BuildKenyaColors.Yellow,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = BuildKenyaColors.White
        )
    }
}
