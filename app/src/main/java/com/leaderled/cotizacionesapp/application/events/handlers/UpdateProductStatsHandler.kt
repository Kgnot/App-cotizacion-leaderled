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
                try {
                    // limpiamos el texto
                    val cleanDesc = p.description.trim()
                    val product = productRepository.findByExactDescription(cleanDesc)

                    if (product != null) {
                        productRepository.registerQuotation(product.id, p.unitPrice)
                        Log.i("ProductStatsHandler", "Producto actualizado: ${product.description}")
                    } else {
                        Log.w("ProductStatsHandler", "NO SE ENCONTRÓ el producto: $cleanDesc")
                    }
                } catch (e: Exception) {
                    Log.e("ProductStatsHandler", "Error al actualizar producto ${p.description}", e)
                }
            }
        }
    }
}