package com.leaderled.cotizacionesapp.infrastructure.pdf

import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteCalculator
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

object QuoteHtmlTemplate {

    private val COLOMBIA_LOCALE: Locale = Locale.Builder()
        .setLanguage("es")
        .setRegion("CO")
        .build()

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("es", "CO"))

    private fun formatCurrency(value: Double): String =
        NumberFormat.getCurrencyInstance(COLOMBIA_LOCALE).format(value)

    // El logo ahora se pasa como un String en Base64
    fun render(quote: Quote, logoBase64: String): String {
        val totals = QuoteCalculator.calculate(quote)
        val date = dateFormat.format(quote.issuedAt)

        val rows = quote.items.joinToString("") { item ->
            """
            <tr>
              <td class="center">${item.quantity}</td>
              <td>${item.description}</td>
              <td>${item.brand}</td>
              <td class="right">${formatCurrency(item.unitPrice)}</td>
              <td class="right">${formatCurrency(item.lineTotal)}</td>
            </tr>
            """.trimIndent()
        }

        // Lógica para mostrar filas vacías y que la tabla se vea bien si hay pocos items
        val emptyRowsCount = if (quote.items.size < 10) (10 - quote.items.size) else 2
        val emptyRows = (1..emptyRowsCount).joinToString("") {
            "<tr><td>&nbsp;</td><td></td><td></td><td></td><td></td></tr>"
        }

        return """
        <html>
        <head>
        <meta charset="utf-8">
        <style>
          body { font-family: Arial, sans-serif; margin: 30px; color: #111; font-size: 11px; }
          
          /* HEADER */
          .header { display: flex; justify-content: space-between; margin-bottom: 10px; }
          .header-left { display: flex; gap: 15px; align-items: flex-start; }
          .logo { width: 80px; height: auto; }
          .company-name { color: #1a7a3c; font-weight: bold; font-size: 16px; margin-bottom: 4px; }
          .company-data { font-size: 10px; line-height: 1.4; }
          .header-right { text-align: right; font-size: 10px; }
          .slogan { font-style: italic; margin-bottom: 8px; color: #333; }
          
          /* DOC INFO TABLE */
          .doc-info { width: 100%; border-collapse: collapse; margin-bottom: 15px; font-size: 11px; }
          .doc-info td { border: 1px solid #000; padding: 4px 8px; }
          .doc-info .label { font-weight: bold; background: #f0f0f0; width: 120px; }
          
          /* CLIENT TABLE */
          .client-table { width: 100%; border-collapse: collapse; margin-bottom: 15px; font-size: 11px; }
          .client-table td { border: 1px solid #000; padding: 4px 8px; }
          .client-table .label { font-weight: bold; background: #f0f0f0; width: 100px; font-size: 10px;}
          
          /* INTRO */
          .intro { margin: 15px 0; font-style: italic; }
          
          /* PRODUCTS TABLE */
          .products { width: 100%; border-collapse: collapse; margin-bottom: 15px; }
          .products th, .products td { border: 1px solid #000; padding: 6px; font-size: 10px; }
          .products th { background: #1a7a3c; color: #fff; text-align: center; }
          .center { text-align: center; }
          .right { text-align: right; }
          
          /* BOTTOM SECTION (Obs & Totals) */
          .bottom-section { display: flex; gap: 20px; margin-bottom: 20px; }
          .observations { flex: 1; border: 1px solid #000; padding: 8px; min-height: 80px; }
          .obs-title { font-weight: bold; margin-bottom: 5px; }
          .financials { flex: 1; }
          .totals-table { width: 100%; border-collapse: collapse; font-size: 11px; }
          .totals-table td { border: 1px solid #000; padding: 5px 8px; }
          .totals-table .label { font-weight: bold; }
          .total-row { background: #e8f5e9; font-weight: bold; font-size: 13px; }
          
          /* CONDITIONS & SIGNATURES */
          .conditions-table { width: 100%; border-collapse: collapse; margin-bottom: 30px; font-size: 11px; }
          .conditions-table td { padding: 4px 8px; border: 1px solid #000; }
          .conditions-table .label { font-weight: bold; background: #f0f0f0; width: 180px; }
          
          .signatures { display: flex; justify-content: space-between; margin-top: 40px; margin-bottom: 30px; text-align: center; }
          .signature-box { width: 45%; }
          .signature-line { border-top: 1px solid #000; margin-top: 50px; padding-top: 5px; font-size: 10px; }
          
          /* FOOTER */
          .footer { background: #1a7a3c; color: #fff; padding: 10px 20px; text-align: center; font-size: 10px; position: absolute; bottom: 0; left: 0; right: 0; }
          .footer-slogan { font-style: italic; margin-top: 4px; }
          
          @page { margin: 0; size: A4; } /* Para que el footer llegue a los bordes al imprimir */
        </style>
        </head>
        <body>
          
          <!-- HEADER -->
          <div class="header">
            <div class="header-left">
              <img src="data:image/png;base64,$logoBase64" class="logo" alt="Logo" />
              <div>
                <div class="company-name">LEADER LED S.A.S.</div>
                <div class="company-data">
                  NIT: 901.xxx.xxx-x<br>
                  Tel: (601) xxx xxxx / 3xx xxx xxxx<br>
                  Bogotá - Colombia
                </div>
              </div>
            </div>
            <div class="header-right">
              <div class="slogan">"Dale LUZ y la oscuridad desaparecerá sola"</div>
              <div>
                Dir: Cra xx #xx-xx<br>
                Web: www.leaderled.com<br>
                Email: info@leaderled.com
              </div>
            </div>
          </div>
          
          <!-- DOC INFO -->
          <table class="doc-info">
            <tr><td class="label">COTIZACION</td><td>${quote.number}</td><td class="label">FECHA</td><td>${date}</td></tr>
          </table>

          <!-- CLIENT INFO -->
          <table class="client-table">
            <tr>
              <td class="label">EMPRESA</td><td>${quote.client.name}</td>
              <td class="label">ATENCION</td><td>${quote.client.contactPerson}</td>
              <td class="label">E-MAIL</td><td>${quote.client.email}</td>
            </tr>
            <tr>
              <td class="label">NIT</td><td>${quote.client.taxId}</td>
              <td class="label">TELEFONO</td><td>${quote.client.phone}</td>
              <td class="label">CIUDAD</td><td>${quote.client.city}</td>
            </tr>
          </table>

          <!-- INTRO -->
          <p class="intro">A continuación presentamos nuestra oferta de material eléctrico.</p>

          <!-- PRODUCTS TABLE -->
          <table class="products">
            <thead>
              <tr>
                <th width="10%">CANTIDAD</th>
                <th width="45%">DESCRIPCION</th>
                <th width="15%">MARCA</th>
                <th width="15%">V/ UNITARIO</th>
                <th width="15%">TOTAL</th>
              </tr>
            </thead>
            <tbody>
              $rows
              $emptyRows
            </tbody>
          </table>

          <!-- OBS & TOTALS -->
          <div class="bottom-section">
            <div class="observations">
              <div class="obs-title">OBSERVACIONES</div>
              ${if (quote.observations.isNotBlank()) quote.observations else "&nbsp;"}
            </div>
            <div class="financials">
              <table class="totals-table">
                <tr><td class="label">SUBTOTAL</td><td class="right">${formatCurrency(totals.subtotal)}</td></tr>
                ${
            if (quote.taxSettings.discountApplies) "<tr><td class=\"label\">DESCUENTO ${quote.taxSettings.discountValue}%</td><td class=\"right\">${formatCurrency(totals.discount)}</td></tr>" else ""
        }
                ${
            if (quote.taxSettings.ivaApplies) "<tr><td class=\"label\">IVA ${quote.taxSettings.ivaPercentage}%</td><td class=\"right\">${formatCurrency(totals.iva)}</td></tr>" else ""
        }
                ${
            if (quote.taxSettings.withholdingApplies) "<tr><td class=\"label\">RTE FTE ${quote.taxSettings.withholdingPercentage}%</td><td class=\"right\">-${formatCurrency(totals.withholding)}</td></tr>" else ""
        }
                <tr class="total-row"><td>TOTAL</td><td class="right">${formatCurrency(totals.total)}</td></tr>
              </table>
            </div>
          </div>

          <!-- CONDITIONS -->
          <table class="conditions-table">
            <tr><td class="label">Condiciones de pago</td><td>Crédito 30 días</td></tr>
            <tr><td class="label">Validez de la oferta</td><td>15 días</td></tr>
            <tr><td class="label">Tiempo de entrega</td><td>Inmediata</td></tr>
          </table>

          <!-- SIGNATURES -->
          <div class="signatures">
            <div class="signature-box">
              <strong>VENDEDOR</strong>
              <div class="signature-line">
                Nombre Asesor<br>Cargo<br>Cel: 3xx xxx xxxx<br>Email
              </div>
            </div>
            <div class="signature-box">
              <strong>CLIENTE</strong>
              <div class="signature-line">
                Aceptación cliente
              </div>
            </div>
          </div>

          <!-- FOOTER -->
          <div class="footer">
            LEADER LED S.A.S. | NIT: 901.xxx.xxx-x | Dir: Cra xx #xx-xx | Bogotá<br>
            <div class="footer-slogan">"Dale LUZ y la oscuridad desaparecerá sola"</div>
          </div>

        </body>
        </html>
        """.trimIndent()
    }
}