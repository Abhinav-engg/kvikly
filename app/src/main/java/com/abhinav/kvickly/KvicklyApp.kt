package com.abhinav.kvickly

import android.app.Application
import com.abhinav.kvickly.feature.language.domain.ApplySavedLanguageUseCase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class KvicklyApp : Application() {
    @Inject
    lateinit var applySavedLanguageUseCase: ApplySavedLanguageUseCase

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            applySavedLanguageUseCase()
        }
    }
}
