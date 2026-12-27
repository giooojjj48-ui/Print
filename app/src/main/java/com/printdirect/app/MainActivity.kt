package com.printdirect.app

import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.printdirect.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var wifiHelper: WifiDiscoveryHelper

    private var activePrinter: PrinterModel? = null
    private var activeUsbDevice: UsbDevice? = null

    private var selectedImageBitmap: Bitmap? = null
    private var selectedPdfUri: Uri? = null
    private var selectedDocName: String = "Sample Preview"

    private var copies: Int = 1
    private var paperSize: String = "A4"
    private var colorMode: String = "Color"
    private var orientation: String = "Portrait"

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@registerForActivityResult
        selectedPdfUri = null
        selectedImageBitmap = loadBitmap(uri)
        selectedDocName = uri.lastPathSegment ?: "Photo"
        binding.tvPreviewTitle.text = selectedDocName
        binding.ivPreviewImage.setImageBitmap(selectedImageBitmap)
        binding.ivPreviewImage.visibility = View.VISIBLE
        binding.tvPreviewBody.visibility = View.GONE
    }

    private val pickDoc = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@registerForActivityResult
        selectedImageBitmap = null
        selectedPdfUri = uri
        selectedDocName = uri.lastPathSegment ?: "Document.pdf"
        binding.ivPreviewImage.visibility = View.GONE
        binding.tvPreviewBody.visibility = View.VISIBLE
        binding.tvPreviewTitle.text = selectedDocName
        binding.tvPreviewBody.text = "Document selected and ready to print.\nTap PRINT below to send to your printer."
    }

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    val dev = getUsbDevice(intent) ?: return
                    handleUsbAttached(dev)
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    activeUsbDevice = null
                    if (activePrinter?.mode == "usb") {
                        activePrinter = null
                        updatePrinterUI()
                    }
                    Toast.makeText(context, "USB cable disconnected", Toast.LENGTH_SHORT).show()
                }
                UsbPrintHelper.ACTION_USB_PERMISSION -> {
                    val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                    val dev = getUsbDevice(intent)
                    if (granted && dev != null) {
                        handleUsbAttached(dev)
                    } else {
                        Toast.makeText(context, "USB permission denied", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        wifiHelper = WifiDiscoveryHelper(this)

        val filter = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
            addAction(UsbPrintHelper.ACTION_USB_PERMISSION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(usbReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(usbReceiver, filter)
        }

        binding.btnTopPrinter.setOnClickListener { openPrintersDialog() }
        binding.stripPrinterArea.setOnClickListener { openPrintersDialog() }
        binding.btnUsbDetect.setOnClickListener { scanUsbNow() }
        binding.btnPickPhoto.setOnClickListener { pickImage.launch("image/*") }
        binding.btnPickDoc.setOnClickListener { pickDoc.launch(arrayOf("application/pdf", "text/plain")) }
        binding.btnTextNote.setOnClickListener { openTextDialog() }
        binding.btnOptions.setOnClickListener { openOptionsDialog() }
        binding.btnPrint.setOnClickListener { runPrint() }

        // Check if app was launched by plugging in a USB cable
        handleLaunchIntent(intent)
        updatePrinterUI()
        updateMetaText()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        if (intent?.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) {
            getUsbDevice(intent)?.let { handleUsbAttached(it) }
        }
    }

    @Suppress("DEPRECATION")
    private fun getUsbDevice(intent: Intent): UsbDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
        } else {
            intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
        }
    }

    private fun scanUsbNow() {
        val devs = UsbPrintHelper.findConnectedPrinters(this)
        if (devs.isEmpty()) {
            Toast.makeText(this, "No USB printer detected. Check OTG cable & printer power.", Toast.LENGTH_LONG).show()
            return
        }
        val dev = devs.first()
        val mgr = getSystemService(Context.USB_SERVICE) as UsbManager
        if (!mgr.hasPermission(dev)) {
            UsbPrintHelper.requestPermission(this, dev)
        } else {
            handleUsbAttached(dev)
        }
    }

    private fun handleUsbAttached(dev: UsbDevice) {
        activeUsbDevice = dev
        val mfg = dev.manufacturerName ?: "USB"
        val prod = dev.productName ?: "Printer (${dev.vendorId}:${dev.productId})"
        val matched = PrinterDatabase.matchUsbDevice(mfg, prod)
        activePrinter = matched?.copy(mode = "usb") ?: PrinterModel(
            id = "usb-${dev.vendorId}-${dev.productId}",
            brand = mfg,
            model = prod,
            type = "USB Printer",
            color = true,
            usb = true,
            wifi = false,
            protocol = "USB Direct / OTG",
            mode = "usb"
        )
        updatePrinterUI()
        Toast.makeText(this, "USB Connected: ${activePrinter?.fullName}", Toast.LENGTH_SHORT).show()
    }

    private fun updatePrinterUI() {
        val p = activePrinter
        if (p == null) {
            binding.topStatusDot.setBackgroundResource(R.drawable.dot_warn)
            binding.tvTopPrinter.text = "Select Printer"
            binding.tvStripTitle.text = "No printer connected"
            binding.tvStripSub.text = "Plug in USB cable or tap Select Printer"
        } else {
            binding.topStatusDot.setBackgroundResource(R.drawable.dot_ok)
            binding.tvTopPrinter.text = p.fullName
            binding.tvStripTitle.text = p.fullName
            val modeTxt = if (p.mode == "wifi") "Wi-Fi" else "USB Cable"
            binding.tvStripSub.text = "$modeTxt • ${p.protocol}" + if (p.ip.isNotBlank()) " • ${p.ip}" else ""
        }
    }

    private fun updateMetaText() {
        binding.btnOptions.text = "Options ($copies • $paperSize)"
        binding.tvPreviewMeta.text = "$paperSize • $orientation • $colorMode • Copies: $copies"
    }

    private fun openPrintersDialog() {
        val dialog = Dialog(this, android.R.style.Theme_Light_NoTitleBar_Fullscreen)
        dialog.setContentView(R.layout.dialog_printers)
        dialog.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)

        val tvName = dialog.findViewById<TextView>(R.id.tvDetailName)
        val tvInfo = dialog.findViewById<TextView>(R.id.tvDetailInfo)
        val etSearch = dialog.findViewById<EditText>(R.id.etSearchPrinter)
        val rv = dialog.findViewById<RecyclerView>(R.id.rvPrinters)
        val btnClose = dialog.findViewById<Button>(R.id.btnClosePrinters)
        val btnUsb = dialog.findViewById<Button>(R.id.btnScanUsbModal)
        val btnWifi = dialog.findViewById<Button>(R.id.btnScanWifiModal)

        fun refreshDetail() {
            val p = activePrinter
            if (p == null) {
                tvName.text = "No Printer Selected"
                tvInfo.text = "Plug in USB cable or choose a model below."
            } else {
                tvName.text = p.fullName
                tvInfo.text = "${p.type} • ${if (p.mode == "wifi") "Wi-Fi" else "USB Cable"} • ${p.protocol}"
            }
        }

        val dynamicList = PrinterDatabase.catalog.toMutableList()
        val adapter = PrinterAdapter(dynamicList) { model, mode ->
            activePrinter = model.copy(mode = mode)
            updatePrinterUI()
            refreshDetail()
            Toast.makeText(this, "Selected: ${model.fullName} (${mode.uppercase()})", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {
                val q = (s ?: "").toString().trim().lowercase()
                adapter.update(dynamicList.filter {
                    q.isEmpty() || "${it.brand} ${it.model} ${it.protocol}".lowercase().contains(q)
                })
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnUsb.setOnClickListener {
            scanUsbNow()
            refreshDetail()
        }

        btnWifi.setOnClickListener {
            Toast.makeText(this, "Scanning Wi-Fi printers...", Toast.LENGTH_SHORT).show()
            wifiHelper.startDiscovery(
                onFound = { found ->
                    runOnUiThread {
                        if (dynamicList.none { it.ip == found.ip }) {
                            dynamicList.add(0, found)
                            adapter.update(dynamicList)
                        }
                    }
                },
                onError = { err ->
                    runOnUiThread { Toast.makeText(this, err, Toast.LENGTH_SHORT).show() }
                }
            )
        }

        btnClose.setOnClickListener {
            wifiHelper.stopDiscovery()
            dialog.dismiss()
        }
        dialog.setOnDismissListener { wifiHelper.stopDiscovery() }

        refreshDetail()
        dialog.show()
    }

    private fun openTextDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 0)
        }
        val etTitle = EditText(this).apply { hint = "Title (optional)" }
        val etBody = EditText(this).apply {
            hint = "Write text or receipt..."
            minLines = 4
        }
        box.addView(etTitle)
        box.addView(etBody)

        AlertDialog.Builder(this)
            .setTitle("Text / Note")
            .setView(box)
            .setPositiveButton("Use for Print") { _, _ ->
                selectedImageBitmap = null
                selectedPdfUri = null
                val t = etTitle.text.toString().ifBlank { "Text Note" }
                val b = etBody.text.toString()
                selectedDocName = t
                binding.ivPreviewImage.visibility = View.GONE
                binding.tvPreviewBody.visibility = View.VISIBLE
                binding.tvPreviewTitle.text = t
                binding.tvPreviewBody.text = b
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openOptionsDialog() {
        val v = layoutInflater.inflate(R.layout.dialog_options, null)
        val etCopies = v.findViewById<EditText>(R.id.etCopies)
        val spPaper = v.findViewById<Spinner>(R.id.spPaper)
        val spColor = v.findViewById<Spinner>(R.id.spColor)
        val spOrient = v.findViewById<Spinner>(R.id.spOrientation)

        val papers = listOf("A4", "A3", "A5", "Letter", "Legal")
        val colors = listOf("Color", "Black & White")
        val orients = listOf("Portrait", "Landscape")

        spPaper.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, papers)
        spColor.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, colors)
        spOrient.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, orients)

        etCopies.setText(copies.toString())
        spPaper.setSelection(papers.indexOf(paperSize).coerceAtLeast(0))
        spColor.setSelection(colors.indexOf(colorMode).coerceAtLeast(0))
        spOrient.setSelection(orients.indexOf(orientation).coerceAtLeast(0))

        AlertDialog.Builder(this)
            .setView(v)
            .setPositiveButton("Apply") { _, _ ->
                copies = etCopies.text.toString().toIntOrNull()?.coerceIn(1, 99) ?: 1
                paperSize = papers[spPaper.selectedItemPosition]
                colorMode = colors[spColor.selectedItemPosition]
                orientation = orients[spOrient.selectedItemPosition]
                updateMetaText()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun runPrint() {
        val attrs = PrintJobHelper.buildAttributes(paperSize, colorMode, orientation)
        when {
            selectedPdfUri != null -> PrintJobHelper.printPdfUri(this, selectedPdfUri!!, selectedDocName, attrs)
            selectedImageBitmap != null -> PrintJobHelper.printBitmap(this, selectedDocName, selectedImageBitmap!!, attrs)
            else -> {
                val text = binding.tvPreviewBody.text.toString()
                if (activeUsbDevice != null && activePrinter?.type == "Thermal") {
                    val ok = UsbPrintHelper.sendRawText(this, activeUsbDevice!!, text)
                    if (ok) {
                        Toast.makeText(this, "Sent directly over USB!", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
                PrintJobHelper.printText(this, binding.tvPreviewTitle.text.toString(), text, attrs)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun loadBitmap(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri))
            } else {
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            }
        } catch (_: Exception) {
            null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        wifiHelper.stopDiscovery()
        try { unregisterReceiver(usbReceiver) } catch (_: Exception) {}
    }
}
