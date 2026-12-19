package com.abhinav.kvickly.feature.worker.data

import com.abhinav.kvickly.feature.worker.domain.ProfilePicturePreparer
import com.abhinav.kvickly.feature.worker.domain.WorkerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkerDataModule {
    @Binds
    @Singleton
    abstract fun bindWorkerRepository(impl: WorkerRepositoryImpl): WorkerRepository

    @Binds
    @Singleton
    abstract fun bindProfilePicturePreparer(
        impl: ContentResolverProfilePicturePreparer,
    ): ProfilePicturePreparer
}
