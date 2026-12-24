package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BuildKenyaColors

@Composable
fun LoadingStateView(
    message: String = "Loading materials catalogue...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
            .padding(32.dp)
            .testTag("loading_state_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = BuildKenyaColors.Green,
            trackColor = BuildKenyaColors.GreenSoft,
            strokeWidth = 4.dp,
            modifier = Modifier.size(44.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = BuildKenyaColors.TextMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    icon: ImageVector = Icons.Filled.SearchOff,
    modifier: Modifier = Modifier
) {
    StateCardScaffold(
        icon = icon,
        iconTint = BuildKenyaColors.Green,
        iconBg = BuildKenyaColors.GreenSoft,
        title = title,
        subtitle = subtitle,
        primaryLabel = actionLabel,
        onPrimaryClick = onActionClick,
        testTag = "empty_state_view",
        modifier = modifier
    )
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    StateCardScaffold(
        icon = Icons.Filled.ErrorOutline,
        iconTint = BuildKenyaColors.Red,
        iconBg = BuildKenyaColors.RedSoft,
        title = "Something went wrong",
        subtitle = message,
        primaryLabel = "Try Again",
        onPrimaryClick = onRetry,
        testTag = "error_state_view",
        modifier = modifier
    )
}

@Composable
fun NoInternetView(
    onRetry: () -> Unit,
    onViewSampleOffline: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
            .padding(28.dp)
            .testTag("no_internet_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(BuildKenyaColors.YellowSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CloudOff,
                contentDescription = "No internet connection",
                tint = BuildKenyaColors.Black,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No Internet Connection",
            style = MaterialTheme.typography.headlineSmall,
            color = BuildKenyaColors.Black,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Check your mobile data or Wi-Fi and try again to load the latest catalogue.",
            style = MaterialTheme.typography.bodyMedium,
            color = BuildKenyaColors.TextMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(containerColor = BuildKenyaColors.Green),
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Retry Connection")
        }
        if (onViewSampleOffline != null) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onViewSampleOffline,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Inventory2,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Browse Offline Sample", color = BuildKenyaColors.Green)
            }
        }
    }
}

@Composable
private fun StateCardScaffold(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    primaryLabel: String?,
    onPrimaryClick: (() -> Unit)?,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BuildKenyaColors.LightGrey)
            .padding(28.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(iconBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = BuildKenyaColors.Black,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = BuildKenyaColors.TextMuted,
            textAlign = TextAlign.Center
        )
        if (primaryLabel != null && onPrimaryClick != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onPrimaryClick,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BuildKenyaColors.Green,
                    contentColor = BuildKenyaColors.White
                ),
                modifier = Modifier
                    .height(48.dp)
                    .fillMaxWidth(0.65f)
            ) {
                Text(text = primaryLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
