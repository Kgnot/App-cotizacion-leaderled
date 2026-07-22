package com.leaderled.cotizacionesapp.infrastructure.pdf.template

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withTranslation
import com.leaderled.cotizacionesapp.R
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.services.QuoteTotals
import com.leaderled.cotizacionesapp.infrastructure.pdf.CompanyConfig
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MinimalistPdfTemplate(
    private val context: Context,
    private val pageWidth: Float,
    private val pageHeight: Float
) : PdfTemplate {

    private val margin = 50f
    private val contentRight = pageWidth - margin
    private val contentWidth = contentRight - margin

    private val green = "#1A7A3C".toColorInt()
    private val black = Color.BLACK
    private val midGray = "#888888".toColorInt()
    private val lightGrayLine = "#DDDDDD".toColorInt()

    // Pinturas Minimalistas
    private val greenAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = green; strokeWidth = 2f; style = Paint.Style.STROKE
    }
    private val titlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 20f; isFakeBoldText = true }
    private val subtitlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = midGray; textSize = 9f }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = midGray; textSize = 8f }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 9f }
    private val bodyBoldPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 9f; isFakeBoldText = true }
    private val totalGreenPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = green; textSize = 12f; isFakeBoldText = true }
    private val thinLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lightGrayLine; strokeWidth = 0.5f; style = Paint.Style.STROKE
    }

    // Right-aligned variants kept as SEPARATE paint instances instead of mutating
    // the shared ones back and forth — avoids subtle alignment bugs when the
    // same Paint object is reused across draw calls.
    private val labelPaintRight = Paint(labelPaint).apply { textAlign = Paint.Align.RIGHT }
    private val bodyPaintRight = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
    private val subtitlePaintRight = Paint(subtitlePaint).apply { textAlign = Paint.Align.RIGHT }

    private val currencyFormat =
        NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())
    private val dateFormat =
        SimpleDateFormat("dd/MM/yyyy", Locale.Builder().setLanguage("es").setRegion("CO").build())

    // ---- Column layout for the items table (all measured from contentRight) ----
    // Each numeric column is right-aligned to its own fixed edge, with enough
    // gap between edges to fit large peso amounts ("$ 1.700.000") without
    // ever touching the neighboring column, regardless of digit count.
    private val colQuantityRightEdge = contentRight - 170f
    private val colUnitPriceRightEdge = contentRight - 85f
    private val colTotalRightEdge = contentRight
    private val descriptionMaxWidth =
        colQuantityRightEdge - margin - 10f // 10pt breathing room before CANT

    override fun drawHeader(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY
        try {
            val drawable = context.getDrawable(R.drawable.leaderled_logo_2)
            val bitmap = (drawable as? BitmapDrawable)?.bitmap
            if (bitmap != null) {
                val maxWidth = 40f
                val maxHeight = 40f
                val scale = minOf(maxWidth / bitmap.width, maxHeight / bitmap.height)
                val destRect =
                    RectF(margin, y, margin + bitmap.width * scale, y + bitmap.height * scale)
                canvas.drawBitmap(bitmap, null, destRect, null)
            }
        } catch (e: Exception) {
        }

        canvas.drawText(CompanyConfig.NAME, margin + 50f, y + 25f, titlePaint)
        y += 45f

        canvas.drawLine(margin, y, margin + 50f, y, greenAccentPaint)
        y += 10f

        canvas.drawText("COTIZACIÓN ${quote.number}", margin, y, bodyBoldPaint)
        canvas.drawText(
            dateFormat.format(Date(quote.issuedAt)),
            contentRight,
            y,
            subtitlePaintRight
        )
        y += 15f

        canvas.drawLine(margin, y, contentRight, y, thinLinePaint)
        return y + 10f
    }

    override fun drawDocInfo(canvas: Canvas, quote: Quote, y: Float): Float =
        y // Integrado en Header minimalista

    override fun drawClientInfo(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY
        val client = quote.client
        canvas.drawText("CLIENTE", margin, y, labelPaint); y += 12f
        canvas.drawText(client.name, margin, y, bodyBoldPaint); y += 12f

        // Primera línea: identificación del cliente. Solo entran los campos que traigan dato.
        val identityDetails = listOfNotNull(
            client.taxId.takeIf { it.isNotBlank() }?.let { "NIT: $it" },
            client.contactPerson.takeIf { it.isNotBlank() },
            client.city.takeIf { it.isNotBlank() }
        ).joinToString("  •  ")
        if (identityDetails.isNotBlank()) {
            canvas.drawText(identityDetails, margin, y, subtitlePaint); y += 12f
        }

        // Segunda línea: contacto. Se omite por completo si el cliente no tiene ninguno de estos datos.
        val contactDetails = listOfNotNull(
            client.phone.takeIf { it.isNotBlank() }?.let { "Tel: $it" },
            client.email.takeIf { it.isNotBlank() },
            client.address.takeIf { it.isNotBlank() }
        ).joinToString("  •  ")
        if (contactDetails.isNotBlank()) {
            canvas.drawText(contactDetails, margin, y, subtitlePaint); y += 12f
        }

        canvas.drawLine(margin, y, contentRight, y, thinLinePaint)
        return y + 10f
    }

    override fun drawIntroText(canvas: Canvas, y: Float): Float {
        canvas.drawText("Detalle de la oferta:", margin, y, labelPaint)
        return y + 15f
    }

    override fun drawItemsTableHeader(canvas: Canvas, startY: Float): Float {
        val textY = startY + 10f
        canvas.drawText("DESCRIPCIÓN", margin, textY, labelPaint)
        canvas.drawText("CANT", colQuantityRightEdge, textY, labelPaintRight)
        canvas.drawText("V/UNIT", colUnitPriceRightEdge, textY, labelPaintRight)
        canvas.drawText("TOTAL", colTotalRightEdge, textY, labelPaintRight)
        return startY + 14f + 2f
    }

    override fun drawItemRow(canvas: Canvas, item: QuoteItem, startY: Float): Float {
        val textY = startY + 12f

        val truncatedDescription = TextUtils.ellipsize(
            item.description,
            TextPaint(bodyPaint),
            descriptionMaxWidth,
            TextUtils.TruncateAt.END
        ).toString()

        canvas.drawText(truncatedDescription, margin, textY, bodyPaint)
        canvas.drawText(item.quantity.toString(), colQuantityRightEdge, textY, bodyPaintRight)
        canvas.drawText(
            currencyFormat.format(item.unitPrice),
            colUnitPriceRightEdge,
            textY,
            bodyPaintRight
        )
        canvas.drawText(
            currencyFormat.format(item.lineTotal),
            colTotalRightEdge,
            textY,
            bodyPaintRight
        )

        val lineY = startY + 18f
        canvas.drawLine(margin, lineY, contentRight, lineY, thinLinePaint)
        return lineY + 4f
    }

    override fun drawBottomSection(
        canvas: Canvas,
        quote: Quote,
        totals: QuoteTotals,
        startY: Float
    ): Float {
        var y = startY + 10f
        val xLabel = contentRight - 150f
        val xVal = contentRight

        fun drawTotalLine(label: String, value: String, isMain: Boolean = false) {
            canvas.drawText(label, xLabel, y, labelPaint)
            canvas.drawText(
                value,
                xVal,
                y,
                if (isMain) Paint(totalGreenPaint).apply {
                    textAlign = Paint.Align.RIGHT
                } else bodyPaintRight)
            y += if (isMain) 18f else 14f
        }

        if (quote.observations.isNotBlank()) {
            canvas.drawText("OBSERVACIONES", margin, startY, labelPaint); y = startY + 12f
            drawMultilineText(canvas, quote.observations, margin, y, contentWidth * 0.5f, bodyPaint)
            y = startY + 50f
        }

        drawTotalLine("Subtotal", currencyFormat.format(totals.subtotal))
        if (quote.taxSettings.discountApplies) drawTotalLine(
            "Descuento",
            "- ${currencyFormat.format(totals.discount)}"
        )
        if (quote.taxSettings.ivaApplies) drawTotalLine(
            "IVA ${quote.taxSettings.ivaPercentage}%",
            currencyFormat.format(totals.iva)
        )
        if (quote.taxSettings.withholdingApplies) drawTotalLine(
            "Rte Fte ${quote.taxSettings.withholdingPercentage}%",
            "- ${currencyFormat.format(totals.withholding)}"
        )

        canvas.drawLine(xLabel, y - 5f, xVal, y - 5f, thinLinePaint)
        y += 8f
        drawTotalLine("TOTAL", currencyFormat.format(totals.total), isMain = true)

        return y
    }

    override fun drawConditions(canvas: Canvas, quote: Quote, startY: Float): Float {
        val conditions = quote.conditions
        val parts = listOfNotNull(
            conditions.paymentConditions.takeIf { it.isNotBlank() }?.let { "Condiciones: $it" },
            conditions.offerValidity.takeIf { it.isNotBlank() }?.let { "Validez: $it" },
            conditions.deliveryTime.takeIf { it.isNotBlank() }?.let { "Entrega: $it" },
        )
        if (parts.isEmpty()) return startY // nada que mostrar: no se reserva espacio ni se dibuja línea

        var y = startY + 10f
        canvas.drawLine(margin, y, contentRight, y, thinLinePaint); y += 10f
        canvas.drawText(parts.joinToString("  •  "), margin, y, subtitlePaint)
        return y + 15f
    }

    override fun drawSignatures(canvas: Canvas, startY: Float) {
        val lineY = startY + 55f // antes 30f, más espacio para la firma más grande
        val sellerLineStart = margin
        val sellerLineEnd = margin + 150f
        val clientLineStart = contentRight - 150f

        drawSellerSignatureImage(canvas, sellerLineStart, sellerLineEnd, lineY)

        canvas.drawLine(sellerLineStart, lineY, sellerLineEnd, lineY, thinLinePaint)
        canvas.drawLine(clientLineStart, contentRight, contentRight, lineY, thinLinePaint)
        canvas.drawText(CompanyConfig.SELLER_NAME, sellerLineStart, lineY + 12f, smallSignPaint())
        canvas.drawText("Aceptación", clientLineStart, lineY + 12f, smallSignPaint())
    }

    /**
     * Draws the seller's signature PNG scaled to fit above their signature
     * line, centered within that 150pt-wide block. Silently skips if the
     * drawable isn't present, so a missing asset never crashes PDF generation.
     */
    private fun drawSellerSignatureImage(canvas: Canvas, lineStart: Float, lineEnd: Float, lineY: Float) {
        try {
            val drawable = context.getDrawable(R.drawable.firma_vendedor)
            val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: return

            val maxHeight = 55f // antes 32f
            val maxWidth = lineEnd - lineStart
            val scale = minOf(maxWidth / bitmap.width, maxHeight / bitmap.height)
            val drawWidth = bitmap.width * scale
            val drawHeight = bitmap.height * scale

            val left = lineStart + (maxWidth - drawWidth) / 2f
            val top = lineY - drawHeight - 4f

            canvas.drawBitmap(bitmap, null, RectF(left, top, left + drawWidth, top + drawHeight), null)
        } catch (e: Exception) {
        }
    }

    override fun drawFooter(canvas: Canvas) {
        val y = pageHeight - 30f
        canvas.drawLine(margin, y, contentRight, y, thinLinePaint)
        canvas.drawText(
            "${CompanyConfig.NAME} | ${CompanyConfig.NIT} | ${CompanyConfig.EMAIL}",
            margin,
            y + 12f,
            subtitlePaint
        )
    }

    private fun smallSignPaint() =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = midGray; textSize = 7f }

    private fun drawMultilineText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Float,
        paint: Paint
    ) {
        val layout =
            StaticLayout.Builder.obtain(text, 0, text.length, TextPaint(paint), width.toInt())
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
        canvas.withTranslation(x, y) { layout.draw(this) }
    }
}