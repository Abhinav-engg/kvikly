package com.abhinav.kvickly

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abhinav.kvickly.core.designsystem.theme.KvicklyTheme
import com.abhinav.kvickly.feature.auth.presentation.AppStartUiState
import com.abhinav.kvickly.feature.auth.presentation.AppStartViewModel
import com.abhinav.kvickly.feature.worker.verification.VerificationCallbackBus
import com.abhinav.kvickly.feature.worker.verification.parseVerificationCallbackUri
import com.abhinav.kvickly.navigation.KvicklyNavHost
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var verificationCallbackBus: VerificationCallbackBus

    private val appStartViewModel: AppStartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        dispatchVerificationCallback(intent)
        splashScreen.setKeepOnScreenCondition { appStartViewModel.isSplashVisible }
        enableEdgeToEdge()
        setContent {
            KvicklyTheme {
                val startUiState by appStartViewModel.uiState.collectAsStateWithLifecycle()
                val readyState = startUiState as? AppStartUiState.Ready
                if (readyState != null) {
                    KvicklyNavHost(
                        startDestination = readyState.destination,
                        forcedLogoutMessages = appStartViewModel.forcedLogoutMessages,
                        pendingVerificationCallbacks = verificationCallbackBus.pendingCallback,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatchVerificationCallback(intent)
    }

    private fun dispatchVerificationCallback(intent: Intent?) {
        parseVerificationCallbackUri(intent?.data)?.let(verificationCallbackBus::emit)
    }
}
