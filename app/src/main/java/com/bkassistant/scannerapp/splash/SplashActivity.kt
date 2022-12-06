package com.bkassistant.scannerapp.splash

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.bkassistant.scannerapp.AppClass.Companion.setPopup
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivitySplashBinding
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.login.LoginActivity
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.DEVICE_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.EMAIL
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.LOGGED_IN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.PASSWORD
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.SPLASH_DELAY
import com.bkassistant.scannerapp.utils.SharedData

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {

    private lateinit var activitySplashBinding: ActivitySplashBinding
    lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        println("DeviceToken->${SharedData.getString(DEVICE_TOKEN)}")
        activitySplashBinding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(activitySplashBinding.root)
        sharedPreferences = getSharedPreferences("ScanApp", Context.MODE_PRIVATE)
        loadApp()
    }

    private fun loadApp() {
        setPopup(sharedPreferences, true)

        Handler(Looper.getMainLooper()).postDelayed({
            val isLoggedIn = SharedData.getBool(LOGGED_IN)
            if (isLoggedIn) {
                loginAPI(SharedData.getString(EMAIL), SharedData.getString(PASSWORD), false)
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
                finishAffinity()
            }
        }, SPLASH_DELAY)
    }
}