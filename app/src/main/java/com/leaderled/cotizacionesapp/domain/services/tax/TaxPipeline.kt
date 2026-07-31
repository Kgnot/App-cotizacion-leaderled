package com.leaderled.cotizacionesapp.domain.services.tax

import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.TaxSettings

enum class Operation {
    ADD,
    SUBTRACT
}

data class TaxLine(
    val label: String, // "Descuento", "IVA", "Retención", "ICA"
    val rateLabel: String, // "10%" "11.04 x 1000" "2.5%" "19%"
    val amount: Double,
    val operation: Operation
)

data class TaxResult(
    val subtotal: Double,
    val baseAfterDiscount: Double,
    val taxLines: List<TaxLine>,
    val grandTotal: Double
) {}

// contexto
class TaxContext(
    val subtotal: Double,
    var baseAfterDiscount: Double = subtotal,
    var runningTotal: Double = subtotal,
    val taxLines: MutableList<TaxLine> = mutableListOf()
)

// interfaz del paso

interface TaxStep {
    fun apply(ctx: TaxContext)
}

// pasos concretos
class DiscountStep(
    private val applies: Boolean,
    private val percentage: Double,
) : TaxStep {
    override fun apply(ctx: TaxContext) {
        if (!applies || percentage == 0.0) return
        val amount = ctx.subtotal * (percentage / 100.0)
        ctx.baseAfterDiscount = ctx.subtotal - amount
        ctx.runningTotal = ctx.baseAfterDiscount
        ctx.taxLines += TaxLine("Descuento", "$percentage%", amount, Operation.SUBTRACT)
    }
}

class IvaStep(
    private val applies: Boolean,
    private val percentage: Double,
) : TaxStep {
    override fun apply(ctx: TaxContext) {
        if (!applies || percentage == 0.0) return
        val amount = ctx.baseAfterDiscount * (percentage / 100.0)
        ctx.runningTotal += amount
        ctx.taxLines += TaxLine("IVA", "$percentage%", amount, Operation.ADD)
    }
}

class WithholdingStep(
    private val applies: Boolean,
    private val percentage: Double,
) : TaxStep {
    override fun apply(ctx: TaxContext) {
        if (!applies || percentage == 0.0) return
        val amount = ctx.baseAfterDiscount * (percentage / 100.0)
        ctx.runningTotal -= amount
        ctx.taxLines += TaxLine("Rte Fuente", "$percentage%", amount, Operation.SUBTRACT)
    }
}

class IcaStep(
    private val applies: Boolean,
    private val ratePerThousand: Double,
) : TaxStep {
    override fun apply(ctx: TaxContext) {
        if (!applies || ratePerThousand == 0.0) return
        val amount = ctx.baseAfterDiscount * (ratePerThousand / 1000.0)
        ctx.runningTotal -= amount
        ctx.taxLines += TaxLine("ICA", "${ratePerThousand}x1000", amount, Operation.SUBTRACT)
    }
}

// Pipeline
object TaxPipeline {

    fun calculate(subtotal: Double, taxSettings: TaxSettings): TaxResult {
        val steps = buildSteps(taxSettings)
        val context = TaxContext(subtotal = subtotal)
        steps.forEach { it.apply(context) }
        return TaxResult(
            subtotal = context.subtotal,
            baseAfterDiscount = context.baseAfterDiscount,
            taxLines = context.taxLines.toList(),
            grandTotal = context.runningTotal,
        )
    }

    fun calculate(items: List<QuoteItem>, taxSettings: TaxSettings): TaxResult =
        calculate(items.sumOf { it.lineTotal }, taxSettings)

    private fun buildSteps(taxSettings: TaxSettings): List<TaxStep> = listOf(
        //El orden importa: primero descuento → modifica la base
        DiscountStep(taxSettings.discountApplies, taxSettings.discountValue),
        IvaStep(taxSettings.ivaApplies, taxSettings.ivaPercentage),
        WithholdingStep(taxSettings.withholdingApplies, taxSettings.withholdingPercentage),
        IcaStep(taxSettings.icaApplies, taxSettings.icaRatePerThousand),
        //Agregar un impuesto nuevo = crear XStep + agregarlo aquí
    )
}