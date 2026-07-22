package com.leaderled.cotizacionesapp.infrastructure.pdf

import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

class PdfDocumentBuilder(
    private val pageWidth: Int,
    private val pageHeight: Int,
    private val topMargin: Float = 40f,
    private val bottomMargin: Float = 60f
) {
    private val document = PdfDocument()
    private var pageNumber = 1
    private var page = startPage()
    private var canvas = page.canvas
    private var y = topMargin

    private fun startPage(): PdfDocument.Page {
        val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        return document.startPage(info)
    }

    /** Y actual del cursor de dibujo en la página vigente. */
    fun currentY(): Float = y

    /**
     * Garantiza que quede al menos [requiredHeight] de espacio antes del margen
     * inferior. Si no cabe, cierra la página actual (invocando [onPageBreak] para
     * que el llamador dibuje el footer antes del cierre) y abre una nueva.
     * Devuelve true si hubo salto de página, para que el llamador pueda repetir
     * cosas como el encabezado de la tabla en la página nueva.
     */
    fun ensureSpace(requiredHeight: Float, onPageBreak: (Canvas) -> Unit): Boolean {
        if (y + requiredHeight > pageHeight - bottomMargin) {
            newPage(onPageBreak)
            return true
        }
        return false
    }

    /** Fuerza un salto de página, dibujando primero el footer de la página que se cierra. */
    fun newPage(onPageBreak: (Canvas) -> Unit): PdfDocumentBuilder {
        onPageBreak(canvas)
        document.finishPage(page)
        pageNumber++
        page = startPage()
        canvas = page.canvas
        y = topMargin
        return this
    }

    /** Dibuja un bloque que devuelve el nuevo Y (la mayoría de los draw* del template). */
    fun draw(block: (Canvas, Float) -> Float): PdfDocumentBuilder {
        y = block(canvas, y)
        return this
    }

    /** Dibuja un bloque que no mueve el cursor Y (p. ej. firmas, decoraciones). */
    fun drawFixed(block: (Canvas, Float) -> Unit): PdfDocumentBuilder {
        block(canvas, y)
        return this
    }

    /** Desplaza el cursor Y manualmente (equivalente a los "+ 8f" sueltos que había antes). */
    fun offsetY(delta: Float): PdfDocumentBuilder {
        y += delta
        return this
    }

    /** Cierra la última página, dibuja su footer, escribe el archivo y libera el documento. */
    fun build(outputFile: File, footer: (Canvas) -> Unit): File {
        footer(canvas)
        document.finishPage(page)
        FileOutputStream(outputFile).use { output -> document.writeTo(output) }
        document.close()
        return outputFile
    }
}
