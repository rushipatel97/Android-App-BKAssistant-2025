package com.bkassistant.scannerapp.documents.adddocument

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityVehicleInfoScanBinding
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.qrcode.QRCodeScannerActivity
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.google.android.material.dialog.MaterialAlertDialogBuilder


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddVehicleInfoScanActivity : BaseActivity() {

    lateinit var activityVehicleInfoScanBinding: ActivityVehicleInfoScanBinding
    var documentsListItem: DocumentListDatum? = null
    var vinNumberText: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityVehicleInfoScanBinding = ActivityVehicleInfoScanBinding.inflate(layoutInflater)
        setContentView(activityVehicleInfoScanBinding.root)

        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityVehicleInfoScanBinding.titleName.text = documentsListItem!!.title
            }
        }

        imageDeleted()

        activityVehicleInfoScanBinding.addImage.setOnClickListener {
            captureImage()
        }

        activityVehicleInfoScanBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        activityVehicleInfoScanBinding.back.setOnClickListener {
            finish()
        }

        activityVehicleInfoScanBinding.submitDetails.setOnClickListener {
            if (isNetworkConnected(this)) {
                uploadDetailsWS()
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
        }
    }

    override fun onBackPressed() {
        finish()
    }

    private fun captureImage() {
        if (!checkPermission(this)) {
            permissionsSetup()
        } else {
            openQRActivityForResult()
        }
    }

    private fun openQRActivityForResult() {
        val intent = Intent(this, QRCodeScannerActivity::class.java)
        intent.putExtra("ANSI", false)
        qrActivityResultLauncher.launch(intent)
    }

    var qrActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // There are no request codes
            val data = result.data
            vinNumberText = data?.getStringExtra("qrcodescanner_result")

            activityVehicleInfoScanBinding.profileImage.text = "VIN Number\n\n$vinNumberText"
            imageAdded()
        }
    }

    private fun permissionsSetup() {
        permissionsResultCallback.launch(ConstantUtils.PERMISSIONS)
    }

    private val permissionsResultCallback = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val granted = it.entries.all {
            it.value == true
        }
        if (granted) {
            openQRActivityForResult()
        } else {
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.CAMERA
                )
                || ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            ) {
                showDialogCamera(resources.getString(R.string.some_req_permissions))
            } else {
                explainPermission(resources.getString(R.string.open_settings))
            }
        }
    }

    private fun explainPermission(string: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts(
                    "package",
                    this.packageName,
                    null
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.data = uri
                startActivity(intent)
            }
            .show()
    }

    private fun showDialogCamera(string: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                permissionsSetup()
            }
            .show()
    }

    private fun imageAdded() {
        activityVehicleInfoScanBinding.profileImage.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.bottomDetails.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.addImage.visibility = View.GONE
    }

    private fun imageDeleted() {
        activityVehicleInfoScanBinding.profileImage.visibility = View.GONE
        activityVehicleInfoScanBinding.bottomDetails.visibility = View.GONE
        activityVehicleInfoScanBinding.addImage.visibility = View.VISIBLE
    }

    private fun uploadDetailsWS() {

        showLoading()

        AndroidNetworking.upload(UPDATE_DOCUMENT)
            .addMultipartParameter("vinNumber", vinNumberText)
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setPriority(Priority.HIGH)
            .setTag("UPDATE_DOCUMENT")
            .build()
            .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
            .getAsObject(
                UpdateDocumentResponse::class.java,
                object : ParsedRequestListener<UpdateDocumentResponse?> {
                    override fun onResponse(response: UpdateDocumentResponse?) {
                        hideLoading()
                        successAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successAPI(response: UpdateDocumentResponse?) {
        response?.let {
            if (response.status!!) {
                val mainIntent = Intent(this, HomeActivity::class.java)
                startActivity(mainIntent)
                finishAffinity()
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }
}