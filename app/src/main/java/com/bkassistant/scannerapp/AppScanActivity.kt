package com.bkassistant.scannerapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.bkassistant.scannerapp.scanner.ViewerActivity
import com.bkassistant.scannerapp.scanner.android.OpenCVLoader
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.zynksoftware.documentscanner.ScanActivity
import com.zynksoftware.documentscanner.model.DocumentScannerErrorModel
import com.zynksoftware.documentscanner.model.ScannerResults
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.imgproc.Imgproc
import java.io.File

class AppScanActivity : ScanActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_scan_activity_layout)

        OpenCVLoader.initDebug()

        addFragmentContentLayout(ConstantUtils.isLicenseSSN)
        Log.e("is this app scan running", "YES")
    }

    override fun onError(error: DocumentScannerErrorModel) {
        Toast.makeText(this, error.errorMessage?.error ?: "", Toast.LENGTH_SHORT).show()
        Log.e("error cuadrant?", "${error.errorMessage?.error}")
    }

    override fun onSuccess(scannerResults: ScannerResults) {
        val fileList = ArrayList<File>()
        fileList.clear()
        try {
            scannerResults.croppedImageFile?.let { fileList.add(it) }
            Log.e("====file list pedro = ", "$fileList")
            if (fileList.size > 0) {
                val savedUri = Uri.fromFile(fileList[0])

                /*val pointsts = arrayOfNulls<android.graphics.Point>(points.size)
                var i = 0
                for (pt in points) {
                    pointsts[i] = android.graphics.Point(pt.x.roundToInt(), pt.y.roundToInt()) as android.graphics.Point
                    i = i.plus(1)
                }*/

                /*val returnIntent = Intent()
                returnIntent.putExtra("filepath", savedUri.toString())
                setResult(Activity.RESULT_OK, returnIntent)
                finish()*/

                if (ConstantUtils.isLicenseSSN) {
                    val returnIntent = Intent()
                    returnIntent.putExtra("filepath", savedUri.toString())
                    setResult(Activity.RESULT_OK, returnIntent)
                    finish()
                } else {
                    val returnIntent = Intent(this@AppScanActivity, ViewerActivity::class.java)
                    returnIntent.putExtra("fileUri", savedUri.toString())
                    startActivityForResult(returnIntent, 121)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    override fun onClose() {
        finish()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 121) {
            if (resultCode == Activity.RESULT_OK) {
                val returnIntent = Intent()
                returnIntent.putExtra("filepath", data?.getStringExtra("filepath"))
                setResult(Activity.RESULT_OK, returnIntent)
                finish()
            } else if (resultCode == Activity.RESULT_FIRST_USER) {
                val intent = Intent()
                setResult(Activity.RESULT_FIRST_USER)
                finish()
            } else {
                val returnIntent = Intent(this@AppScanActivity, AppScanActivity::class.java)
                startActivityForResult(returnIntent, 121)
            }
        }
    }

    override fun onBackPressed() {
        val intent = Intent()
        setResult(Activity.RESULT_FIRST_USER, intent)
        finish()
    }
}