package com.abhinav.kvickly.core.storage

internal object StorageConstants {
    const val AUTH_SESSION_DATASTORE_NAME = "auth_session"
    const val PENDING_OTP_DATASTORE_NAME = "pending_otp"
    const val SECURE_AUTH_DATASTORE_NAME = "secure_auth"
    const val DEVICE_ID_DATASTORE_NAME = "device_id"
    const val LANGUAGE_DATASTORE_NAME = "language_preferences"

    const val TINK_KEYSET_NAME = "kvickly_master_keyset"
    const val TINK_KEYSET_PREFS = "kvickly_tink_keyset_prefs"
    const val TINK_MASTER_KEY_ALIAS = "kvickly_master_key"
    const val TINK_KEY_TEMPLATE_AES256_GCM = "AES256_GCM"
    const val ANDROID_KEYSTORE_URI_PREFIX = "android-keystore://"
    const val ANDROID_KEYSTORE_PROVIDER = "AndroidKeyStore"
    const val TINK_MASTER_KEY_URI = "$ANDROID_KEYSTORE_URI_PREFIX$TINK_MASTER_KEY_ALIAS"

    const val KEY_ENCRYPTED_REFRESH_TOKEN = "encrypted_refresh_token"
    const val KEY_DEVICE_ID = "device_id"

    const val DEVICE_ID_MAX_LENGTH = 128
    val DEVICE_ID_REGEX = Regex("^[a-zA-Z0-9_\\-:]{1,$DEVICE_ID_MAX_LENGTH}$")
}
