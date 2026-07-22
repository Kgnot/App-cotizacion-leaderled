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

/**
 * Modern/editorial look: a colored side accent bar down the left edge,
 * alternating row fills instead of full borders — sits visually between
 * Corporate (formal, fully bordered) and Minimalist (bare, line-only).
 */
class ModernPdfTemplate(
    private val context: Context,
    private val pageWidth: Float,
    private val pageHeight: Float
) : PdfTemplate {

    private val accentBarWidth = 10f
    private val margin = 40f + accentBarWidth // content starts right after the side bar
    private val contentRight = pageWidth - 40f
    private val contentWidth = contentRight - margin

    private val green = "#1A7A3C".toColorInt()
    private val greenSoft = "#E3EEE7".toColorInt()
    private val black = Color.BLACK
    private val darkGray = "#4A4A4A".toColorInt()
    private val rowAltFill = "#F7F6F2".toColorInt()

    private val accentBarPaint = Paint().apply { color = green }
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 19f; isFakeBoldText = true }
    private val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = green; textSize = 9f; isFakeBoldText = true }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkGray; textSize = 8f }
    private val labelPaintRight = Paint(labelPaint).apply { textAlign = Paint.Align.RIGHT }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 9.5f }
    private val bodyPaintRight = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
    private val bodyBoldPaint = Paint(bodyPaint).apply { isFakeBoldText = true }
    private val smallGrayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkGray; textSize = 8f }
    private val smallGrayPaintRight = Paint(smallGrayPaint).apply { textAlign = Paint.Align.RIGHT }
    private val totalValuePaintRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = green; textSize = 13f; isFakeBoldText = true; textAlign = Paint.Align.RIGHT
    }
    private val rowAltFillPaint = Paint().apply { color = rowAltFill }
    private val thinLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#E3E1DA".toColorInt(); strokeWidth = 0.6f
    }

    private val currencyFormat =
        NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())
    private val dateFormat =
        SimpleDateFormat("d MMM yyyy", Locale.Builder().setLanguage("es").setRegion("CO").build())

    private val colQuantityRightEdge = contentRight - 170f
    private val colUnitPriceRightEdge = contentRight - 85f
    private val colTotalRightEdge = contentRight
    private val descriptionMaxWidth = colQuantityRightEdge - margin - 10f

    /** Drawn once per page — the accent bar spans the full page height regardless of content. */
    fun drawPageDecoration(canvas: Canvas) {
        canvas.drawRect(0f, 0f, accentBarWidth, pageHeight, accentBarPaint)
    }

    override fun drawHeader(canvas: Canvas, quote: Quote, startY: Float): Float {
        drawPageDecoration(canvas)
        var y = startY

        try {
            val drawable = context.getDrawable(R.drawable.leaderled_logo_2)
            val bitmap = (drawable as? BitmapDrawable)?.bitmap
            if (bitmap != null) {
                val maxSize = 38f
                val scale = minOf(maxSize / bitmap.width, maxSize / bitmap.height)
                val destRect = RectF(margin, y, margin + bitmap.width * scale, y + bitmap.height * scale)
                canvas.drawBitmap(bitmap, null, destRect, null)
            }
        } catch (e: Exception) {
        }

        canvas.drawText("COTIZACIÓN", contentRight, y + 12f, tagPaint.apply { textAlign = Paint.Align.RIGHT })
        canvas.drawText(CompanyConfig.NAME, margin + 48f, y + 16f, titlePaint)
        canvas.drawText(quote.number, contentRight, y + 26f, bodyBoldPaint.apply { textAlign = Paint.Align.RIGHT })
        bodyBoldPaint.textAlign = Paint.Align.LEFT

        y += 44f
        canvas.drawText(dateFormat.format(Date(quote.issuedAt)), contentRight, y, smallGrayPaintRight)
        y += 6f
        canvas.drawLine(margin, y, contentRight, y, thinLinePaint)
        return y + 14f
    }

    override fun drawDocInfo(canvas: Canvas, quote: Quote, y: Float): Float = y // merged into header

    override fun drawClientInfo(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY
        val client = quote.client

        // Alto del tick de acento y del bloque: 2 líneas si hay datos de contacto, 1 si no.
        val contactDetails = listOfNotNull(
            client.phone.takeIf { it.isNotBlank() }?.let { "Tel. $it" },
            client.email.takeIf { it.isNotBlank() },
            client.address.takeIf { it.isNotBlank() },
        ).joinToString("   ·   ")
        val blockHeight = if (contactDetails.isNotBlank()) 44f else 34f

        canvas.drawRect(margin, y, margin + 3f, y + blockHeight, accentBarPaint) // small tick mark, echoes the side bar
        canvas.drawText("CLIENTE", margin + 10f, y + 10f, labelPaint)
        canvas.drawText(client.name, margin + 10f, y + 22f, bodyBoldPaint)

        val identityDetails = listOfNotNull(
            client.taxId.takeIf { it.isNotBlank() }?.let { "NIT $it" },
            client.contactPerson.takeIf { it.isNotBlank() },
            client.city.takeIf { it.isNotBlank() },
        ).joinToString("   ·   ")
        canvas.drawText(identityDetails, margin + 10f, y + 33f, smallGrayPaint)

        if (contactDetails.isNotBlank()) {
            canvas.drawText(contactDetails, margin + 10f, y + 44f, smallGrayPaint)
        }

        y += blockHeight
        canvas.drawLine(margin, y, contentRight, y, thinLinePaint)
        return y + 10f
    }

    override fun drawIntroText(canvas: Canvas, y: Float): Float {
        canvas.drawText("Detalle de productos y servicios cotizados", margin, y, labelPaint)
        return y + 16f
    }

    override fun drawItemsTableHeader(canvas: Canvas, startY: Float): Float {
        val textY = startY + 10f
        canvas.drawText("DESCRIPCIÓN", margin, textY, labelPaint)
        canvas.drawText("CANT.", colQuantityRightEdge, textY, labelPaintRight)
        canvas.drawText("V/UNIT", colUnitPriceRightEdge, textY, labelPaintRight)
        canvas.drawText("TOTAL", colTotalRightEdge, textY, labelPaintRight)
        return startY + 16f
    }

    override fun drawItemRow(canvas: Canvas, item: QuoteItem, startY: Float): Float {
        val rowHeight = 20f
        val rowIndex = ((startY - 40f) / rowHeight).toInt() // rough alternation, purely visual
        if (rowIndex % 2 == 0) {
            canvas.drawRect(margin - 6f, startY, contentRight + 6f, startY + rowHeight, rowAltFillPaint)
        }

        val truncatedDescription = TextUtils.ellipsize(
            listOfNotNull(item.description, item.brand.takeIf { it.isNotBlank() }?.let { "· ${it}" }).joinToString(" "),
            TextPaint(bodyPaint),
            descriptionMaxWidth,
            TextUtils.TruncateAt.END
        ).toString()

        val textY = startY + rowHeight - 7f
        canvas.drawText(truncatedDescription, margin, textY, bodyPaint)
        canvas.drawText(item.quantity.toString(), colQuantityRightEdge, textY, bodyPaintRight)
        canvas.drawText(currencyFormat.format(item.unitPrice), colUnitPriceRightEdge, textY, bodyPaintRight)
        canvas.drawText(currencyFormat.format(item.lineTotal), colTotalRightEdge, textY, bodyPaintRight)

        return startY + rowHeight
    }

    override fun drawBottomSection(
        canvas: Canvas,
        quote: Quote,
        totals: QuoteTotals,
        startY: Float
    ): Float {
        var y = startY + 14f

        if (quote.observations.isNotBlank()) {
            canvas.drawText("OBSERVACIONES", margin, y, labelPaint)
            drawMultilineText(canvas, quote.observations, margin, y + 12f, contentWidth * 0.55f, bodyPaint)
        }

        val boxWidth = 210f
        val boxLeft = contentRight - boxWidth
        var boxY = startY

        fun row(label: String, value: String, highlight: Boolean = false) {
            if (highlight) {
                canvas.drawRect(boxLeft - 8f, boxY, contentRight + 8f, boxY + 22f, Paint().apply { color = greenSoft })
                canvas.drawText(label, boxLeft, boxY + 15f, bodyBoldPaint)
                canvas.drawText(value, contentRight, boxY + 15f, totalValuePaintRight)
                boxY += 22f
            } else {
                canvas.drawText(label, boxLeft, boxY + 12f, labelPaint)
                canvas.drawText(value, contentRight, boxY + 12f, smallGrayPaintRight)
                boxY += 15f
            }
        }

        row("Subtotal", currencyFormat.format(totals.subtotal))
        if (quote.taxSettings.discountApplies) row("Descuento", "- ${currencyFormat.format(totals.discount)}")
        if (quote.taxSettings.ivaApplies) row("IVA ${quote.taxSettings.ivaPercentage}%", currencyFormat.format(totals.iva))
        if (quote.taxSettings.withholdingApplies) row("Rte Fte ${quote.taxSettings.withholdingPercentage}%", "- ${currencyFormat.format(totals.withholding)}")
        boxY += 4f
        row("TOTAL", currencyFormat.format(totals.total), highlight = true)

        return maxOf(y, boxY)
    }

    override fun drawConditions(canvas: Canvas, quote: Quote, startY: Float): Float {
        val conditions = quote.conditions
        val parts = listOfNotNull(
            conditions.paymentConditions.takeIf { it.isNotBlank() }?.let { "Pago: $it" },
            conditions.offerValidity.takeIf { it.isNotBlank() }?.let { "Validez: $it" },
            conditions.deliveryTime.takeIf { it.isNotBlank() }?.let { "Entrega: $it" },
        )
        if (parts.isEmpty()) return startY

        var y = startY + 16f
        canvas.drawLine(margin, y, contentRight, y, thinLinePaint)
        y += 12f
        canvas.drawText(parts.joinToString("    "), margin, y, smallGrayPaint)
        return y + 14f
    }

    override fun drawSignatures(canvas: Canvas, startY: Float) {
        val lineY = startY + 55f
        val sellerLineStart = margin
        val sellerLineEnd = margin + 160f
        val clientLineStart = contentRight - 160f

        drawSellerSignatureImage(canvas, sellerLineStart, sellerLineEnd, lineY)

        canvas.drawLine(sellerLineStart, lineY, sellerLineEnd, lineY, thinLinePaint)
        canvas.drawLine(clientLineStart, lineY, contentRight, lineY, thinLinePaint)
        canvas.drawText(CompanyConfig.SELLER_NAME, sellerLineStart, lineY + 12f, smallGrayPaint)
        canvas.drawText("Aceptación del cliente", clientLineStart, lineY + 12f, smallGrayPaint)
    }

    private fun drawSellerSignatureImage(canvas: Canvas, lineStart: Float, lineEnd: Float, lineY: Float) {
        try {
            val drawable = context.getDrawable(R.drawable.firma_vendedor)
            val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: return

            val maxHeight = 55f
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
        val y = pageHeight - 24f
        canvas.drawText(
            "${CompanyConfig.NAME}  ·  ${CompanyConfig.EMAIL}  ·  ${CompanyConfig.WEBSITE}",
            margin, y, smallGrayPaint
        )
    }

    private fun drawMultilineText(canvas: Canvas, text: String, x: Float, y: Float, width: Float, paint: Paint) {
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, TextPaint(paint), width.toInt().coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        canvas.withTranslation(x, y) { layout.draw(this) }
    }
}