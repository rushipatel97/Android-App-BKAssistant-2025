package com.bkassistant.scannerapp


import android.app.Application
import android.graphics.Bitmap
import androidx.multidex.MultiDex
import com.androidnetworking.AndroidNetworking
import com.bkassistant.scannerapp.utils.SharedData
import com.zynksoftware.documentscanner.ui.DocumentScanner


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ScannerApplication : Application() {

    companion object {
        private const val FILE_SIZE = 1000000L
        private const val FILE_QUALITY = 100
        private val FILE_TYPE = Bitmap.CompressFormat.JPEG
    }

    override fun onCreate() {
        super.onCreate()
        MultiDex.install(this)
        SharedData.with(this)
        val configuration = DocumentScanner.Configuration()
        configuration.imageQuality = FILE_QUALITY
        configuration.imageType = FILE_TYPE
        DocumentScanner.init(this, configuration)

        AndroidNetworking.initialize(applicationContext)
    }
}