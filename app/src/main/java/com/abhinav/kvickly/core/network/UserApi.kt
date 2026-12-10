package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.MeResponseDto
import retrofit2.http.GET

interface UserApi {
    @GET(NetworkConstants.ME_PATH)
    suspend fun getMe(): MeResponseDto
}
