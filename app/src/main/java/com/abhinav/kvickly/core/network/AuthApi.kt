package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.AuthResponseDto
import com.abhinav.kvickly.core.network.dto.OtpRequestDto
import com.abhinav.kvickly.core.network.dto.VerifyRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST(NetworkConstants.REQUEST_OTP_PATH)
    suspend fun requestOtp(@Body request: OtpRequestDto)

    @POST(NetworkConstants.VERIFY_OTP_PATH)
    suspend fun verifyOtp(@Body request: VerifyRequestDto): AuthResponseDto

    @POST(NetworkConstants.REFRESH_TOKEN_PATH)
    suspend fun refresh(): AuthResponseDto

    @POST(NetworkConstants.LOGOUT_PATH)
    suspend fun logout()

    @POST(NetworkConstants.LOGOUT_ALL_PATH)
    suspend fun logoutAll()
}
