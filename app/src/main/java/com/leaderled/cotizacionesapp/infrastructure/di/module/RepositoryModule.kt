package com.leaderled.cotizacionesapp.infrastructure.di.module

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.PendingVectorRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseClientRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbasePendingVectorRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseProductRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseQuoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: CouchbaseProductRepository): ProductRepository


    @Binds
    @Singleton
    abstract fun bindClientRepository(impl: CouchbaseClientRepository): ClientRepository

    @Binds
    @Singleton
    abstract fun bindQuoteRepository(impl: CouchbaseQuoteRepository): QuoteRepository

    @Binds
    @Singleton
    abstract fun bindPendingVectorRepository(impl: CouchbasePendingVectorRepository): PendingVectorRepository


}