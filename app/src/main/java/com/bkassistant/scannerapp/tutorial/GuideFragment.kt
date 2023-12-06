package com.bkassistant.scannerapp.tutorial

import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager.NameNotFoundException
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.androidnetworking.interfaces.StringRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentGuideBinding
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.splash.SplashActivity
import com.bkassistant.scannerapp.utils.CONFIGURATION
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Configuration_Object
import com.bkassistant.scannerapp.utils.LOGOUT
import com.bkassistant.scannerapp.utils.SharedData
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
import java.util.concurrent.TimeUnit

class GuideFragment : BaseFragment() {

    private lateinit var fragmentTutorialBinding: FragmentGuideBinding
    private var mFirebaseRemoteConfig: FirebaseRemoteConfig? = null
    val dialog: Dialog? = null
    var videoTutorialEng = ""
    var videoTutorialSp = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        fragmentTutorialBinding = FragmentGuideBinding.inflate(inflater, container, false)
        return fragmentTutorialBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isNetworkConnected(requireActivity())) {
            getProfileSetupWS()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }

        fragmentTutorialBinding.logout.setOnClickListener {
            logoutPopup(resources.getString(R.string.logout_text))
        }


        val currentVersion = getCurrentVersionCode()

        Log.d("TAG", "onViewCreated: " + getCurrentVersionCode())
        mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

        mFirebaseRemoteConfig!!.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(TimeUnit.HOURS.toSeconds(0))
                .build()
        )
    }


    private fun logoutPopup(string: String) {
        MaterialAlertDialogBuilder(
            requireActivity(),
            R.style.MyThemeOverlay_MaterialComponents_MaterialAlertDialog
        )
            .setTitle(resources.getString(R.string.logout))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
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
                    var deviceToken = SharedData.getString(ConstantUtils.DEVICE_TOKEN);
                    SharedData.clearSharedPreference()
                    SharedData.saveString(ConstantUtils.DEVICE_TOKEN, deviceToken)
                    val mainIntent = Intent(requireActivity(), SplashActivity::class.java)
                    startActivity(mainIntent)
                    requireActivity().finishAffinity()
                }

                override fun onError(anError: ANError?) {
                    println("ResponseeeeE${anError?.message}")

                }
            });
/*            .getAsObject(
                LogoutResponse::class.java,
                object : ParsedRequestListener<LogoutResponse?> {
                    override fun onResponse(response: LogoutResponse?) {
                        hideLoading()
                        SharedData.clearSharedPreference()
                        val mainIntent = Intent(requireActivity(), SplashActivity::class.java)
                        startActivity(mainIntent)
                        requireActivity().finishAffinity()

                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })*/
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
                videoTutorialEng = response?.videoId.toString()
                videoTutorialSp = response.video_id_sp.toString()
                response.videoId?.let { it1 ->

                }
                Log.e("Config", Gson().toJson(response).toString())
                SharedData.saveObject(Configuration_Object, response)


                Glide.with(requireActivity()).load(response.attorneyLogo)
                    .fallback(ContextCompat.getDrawable(requireContext(), R.drawable.splash_logo))
                    .into(fragmentTutorialBinding.logo)
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    var mWebViewClient: WebViewClient = object : WebViewClient() {
        override fun onLoadResource(view: WebView?, url: String?) {
            super.onLoadResource(view, url)
            if(url!!.contains("?request=related")) {
                view!!.stopLoading()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
//        fragmentTutorialBinding.youTubePlayerView.destroy()
    }


    fun updatePopup(message: String?) {

        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.update_dialog)
        dialog.show()
        dialog.setCancelable(false)
        val text_message = dialog.findViewById<TextView>(R.id.text_message)
        text_message.setText(message)
        val txt_later = dialog.findViewById<TextView>(R.id.txt_later)
        txt_later.setOnClickListener {
            dialog.cancel()
        }


        val txt_update = dialog.findViewById<TextView>(R.id.txt_update)
        txt_update.setOnClickListener {
            val appStoreIntent =
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.bkassistant.scannerapp")
                )
            startActivity(appStoreIntent)
        }


    }


    private fun getCurrentVersionCode(): Int {
        val versionCode = 1
        try {
            val pInfo = requireContext().packageManager.getPackageInfo(
                requireContext().packageName, 0
            )
            val versionCode = pInfo.versionCode;
        } catch (e: NameNotFoundException) {
            e.printStackTrace()
        }
        return versionCode
    }

}