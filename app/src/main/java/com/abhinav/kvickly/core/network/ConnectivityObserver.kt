package com.abhinav.kvickly.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

@Singleton
class ConnectivityObserver @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val connectivityManager: ConnectivityManager? =
        context.getSystemService(ConnectivityManager::class.java)

    val isOnline: Flow<Boolean> = callbackFlow {
        val manager = connectivityManager
        if (manager == null) {
            trySend(false)
            close()
            return@callbackFlow
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(manager.hasValidatedInternet())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                trySend(networkCapabilities.isValidatedInternet())
            }

            override fun onLost(network: Network) {
                val active = runCatching { manager.activeNetwork }.getOrNull()
                val stillOnline = active != null && active != network && manager.hasValidatedInternet()
                trySend(stillOnline)
            }

            override fun onUnavailable() {
                trySend(false)
            }
        }

        trySend(manager.hasValidatedInternet())

        val registered = try {
            manager.registerDefaultNetworkCallback(callback)
            true
        } catch (_: SecurityException) {
            trySend(false)
            false
        } catch (_: RuntimeException) {
            trySend(false)
            false
        }

        awaitClose {
            if (registered) {
                runCatching { manager.unregisterNetworkCallback(callback) }
            }
        }
    }.distinctUntilChanged()

    fun isCurrentlyOnline(): Boolean = connectivityManager.hasValidatedInternet()
}
