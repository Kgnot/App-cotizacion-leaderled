package com.leaderled.cotizacionesapp.infrastructure.di.module

import com.leaderled.cotizacionesapp.application.port.out.ImagePort
import com.leaderled.cotizacionesapp.infrastructure.storage.LocalImageStorage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageModule {

    @Binds
    abstract fun bindImageStorage(
        impl: LocalImageStorage
    ): ImagePort
}