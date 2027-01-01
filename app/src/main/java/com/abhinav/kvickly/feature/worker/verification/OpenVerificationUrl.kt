package com.abhinav.kvickly.feature.worker.verification

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

internal fun openVerificationUrl(context: Context, url: String): Boolean {
    val parsedUri = runCatching { url.toUri() }.getOrNull() ?: return false
    val intent = Intent(Intent.ACTION_VIEW, parsedUri).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
