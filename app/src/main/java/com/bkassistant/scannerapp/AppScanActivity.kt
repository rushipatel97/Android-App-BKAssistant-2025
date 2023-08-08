package com.bkassistant.scannerapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.zynksoftware.documentscanner.ScanActivity
import com.zynksoftware.documentscanner.model.DocumentScannerErrorModel
import com.zynksoftware.documentscanner.model.ScannerResults

import java.io.File

class AppScanActivity: ScanActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_scan_activity_layout)
        addFragmentContentLayout(ConstantUtils.isLicenseSSN)
        Log.e("is this app scan running","YEs")
    }

    override fun onError(error: DocumentScannerErrorModel) {
        Toast.makeText(this, error.errorMessage?.error ?: "", Toast.LENGTH_SHORT).show()
        Log.e("error cuadrant?","${error.errorMessage?.error}")
    }

    override fun onSuccess(scannerResults: ScannerResults) {
        val fileList = ArrayList<File>()
        fileList.clear()
        try {
            scannerResults.croppedImageFile?.let { fileList.add(it) }
            Log.e("====file list pedro = ","$fileList")
            if (fileList.size > 0) {
                val savedUri = Uri.fromFile(fileList[0])
                val returnIntent = Intent()
                returnIntent.putExtra("filepath", savedUri.toString())
                setResult(RESULT_OK, returnIntent)
                finish()
            }
        }catch (e:Exception){
            e.printStackTrace()
        }

    }

    override fun onClose() {
        finish()
    }
}