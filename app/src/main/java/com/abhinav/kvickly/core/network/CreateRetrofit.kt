package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

internal fun createRetrofit(
    okHttpClient: OkHttpClient,
    json: Json,
): Retrofit = Retrofit.Builder()
    .baseUrl(BuildConfig.BASE_URL)
    .client(okHttpClient)
    .addConverterFactory(
        json.asConverterFactory(NetworkConstants.MEDIA_TYPE_JSON.toMediaType()),
    )
    .build()
