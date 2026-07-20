package com.leaderled.cotizacionesapp.application.events.handlers

import android.util.Log
import com.leaderled.cotizacionesapp.application.events.config.DomainEvent
import com.leaderled.cotizacionesapp.application.events.config.DomainEventHandler
import com.leaderled.cotizacionesapp.application.events.payloads.QuoteCreatedEvent
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import javax.inject.Inject

class UpdateProductStatsHandler @Inject constructor(
    private val productRepository: ProductRepository
) : DomainEventHandler {


    override fun canHandle(event: DomainEvent): Boolean {
        return event is QuoteCreatedEvent
    }

    override suspend fun handle(event: DomainEvent) {
        if (event is QuoteCreatedEvent) {
            event.itemsDescriptions.forEach { p ->
                val product = this.productRepository.findByExactDescription(p.description.trim())
                if (product != null) {
                    this.productRepository.registerQuotation(product.id, p.unitPrice)
                    Log.i(this.javaClass.name, "Producto actualizado ${product.id}")
                }
            }
        }
    }
}