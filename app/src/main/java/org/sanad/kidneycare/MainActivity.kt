
package org.sanad.kidneycare

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import android.util.Base64
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null
    private val fileChooserRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.allowContentAccess = true
        webView.settings.javaScriptCanOpenWindowsAutomatically = false
        webView.settings.setSupportMultipleWindows(false)

        webView.addJavascriptInterface(DownloadBridge(), "SanadAndroid")

        webView.webViewClient = WebViewClient()

        webView.webChromeClient = object : WebChromeClient() {

            override fun onShowFileChooser(
                view: WebView?,
                callback: ValueCallback<Array<Uri>>?,
                params: FileChooserParams?
            ): Boolean {

                fileChooserCallback?.onReceiveValue(null)
                fileChooserCallback = callback

                val intent = params?.createIntent()
                    ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                        type = "*/*"
                        addCategory(Intent.CATEGORY_OPENABLE)
                    }

                return try {
                    startActivityForResult(intent, fileChooserRequest)
                    true
                } catch (_: Exception) {
                    fileChooserCallback = null
                    false
                }
            }
        }

        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == fileChooserRequest) {
            val result =
                if (resultCode == RESULT_OK) {
                    WebChromeClient.FileChooserParams.parseResult(
                        resultCode,
                        data
                    )
                } else {
                    null
                }

            fileChooserCallback?.onReceiveValue(result)
            fileChooserCallback = null
        }
    }

    private inner class DownloadBridge {

        @JavascriptInterface
        fun saveFile(fileName: String, dataUrl: String) {
            try {
                val encoded = dataUrl.substringAfter("base64,", "")

                if (encoded.isBlank()) {
                    throw IllegalArgumentException("بيانات الملف فارغة")
                }

                val bytes = Base64.decode(encoded, Base64.DEFAULT)

                val safeName = fileName
                    .substringAfterLast('/')
                    .substringAfterLast('\\')
                    .take(120)
                    .ifBlank { "Sanad-file" }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                        put(MediaStore.Downloads.MIME_TYPE, mimeFor(safeName))
                        put(
                            MediaStore.Downloads.RELATIVE_PATH,
                            Environment.DIRECTORY_DOWNLOADS + "/Sanad"
                        )
                    }

                    val uri = contentResolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        values
                    ) ?: throw IllegalStateException("تعذر إنشاء الملف")

                    try {
                        val output = contentResolver.openOutputStream(uri)
                            ?: throw IllegalStateException("تعذر فتح الملف")

                        output.use {
                            it.write(bytes)
                            it.flush()
                        }

                    } catch (e: Exception) {
                        contentResolver.delete(uri, null, null)
                        throw e
                    }

                } else {

                    val dir = File(
                        getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                        "Sanad"
                    )

                    if (!dir.exists() && !dir.mkdirs()) {
                        throw IllegalStateException("تعذر إنشاء مجلد Sanad")
                    }

                    FileOutputStream(File(dir, safeName)).use {
                        it.write(bytes)
                        it.flush()
                    }
                }

                runOnUiThread {
                    Toast.makeText(
                        this@MainActivity,
                        "تم حفظ الملف بنجاح في Downloads/Sanad",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                runOnUiThread {
                    Toast.makeText(
                        this@MainActivity,
                        "تعذر حفظ الملف: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun mimeFor(name: String): String {
        return when (name.substringAfterLast('.', "").lowercase()) {
            "xlsx" ->
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "json" -> "application/json"
            "csv" -> "text/csv"
            "pdf" -> "application/pdf"
            else -> "application/octet-stream"
        }
    }

    override fun onDestroy() {
        webView.removeJavascriptInterface("SanadAndroid")
        webView.destroy()
        super.onDestroy()
    }
}
