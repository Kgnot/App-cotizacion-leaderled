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

class CorporatePdfTemplate(
    private val context: Context,
    private val pageWidth: Float,
    private val pageHeight: Float
) : PdfTemplate {

    private val margin = 40f
    private val contentRight = pageWidth - margin
    private val contentWidth = contentRight - margin
    private val bottomMargin = 60f

    private val green = "#1A7A3C".toColorInt()
    private val black = Color.BLACK
    private val darkGray = "#333333".toColorInt()
    private val lightGray = "#F2F2F2".toColorInt()

    // Pinturas
    private val greenFillPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = green; style = Paint.Style.FILL }
    private val grayFillPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = lightGray; style = Paint.Style.FILL }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = black; strokeWidth = 0.5f; style = Paint.Style.STROKE
    }
    private val titlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = green; textSize = 14f; isFakeBoldText = true }
    private val sloganPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = darkGray; textSize = 8f; isFakeBoldText = true
    }
    private val labelPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 8f; isFakeBoldText = true }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 8f }
    private val headerCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = 8f; isFakeBoldText = true
    }
    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 7f }
    private val footerWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = 7f; isFakeBoldText = true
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
                // ESCALADO INTELIGENTE: Mantiene proporción en un espacio de 60x60
                val maxWidth = 60f
                val maxHeight = 60f
                val scale = minOf(maxWidth / bitmap.width, maxHeight / bitmap.height)
                val scaledWidth = bitmap.width * scale
                val scaledHeight = bitmap.height * scale

                val destRect = RectF(margin, y, margin + scaledWidth, y + scaledHeight)
                canvas.drawBitmap(bitmap, null, destRect, null)
            }
        } catch (e: Exception) { /* Si no hay logo, no pasa nada */
        }

        val xLeft = margin + 70f
        canvas.drawText(CompanyConfig.NAME, xLeft, y + 12f, titlePaint)
        canvas.drawText("NIT: ${CompanyConfig.NIT}", xLeft, y + 22f, smallPaint)
        canvas.drawText("Tel: ${CompanyConfig.PHONE}", xLeft, y + 31f, smallPaint)
        canvas.drawText(CompanyConfig.CITY, xLeft, y + 40f, smallPaint)

        val xRight = contentRight - 180f
        canvas.drawText(CompanyConfig.SLOGAN, xRight, y + 10f, sloganPaint)
        canvas.drawText("Dir: ${CompanyConfig.ADDRESS}", xRight, y + 22f, smallPaint)
        canvas.drawText("Web: ${CompanyConfig.WEBSITE}", xRight, y + 31f, smallPaint)
        canvas.drawText("Email: ${CompanyConfig.EMAIL}", xRight, y + 40f, smallPaint)

        y += 55f
        canvas.drawLine(margin, y, contentRight, y, linePaint)
        return y + 8f
    }

    override fun drawDocInfo(canvas: Canvas, quote: Quote, startY: Float): Float {
        val row1Height = 16f;
        val col1Width = 100f;
        val col2Width = contentWidth / 2 - col1Width;
        val col3Width = 60f;
        val col4Width = contentWidth / 2 - col3Width
        drawCell(
            canvas,
            margin,
            startY,
            col1Width,
            row1Height,
            "COTIZACION",
            grayFillPaint,
            labelPaint
        )
        drawCell(
            canvas,
            margin + col1Width,
            startY,
            col2Width,
            row1Height,
            quote.number,
            linePaint,
            bodyPaint
        )
        drawCell(
            canvas,
            margin + col1Width + col2Width,
            startY,
            col3Width,
            row1Height,
            "FECHA",
            grayFillPaint,
            labelPaint
        )
        drawCell(
            canvas,
            margin + col1Width + col2Width + col3Width,
            startY,
            col4Width,
            row1Height,
            dateFormat.format(Date(quote.issuedAt)),
            linePaint,
            bodyPaint
        )
        return startY + row1Height
    }

    override fun drawClientInfo(canvas: Canvas, quote: Quote, startY: Float): Float {
        val rowHeight = 16f;
        val labelW = 70f;
        val valW = (contentWidth - 3 * labelW) / 3
        var x = margin;
        var y = startY
        drawCell(canvas, x, y, labelW, rowHeight, "EMPRESA", grayFillPaint, labelPaint); x += labelW
        drawCell(canvas, x, y, valW, rowHeight, quote.client.name, linePaint, bodyPaint); x += valW
        drawCell(
            canvas,
            x,
            y,
            labelW,
            rowHeight,
            "ATENCION",
            grayFillPaint,
            labelPaint
        ); x += labelW
        drawCell(
            canvas,
            x,
            y,
            valW,
            rowHeight,
            quote.client.contactPerson,
            linePaint,
            bodyPaint
        ); x += valW
        drawCell(canvas, x, y, labelW, rowHeight, "E-MAIL", grayFillPaint, labelPaint); x += labelW
        drawCell(canvas, x, y, valW, rowHeight, quote.client.email, linePaint, bodyPaint)
        y += rowHeight; x = margin
        drawCell(canvas, x, y, labelW, rowHeight, "NIT", grayFillPaint, labelPaint); x += labelW
        drawCell(canvas, x, y, valW, rowHeight, quote.client.taxId, linePaint, bodyPaint); x += valW
        drawCell(
            canvas,
            x,
            y,
            labelW,
            rowHeight,
            "TELEFONO",
            grayFillPaint,
            labelPaint
        ); x += labelW
        drawCell(canvas, x, y, valW, rowHeight, quote.client.phone, linePaint, bodyPaint); x += valW
        drawCell(canvas, x, y, labelW, rowHeight, "CIUDAD", grayFillPaint, labelPaint); x += labelW
        drawCell(canvas, x, y, valW, rowHeight, quote.client.city, linePaint, bodyPaint)
        return y + rowHeight
    }

    override fun drawIntroText(canvas: Canvas, y: Float): Float {
        canvas.drawText(
            "A continuación presentamos nuestra oferta de material eléctrico:",
            margin,
            y,
            smallPaint
        )
        return y + 12f
    }

    override fun drawItemsTableHeader(canvas: Canvas, startY: Float): Float {
        val headerHeight = 16f
        canvas.drawRect(RectF(margin, startY, contentRight, startY + headerHeight), greenFillPaint)
        val textY = startY + 11f
        canvas.drawText("CANT", margin + 4f, textY, headerCellPaint)
        canvas.drawText("DESCRIPCION", margin + 50f, textY, headerCellPaint)
        canvas.drawText("MARCA", margin + 290f, textY, headerCellPaint)
        canvas.drawText("V/ UNITARIO", margin + 370f, textY, headerCellPaint)
        canvas.drawText("TOTAL", margin + 460f, textY, headerCellPaint)
        return startY + headerHeight
    }

    override fun drawItemRow(canvas: Canvas, item: QuoteItem, startY: Float): Float {
        val rowHeight = 14f
        canvas.drawRect(RectF(margin, startY, contentRight, startY + rowHeight), linePaint)
        val textY = startY + 11f
        canvas.drawText(item.quantity.toString(), margin + 4f, textY, bodyPaint)
        canvas.drawText(truncate(item.description, 35), margin + 50f, textY, bodyPaint)
        canvas.drawText(truncate(item.brand, 15), margin + 290f, textY, bodyPaint)
        canvas.drawText(currencyFormat.format(item.unitPrice), margin + 370f, textY, bodyPaint)
        canvas.drawText(currencyFormat.format(item.lineTotal), margin + 460f, textY, bodyPaint)
        return startY + rowHeight
    }

    override fun drawBottomSection(
        canvas: Canvas,
        quote: Quote,
        totals: QuoteTotals,
        startY: Float
    ): Float {
        val obsWidth = contentWidth * 0.55f;
        val financialWidth = contentWidth * 0.45f;
        val boxHeight = 80f

        // Caja Observaciones
        canvas.drawRect(RectF(margin, startY, margin + obsWidth, startY + boxHeight), linePaint)
        canvas.drawText("OBSERVACIONES", margin + 4f, startY + 12f, labelPaint)
        if (quote.observations.isNotBlank()) drawMultilineText(
            canvas,
            quote.observations,
            margin + 4f,
            startY + 24f,
            obsWidth - 8f,
            smallPaint
        )

        // Tabla Totales (A la derecha)
        var y = startY;
        val x = margin + obsWidth + 8f;
        val w = financialWidth - 8f;
        val labelColW = w * 0.5f;
        val valColW = w * 0.5f

        fun totalRow(
            label: String,
            value: String,
            isBold: Boolean = false,
            isGreen: Boolean = false
        ) {
            val bg =
                if (isGreen) greenFillPaint else if ((y - startY).toInt() % 32 == 0) grayFillPaint else linePaint

            // CORRECCIÓN: Usar headerCellPaint (que es blanco) en lugar de mutar labelPaint
            val txtPaint = when {
                isGreen -> headerCellPaint // Texto blanco sobre verde
                isBold -> labelPaint       // Texto negro negrita
                else -> bodyPaint          // Texto negro normal
            }

            val valTxtPaint = when {
                isGreen -> headerCellPaint // Texto blanco sobre verde
                isBold -> labelPaint       // Texto negro negrita
                else -> bodyPaint          // Texto negro normal
            }

            drawCell(canvas, x, y, labelColW, 16f, label, bg, txtPaint)

            val bgVal = if (isGreen) greenFillPaint else linePaint
            drawCell(
                canvas,
                x + labelColW,
                y,
                valColW,
                16f,
                value,
                bgVal,
                valTxtPaint,
                alignRight = true
            )
            y += 16f
        }

        totalRow("SUBTOTAL", currencyFormat.format(totals.subtotal))
        if (quote.taxSettings.discountApplies) totalRow(
            "DESCUENTO ${quote.taxSettings.discountValue}%",
            "- ${currencyFormat.format(totals.discount)}"
        )
        if (quote.taxSettings.ivaApplies) totalRow(
            "IVA ${quote.taxSettings.ivaPercentage}%",
            currencyFormat.format(totals.iva)
        )
        if (quote.taxSettings.withholdingApplies) totalRow(
            "RTE FTE ${quote.taxSettings.withholdingPercentage}%",
            "- ${currencyFormat.format(totals.withholding)}"
        )
        totalRow("TOTAL", currencyFormat.format(totals.total), isBold = true, isGreen = true)

        return startY + boxHeight
    }

    override fun drawConditions(canvas: Canvas, startY: Float): Float {
        val rowHeight = 14f;
        val labelW = 150f;
        val valW = contentWidth - labelW;
        var y = startY
        listOf(
            "Condiciones de pago" to CompanyConfig.PAYMENT_CONDITIONS,
            "Validez de la oferta" to CompanyConfig.OFFER_VALIDITY,
            "Tiempo de entrega" to CompanyConfig.DELIVERY_TIME
        ).forEach { (label, value) ->
            drawCell(canvas, margin, y, labelW, rowHeight, label, grayFillPaint, labelPaint)
            drawCell(
                canvas,
                margin + labelW,
                y,
                valW,
                rowHeight,
                value,
                linePaint,
                bodyPaint
            ); y += rowHeight
        }
        return y
    }

    override fun drawSignatures(canvas: Canvas, startY: Float) {
        val y = startY + 40f
        canvas.drawLine(margin, y, margin + 200f, y, linePaint)
        canvas.drawLine(contentRight - 200f, y, contentRight, y, linePaint)
        canvas.drawText("VENDEDOR", margin, y + 12f, labelPaint)
        canvas.drawText(CompanyConfig.SELLER_NAME, margin, y + 22f, smallPaint)
        canvas.drawText("Cel: ${CompanyConfig.SELLER_PHONE}", margin, y + 31f, smallPaint)
        canvas.drawText("CLIENTE", contentRight - 200f, y + 12f, labelPaint)
        canvas.drawText("Aceptación cliente", contentRight - 200f, y + 22f, smallPaint)
    }

    override fun drawFooter(canvas: Canvas) {
        val footerHeight = 30f
        canvas.drawRect(RectF(0f, pageHeight - footerHeight, pageWidth, pageHeight), greenFillPaint)
        canvas.drawText(
            "${CompanyConfig.NAME} | NIT: ${CompanyConfig.NIT} | ${CompanyConfig.ADDRESS} | Bogotá",
            margin,
            pageHeight - 16f,
            footerWhitePaint
        )
        canvas.drawText(
            CompanyConfig.SLOGAN,
            contentRight - 190f,
            pageHeight - 16f,
            footerWhitePaint
        )
    }

    // Utilidades
    private fun drawCell(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        text: String,
        borderPaint: Paint,
        textPaint: Paint,
        alignRight: Boolean = false
    ) {
        val rect = RectF(x, y, x + width, y + height)
        if (borderPaint.style == Paint.Style.FILL) {
            canvas.drawRect(rect, borderPaint); canvas.drawRect(rect, linePaint)
        } else canvas.drawRect(rect, borderPaint)
        val textX = if (alignRight) x + width - 4f else x + 4f;
        val textY = y + (height + textPaint.textSize) / 2 - 2f
        textPaint.textAlign = if (alignRight) Paint.Align.RIGHT else Paint.Align.LEFT
        canvas.drawText(text, textX, textY, textPaint); textPaint.textAlign = Paint.Align.LEFT
    }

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

    private fun truncate(text: String, maxChars: Int): String =
        if (text.length > maxChars) text.take(maxChars - 1) + "…" else text
}