package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.util.Log
import com.couchbase.lite.DataSource
import com.couchbase.lite.Expression
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.infrastructure.persitence.mapper.QuoteDocumentMapper
import com.couchbase.lite.Collection
import com.couchbase.lite.Meta
import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import com.leaderled.cotizacionesapp.application.services.CosineSimilarity
import com.leaderled.cotizacionesapp.domain.model.stats.MonthlyTrend
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

class CouchbaseQuoteRepository @Inject constructor(
    private val collection: Collection,
    val embeddingProvider: EmbeddingProvider
) : QuoteRepository {

    override fun save(quote: Quote) {
        try {
            collection.save(QuoteDocumentMapper.toDocument(quote))
            Log.d("CouchbaseQuoteRepository", "Cotización guardada: ${quote.id}")
        } catch (e: Exception) {
            Log.e("CouchbaseQuoteRepository", "Failed to save quote ${quote.id}", e)
            throw e
        }
    }

    override fun findAll(): List<Quote> {
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(
                Expression.property("tipo")
                    .equalTo(Expression.string(QuoteDocumentMapper.documentType()))
            )

        return query.execute().allResults()
            .mapNotNull { row ->
                // Extraer el ID real del documento
                val docId = row.getString("id")
                val fields = row.getDictionary(collection.name)?.toMap()?.toMutableMap()

                if (docId != null && fields != null) {
                    // Inyectar el ID en el mapa para que el mapper lo encuentre
                    fields["id"] = docId
                    QuoteDocumentMapper.toDomain(fields)
                } else {
                    null
                }
            }
            .sortedByDescending { it.issuedAt }
    }

    override fun countAll(): Int {
        val query = QueryBuilder
            .select(SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(
                Expression.property("tipo")
                    .equalTo(Expression.string(QuoteDocumentMapper.documentType()))
            )

        return query.execute().allResults().size
    }

    override fun findByClientId(clientId: String): List<Quote> {
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(
                Expression.property("tipo")
                    .equalTo(Expression.string(QuoteDocumentMapper.documentType()))
                    .and(
                        Expression.property("cliente.id")
                            .equalTo(Expression.string(clientId))
                    )
            )

        return query.execute().allResults()
            .mapNotNull { row ->
                val docId = row.getString("id")
                val fields = row.getDictionary(collection.name)?.toMap()?.toMutableMap()

                if (docId != null && fields != null) {
                    fields["id"] = docId
                    QuoteDocumentMapper.toDomain(fields)
                } else {
                    null
                }
            }
            .sortedByDescending { it.issuedAt }
    }

    override fun delete(id: String) {
        try {
            val document = collection.getDocument(id) ?: return
            collection.delete(document)
            Log.d("CouchbaseQuoteRepository", "Cotización eliminada: $id")
        } catch (e: Exception) {
            Log.e("CouchbaseQuoteRepository", "Error eliminando cotización $id", e)
            throw e
        }
    }

    override fun searchByClient(query: String): List<Quote> =
        findAll()
            .filter {
                it.client.name.contains(query, ignoreCase = true)
            }
            .sortedByDescending { it.issuedAt }

    override fun findById(id: String): Quote {
        val document = collection.getDocument(id)
            ?: throw NoSuchElementException("No existe una cotización con id: $id")

        val fields = document.toMap().toMutableMap()
        fields["id"] = document.id

        return QuoteDocumentMapper.toDomain(fields)
            ?: throw IllegalStateException("No fue posible convertir el documento $id a Quote")
    }

    override suspend fun searchQuotesSemantic(query: String): List<Quote> {
        // 1. Convertimos la búsqueda del usuario en un vector (embedding)
        val queryEmbedding = embeddingProvider.embed(query)

        if (queryEmbedding.isEmpty()) return emptyList()

        // 2. Traemos todas las cotizaciones que TENGAN embedding
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(
                Expression.property("tipo").equalTo(Expression.string("cotizacion"))
                    .and(Expression.property("embedding")) // Solo las que tienen IA
            )

        val results = query.execute().allResults()

        return results.asSequence().mapNotNull { row ->
            val fields = row.getDictionary(collection.name)?.toMap()?.toMutableMap()
                ?: return@mapNotNull null
            fields["id"] = row.getString("id")

            val quote = QuoteDocumentMapper.toDomain(fields) ?: return@mapNotNull null

            // Calculamos qué tan parecidos son (Similitud del Coseno)
            val similarity = CosineSimilarity.calculate(queryEmbedding, quote.embedding)

            Pair(quote, similarity) // Devolvemos un par temporal
        }
            .filter { it.second > 0.7 } // Umbral de similitud (ajustable)
            .sortedByDescending { it.second } // Ordenamos por los más parecidos
            .take(5) // Tomamos el Top 5
            .map { it.first }.toList() // Devolvemos solo la cotización
    }

    override fun getMonthlyTrend(months: Int): List<MonthlyTrend> {
        val calendar = Calendar.getInstance()

        // Fecha de inicio: hace N meses, primer día
        calendar.add(Calendar.MONTH, -months + 1)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startDate = calendar.timeInMillis

        // Traer todas las cotizaciones en el rango
        val quotesInRange = findAll().filter { it.issuedAt >= startDate }

        // Agrupar por año-mes
        val grouped = quotesInRange.groupBy { quote ->
            calendar.timeInMillis = quote.issuedAt
            "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH)}"
        }

        // Construir la lista, incluyendo meses sin cotizaciones
        val monthFormat = SimpleDateFormat("MMM", Locale("es", "CO"))
        val result = mutableListOf<MonthlyTrend>()

        calendar.timeInMillis = startDate
        for (i in 0 until months) {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val key = "$year-$month"
            val monthLabel = monthFormat.format(calendar.time).replaceFirstChar { it.uppercase() }
            val yearMonth = String.format(Locale.US, "%d-%02d", year, month + 1)
            val quotesInMonth = grouped[key].orEmpty()

            result.add(MonthlyTrend(
                monthLabel = monthLabel,
                yearMonth = yearMonth,
                quoteCount = quotesInMonth.size,
                revenue = quotesInMonth.sumOf { it.total },
            ))

            calendar.add(Calendar.MONTH, 1)
        }

        return result
    }
}