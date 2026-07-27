package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.CloudSyncRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ReceivableRepository
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.domain.model.ReceivableItem
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import com.leaderled.cotizacionesapp.domain.services.QuoteConditions
import javax.inject.Inject

class PullFromCloudUseCase @Inject constructor(
    private val cloudSyncRepository: CloudSyncRepository,
    private val clientRepository: ClientRepository,
    private val productRepository: ProductRepository,
    private val quoteRepository: QuoteRepository,
    private val receivableRepository: ReceivableRepository
) {
    suspend operator fun invoke() {
        try {
            // 1. CLIENTES
            val cloudClients = cloudSyncRepository.fetchClients()
            cloudClients.forEach { map ->
                val client = Client(
                    id = map["id"] as? String ?: return@forEach,
                    name = map["nombre"] as? String ?: "",
                    contactPerson = map["atencion"] as? String ?: "",
                    email = map["email"] as? String ?: "",
                    taxId = map["nit"] as? String ?: "",
                    phone = map["telefono"] as? String ?: "",
                    address = map["direccion"] as? String ?: "",
                    city = map["ciudad"] as? String ?: "",
                    photoUrl = map["fotoUrl"] as? String ?: "",
                    totalQuotes = (map["totalCotizaciones"] as? Number)?.toInt() ?: 0,
                    approvedQuotes = (map["cotizacionesAprobadas"] as? Number)?.toInt() ?: 0,
                    totalRevenue = (map["ingresosTotales"] as? Number)?.toDouble() ?: 0.0
                )
                clientRepository.save(client)
            }

            // 2. PRODUCTOS
            val cloudProducts = cloudSyncRepository.fetchProducts()
            cloudProducts.forEach { map ->
                val product = Product(
                    id = map["id"] as? String ?: return@forEach,
                    description = map["descripcion"] as? String ?: "",
                    brand = map["marca"] as? String ?: "",
                    photoUrl = map["fotoUrl"] as? String ?: "",
                    timesQuoted = (map["vecesCotizado"] as? Number)?.toInt() ?: 0,
                    averagePrice = (map["precioMedio"] as? Number)?.toDouble() ?: 0.0
                    // Embeddings e historial se omiten en la nube para ahorrar datos.
                )
                productRepository.save(product)
            }

            // 3. COTIZACIONES
            val cloudQuotes = cloudSyncRepository.fetchQuotes()
            cloudQuotes.forEach { map ->
                val clientMap = map["cliente"] as? Map<*, *> ?: return@forEach
                val client = Client(
                    id = clientMap["id"] as? String ?: "",
                    name = clientMap["nombre"] as? String ?: "",
                    contactPerson = clientMap["atencion"] as? String ?: "",
                    email = clientMap["email"] as? String ?: "",
                    taxId = clientMap["nit"] as? String ?: "",
                    phone = clientMap["telefono"] as? String ?: "",
                    address = clientMap["direccion"] as? String ?: "",
                    city = clientMap["ciudad"] as? String ?: "",
                    photoUrl = clientMap["fotoUrl"] as? String ?: "",
                    totalQuotes = (clientMap["totalCotizaciones"] as? Number)?.toInt() ?: 0,
                    approvedQuotes = (clientMap["cotizacionesAprobadas"] as? Number)?.toInt() ?: 0
                )

                val itemsList = (map["items"] as? List<Map<String, Any?>>).orEmpty().map { itemMap ->
                    QuoteItem(
                        description = itemMap["descripcion"] as? String ?: "",
                        brand = itemMap["marca"] as? String ?: "",
                        quantity = (itemMap["cantidad"] as? Number)?.toInt() ?: 0,
                        unitPrice = (itemMap["valorUnitario"] as? Number)?.toDouble() ?: 0.0
                    )
                }

                val taxSettings = TaxSettings(
                    discountApplies = map["aplicaDescuento"] as? Boolean ?: false,
                    discountValue = (map["valorDescuento"] as? Number)?.toDouble() ?: 0.0,
                    ivaApplies = map["aplicaIva"] as? Boolean ?: true,
                    ivaPercentage = (map["porcentajeIva"] as? Number)?.toDouble() ?: 19.0,
                    withholdingApplies = map["aplicaRteFte"] as? Boolean ?: false,
                    withholdingPercentage = (map["porcentajeRteFte"] as? Number)?.toDouble() ?: 2.5
                )

                val conditions = QuoteConditions(
                    paymentConditions = map["condicionesPago"] as? String ?: "",
                    offerValidity = map["validezOferta"] as? String ?: "",
                    deliveryTime = map["tiempoEntrega"] as? String ?: ""
                )

                val status = when (map["estado"] as? String) {
                    "DRAFT" -> QuoteStatus.DRAFT
                    "APPROVED" -> QuoteStatus.APPROVED
                    "CANCELLED" -> QuoteStatus.CANCELLED
                    else -> QuoteStatus.FINAL
                }

                val quote = Quote(
                    id = map["id"] as? String ?: return@forEach,
                    number = map["numero"] as? String ?: "",
                    issuedAt = (map["fecha"] as? Number)?.toLong() ?: 0L,
                    client = client,
                    items = itemsList,
                    observations = map["observaciones"] as? String ?: "",
                    taxSettings = taxSettings,
                    conditions = conditions,
                    status = status,
                    embedding = emptyList(), // Se omite el embedding en la nube
                    total = (map["total"] as? Number)?.toDouble() ?: 0.0
                )
                quoteRepository.save(quote)
            }

            // 4. CUENTAS POR COBRAR
            val cloudReceivables = cloudSyncRepository.fetchReceivables()
            cloudReceivables.forEach { map ->
                val itemsList = (map["items"] as? List<*>)?.mapNotNull {
                    val itemMap = it as? Map<*, *> ?: return@mapNotNull null
                    ReceivableItem(
                        description = itemMap["description"] as? String ?: "",
                        amount = (itemMap["amount"] as? Number)?.toDouble() ?: 0.0
                    )
                } ?: emptyList()

                val receivable = Receivable(
                    id = map["id"] as? String ?: return@forEach,
                    clientId = map["clientId"] as? String ?: "",
                    clientName = map["clientName"] as? String ?: "",
                    items = itemsList,
                    totalAmount = (map["totalAmount"] as? Number)?.toDouble() ?: 0.0,
                    amountPaid = (map["amountPaid"] as? Number)?.toDouble() ?: 0.0,
                    issueDate = (map["issueDate"] as? Number)?.toLong() ?: 0L,
                    dueDate = (map["dueDate"] as? Number)?.toLong() ?: 0L,
                    photoUrl = map["photoUrl"] as? String ?: ""
                )
                receivableRepository.save(receivable)
            }

        } catch (e: Exception) {
            // Si no hay internet, simplemente no hacemos nada y la app usa el Couchbase local
            e.printStackTrace()
        }
    }
}