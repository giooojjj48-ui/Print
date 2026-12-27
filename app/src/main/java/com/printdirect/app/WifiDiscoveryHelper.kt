package com.printdirect.app

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo

class WifiDiscoveryHelper(context: Context) {
    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private var listener: NsdManager.DiscoveryListener? = null

    fun startDiscovery(onFound: (PrinterModel) -> Unit, onError: (String) -> Unit) {
        stopDiscovery()
        listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}
            override fun onServiceFound(service: NsdServiceInfo) {
                nsdManager.resolveService(service, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {}
                    override fun onServiceResolved(info: NsdServiceInfo) {
                        val ip = info.host?.hostAddress ?: return
                        val name = info.serviceName ?: "Wi-Fi Printer"
                        onFound(
                            PrinterModel(
                                id = "wifi-$ip",
                                brand = "Wi-Fi",
                                model = name,
                                type = "Network",
                                color = true,
                                usb = false,
                                wifi = true,
                                protocol = "IPP / mDNS",
                                mode = "wifi",
                                ip = ip
                            )
                        )
                    }
                })
            }
            override fun onServiceLost(service: NsdServiceInfo) {}
            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                onError("Wi-Fi discovery failed ($errorCode)")
            }
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
        }
        nsdManager.discoverServices("_ipp._tcp.", NsdManager.PROTOCOL_DNS_SD, listener)
    }

    fun stopDiscovery() {
        listener?.let {
            try { nsdManager.stopServiceDiscovery(it) } catch (_: Exception) {}
        }
        listener = null
    }
}
