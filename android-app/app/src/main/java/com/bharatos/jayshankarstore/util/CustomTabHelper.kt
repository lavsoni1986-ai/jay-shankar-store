package com.bharatos.jayshankarstore.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.ui.graphics.toArgb
import com.bharatos.jayshankarstore.ui.theme.MidnightCharcoal

object CustomTabHelper {
    const val PRIVACY_POLICY_URL = "https://jay-shankar-store.vercel.app/privacy-policy"

    fun openUrl(context: Context, url: String) {
        if (!url.startsWith("https://")) return
        val uri = Uri.parse(url)
        val colorParams = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(MidnightCharcoal.toArgb())
            .build()
        val customTabsIntent = CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(colorParams)
            .setShowTitle(true)
            .build()

        runCatching {
            customTabsIntent.launchUrl(context, uri)
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }.onFailure {
                Toast.makeText(context, "ब्राउज़र उपलब्ध नहीं है।", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
