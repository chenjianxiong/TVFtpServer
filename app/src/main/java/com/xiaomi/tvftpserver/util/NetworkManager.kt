package com.xiaomi.tvftpserver.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.*

/**
 * Utility class for network operations
 */
class NetworkManager(private val context: Context) {

    companion object {
        private const val TAG = "NetworkManager"
    }

    /**
     * Get the device's IP address on the local network
     * @return IP address as string, or null if not available
     */
    fun getLocalIpAddress(): String? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            for (networkInterface in Collections.list(interfaces)) {
                // Skip loopback and inactive interfaces
                if (networkInterface.isLoopback || !networkInterface.isUp) {
                    continue
                }

                val addresses = networkInterface.inetAddresses
                for (address in Collections.list(addresses)) {
                    // We only want IPv4 addresses
                    if (address is Inet4Address && !address.isLoopbackAddress) {
                        val ip = address.hostAddress
                        Log.d(TAG, "Found IP address: $ip on interface ${networkInterface.name}")
                        return ip
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting IP address", e)
        }
        return null
    }

    /**
     * Check if device is connected to a network
     * @return true if connected, false otherwise
     */
    fun isNetworkConnected(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return false
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Get network type (WiFi, Ethernet, etc.)
     * @return network type as string
     */
    fun getNetworkType(): String {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return "None"
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network) ?: return "None"

        return when {
            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WiFi"
            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            else -> "Unknown"
        }
    }

    /**
     * Format IP address with port
     * @param ip IP address
     * @param port Port number
     * @return Formatted string "ip:port"
     */
    fun formatAddress(ip: String?, port: Int): String {
        return if (ip != null) {
            "$ip:$port"
        } else {
            "No network connection"
        }
    }
}
