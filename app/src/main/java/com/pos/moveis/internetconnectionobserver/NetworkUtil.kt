package com.pos.moveis.internetconnectionobserver

import android.content.Context
import android.net.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class NetworkUtil(
    private val context: Context
) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE)
                as ConnectivityManager

    enum class Status {
        Available,
        Unavailable,
        Losing,
        Lost
    }

    fun observe(): Flow<Status> = callbackFlow {

        val callback = object : ConnectivityManager.NetworkCallback() {

            override fun onAvailable(network: Network) {
                trySend(Status.Available)
            }

            override fun onUnavailable() {
                trySend(Status.Unavailable)
            }

            override fun onLost(network: Network) {
                trySend(Status.Lost)
            }

            override fun onLosing(
                network: Network,
                maxMsToLive: Int
            ) {
                trySend(Status.Losing)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(
            request,
            callback
        )

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()
}