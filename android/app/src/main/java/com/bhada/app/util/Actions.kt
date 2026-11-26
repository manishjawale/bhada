package com.bhada.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Opens WhatsApp with the tenant's chat and the bill text filled in.
 * The owner presses Send in WhatsApp — no API or cost needed.
 * For automatic sending, use the WhatsApp Business API from a server (see README).
 */
fun openWhatsApp(context: Context, phone10: String, text: String): Boolean {
    val uri = Uri.parse("https://wa.me/91$phone10?text=" + Uri.encode(text))
    return try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

fun dial(context: Context, phone10: String): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$phone10")))
    true
} catch (e: ActivityNotFoundException) {
    false
}

fun shareText(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, "Share"))
}
