package com.bkassistant.scannerapp.documents

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityWebviewBinding
import com.bkassistant.scannerapp.utils.barcode.DriverLicense


class WebviewActivity : BaseActivity() {

    lateinit var webviewBinding: ActivityWebviewBinding
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null

    val filePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val results = result.data?.let { WebChromeClient.FileChooserParams.parseResult(result.resultCode, it) }
                Log.e("checkResult", ": "+results )
                fileUploadCallback?.onReceiveValue(results)
            }
            else{
                fileUploadCallback?.onReceiveValue(null)
            }
            fileUploadCallback = null
        }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webviewBinding = ActivityWebviewBinding.inflate(layoutInflater)
        setContentView(webviewBinding.root)

        val title = intent.getStringExtra("title")
        webviewBinding.titleName.text = title

        webviewBinding.back.setOnClickListener {
            finish()
        }

        // Enable JavaScript and file access in the WebView
        webviewBinding.webView.settings.javaScriptEnabled = true
        webviewBinding.webView.settings.allowFileAccess = true
        webviewBinding.webView.settings.domStorageEnabled = true


        // Enable file upload from the WebView
        webviewBinding.webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileUploadCallback = filePathCallback ?: return false
                val intent = fileChooserParams?.createIntent()
                filePickerLauncher.launch(intent!!)
                return true
            }
        }


        webviewBinding.webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                view?.loadUrl(url!!)
                return true
            }
        }

        val stringUrl = intent.getStringExtra("url")
        webviewBinding.webView.loadUrl(stringUrl!!)
    }

//    private fun openFile(code: Int) {
//        val i = Intent(Intent.ACTION_GET_CONTENT)
//        i.setType("*/*")
//        startActivityForResult(intent, CODE)
//    }
}