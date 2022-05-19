package com.bkassistant.scannerapp.tutorial

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentTutorialBinding
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.utils.CONFIGURATION
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Configuration_Object
import com.bkassistant.scannerapp.utils.SharedData
import com.bumptech.glide.Glide
import com.google.android.youtube.player.YouTubeInitializationResult
import com.google.android.youtube.player.YouTubePlayer
import kr.co.prnd.YouTubePlayerView


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class TutorialFragment : BaseFragment(), YouTubePlayerView.OnInitializedListener {

    lateinit var fragmentTutorialBinding: FragmentTutorialBinding
    var API_KEY = "AIzaSyAfS4GA0oFCttrtWivPeCu9_kxHJy_1jmY"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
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
    }

    override fun onInitializationSuccess(
        provider: YouTubePlayer.Provider,
        player: YouTubePlayer,
        wasRestored: Boolean
    ) {

    }

    override fun onInitializationFailure(
        provider: YouTubePlayer.Provider,
        result: YouTubeInitializationResult
    ) {
        if (isAdded) {
            showToast("Error in loading the video")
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
                response.videoId?.let { it1 ->
                    fragmentTutorialBinding.youTubePlayerView.play(
                        it1,
                        this
                    )
                }

                SharedData.saveObject(Configuration_Object, response)

                Glide.with(this).load(response.attorneyLogo)
                    .fallback(ContextCompat.getDrawable(requireContext(), R.drawable.splash_logo))
                    .into(fragmentTutorialBinding.logo)
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (fragmentTutorialBinding.youTubePlayerView.youTubePlayer?.isPlaying == true) {
            fragmentTutorialBinding.youTubePlayerView.destroy()
        }
    }
}