package com.abhinav.kvickly.feature.auth

import android.content.Context
import android.content.Intent
import android.net.Uri

internal fun openSupportEmail(
    context: Context,
    subject: String,
): Boolean {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.fromParts(
            AuthConstants.MAILTO_SCHEME,
            AuthConstants.SUPPORT_EMAIL,
            null,
        )
        putExtra(Intent.EXTRA_SUBJECT, subject)
    }
    return runCatching {
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
