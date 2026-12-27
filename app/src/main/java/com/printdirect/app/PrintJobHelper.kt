package com.printdirect.app

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.FileInputStream
import java.io.FileOutputStream

object PrintJobHelper {

    fun buildAttributes(paper: String, color: String, orientation: String): PrintAttributes {
        val media = when (paper) {
            "A3" -> PrintAttributes.MediaSize.ISO_A3
            "A5" -> PrintAttributes.MediaSize.ISO_A5
            "Letter" -> PrintAttributes.MediaSize.NA_LETTER
            "Legal" -> PrintAttributes.MediaSize.NA_LEGAL
            else -> PrintAttributes.MediaSize.ISO_A4
        }
        val finalMedia = if (orientation == "Landscape") media.asLandscape() else media.asPortrait()
        val colorMode = if (color == "Black & White") {
            PrintAttributes.COLOR_MODE_MONOCHROME
        } else {
            PrintAttributes.COLOR_MODE_COLOR
        }
        return PrintAttributes.Builder()
            .setMediaSize(finalMedia)
            .setColorMode(colorMode)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
    }

    fun printText(context: Context, title: String, body: String, attrs: PrintAttributes) {
        val webView = WebView(context)
        val html = """
            <html><body style="font-family:sans-serif;padding:24px;">
            <h2>${escape(title)}</h2><hr/>
            <pre style="white-space:pre-wrap;font-size:14px;">${escape(body)}</pre>
            </body></html>
        """.trimIndent()
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val mgr = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val adapter = view.createPrintDocumentAdapter(title.ifBlank { "PrintDirect" })
                mgr.print(title.ifBlank { "PrintDirect" }, adapter, attrs)
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    fun printPdfUri(context: Context, uri: Uri, name: String, attrs: PrintAttributes) {
        val mgr = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        mgr.print(name, adapter, attrs)
    }

    fun printBitmap(context: Context, title: String, bitmap: Bitmap, attrs: PrintAttributes) {
        val webView = WebView(context)
        val baos = java.io.ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
        val b64 = android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.NO_WRAP)
        val html = "<html><body style='margin:0;text-align:center;'><img src='data:image/png;base64,$b64' style='max-width:100%;height:auto;'/></body></html>"
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val mgr = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                mgr.print(title, view.createPrintDocumentAdapter(title), attrs)
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escape(s: String) = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}
