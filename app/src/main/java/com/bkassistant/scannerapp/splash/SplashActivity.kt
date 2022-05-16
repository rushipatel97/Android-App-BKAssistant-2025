package com.bkassistant.scannerapp.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivitySplashBinding
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.login.LoginActivity
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.DEVICE_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.LOGGED_IN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.SPLASH_DELAY
import com.bkassistant.scannerapp.utils.SharedData

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {

    private lateinit var activitySplashBinding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        println("DeviceToken->${SharedData.getString(DEVICE_TOKEN)}")
        activitySplashBinding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(activitySplashBinding.root)

        loadApp()
    }

    private fun loadApp() {
        Handler(Looper.getMainLooper()).postDelayed({
            val accessToken = SharedData.getBool(LOGGED_IN)
            val intent: Intent = if (accessToken) {
                Intent(this, HomeActivity::class.java)
            } else {
                Intent(this, LoginActivity::class.java)
            }
            startActivity(intent)
            finishAffinity()
        }, SPLASH_DELAY)
    }
}