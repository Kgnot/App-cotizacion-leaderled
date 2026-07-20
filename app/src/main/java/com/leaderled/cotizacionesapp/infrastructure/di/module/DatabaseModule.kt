package com.leaderled.cotizacionesapp.infrastructure.di.module

import android.content.Context
import com.couchbase.lite.Collection
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseDatabaseProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideCouchbaseCollection(@ApplicationContext context: Context): Collection {
        CouchbaseDatabaseProvider.initialize(context)
        return CouchbaseDatabaseProvider.defaultCollection()
    }
}