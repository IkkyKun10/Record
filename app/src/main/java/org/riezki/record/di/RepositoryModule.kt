package org.riezki.record.di

import org.riezki.record.core.data.repository.SenpressRepositoryImpl
import org.riezki.record.core.domain.repository.SenpressRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * @author riezky maisyar
 */

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSenpressRepository(
        senpressRepositoryImpl: SenpressRepositoryImpl
    ): SenpressRepository

}