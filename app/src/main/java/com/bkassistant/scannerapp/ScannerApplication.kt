package com.bkassistant.scannerapp


import android.annotation.SuppressLint
import android.app.Application
import android.graphics.Bitmap
import androidx.multidex.MultiDex
import com.androidnetworking.AndroidNetworking
import com.bkassistant.scannerapp.base.dataSourceModule
import com.bkassistant.scannerapp.utils.SharedData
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

        @SuppressLint("StaticFieldLeak")
        lateinit var instance: ScannerApplication
        fun get(): ScannerApplication = instance


    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        MultiDex.install(this)
        SharedData.with(this)
        val configuration = DocumentScanner.Configuration()
        configuration.imageQuality = FILE_QUALITY
        configuration.imageType = FILE_TYPE
        DocumentScanner.init(this, configuration)

        setUpModule()
        AndroidNetworking.initialize(applicationContext)
    }

    private fun setUpModule() {
        startKoin {
            androidContext(this@ScannerApplication)
            modules(
                dataSourceModule,

                )
        }
    }
}