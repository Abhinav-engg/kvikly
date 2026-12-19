package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshOkHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshAuthApi

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            redactHeader(NetworkConstants.HEADER_AUTHORIZATION)
            redactHeader(NetworkConstants.HEADER_COOKIE)
            redactHeader(NetworkConstants.HEADER_SET_COOKIE)
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.HEADERS
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

    @Provides
    @Singleton
    @RefreshOkHttpClient
    fun provideRefreshOkHttpClient(
        refreshTokenCookieJar: RefreshTokenCookieJar,
        authInterceptor: AuthInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient = createOkHttpClientBuilder(
        refreshTokenCookieJar = refreshTokenCookieJar,
        authInterceptor = authInterceptor,
        loggingInterceptor = loggingInterceptor,
    ).build()

    @Provides
    @Singleton
    fun provideOkHttpClient(
        refreshTokenCookieJar: RefreshTokenCookieJar,
        authInterceptor: AuthInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient = createOkHttpClientBuilder(
        refreshTokenCookieJar = refreshTokenCookieJar,
        authInterceptor = authInterceptor,
        loggingInterceptor = loggingInterceptor,
    )
        .authenticator(tokenAuthenticator)
        .build()

    @Provides
    @Singleton
    @RefreshRetrofit
    fun provideRefreshRetrofit(
        @RefreshOkHttpClient okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit = createRetrofit(okHttpClient = okHttpClient, json = json)

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit = createRetrofit(okHttpClient = okHttpClient, json = json)

    @Provides
    @Singleton
    @RefreshAuthApi
    fun provideRefreshAuthApi(
        @RefreshRetrofit retrofit: Retrofit,
    ): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideAuthApi(
        retrofit: Retrofit,
    ): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideUserApi(
        retrofit: Retrofit,
    ): UserApi = retrofit.create(UserApi::class.java)

    @Provides
    @Singleton
    fun provideWorkerApi(
        retrofit: Retrofit,
    ): WorkerApi = retrofit.create(WorkerApi::class.java)
}
