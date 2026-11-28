package com.yeison.studioapp.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Informa de si el dispositivo tiene conexión a internet (mockup 05 "Sin conexión").
 * Es una interfaz para poder simular "sin red" en los tests.
 */
interface Conectividad {
    /** Emite true/false cada vez que cambia el estado de la red. */
    val hayConexion: Flow<Boolean>
}

/**
 * Implementación real con ConnectivityManager (necesita el permiso ACCESS_NETWORK_STATE).
 *
 * `callbackFlow` convierte el callback de Android en un Flow: se registra al empezar a recogerlo
 * y `awaitClose` lo da de baja cuando nadie lo escucha (sin fugas de memoria).
 */
class ConectividadAndroid(context: Context) : Conectividad {

    private val cm = context.applicationContext.getSystemService(ConnectivityManager::class.java)

    override val hayConexion: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(true) }
            // Con registerDefaultNetworkCallback, onLost = ya no hay red por defecto. No consultamos
            // estadoActual() aquí: en ese instante Android aún puede dar como activa la red perdida.
            // Si entra otra red (p. ej. de wifi a datos), llegará onAvailable con true.
            override fun onLost(network: Network) { trySend(false) }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                trySend(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }
        }
        trySend(estadoActual())                       // valor inicial
        cm.registerDefaultNetworkCallback(callback)   // disponible desde API 24 (nuestro minSdk es 26)
        awaitClose { cm.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()

    private fun estadoActual(): Boolean =
        cm.getNetworkCapabilities(cm.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
}
