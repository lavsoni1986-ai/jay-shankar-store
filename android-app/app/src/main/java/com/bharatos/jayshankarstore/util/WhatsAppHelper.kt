package com.bharatos.jayshankarstore.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.bharatos.jayshankarstore.data.local.BasketItemEntity
import com.bharatos.jayshankarstore.data.remote.ProductDto
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object WhatsAppHelper {
    private const val WHATSAPP_NUMBER = "917000766562"
    private const val PHONE_NUMBER = "+917000766562"

    fun openGeneralEnquiry(context: Context) {
        val msg = "नमस्ते Jay Shankar Readymade Store (Shahdol), मुझे आपके थोक संग्रह और भाव के बारे में जानकारी चाहिए।"
        openWhatsAppWithMessage(context, msg)
    }

    fun openProductEnquiry(context: Context, product: ProductDto, customNote: String? = null) {
        val details = buildString {
            append("नमस्ते Jay Shankar Readymade Store (Shahdol),\n\n")
            append("मुझे इस उत्पाद के थोक भाव और उपलब्धता की जानकारी चाहिए:\n")
            append("• उत्पाद (Product): ${product.name}\n")
            if (product.category.isNotBlank()) {
                append("• श्रेणी (Category): ${product.category}\n")
            }
            if (!product.brand.isNullOrBlank()) {
                append("• ब्रांड (Brand): ${product.brand}\n")
            }
            if (!customNote.isNullOrBlank()) {
                append("• विवरण (Note): ${customNote.trim()}\n")
            }
            append("• लिंक: https://jay-shankar-store.vercel.app/products/${product.slug}")
        }
        openWhatsAppWithMessage(context, details)
    }

    fun buildCombinedEnquiryMessage(items: List<BasketItemEntity>): String? {
        if (items.isEmpty()) return null
        return buildString {
            append("Namaste Jay Shankar Readymade Store,\n\n")
            append("I want to enquire about the following wholesale products:\n\n")
            items.forEachIndexed { index, item ->
                append("${index + 1}. ${item.name}\n")
                append("   Quantity: ${item.quantityNote.ifBlank { "1 Parcel" }}\n\n")
            }
            append("Please share wholesale price, availability and other details.\n\n")
            append("Thank you.")
        }
    }

    fun buildCombinedEnquiryUrl(items: List<BasketItemEntity>): String? {
        val message = buildCombinedEnquiryMessage(items) ?: return null
        val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name()).replace("+", "%20")
        return "https://wa.me/$WHATSAPP_NUMBER?text=$encoded"
    }

    fun openCombinedEnquiry(context: Context, items: List<BasketItemEntity>) {
        val url = buildCombinedEnquiryUrl(items) ?: return
        openExternalUrl(context, url, "WhatsApp या ब्राउज़र उपलब्ध नहीं है।")
    }

    private fun openWhatsAppWithMessage(context: Context, message: String) {
        val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name()).replace("+", "%20")
        val url = "https://wa.me/$WHATSAPP_NUMBER?text=$encoded"
        openExternalUrl(context, url, "WhatsApp या ब्राउज़र उपलब्ध नहीं है।")
    }

    fun openDialer(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE_NUMBER"))
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "फ़ोन डायलर उपलब्ध नहीं है।", Toast.LENGTH_SHORT).show() }
    }

    fun openStoreMaps(context: Context) {
        val query = Uri.encode("Jay Shankar Readymade Store, Shahdol, Madhya Pradesh")
        val url = "https://www.google.com/maps/search/?api=1&query=$query"
        openExternalUrl(context, url, "Maps उपलब्ध नहीं है।")
    }

    private fun openExternalUrl(context: Context, url: String, errorMsg: String) {
        if (!url.startsWith("https://")) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show() }
    }
}
