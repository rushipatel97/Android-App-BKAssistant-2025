package com.bkassistant.scannerapp.scan

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import com.bkassistant.scannerapp.databinding.ActivityScanBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.github.chrisbanes.photoview.PhotoView
import com.zynksoftware.documentscanner.ScanActivity
import com.zynksoftware.documentscanner.model.DocumentScannerErrorModel
import com.zynksoftware.documentscanner.model.ScannerResults
import java.io.File


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ScanActivity : ScanActivity() {

    lateinit var activityScanBinding: ActivityScanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityScanBinding = ActivityScanBinding.inflate(layoutInflater)
        setContentView(activityScanBinding.root)
        addFragmentContentLayout()
    }

    override fun onBackPressed() {

    }

    override fun onError(error: DocumentScannerErrorModel) {
        Toast.makeText(this, error.errorMessage?.error ?: "", Toast.LENGTH_SHORT).show()
    }

    private fun PhotoView.setImageFile(image: File) {
        Glide.with(this).load(image)
            .diskCacheStrategy(DiskCacheStrategy.NONE)
            .skipMemoryCache(true)
            .into(this)
    }

    override fun onSuccess(scannerResults: ScannerResults) {

        val fileList = ArrayList<File>()
        scannerResults.croppedImageFile?.let { fileList.add(it) }

        if (fileList.size > 0) {
            val savedUri = Uri.fromFile(fileList[0])
            val returnIntent = Intent()
            returnIntent.putExtra("filepath", savedUri.toString())
            setResult(RESULT_OK, returnIntent)
            finish()
        }
    }

    override fun onClose() {
        finish()
    }

}