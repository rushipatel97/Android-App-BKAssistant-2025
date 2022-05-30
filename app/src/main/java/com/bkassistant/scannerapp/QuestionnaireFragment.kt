package com.bkassistant.scannerapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebViewClient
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
    ): View? {
        return vb.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        vb.webView.apply {
            webViewClient = WebViewClient()
//            webViewClient = object : WebViewClient() {
//                override fun onPageFinished(view: WebView?, url: String?) {
//                    super.onPageFinished(view, url)
//                    loadUrl(
//                        "javascript:{" +
//                                "document.getElementById('email').value = '${
//                                    SharedData.getString(
//                                        ConstantUtils.EMAIL
//                                    )
//                                }';" +
//                                "document.getElementById('password').value = '${
//                                    SharedData.getString(
//                                        ConstantUtils.PASSWORD
//                                    )
//                                }';" +
//                                "document.querySelector('li [type=\"submit\"]').submit();" +
////                                "document.getElementById('btn btn-primary shadow-2 mb-4').submit();" +
//                                "};"
//                    )
//                }
//            }
            settings.javaScriptEnabled = true

            val baseUrl = "https://www.bkquestionnaire.com/client/dashboard"
//            val cookieString =
//                "XSRF-TOKEN=${SharedData.getString(ConstantUtils.ACCESS_TOKEN)}; path =/"
//
//            CookieManager.getInstance().setCookie(baseUrl, cookieString)
//
            loadUrl(baseUrl)
        }
    }
}