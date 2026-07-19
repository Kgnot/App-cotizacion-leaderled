package com.leaderled.cotizacionesapp.infrastructure.pdf.template

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withTranslation
import com.leaderled.cotizacionesapp.R
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteTotals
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

    private val currencyFormat =
        NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())
    private val dateFormat =
        SimpleDateFormat("dd/MM/yyyy", Locale.Builder().setLanguage("es").setRegion("CO").build())

    override fun drawHeader(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY
        try {
            val drawable = context.getDrawable(R.drawable.logo_leaderled)
            val bitmap = (drawable as? BitmapDrawable)?.bitmap
            if (bitmap != null) {
                val maxWidth = 40f;
                val maxHeight = 40f
                val scale = minOf(maxWidth / bitmap.width, maxHeight / bitmap.height)
                val destRect =
                    RectF(margin, y, margin + bitmap.width * scale, y + bitmap.height * scale)
                canvas.drawBitmap(bitmap, null, destRect, null)
            }
        } catch (e: Exception) {
        }

        // Nombre empresa a la derecha del logo
        canvas.drawText(CompanyConfig.NAME, margin + 50f, y + 25f, titlePaint)
        y += 45f

        // Línea verde decorativa
        canvas.drawLine(margin, y, margin + 50f, y, greenAccentPaint)
        y += 10f

        // Info Cotización
        // Info Cotización
        canvas.drawText("COTIZACIÓN ${quote.number}", margin, y, bodyBoldPaint)

        // Alineamos a la derecha antes de dibujar
        subtitlePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(dateFormat.format(Date(quote.issuedAt)), contentRight, y, subtitlePaint)

        // Reseteamos a la izquierda para los siguientes textos
        subtitlePaint.textAlign = Paint.Align.LEFT
        y += 15f

        canvas.drawLine(margin, y, contentRight, y, thinLinePaint)
        return y + 10f
    }

    override fun drawDocInfo(canvas: Canvas, quote: Quote, y: Float): Float =
        y // Integrado en Header minimalista

    override fun drawClientInfo(canvas: Canvas, quote: Quote, startY: Float): Float {
        var y = startY
        canvas.drawText("CLIENTE", margin, y, labelPaint); y += 12f
        canvas.drawText(quote.client.name, margin, y, bodyBoldPaint); y += 12f

        val details = listOfNotNull(
            quote.client.taxId.takeIf { it.isNotBlank() }?.let { "NIT: $it" },
            quote.client.contactPerson.takeIf { it.isNotBlank() },
            quote.client.city.takeIf { it.isNotBlank() }
        ).joinToString("  •  ")

        canvas.drawText(details, margin, y, subtitlePaint); y += 12f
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
        canvas.drawText("CANT", contentRight - 140f, textY, labelPaint)
        canvas.drawText("V/UNIT", contentRight - 80f, textY, labelPaint)
        canvas.drawText(
            "TOTAL",
            contentRight,
            textY,
            labelPaint.apply { textAlign = Paint.Align.RIGHT }); labelPaint.textAlign =
            Paint.Align.LEFT

        return startY + 14f + 2f
    }

    override fun drawItemRow(canvas: Canvas, item: QuoteItem, startY: Float): Float {
        val textY = startY + 12f
        canvas.drawText(item.description, margin, textY, bodyPaint)
        canvas.drawText(item.quantity.toString(), contentRight - 140f, textY, bodyPaint)
        canvas.drawText(currencyFormat.format(item.unitPrice), contentRight - 80f, textY, bodyPaint)
        canvas.drawText(
            currencyFormat.format(item.lineTotal),
            contentRight,
            textY,
            bodyPaint.apply { textAlign = Paint.Align.RIGHT }); bodyPaint.textAlign =
            Paint.Align.LEFT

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
            val paint = if (isMain) totalGreenPaint else bodyPaint
            canvas.drawText(label, xLabel, y, if (isMain) labelPaint else paint)
            canvas.drawText(
                value,
                xVal,
                y,
                paint.apply { textAlign = Paint.Align.RIGHT }); paint.textAlign = Paint.Align.LEFT
            y += if (isMain) 18f else 14f
        }

        if (quote.observations.isNotBlank()) {
            canvas.drawText("OBSERVACIONES", margin, startY, labelPaint); y = startY + 12f
            drawMultilineText(canvas, quote.observations, margin, y, contentWidth * 0.5f, bodyPaint)
            y = startY + 50f // Forzar salto de línea si hay obs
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
        drawTotalLine("TOTAL", currencyFormat.format(totals.total), isMain = true)

        return y
    }

    override fun drawConditions(canvas: Canvas, startY: Float): Float {
        var y = startY + 10f
        canvas.drawLine(margin, y, contentRight, y, thinLinePaint); y += 10f
        canvas.drawText(
            "Condiciones: ${CompanyConfig.PAYMENT_CONDITIONS} • Validez: ${CompanyConfig.OFFER_VALIDITY} • Entrega: ${CompanyConfig.DELIVERY_TIME}",
            margin,
            y,
            subtitlePaint
        )
        return y + 15f
    }

    override fun drawSignatures(canvas: Canvas, startY: Float) {
        val y = startY + 30f
        canvas.drawLine(margin, y, margin + 150f, y, thinLinePaint)
        canvas.drawLine(contentRight - 150f, y, contentRight, y, thinLinePaint)
        canvas.drawText(CompanyConfig.SELLER_NAME, margin, y + 12f, smallSignPaint())
        canvas.drawText("Aceptación", contentRight - 150f, y + 12f, smallSignPaint())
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