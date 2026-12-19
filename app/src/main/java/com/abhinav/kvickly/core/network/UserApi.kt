package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.MeResponseDto
import com.abhinav.kvickly.core.network.dto.UpdateNameRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface UserApi {
    @GET(NetworkConstants.ME_PATH)
    suspend fun getMe(): MeResponseDto

    @POST(NetworkConstants.ME_NAME_PATH)
    suspend fun updateName(@Body request: UpdateNameRequestDto): MeResponseDto
}
