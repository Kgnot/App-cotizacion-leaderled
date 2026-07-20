package com.leaderled.cotizacionesapp.infrastructure.di.module

import com.leaderled.cotizacionesapp.application.events.config.DomainEventHandler
import com.leaderled.cotizacionesapp.application.events.config.EventBus
import com.leaderled.cotizacionesapp.application.events.config.LocalEventBus
import com.leaderled.cotizacionesapp.application.events.handlers.UpdateClientStatsHandler
import com.leaderled.cotizacionesapp.application.events.handlers.UpdateProductStatsHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class EventBusModule {

    @Binds
    @Singleton
    abstract fun bindEventBus(impl: LocalEventBus): EventBus

    @Binds
    @IntoSet
    abstract fun bindClientStatsHandler(impl: UpdateClientStatsHandler): DomainEventHandler

    @Binds
    @IntoSet
    abstract fun bindProductStatsHandler(impl: UpdateProductStatsHandler): DomainEventHandler


}