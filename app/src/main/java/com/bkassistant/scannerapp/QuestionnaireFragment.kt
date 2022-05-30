package com.bkassistant.scannerapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebViewClient
import androidx.core.view.isVisible
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentQuestionnaireBinding
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.SharedData

class QuestionnaireFragment : BaseFragment() {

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
        }
    }
}