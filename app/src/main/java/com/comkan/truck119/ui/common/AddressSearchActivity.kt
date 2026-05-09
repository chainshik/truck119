package com.comkan.truck119.ui.common

import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class AddressSearchActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        webView.addJavascriptInterface(AddressBridge(), "Android")

        webView.loadUrl("https://kan000.mycafe24.com/truck119_server_2604/public/address_search.html")
    }

    inner class AddressBridge {
        @JavascriptInterface
        fun processDATA(address: String) {
            runOnUiThread {
                intent.putExtra("address", address)
                setResult(Activity.RESULT_OK, intent)
                finish()
            }
        }
    }
}