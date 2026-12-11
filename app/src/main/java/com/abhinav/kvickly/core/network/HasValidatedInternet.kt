package com.abhinav.kvickly.core.network

import android.net.ConnectivityManager

internal fun ConnectivityManager?.hasValidatedInternet(): Boolean {
    val manager = this ?: return false
    val capabilities = try {
        manager.activeNetwork?.let(manager::getNetworkCapabilities)
    } catch (_: SecurityException) {
        null
    }
    return capabilities.isValidatedInternet()
}
