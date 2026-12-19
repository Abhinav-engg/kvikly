package com.abhinav.kvickly.feature.worker.domain

import okhttp3.MultipartBody

data class PreparedProfilePicture(
    val filePart: MultipartBody.Part,
    val sizeBytes: Long,
    val mimeType: String,
)
