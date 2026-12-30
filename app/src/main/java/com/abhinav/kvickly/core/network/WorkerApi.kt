package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.CompleteVerificationRequestDto
import com.abhinav.kvickly.core.network.dto.CreateWorkerProfileRequestDto
import com.abhinav.kvickly.core.network.dto.InitiateVerificationResponseDto
import com.abhinav.kvickly.core.network.dto.ProfilePictureResponseDto
import com.abhinav.kvickly.core.network.dto.UpdateWorkerProfileRequestDto
import com.abhinav.kvickly.core.network.dto.VerificationStatusResponseDto
import com.abhinav.kvickly.core.network.dto.WorkerProfileResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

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

    @POST(NetworkConstants.WORKER_VERIFICATION_DIGILOCKER_PATH)
    suspend fun initiateDigiLockerVerification(): InitiateVerificationResponseDto

    @POST(NetworkConstants.WORKER_VERIFICATION_COMPLETE_PATH)
    suspend fun completeVerification(
        @Path(NetworkConstants.PATH_PARAM_VERIFICATION_ID) verificationId: String,
        @Body request: CompleteVerificationRequestDto,
    ): VerificationStatusResponseDto

    @GET(NetworkConstants.WORKER_VERIFICATION_LATEST_PATH)
    suspend fun getLatestVerification(): VerificationStatusResponseDto
}
