package com.leaderled.cotizacionesapp.infrastructure.pdf.template

import android.graphics.Canvas
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem

import com.leaderled.cotizacionesapp.domain.services.tax.TaxResult

interface PdfTemplate {
    fun drawHeader(canvas: Canvas, quote: Quote, y: Float): Float
    fun drawDocInfo(canvas: Canvas, quote: Quote, y: Float): Float
    fun drawClientInfo(canvas: Canvas, quote: Quote, y: Float): Float
    fun drawIntroText(canvas: Canvas, y: Float): Float
    fun drawItemsTableHeader(canvas: Canvas, y: Float): Float
    fun drawItemRow(canvas: Canvas, quoteItem: QuoteItem, y: Float): Float
    fun drawBottomSection(canvas: Canvas, quote: Quote, totals: TaxResult, y: Float): Float
    fun drawConditions(canvas: Canvas, quote: Quote, y: Float): Float
    fun drawSignatures(canvas: Canvas, y: Float)
    fun drawFooter(canvas: Canvas)
}