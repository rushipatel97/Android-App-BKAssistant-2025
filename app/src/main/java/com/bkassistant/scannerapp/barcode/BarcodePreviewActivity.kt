package com.bkassistant.scannerapp.barcode

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityPreviewBarcodeBinding
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.qrcode.QRCodeScannerActivity
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.bkassistant.scannerapp.utils.barcode.DriverLicense
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.text.SimpleDateFormat
import java.util.*


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class BarcodePreviewActivity : BaseActivity() {

    lateinit var activityPreviewBarcodeBinding: ActivityPreviewBarcodeBinding
    var textData: String = ""
    var outputFileUri: Uri? = null
    var driverLicense: DriverLicense? = null
    var documentsListItem: DocumentListDatum? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityPreviewBarcodeBinding = ActivityPreviewBarcodeBinding.inflate(layoutInflater)
        setContentView(activityPreviewBarcodeBinding.root)

        imageDeleted()
        val intent = intent
        if (intent.hasExtra("filepath")) {
            outputFileUri = Uri.parse(intent?.extras?.getString("filepath"))
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
        }

        activityPreviewBarcodeBinding.addImage.setOnClickListener {
            captureImage()
        }

        activityPreviewBarcodeBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        activityPreviewBarcodeBinding.back.setOnClickListener {
            finish()
        }

        activityPreviewBarcodeBinding.submitDetails.setOnClickListener {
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
            openActivityForResult()
        }
    }

    private fun openActivityForResult() {
        val intent = Intent(this, QRCodeScannerActivity::class.java)
        intent.putExtra("ANSI", true)
        startForResult.launch(intent)
    }

    val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                textData = extras?.getString("qrcodescanner_result", "") ?: ""

                textData.let {
                    val license = DriverLicense(textData)
                    imageAdded(license)
                }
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
            captureImage()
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

    @SuppressLint("SetTextI18n")
    private fun imageAdded(license: DriverLicense) {
        driverLicense = license
        activityPreviewBarcodeBinding.dataAdded.visibility = View.VISIBLE
        activityPreviewBarcodeBinding.bottomDetails.visibility = View.VISIBLE
        activityPreviewBarcodeBinding.addImage.visibility = View.GONE

        outputFileUri?.let {
            activityPreviewBarcodeBinding.profileImage.setImageURI(outputFileUri)
            activityPreviewBarcodeBinding.profileImage.visibility = View.VISIBLE
        }

        activityPreviewBarcodeBinding.driverName.text =
            license.firstName + " " + license.middleName + " " + license.lastName
        activityPreviewBarcodeBinding.tvDateOfBirth.text = formatDate(license.dob)
        //activityPreviewBarcodeBinding.tvHeight.text = license.height.toString()
        activityPreviewBarcodeBinding.tvLicenseNumber.text = license.driverLicenseNumber
        // activityPreviewBarcodeBinding.tvEyeColor.text = license.eyeColor
        activityPreviewBarcodeBinding.tvAddress.text = license.address
        activityPreviewBarcodeBinding.tvCity.text = license.city
        activityPreviewBarcodeBinding.tvState.text = license.state
        activityPreviewBarcodeBinding.tvDateOfIssue.text = formatDate(license.licenseIssuedDate)
        activityPreviewBarcodeBinding.tvExpiryDate.text =
            formatDate(license.licenseExpirationDate)
    }

    @SuppressLint("SimpleDateFormat")
    fun formatDate(date: Calendar): String? {
        var result = ""
        val sdf = SimpleDateFormat("MM/dd/yyyy")
        result = sdf.format(date.time)
        return result
    }

    private fun imageDeleted() {
        activityPreviewBarcodeBinding.dataAdded.visibility = View.GONE
        activityPreviewBarcodeBinding.bottomDetails.visibility = View.GONE
        activityPreviewBarcodeBinding.addImage.visibility = View.VISIBLE
    }

    private fun uploadDetailsWS() {

        showLoading()
        val fileRealPath = outputFileUri?.let { getRealPathFromURI(it) } ?: ""

        AndroidNetworking.upload(UPDATE_DOCUMENT)
            .addMultipartFile("front_image", File(fileRealPath))
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            .addMultipartParameter("first_name", driverLicense?.firstName ?: "")
            .addMultipartParameter("middle_name", driverLicense?.middleName ?: "")
            .addMultipartParameter("last_name", driverLicense?.lastName ?: "")
            .addMultipartParameter("license_number", driverLicense?.driverLicenseNumber ?: "")
            .addMultipartParameter("date_of_birth", driverLicense?.let { formatDate(it.dob) })
            .addMultipartParameter(
                "license_expiry_date",
                driverLicense?.let { formatDate(it.licenseExpirationDate) })
            .addMultipartParameter("city", driverLicense?.city ?: "")
            .addMultipartParameter("state", driverLicense?.state ?: "")
            .addMultipartParameter("address", driverLicense?.address ?: "")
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