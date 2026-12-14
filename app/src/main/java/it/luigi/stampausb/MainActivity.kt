package it.luigi.stampausb

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var output: TextView
    private val actionUsbPermission = "it.luigi.stampausb.USB_PERMISSION"

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == actionUsbPermission) {
                val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                output.text = if (device != null) describe(device, granted) else "Nessun dispositivo USB ricevuto."
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        output = TextView(this).apply { textSize = 16f; setPadding(24, 24, 24, 24) }
        val scan = Button(this).apply {
            text = "Cerca stampante USB"
            setOnClickListener { scan() }
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(scan)
            addView(ScrollView(this@MainActivity).apply { addView(output) })
        }
        setContentView(root)
        registerReceiver(receiver, IntentFilter(actionUsbPermission), RECEIVER_NOT_EXPORTED)
        output.text = "Collega la stampante con cavo USB OTG, accendila, poi premi Cerca stampante USB."
        scan()
    }

    override fun onDestroy() {
        unregisterReceiver(receiver)
        super.onDestroy()
    }

    private fun scan() {
        val manager = getSystemService(UsbManager::class.java)
        val devices = manager.deviceList.values.toList()
        if (devices.isEmpty()) {
            output.text = "Nessun dispositivo USB trovato. Controlla cavo OTG, stampante accesa e permesso USB host del telefono."
            return
        }
        val device = devices.firstOrNull { it.deviceClass == 7 } ?: devices.first()
        if (manager.hasPermission(device)) {
            output.text = describe(device, true)
        } else {
            val pending = PendingIntent.getBroadcast(
                this, 0, Intent(actionUsbPermission).setPackage(packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            manager.requestPermission(device, pending)
            output.text = "Permesso USB richiesto per ${device.deviceName}. Accettalo nella finestra Android."
        }
    }

    private fun describe(device: UsbDevice, granted: Boolean): String {
        val sb = StringBuilder()
        sb.appendLine("A15 Diagnostica USB")
        sb.appendLine("Permesso: ${if (granted) "concesso" else "non concesso"}")
        sb.appendLine("Nome dispositivo: ${device.deviceName}")
        sb.appendLine("Produttore: ${device.manufacturerName ?: "non dichiarato"}")
        sb.appendLine("Prodotto: ${device.productName ?: "non dichiarato"}")
        sb.appendLine("VID: 0x${device.vendorId.toString(16).uppercase().padStart(4, '0')} (${device.vendorId})")
        sb.appendLine("PID: 0x${device.productId.toString(16).uppercase().padStart(4, '0')} (${device.productId})")
        sb.appendLine("Classe dispositivo: ${device.deviceClass}, sottoclasse ${device.deviceSubclass}, protocollo ${device.deviceProtocol}")
        sb.appendLine("Interfacce: ${device.interfaceCount}")
        for (i in 0 until device.interfaceCount) {
            val intf = device.getInterface(i)
            sb.appendLine("- Interfaccia $i: classe ${intf.interfaceClass}, sottoclasse ${intf.interfaceSubclass}, protocollo ${intf.interfaceProtocol}, endpoint ${intf.endpointCount}")
            for (e in 0 until intf.endpointCount) {
                val ep = intf.getEndpoint(e)
                sb.appendLine("  endpoint $e: indirizzo ${ep.address}, direzione ${ep.direction}, tipo ${ep.type}, max packet ${ep.maxPacketSize}")
            }
        }
        sb.appendLine()
        sb.appendLine("Invia uno screenshot di questa schermata per stabilire linguaggio e prossimo passo di stampa.")
        return sb.toString()
    }
}
