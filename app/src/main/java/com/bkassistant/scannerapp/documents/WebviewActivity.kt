package com.bkassistant.scannerapp.documents

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityWebviewBinding


class WebviewActivity : BaseActivity() {

    lateinit var webviewBinding: ActivityWebviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webviewBinding = ActivityWebviewBinding.inflate(layoutInflater)
        setContentView(webviewBinding.root)

        val title = intent.getStringExtra("title")
        webviewBinding.titleName.text = title

        webviewBinding.back.setOnClickListener {
            finish()
        }

        webviewBinding.webView.settings.setJavaScriptEnabled(true)

        webviewBinding.webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                view?.loadUrl(url!!)
                return true
            }
        }

        val stringUrl = intent.getStringExtra("url")
        webviewBinding.webView.loadUrl(stringUrl!!)
    }
}