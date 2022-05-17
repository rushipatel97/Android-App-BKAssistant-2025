package com.bkassistant.scannerapp.qrcode

import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityCodeScannerBinding
import com.bkassistant.scannerapp.maroofscanner.CodeScanner
import kotlinx.android.synthetic.main.activity_code_scanner.view.*
import java.util.*
import kotlin.math.log


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class QRCodeScannerActivity : BaseActivity() {

    private lateinit var activityCodeScannerBinding: ActivityCodeScannerBinding
    private var mCodeScanner: CodeScanner? = null
    var isANSI: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityCodeScannerBinding = ActivityCodeScannerBinding.inflate(layoutInflater)
        setContentView(activityCodeScannerBinding.root)

        val intent = intent
        if (intent.hasExtra("ANSI")) {
            isANSI = intent.getBooleanExtra("ANSI", false)
        }

        activityCodeScannerBinding.root.tv_cancel_button.setOnClickListener {
            onBackPressed()
        }

        mCodeScanner = CodeScanner(this, activityCodeScannerBinding.scanner)

        mCodeScanner!!.setDecodeCallback { result ->
            runOnUiThread {
                if (isANSI) {
                    if (result.text.contains("ANSI", true)) {
                        val returnIntent = Intent()
                        returnIntent.putExtra("qrcodescanner_result", result.text)
                        setResult(RESULT_OK, returnIntent)
                        finish()
                    }
                } else {
                    if (result.text.length > 12) {
                        if (result.text.contains(",")) {
                            val st = StringTokenizer(result.text, ",")
                            val community = st.nextToken()
                            val data = Intent()
                            data.putExtra("qrcodescanner_result", community)
                            setResult(RESULT_OK, data)
                            finish()
                        } else {
                            val data = Intent()
                            data.putExtra("qrcodescanner_result", result.text)
                            setResult(RESULT_OK, data)
                            finish()
                        }
                    }
                }
            }
        }

        mCodeScanner!!.setErrorCallback { error ->
            runOnUiThread {
                showToast(resources.getString(R.string.scanner_error, error))
            }
        }

    }

    override fun onResume() {
        super.onResume()
        mCodeScanner!!.startPreview()
    }


    override fun onPause() {
        mCodeScanner!!.releaseResources()
        super.onPause()
    }
}