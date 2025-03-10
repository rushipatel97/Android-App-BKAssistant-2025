package com.bkassistant.scannerapp


import android.annotation.SuppressLint
import android.app.Application
import android.graphics.Bitmap
import androidx.multidex.MultiDex
import com.androidnetworking.AndroidNetworking
import com.bkassistant.scannerapp.base.dataSourceModule
import com.bkassistant.scannerapp.utils.SharedData
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.zynksoftware.documentscanner.ui.DocumentScanner
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ScannerApplication : Application() {

    companion object {
        private const val FILE_SIZE = 1000000L
        private const val FILE_QUALITY = 100
        private val FILE_TYPE = Bitmap.CompressFormat.JPEG
        var isLoaded = false

        @SuppressLint("StaticFieldLeak")
        lateinit var instance: ScannerApplication
        fun get(): ScannerApplication = instance


    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        MultiDex.install(this)
        SharedData.with(this)
        /*  val configuration = DocumentScanner.Configuration()
          configuration.imageQuality = 100
          configuration.imageSize = 3000000 // 1 MB
          configuration.imageType = Bitmap.CompressFormat.JPEG
          DocumentScanner.init(this, configuration) */// or simply DocumentScanner.init(this)

        setUpModule()
        AndroidNetworking.initialize(applicationContext)

        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)

//        AndroidNetworking.enableLogging(HttpLoggingInterceptor.Level.BODY);
    }

    private fun setUpModule() {
        startKoin {
            androidContext(this@ScannerApplication)
            modules(
                dataSourceModule
            )
        }
    }
}