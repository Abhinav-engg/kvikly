package com.abhinav.kvickly.core.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthSessionDataStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PendingOtpDataStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SecureAuthDataStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DeviceIdDataStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class LanguageDataStore

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    @Provides
    @Singleton
    @AuthSessionDataStore
    fun provideAuthSessionDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = createPreferencesDataStore(
        context = context,
        name = StorageConstants.AUTH_SESSION_DATASTORE_NAME,
    )

    @Provides
    @Singleton
    @PendingOtpDataStore
    fun providePendingOtpDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = createPreferencesDataStore(
        context = context,
        name = StorageConstants.PENDING_OTP_DATASTORE_NAME,
    )

    @Provides
    @Singleton
    @SecureAuthDataStore
    fun provideSecureAuthDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = createPreferencesDataStore(
        context = context,
        name = StorageConstants.SECURE_AUTH_DATASTORE_NAME,
    )

    @Provides
    @Singleton
    @DeviceIdDataStore
    fun provideDeviceIdDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = createPreferencesDataStore(
        context = context,
        name = StorageConstants.DEVICE_ID_DATASTORE_NAME,
    )

    @Provides
    @Singleton
    @LanguageDataStore
    fun provideLanguageDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = createPreferencesDataStore(
        context = context,
        name = StorageConstants.LANGUAGE_DATASTORE_NAME,
    )
}
