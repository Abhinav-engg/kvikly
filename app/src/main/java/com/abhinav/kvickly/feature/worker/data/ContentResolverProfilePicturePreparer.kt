package com.abhinav.kvickly.feature.worker.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.PreparedProfilePicture
import com.abhinav.kvickly.feature.worker.domain.ProfilePicturePreparer
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@Singleton
class ContentResolverProfilePicturePreparer @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ProfilePicturePreparer {
    override suspend fun prepare(uriString: String): WorkerResult<PreparedProfilePicture> =
        withContext(Dispatchers.IO) {
            val uri = runCatching { Uri.parse(uriString) }.getOrNull()
                ?: return@withContext WorkerResult.Failure(WorkerError.FileReadError())
            val resolver = context.contentResolver
            val mimeType = try {
                resolver.getType(uri)?.trim()?.lowercase()
            } catch (_: SecurityException) {
                return@withContext WorkerResult.Failure(WorkerError.FileReadError())
            }
            if (mimeType == null || mimeType !in WorkerConstants.ALLOWED_IMAGE_MIME_TYPES) {
                return@withContext WorkerResult.Failure(WorkerError.InvalidFileType())
            }
            try {
                val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext WorkerResult.Failure(WorkerError.FileReadError())
                if (rawBytes.isEmpty()) {
                    return@withContext WorkerResult.Failure(WorkerError.EmptyFile())
                }
                val bitmap = decodeScaledBitmap(rawBytes, mimeType)
                    ?: return@withContext WorkerResult.Failure(WorkerError.FileReadError())
                val compressed = compressBitmap(bitmap, mimeType)
                    ?: return@withContext WorkerResult.Failure(WorkerError.FileTooLarge())
                val (bytes, finalMime) = compressed
                if (bytes.isEmpty()) {
                    return@withContext WorkerResult.Failure(WorkerError.EmptyFile())
                }
                val part = MultipartBody.Part.createFormData(
                    WorkerConstants.MULTIPART_FILE_PART_NAME,
                    fileNameForMime(finalMime),
                    bytes.toRequestBody(finalMime.toMediaType()),
                )
                WorkerResult.Success(
                    PreparedProfilePicture(
                        filePart = part,
                        sizeBytes = bytes.size.toLong(),
                        mimeType = finalMime,
                    ),
                )
            } catch (_: SecurityException) {
                WorkerResult.Failure(WorkerError.FileReadError())
            } catch (_: IOException) {
                WorkerResult.Failure(WorkerError.FileReadError())
            } catch (_: OutOfMemoryError) {
                WorkerResult.Failure(WorkerError.FileTooLarge())
            }
        }

    private fun decodeScaledBitmap(rawBytes: ByteArray, mimeType: String): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        if (bounds.outWidth <= WorkerConstants.MIN_DIMENSION || bounds.outHeight <= WorkerConstants.MIN_DIMENSION) {
            return null
        }
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                width = bounds.outWidth,
                height = bounds.outHeight,
                maxDimension = WorkerConstants.MAX_PROFILE_PICTURE_DIMENSION,
            )
        }
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions) ?: return null
        val rotated = if (mimeType == WorkerConstants.MIME_JPEG) applyExifOrientation(decoded, rawBytes) else decoded
        return scaleToMaxDimension(rotated, WorkerConstants.MAX_PROFILE_PICTURE_DIMENSION)
    }

    private fun applyExifOrientation(bitmap: Bitmap, rawBytes: ByteArray): Bitmap {
        val orientation = runCatching {
            rawBytes.inputStream().use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(WorkerConstants.ROTATE_90)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(WorkerConstants.ROTATE_180)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(WorkerConstants.ROTATE_270)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(WorkerConstants.FLIP_SCALE, WorkerConstants.NORMAL_SCALE)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(WorkerConstants.NORMAL_SCALE, WorkerConstants.FLIP_SCALE)
            else -> return bitmap
        }
        val transformed = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (transformed != bitmap) bitmap.recycle()
        return transformed
    }

    private fun scaleToMaxDimension(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / largest.toFloat()
        val targetWidth = (bitmap.width * ratio).toInt().coerceAtLeast(WorkerConstants.MIN_SAMPLE_SIZE)
        val targetHeight = (bitmap.height * ratio).toInt().coerceAtLeast(WorkerConstants.MIN_SAMPLE_SIZE)
        val scaled = Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
        if (scaled != bitmap) bitmap.recycle()
        return scaled
    }

    private fun compressBitmap(bitmap: Bitmap, mimeType: String): Pair<ByteArray, String>? =
        try {
            if (mimeType == WorkerConstants.MIME_PNG) {
                val pngBytes = encodeBitmap(bitmap, Bitmap.CompressFormat.PNG, WorkerConstants.PNG_COMPRESSION_QUALITY)
                if (pngBytes.size <= WorkerConstants.MAX_PROFILE_PICTURE_BYTES) {
                    pngBytes to WorkerConstants.MIME_PNG
                } else {
                    compressLossy(bitmap, Bitmap.CompressFormat.JPEG, WorkerConstants.MIME_JPEG)
                }
            } else {
                val format = compressFormatForMime(mimeType)
                compressLossy(bitmap, format, mimeType)
            }
        } finally {
            bitmap.recycle()
        }

    private fun compressLossy(
        bitmap: Bitmap,
        format: Bitmap.CompressFormat,
        mimeType: String,
    ): Pair<ByteArray, String>? {
        var quality = WorkerConstants.INITIAL_COMPRESSION_QUALITY
        while (quality >= WorkerConstants.MIN_COMPRESSION_QUALITY) {
            val bytes = encodeBitmap(bitmap, format, quality)
            if (bytes.size <= WorkerConstants.MAX_PROFILE_PICTURE_BYTES) {
                return bytes to mimeType
            }
            quality -= WorkerConstants.COMPRESSION_QUALITY_STEP
        }
        return null
    }

    private fun encodeBitmap(
        bitmap: Bitmap,
        format: Bitmap.CompressFormat,
        quality: Int,
    ): ByteArray =
        ByteArrayOutputStream().use { stream ->
            bitmap.compress(format, quality, stream)
            stream.toByteArray()
        }

    private fun compressFormatForMime(mimeType: String): Bitmap.CompressFormat =
        when (mimeType) {
            WorkerConstants.MIME_WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            else -> Bitmap.CompressFormat.JPEG
        }

    private fun fileNameForMime(mimeType: String): String =
        when (mimeType) {
            WorkerConstants.MIME_PNG -> WorkerConstants.PROFILE_PICTURE_FILE_NAME_PNG
            WorkerConstants.MIME_WEBP -> WorkerConstants.PROFILE_PICTURE_FILE_NAME_WEBP
            else -> WorkerConstants.PROFILE_PICTURE_FILE_NAME_JPEG
        }
}
