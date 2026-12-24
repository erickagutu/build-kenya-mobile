package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppConstants
import com.example.ui.components.BuildKenyaLogo
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BuildKenyaColors
import com.example.ui.util.openDialer
import com.example.ui.util.openEmail
import com.example.ui.util.openMapsLocation
import com.example.ui.util.openWhatsApp
import com.example.viewmodel.EnquiryFormState

@Composable
fun AboutContactScreen(
    enquiryState: EnquiryFormState,
    onEnquiryChange: (name: String?, contact: String?, subject: String?, message: String?) -> Unit,
    onSubmitEnquiry: () -> Unit,
    onDismissConfirmation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 96.dp)
            .testTag("about_contact_screen")
    ) {
        // Brand Story Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BuildKenyaColors.White)
                .padding(16.dp)
        ) {
            BuildKenyaLogo(height = 50.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Building Kenya, One Site at a Time",
                style = MaterialTheme.typography.headlineSmall,
                color = BuildKenyaColors.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Build Kenya (buildkenya.co.ke) supplies certified construction materials to homeowners, fundis, contractors, and commercial developers across Kenya. From single-room renovations to multi-storey concrete pours, we partner directly with trusted local manufacturers so you get authentic stock, fair tiered pricing, and dependable site delivery.",
                style = MaterialTheme.typography.bodyLarge,
                color = BuildKenyaColors.TextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = BuildKenyaColors.YellowSoft,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, BuildKenyaColors.Yellow),
                modifier = Modifier.fillMaxWidth()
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
                            text = "Official M-Pesa Buy Goods Till",
                            style = MaterialTheme.typography.labelSmall,
                            color = BuildKenyaColors.TextMuted
                        )
                        Text(
                            text = "Till Number ${AppConstants.MPESA_TILL}",
                            style = MaterialTheme.typography.titleMedium,
                            color = BuildKenyaColors.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Direct Contact Actions (Call / WhatsApp / Email)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BuildKenyaColors.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(title = "Reach Our Sales Desk")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ContactQuickCard(
                    icon = Icons.Filled.Call,
                    title = "Call Us",
                    subtitle = AppConstants.PHONE_DISPLAY,
                    accentColor = BuildKenyaColors.Green,
                    onClick = { openDialer(context) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_call_card")
                )
                ContactQuickCard(
                    icon = Icons.Filled.Chat,
                    title = "WhatsApp",
                    subtitle = "Fast Reply",
                    accentColor = BuildKenyaColors.WhatsAppGreen,
                    onClick = { openWhatsApp(context) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_whatsapp_card")
                )
            }
            ContactQuickCard(
                icon = Icons.Filled.Email,
                title = "Email Sales",
                subtitle = AppConstants.EMAIL,
                accentColor = BuildKenyaColors.Red,
                onClick = { openEmail(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_email_card")
            )
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = BuildKenyaColors.Green,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppConstants.HOURS,
                    style = MaterialTheme.typography.bodySmall,
                    color = BuildKenyaColors.TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Location Map Placeholder Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BuildKenyaColors.White)
                .padding(16.dp)
        ) {
            SectionHeader(title = "Yard & Pickup Location")
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(Color(0xFFE7EDE8), MaterialTheme.shapes.medium)
                    .clickable { openMapsLocation(context) }
                    .testTag("location_map_placeholder")
            ) {
                // Clean architectural street-grid illustration
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val roadColor = Color(0xFFFFFFFF)
                    val minorRoad = Color(0xFFD5DFD7)
                    val blockFill = Color(0xFFDAE5DC)

                    // Subtle land blocks
                    drawRect(blockFill, Offset(24f, 24f), androidx.compose.ui.geometry.Size(size.width * 0.28f, size.height * 0.34f))
                    drawRect(blockFill, Offset(size.width * 0.52f, 18f), androidx.compose.ui.geometry.Size(size.width * 0.38f, size.height * 0.32f))
                    drawRect(blockFill, Offset(size.width * 0.14f, size.height * 0.62f), androidx.compose.ui.geometry.Size(size.width * 0.34f, size.height * 0.3f))

                    // Minor grid streets
                    drawLine(minorRoad, Offset(0f, size.height * 0.25f), Offset(size.width, size.height * 0.25f), strokeWidth = 6f)
                    drawLine(minorRoad, Offset(size.width * 0.72f, 0f), Offset(size.width * 0.72f, size.height), strokeWidth = 6f)

                    // Main Industrial Area arterial roads
                    drawLine(roadColor, Offset(0f, size.height * 0.55f), Offset(size.width, size.height * 0.45f), strokeWidth = 18f)
                    drawLine(roadColor, Offset(size.width * 0.45f, 0f), Offset(size.width * 0.52f, size.height), strokeWidth = 16f)
                }

                // Location pin & label pill
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(BuildKenyaColors.Red, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Build Kenya yard pin",
                            tint = BuildKenyaColors.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = BuildKenyaColors.White,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BuildKenyaColors.Border),
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = "Build Kenya Yard • Industrial Area",
                            style = MaterialTheme.typography.labelSmall,
                            color = BuildKenyaColors.Black,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = AppConstants.ADDRESS,
                style = MaterialTheme.typography.bodyMedium,
                color = BuildKenyaColors.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { openMapsLocation(context) },
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, BuildKenyaColors.Green),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Map,
                    contentDescription = null,
                    tint = BuildKenyaColors.Green,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open in Maps", color = BuildKenyaColors.Green, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Enquiry Form
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BuildKenyaColors.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(title = "Send an Enquiry")

            if (enquiryState.confirmationRef != null) {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = BuildKenyaColors.GreenSoft),
                    border = BorderStroke(1.dp, BuildKenyaColors.Green),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = BuildKenyaColors.Green,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Enquiry Recorded (${enquiryState.confirmationRef})",
                            style = MaterialTheme.typography.titleMedium,
                            color = BuildKenyaColors.GreenDark
                        )
                        Text(
                            text = "Demo mode: ready to connect to live email/API backend.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BuildKenyaColors.TextMuted
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(onClick = onDismissConfirmation) {
                            Text("Send Another Message", color = BuildKenyaColors.Green)
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = enquiryState.name,
                    onValueChange = { onEnquiryChange(it, null, null, null) },
                    label = { Text("Your Name *") },
                    singleLine = true,
                    isError = enquiryState.errors.containsKey("name"),
                    colors = contactFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("enquiry_name_input")
                )
                enquiryState.errors["name"]?.let {
                    Text(it, color = BuildKenyaColors.Red, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = enquiryState.contact,
                    onValueChange = { onEnquiryChange(null, it, null, null) },
                    label = { Text("Phone or Email *") },
                    singleLine = true,
                    isError = enquiryState.errors.containsKey("contact"),
                    colors = contactFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("enquiry_contact_input")
                )
                enquiryState.errors["contact"]?.let {
                    Text(it, color = BuildKenyaColors.Red, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = enquiryState.subject,
                    onValueChange = { onEnquiryChange(null, null, it, null) },
                    label = { Text("Subject") },
                    singleLine = true,
                    colors = contactFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = enquiryState.message,
                    onValueChange = { onEnquiryChange(null, null, null, it) },
                    label = { Text("Message *") },
                    placeholder = { Text("Tell us what materials or delivery info you need...") },
                    minLines = 3,
                    maxLines = 5,
                    isError = enquiryState.errors.containsKey("message"),
                    colors = contactFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("enquiry_message_input")
                )
                enquiryState.errors["message"]?.let {
                    Text(it, color = BuildKenyaColors.Red, fontSize = 12.sp)
                }

                Button(
                    onClick = onSubmitEnquiry,
                    enabled = !enquiryState.isSubmitting,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = BuildKenyaColors.Green),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_enquiry_button")
                ) {
                    if (enquiryState.isSubmitting) {
                        CircularProgressIndicator(
                            color = BuildKenyaColors.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text("Send Enquiry", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactQuickCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = BuildKenyaColors.LightGrey,
        border = BorderStroke(1.dp, BuildKenyaColors.Border)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BuildKenyaColors.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = BuildKenyaColors.Black)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = BuildKenyaColors.TextMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun contactFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BuildKenyaColors.Green,
    unfocusedBorderColor = BuildKenyaColors.Border,
    errorBorderColor = BuildKenyaColors.Red,
    focusedLabelColor = BuildKenyaColors.Green,
    focusedContainerColor = BuildKenyaColors.White,
    unfocusedContainerColor = BuildKenyaColors.White
)
