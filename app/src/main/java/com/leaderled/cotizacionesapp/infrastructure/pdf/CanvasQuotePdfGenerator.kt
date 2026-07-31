package com.leaderled.cotizacionesapp.infrastructure.pdf

import android.content.Context
import com.leaderled.cotizacionesapp.application.port.out.PdfGenerator
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.services.tax.TaxPipeline
import com.leaderled.cotizacionesapp.infrastructure.di.AppSettings
import com.leaderled.cotizacionesapp.infrastructure.pdf.template.CorporatePdfTemplate
import com.leaderled.cotizacionesapp.infrastructure.pdf.template.MinimalistPdfTemplate
import com.leaderled.cotizacionesapp.infrastructure.pdf.template.ModernPdfTemplate
import com.leaderled.cotizacionesapp.infrastructure.pdf.template.PdfTemplate
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

class CanvasQuotePdfGenerator @Inject constructor(
    @ApplicationContext
    private val context: Context,
    private val settings: AppSettings
) : PdfGenerator {

    private val pageWidth = 612
    private val pageHeight = 792

    override suspend fun generate(quote: Quote): File = withContext(Dispatchers.IO) {
        val totals = TaxPipeline.calculate(
            quote.items,
            quote.taxSettings
        ) // Pipeline
        val template = resolveTemplate()

        val builder = PdfDocumentBuilder(pageWidth, pageHeight)

        builder
            .draw { canvas, y -> template.drawHeader(canvas, quote, y) }
            .draw { canvas, y -> template.drawDocInfo(canvas, quote, y) + 8f }
            .draw { canvas, y -> template.drawClientInfo(canvas, quote, y) + 8f }
            .draw { canvas, y -> template.drawIntroText(canvas, y) }
            .draw { canvas, y -> template.drawItemsTableHeader(canvas, y) }

        for (item in quote.items) {
            val brokePage = builder.ensureSpace(150f) { canvas -> template.drawFooter(canvas) }
            if (brokePage) builder.draw { canvas, y -> template.drawItemsTableHeader(canvas, y) }
            builder.draw { canvas, y -> template.drawItemRow(canvas, item, y) }
        }
        builder.offsetY(10f)

        builder.ensureSpace(120f) { canvas -> template.drawFooter(canvas) }
        builder.draw { canvas, y -> template.drawBottomSection(canvas, quote, totals, y) + 12f }

        builder.draw { canvas, y -> template.drawConditions(canvas, quote, y) + 16f }

        builder.ensureSpace(60f) { canvas -> template.drawFooter(canvas) }
        builder.drawFixed { canvas, y -> template.drawSignatures(canvas, y) }

        val folder = File(context.getExternalFilesDir(null), "pdfs").apply { mkdirs() }
        val file = File(folder, "cotizacion_${quote.number}.pdf")
        builder.build(file) { canvas -> template.drawFooter(canvas) }

        file
    }

    private fun resolveTemplate(): PdfTemplate = when (settings.getSelectedTemplate()) {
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
}