package com.leaderled.cotizacionesapp.infrastructure.di

import android.util.Log
import com.leaderled.cotizacionesapp.application.events.config.DomainEventHandler
import com.leaderled.cotizacionesapp.application.events.config.EventBus
import com.leaderled.cotizacionesapp.infrastructure.di.shared.AppScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.filter

@Singleton
class EventBusInitializer @Inject constructor(
    private val eventBus: EventBus,
    private val handlers: Set<@JvmSuppressWildcards DomainEventHandler>,
    @AppScope private val scope: CoroutineScope,
) {
    fun start() {
        scope.launch {
            eventBus.events().collect { event ->
                handlers.filter { it.canHandle(event) }.forEach { handler ->
                    try {
                        handler.handle(event)
                    } catch (e: Exception) {
                        Log.e("EventBus", "Error handling event ${event.eventId}", e)
                    }
                }
            }
        }
    }
}