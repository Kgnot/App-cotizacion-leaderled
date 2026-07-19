package com.leaderled.cotizacionesapp.infrastructure.pdf

import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteCalculator
import java.text.NumberFormat
import java.util.Locale

object QuoteHtmlTemplate {

    private val COLOMBIA_LOCALE: Locale = Locale.Builder()
        .setLanguage("es")
        .setRegion("CO")
        .build()

    private fun formatCurrency(value: Double): String =
        NumberFormat.getCurrencyInstance(COLOMBIA_LOCALE).format(value)

    fun render(quote: Quote): String {
        val totals = QuoteCalculator.calculate(quote)

        val rows = quote.items.joinToString("") { item ->
            """
            <tr>
              <td>${item.quantity}</td>
              <td>${item.description}</td>
              <td>${item.brand}</td>
              <td>${formatCurrency(item.unitPrice)}</td>
              <td>${formatCurrency(item.lineTotal)}</td>
            </tr>
            """.trimIndent()
        }

        return """
        <html><head><meta charset="utf-8"><style>
          body { font-family: Arial, sans-serif; margin: 30px; color: #111; font-size: 12px; }
          .company { color: #1a7a3c; font-weight: bold; font-size: 16px; }
          table { width: 100%; border-collapse: collapse; margin-top: 14px; }
          th, td { border: 1px solid #111; padding: 5px; font-size: 11px; text-align: left; }
          th { background: #1a7a3c; color: #fff; }
          .totals { width: 260px; margin-left: auto; margin-top: 10px; }
          .totals td { border: 1px solid #111; padding: 4px 6px; }
        </style></head><body>
          <div class="company">LEADER LED S.A.S.</div>
          <p>Cotización N°: ${quote.number}</p>
          <p>Cliente: ${quote.client.name}</p>
          <table>
            <thead><tr><th>Cant.</th><th>Descripción</th><th>Marca</th><th>V/Unit</th><th>Total</th></tr></thead>
            <tbody>$rows</tbody>
          </table>
          <table class="totals">
            <tr><td>SUBTOTAL</td><td>${formatCurrency(totals.subtotal)}</td></tr>
            ${
            if (quote.taxSettings.discountApplies) "<tr><td>DESCUENTO</td><td>${
                formatCurrency(
                    totals.discount
                )
            }</td></tr>" else ""
        }
            ${
            if (quote.taxSettings.ivaApplies) "<tr><td>IVA ${quote.taxSettings.ivaPercentage}%</td><td>${
                formatCurrency(
                    totals.iva
                )
            }</td></tr>" else ""
        }
            ${
            if (quote.taxSettings.withholdingApplies) "<tr><td>RTE FTE ${quote.taxSettings.withholdingPercentage}%</td><td>-${
                formatCurrency(
                    totals.withholding
                )
            }</td></tr>" else ""
        }
            <tr><td><strong>TOTAL</strong></td><td><strong>${formatCurrency(totals.total)}</strong></td></tr>
          </table>
          ${if (quote.observations.isNotBlank()) "<p><strong>Observaciones:</strong> ${quote.observations}</p>" else ""}
        </body></html>
        """.trimIndent()
    }
}