package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun todayIsoDate(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}

fun observeConnectivity(context: Context): Flow<Boolean> = callbackFlow {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    if (cm == null) {
        trySend(true)
        close()
        return@callbackFlow
    }
    fun isConnected(): Boolean {
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    trySend(isConnected())

    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            trySend(true)
        }

        override fun onLost(network: Network) {
            trySend(isConnected())
        }
    }
    try {
        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(req, callback)
    } catch (_: Exception) {
        trySend(true)
    }
    awaitClose {
        try {
            cm.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        }
    }
}.distinctUntilChanged()

fun shareText(context: Context, title: String, content: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    val chooser = Intent.createChooser(sendIntent, "Share via")
    context.startActivity(chooser)
}

fun shareViaWhatsApp(context: Context, message: String) {
    val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        setPackage("com.whatsapp")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    try {
        context.startActivity(whatsappIntent)
    } catch (_: Exception) {
        // Fallback to standard share chooser if WhatsApp is not installed
        shareText(context, "Study Master Report Card", message)
    }
}

fun printHtmlDocument(context: Context, jobName: String, title: String, bodyText: String) {
    val activity = context.findActivity() ?: return
    val webView = WebView(activity)
    webView.settings.javaScriptEnabled = false
    val escapedTitle = android.text.TextUtils.htmlEncode(title)
    val escapedBody = android.text.TextUtils.htmlEncode(bodyText).replace("\n", "<br/>")
    val html = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8"/>
            <style>
                body { font-family: sans-serif; padding: 28px; color: #0f172a; line-height: 1.55; }
                .header { border-bottom: 3px solid #14213d; padding-bottom: 12px; margin-bottom: 20px; }
                h1 { margin: 0; color: #14213d; font-size: 22px; }
                .brand { color: #0d9488; font-size: 12px; font-weight: bold; letter-spacing: 1px; margin-bottom: 4px; }
                .content { font-size: 13px; white-space: normal; }
                .footer { margin-top: 28px; font-size: 10px; color: #64748b; border-top: 1px solid #cbd5e1; padding-top: 8px; }
            </style>
        </head>
        <body>
            <div class="header">
                <div class="brand">EXPLORATION — STUDY MASTER AI ULTIMATE 4.0</div>
                <h1>$escapedTitle</h1>
            </div>
            <div class="content">$escapedBody</div>
            <div class="footer">Generated on ${todayIsoDate()} • Learn Smart. Practice Daily. Achieve More.</div>
        </body>
        </html>
    """.trimIndent()

    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val adapter = view.createPrintDocumentAdapter(jobName)
            printManager.print(
                jobName,
                adapter,
                PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .build()
            )
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
}

fun decodeScaledBitmapFromUri(context: Context, uri: Uri, maxDimension: Int = 1280): Bitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sample = 1
        while (origW / sample > maxDimension || origH / sample > maxDimension) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: return null

        // Re-compress gently if payload is large so inline AI calls remain well under 20MB
        val baos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 82, baos)
        val bytes = baos.toByteArray()
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: bmp
    } catch (_: Exception) {
        null
    }
}

fun calculateGrade(percentage: Int): String = when {
    percentage >= 91 -> "A1"
    percentage >= 81 -> "A2"
    percentage >= 71 -> "B1"
    percentage >= 61 -> "B2"
    percentage >= 51 -> "C1"
    percentage >= 41 -> "C2"
    percentage >= 33 -> "D"
    else -> "E"
}

fun computeBadge(points: Int, streakDays: Int, masteredChapters: Int): String = when {
    masteredChapters >= 25 || points >= 3000 -> "Grand Scholar"
    masteredChapters >= 12 || points >= 1500 -> "Quiz Champion"
    streakDays >= 7 || points >= 700 -> "Streak Master"
    points >= 250 -> "Rising Star"
    else -> "Explorer"
}
