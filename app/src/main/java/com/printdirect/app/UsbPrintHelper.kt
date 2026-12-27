package com.printdirect.app

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build

object UsbPrintHelper {
    const val ACTION_USB_PERMISSION = "com.printdirect.app.USB_PERMISSION"

    fun findConnectedPrinters(context: Context): List<UsbDevice> {
        val mgr = context.getSystemService(Context.USB_SERVICE) as UsbManager
        return mgr.deviceList.values.filter { isPrinterLike(it) }.ifEmpty {
            mgr.deviceList.values.toList()
        }
    }

    private fun isPrinterLike(dev: UsbDevice): Boolean {
        if (dev.deviceClass == UsbConstants.USB_CLASS_PRINTER) return true
        for (i in 0 until dev.interfaceCount) {
            if (dev.getInterface(i).interfaceClass == UsbConstants.USB_CLASS_PRINTER) return true
        }
        return dev.vendorId in setOf(1193, 1008, 1208, 1273, 1256)
    }

    fun requestPermission(context: Context, device: UsbDevice) {
        val mgr = context.getSystemService(Context.USB_SERVICE) as UsbManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_MUTABLE
        } else 0
        val pi = PendingIntent.getBroadcast(context, 0, Intent(ACTION_USB_PERMISSION), flags)
        mgr.requestPermission(device, pi)
    }

    fun sendRawText(context: Context, device: UsbDevice, text: String): Boolean {
        val mgr = context.getSystemService(Context.USB_SERVICE) as UsbManager
        if (!mgr.hasPermission(device)) return false
        for (i in 0 until device.interfaceCount) {
            val intf = device.getInterface(i)
            for (e in 0 until intf.endpointCount) {
                val ep = intf.getEndpoint(e)
                if (ep.type == UsbConstants.USB_ENDPOINT_XFER_BULK &&
                    ep.direction == UsbConstants.USB_DIR_OUT
                ) {
                    val conn = mgr.openDevice(device) ?: return false
                    return try {
                        conn.claimInterface(intf, true)
                        val bytes = (text + "


").toByteArray(Charsets.UTF_8)
                        val sent = conn.bulkTransfer(ep, bytes, bytes.size, 4000)
                        conn.releaseInterface(intf)
                        conn.close()
                        sent >= 0
                    } catch (ex: Exception) {
                        conn.close()
                        false
                    }
                }
            }
        }
        return false
    }
}
