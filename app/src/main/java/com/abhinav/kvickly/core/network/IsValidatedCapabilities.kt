package com.abhinav.kvickly.core.network

import android.net.NetworkCapabilities

internal fun NetworkCapabilities?.isValidatedInternet(): Boolean =
    this != null &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
