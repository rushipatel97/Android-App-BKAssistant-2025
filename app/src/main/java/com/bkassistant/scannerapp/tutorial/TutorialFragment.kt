package com.bkassistant.scannerapp.tutorial

//import androidx.test.internal.runner.junit4.statement.UiThreadStatement.runOnUiThread

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager.NameNotFoundException
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.androidnetworking.interfaces.StringRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentTutorialBinding
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.splash.SplashActivity
import com.bkassistant.scannerapp.utils.CONFIGURATION
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Configuration_Object
import com.bkassistant.scannerapp.utils.LOGOUT
import com.bkassistant.scannerapp.utils.SharedData
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
import kotlinx.android.synthetic.main.fragment_questionnaire.*
import java.util.concurrent.TimeUnit


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class TutorialFragment : BaseFragment() {

    lateinit var fragmentTutorialBinding: FragmentTutorialBinding

    private var updateDailog: AlertDialog? = null


    private var db: FirebaseFirestore? = null

    private var mFirebaseRemoteConfig: FirebaseRemoteConfig? = null
    private var firebaseFirestoreSettings: FirebaseFirestoreSettings? = null
    private val VERSION_CODE_KEY = "version_code"
    val dialog: Dialog? = null


    var buttonList: List<TextView>? = null

    val flag: Boolean = false
    var videoTutorialEng = ""
    var videoTutorialSp = ""



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        fragmentTutorialBinding = FragmentTutorialBinding.inflate(inflater, container, false)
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

/*        mFirebaseRemoteConfig!!.fetch().addOnCompleteListener { task ->
            if (task.isSuccessful) {

                val VersionCheck = mFirebaseRemoteConfig!!.getString("Version")
                if (VersionCheck > getCurrentVersionCode()){
                    updatePopup()
                }

                }
            }*/

        /*      db = FirebaseFirestore.getInstance()
              db!!.collection("VersionCheck").get().addOnSuccessListener { queryDocumentSnapshots ->
                  val list = queryDocumentSnapshots.documents[0].get("Version")
                  Log.e("c", list.toString())

                  if (list.toString().toInt() > getCurrentVersionCode()) {
                      val message = queryDocumentSnapshots.documents[0].get("Message")
                      updatePopup(message as String?)
                  }


              }.addOnFailureListener {

              }*/


        initSegmentButtons()


    }


    private fun initSegmentButtons() {
        fragmentTutorialBinding.segmentGroupMedicine.setOnPositionChangedListener {
            val webSettings = fragmentTutorialBinding.tutorialWebview.settings

            webSettings.javaScriptEnabled = true

            fragmentTutorialBinding.tutorialWebview.settings.layoutAlgorithm =
                WebSettings.LayoutAlgorithm.SINGLE_COLUMN
            fragmentTutorialBinding.tutorialWebview.settings.loadWithOverviewMode = true
            fragmentTutorialBinding.tutorialWebview.settings.useWideViewPort = true
            fragmentTutorialBinding.tutorialWebview.webViewClient = mWebViewClient


            when (it) {
                0 -> {

//                    val myYouTubeVideoUrl =
//                        "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
//                            ConstantUtils.Configuration_Object
//                        )?.app_tutorial_video_id
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
//                            "</body>" +
//                            "</html>"
//                    fragmentTutorialBinding.tutorialWebview.loadData(dataUrl, "text/html", "utf-8")

                    if (videoTutorialEng != null || !videoTutorialEng.equals("")) {
//                        fragmentTutorialBinding.tutorialWebview.loadUrl(videoTutorialEng)
                        fragmentTutorialBinding.tutorialWebview.loadUrl(videoTutorialEng)
                        Log.e("videoLinkEng",videoTutorialEng)

                    }
                }
                1 -> {
//                    val myYouTubeVideoUrl =
//                        "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
//                            ConstantUtils.Configuration_Object
//                        )?.app_tutorial_video_id_sp
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
//                            "</body>" +
//                            "</html>"
                    if (videoTutorialSp != null || !videoTutorialSp.equals("")
                    ) {
                        fragmentTutorialBinding.tutorialWebview.loadUrl(videoTutorialSp)
                        Log.e("videoLinkSp",videoTutorialSp)
                    }
//                    fragmentTutorialBinding.tutorialWebview.loadData(dataUrl, "text/html", "utf-8")
                }
                else -> {

                }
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


/*    override fun onInitializationSuccess(
        provider: YouTubePlayer.Provider,
        player: YouTubePlayer,
        wasRestored: Boolean,
    ) {

    }

    override fun onInitializationFailure(
        provider: YouTubePlayer.Provider,
        result: YouTubeInitializationResult,
    ) {
        if (isAdded) {
            showToast("Error in loading the video")
        }
    }*/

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
                    val webSettings = fragmentTutorialBinding.tutorialWebview.settings

                    webSettings.javaScriptEnabled = true

                    fragmentTutorialBinding.tutorialWebview.settings.layoutAlgorithm =
                        WebSettings.LayoutAlgorithm.SINGLE_COLUMN
                    fragmentTutorialBinding.tutorialWebview.settings.loadWithOverviewMode = true
                    fragmentTutorialBinding.tutorialWebview.settings.useWideViewPort = true
                    fragmentTutorialBinding.tutorialWebview.webViewClient = mWebViewClient
//                    fragmentTutorialBinding.youTubePlayerView.play(
//                        it1,
//                        this
////                    )
//                    val myYouTubeVideoUrl = "https://www.youtube.com/embed/$it1"
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
//                            "</body>" +
//                            "</html>"
//                    fragmentTutorialBinding.tutorialWebview.loadData(dataUrl, "text/html", "utf-8")
//
                    if (response.videoId != null) {
                        fragmentTutorialBinding.tutorialWebview.loadUrl(response.videoId!!)
                    }
                }
                Log.e("Config", Gson().toJson(response).toString())
                SharedData.saveObject(Configuration_Object, response)

                fragmentTutorialBinding.idTextView.setText(response.client_id.toString())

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