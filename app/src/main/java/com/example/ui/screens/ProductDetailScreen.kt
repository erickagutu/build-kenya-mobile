package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.data.StockStatus
import com.example.ui.components.AsyncDepotImage
import com.example.ui.components.BuildKenyaBackTopBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PriceTierTable
import com.example.ui.components.SamplePriceBanner
import com.example.ui.components.StockBadge
import com.example.ui.theme.BuildKenyaColors
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.util.formatKsh
import com.example.ui.util.openWhatsApp

@Composable
fun ProductDetailScreen(
    product: Product?,
    cartCount: Int,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit,
    onAddToCart: (Product, Int) -> Unit,
    onRequestQuote: (Product, Int) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
    ) {
        BuildKenyaBackTopBar(
            title = product?.categoryId?.shortName ?: "Product Details",
            cartCount = cartCount,
            onBackClick = onBackClick,
            onCartClick = onCartClick
        )

        if (product == null) {
            EmptyStateView(
                title = "Product Not Found",
                subtitle = "This item is no longer available in the sample catalogue.",
                actionLabel = "Go Back",
                onActionClick = onBackClick
            )
            return@Column
        }

        var quantity by remember(product.id) { mutableIntStateOf(1) }
        val activeUnitPrice = product.unitPriceForQuantity(quantity)
        val lineTotal = activeUnitPrice * quantity
        val savingsTotal = product.savingsPerUnit(quantity) * quantity
        val gallery = product.galleryImageRes.ifEmpty { listOf(product.primaryImageRes) }
        val pagerState = rememberPagerState(pageCount = { gallery.size })

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Swipeable Image Gallery
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .background(BuildKenyaColors.White)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { idx ->
                    AsyncDepotImage(
                        modelRes = gallery[idx],
                        contentDescription = "${product.name} photo ${idx + 1}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                product.badgeText?.let { badge ->
                    Surface(
                        color = BuildKenyaColors.Red,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = BuildKenyaColors.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (gallery.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp)
                            .background(Color(0x66000000), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(gallery.size) { idx ->
                            val active = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .size(if (active) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) BuildKenyaColors.Yellow else Color.White)
                            )
                        }
                    }
                }
            }

            // Main info block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.White)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = BuildKenyaColors.GreenSoft,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = product.brandId.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = BuildKenyaColors.GreenDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    StockBadge(status = product.stockStatus)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = BuildKenyaColors.Black
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatKsh(activeUnitPrice),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = BuildKenyaColors.Red
                    )
                    Text(
                        text = " / ${product.unit}",
                        style = MaterialTheme.typography.titleMedium,
                        color = BuildKenyaColors.TextMuted,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    if (product.originalPriceKsh != null) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = formatKsh(product.originalPriceKsh),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BuildKenyaColors.TextSubtle,
                            textDecoration = TextDecoration.LineThrough,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                if (savingsTotal > 0.0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bulk discount applied — saving ${formatKsh(savingsTotal)} on $quantity ${product.unitPlural}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BuildKenyaColors.GreenDark
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                SamplePriceBanner()
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = BuildKenyaColors.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bulk Price Tiers
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.White)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Bulk Volume Pricing",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BuildKenyaColors.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap a tier below to select that minimum quantity automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BuildKenyaColors.TextMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                PriceTierTable(
                    tiers = product.priceTiers,
                    unitPlural = product.unitPlural,
                    activeQuantity = quantity,
                    onSelectTier = { tier -> quantity = tier.minQty }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Quantity Selector
                Text(
                    text = "Quantity (${product.unitPlural})",
                    style = MaterialTheme.typography.titleMedium,
                    color = BuildKenyaColors.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, BuildKenyaColors.Border),
                        color = BuildKenyaColors.LightGrey
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity -= 1 },
                                modifier = Modifier.testTag("qty_decrease_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = BuildKenyaColors.Green
                                )
                            }
                            OutlinedTextField(
                                value = quantity.toString(),
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }
                                    quantity = (digits.toIntOrNull() ?: 1).coerceIn(1, 50000)
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.titleMedium.copy(
                                    textAlign = TextAlign.Center
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = BuildKenyaColors.White,
                                    unfocusedContainerColor = BuildKenyaColors.White
                                ),
                                modifier = Modifier
                                    .width(84.dp)
                                    .testTag("qty_input")
                            )
                            IconButton(
                                onClick = { quantity += 1 },
                                modifier = Modifier.testTag("qty_increase_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Increase quantity",
                                    tint = BuildKenyaColors.Green
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Estimated Total",
                            style = MaterialTheme.typography.bodySmall,
                            color = BuildKenyaColors.TextMuted
                        )
                        Text(
                            text = formatKsh(lineTotal),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = BuildKenyaColors.Red
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Specifications Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BuildKenyaColors.White)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Specifications",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BuildKenyaColors.Black
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(BuildKenyaColors.LightGrey)
                ) {
                    val entries = product.specifications.entries.toList()
                    entries.forEachIndexed { idx, (key, value) ->
                        if (idx > 0) HorizontalDivider(color = BuildKenyaColors.Border)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BuildKenyaColors.TextMuted,
                                modifier = Modifier.weight(0.45f)
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleSmall,
                                color = BuildKenyaColors.Black,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.55f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        openWhatsApp(
                            context,
                            "Hello Build Kenya, I'm interested in $quantity ${product.unitPlural} of ${product.name}. Please confirm current price and delivery."
                        )
                    },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, BuildKenyaColors.WhatsAppGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = null,
                        tint = BuildKenyaColors.WhatsAppGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ask About This Item on WhatsApp",
                        color = BuildKenyaColors.WhatsAppGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Sticky Bottom Action Bar
        val inStock = product.stockStatus != StockStatus.OUT_OF_STOCK
        Surface(
            color = BuildKenyaColors.White,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, BuildKenyaColors.Border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onRequestQuote(product, quantity) },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.5.dp, BuildKenyaColors.Green),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("detail_request_quote_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RequestQuote,
                        contentDescription = null,
                        tint = BuildKenyaColors.Green,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Quote",
                        color = BuildKenyaColors.Green,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = { onAddToCart(product, quantity) },
                    enabled = inStock,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BuildKenyaColors.Green,
                        contentColor = BuildKenyaColors.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(50.dp)
                        .testTag("detail_add_cart_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (inStock) "Add to Cart" else "Out of Stock",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
