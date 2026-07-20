package com.leaderled.cotizacionesapp.infrastructure.pdf

import android.content.Context
import android.graphics.pdf.PdfDocument
import com.leaderled.cotizacionesapp.application.port.out.PdfGenerator
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteCalculator
import com.leaderled.cotizacionesapp.infrastructure.di.AppSettings
import com.leaderled.cotizacionesapp.infrastructure.pdf.template.CorporatePdfTemplate
import com.leaderled.cotizacionesapp.infrastructure.pdf.template.MinimalistPdfTemplate
import com.leaderled.cotizacionesapp.infrastructure.pdf.template.ModernPdfTemplate
import com.leaderled.cotizacionesapp.infrastructure.pdf.template.PdfTemplate
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

class CanvasQuotePdfGenerator @Inject constructor(
    @ApplicationContext
    private val context: Context,
    private val settings: AppSettings
) : PdfGenerator {

    // Tamaño Carta en puntos (72 dpi)
    private val pageWidth = 612
    private val pageHeight = 792

    // se puede cambiar esto a MinimalistPdfTemplate(context, pageWidth.toFloat(), pageHeight.toFloat())
    // para usar la nueva plantilla
    private val template: PdfTemplate =
        MinimalistPdfTemplate(context, pageWidth.toFloat(), pageHeight.toFloat())

    override fun generate(quote: Quote, onReady: (File) -> Unit) {
        val document = PdfDocument()
        val totals = QuoteCalculator.calculate(quote)

        val template: PdfTemplate = when (settings.getSelectedTemplate()) {
            AppSettings.TEMPLATE_MINIMALIST -> MinimalistPdfTemplate(
                context,
                pageWidth.toFloat(),
                pageHeight.toFloat()
            )

            AppSettings.TEMPLATE_MODERN -> ModernPdfTemplate(
                context,
                pageWidth.toFloat(),
                pageHeight.toFloat()
            )

            else -> CorporatePdfTemplate(context, pageWidth.toFloat(), pageHeight.toFloat())
        }


        var pageNumber = 1
        var page = startNewPage(document, pageNumber)
        var canvas = page.canvas
        var y = 40f // Margen superior inicial

        // 1. Cabecera
        y = template.drawHeader(canvas, quote, y)
        y = template.drawDocInfo(canvas, quote, y) + 8f
        y = template.drawClientInfo(canvas, quote, y) + 8f
        y = template.drawIntroText(canvas, y)

        // 2. Tabla de Productos
        y = template.drawItemsTableHeader(canvas, y)

        for (item in quote.items) {
            if (y + 150f > pageHeight - 60f) { // Si no cabe el item + totales + firma
                template.drawFooter(canvas)
                document.finishPage(page)
                pageNumber++
                page = startNewPage(document, pageNumber)
                canvas = page.canvas
                y = 40f
                y = template.drawItemsTableHeader(canvas, y)
            }
            y = template.drawItemRow(canvas, item, y)
        }
        y += 10f

        // 3. Sección Inferior (Observaciones y Totales)
        if (y + 120f > pageHeight - 60f) {
            template.drawFooter(canvas)
            document.finishPage(page)
            pageNumber++
            page = startNewPage(document, pageNumber)
            canvas = page.canvas
            y = 40f
        }
        y = template.drawBottomSection(canvas, quote, totals, y) + 12f

        // 4. Condiciones Comerciales
        y = template.drawConditions(canvas, y) + 16f

        // 5. Firmas
        if (y + 60f > pageHeight - 60f) {
            template.drawFooter(canvas)
            document.finishPage(page)
            pageNumber++
            page = startNewPage(document, pageNumber)
            canvas = page.canvas
            y = 40f
        }
        template.drawSignatures(canvas, y)

        // 6. Pie de página
        template.drawFooter(canvas)
        document.finishPage(page)

        // Guardar archivo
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
}