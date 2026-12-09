package com.bharatos.jayshankarstore.util

import android.content.Context
import android.content.Intent
import com.bharatos.jayshankarstore.data.remote.ProductDto

object ShareHelper {
    fun shareProduct(context: Context, product: ProductDto) {
        val shareText = buildString {
            append("${product.name} — Jay Shankar Readymade Store (Shahdol, MP)\n")
            if (!product.shortDescription.isNullOrBlank()) {
                append("${product.shortDescription}\n")
            }
            append("https://jay-shankar-store.vercel.app/products/${product.slug}")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, product.name)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(sendIntent, "उत्पाद साझा करें / Share Product"))
    }
}
