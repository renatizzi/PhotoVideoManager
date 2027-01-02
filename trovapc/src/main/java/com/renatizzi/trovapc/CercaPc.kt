package com.renatizzi.trovapc

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

data class PcTrovato(
    val nome: String,
    val indirizzo: String,
)

object CercaPc {
    fun wifiCollegato(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val rete = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(rete) ?: return false
        return cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun cerca(context: Context): List<PcTrovato> {
        val trovati = ConcurrentHashMap<String, PcTrovato>()
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val lock = wifi.createMulticastLock("trovapc").apply {
            setReferenceCounted(false)
            acquire()
        }
        try {
            cercaAnnunci(context, trovati)
            cercaPorta(context, trovati)
        } finally {
            if (lock.isHeld) lock.release()
        }
        return trovati.values.sortedBy { it.nome.lowercase() }
    }

    private fun cercaAnnunci(context: Context, trovati: ConcurrentHashMap<String, PcTrovato>) {
        val nsd = context.getSystemService(Context.NSD_SERVICE) as NsdManager
        val fine = System.currentTimeMillis() + 6_000
        val listener = object : NsdManager.DiscoveryListener {
            override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) = Unit
            override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) = Unit
            override fun onDiscoveryStarted(serviceType: String?) = Unit
            override fun onDiscoveryStopped(serviceType: String?) = Unit
            override fun onServiceLost(serviceInfo: NsdServiceInfo?) = Unit
            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                nsd.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) = Unit
                    override fun onServiceResolved(risolto: NsdServiceInfo) {
                        val host = risolto.host?.hostAddress ?: return
                        if (!RetePc.isIpv4(host)) return
                        val nome = risolto.serviceName?.ifBlank { host } ?: host
                        trovati[host] = PcTrovato(nome = nome, indirizzo = host)
                    }
                })
            }
        }
        try {
            nsd.discoverServices("_smb._tcp.", NsdManager.PROTOCOL_DNS_SD, listener)
            while (System.currentTimeMillis() < fine) {
                Thread.sleep(200)
            }
        } catch (_: Exception) {
        } finally {
            try {
                nsd.stopServiceDiscovery(listener)
            } catch (_: Exception) {
            }
        }
    }

    private fun cercaPorta(context: Context, trovati: ConcurrentHashMap<String, PcTrovato>) {
        val locale = ipv4Telefono(context) ?: return
        val prefix = prefisso(context) ?: 24
        val host = if (prefix in 24..30) {
            RetePc.hostDaPrefisso(locale, prefix)
        } else {
            RetePc.hostDaPrefisso(locale, 24)
        }
        val pool = Executors.newFixedThreadPool(32)
        try {
            val jobs = host.map { ip ->
                pool.submit {
                    if (portaAperta(ip)) {
                        trovati.putIfAbsent(ip, PcTrovato(nome = ip, indirizzo = ip))
                    }
                }
            }
            jobs.forEach { it.get(3, TimeUnit.SECONDS) }
        } catch (_: Exception) {
        } finally {
            pool.shutdownNow()
        }
    }

    private fun portaAperta(ip: String): Boolean {
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(ip, 445), 220)
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun ipv4Telefono(context: Context): String? {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val link = cm.getLinkProperties(cm.activeNetwork ?: return null) ?: return null
        return link.linkAddresses
            .map { it.address }
            .filterIsInstance<Inet4Address>()
            .mapNotNull { it.hostAddress }
            .firstOrNull { RetePc.isIpv4(it) && !it.startsWith("127.") }
    }

    private fun prefisso(context: Context): Int? {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val link = cm.getLinkProperties(cm.activeNetwork ?: return null) ?: return null
        return link.linkAddresses.firstOrNull { it.address is Inet4Address }?.prefixLength
    }
}
