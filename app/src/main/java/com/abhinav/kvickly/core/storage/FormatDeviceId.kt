package com.abhinav.kvickly.core.storage

internal fun formatDeviceId(raw: String?): String? =
    raw
        ?.trim()
        ?.takeIf { StorageConstants.DEVICE_ID_REGEX.matches(it) }
