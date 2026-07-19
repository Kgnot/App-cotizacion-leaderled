package com.leaderled.cotizacionesapp.infrastructure.pdf

import android.app.Activity
import android.graphics.pdf.PdfDocument
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil
import com.leaderled.cotizacionesapp.application.port.out.PdfGenerator
import com.leaderled.cotizacionesapp.domain.model.Quote


/**
 * Concrete adapter for the PdfGenerator port. Renders the WebView content
 * onto one or more PdfDocument pages via Canvas — sized to US Letter,
 * splitting into additional pages whenever the content overflows one page.
 */
class WebViewPdfGenerator(private val activity: Activity) : PdfGenerator {

    companion object {
        private const val TAG = "WebViewPdfGenerator"
        private const val SCREEN_DPI = 96
        private const val PDF_DPI = 72
        private val SCALE = PDF_DPI / SCREEN_DPI.toFloat()

        private const val PAGE_WIDTH_PX = 816
        private const val PAGE_HEIGHT_PX = 1056
        private val PAGE_WIDTH_PT = (PAGE_WIDTH_PX * SCALE).toInt()
        private val PAGE_HEIGHT_PT = (PAGE_HEIGHT_PX * SCALE).toInt()
    }

    override fun generate(quote: Quote, onReady: (File) -> Unit) {
        val rootView = activity.window.decorView as ViewGroup
        val webView = WebView(activity)

        // Attach off-screen but real: 1x1 size, positioned way outside the
        // visible area, so the system still lays it out and lets it render.
        val params = ViewGroup.LayoutParams(PAGE_WIDTH_PX, 1)
        webView.layoutParams = params
        webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        webView.translationX = -10000f
        rootView.addView(webView)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                view.postDelayed({
                    try {
                        renderToPdf(view, quote, onReady)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to render PDF for quote ${quote.number}", e)
                    } finally {
                        rootView.removeView(webView)
                    }
                }, 300)
            }

            @Deprecated("Deprecated in Java")
            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                Log.e(TAG, "WebView load error: $description")
            }
        }

        webView.loadDataWithBaseURL(null, QuoteHtmlTemplate.render(quote), "text/html", "UTF-8", null)
    }

    private fun renderToPdf(webView: WebView, quote: Quote, onReady: (File) -> Unit) {
        webView.measure(
            View.MeasureSpec.makeMeasureSpec(PAGE_WIDTH_PX, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val contentHeightPx = webView.measuredHeight.coerceAtLeast(1)
        webView.layout(0, 0, PAGE_WIDTH_PX, contentHeightPx)

        Log.d(TAG, "Measured content height: $contentHeightPx px")

        val pageCount = ceil(contentHeightPx.toDouble() / PAGE_HEIGHT_PX).toInt().coerceAtLeast(1)
        val document = PdfDocument()

        for (pageIndex in 0 until pageCount) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, pageIndex + 1).create()
            val page = document.startPage(pageInfo)

            page.canvas.save()
            page.canvas.scale(SCALE, SCALE)
            page.canvas.translate(0f, -(pageIndex * PAGE_HEIGHT_PX).toFloat())
            webView.draw(page.canvas)
            page.canvas.restore()

            document.finishPage(page)
        }

        val folder = File(activity.getExternalFilesDir(null), "pdfs").apply { mkdirs() }
        val file = File(folder, "cotizacion_${quote.number}.pdf")
        FileOutputStream(file).use { output -> document.writeTo(output) }
        document.close()

        Log.d(TAG, "PDF written to: ${file.absolutePath}")
        onReady(file)
    }
}