package com.leaderled.cotizacionesapp.infrastructure.pdf.template

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.Log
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
 * Formal/corporate look: bordered tables, solid green header band —
 * closer to a traditional printed invoice than the Minimalist template.
 */
class CorporatePdfTemplate(
    private val context: Context,
    private val pageWidth: Float,
    private val pageHeight: Float
) : PdfTemplate {

    private val margin = 40f
    private val contentRight = pageWidth - margin
    private val contentWidth = contentRight - margin

    private val green = "#1A7A3C".toColorInt()
    private val black = Color.BLACK
    private val darkGray = "#444444".toColorInt()
    private val borderGray = "#111111".toColorInt()
    private val headerRowFill = "#F2F2F2".toColorInt()

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = green; textSize = 17f; isFakeBoldText = true }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 9f; isFakeBoldText = true }
    private val labelPaintRight = Paint(labelPaint).apply { textAlign = Paint.Align.RIGHT }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 9f }
    private val bodyPaintRight = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
    private val smallGrayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkGray; textSize = 8f }
    private val smallGrayPaintRight = Paint(smallGrayPaint).apply { textAlign = Paint.Align.RIGHT }
    private val whiteHeaderTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 9f; isFakeBoldText = true }
    private val whiteHeaderTextPaintRight = Paint(whiteHeaderTextPaint).apply { textAlign = Paint.Align.RIGHT }
    private val totalLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 10f; isFakeBoldText = true }
    private val totalValuePaintRight = Paint(totalLabelPaint).apply { color = green; textAlign = Paint.Align.RIGHT }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = borderGray; strokeWidth = 1f; style = Paint.Style.STROKE
    }
    private val headerFillPaint = Paint().apply { color = green }
    private val rowLinePaint = Paint().apply { color = "#DDDDDD".toColorInt(); strokeWidth = 0.5f }

    private val currencyFormat =
        NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())
    private val dateFormat =
        SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale.Builder().setLanguage("es").setRegion("CO").build())

    // Column layout — right-aligned edges, same safeguard against overlap as Minimalist.
    private val colQuantityRightEdge = contentRight - 180f
    private val colUnitPriceRightEdge = contentRight - 90f
    private val colTotalRightEdge = contentRight
    private val descriptionMaxWidth = colQuantityRightEdge - margin - 12f

    override fun drawHeader(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY
        try {
            val drawable = context.getDrawable(R.drawable.leaderled_logo_2)
            val bitmap = (drawable as? BitmapDrawable)?.bitmap
            if (bitmap != null) {
                val maxSize = 44f
                val scale = minOf(maxSize / bitmap.width, maxSize / bitmap.height)
                val destRect = RectF(margin, y, margin + bitmap.width * scale, y + bitmap.height * scale)
                canvas.drawBitmap(bitmap, null, destRect, null)
            }
        } catch (e: Exception) {
        }

        canvas.drawText(CompanyConfig.NAME, margin + 55f, y + 14f, titlePaint)
        canvas.drawText("NIT: ${CompanyConfig.NIT}", margin + 55f, y + 26f, smallGrayPaint)
        canvas.drawText("Tel: ${CompanyConfig.PHONE}  ·  ${CompanyConfig.CITY}", margin + 55f, y + 37f, smallGrayPaint)

        canvas.drawText(CompanyConfig.SLOGAN, contentRight, y + 14f, smallGrayPaintRight)

        y += 55f
        canvas.drawLine(margin, y, contentRight, y, borderPaint)
        return y + 12f
    }

    override fun drawDocInfo(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY
        val boxHeight = 34f
        val boxWidth = 200f
        val boxLeft = contentRight - boxWidth

        canvas.drawRect(boxLeft, y, contentRight, y + boxHeight, borderPaint)
        canvas.drawLine(boxLeft, y + boxHeight / 2f, contentRight, y + boxHeight / 2f, borderPaint)
        canvas.drawLine(boxLeft + 80f, y, boxLeft + 80f, y + boxHeight, borderPaint)

        canvas.drawText("COTIZACIÓN", boxLeft + 6f, y + boxHeight / 2f - 5f, labelPaint)
        canvas.drawText(quote.number, boxLeft + 86f, y + boxHeight / 2f - 5f, bodyPaint)
        canvas.drawText("FECHA", boxLeft + 6f, y + boxHeight - 6f, labelPaint)
        canvas.drawText(dateFormat.format(Date(quote.issuedAt)), boxLeft + 86f, y + boxHeight - 6f, bodyPaint)

        return y + boxHeight
    }

    override fun drawClientInfo(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY + 10f
        val labelColWidth = 75f
        val rowHeight = 16f
        val client = quote.client

        val rows = listOfNotNull(
            "EMPRESA" to client.name,
            client.contactPerson.takeIf { it.isNotBlank() }?.let { "ATENCIÓN" to it },
            client.taxId.takeIf { it.isNotBlank() }?.let { "NIT" to it },
            client.phone.takeIf { it.isNotBlank() }?.let { "TELÉFONO" to it },
            client.email.takeIf { it.isNotBlank() }?.let { "E-MAIL" to it },
            client.address.takeIf { it.isNotBlank() }?.let { "DIRECCIÓN" to it },
            client.city.takeIf { it.isNotBlank() }?.let { "CIUDAD" to it },
        )

        Log.d("CorporatePdfTemplate", "Client rows: $rows")
        Log.d("CorporatePdfTemplate", "Client info: $client")
        if (rows.isEmpty()) return y

        val boxTop = y
        val boxHeight = rowHeight * rows.size
        val valueMaxWidth = contentRight - (margin + labelColWidth) - 12f

        canvas.drawRect(margin, boxTop, contentRight, boxTop + boxHeight, borderPaint)
        canvas.drawLine(margin + labelColWidth, boxTop, margin + labelColWidth, boxTop + boxHeight, borderPaint)

        rows.forEachIndexed { index, (label, value) ->
            val rowTop = boxTop + rowHeight * index
            // Línea horizontal separadora entre filas
            if (index > 0) canvas.drawLine(margin, rowTop, contentRight, rowTop, rowLinePaint)
            val textY = rowTop + rowHeight - 5f
            // Dibujamos la etiqueta (Ej: NIT)
            canvas.drawText(label, margin + 6f, textY, labelPaint)
            val truncatedValue = TextUtils.ellipsize(
                value,
                TextPaint(bodyPaint),
                valueMaxWidth,
                TextUtils.TruncateAt.END
            ).toString()

            // Dibujamos el valor truncado
            canvas.drawText(truncatedValue, margin + labelColWidth + 6f, textY, bodyPaint)
        }

        return boxTop + boxHeight
    }

    override fun drawIntroText(canvas: Canvas, y: Float): Float {
        canvas.drawText("A continuación presentamos nuestra oferta de material eléctrico.", margin, y, bodyPaint)
        return y + 16f
    }

    override fun drawItemsTableHeader(canvas: Canvas, startY: Float): Float {
        val headerHeight = 18f
        canvas.drawRect(RectF(margin, startY, contentRight, startY + headerHeight), headerFillPaint)
        canvas.drawRect(RectF(margin, startY, contentRight, startY + headerHeight), borderPaint)

        val textY = startY + headerHeight - 5f
        canvas.drawText("DESCRIPCIÓN", margin + 6f, textY, whiteHeaderTextPaint)
        canvas.drawText("CANT.", colQuantityRightEdge, textY, whiteHeaderTextPaintRight)
        canvas.drawText("V/UNIT", colUnitPriceRightEdge, textY, whiteHeaderTextPaintRight)
        canvas.drawText("TOTAL", colTotalRightEdge, textY, whiteHeaderTextPaintRight)

        return startY + headerHeight
    }

    override fun drawItemRow(canvas: Canvas, item: QuoteItem, startY: Float): Float {
        val rowHeight = 18f
        val textY = startY + rowHeight - 6f

        val truncatedDescription = TextUtils.ellipsize(
            listOfNotNull(item.description, item.brand.takeIf { it.isNotBlank() }?.let { "· $it" }).joinToString(" "),
            TextPaint(bodyPaint),
            descriptionMaxWidth,
            TextUtils.TruncateAt.END
        ).toString()

        canvas.drawText(truncatedDescription, margin + 6f, textY, bodyPaint)
        canvas.drawText(item.quantity.toString(), colQuantityRightEdge, textY, bodyPaintRight)
        canvas.drawText(currencyFormat.format(item.unitPrice), colUnitPriceRightEdge, textY, bodyPaintRight)
        canvas.drawText(currencyFormat.format(item.lineTotal), colTotalRightEdge, textY, bodyPaintRight)

        canvas.drawRect(RectF(margin, startY, contentRight, startY + rowHeight), borderPaint)
        return startY + rowHeight
    }

    override fun drawBottomSection(
        canvas: Canvas,
        quote: Quote,
        totals: QuoteTotals,
        startY: Float
    ): Float {
        var y = startY + 12f
        val boxWidth = 220f
        val boxLeft = contentRight - boxWidth
        val rowHeight = 15f

        val rows = mutableListOf("SUBTOTAL" to currencyFormat.format(totals.subtotal))
        if (quote.taxSettings.discountApplies) rows.add("DESCUENTO" to "- ${currencyFormat.format(totals.discount)}")
        if (quote.taxSettings.ivaApplies) rows.add("IVA ${quote.taxSettings.ivaPercentage}%" to currencyFormat.format(totals.iva))
        if (quote.taxSettings.withholdingApplies) rows.add("RTE FTE ${quote.taxSettings.withholdingPercentage}%" to "- ${currencyFormat.format(totals.withholding)}")

        val boxTop = y
        val boxHeight = rowHeight * (rows.size + 1) // +1 for TOTAL row
        canvas.drawRect(boxLeft, boxTop, contentRight, boxTop + boxHeight, borderPaint)

        rows.forEachIndexed { index, (label, value) ->
            val rowTop = boxTop + rowHeight * index
            if (index > 0) canvas.drawLine(boxLeft, rowTop, contentRight, rowTop, rowLinePaint)
            val textY = rowTop + rowHeight - 5f
            canvas.drawText(label, boxLeft + 6f, textY, labelPaint)
            canvas.drawText(value, contentRight - 6f, textY, bodyPaintRight)
        }

        val totalRowTop = boxTop + rowHeight * rows.size
        canvas.drawLine(boxLeft, totalRowTop, contentRight, totalRowTop, borderPaint)
        val totalTextY = totalRowTop + rowHeight - 4f
        canvas.drawText("TOTAL", boxLeft + 6f, totalTextY, totalLabelPaint)
        canvas.drawText(currencyFormat.format(totals.total), contentRight - 6f, totalTextY, totalValuePaintRight)

        y = boxTop + boxHeight

        if (quote.observations.isNotBlank()) {
            val obsY = boxTop + 4f
            canvas.drawText("OBSERVACIONES:", margin, obsY, labelPaint)
            drawMultilineText(canvas, quote.observations, margin, obsY + 12f, boxLeft - margin - 12f, bodyPaint)
        }

        return y
    }

    override fun drawConditions(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY + 14f
        val labelColWidth = 110f
        val rowHeight = 14f

        val conditions = quote.conditions
        val rows = listOfNotNull(
            conditions.paymentConditions.takeIf { it.isNotBlank() }?.let { "Condiciones de pago" to it },
            conditions.offerValidity.takeIf { it.isNotBlank() }?.let { "Validez de la oferta" to it },
            conditions.deliveryTime.takeIf { it.isNotBlank() }?.let { "Tiempo de entrega" to it },
        )
        if (rows.isEmpty()) return startY // sin condiciones digitadas: no se dibuja la caja

        val boxWidth = 320f
        canvas.drawRect(margin, y, margin + boxWidth, y + rowHeight * rows.size, borderPaint)
        canvas.drawLine(margin + labelColWidth, y, margin + labelColWidth, y + rowHeight * rows.size, borderPaint)

        rows.forEachIndexed { index, (label, value) ->
            val rowTop = y + rowHeight * index
            if (index > 0) canvas.drawLine(margin, rowTop, margin + boxWidth, rowTop, rowLinePaint)
            val textY = rowTop + rowHeight - 4f
            canvas.drawText(label, margin + 6f, textY, labelPaint)
            canvas.drawText(value, margin + labelColWidth + 6f, textY, bodyPaint)
        }

        return y + rowHeight * rows.size
    }

    override fun drawSignatures(canvas: Canvas, startY: Float) {
        val lineY = startY + 55f
        val sellerLineStart = margin
        val sellerLineEnd = margin + 180f
        val clientLineStart = contentRight - 180f

        drawSellerSignatureImage(canvas, sellerLineStart, sellerLineEnd, lineY)

        canvas.drawLine(sellerLineStart, lineY, sellerLineEnd, lineY, borderPaint)
        canvas.drawLine(clientLineStart, lineY, contentRight, lineY, borderPaint)

        canvas.drawText(CompanyConfig.SELLER_NAME, sellerLineStart, lineY + 12f, bodyPaint)
        canvas.drawText("Asesor Comercial", sellerLineStart, lineY + 22f, smallGrayPaint)
        canvas.drawText("Aceptación del cliente", clientLineStart, lineY + 12f, bodyPaint)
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
        val y = pageHeight - 26f
        canvas.drawRect(RectF(margin, y, contentRight, pageHeight - 12f), headerFillPaint)
        canvas.drawText(
            "${CompanyConfig.NAME}  ·  NIT: ${CompanyConfig.NIT}  ·  ${CompanyConfig.ADDRESS}  ·  ${CompanyConfig.CITY}",
            margin + 6f,
            y + 10f,
            whiteHeaderTextPaint,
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