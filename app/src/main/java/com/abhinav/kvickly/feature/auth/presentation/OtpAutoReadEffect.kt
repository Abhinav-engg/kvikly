package com.abhinav.kvickly.feature.auth.presentation

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import kotlinx.coroutines.delay

@Composable
fun OtpAutoReadEffect(
    isActive: Boolean,
    onCodeExtracted: (String) -> Unit,
    sessionKey: Any = Unit,
) {
    val context = LocalContext.current
    val currentOnCodeExtracted by rememberUpdatedState(onCodeExtracted)
    var isTimedOut by remember(isActive, sessionKey) { mutableStateOf(false) }
    val shouldListen = isActive && !isTimedOut
    val currentShouldListen by rememberUpdatedState(shouldListen)

    LaunchedEffect(isActive, sessionKey) {
        if (isActive) {
            isTimedOut = false
            delay(AuthConstants.SMS_CONSENT_TIMEOUT_MS)
            isTimedOut = true
        }
    }

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (!currentShouldListen || result.resultCode != Activity.RESULT_OK) {
            return@rememberLauncherForActivityResult
        }
        val message = result.data?.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE)
        val code = extractOtpCode(message) ?: return@rememberLauncherForActivityResult
        currentOnCodeExtracted(code)
    }

    DisposableEffect(context, shouldListen, sessionKey) {
        if (!shouldListen) {
            return@DisposableEffect onDispose {}
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                if (!currentShouldListen || intent?.action != SmsRetriever.SMS_RETRIEVED_ACTION) {
                    return
                }
                val status = IntentCompat.getParcelableExtra(
                    intent,
                    SmsRetriever.EXTRA_STATUS,
                    Status::class.java,
                )
                if (status?.statusCode != CommonStatusCodes.SUCCESS) {
                    return
                }
                val consentIntent = IntentCompat.getParcelableExtra(
                    intent,
                    SmsRetriever.EXTRA_CONSENT_INTENT,
                    Intent::class.java,
                ) ?: return
                runCatching { consentLauncher.launch(consentIntent) }
            }
        }
        val isRegistered = runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION),
                SmsRetriever.SEND_PERMISSION,
                null,
                ContextCompat.RECEIVER_EXPORTED,
            )
            true
        }.getOrDefault(false)

        if (isRegistered) {
            runCatching { SmsRetriever.getClient(context).startSmsUserConsent(null) }
        }

        onDispose {
            if (isRegistered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }
}
