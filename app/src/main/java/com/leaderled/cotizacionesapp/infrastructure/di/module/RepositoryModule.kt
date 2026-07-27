package com.leaderled.cotizacionesapp.infrastructure.di.module

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.CloudSyncRepository
import com.leaderled.cotizacionesapp.application.port.`in`.PendingVectorRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ReceivableRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseClientRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbasePendingVectorRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseProductRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseQuoteRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseReceivableRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.FirebaseCloudSyncRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.sync.SyncingClientRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.sync.SyncingProductRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.sync.SyncingQuoteRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.sync.SyncingReceivableRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    // --- Client ---
    @Binds @Named("local")
    abstract fun bindLocalClientRepository(impl: CouchbaseClientRepository): ClientRepository

    @Binds @Singleton
    abstract fun bindClientRepository(impl: SyncingClientRepository): ClientRepository

    // --- Product ---
    @Binds @Named("local")
    abstract fun bindLocalProductRepository(impl: CouchbaseProductRepository): ProductRepository

    @Binds @Singleton
    abstract fun bindProductRepository(impl: SyncingProductRepository): ProductRepository

    // --- Quote ---
    @Binds @Named("local")
    abstract fun bindLocalQuoteRepository(impl: CouchbaseQuoteRepository): QuoteRepository

    @Binds @Singleton
    abstract fun bindQuoteRepository(impl: SyncingQuoteRepository): QuoteRepository
    // --- Receivable ---
    @Binds @Named("local")
    abstract fun bindLocalReceivableRepository(impl: CouchbaseReceivableRepository): ReceivableRepository

    @Binds @Singleton
    abstract fun bindReceivableRepository(impl: SyncingReceivableRepository): ReceivableRepository

    // --- Pending vector ---
    @Binds @Singleton
    abstract fun bindPendingVectorRepository(impl: CouchbasePendingVectorRepository): PendingVectorRepository
}