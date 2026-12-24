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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppConstants
import com.example.data.CartItem
import com.example.ui.components.AsyncDepotImage
import com.example.ui.components.BuildKenyaBackTopBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SamplePriceBanner
import com.example.ui.theme.BuildKenyaColors
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.TitanOneFontFamily
import com.example.ui.util.copyToClipboard
import com.example.ui.util.formatKsh
import com.example.ui.util.openWhatsApp
import com.example.viewmodel.CartUiState

@Composable
fun CartCheckoutScreen(
    cartState: CartUiState,
    onBackClick: () -> Unit,
    onBrowseShop: () -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onTillCopied: () -> Unit
) {
    val context = LocalContext.current
    var copiedRecently by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
    ) {
        BuildKenyaBackTopBar(
            title = "Cart & Checkout",
            onBackClick = onBackClick
        )

        if (cartState.items.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.ShoppingCart,
                title = "Your Cart is Empty",
                subtitle = "Add cement, steel, timber, roofing or hardware to see bulk tier totals and M-Pesa payment details.",
                actionLabel = "Browse Shop",
                onActionClick = onBrowseShop,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("cart_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SamplePriceBanner()
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${cartState.lineCount} ${if (cartState.lineCount == 1) "product" else "products"} (${cartState.totalItemCount} units)",
                        style = MaterialTheme.typography.titleMedium,
                        color = BuildKenyaColors.Black
                    )
                    OutlinedButton(
                        onClick = onClearCart,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, BuildKenyaColors.Border),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Clear Cart", color = BuildKenyaColors.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(cartState.items, key = { it.product.id }) { item ->
                CartItemCard(
                    item = item,
                    onDecrease = { onUpdateQuantity(item.product.id, item.quantity - 1) },
                    onIncrease = { onUpdateQuantity(item.product.id, item.quantity + 1) },
                    onRemove = { onRemoveItem(item.product.id) }
                )
            }

            // Order Summary Card
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.White),
                    border = BorderStroke(1.dp, BuildKenyaColors.Border)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Order Summary",
                            style = MaterialTheme.typography.headlineSmall,
                            color = BuildKenyaColors.Black
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SummaryRow("Base Subtotal (sample)", formatKsh(cartState.baseSubtotal))
                        if (cartState.totalSavings > 0.0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            SummaryRow(
                                "Bulk Tier Discount",
                                "- ${formatKsh(cartState.totalSavings)}",
                                valueColor = BuildKenyaColors.GreenDark
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SummaryRow(
                            "Transport / Delivery",
                            "Quoted by site location",
                            valueColor = BuildKenyaColors.TextMuted
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = BuildKenyaColors.Border)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estimated Total",
                                style = MaterialTheme.typography.titleLarge,
                                color = BuildKenyaColors.Black
                            )
                            Text(
                                text = formatKsh(cartState.estimatedTotal),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = BuildKenyaColors.Red
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Confirm final amount & transport cost before making payment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BuildKenyaColors.TextSubtle
                        )
                    }
                }
            }

            // M-Pesa Buy Goods Till Card (NO simulated payment confirmation)
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.White),
                    border = BorderStroke(2.dp, BuildKenyaColors.Green),
                    modifier = Modifier.testTag("mpesa_till_card")
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BuildKenyaColors.Green)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Payments,
                                contentDescription = null,
                                tint = BuildKenyaColors.Yellow,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lipa na M-Pesa — Buy Goods",
                                style = MaterialTheme.typography.headlineSmall,
                                color = BuildKenyaColors.White
                            )
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Surface(
                                color = BuildKenyaColors.GreenSoft,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, BuildKenyaColors.Green),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "TILL NUMBER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BuildKenyaColors.GreenDark
                                        )
                                        Text(
                                            text = AppConstants.MPESA_TILL,
                                            fontFamily = TitanOneFontFamily,
                                            fontSize = 26.sp,
                                            color = BuildKenyaColors.Black,
                                            letterSpacing = 2.sp
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            copyToClipboard(
                                                context,
                                                "Build Kenya M-Pesa Till",
                                                AppConstants.MPESA_TILL
                                            )
                                            copiedRecently = true
                                            onTillCopied()
                                        },
                                        shape = MaterialTheme.shapes.small,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BuildKenyaColors.Green,
                                            contentColor = BuildKenyaColors.White
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("copy_till_button")
                                    ) {
                                        Icon(
                                            imageVector = if (copiedRecently) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy_till),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (copiedRecently) "Copied" else "Copy")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "How to Pay",
                                style = MaterialTheme.typography.titleMedium,
                                color = BuildKenyaColors.Black
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val steps = listOf(
                                "Confirm stock availability and delivery charges with our sales team via WhatsApp or call.",
                                "Open M-Pesa on your phone and select Lipa na M-Pesa.",
                                "Select Buy Goods and Services.",
                                "Enter Till Number ${AppConstants.MPESA_TILL}.",
                                "Enter the confirmed amount (estimated goods total: ${formatKsh(cartState.estimatedTotal)}).",
                                "Enter your M-Pesa PIN and send payment.",
                                "Share your M-Pesa confirmation message with us on WhatsApp (${AppConstants.PHONE_DISPLAY}) to schedule dispatch."
                            )
                            steps.forEachIndexed { index, text ->
                                PaymentStepRow(number = index + 1, text = text)
                                if (index < steps.lastIndex) Spacer(modifier = Modifier.height(7.dp))
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = BuildKenyaColors.YellowSoft,
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, BuildKenyaColors.Yellow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Manual verification: This app does not process or auto-confirm M-Pesa transactions. Always confirm your final quote before sending funds.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BuildKenyaColors.Black,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom WhatsApp Order Handoff Bar
        Surface(
            color = BuildKenyaColors.White,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, BuildKenyaColors.Border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        val summaryLines = cartState.items.joinToString("\n") { item ->
                            "- ${item.quantity} ${item.product.unitPlural} × ${item.product.name} (${formatKsh(item.lineTotal)})"
                        }
                        val message = "Hello Build Kenya, I would like to confirm this order:\n" +
                            "$summaryLines\n" +
                            "Estimated Total (sample): ${formatKsh(cartState.estimatedTotal)}\n" +
                            "Please confirm live pricing, delivery cost, and Till ${AppConstants.MPESA_TILL} instructions."
                        openWhatsApp(context, message)
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BuildKenyaColors.WhatsAppGreen,
                        contentColor = BuildKenyaColors.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("share_order_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Send Order Summary on WhatsApp",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.White),
        border = BorderStroke(1.dp, BuildKenyaColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            AsyncDepotImage(
                modelRes = item.product.primaryImageRes,
                contentDescription = item.product.name,
                modifier = Modifier
                    .size(74.dp)
                    .clip(MaterialTheme.shapes.small)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.product.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = BuildKenyaColors.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("remove_cart_${item.product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_remove_item),
                            tint = BuildKenyaColors.Red,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "${formatKsh(item.activeUnitPrice)} / ${item.product.unit} (sample)",
                    style = MaterialTheme.typography.bodySmall,
                    color = BuildKenyaColors.TextMuted
                )
                item.activeTier?.discountLabel?.let { label ->
                    Spacer(modifier = Modifier.height(3.dp))
                    Surface(
                        color = BuildKenyaColors.RedSoft,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Bulk Tier: $label",
                            style = MaterialTheme.typography.labelSmall,
                            color = BuildKenyaColors.Red,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = BuildKenyaColors.LightGrey,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, BuildKenyaColors.Border)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDecrease) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = stringResource(R.string.cd_decrease_qty),
                                    tint = BuildKenyaColors.Green,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = item.quantity.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(onClick = onIncrease) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.cd_increase_qty),
                                    tint = BuildKenyaColors.Green,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = formatKsh(item.lineTotal),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = BuildKenyaColors.Red
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = BuildKenyaColors.Black
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = BuildKenyaColors.TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor
        )
    }
}

@Composable
private fun PaymentStepRow(number: Int, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(BuildKenyaColors.Green, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = BuildKenyaColors.White,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = BuildKenyaColors.Black,
            modifier = Modifier.weight(1f)
        )
    }
}
