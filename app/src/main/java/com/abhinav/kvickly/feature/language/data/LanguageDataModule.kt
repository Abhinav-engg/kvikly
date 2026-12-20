package com.abhinav.kvickly.feature.language.data

import com.abhinav.kvickly.feature.language.domain.AppLocaleApplier
import com.abhinav.kvickly.feature.language.domain.LanguageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LanguageDataModule {
    @Binds
    @Singleton
    abstract fun bindLanguageRepository(impl: LanguageRepositoryImpl): LanguageRepository

    @Binds
    @Singleton
    abstract fun bindAppLocaleApplier(impl: AndroidAppLocaleApplier): AppLocaleApplier
}
