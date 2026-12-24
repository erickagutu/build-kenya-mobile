package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Foundation
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppConstants
import com.example.data.Category
import com.example.data.CategoryId
import com.example.data.PriceTier
import com.example.data.Product
import com.example.data.StockStatus
import com.example.ui.theme.BuildKenyaColors
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.TitanOneFontFamily
import com.example.ui.util.formatKsh

/**
 * Loads bundled raster drawable asynchronously with Coil, while remaining @Preview safe.
 */
@Composable
fun AsyncDepotImage(
    @DrawableRes modelRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(modelRes)
    } else {
        null
    }
    AsyncImage(
        model = modelRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

/**
 * Displays the unaltered Build Kenya logo (buildkenya.co.ke) on a pure white surface.
 */
@Composable
fun BuildKenyaLogo(
    modifier: Modifier = Modifier,
    height: Dp = 38.dp
) {
    AsyncDepotImage(
        modelRes = R.drawable.img_build_kenya_logo,
        contentDescription = stringResource(R.string.cd_brand_logo),
        contentScale = ContentScale.Fit,
        modifier = modifier
            .height(height)
            .aspectRatio(354f / 95f)
            .background(BuildKenyaColors.White)
    )
}

/**
 * Main Top Bar with white background, green accent bottom strip, menu, logo, search, and cart badge.
 */
@Composable
fun BuildKenyaTopBar(
    cartCount: Int,
    onMenuClick: () -> Unit,
    onLogoClick: () -> Unit,
    onSearchClick: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = BuildKenyaColors.White,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            // Subtle hard-hat yellow top hairline accent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(BuildKenyaColors.Yellow)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("topbar_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = stringResource(R.string.cd_open_menu),
                        tint = BuildKenyaColors.Green
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onLogoClick)
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                        .testTag("topbar_logo"),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BuildKenyaLogo(height = 38.dp)
                }

                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.testTag("topbar_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = BuildKenyaColors.Black
                    )
                }

                IconButton(
                    onClick = onCartClick,
                    modifier = Modifier.testTag("topbar_cart_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(
                                    containerColor = BuildKenyaColors.Red,
                                    contentColor = BuildKenyaColors.White
                                ) {
                                    Text(
                                        text = if (cartCount > 99) "99+" else cartCount.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = stringResource(R.string.cd_cart),
                            tint = BuildKenyaColors.Green
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(BuildKenyaColors.Green)
            )
        }
    }
}

/**
 * Secondary Top Bar for detail/cart screens with back arrow and title.
 */
@Composable
fun BuildKenyaBackTopBar(
    title: String,
    cartCount: Int? = null,
    onBackClick: () -> Unit,
    onCartClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = BuildKenyaColors.White,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(BuildKenyaColors.Yellow)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("topbar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = BuildKenyaColors.Green
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = BuildKenyaColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                )
                if (onCartClick != null && cartCount != null) {
                    IconButton(
                        onClick = onCartClick,
                        modifier = Modifier.testTag("detail_topbar_cart_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(
                                        containerColor = BuildKenyaColors.Red,
                                        contentColor = BuildKenyaColors.White
                                    ) {
                                        Text(
                                            text = if (cartCount > 99) "99+" else cartCount.toString(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = stringResource(R.string.cd_cart),
                                tint = BuildKenyaColors.Green
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(BuildKenyaColors.Green)
            )
        }
    }
}

/**
 * Floating WhatsApp action button anchored cleanly above bottom navigation.
 */
@Composable
fun WhatsAppFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = BuildKenyaColors.WhatsAppGreen,
        contentColor = BuildKenyaColors.White,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
        modifier = modifier
            .size(56.dp)
            .testTag("whatsapp_fab")
    ) {
        Icon(
            imageVector = Icons.Filled.Chat,
            contentDescription = stringResource(R.string.cd_whatsapp),
            modifier = Modifier.size(26.dp)
        )
    }
}

fun categoryIcon(id: CategoryId): ImageVector = when (id) {
    CategoryId.BUILDING_STONES -> Icons.Filled.ViewInAr
    CategoryId.CEMENT_AGGREGATES -> Icons.Filled.Foundation
    CategoryId.STRUCTURAL_STEEL -> Icons.Filled.Layers
    CategoryId.TIMBER_BOARDS -> Icons.Filled.HomeRepairService
    CategoryId.HARDWARE_FIXINGS -> Icons.Filled.Hardware
    CategoryId.PAINTS_FINISHES -> Icons.Filled.FormatPaint
    CategoryId.ROOFING -> Icons.Filled.Roofing
    CategoryId.PLUMBING_ELECTRICAL -> Icons.Filled.ElectricalServices
}

/**
 * Side navigation drawer listing all 8 Build Kenya categories.
 */
@Composable
fun CategoryDrawerContent(
    categories: List<Category>,
    productCounts: Map<CategoryId, Int>,
    selectedCategory: CategoryId?,
    onAllProductsClick: () -> Unit,
    onCategoryClick: (CategoryId) -> Unit,
    onQuoteClick: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = BuildKenyaColors.White,
        drawerContentColor = BuildKenyaColors.Black,
        modifier = Modifier.width(304.dp)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.White)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                BuildKenyaLogo(height = 46.dp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(BuildKenyaColors.Green)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "SHOP BY CATEGORY",
                style = MaterialTheme.typography.labelSmall,
                color = BuildKenyaColors.TextMuted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
            NavigationDrawerItem(
                label = {
                    Text(
                        text = "All Materials",
                        fontWeight = FontWeight.Bold
                    )
                },
                selected = selectedCategory == null,
                onClick = onAllProductsClick,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Category,
                        contentDescription = null
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = BuildKenyaColors.GreenSoft,
                    selectedIconColor = BuildKenyaColors.Green,
                    selectedTextColor = BuildKenyaColors.GreenDark,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = BuildKenyaColors.TextMuted,
                    unselectedTextColor = BuildKenyaColors.Black
                ),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            categories.forEach { category ->
                val count = productCounts[category.id] ?: 0
                NavigationDrawerItem(
                    label = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category.name,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = BuildKenyaColors.TextMuted
                            )
                        }
                    },
                    selected = selectedCategory == category.id,
                    onClick = { onCategoryClick(category.id) },
                    icon = {
                        Icon(
                            imageVector = categoryIcon(category.id),
                            contentDescription = null
                        )
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = BuildKenyaColors.GreenSoft,
                        selectedIconColor = BuildKenyaColors.Green,
                        selectedTextColor = BuildKenyaColors.GreenDark,
                        unselectedContainerColor = Color.Transparent,
                        unselectedIconColor = BuildKenyaColors.TextMuted,
                        unselectedTextColor = BuildKenyaColors.Black
                    ),
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .testTag("drawer_cat_${category.id.name.lowercase()}")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BuildKenyaColors.Border, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(10.dp))

            // Quick M-Pesa Till card inside drawer
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.medium,
                color = BuildKenyaColors.YellowSoft,
                border = BorderStroke(1.dp, BuildKenyaColors.Yellow)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Payments,
                        contentDescription = null,
                        tint = BuildKenyaColors.Green
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "M-Pesa Buy Goods Till",
                            style = MaterialTheme.typography.labelSmall,
                            color = BuildKenyaColors.TextMuted
                        )
                        Text(
                            text = AppConstants.MPESA_TILL,
                            style = MaterialTheme.typography.titleMedium,
                            color = BuildKenyaColors.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onQuoteClick,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BuildKenyaColors.Green,
                        contentColor = BuildKenyaColors.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bulk Quote", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onWhatsAppClick,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BuildKenyaColors.WhatsAppGreen,
                        contentColor = BuildKenyaColors.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Sample-price disclosure notice strip shown across catalog, detail, and cart screens.
 */
@Composable
fun SamplePriceBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = BuildKenyaColors.YellowSoft,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, BuildKenyaColors.Yellow)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = BuildKenyaColors.Black,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.sample_price_notice),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = BuildKenyaColors.Black
            )
        }
    }
}

/**
 * Accessible high-contrast stock indicator badge.
 */
@Composable
fun StockBadge(
    status: StockStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        StockStatus.IN_STOCK -> BuildKenyaColors.InStockBg to BuildKenyaColors.GreenDark
        StockStatus.LOW_STOCK -> BuildKenyaColors.LowStockBg to BuildKenyaColors.WarningAmber
        StockStatus.OUT_OF_STOCK -> BuildKenyaColors.OutOfStockBg to BuildKenyaColors.Red
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

/**
 * Reusable e-commerce product card styled with sharp white surface, hairline border,
 * red KSh pricing, bulk discount badge, sample label, and accessible Add button.
 */
@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("product_card_${product.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.White),
        border = BorderStroke(1.dp, BuildKenyaColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(BuildKenyaColors.LightGrey)
            ) {
                AsyncDepotImage(
                    modelRes = product.primaryImageRes,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                )
                product.badgeText?.let { badge ->
                    Surface(
                        color = BuildKenyaColors.Red,
                        shape = RoundedCornerShape(bottomEnd = 6.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = BuildKenyaColors.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                StockBadge(
                    status = product.stockStatus,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = product.brandId.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = BuildKenyaColors.Green,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = BuildKenyaColors.Black,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Price in Red #AB0C13
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatKsh(product.basePriceKsh),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = BuildKenyaColors.Red
                    )
                    Text(
                        text = " / ${product.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BuildKenyaColors.TextMuted
                    )
                }
                if (product.originalPriceKsh != null) {
                    Text(
                        text = formatKsh(product.originalPriceKsh),
                        style = MaterialTheme.typography.bodySmall,
                        color = BuildKenyaColors.TextSubtle,
                        textDecoration = TextDecoration.LineThrough,
                        fontSize = 11.sp
                    )
                }

                // Lowest bulk tier highlight
                val lowestPrice = product.lowestTierPrice()
                val lowestMin = product.lowestTierMinQty()
                if (lowestMin != null && lowestPrice < product.basePriceKsh) {
                    Text(
                        text = "Bulk: ${formatKsh(lowestPrice)} ($lowestMin+ ${product.unitPlural})",
                        style = MaterialTheme.typography.labelSmall,
                        color = BuildKenyaColors.GreenDark,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Sample price",
                    style = MaterialTheme.typography.bodySmall,
                    color = BuildKenyaColors.TextSubtle,
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                val enabled = product.stockStatus != StockStatus.OUT_OF_STOCK
                Button(
                    onClick = onAddToCart,
                    enabled = enabled,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BuildKenyaColors.Green,
                        contentColor = BuildKenyaColors.White,
                        disabledContainerColor = BuildKenyaColors.Border,
                        disabledContentColor = BuildKenyaColors.TextMuted
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_cart_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (enabled) "Add to Cart" else "Out of Stock",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Interactive bulk volume price tiers table. Tapping a tier jumps quantity to that tier's minQty.
 */
@Composable
fun PriceTierTable(
    tiers: List<PriceTier>,
    unitPlural: String,
    activeQuantity: Int,
    onSelectTier: (PriceTier) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BuildKenyaColors.Border, MaterialTheme.shapes.medium)
            .clip(MaterialTheme.shapes.medium)
            .background(BuildKenyaColors.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BuildKenyaColors.LightGrey)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "QUANTITY TIER",
                style = MaterialTheme.typography.labelSmall,
                color = BuildKenyaColors.TextMuted
            )
            Text(
                text = "UNIT PRICE (SAMPLE)",
                style = MaterialTheme.typography.labelSmall,
                color = BuildKenyaColors.TextMuted
            )
        }
        tiers.forEachIndexed { idx, tier ->
            val isActive = tier.matches(activeQuantity)
            if (idx > 0) HorizontalDivider(color = BuildKenyaColors.Border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isActive) BuildKenyaColors.GreenSoft else BuildKenyaColors.White)
                    .clickable { onSelectTier(tier) }
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("price_tier_${tier.minQty}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tier.rangeLabel(unitPlural),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isActive) BuildKenyaColors.GreenDark else BuildKenyaColors.Black
                    )
                    if (isActive) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = BuildKenyaColors.Yellow,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = BuildKenyaColors.Black,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    tier.discountLabel?.let { label ->
                        Surface(
                            color = BuildKenyaColors.RedSoft,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = BuildKenyaColors.Red,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = formatKsh(tier.unitPriceKsh),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isActive) BuildKenyaColors.Red else BuildKenyaColors.Black
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .background(BuildKenyaColors.Yellow, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = BuildKenyaColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = BuildKenyaColors.Green
                )
            }
        }
    }
}
