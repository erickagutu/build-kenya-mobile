package com.example.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.widget.Toast
import com.example.data.AppConstants
import java.text.NumberFormat
import java.util.Locale

fun formatKsh(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
    return "KSh ${formatter.format(amount)}"
}

fun isNetworkConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return true
    val activeNetwork = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

fun openWhatsApp(context: Context, message: String = "Hello Build Kenya, I'd like help with construction materials.") {
    val encoded = Uri.encode(message)
    val uri = Uri.parse("https://wa.me/${AppConstants.WHATSAPP_NUMBER}?text=$encoded")
    launchSafeIntent(context, Intent(Intent.ACTION_VIEW, uri), "Unable to open WhatsApp or browser")
}

fun openDialer(context: Context, phone: String = AppConstants.PHONE_DISPLAY) {
    val uri = Uri.parse("tel:${phone.replace(" ", "")}")
    launchSafeIntent(context, Intent(Intent.ACTION_DIAL, uri), "Unable to open phone dialer")
}

fun openEmail(context: Context, subject: String = "Build Kenya Enquiry", body: String = "") {
    val uri = Uri.parse(
        "mailto:${AppConstants.EMAIL}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
    )
    launchSafeIntent(context, Intent(Intent.ACTION_SENDTO, uri), "No email app found")
}

fun openMapsLocation(context: Context) {
    val geoUri = Uri.parse("geo:-1.3005,36.8541?q=${Uri.encode("Build Kenya, " + AppConstants.ADDRESS)}")
    val fallbackUri = Uri.parse("https://maps.google.com/?q=${Uri.encode(AppConstants.ADDRESS)}")
    val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
    try {
        context.startActivity(mapIntent)
    } catch (_: Exception) {
        launchSafeIntent(context, Intent(Intent.ACTION_VIEW, fallbackUri), "Unable to open maps")
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun launchSafeIntent(context: Context, intent: Intent, fallbackMsg: String) {
    try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
    }
}
