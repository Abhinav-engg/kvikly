package com.abhinav.kvickly.feature.auth

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

internal fun openSupportEmail(
    context: Context,
    subject: String,
): Boolean {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "${AuthConstants.MAILTO_SCHEME}:${AuthConstants.SUPPORT_EMAIL}".toUri()
        putExtra(Intent.EXTRA_SUBJECT, subject)
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    return runCatching {
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
