package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.CreateWorkerProfileRequestDto
import com.abhinav.kvickly.core.network.dto.ProfilePictureResponseDto
import com.abhinav.kvickly.core.network.dto.UpdateWorkerProfileRequestDto
import com.abhinav.kvickly.core.network.dto.WorkerProfileResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part

interface WorkerApi {
    @POST(NetworkConstants.WORKER_PROFILE_PATH)
    suspend fun createProfile(
        @Body request: CreateWorkerProfileRequestDto,
    ): WorkerProfileResponseDto

    @Multipart
    @POST(NetworkConstants.WORKER_PROFILE_PICTURE_PATH)
    suspend fun uploadProfilePicture(
        @Part file: MultipartBody.Part,
    ): ProfilePictureResponseDto

    @PATCH(NetworkConstants.WORKER_PROFILE_PATH)
    suspend fun updateProfile(
        @Body request: UpdateWorkerProfileRequestDto,
    ): WorkerProfileResponseDto

    @GET(NetworkConstants.WORKER_PROFILE_PATH)
    suspend fun getProfile(): WorkerProfileResponseDto
}
