package com.bkassistant.scannerapp

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.view.isVisible
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentQuestionnaireBinding
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.FileUtils
import com.bkassistant.scannerapp.utils.SharedData


class QuestionnaireFragment : BaseFragment() {
    private var mUploadMessage: ValueCallback<Array<Uri>>? = null
    val FILE_CHOOSER_RESULT_CODE: Int = 101

    private val vb by lazy {
        FragmentQuestionnaireBinding.inflate(layoutInflater)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return vb.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        vb.webView.apply {
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true

            val baseUrl = SharedData.getString(ConstantUtils.WEBVIEW_LINK) ?: ""

            if (baseUrl != "") {
                loadUrl(baseUrl)
            } else {
                vb.tvWebviewFailText.isVisible = true
                vb.webView.isVisible = false
            }

            vb.webView.setWebChromeClient(object : WebChromeClient() {
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    mUploadMessage = filePathCallback;

                    val i = Intent(Intent.ACTION_GET_CONTENT)
                    i.addCategory(Intent.CATEGORY_OPENABLE)
                    i.type = "*/*" // set MIME type to filter
                    startActivityForResult(
                        Intent.createChooser(i, "Select File"),
                        FILE_CHOOSER_RESULT_CODE
                    );

                    return true
                }
            })
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        super.onActivityResult(requestCode, resultCode, intent)
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == FILE_CHOOSER_RESULT_CODE) {
                val result: Uri? =
                    if (intent == null || resultCode !== RESULT_OK) null else intent.getData()

                var results: Array<Uri>? =
                    WebChromeClient.FileChooserParams.parseResult(resultCode, intent)
                mUploadMessage?.onReceiveValue(results)
                mUploadMessage = null
            }

            if (this.mUploadMessage != null) {
                mUploadMessage?.onReceiveValue(
                    WebChromeClient.FileChooserParams.parseResult(
                        resultCode,
                        intent
                    )
                )
                this.mUploadMessage = null
            }

        }
    }
}