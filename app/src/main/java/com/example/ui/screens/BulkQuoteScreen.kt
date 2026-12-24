package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppConstants
import com.example.data.Product
import com.example.data.QuoteLineItem
import com.example.data.SubmittedQuote
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BuildKenyaColors
import com.example.ui.util.openWhatsApp
import com.example.viewmodel.QuoteFormState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkQuoteScreen(
    formState: QuoteFormState,
    catalogProducts: List<Product>,
    onFieldChange: (
        fullName: String?,
        company: String?,
        phone: String?,
        email: String?,
        deliveryLocation: String?,
        requiredDate: String?,
        notes: String?
    ) -> Unit,
    onAddItem: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onUpdateItem: (id: String, name: String?, qty: String?, unit: String?) -> Unit,
    onAttachmentSelected: (name: String?, uriString: String?) -> Unit,
    onSubmit: () -> Unit,
    onStartNewQuote: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (formState.submittedQuote != null) {
        QuoteConfirmationScreen(
            submitted = formState.submittedQuote,
            onStartNewQuote = onStartNewQuote,
            onGoHome = onGoHome,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    var showDatePicker by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = resolveDisplayName(context, uri) ?: "BOQ_attachment"
            onAttachmentSelected(fileName, uri.toString())
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 96.dp)
            .testTag("bulk_quote_screen")
    ) {
        // Header banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BuildKenyaColors.Green)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Surface(
                color = BuildKenyaColors.Yellow,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "WHOLESALE & CONTRACTORS",
                    style = MaterialTheme.typography.labelSmall,
                    color = BuildKenyaColors.Black,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Request a Bulk Quote",
                style = MaterialTheme.typography.headlineMedium,
                color = BuildKenyaColors.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "List multiple materials or attach your BOQ. Our team responds with tailored volume pricing & delivery timelines.",
                style = MaterialTheme.typography.bodySmall,
                color = BuildKenyaColors.GreenSoft
            )
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: Contact & Site Details
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.White),
                border = BorderStroke(1.dp, BuildKenyaColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = "Contact & Delivery Details")

                    QuoteTextField(
                        value = formState.fullName,
                        onValueChange = { onFieldChange(it, null, null, null, null, null, null) },
                        label = "Full Name *",
                        placeholder = "e.g., James Mwangi",
                        error = formState.errors["fullName"],
                        testTag = "quote_name_input"
                    )
                    QuoteTextField(
                        value = formState.company,
                        onValueChange = { onFieldChange(null, it, null, null, null, null, null) },
                        label = "Company / Contractor (Optional)",
                        placeholder = "e.g., Mwangi Builders Ltd",
                        testTag = "quote_company_input"
                    )
                    QuoteTextField(
                        value = formState.phone,
                        onValueChange = { onFieldChange(null, null, it, null, null, null, null) },
                        label = "Phone Number *",
                        placeholder = "+254 712 000000",
                        keyboardType = KeyboardType.Phone,
                        error = formState.errors["phone"],
                        testTag = "quote_phone_input"
                    )
                    QuoteTextField(
                        value = formState.email,
                        onValueChange = { onFieldChange(null, null, null, it, null, null, null) },
                        label = "Email Address *",
                        placeholder = "name@company.co.ke",
                        keyboardType = KeyboardType.Email,
                        error = formState.errors["email"],
                        testTag = "quote_email_input"
                    )
                    QuoteTextField(
                        value = formState.deliveryLocation,
                        onValueChange = { onFieldChange(null, null, null, null, it, null, null) },
                        label = "Delivery Location *",
                        placeholder = "e.g., Syokimau, Machakos County",
                        error = formState.errors["deliveryLocation"],
                        testTag = "quote_location_input"
                    )

                    // Required Date Picker Field
                    Column {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = formState.requiredDate,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Required Delivery Date *") },
                                placeholder = { Text("Select date") },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = "Choose delivery date",
                                        tint = BuildKenyaColors.Green
                                    )
                                },
                                isError = formState.errors.containsKey("requiredDate"),
                                colors = quoteFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quote_date_input")
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showDatePicker = true }
                            )
                        }
                        formState.errors["requiredDate"]?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = BuildKenyaColors.Red,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }
                    }
                }
            }

            // Section 2: Materials List
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.White),
                border = BorderStroke(1.dp, BuildKenyaColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(title = "Materials Required")

                    formState.errors["items"]?.let { err ->
                        Surface(
                            color = BuildKenyaColors.RedSoft,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = BuildKenyaColors.Red,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    formState.items.forEachIndexed { index, item ->
                        QuoteLineItemEditor(
                            index = index,
                            item = item,
                            canRemove = formState.items.size > 1,
                            catalogProducts = catalogProducts,
                            onChange = { name, qty, unit -> onUpdateItem(item.id, name, qty, unit) },
                            onRemove = { onRemoveItem(item.id) }
                        )
                    }

                    OutlinedButton(
                        onClick = onAddItem,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, BuildKenyaColors.Green),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_quote_item_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = BuildKenyaColors.Green,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Another Material",
                            color = BuildKenyaColors.Green,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Section 3: Notes & Optional File Attachment
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.White),
                border = BorderStroke(1.dp, BuildKenyaColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(title = "Notes & BOQ Attachment")

                    OutlinedTextField(
                        value = formState.notes,
                        onValueChange = { onFieldChange(null, null, null, null, null, null, it) },
                        label = { Text("Project Notes (Optional)") },
                        placeholder = { Text("Site access instructions, preferred brands, offloading notes...") },
                        minLines = 3,
                        maxLines = 5,
                        colors = quoteFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_notes_input")
                    )

                    if (formState.attachmentName == null) {
                        OutlinedButton(
                            onClick = {
                                filePickerLauncher.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "image/*",
                                        "application/vnd.ms-excel",
                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                        "text/csv"
                                    )
                                )
                            },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, BuildKenyaColors.Border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("attach_boq_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AttachFile,
                                contentDescription = null,
                                tint = BuildKenyaColors.Green,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Attach BOQ / PDF / Photo (Optional)",
                                color = BuildKenyaColors.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Surface(
                            color = BuildKenyaColors.GreenSoft,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, BuildKenyaColors.Green),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Description,
                                    contentDescription = null,
                                    tint = BuildKenyaColors.Green
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formState.attachmentName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BuildKenyaColors.GreenDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onAttachmentSelected(null, null) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove attachment",
                                        tint = BuildKenyaColors.Red
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Submit Button
            Button(
                onClick = onSubmit,
                enabled = !formState.isSubmitting,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BuildKenyaColors.Green,
                    contentColor = BuildKenyaColors.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_quote_button")
            ) {
                if (formState.isSubmitting) {
                    CircularProgressIndicator(
                        color = BuildKenyaColors.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submitting...")
                } else {
                    Text(
                        text = "Submit Quote Request",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Text(
                text = "Demo note: Quote submissions are handled locally in this frontend prototype until connected to the Build Kenya API.",
                style = MaterialTheme.typography.bodySmall,
                color = BuildKenyaColors.TextSubtle,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatted = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                                .format(Date(millis))
                            onFieldChange(null, null, null, null, null, formatted, null)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select", color = BuildKenyaColors.Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = BuildKenyaColors.TextMuted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun QuoteLineItemEditor(
    index: Int,
    item: QuoteLineItem,
    canRemove: Boolean,
    catalogProducts: List<Product>,
    onChange: (name: String?, qty: String?, unit: String?) -> Unit,
    onRemove: () -> Unit
) {
    var showProductPicker by remember { mutableStateOf(false) }
    var showUnitPicker by remember { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = BuildKenyaColors.LightGrey,
        border = BorderStroke(1.dp, BuildKenyaColors.Border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Item #${index + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    color = BuildKenyaColors.Green
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        TextButton(onClick = { showProductPicker = true }) {
                            Text("Pick from Catalog", fontSize = 12.sp, color = BuildKenyaColors.Green)
                        }
                        DropdownMenu(
                            expanded = showProductPicker,
                            onDismissRequest = { showProductPicker = false },
                            containerColor = BuildKenyaColors.White
                        ) {
                            catalogProducts.take(12).forEach { prod ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = prod.name,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    onClick = {
                                        onChange(prod.name, null, prod.unitPlural)
                                        showProductPicker = false
                                    }
                                )
                            }
                        }
                    }
                    if (canRemove) {
                        IconButton(onClick = onRemove) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Remove material row",
                                tint = BuildKenyaColors.Red,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = item.productName,
                onValueChange = { onChange(it, null, null) },
                label = { Text("Material / Specification *") },
                placeholder = { Text("e.g., Bamburi Nguvu 32.5N Cement") },
                singleLine = true,
                colors = quoteFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = item.quantity,
                    onValueChange = { onChange(null, it, null) },
                    label = { Text("Quantity *") },
                    placeholder = { Text("100") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = quoteFieldColors(),
                    modifier = Modifier.weight(1f)
                )

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = item.unit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Unit") },
                        trailingIcon = {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Select unit")
                        },
                        colors = quoteFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showUnitPicker = true }
                    )
                    DropdownMenu(
                        expanded = showUnitPicker,
                        onDismissRequest = { showUnitPicker = false },
                        containerColor = BuildKenyaColors.White
                    ) {
                        AppConstants.AVAILABLE_UNITS.forEach { unit ->
                            DropdownMenuItem(
                                text = { Text(unit) },
                                onClick = {
                                    onChange(null, null, unit)
                                    showUnitPicker = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteConfirmationScreen(
    submitted: SubmittedQuote,
    onStartNewQuote: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .padding(bottom = 84.dp)
            .testTag("quote_confirmation_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(BuildKenyaColors.GreenSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Quote submitted",
                tint = BuildKenyaColors.Green,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Quote Request Saved",
            style = MaterialTheme.typography.headlineMedium,
            color = BuildKenyaColors.Black,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            color = BuildKenyaColors.YellowSoft,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, BuildKenyaColors.Yellow)
        ) {
            Text(
                text = "Ref: ${submitted.referenceNumber}",
                style = MaterialTheme.typography.titleMedium,
                color = BuildKenyaColors.Black,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Thank you, ${submitted.fullName}. For instant response, tap below to send this summary directly to our sales desk on WhatsApp.",
            style = MaterialTheme.typography.bodyMedium,
            color = BuildKenyaColors.TextMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.White),
            border = BorderStroke(1.dp, BuildKenyaColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Request Summary", style = MaterialTheme.typography.titleMedium)
                HorizontalDivider(color = BuildKenyaColors.Border)
                Text("Delivery: ${submitted.deliveryLocation}", style = MaterialTheme.typography.bodyMedium)
                Text("Required Date: ${submitted.requiredDate}", style = MaterialTheme.typography.bodyMedium)
                Text("Contact: ${submitted.phone} • ${submitted.email}", style = MaterialTheme.typography.bodySmall, color = BuildKenyaColors.TextMuted)
                if (submitted.attachmentName != null) {
                    Text("Attachment: ${submitted.attachmentName}", style = MaterialTheme.typography.bodySmall, color = BuildKenyaColors.GreenDark)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Items (${submitted.items.size})", style = MaterialTheme.typography.titleSmall)
                submitted.items.forEach { item ->
                    Text(
                        text = "• ${item.quantity} ${item.unit} — ${item.productName}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = {
                val itemsText = submitted.items.joinToString("\n") {
                    "- ${it.quantity} ${it.unit} x ${it.productName}"
                }
                val msg = "Hello Build Kenya, Bulk Quote Ref ${submitted.referenceNumber}\n" +
                    "Name: ${submitted.fullName}\n" +
                    "Location: ${submitted.deliveryLocation}\n" +
                    "Required: ${submitted.requiredDate}\n" +
                    "Items:\n$itemsText"
                openWhatsApp(context, msg)
            },
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(containerColor = BuildKenyaColors.WhatsAppGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Send via WhatsApp Now", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onStartNewQuote,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("New Quote", color = BuildKenyaColors.Green)
            }
            Button(
                onClick = onGoHome,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(containerColor = BuildKenyaColors.Green),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Back to Home")
            }
        }
    }
}

@Composable
private fun QuoteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    error: String? = null,
    testTag: String
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder, color = BuildKenyaColors.TextSubtle) },
            singleLine = true,
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = quoteFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = BuildKenyaColors.Red,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}

@Composable
private fun quoteFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BuildKenyaColors.Green,
    unfocusedBorderColor = BuildKenyaColors.Border,
    errorBorderColor = BuildKenyaColors.Red,
    focusedLabelColor = BuildKenyaColors.Green,
    focusedContainerColor = BuildKenyaColors.White,
    unfocusedContainerColor = BuildKenyaColors.White
)

private fun resolveDisplayName(context: Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    } catch (_: Exception) {
        null
    }
}
