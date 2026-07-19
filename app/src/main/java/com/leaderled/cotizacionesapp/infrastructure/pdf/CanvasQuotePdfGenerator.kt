package com.leaderled.cotizacionesapp.infrastructure.pdf

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import com.leaderled.cotizacionesapp.application.port.out.PdfGenerator
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteCalculator
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.graphics.toColorInt


class CanvasQuotePdfGenerator(private val context: Context) : PdfGenerator {

    // US Letter in points (72dpi)
    private val pageWidth = 612
    private val pageHeight = 792
    private val margin = 40f
    private val contentRight = pageWidth - margin

    private val colombiaLocale: Locale = Locale.Builder().setLanguage("es").setRegion("CO").build()
    private val currencyFormat = NumberFormat.getCurrencyInstance(colombiaLocale)
    private val dateFormat = SimpleDateFormat("d 'de' MMMM 'de' yyyy", colombiaLocale)

    private val green = "#1A7A3C".toColorInt()
    private val black = Color.BLACK
    private val lightGray = "#F2F2F2".toColorInt()

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = green; textSize = 16f; isFakeBoldText = true }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 9f; isFakeBoldText = true }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = black; textSize = 9f }
    private val headerCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 9f; isFakeBoldText = true }
    private val linePaint = Paint().apply { color = black; strokeWidth = 1f }
    private val headerFillPaint = Paint().apply { color = green }
    private val grayFillPaint = Paint().apply { color = lightGray }

    override fun generate(quote: Quote, onReady: (File) -> Unit) {
        val document = PdfDocument()
        val totals = QuoteCalculator.calculate(quote)

        var pageNumber = 1
        var page = startNewPage(document, pageNumber)
        var canvas = page.canvas
        var y = drawHeader(canvas, quote)

        y = drawClientBlock(canvas, quote, y)
        y += 16f

        // Table header
        y = drawItemsTableHeader(canvas, y)

        val rowHeight = 16f
        val bottomLimit = pageHeight - margin - 60f // leave room to detect page break early

        for (item in quote.items) {
            if (y + rowHeight > bottomLimit) {
                document.finishPage(page)
                pageNumber++
                page = startNewPage(document, pageNumber)
                canvas = page.canvas
                y = margin
                y = drawItemsTableHeader(canvas, y)
            }
            y = drawItemRow(canvas, item, y, rowHeight)
        }

        y += 10f
        if (y + 90f > pageHeight - margin) {
            document.finishPage(page)
            pageNumber++
            page = startNewPage(document, pageNumber)
            canvas = page.canvas
            y = margin
        }

        y = drawTotalsBlock(canvas, totals.subtotal, totals.discount, totals.iva, totals.withholding, totals.total, quote, y)

        if (quote.observations.isNotBlank()) {
            y += 16f
            canvas.drawText("Observaciones:", margin, y, labelPaint)
            y += 12f
            canvas.drawText(quote.observations, margin, y, bodyPaint)
        }

        document.finishPage(page)

        val folder = File(context.getExternalFilesDir(null), "pdfs").apply { mkdirs() }
        val file = File(folder, "cotizacion_${quote.number}.pdf")
        FileOutputStream(file).use { output -> document.writeTo(output) }
        document.close()

        onReady(file)
    }

    private fun startNewPage(document: PdfDocument, pageNumber: Int): PdfDocument.Page {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        return document.startPage(pageInfo)
    }

    private fun drawHeader(canvas: android.graphics.Canvas, quote: Quote): Float {
        var y = margin + 10f
        canvas.drawText("LEADER LED S.A.S.", margin, y, titlePaint)
        y += 20f
        canvas.drawText("Cotización N°: ${quote.number}", margin, y, bodyPaint)
        y += 14f
        canvas.drawText("Fecha: ${dateFormat.format(Date(quote.issuedAt))}", margin, y, bodyPaint)
        y += 20f
        canvas.drawLine(margin, y, contentRight, y, linePaint)
        return y + 16f
    }

    private fun drawClientBlock(canvas: android.graphics.Canvas, quote: Quote, startY: Float): Float {
        var y = startY
        canvas.drawText("EMPRESA:", margin, y, labelPaint)
        canvas.drawText(quote.client.name, margin + 70f, y, bodyPaint)
        y += 14f
        canvas.drawText("ATENCION:", margin, y, labelPaint)
        canvas.drawText(quote.client.contactPerson, margin + 70f, y, bodyPaint)
        y += 14f
        canvas.drawText("NIT:", margin, y, labelPaint)
        canvas.drawText(quote.client.taxId, margin + 70f, y, bodyPaint)
        y += 14f
        canvas.drawText("CIUDAD:", margin, y, labelPaint)
        canvas.drawText(quote.client.city, margin + 70f, y, bodyPaint)
        return y
    }

    // Column layout (points from left margin)
    private val colQty = margin
    private val colDesc = margin + 40f
    private val colBrand = margin + 260f
    private val colPrice = margin + 340f
    private val colTotal = margin + 440f

    private fun drawItemsTableHeader(canvas: android.graphics.Canvas, startY: Float): Float {
        val headerHeight = 18f
        val rect = RectF(margin, startY, contentRight, startY + headerHeight)
        canvas.drawRect(rect, headerFillPaint)

        val textY = startY + headerHeight - 5f
        canvas.drawText("Cant.", colQty + 4f, textY, headerCellPaint)
        canvas.drawText("Descripción", colDesc, textY, headerCellPaint)
        canvas.drawText("Marca", colBrand, textY, headerCellPaint)
        canvas.drawText("V/Unit", colPrice, textY, headerCellPaint)
        canvas.drawText("Total", colTotal, textY, headerCellPaint)

        return startY + headerHeight
    }

    private fun drawItemRow(canvas: android.graphics.Canvas, item: QuoteItem, startY: Float, rowHeight: Float): Float {
        val textY = startY + rowHeight - 5f
        canvas.drawText(item.quantity.toString(), colQty + 4f, textY, bodyPaint)
        canvas.drawText(truncate(item.description, 32), colDesc, textY, bodyPaint)
        canvas.drawText(truncate(item.brand, 14), colBrand, textY, bodyPaint)
        canvas.drawText(currencyFormat.format(item.unitPrice), colPrice, textY, bodyPaint)
        canvas.drawText(currencyFormat.format(item.lineTotal), colTotal, textY, bodyPaint)
        canvas.drawLine(margin, startY + rowHeight, contentRight, startY + rowHeight, linePaint)
        return startY + rowHeight
    }

    private fun truncate(text: String, maxChars: Int): String =
        if (text.length > maxChars) text.take(maxChars - 1) + "…" else text

    private fun drawTotalsBlock(
        canvas: android.graphics.Canvas,
        subtotal: Double,
        discount: Double,
        iva: Double,
        withholding: Double,
        total: Double,
        quote: Quote,
        startY: Float,
    ): Float {
        var y = startY + 10f
        val labelX = contentRight - 200f
        val valueX = contentRight - 90f

        fun row(label: String, value: Double, bold: Boolean = false, negative: Boolean = false) {
            val paint = if (bold) labelPaint else bodyPaint
            canvas.drawText(label, labelX, y, paint)
            val text = (if (negative) "-" else "") + currencyFormat.format(value)
            canvas.drawText(text, valueX, y, paint)
            y += 14f
        }

        row("SUBTOTAL", subtotal)
        if (quote.taxSettings.discountApplies) row("DESCUENTO", discount)
        if (quote.taxSettings.ivaApplies) row("IVA ${quote.taxSettings.ivaPercentage}%", iva)
        if (quote.taxSettings.withholdingApplies) row("RTE FTE ${quote.taxSettings.withholdingPercentage}%", withholding, negative = true)

        canvas.drawLine(labelX, y - 10f, contentRight, y - 10f, linePaint)
        row("TOTAL", total, bold = true)

        return y
    }
}