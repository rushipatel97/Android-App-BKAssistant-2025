package com.bkassistant.scannerapp.tutorial

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.androidnetworking.interfaces.StringRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.VideoDialogActivity
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentGuideNewBinding
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.splash.SplashActivity
import com.bkassistant.scannerapp.utils.CONFIGURATION
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.LOGOUT
import com.bkassistant.scannerapp.utils.SharedData
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class GuideFragmentNew : BaseFragment() {

    private lateinit var guideNewBinding: FragmentGuideNewBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        guideNewBinding = FragmentGuideNewBinding.inflate(inflater, container, false)
        return guideNewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (isNetworkConnected(requireActivity())) {
            getProfileSetupWS()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }
        guideNewBinding.bkQueLinkLayout.setOnClickListener {
            val browserIntent =
                Intent(Intent.ACTION_VIEW, Uri.parse("http://www.bkquestionnaire.com"))
            startActivity(browserIntent)
        }

        guideNewBinding.logoutImageView.setOnClickListener {
            logoutPopup(resources.getString(R.string.logout_text))
        }

        guideNewBinding.logout.setOnClickListener {
            logoutPopup(resources.getString(R.string.logout_text))
        }
        guideNewBinding.stepOneLayout.setOnClickListener {
            findNavController().navigate(R.id.action_tutorialFragment_to_profileFragment)
        }
        guideNewBinding.stepTwoLayout.setOnClickListener {
            findNavController().navigate(R.id.action_tutorialFragment_to_documentFragment)
        }

    }

    private fun getProfileSetupWS() {
        showLoading()
        AndroidNetworking.get(CONFIGURATION)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("CONFIGURATION")
            .setPriority(Priority.MEDIUM)
            .build()
            .getAsObject(
                ConfigurationMainResponse::class.java,
                object : ParsedRequestListener<ConfigurationMainResponse?> {
                    override fun onResponse(response: ConfigurationMainResponse?) {
                        hideLoading()
                        successConfigurationAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successConfigurationAPI(response: ConfigurationMainResponse?) {
        response?.let {
            if (response.status!!) {
                SharedData.saveObject(ConstantUtils.Configuration_Object, response)

                val clientCode = SharedData.getObject<ConfigurationMainResponse>(
                    ConstantUtils.Configuration_Object
                )?.client_id.toString()
                guideNewBinding.clientIdTv.text = clientCode

                //startVideo("https://rumble.com/embed/v2xthx2/?pub=wb5ec")
                //startVideo(response.android_tutorial_video)
                // Create an Intent to launch VideoActivity
                val videoLoad = SharedData.getInt(ConstantUtils.VIDEO_LOAD)
                if (videoLoad!=1) {
                    val intent = Intent(requireActivity(), VideoDialogActivity::class.java)
                    intent.putExtra(
                        "videoUri",
                        response.attorney_welcome_mobile_video_url
                    )  // Pass the video URI
                    startActivity(intent)
                } else {
                    println("Video Already Loaded")
                }
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    private fun logoutPopup(string: String) {
        MaterialAlertDialogBuilder(
            requireActivity(),
            R.style.MyThemeOverlay_MaterialComponents_MaterialAlertDialog
        )
            .setTitle(resources.getString(R.string.logout))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, _ ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, _ ->
                logoutAPI()
                dialog.cancel()
                // Respond to positive button press

            }
            .show()
    }

    private fun logoutAPI() {

        showLoading()
        AndroidNetworking.get(LOGOUT)
            .setTag("LOGOUT")
            .setPriority(Priority.HIGH)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .build()
            .getAsString(object : StringRequestListener {
                override fun onResponse(response: String?) {
                    println("ResponseeeeS${response}")
                    hideLoading()
                    val deviceToken = SharedData.getString(ConstantUtils.DEVICE_TOKEN)
                    SharedData.clearSharedPreference()
                    SharedData.saveString(ConstantUtils.DEVICE_TOKEN, deviceToken)

                    val mainIntent = Intent(requireActivity(), SplashActivity::class.java)
                    startActivity(mainIntent)
                    requireActivity().finishAffinity()
                }

                override fun onError(anError: ANError?) {
                    println("ResponseeeeE${anError?.message}")

                }
            })
    }

    private fun startVideo(videoUrl: String) {
        /*guideNewBinding.videoView.setMediaController(MediaController(requireActivity()))
        guideNewBinding.videoView.setVideoURI(Uri.parse(videoUrl));
        Handler(Looper.getMainLooper()).postDelayed(
            {
                guideNewBinding.videoView.requestFocus();
                guideNewBinding.videoView.start();
            }, 200
        )*/

        /*  val webSettings = guideNewBinding.webView.settings
          webSettings.javaScriptEnabled = true
          guideNewBinding.webView.settings.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
          guideNewBinding.webView.settings.loadWithOverviewMode = true
          guideNewBinding.webView.settings.useWideViewPort = true
          guideNewBinding.webView.loadUrl(videoUrl)*/
    }
}